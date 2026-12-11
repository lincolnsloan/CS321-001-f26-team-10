package cs321.create;

import java.io.File;
import java.io.PrintWriter;
import java.util.List;

import cs321.btree.BTree;
import cs321.btree.TreeObject;
import cs321.common.ParseArgumentException;

/**
 * The driver class for building a BTree representation of an SSH Log file.
 *
 * @author Lincoln, MichaelR25, Gavin Dombrowsky
 */
public class SSHCreateBTree {

    /**
     * Build one BTree file from a wrangled SSH log, and a dump file when debug is 1.
     *
     * @param args command-line arguments
     * @throws Exception if the log cannot be read or the tree cannot be written
     */
    public static void main(String[] args) throws Exception {
        SSHCreateBTreeArguments arguments;
        try {
            arguments = SSHCreateBTreeArguments.parseArguments(args);
        } catch (ParseArgumentException exception) {
            printUsageAndExit(exception.getMessage());
            return;
        }
        if (arguments == null) {
            printUsageAndExit("Unable to parse arguments");
            return;
        }

        // Repeats the check in the argument parser: 100 to 10000 when the cache is on.
        if (arguments.getUseCache()) {
            int cacheSize = arguments.getCacheSize();
            if (cacheSize < 100 || cacheSize > 10000) {
                printUsageAndExit("--cache-size must be between 100 and 10000 (inclusive) when --cache=1");
                return;
            }
        }

        String sshFile = arguments.getSSHFileName();
        String treeType = arguments.getTreeType();
        int degree = arguments.getDegree();
        // <ssh-file-base-name>.ssh.btree.<type>.<degree> in the current folder.
        // The degree in the name is the value the user typed, so --degree=0 stays ".0".
        String btreeFileName = new File(sshFile).getName() + ".ssh.btree." + treeType + "." + degree;

        // Delete an existing file so a rerun does not insert on top of old keys and double frequencies.
        File btreeFile = new File(btreeFileName);
        if (btreeFile.exists() && !btreeFile.delete()) {
            System.err.println("Could not replace existing BTree file: " + btreeFileName);
            System.exit(1);
        }

        BTree btree = new BTree(degree, btreeFileName, arguments.getUseCache(), arguments.getCacheSize());
        List<String> keys = SSHFileReader.readKeys(sshFile, treeType);
        for (String key : keys) {
            btree.insert(new TreeObject(key));
        }

        // dump-<type>.<degree>.txt is written only when --debug=1.
        if (arguments.getDebugLevel() == 1) {
            String dumpFileName = "dump-" + treeType + "." + degree + ".txt";
            try (PrintWriter out = new PrintWriter(dumpFileName)) {
                btree.dumpToFile(out);
            }
        }

        // SSHLogDB.db is written only when --database=yes. The table name is the tree type
        // with hyphens removed inside dumpToDatabase.
        if(arguments.getDatabase()) {
            btree.dumpToDatabase("SSHLogDB.db", arguments.getTreeType());
        }
    }

    /**
     * Print a usage message to standard error and exit.
     *
     * @param errorMessage the error message for proper usage
     */
    private static void printUsageAndExit(String errorMessage) {
        System.err.println(errorMessage);
        System.err.println("Usage: java -jar build/libs/SSHCreateBTree.jar --cache=<0/1> "
                + "--degree=<btree-degree> --sshFile=<ssh-File> --type=<tree-type> "
                + "[--cache-size=<n>] --database=<yes/no> [--debug=<0|1>]");
        System.exit(1);
    }
}