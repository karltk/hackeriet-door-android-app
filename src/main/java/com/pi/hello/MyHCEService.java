package com.pi.hello;

import android.nfc.cardemulation.HostApduService;
import android.os.Bundle;

public class MyHCEService extends HostApduService {
    @Override
    public byte[] processCommandApdu(byte[] apdu, Bundle extras) {
        return new byte[] {0x48, 0x65, 0x6c, 0x6c, 0x6f, (byte)0x90, 0x00};
    }

    @Override
    public void onDeactivated(int reason) { }
}