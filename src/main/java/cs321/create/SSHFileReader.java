package cs321.create;

import java.io.BufferedReader;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Turns wrangled SSH log lines into BTree keys.
 *
 * Every line of the wrangled log has five whitespace-separated tokens:
 * date, time (HH:MM:SS), activity, and two fields that depend on the activity.
 * Accepted, Failed, and Invalid lines are {@code user} then {@code IP}.
 * reverse lines are {@code hostname} then {@code IP}.
 * Address lines are {@code IP} then {@code hostname}.
 *
 * A key is the two fields for a tree type joined by one hyphen. Time keys
 * keep hours and minutes only. Keys longer than {@link #MAX_KEY_LENGTH}
 * characters are cut to that length. A line that does not belong to the
 * requested type produces no key.
 *
 * @author Lincoln
 */
public class SSHFileReader {

    /** Longest key stored in a TreeObject. Longer keys are truncated. */
    public static final int MAX_KEY_LENGTH = 32;

    /**
     * Five tokens. Group 2 is HH:MM (seconds are matched and discarded).
     * Group 3 is the activity. Groups 4 and 5 are the remaining fields.
     */
    private static final Pattern LINE_PATTERN = Pattern.compile(
            "^(\\S+)\\s+(\\d{2}:\\d{2}):\\d{2}\\s+"
                    + "(Accepted|Failed|Invalid|Address|reverse)\\s+"
                    + "(\\S+)\\s+(\\S+)\\s*$");

    /**
     * Read a wrangled log line by line and collect every key for {@code treeType}.
     * Lines that do not belong to the type are skipped. Duplicate keys are kept
     * so a later insert can count how often each key occurs.
     *
     * @param filename path to a wrangled SSH log
     * @param treeType one of the nine tree type names, such as {@code accepted-ip}
     * @return keys in file order, with no key for skipped lines
     * @throws IOException if the file cannot be read
     * @throws IllegalArgumentException if {@code treeType} is not one of the nine types
     */
    public static List<String> readKeys(String filename, String treeType) throws IOException {
        requireKnownType(treeType);
        List<String> keys = new ArrayList<>();
        try (BufferedReader reader = Files.newBufferedReader(Paths.get(filename), StandardCharsets.UTF_8)) {
            String line;
            while ((line = reader.readLine()) != null) {
                String key = keyForLine(line, treeType);
                if (key != null) {
                    keys.add(key);
                }
            }
        }
        return keys;
    }

    /**
     * Turn one wrangled log line into the BTree key for {@code treeType}.
     *
     * @param line a wrangled log line, or null
     * @param treeType one of the nine tree type names, such as {@code user-ip}
     * @return the key, or null when the line should be skipped for this type
     * @throws IllegalArgumentException if {@code treeType} is not one of the nine types
     */
    public static String keyForLine(String line, String treeType) {
        requireKnownType(treeType);
        if (line == null) {
            return null;
        }

        Matcher matcher = LINE_PATTERN.matcher(line);
        if (!matcher.matches()) {
            return null;
        }

        String hourMinute = matcher.group(2);
        String activity = matcher.group(3);
        String fourth = matcher.group(4);
        String fifth = matcher.group(5);
        return truncate(buildKey(treeType, activity, hourMinute, fourth, fifth));
    }

    /**
     * Reject a tree type SSHCreateBTree would not recognize.
     * Checked before a line is parsed so a typo does not look like a skipped line.
     */
    private static void requireKnownType(String treeType) {
        if (treeType == null) {
            throw new IllegalArgumentException("Tree type is required");
        }
        switch (treeType) {
            case "accepted-ip":
            case "accepted-time":
            case "failed-ip":
            case "failed-time":
            case "invalid-ip":
            case "invalid-time":
            case "reverseaddress-ip":
            case "reverseaddress-time":
            case "user-ip":
                return;
            default:
                throw new IllegalArgumentException("Unknown tree type: " + treeType);
        }
    }

    /**
     * Build the key before truncation. Returns null when this activity
     * does not belong in the requested tree.
     */
    private static String buildKey(String treeType, String activity, String hourMinute,
            String fourth, String fifth) {
        // Time keys use HH:MM only, because the regex captures group 2 without seconds.
        switch (treeType) {
            case "accepted-ip":
                return activityField(activity, "Accepted", fifth);
            case "accepted-time":
                return activityField(activity, "Accepted", hourMinute);
            case "failed-ip":
                return activityField(activity, "Failed", fifth);
            case "failed-time":
                return activityField(activity, "Failed", hourMinute);
            case "invalid-ip":
                return activityField(activity, "Invalid", fifth);
            case "invalid-time":
                return activityField(activity, "Invalid", hourMinute);
            case "reverseaddress-ip":
                // reverse lines: the IP is token 5. Address lines: the IP is token 4 (the fields are swapped).
                if ("reverse".equals(activity)) {
                    return "reverse-" + fifth;
                }
                if ("Address".equals(activity)) {
                    return "Address-" + fourth;
                }
                return null;
            case "reverseaddress-time":
                if ("reverse".equals(activity) || "Address".equals(activity)) {
                    return activity + "-" + hourMinute;
                }
                return null;
            case "user-ip":
                // Only Accepted, Failed, and Invalid lines. reverse and Address lines are skipped.
                if ("Accepted".equals(activity) || "Failed".equals(activity)
                        || "Invalid".equals(activity)) {
                    return fourth + "-" + fifth;
                }
                return null;
            default:
                throw new IllegalArgumentException("Unknown tree type: " + treeType);
        }
    }

    /**
     * Key of the form {@code Activity-field} when the line's activity matches.
     */
    private static String activityField(String activity, String expected, String field) {
        if (!expected.equals(activity)) {
            return null;
        }
        return activity + "-" + field;
    }

    /**
     * Cut a key to the first {@link #MAX_KEY_LENGTH} characters.
     */
    private static String truncate(String key) {
        if (key != null && key.length() > MAX_KEY_LENGTH) {
            return key.substring(0, MAX_KEY_LENGTH);
        }
        return key;
    }
}
