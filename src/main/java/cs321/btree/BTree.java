package cs321.btree;

import java.io.File;
import java.io.IOException;
import java.io.PrintWriter;
import java.io.RandomAccessFile;
import java.nio.ByteBuffer;
import java.nio.channels.FileChannel;
import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;

/**
 * A disk-based B-Tree that stores {@link TreeObject} keys and their frequencies
 * in a binary file using {@link java.io.RandomAccessFile} and
 * {@link java.nio.channels.FileChannel}. Each {@link BTreeNode} is written to
 * disk as one fixed-size record, and child pointers are stored as byte offsets.
 *
 * <p>The root node is kept in memory while the tree is in use. Inserting a key
 * that already exists increments its frequency instead of adding a duplicate.
 * The tree supports insertion, search, an in-order dump to a text file, and an
 * in-order dump to an SQLite table.</p>
 *
 * <p>An optional cache of recently used nodes (the Project 1 {@link Cache}) can
 * be enabled through the constructor. The cache is write-through, so the file
 * on disk always holds the current data, and a tree built with the cache on is
 * identical to one built with it off.</p>
 *
 * @author Gavin Dombrowsky
 */

public class BTree implements BTreeInterface
{
    private String filename;
    private File file;
    private int degree;
    private long rootAddress;
    private BTreeNode root;
    private long size;
    private long numNodes;
    private int height;

    private RandomAccessFile dataFile;
    private FileChannel fileChannel;
    private long nextDiskAddress;

    private static final int METADATA_SIZE = Long.BYTES;

    private boolean useCache;
    private int cacheSize;
    private Cache<Long, BTreeNode> cache;

    /**
     * Constructor for creating a new BTree.
     * Degree 0 is passed through, so the tree uses degree 100 internally, and the cache is off.
     *
     * @param filename path of the BTree file
     * @throws BTreeException if the file cannot be created or opened
     */
    public BTree(String filename) throws BTreeException {
        this(0, filename, false, 0);
    }

    /**
     * Constructor for creating a new BTree with a specified degree.
     * A degree of 0 means the tree uses degree 100 internally. The cache is off.
     *
     * @param degree minimum degree, or 0 for degree 100
     * @param filename path of the BTree file
     * @throws BTreeException if the file cannot be created or opened
     */
    public BTree(int degree, String filename) throws BTreeException {
        this(degree, filename, false, 0);
    }

    /**
     * Constructor for creating a new BTree with caching enabled.
     * A degree of 0 means the tree uses degree 100 internally.
     * The cache is created only when {@code useCache} is true and {@code cacheSize} is greater than 0.
     * An existing non-empty file is reopened and its contents are kept; a missing or empty file gets a fresh root.
     *
     * @param degree minimum degree, or 0 for degree 100
     * @param filename path of the BTree file
     * @param useCache whether to cache recently used nodes
     * @param cacheSize maximum number of cached nodes, used only when the cache is created
     * @throws BTreeException if the file cannot be created or opened
     */
    public BTree(int degree, String filename, boolean useCache, int cacheSize) throws BTreeException {
        this.filename = filename;
        this.file = new File(filename);
        this.useCache = useCache;
        this.cacheSize = cacheSize;
        // Cache is created only when useCache is true and cacheSize > 0.
        // --cache=0 means no cache object at all, so behavior is unchanged
        this.cache = (useCache && cacheSize > 0) ? new Cache<Long, BTreeNode>(cacheSize) : null;

        // Degree 0 means the tree uses degree 100 internally.
        if (degree == 0) {
            this.degree = 100;
        } else {
            this.degree = degree;
        }

        try {
            if (!file.exists() || file.length() == 0) {
                file.createNewFile();
                openFile();

                // The metadata block is the first METADATA_SIZE (8) bytes and holds the root's
                // byte offset. The first root node is placed immediately after that block.
                nextDiskAddress = METADATA_SIZE;
                rootAddress = nextDiskAddress;

                root = new BTreeNode(this.degree, true);
                root.setAddress(rootAddress);
                nextDiskAddress += root.getNodeDiskSize();
                size = 0;
                numNodes = 1;
                height = 0;

                writeMetadata();
                diskWrite(root);
            } else {
                openFile();
                readMetadata();
                root = diskRead(rootAddress);
                // Existing contents are kept. New nodes are appended at the end of the file.
                nextDiskAddress = fileChannel.size();
            }
        } catch (IOException e) {
            throw new BTreeException("Failed to initialize BTree file: " + e.getMessage());
        } finally {
            closeFile();
        }
    }

