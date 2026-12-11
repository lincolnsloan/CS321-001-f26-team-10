package cs321.common;

/**
 * Utility class for parsing and validating command line arguments.
 * @author MichaelR25
 */
public class ParseArgumentUtils
{
    /**
     * Verifies if lowRangeInclusive &lt;= argument &lt;= highRangeInclusive
     *
     * @param argument value to check
     * @param lowRangeInclusive lowest allowed value
     * @param highRangeInclusive highest allowed value
     * @throws ParseArgumentException if {@code argument} is outside the inclusive range
     */
    public static void verifyRanges(int argument, int lowRangeInclusive, int highRangeInclusive) throws ParseArgumentException
    {
        if (argument < lowRangeInclusive || argument > highRangeInclusive) {
            throw new ParseArgumentException("Argument out of range, must between " + lowRangeInclusive + " and " + highRangeInclusive + ": " + argument);
        }
    }

    /**
     * Parses an integer argument.
     *
     * @param argument the text to parse
     * @return the integer value of {@code argument}
     * @throws ParseArgumentException if {@code argument} is not an integer
     */
    public static int convertStringToInt(String argument) throws ParseArgumentException
    {
        try {
            return Integer.parseInt(argument);
        } catch (NumberFormatException e) {
            throw new ParseArgumentException("Invalid integer argument: " + argument);
        }
    }

    /**
     * Parses the frequency argument
     * @param frequency the frequency argument
     * @return the frequency, which is 10, 25, or 50
     * @throws ParseArgumentException if the frequency is invalid
     */
    public static int parseFrequency(String frequency) throws ParseArgumentException {
        int parsedFrequency;
        try {
            parsedFrequency = Integer.parseInt(frequency);
        } catch (NumberFormatException e) {
            throw new ParseArgumentException("Invalid frequency: " + frequency);
        }

        switch (parsedFrequency) {
            case 10:
            case 25:
            case 50:
                return parsedFrequency;
            default:
                throw new ParseArgumentException("Frequency out of range: " + frequency);
        }
    }

    /**
     * Parses the type argument
     * @param type the type argument
     * @return the type when it is one of the known tree types, including {@code test}
     * @throws ParseArgumentException if the type is invalid
     */
    public static String parseType(String type) throws ParseArgumentException {
        switch (type) {
            case "test":
                return "test";
            case "accepted-time":
                return "accepted-time";
            case "accepted-ip":
                return "accepted-ip";
            case "invalid-ip":
                return "invalid-ip";
            case "invalid-time":
                return "invalid-time";
            case "failed-ip":
                return "failed-ip";
            case "failed-time":
                return "failed-time";
            case "reverseaddress-ip":
                return "reverseaddress-ip";
            case "reverseaddress-time":
                return "reverseaddress-time";
            case "user-ip":
                return "user-ip";
            default:
                throw new ParseArgumentException("Invalid type: " + type);
        }
    }
}
