package no.hackeriet.door;

import java.util.Arrays;
import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;

import android.nfc.cardemulation.HostApduService;
import android.os.Bundle;

public class DoorOpenerService extends HostApduService {

    private static final String HMAC_ALGORITHM = "HmacSHA256";
    private static final byte[] CMD_SELECT = { 0x00, (byte)0xa4, 0x04, 0x00 };
    private static final byte[] CMD_CHALLENGE = { 0x00, 0x11, 0x22, 0x33 };
    // FIXME generate random key and move into config
    private static final byte[] SECRET_KEY = {
        0x20, 0x7F, 0x11, 0x6F, 0x5F, 0x4A, 0x32, 0x23,
        0x4B, 0x6E, 0x2A, (byte)0x91, 0x73, (byte)0x8C, 0x45, 0x1D,
        (byte)0x9A, 0x3F, 0x67, (byte)0xB2, (byte)0x8E, 0x54, (byte)0xC7, 0x29,
        (byte)0xF1, (byte)0x88, 0x5B, (byte)0xD4, 0x3E, (byte)0xA6, 0x72, (byte)0x9F };

    @Override
    public byte[] processCommandApdu(byte[] apdu, Bundle extras) {
        if(isCommand(apdu, CMD_SELECT)) {
            return ok(new byte[] {0x48, 0x65, 0x6c, 0x6c, 0x6f});
        } else if(isCommand(apdu, CMD_CHALLENGE)) {
            byte[] challenge = extractChallengeData(apdu);
            if (challenge == null || challenge.length == 0) {
                return fail();
            }

            byte[] response = computeHmac(challenge, SECRET_KEY);
            return ok(response);
        }
        return fail();
    }

    static byte[] extractChallengeData(byte[] apdu) {
        if (apdu.length <= 5) return null;
        int lc = apdu[4] & 0xFF; // Data length
        if (apdu.length < 5 + lc) return null;
        return Arrays.copyOfRange(apdu, 5, 5 + lc);
    }

    private static boolean isCommand(byte[] apdu, byte[] cmd) {
        return apdu.length >= 4 && Arrays.equals(Arrays.copyOfRange(apdu, 0, 4), cmd);
    }

    private static byte[] computeHmac(byte[] data, byte[] key) {
        try {
            Mac mac = Mac.getInstance(HMAC_ALGORITHM);
            SecretKeySpec keySpec = new SecretKeySpec(key, HMAC_ALGORITHM);
            mac.init(keySpec);
            return mac.doFinal(data);
        } catch (Exception e) {
            return null;
        }
    }

    private static byte[] ok(byte[] payload) {
        byte[] ret = new byte[payload.length + 2];
        System.arraycopy(payload, 0, ret, 0, payload.length);
        ret[payload.length] = (byte) 0x90;
        ret[payload.length + 1] = 0x00;
        return ret;
    }

    private static byte[] fail() {
        return new byte[]{ (byte)0x6F, 0x00 };
    }

    @Override
    public void onDeactivated(int reason) { }
}