    /* The file is only held open while a public operation runs, so it can
       be deleted between operations (Windows will not delete an open file). */
    private void openFile() throws IOException {
        dataFile = new RandomAccessFile(file, "rw");
        fileChannel = dataFile.getChannel();
    }

    private void closeFile() {
        try {
            if (dataFile != null) {
                dataFile.close();
            }
        } catch (IOException e) {
            // nothing useful to do if close fails
        }
        dataFile = null;
        fileChannel = null;
    }

    private BTreeNode diskRead(long diskAddress) throws IOException {
        // Child pointers are byte offsets. An address of 0 or less means there is no child.
        if (diskAddress <= 0) {
            return null;
        }

        // Cache hit: the node comes from memory.
        if (cache != null) {
            BTreeNode cached = cache.get(diskAddress);
            if (cached != null) {
                return cached;
            }
        }

        // Cache miss. Record layout: 1 byte leaf flag (1 = leaf), 4-byte numKeys,
        // then 2t - 1 key slots (each a 64-byte UTF-8 key, zero-padded, plus an 8-byte
        // frequency), then 2t child offsets of 8 bytes each.
        fileChannel.position(diskAddress);

        BTreeNode temp = new BTreeNode(degree, true);
        int nodeByteSize = temp.getNodeDiskSize();
        ByteBuffer buffer = ByteBuffer.allocate(nodeByteSize);

        while (buffer.hasRemaining()) {
            if (fileChannel.read(buffer) == -1) {
                break;
            }
        }
        buffer.flip();

        boolean isLeaf = (buffer.get() == 1);
        int numKeys = buffer.getInt();

        BTreeNode node = new BTreeNode(degree, isLeaf);
        node.setAddress(diskAddress);
        node.setNumKeys(numKeys);

        int maxKeys = 2 * degree - 1;
        for (int i = 0; i < maxKeys; i++) {
            byte[] keyBytes = new byte[64];
            buffer.get(keyBytes);
            long frequency = buffer.getLong();

            if (i < numKeys) {
                // On read, the key is cut at the first '\0' and trimmed.
                String rawKey = new String(keyBytes, StandardCharsets.UTF_8);
                int nullIdx = rawKey.indexOf('\0');
                if (nullIdx >= 0) {
                    rawKey = rawKey.substring(0, nullIdx);
                }
                rawKey = rawKey.trim();
                if (!rawKey.isEmpty()) {
                    TreeObject obj = new TreeObject(rawKey, frequency);
                    node.setKey(i, obj);
                }
            }
        }

        int maxChildren = 2 * degree;
        for (int i = 0; i < maxChildren; i++) {
            long childAddress = buffer.getLong();
            node.setChild(i, childAddress);
        }

        // Cache miss: read from disk, then add the node to the cache.
        if (cache != null) {
            cache.add(node);
        }
        return node;
    }

    private void diskWrite(BTreeNode node) throws IOException {
        if (node == null) {
            return;
        }

        // Same record layout as diskRead: leaf flag, numKeys, 2t - 1 key slots, then 2t child offsets.
        fileChannel.position(node.getAddress());

        int nodeByteSize = node.getNodeDiskSize();
        ByteBuffer buffer = ByteBuffer.allocate(nodeByteSize);

        buffer.put((byte) (node.isLeaf() ? 1 : 0));
        buffer.putInt(node.getNumKeys());

        int maxKeys = 2 * degree - 1;
        for (int i = 0; i < maxKeys; i++) {
            String keyStr = "";
            long frequency = 0L;

            if (i < node.getNumKeys()) {
                TreeObject keyObj = node.getKey(i);
                if (keyObj != null) {
                    keyStr = keyObj.getKey();
                    frequency = keyObj.getCount();
                }
            }

            byte[] rawBytes = keyStr.getBytes(StandardCharsets.UTF_8);
            byte[] keyBytes = new byte[64];
            System.arraycopy(rawBytes, 0, keyBytes, 0, Math.min(rawBytes.length, 64));

            buffer.put(keyBytes);
            buffer.putLong(frequency);
        }

        int maxChildren = 2 * degree;
        for (int i = 0; i < maxChildren; i++) {
            long childAddress = node.getChild(i);
            buffer.putLong(childAddress);
        }

        buffer.flip();
        while (buffer.hasRemaining()) {
            fileChannel.write(buffer);
        }

        // write-through: the disk copy is always current, cache just avoids re-reads
        if (cache != null) {
            // this cache's add() does not replace, so drop any old entry first
            cache.remove(node.getAddress());
            cache.add(node);
        }
    }

