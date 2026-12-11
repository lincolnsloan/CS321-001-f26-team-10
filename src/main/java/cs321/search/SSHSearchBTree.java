package cs321.search;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

import cs321.btree.BTree;
import cs321.btree.BTreeException;
import cs321.btree.TreeObject;
import cs321.common.ParseArgumentException;

/**
 * Driver that searches a BTree file for the keys in a query file and prints
 * {@code key frequency}, or the top N by frequency when {@code --top-frequency} is given.
 */
public class SSHSearchBTree {
    /**
     * Searches the BTree named on the command line and prints each match.
     *
     * @param args command-line arguments
     */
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

        try {
            BTree btree = new BTree(
                arguments.getDegree(),
                arguments.getBTreeFile(),
                arguments.getUseCache(),
                arguments.getCacheSize()
            );

            int topFrequency = arguments.getTopFrequency(); // assuming 0 when not specified
            List<TreeObject> results = new ArrayList<>();

            try (BufferedReader reader = new BufferedReader(new FileReader(arguments.getQueryFile()))) {
                String line;
                while ((line = reader.readLine()) != null) {
                    String key = line.trim();
                    // Empty query lines are skipped.
                    if (key.isEmpty()) {
                        continue;
                    }
                    TreeObject found = btree.search(key);
                    if (found != null) {
                        // topFrequency > 0 is top-N mode: collect matches and print them after the file is read.
                        // Otherwise print each found key as it is read.
                        if (topFrequency > 0) {
                            results.add(found);
                        } else {
                            System.out.println(found.getKey() + " " + found.getCount());
                        }
                    }
                }
            }

            if (topFrequency > 0) {
                // Sort by frequency descending, and break ties by key ascending. Then print the first N.
                results.sort((a, b) -> {
                    int cmp = Long.compare(b.getCount(), a.getCount());
                    return (cmp != 0) ? cmp : a.getKey().compareTo(b.getKey());
                });
                int limit = Math.min(topFrequency, results.size());
                for (int i = 0; i < limit; i++) {
                    TreeObject obj = results.get(i);
                    System.out.println(obj.getKey() + " " + obj.getCount());
                }
            }
        } catch (BTreeException | IOException e) {
            System.err.println("Error searching BTree: " + e.getMessage());
            System.exit(1);
        }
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
                + "[--top-frequency=<10/25/50>] [--cache-size=<n>] [--debug=<0|1>]");
        System.exit(1);
    }
}

