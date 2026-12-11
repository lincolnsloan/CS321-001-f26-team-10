package cs321.search;

import cs321.common.ParseArgumentException;
import cs321.common.ParseArgumentUtils;

/**
 * Parsed command-line arguments for {@link SSHSearchBTree}.
 * Each argument is {@code --name=value}. {@code --top-frequency} is optional.
 */
public class SSHSearchBTreeArguments
{
    private final static String USE_CACHE = "--cache";
    private final static String DEGREE = "--degree";
    private final static String BTREE_FILE = "--btree-file";
    private final static String QUERY_FILE = "--query-file";
    private final static String CACHE_SIZE = "--cache-size";
    private final static String FREQUENCY = "--top-frequency";
    private final static String DEBUG = "--debug";

    private final boolean useCache;
    private final int degree;
    private final String btreeFile;
    private final String queryFile;
    private final int cacheSize;
    private final int topFrequency;
    private final int debugLevel;

    /**
     * Stores arguments that {@link #parseArguments} has already checked.
     *
     * @param useCache whether the node cache is enabled
     * @param degree BTree degree, or 0 for the optimum degree
     * @param btreeFile path of the BTree file to search
     * @param queryFile path of the query file, one key per line
     * @param cacheSize cache capacity, used when the cache is on
     * @param topFrequency 10, 25, or 50, or 0 when top-N mode is off
     * @param debugLevel debug level, 0 or 1
     */
    public SSHSearchBTreeArguments(boolean useCache, int degree, String btreeFile, String queryFile, int cacheSize, int topFrequency, int debugLevel)
    {
        this.useCache = useCache;
        this.degree = degree;
        this.btreeFile = btreeFile;
        this.queryFile = queryFile;
        this.cacheSize = cacheSize;
        this.topFrequency = topFrequency;
        this.debugLevel = debugLevel;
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
     * Returns the path of the BTree file to search.
     *
     * @return path of the BTree file to search
     */
    public String getBTreeFile()
    {
        return btreeFile;
    }

    /**
     * Returns the path of the query file.
     *
     * @return path of the query file
     */
    public String getQueryFile()
    {
        return queryFile;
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
     * Returns the top-frequency limit.
     *
     * @return 10, 25, or 50 for top-N mode, or 0 when each query key is printed as it is found
     */
    public int getTopFrequency()
    {
        return topFrequency;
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
     * Parses {@code --name=value} arguments for SSHSearchBTree.
     * Required arguments are {@code --cache}, {@code --degree}, {@code --btree-file},
     * and {@code --query-file}. {@code --top-frequency}, {@code --cache-size}, and
     * {@code --debug} are optional. Invalid or missing arguments throw {@link ParseArgumentException}.
     *
     * @param args command-line arguments
     * @return the parsed arguments
     * @throws ParseArgumentException if an argument is missing or invalid
     */
    public static SSHSearchBTreeArguments parseArguments(String[] args) throws ParseArgumentException
    {
        if (args == null || args.length == 0) {
            throw new ParseArgumentException("No arguments provided.");
        }
        if (args.length < 4 || args.length > 7) {
            throw new ParseArgumentException("Invalid number of arguments.");
        }

        int useCache = 0;
        boolean hasCacheArg = false;
        boolean hasDegreeArg = false;
        int degree = 0;
        String btreeFile = null;
        String queryFile = null;
        int cacheSize = 0;
        int topFrequency = 0;
        int debugLevel = 0;
        String parts[];

        for (String arg : args) {
            // Each argument must be --name=value, split on the first '='.
            parts = arg.split("=", 2);
            if (parts.length != 2) {
                throw new ParseArgumentException("Invalid argument format: " + arg);
            }
            if (parts[1].isEmpty()) {
                throw new ParseArgumentException("Argument value cannot be empty: " + parts[0]);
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
                        throw new ParseArgumentException("Invalid degree value: " + degree);
                    }
                    hasDegreeArg = true;
                    break;
                case BTREE_FILE:
                    // Parse the btree file path
                    btreeFile = parts[1];
                    break;
                case QUERY_FILE:
                    // Parse the query file path
                    queryFile = parts[1];
                    break;
                case CACHE_SIZE:
                    cacheSize = ParseArgumentUtils.convertStringToInt(parts[1]);
                    break;
                case FREQUENCY:
                    // Optional. Only 10, 25, and 50 are accepted.
                    topFrequency = ParseArgumentUtils.parseFrequency(parts[1]);
                    break;
                case DEBUG:
                    debugLevel = ParseArgumentUtils.convertStringToInt(parts[1]);
                    if (debugLevel < 0 || debugLevel > 1) {
                        throw new ParseArgumentException("Invalid debug level: " + debugLevel);
                    }
                    break;
                default:
                    throw new ParseArgumentException("Unknown argument: " + arg);
            }
        }

        if (!hasCacheArg) {
            throw new ParseArgumentException("Missing required argument: " + USE_CACHE);
        } else if (useCache == 1) {
            // Cache size is range-checked only when the cache is on.
            ParseArgumentUtils.verifyRanges(cacheSize, 100, 10000);
        }

        if (!hasDegreeArg) {
            throw new ParseArgumentException("Missing required argument: " + DEGREE);
        }
        
        if (btreeFile == null || btreeFile.isEmpty()) {
            throw new ParseArgumentException("Missing required argument: " + BTREE_FILE);
        }
        
        if (queryFile == null || queryFile.isEmpty()) {
            throw new ParseArgumentException("Missing required argument: " + QUERY_FILE);
        }


        return new SSHSearchBTreeArguments(useCache == 1, degree, btreeFile, queryFile, cacheSize, topFrequency, debugLevel);
    }

    /**
     * Returns a readable summary of these arguments.
     *
     * @return a readable summary of these arguments
     */
    @Override
    public String toString()
    {
        return "SSHSearchBTreeArguments{" +
                "useCache=" + useCache +
                ", degree=" + degree +
                ", btreeFile='" + btreeFile + '\'' +
                ", queryFile='" + queryFile + '\'' +
                ", cacheSize=" + cacheSize +
                ", topFrequency=" + topFrequency +
                ", debugLevel=" + debugLevel +
                '}';
    }
}