    private void readMetadata() throws IOException {
        // The metadata is the root offset stored at byte 0.
        fileChannel.position(0);
        ByteBuffer buffer = ByteBuffer.allocate(METADATA_SIZE);
        while (buffer.hasRemaining()) {
            if (fileChannel.read(buffer) == -1) {
                break;
            }
        }
        buffer.flip();
        if (buffer.remaining() >= Long.BYTES) {
            rootAddress = buffer.getLong();
        }
    }

    private void writeMetadata() throws IOException {
        // The metadata is the root offset stored at byte 0.
        fileChannel.position(0);
        ByteBuffer buffer = ByteBuffer.allocate(METADATA_SIZE);
        buffer.putLong(rootAddress);
        buffer.flip();
        while (buffer.hasRemaining()) {
            fileChannel.write(buffer);
        }
    }

    /**
     * Returns how many distinct keys have been inserted through this object.
     */
    @Override
    public long getSize() {
        return size;
    }

    /**
     * Returns the degree actually used (100 when 0 was passed).
     */
    @Override
    public int getDegree() {
        return degree;
    }

    /**
     * Returns how many nodes this object has created.
     */
    @Override
    public long getNumberOfNodes() {
        return numNodes;
    }

    /**
     * Returns the height tracked in memory by this object.
     */
    @Override
    public int getHeight() {
        return height;
    }

    /**
     * Increments the frequency if the key already exists; otherwise inserts it
     * with the B-Tree insertion algorithm.
     *
     * @param obj the key to insert, with its starting frequency
     * @throws IOException if the tree file cannot be read or written
     */
    @Override
    public void insert(TreeObject obj) throws IOException {
        openFile();
        try {
            insertInternal(obj);
        } finally {
            closeFile();
        }
    }

    private void insertInternal(TreeObject obj) throws IOException {
        int found = findKey(root, obj);
        // A duplicate key increments frequency instead of being inserted again.
        if (found >= 0) {
            root.getKey(found).incCount();
        } else if (isFull(root)) {
            // The root is full, so it is split. The median key moves up into a new
            // parent, and the new sibling is appended at nextDiskAddress.
            BTreeNode oldRoot = root;
            root = new BTreeNode(degree, false);
            root.setAddress(nextDiskAddress);
            nextDiskAddress += root.getNodeDiskSize();
            numNodes++;
            height++;
            root.setChild(0, oldRoot.getAddress());
            rootAddress = root.getAddress();
            writeMetadata();
            splitChild(root, 0);
            insertNonFull(root, obj);
        } else {
            insertNonFull(root, obj);
        }
        diskWrite(root);
    }

    /* Split the full child at childIndex. parent is not full.
       The median key moves up into the parent. The new sibling is appended
       at the end of the file (nextDiskAddress). */
    private void splitChild(BTreeNode parent, int childIndex) throws IOException {
        int t = degree;
        BTreeNode full = diskRead(parent.getChild(childIndex));
        BTreeNode sibling = new BTreeNode(degree, full.isLeaf());
        sibling.setAddress(nextDiskAddress);
        nextDiskAddress += sibling.getNodeDiskSize();
        numNodes++;

        for (int j = 0; j < t - 1; j++) {
            sibling.setKey(j, full.getKey(j + t));
        }
        if (!full.isLeaf()) {
            for (int j = 0; j < t; j++) {
                sibling.setChild(j, full.getChild(j + t));
            }
        }
        TreeObject median = full.getKey(t - 1);
        full.setNumKeys(t - 1);
        sibling.setNumKeys(t - 1);

        for (int j = parent.getNumKeys(); j >= childIndex + 1; j--) {
            parent.setChild(j + 1, parent.getChild(j));
        }
        parent.setChild(childIndex + 1, sibling.getAddress());

        for (int j = parent.getNumKeys() - 1; j >= childIndex; j--) {
            parent.setKey(j + 1, parent.getKey(j));
        }
        parent.setKey(childIndex, median);
        parent.setNumKeys(parent.getNumKeys() + 1);

        diskWrite(full);
        diskWrite(sibling);
        if (parent != root) {
            diskWrite(parent);
        }
    }

