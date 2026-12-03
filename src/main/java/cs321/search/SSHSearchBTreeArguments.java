package cs321.search;

import cs321.common.ParseArgumentException;
import cs321.common.ParseArgumentUtils;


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

    public boolean getUseCache()
    {
        return useCache;
    }

    public int getDegree()
    {
        return degree;
    }

    public String getBtreeFile()
    {
        return btreeFile;
    }

    public String getQueryFile()
    {
        return queryFile;
    }

    public int getCacheSize()
    {
        return cacheSize;
    }

    public int getTopFrequency()
    {
        return topFrequency;
    }

    public int getDebugLevel()
    {
        return debugLevel;
    }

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
                    // Parse the degree value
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