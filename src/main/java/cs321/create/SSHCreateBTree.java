package cs321.create;

import cs321.btree.BTree;
import cs321.btree.TreeObject;
import cs321.common.ParseArgumentException;

import java.io.File;
import java.io.PrintWriter;
import java.util.List;

/**
 * The driver class for building a BTree representation of an SSH Log file.
 *
 * Argument parsing is issue #12. This class calls parseArguments and then
 * these SSHCreateBTreeArguments getters, which #12 still has to add:
 * getUseCache, getDegree, getSSHFileName, getTreeType, getCacheSize, getDebugLevel.
 * The --database value is ignored here.
 *
 * @author Lincoln
 */
public class SSHCreateBTree {

    /**
     * Build one BTree file from a wrangled SSH log, and a dump file when debug is 1.
     *
     * @param args command-line arguments
     */
    public static void main(String[] args) throws Exception {
        SSHCreateBTreeArguments arguments;
        try {
            arguments = parseArguments(args);
        } catch (ParseArgumentException exception) {
            printUsageAndExit(exception.getMessage());
            return;
        }
        if (arguments == null) {
            printUsageAndExit("Unable to parse arguments");
            return;
        }

        String sshFile = arguments.getSSHFileName();
        String treeType = arguments.getTreeType();
        int degree = arguments.getDegree();
        String btreeFileName = new File(sshFile).getName() + ".ssh.btree." + treeType + "." + degree;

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

        if (arguments.getDebugLevel() == 1) {
            String dumpFileName = "dump-" + treeType + "." + degree + ".txt";
            try (PrintWriter out = new PrintWriter(dumpFileName)) {
                btree.dumpToFile(out);
            }
        }
    }

    /**
     * Process command line arguments.
     *
     * @param args the command line arguments passed to the main method
     */
    public static SSHCreateBTreeArguments parseArguments(String[] args) throws ParseArgumentException {
        return null;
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
