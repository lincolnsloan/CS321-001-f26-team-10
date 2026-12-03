package cs321.common;

public class ParseArgumentUtils
{
    /**
     * Verifies if lowRangeInclusive <= argument <= highRangeInclusive
     */
    public static void verifyRanges(int argument, int lowRangeInclusive, int highRangeInclusive) throws ParseArgumentException
    {
        if (argument < lowRangeInclusive || argument > highRangeInclusive) {
            throw new ParseArgumentException("Argument out of range, must between " + lowRangeInclusive + " and " + highRangeInclusive + ": " + argument);
        }
    }

    public static int convertStringToInt(String argument) throws ParseArgumentException
    {
        return 0;
    }

    /**
     * Parses the type argument
     * @param type the type argument
     * @throws ParseArgumentException if the type is invalid
     */
    public static String parseType(String type) throws ParseArgumentException {
        switch (type) {
            case "test":
                return "test";
            case "accepted-time":
                return "acceptedtime";
            case "accepted-ip":
                return "acceptedip";
            case "invalid-ip":
                return "invalidip";
            case "invalid-time":
                return "invalidtime";
            case "failed-ip":
                return "failedip";
            case "failed-time":
                return "failedtime";
            case "reverseaddress-ip":
                return "reverseaddressip";
            case "reverseaddress-time":
                return "reverseaddresstime";
            case "user-ip":
                return "userip";
            default:
                throw new ParseArgumentException("Invalid type: " + type);
        }
    }
}
