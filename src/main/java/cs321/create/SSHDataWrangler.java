package cs321.create;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import cs321.common.ParseArgumentException;

/**
 * The driver class for wrangling a raw SSH log file into a useful form.
 *
 * @author MichaelR25
 */
public class SSHDataWrangler {

    private static String rawSSHFile = null;
    private static String SSHFile = null;

    // MONTHS converts a syslog abbreviation such as Dec into the wrangled M/D month number 12.
    private static final Map<String, String> MONTHS = Map.ofEntries(
    Map.entry("Jan", "1"), Map.entry("Feb", "2"), Map.entry("Mar", "3"),
    Map.entry("Apr", "4"), Map.entry("May", "5"), Map.entry("Jun", "6"),
    Map.entry("Jul", "7"), Map.entry("Aug", "8"), Map.entry("Sep", "9"),
    Map.entry("Oct", "10"), Map.entry("Nov", "11"), Map.entry("Dec", "12")
    );

    // HEADER matches the syslog prefix (Mon DD HH:MM:SS host sshd[pid]: message)
    // and captures the month abbreviation, day, time, and message.
    private static final Pattern HEADER = Pattern.compile(
        "^([A-Z][a-z]{2})\\s+(\\d{1,2})\\s+(\\d{2}:\\d{2}:\\d{2})\\s+\\S+\\s+sshd\\[\\d+\\]:\\s+(.*)$"
    );
    private static final Pattern FAILED = Pattern.compile(
        "^Failed\\s+\\S+\\s+for\\s+(?:invalid user\\s+)?(\\S+)\\s+from\\s+(\\S+)"
    );
    private static final Pattern INVALID = Pattern.compile(
    "^Invalid user\\s+(\\S+)\\s+from\\s+(\\S+)"
    );
    private static final Pattern ACCEPTED = Pattern.compile(
        "^Accepted \\S+ for (\\S+) from (\\S+)"
    );
    // REVERSE: the hostname is optional. When it is missing, the output line has only the IP.
    private static final Pattern REVERSE = Pattern.compile(
        "^reverse mapping checking getaddrinfo for (?:(\\S+) )?\\[([^\\]]+)\\]"
    );
    // ADDRESS matches "<IP> maps to <hostname>" and is written as "Address <IP> <hostname>".
    private static final Pattern ADDRESS = Pattern.compile(
    "^Address\\s+(\\S+)\\s+maps to\\s+([^,\\s]+)"
    );

    /**
     * Main driver of program.
     * @param args command-line arguments {@code --rawSSHFile} and {@code --SSHFile}
     * @throws Exception if the log cannot be read or the wrangled file cannot be written
     */
    public static void main(String[] args) throws Exception
    {
        try {
            parseArguments(args);
        } catch (ParseArgumentException e) {
            printUsageAndExit(e.getMessage());
        }
        wrangleData();
    }

    private static void wrangleData() throws IOException {
        try (BufferedReader reader = new BufferedReader(new FileReader(rawSSHFile));
            BufferedWriter writer = new BufferedWriter(new FileWriter(SSHFile))) {

            String line;
            while ((line = reader.readLine()) != null) {
                Matcher h = HEADER.matcher(line);
                if (!h.matches()) {
                    continue;
                }

                // Group 1 is the month abbreviation, turned into M/D with MONTHS. Group 3 is the time.
                String month = MONTHS.get(h.group(1));
                String day = h.group(2);
                String timestamp = month + "/" + day + " " + h.group(3);
                String msg = h.group(4);

                String out = parseMessage(timestamp, msg);
                if (out != null) {
                    writer.write(out);
                    writer.newLine();
                }
            }
        }
    }

    private static String parseMessage(String timestamp, String msg) {
        Matcher m;
        // Failed is checked before Invalid because "Failed password for invalid user ..."
        // contains both phrases.
        if ((m = FAILED.matcher(msg)).find()) {
            // Removes a leading "user" from the captured username when something follows it.
            String user = m.group(1).replaceFirst("^user(?=.+)", "");
            return timestamp + " Failed " + user + " " + m.group(2);
        }
        if ((m = INVALID.matcher(msg)).find()) {
            // Removes a leading "user" from the captured username when something follows it.
            String user = m.group(1).replaceFirst("^user(?=.+)", "");
            return timestamp + " Invalid " + user + " " + m.group(2);
        }
        if ((m = ACCEPTED.matcher(msg)).find()) {
            return timestamp + " Accepted " + m.group(1) + " " + m.group(2);
        }
        if ((m = REVERSE.matcher(msg)).find()) {
            // The hostname (group 1) is optional. When it is missing, the line has only the IP.
            if (m.group(1) != null && !m.group(1).isEmpty()) {
                return timestamp + " reverse " + m.group(1) + " " + m.group(2);
            }
            return timestamp + " reverse " + m.group(2);
        }
        if ((m = ADDRESS.matcher(msg)).find()) {
            // "<IP> maps to <hostname>" becomes "Address <IP> <hostname>".
            return timestamp + " Address " + m.group(1) + " " + m.group(2);
        }
        return null;
    }

    /**
     * Process command line arguments.
     * @param args  The command line arguments passed to the main method.
     * @throws ParseArgumentException if an argument is missing or invalid
     */
    public static void parseArguments(String[] args) throws ParseArgumentException
    {
        rawSSHFile = null;
        SSHFile = null;
        if (args == null || args.length == 0) {
            throw new ParseArgumentException("No arguments provided.");
        }
        if (args.length != 2) {
            throw new ParseArgumentException("Exactly two arguments are required.");
        }

        for (String arg : args) {
            String[] parts = arg.split("=", 2);
            if (parts.length != 2) {
                throw new ParseArgumentException("Invalid argument format: " + arg);
            }
            if (parts[1].isEmpty()) {
                throw new ParseArgumentException("Missing value for argument: " + parts[0]);
            }
            switch (parts[0]) {
                case "--rawSSHFile":
                    rawSSHFile = parts[1];
                    break;
                case "--SSHFile":
                    SSHFile = parts[1];
                    break;
                default:
                    throw new ParseArgumentException("Unknown argument: " + parts[0]);
            }
        }
        if (rawSSHFile == null) {
            throw new ParseArgumentException("Missing required argument: --rawSSHFile");
        }
        if (SSHFile == null) {
            throw new ParseArgumentException("Missing required argument: --SSHFile");
        }
    }

    /**
     * Print usage message and exit.
     * @param errorMessage the error message for proper usage
     */
    private static void printUsageAndExit(String errorMessage)
    {
        System.out.println("Error: " + errorMessage);
        System.out.println("Usage: java cs321.create.SSHDataWrangler --rawSSHFile=<raw-ssh-file>"
                            + " --SSHFile=<ssh-file>");
        System.exit(1);
    }

}
