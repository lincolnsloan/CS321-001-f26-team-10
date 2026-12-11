package cs321.create;

import cs321.common.ParseArgumentException;
import cs321.common.ParseArgumentUtils;

/**
 * SSHCreateBTreeArguments parses command line arguments for SSHCreateBTree.
 *
 *  @author MichaelR25
 *
 */
public class SSHCreateBTreeArguments
{
    private final static String USE_CACHE = "--cache";
    private final static String DEGREE = "--degree";
    private final static String SSH_FILE = "--sshFile";
    private final static String TREE_TYPE = "--type";
    private final static String CACHE_SIZE = "--cache-size";
    private final static String DATABASE = "--database";
    private final static String DEBUG = "--debug";

    private final boolean database;
    private final boolean useCache;
    private final int degree;
    private final String SSHFileName;
    private final String treeType;
    private final int cacheSize;
    private final int debugLevel;

    /**
     * Builds a new SSHCreateBTreeArguments with the specified
     * command line arguments and tests their validity.
     *
     * @param useCache boolean for using cache or not
     * @param database whether to write the SQLite database
     * @param degree degree for BTree
     * @param SSHFileName String of filename
     * @param treeType type of tree
     * @param cacheSize size of cache if using
     * @param debugLevel level of debugging
     */
    public SSHCreateBTreeArguments(boolean useCache, boolean database, int degree, String SSHFileName, String treeType, int cacheSize, int debugLevel)
    {
        this.useCache = useCache;
        this.database = database;
        this.degree = degree;
        this.SSHFileName = SSHFileName;
        this.treeType = treeType;
        this.cacheSize = cacheSize;
        this.debugLevel = debugLevel;
    }

    /**
     * Returns the path of the wrangled SSH log.
     *
     * @return path of the wrangled SSH log
     */
    public String getSSHFileName()
    {
        return SSHFileName;
    }

    /**
     * Returns whether the node cache is enabled.
     *
     * @return true when the node cache is enabled
     */
    public boolean getUseCache()
    {
        return useCache;
    }

    /**
     * Returns the degree the user typed.
     *
     * @return the degree the user typed, including 0 for the optimum degree
     */
    public int getDegree()
    {
        return degree;
    }

    /**
     * Returns the tree type.
     *
     * @return the tree type, such as {@code accepted-ip}
     */
    public String getTreeType()
    {
        return treeType;
    }

    /**
     * Returns the cache capacity.
     *
     * @return the cache capacity, used when the cache is on
     */
    public int getCacheSize()
    {
        return cacheSize;
    }

    /**
     * Returns the debug level.
     *
     * @return the debug level, 0 or 1
     */
    public int getDebugLevel()
    {
        return debugLevel;
    }

    /**
     * Returns whether the tree should be written to the SQLite database.
     *
     * @return true when the tree should be written to the SQLite database
     */
    public boolean getDatabase()
    {
        return database;
    }

    /**
     * Parses {@code --name=value} arguments for SSHCreateBTree.
     * Expected arguments are {@code --cache}, {@code --degree}, {@code --sshFile},
     * {@code --type}, and {@code --database}. {@code --cache-size} and {@code --debug} are optional.
     * Invalid or missing arguments throw {@link ParseArgumentException}.
     *
     * @param args command-line arguments
     * @return the parsed arguments
     * @throws ParseArgumentException if an argument is missing or invalid
     */
    public static SSHCreateBTreeArguments parseArguments(String[] args) throws ParseArgumentException
    {
        if (args == null || args.length == 0) {
            throw new ParseArgumentException("No arguments provided.");
        }

        if (args.length < 5 || args.length > 7) {
            throw new ParseArgumentException("Invalid number of arguments.");
        }
        boolean useDatabase = false;
        boolean hasCacheArg = false;
        boolean hasDegreeArg = false;
        String SSHFileName = null;
        String treeType = null;
        String database_string = null;
        int useCache = 0;
        int degree = 0;
        int cacheSize = 0;
        int debugLevel = 0;
        String[] parts;
        
        for (String arg : args) {
            // Each argument must be --name=value, split on the first '='.
            parts = arg.split("=", 2);
            if (parts.length != 2) {
                throw new ParseArgumentException("Invalid argument format: " + arg);
            }

            if (parts[1].isEmpty()) {
                throw new ParseArgumentException("Argument value cannot be empty: " + arg);
            }

            switch (parts[0]) {
                case USE_CACHE:
                    useCache = ParseArgumentUtils.convertStringToInt(parts[1]);
                    if (useCache != 0 && useCache != 1) {
                        throw new ParseArgumentException("Invalid use cache value: " + useCache);
                    }
                    hasCacheArg = true;
                    break;
                case DEGREE:
                    // Degree 0 is allowed and means optimum degree. Degree 1 and negative degrees are rejected.
                    degree = ParseArgumentUtils.convertStringToInt(parts[1]);
                    if (degree < 0 || degree == 1) {
                        throw new ParseArgumentException("Invalid degree: " + degree);
                    }
                    hasDegreeArg = true;
                    break;
                case SSH_FILE:
                    SSHFileName = parts[1];
                    break;
                case TREE_TYPE:
                    treeType = ParseArgumentUtils.parseType(parts[1]);
                    break;
                case CACHE_SIZE:
                    cacheSize = ParseArgumentUtils.convertStringToInt(parts[1]);
                    break;
                case DEBUG:
                    debugLevel = ParseArgumentUtils.convertStringToInt(parts[1]);
                    if (debugLevel < 0 || debugLevel > 1) {
                        throw new ParseArgumentException("Invalid debug level: " + debugLevel);
                    }
                    break;
                case DATABASE:
                    database_string = parts[1].toLowerCase();
                    if (database_string.equals("yes") || database_string.equals("y")) {
                        useDatabase = true;
                    } else if (!database_string.equals("no") && !database_string.equals("n")) {
                        throw new ParseArgumentException("Invalid database argument: " + database_string);
                    }
                    break;
                default:
                    throw new ParseArgumentException("Unknown argument: " + parts[0]);
            }
        }

        if (database_string == null) {
            throw new ParseArgumentException("Database must be specified.");
        }

        if (SSHFileName == null || SSHFileName.isEmpty()) {
            throw new ParseArgumentException("SSH file name must be specified.");
        }

        if (treeType == null) {
            throw new ParseArgumentException("Tree type must be specified.");
        }

        // "test" is a valid type only for SSHSearchDatabase, so it is rejected here.
        if (treeType.equals("test")) {
            throw new ParseArgumentException("Invalid type: " + treeType);
        }

        if (!hasDegreeArg) {
            throw new ParseArgumentException("Degree must be specified.");
        }

        if (!hasCacheArg) {
            throw new ParseArgumentException("Cache must be specified.");
        } else if (useCache == 1) {
            // --cache-size is range-checked only when --cache=1.
            ParseArgumentUtils.verifyRanges(cacheSize, 100, 10000);
        }

        return new SSHCreateBTreeArguments(useCache == 1, useDatabase, degree, SSHFileName, treeType, cacheSize, debugLevel);
    }

    /**
     * Returns a readable summary of these arguments.
     *
     * @return a readable summary of these arguments
     */
    @Override
    public String toString()
    {
        return "SSHFileNameCreateBTreeArguments{" +
                "useCache=" + useCache +
                ", degree=" + degree +
                ", SSH_Log_File='" + SSHFileName + '\'' +
                ", TreeType=" + treeType +
                ", cacheSize=" + cacheSize +
                ", debugLevel=" + debugLevel +
                '}';
    }
}
