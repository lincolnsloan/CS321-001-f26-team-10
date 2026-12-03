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

    public String getSSHFileName()
    {
        return SSHFileName;
    }

    public boolean getUseCache()
    {
        return useCache;
    }

    public int getDegree()
    {
        return degree;
    }

    public String getTreeType()
    {
        return treeType;
    }

    public int getCacheSize()
    {
        return cacheSize;
    }

    public int getDebugLevel()
    {
        return debugLevel;
    }

    public boolean getDatabase()
    {
        return database;
    }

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
        try {
            for (String arg : args) {
                parts = arg.split("=", 2);
                if (parts.length != 2) {
                    throw new ParseArgumentException("Invalid argument format: " + arg);
                }

                if (parts[1].isEmpty()) {
                    throw new ParseArgumentException("Argument value cannot be empty: " + arg);
                }

                switch (parts[0]) {
                    case USE_CACHE:
                        useCache = Integer.parseInt(parts[1]);
                        if (useCache != 0 && useCache != 1) {
                            throw new ParseArgumentException("Invalid use cache value: " + useCache);
                        }
                        hasCacheArg = true;
                        break;
                    case DEGREE:
                        degree = Integer.parseInt(parts[1]);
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
                        cacheSize = Integer.parseInt(parts[1]);
                        break;
                    case DEBUG:
                        debugLevel = Integer.parseInt(parts[1]);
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

            if (treeType.equals("test")) {
                throw new ParseArgumentException("Invalid type: " + treeType);
            }

            if (!hasDegreeArg) {
                throw new ParseArgumentException("Degree must be specified.");
            }

            if (!hasCacheArg) {
                throw new ParseArgumentException("Cache must be specified.");
            } else if (useCache == 1) {
                ParseArgumentUtils.verifyRanges(cacheSize, 100, 10000);
            }

            return new SSHCreateBTreeArguments(useCache == 1, useDatabase, degree, SSHFileName, treeType, cacheSize, debugLevel);
        } catch (NumberFormatException e) {
            throw new ParseArgumentException("Invalid number format: " + e.getMessage());
        }
    }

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
