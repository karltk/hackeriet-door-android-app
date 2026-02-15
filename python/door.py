from smartcard.System import readers
from smartcard.util import toBytes

# This is the ISO 7816-4 "SELECT" command
# 00 A4 04 00 (Select by AID) + 07 (Length) + F0010203040506 (Your AID)
SELECT_COMMAND = toBytes("00 A4 04 00 07 F0 01 02 03 04 05 06")

def main():
    r = readers()
    if not r:
        print("No ACR122U detected. Check USB connection.")
        return

    reader = r[0]
    print(f"Connected to: {reader}")

    while True:
        try:
            connection = reader.createConnection()
            connection.connect()

            data, sw1, sw2 = connection.transmit(SELECT_COMMAND)

            # sw1=0x90 and sw2=0x00 means "Success"
            if sw1 == 0x90:
                response = "".join(map(chr, data))
                if "Hello" in response:
                    print("Phone Recognized: Hello!")

            connection.disconnect()
        except Exception:
            pass

if __name__ == "__main__":
    main()
