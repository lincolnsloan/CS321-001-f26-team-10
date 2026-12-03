package cs321.create;

import org.junit.Test;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;

/**
 * Keys produced from five-token wrangled SSH log lines.
 */
public class SSHFileReaderTest {

    private static final String ACCEPTED =
            "12/10 09:32:20 Accepted fztu 119.137.62.142";
    private static final String FAILED =
            "12/10 06:55:48 Failed webmaster 173.234.31.186";
    private static final String INVALID =
            "12/10 06:55:46 Invalid webmaster 173.234.31.186";
    private static final String REVERSE =
            "12/10 06:55:46 reverse ns.marryaldkfaczcz.com 173.234.31.186";
    private static final String ADDRESS =
            "12/11 05:59:02 Address 82.209.247.10 mail.trionis.ru";
    private static final String HYPHENATED_USER =
            "12/10 09:32:20 Accepted ec2-user 119.137.62.142";
    /** Username of 24 x's makes user-ip longer than 32 characters. */
    private static final String LONG_USER =
            "12/19 09:44:00 Invalid xxxxxxxxxxxxxxxxxxxxxxxx 60.174.195.41";

    @Test
    public void acceptedIpUsesTheIp() {
        assertEquals("Accepted-119.137.62.142", SSHFileReader.keyForLine(ACCEPTED, "accepted-ip"));
        assertNull(SSHFileReader.keyForLine(FAILED, "accepted-ip"));
    }

    @Test
    public void acceptedTimeDropsSeconds() {
        assertEquals("Accepted-09:32", SSHFileReader.keyForLine(ACCEPTED, "accepted-time"));
        assertNull(SSHFileReader.keyForLine(REVERSE, "accepted-time"));
    }

    @Test
    public void failedIpUsesTheIp() {
        assertEquals("Failed-173.234.31.186", SSHFileReader.keyForLine(FAILED, "failed-ip"));
        assertNull(SSHFileReader.keyForLine(ACCEPTED, "failed-ip"));
    }

    @Test
    public void failedTimeDropsSeconds() {
        assertEquals("Failed-06:55", SSHFileReader.keyForLine(FAILED, "failed-time"));
        assertNull(SSHFileReader.keyForLine(ADDRESS, "failed-time"));
    }

    @Test
    public void invalidIpUsesTheIp() {
        assertEquals("Invalid-173.234.31.186", SSHFileReader.keyForLine(INVALID, "invalid-ip"));
        assertNull(SSHFileReader.keyForLine(FAILED, "invalid-ip"));
    }

    @Test
    public void invalidTimeDropsSeconds() {
        assertEquals("Invalid-06:55", SSHFileReader.keyForLine(INVALID, "invalid-time"));
        assertNull(SSHFileReader.keyForLine(ACCEPTED, "invalid-time"));
    }

    @Test
    public void reverseAddressIpUsesTheIpTokenFromEachActivity() {
        assertEquals("reverse-173.234.31.186",
                SSHFileReader.keyForLine(REVERSE, "reverseaddress-ip"));
        assertEquals("Address-82.209.247.10",
                SSHFileReader.keyForLine(ADDRESS, "reverseaddress-ip"));
        assertNull(SSHFileReader.keyForLine(ACCEPTED, "reverseaddress-ip"));
    }

    @Test
    public void reverseAddressTimeDropsSeconds() {
        assertEquals("reverse-06:55",
                SSHFileReader.keyForLine(REVERSE, "reverseaddress-time"));
        assertEquals("Address-05:59",
                SSHFileReader.keyForLine(ADDRESS, "reverseaddress-time"));
        assertNull(SSHFileReader.keyForLine(INVALID, "reverseaddress-time"));
    }

    @Test
    public void userIpJoinsUserAndIp() {
        assertEquals("fztu-119.137.62.142", SSHFileReader.keyForLine(ACCEPTED, "user-ip"));
        assertEquals("webmaster-173.234.31.186", SSHFileReader.keyForLine(FAILED, "user-ip"));
        assertEquals("webmaster-173.234.31.186", SSHFileReader.keyForLine(INVALID, "user-ip"));
        assertEquals("ec2-user-119.137.62.142",
                SSHFileReader.keyForLine(HYPHENATED_USER, "user-ip"));
    }

    @Test
    public void userIpSkipsReverseAndAddress() {
        assertNull(SSHFileReader.keyForLine(REVERSE, "user-ip"));
        assertNull(SSHFileReader.keyForLine(ADDRESS, "user-ip"));
    }

    @Test
    public void keysLongerThan32CharactersAreTruncated() {
        String key = SSHFileReader.keyForLine(LONG_USER, "user-ip");
        assertEquals("xxxxxxxxxxxxxxxxxxxxxxxx-60.174.", key);
        assertEquals(32, key.length());
    }

    @Test
    public void readKeysWalksTheFileAndKeepsDuplicates() throws Exception {
        Path file = Files.createTempFile("ssh-log", ".txt");
        try {
            String text = ACCEPTED + "\n"
                    + ACCEPTED + "\n"
                    + FAILED + "\n"
                    + REVERSE + "\n"
                    + ADDRESS + "\n";
            Files.write(file, text.getBytes(StandardCharsets.UTF_8));

            List<String> keys = SSHFileReader.readKeys(file.toString(), "accepted-ip");
            assertEquals(2, keys.size());
            assertEquals("Accepted-119.137.62.142", keys.get(0));
            assertEquals("Accepted-119.137.62.142", keys.get(1));
        } finally {
            Files.deleteIfExists(file);
        }
    }
}
