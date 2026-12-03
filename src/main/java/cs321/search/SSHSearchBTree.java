package cs321.search;

import cs321.common.ParseArgumentException;

public class SSHSearchBTree {
    public static void main(String[] args) 
	{
		SSHSearchBTreeArguments arguments;
		try {
			arguments = SSHSearchBTreeArguments.parseArguments(args);
		} catch (ParseArgumentException e) {
			System.err.println("Error parsing arguments: " + e.getMessage());
			printUsageAndExit("Error parsing arguments");
			return;
		}

		if (arguments == null) {
			printUsageAndExit("Arguments are null");
			return;
		}

		System.out.println("Parsed arguments: " + arguments);
	}

	/**
     * Print a usage message to standard error and exit.
     *
     * @param errorMessage the error message for proper usage
     */
    private static void printUsageAndExit(String errorMessage) {
        System.err.println(errorMessage);
        System.err.println("Usage: java -jar build/libs/SSHSearchBTree.jar --cache=<0/1> "
                + "--degree=<btree-degree> --btree-file=<btree-filename> --query-file=<query-filename> "
                + "[top-frequency=<10/25/50>] [--cache-size=<n>] [--debug=<0|1>]");
        System.exit(1);
    }
}

