from smartcard.System import readers
from smartcard.util import toBytes
import hmac
import hashlib
import secrets
import time

# This is the ISO 7816-4 "SELECT" command
# 00 A4 04 00 (Select by AID) + 07 (Length) + F0010203040506 (Your AID)
SELECT_COMMAND = toBytes("00 A4 04 00 07 F0 01 02 03 04 05 06")
CHALLENGE_COMMAND = toBytes("00 11 22 33")
SECRET_KEY = bytes([
    0x20, 0x7F, 0x11, 0x6F, 0x5F, 0x4A, 0x32, 0x23,
    0x4B, 0x6E, 0x2A, 0x91, 0x73, 0x8C, 0x45, 0x1D,
    0x9A, 0x3F, 0x67, 0xB2, 0x8E, 0x54, 0xC7, 0x29,
    0xF1, 0x88, 0x5B, 0xD4, 0x3E, 0xA6, 0x72, 0x9F
])

def main():
    r = readers()
    if not r:
        print("No ACR122U detected. Check USB connection.")
        return

    reader = r[0]
    print(f"Connected to: {reader}")

    last_auth_time = 0
    cooldown_seconds = 3

    while True:
        try:
            connection = reader.createConnection()
            connection.connect()
            data, sw1, sw2 = connection.transmit(SELECT_COMMAND)
            if sw1 == 0x90 and sw2 == 0x00:
                response = "".join(map(chr, data))
                if "Hello" in response:
                    current_time = time.time()
                    if current_time - last_auth_time < cooldown_seconds:
                        connection.disconnect()
                        continue

                    print("Phone Recognized: Hello!")
                    challenge_data = secrets.token_bytes(8)
                    challenge_apdu = list(CHALLENGE_COMMAND) + [len(challenge_data)] + list(challenge_data)
                    hmac_response, sw1, sw2 = connection.transmit(challenge_apdu)
                    if sw1 == 0x90 and sw2 == 0x00:
                        expected_hmac = hmac.new(SECRET_KEY, challenge_data, hashlib.sha256).digest()
                        if bytes(hmac_response) == expected_hmac:
                            print("✓ HMAC verification successful - Access granted!")
                            last_auth_time = current_time
                        else:
                            print("✗ HMAC verification failed - Access denied!")
                    else:
                        print(f"Challenge command failed: SW={sw1:02X} {sw2:02X}")

            connection.disconnect()
        except Exception:
            pass

if __name__ == "__main__":
    main()