    /* Insert obj into node, which is not full. Called by insert().
       If obj is already in this node, its frequency is incremented instead of inserting again. */
    private void insertNonFull(BTreeNode node, TreeObject obj) throws IOException {
        int found = findKey(node, obj);
        if (found >= 0) {
            node.getKey(found).incCount();
            if (node != root) {
                diskWrite(node);
            }
            return;
        }

        if (node.isLeaf()) {
            int i = node.getNumKeys() - 1;
            while (i >= 0 && obj.compareTo(node.getKey(i)) < 0) {
                node.setKey(i + 1, node.getKey(i));
                i--;
            }
            node.setKey(i + 1, obj);
            node.setNumKeys(node.getNumKeys() + 1);
            size++;
            if (node != root) {
                diskWrite(node);
            }
            return;
        }

        int i = node.getNumKeys() - 1;
        while (i >= 0 && obj.compareTo(node.getKey(i)) < 0) {
            i--;
        }
        i++;

        BTreeNode child = diskRead(node.getChild(i));
        int childFound = findKey(child, obj);
        if (childFound >= 0) {
            child.getKey(childFound).incCount();
            diskWrite(child);
            return;
        }
        if (isFull(child)) {
            splitChild(node, i);
            if (obj.compareTo(node.getKey(i)) == 0) {
                node.getKey(i).incCount();
                if (node != root) {
                    diskWrite(node);
                }
                return;
            }
            if (obj.compareTo(node.getKey(i)) > 0) {
                i++;
            }
            child = diskRead(node.getChild(i));
        }
        insertNonFull(child, obj);
    }

    private int findKey(BTreeNode node, TreeObject obj) {
        for (int i = 0; i < node.getNumKeys(); i++) {
            if (node.getKey(i).compareTo(obj) == 0) {
                return i;
            }
        }
        return -1;
    }

    private boolean isFull(BTreeNode node) {
        return node.getNumKeys() == 2 * degree - 1;
    }

    /**
     * Writes an in-order dump, one {@code key frequency} line per key.
     *
     * @param out destination for the dump
     * @throws IOException if the tree file cannot be read
     */
    @Override
    public void dumpToFile(PrintWriter out) throws IOException {
        openFile();
        try {
            dumpNode(root, out);
            out.flush();
        } finally {
            closeFile();
        }
    }

    /* In-order traversal; one "<key> <frequency>" line per key. */
    private void dumpNode(BTreeNode node, PrintWriter out) throws IOException {
        if (node == null) {
            return;
        }
        for (int i = 0; i < node.getNumKeys(); i++) {
            if (!node.isLeaf()) {
                dumpNode(diskRead(node.getChild(i)), out);
            }
            TreeObject obj = node.getKey(i);
            out.print(obj.getKey() + " " + obj.getCount() + "\n");
        }
        if (!node.isLeaf()) {
            dumpNode(diskRead(node.getChild(node.getNumKeys())), out);
        }
    }

