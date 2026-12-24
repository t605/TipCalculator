# Android app (APK)

The Android app is this site packed into a native shell with [Capacitor](https://capacitorjs.com). The files are inside the APK, so it opens without internet; exchange rates and the currency list still come from the network. There is no iOS app: publishing for iPhone is not free.

## Install

1. On the Android phone, download [TipCalculator.apk](https://github.com/t605/TipCalculator/releases/latest/download/TipCalculator.apk).
2. Open the downloaded file. Android asks to allow installs from this browser or file manager: allow it for this one app.
3. On Samsung phones, **Auto Blocker** can stop the install: Settings > Security and privacy > Auto Blocker. Turn it off, install, and turn it on again.

Android 7 (API 24) or newer. The app is not on Google Play.

## How it is built

The workflow **Android APK** (`.github/workflows/android.yml`):

- on a pull request, or by hand (**Actions > Android APK > Run workflow**): a test APK in the run's artifact `TipCalculator-apk`;
- when a release is published: the signed `TipCalculator.apk` is attached to the release.

The test APK is signed with a throwaway key, so uninstall it before installing a released one.

## The signing key (once)

Every release must be signed with the same key, or Android will not update an installed app. The key and its password are never committed to git. `keytool` comes with Java.

1. In a terminal (Linux):

   ```bash
   sudo apt install openjdk-21-jdk-headless
   mkdir -p ~/keys && cd ~/keys
   keytool -genkeypair -keystore tipcalculator.p12 -storetype PKCS12 -alias tipcalculator -keyalg RSA -keysize 2048 -validity 10000 -dname "CN=Tip Calculator"
   base64 -w0 tipcalculator.p12 > key.txt
   ```

   `keytool` asks for a new password twice. Keep the password and a copy of `tipcalculator.p12` somewhere safe: without them there are no updates.

2. On GitHub: the repository > **Settings > Secrets and variables > Actions > New repository secret**. Add two secrets:
   - `ANDROID_KEYSTORE_BASE64`: the whole text of `key.txt`;
   - `ANDROID_KEYSTORE_PASSWORD`: the password.
3. Delete `key.txt`.

## Build on your own computer

Needs Node 22 or newer, JDK 21 and the Android SDK: `npm install`, `npm run build:android`, then `./gradlew assembleDebug` in `android/`.
