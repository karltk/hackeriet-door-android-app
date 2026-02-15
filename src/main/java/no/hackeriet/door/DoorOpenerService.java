package no.hackeriet.door;

import android.nfc.cardemulation.HostApduService;
import android.os.Bundle;

public class DoorOpenerService extends HostApduService {
    
    private static final byte[] EXPECTED_APDU = { 0x00, (byte)0xa4, 0x04, 0x00, 0x07, (byte)0xf0, 0x01, 0x02, 0x03, 0x04, 0x05, 0x06 };

    @Override
    public byte[] processCommandApdu(byte[] apdu, Bundle extras) {

        return new byte[] {0x48, 0x65, 0x6c, 0x6c, 0x6f, (byte)0x90, 0x00};
    }

    @Override
    public void onDeactivated(int reason) { }
}