    /**
     * Creates or replaces a table in the SQLite database and inserts every key.
     * Hyphens are removed from the table name ({@code accepted-ip} becomes {@code acceptedip}),
     * and all inserts are batched in one transaction.
     *
     * @param dbName path of the SQLite database
     * @param tableName table to create or replace; {@code -} characters are stripped
     * @throws IOException if the tree file or the database cannot be accessed
     */
    @Override
    public void dumpToDatabase(String dbName, String tableName) throws IOException {
        tableName = tableName.replace("-", "");
        String insertQuery = "INSERT INTO " + tableName + " (key, frequency) VALUES (?, ?)";
        Connection connection = null;
        openFile();
        try {
            connection = DriverManager.getConnection("jdbc:sqlite:" + dbName);
            Statement statement = connection.createStatement();

            statement.setQueryTimeout(15);
            statement.executeUpdate("DROP TABLE IF EXISTS " + tableName);
            statement.executeUpdate("CREATE TABLE IF NOT EXISTS " + tableName + " (key TEXT, frequency INTEGER)");

            connection.setAutoCommit(false);
            PreparedStatement preparedStatement = connection.prepareStatement(insertQuery);
            if (root != null) {
                dumpNodeToDatabase(root, preparedStatement);
            }
            preparedStatement.executeBatch();
            connection.commit();
        } catch (SQLException e) {
            throw new IOException("SQL error: " + e.getMessage(), e);
        } finally {
            closeFile();
            if (connection != null) {
                try {
                    connection.close();
                } catch (SQLException e) {
                    throw new IOException("SQL error: " + e.getMessage(), e);
                }
            }
        }
    }

    /**
     * Returns the {@link TreeObject} for {@code key} (the key and its frequency),
     * or {@code null} if the key is not in the tree.
     *
     * @param key the key to find
     * @return the stored key and frequency, or {@code null} if not found
     * @throws IOException if the tree file cannot be read
     */
    @Override
    public TreeObject search(String key) throws IOException {
        if (key == null || root == null) {
            return null;
        }
        openFile();
        try {
            return searchNode(root, key);
        } finally {
            closeFile();
        }
    }

    // Dumps the contents of a B-Tree node to the database using the provided PreparedStatement.
    private void dumpNodeToDatabase(BTreeNode node, PreparedStatement preparedStatement) throws IOException, SQLException {
        if (node == null) {
            return;
        }
        for (int i = 0; i < node.getNumKeys(); i++) {
            if (!node.isLeaf()) {
                dumpNodeToDatabase(diskRead(node.getChild(i)), preparedStatement);
            }
            TreeObject obj = node.getKey(i);
            preparedStatement.setString(1, obj.getKey());
            preparedStatement.setLong(2, obj.getCount());
            preparedStatement.addBatch();
        }
        if (!node.isLeaf()) {
            dumpNodeToDatabase(diskRead(node.getChild(node.getNumKeys())), preparedStatement);
        }
    }

    /* B-TREE-SEARCH (0-based): find the first key >= target, then either
       return it, stop at a leaf, or descend into the matching child. */
    private TreeObject searchNode(BTreeNode node, String key) throws IOException {
        while (node != null) {
            int i = 0;
            int cmp = 1;
            while (i < node.getNumKeys()) {
                cmp = key.compareTo(node.getKey(i).getKey());
                if (cmp <= 0) {
                    break;
                }
                i++;
            }

            if (i < node.getNumKeys() && cmp == 0) {
                return node.getKey(i);
            }
            if (node.isLeaf()) {
                return null;
            }
            // The root stays in memory; every other node comes from disk.
            node = diskRead(node.getChild(i));
        }
        return null;
    }

    /**
     * Returns every key in the tree in sorted order (in-order traversal).
     * Each key appears once; frequencies are not repeated.
     *
     * @return the keys in sorted order
     * @throws IOException if the tree file cannot be read
     */
    public String[] getSortedKeyArray() throws IOException {
        ArrayList<String> keys = new ArrayList<>();
        openFile();
        try {
            collectKeys(root, keys);
        } finally {
            closeFile();
        }
        return keys.toArray(new String[0]);
    }

    private void collectKeys(BTreeNode node, ArrayList<String> keys) throws IOException {
        if (node == null) {
            return;
        }
        for (int i = 0; i < node.getNumKeys(); i++) {
            if (!node.isLeaf()) {
                collectKeys(diskRead(node.getChild(i)), keys);
            }
            keys.add(node.getKey(i).getKey());
        }
        if (!node.isLeaf()) {
            collectKeys(diskRead(node.getChild(node.getNumKeys())), keys);
        }
    }

    /**
     * Not implemented. This is the starter stub.
     *
     * @param key the key that would be deleted
     */
    @Override
    public void delete(String key) {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'delete'");
    }
}