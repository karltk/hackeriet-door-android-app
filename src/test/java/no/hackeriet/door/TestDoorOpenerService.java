package no.hackeriet.door;

import org.junit.Test;
import static org.junit.Assert.*;

public class TestDoorOpenerService {

    @Test
    public void testExtractChallengeData_validApdu() {
        // APDU with 4 command bytes, 1 length byte (0x08), and 8 data bytes
        byte[] apdu = { 0x00, 0x11, 0x22, 0x33, 0x08,
                        0x01, 0x02, 0x03, 0x04, 0x05, 0x06, 0x07, 0x08 };

        byte[] result = DoorOpenerService.extractChallengeData(apdu);

        assertNotNull(result);
        assertEquals(8, result.length);
        assertArrayEquals(new byte[] { 0x01, 0x02, 0x03, 0x04, 0x05, 0x06, 0x07, 0x08 }, result);
    }

    @Test
    public void testExtractChallengeData_emptyData() {
        // APDU with command bytes and length = 0
        byte[] apdu = { 0x00, 0x11, 0x22, 0x33, 0x00 };

        byte[] result = DoorOpenerService.extractChallengeData(apdu);

        assertNull(result);
    }

    @Test
    public void testExtractChallengeData_tooShort() {
        // APDU with only 4 command bytes, no length byte
        byte[] apdu = { 0x00, 0x11, 0x22, 0x33 };

        byte[] result = DoorOpenerService.extractChallengeData(apdu);

        assertNull(result);
    }

    @Test
    public void testExtractChallengeData_lengthMismatch() {
        // APDU claims 10 bytes of data but only has 5
        byte[] apdu = { 0x00, 0x11, 0x22, 0x33, 0x0A,
                        0x01, 0x02, 0x03, 0x04, 0x05 };

        byte[] result = DoorOpenerService.extractChallengeData(apdu);

        assertNull(result);
    }

    @Test
    public void testExtractChallengeData_maxLength() {
        // APDU with 255 bytes of data (maximum Lc value)
        byte[] apdu = new byte[5 + 255];
        apdu[0] = 0x00;
        apdu[1] = 0x11;
        apdu[2] = 0x22;
        apdu[3] = 0x33;
        apdu[4] = (byte) 0xFF; // 255 in unsigned

        // Fill with test data
        for (int i = 0; i < 255; i++) {
            apdu[5 + i] = (byte) (i & 0xFF);
        }

        byte[] result = DoorOpenerService.extractChallengeData(apdu);

        assertNotNull(result);
        assertEquals(255, result.length);
        assertEquals(0, result[0]);
        assertEquals((byte) 254, result[254]);
    }

    @Test
    public void testExtractChallengeData_singleByte() {
        // APDU with just 1 byte of data
        byte[] apdu = { 0x00, 0x11, 0x22, 0x33, 0x01, (byte) 0xAB };

        byte[] result = DoorOpenerService.extractChallengeData(apdu);

        assertNotNull(result);
        assertEquals(1, result.length);
        assertEquals((byte) 0xAB, result[0]);
    }

    @Test
    public void testExtractChallengeData_extraBytesIgnored() {
        // APDU with length = 4 but has extra bytes after (should be ignored)
        byte[] apdu = { 0x00, 0x11, 0x22, 0x33, 0x04,
                        0x01, 0x02, 0x03, 0x04, (byte) 0x99, (byte) 0x99 };

        byte[] result = DoorOpenerService.extractChallengeData(apdu);

        assertNotNull(result);
        assertEquals(4, result.length);
        assertArrayEquals(new byte[] { 0x01, 0x02, 0x03, 0x04 }, result);
    }
}
