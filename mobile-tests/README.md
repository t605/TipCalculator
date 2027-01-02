# Mobile tests (Appium + Python)

The tests in this folder drive the Android app the way a person does: they tap, type and read what is on the screen. They run on a real phone over USB, or on an emulator. GitHub Actions runs them on an emulator (workflow **Mobile tests (Appium)**).

| File | What is in it |
|---|---|
| `conftest.py` | connection to the phone, a fresh app for every test, screenshot on failure, phone model in the report |
| `screen.py` | how a control is found, tapped, typed into and read |
| `test_tip_calculator.py` | the tests |

## Set up once (Linux Mint)

1. Packages: `sudo apt install adb git python3-venv openjdk-21-jdk-headless`
2. Node.js 24: on the download page of nodejs.org choose version 24, Linux and nvm, then run the commands shown there.
3. Android SDK: from the Android Studio download page on developer.android.com take **Command line tools only** for Linux. Unzip it so that `sdkmanager` is at `~/Android/Sdk/cmdline-tools/latest/bin/`.
4. Add to the end of `~/.bashrc`, then open a new terminal:

   ```bash
   export ANDROID_HOME=$HOME/Android/Sdk
   export JAVA_HOME=/usr/lib/jvm/java-21-openjdk-amd64
   export PATH=$PATH:$ANDROID_HOME/platform-tools:$ANDROID_HOME/cmdline-tools/latest/bin
   ```

5. `sdkmanager "platform-tools" "build-tools;36.0.0"` (read the license and accept it).
6. Appium: `npm install -g appium@4`, then `appium driver install uiautomator2` and `appium driver doctor uiautomator2` (no required fixes).

## The phone (Samsung)

1. Settings > About phone > Software information: tap **Build number** seven times.
2. Settings > Developer options: switch on **USB debugging**.
3. If **Auto Blocker** is on, it blocks commands over USB: Settings > Security and privacy > Auto Blocker. Switch it on again after testing.
4. Connect the cable, allow USB debugging on the phone, then run `adb devices`: the phone is listed as `device`.
5. Install the app ([docs/ANDROID.md](../docs/ANDROID.md)), or `adb install TipCalculator.apk`.

## Run

```bash
git clone https://github.com/t605/TipCalculator.git   # once
cd TipCalculator/mobile-tests
python3 -m venv .venv                                  # once
source .venv/bin/activate
pip install -r requirements.txt                        # once
```

Terminal 1: `appium`. Terminal 2, in `mobile-tests` with the venv active:

```bash
pytest                          # all tests
pytest -k rounding              # only the tests with "rounding" in the name
```

The report is `reports/report.html`; it names the phone and the Android version. A failed test keeps a screenshot there too. The phone must stay unlocked while the tests run.
