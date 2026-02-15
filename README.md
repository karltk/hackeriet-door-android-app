
# Android app

## Installing the Android build tools

- `snap install gradle --classic`
- `apt install google-android-cmdline-tools-11.0-installer`
- `sdkmanager --sdk_root=`pwd`/android-sdk "platform-tools" "platforms;android-34" "build-tools;34.0.0"`

## Building the Android app
- `gradle wrapper`
- `./gradlew assembleDebug`

## Installing the Android app
- `adb install ./build/outputs/apk/debug/HackerietDoorOpener-debug.apk`

# Python service for debugging

## Installing the Python build tools and environment

- `apt install pcscd libpcsclite1`
- `apt install python3-pyscard`
- `cd python`
- `python3 -m venv .venv`
- `source .venv/bin/activate`
- `pip install -r requirements.txt`

## Running the door reader service
- `python3 ./door.py`