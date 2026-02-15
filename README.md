
# Install Android build tools

- `snap install gradle --classic`
- `apt install google-android-cmdline-tools-11.0-installer`
- `sdkmanager --sdk_root=`pwd`/android-sdk "platform-tools" "platforms;android-34" "build-tools;34.0.0"`

# Setup Python build environment

- `apt install python3-pyscard`
- `cd python`
- `python3 -m venv .venv`
- `source .venv/bin/activate`
- `pip install -r requirements.txt`
- `python3 ./knock.py`