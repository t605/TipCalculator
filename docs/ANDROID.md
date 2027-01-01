# Android app (APK)

A native Android app written in Kotlin with Jetpack Compose, in `android/`. It does the same as the website and looks like it, but no web page or browser engine is involved. Exchange rates and the currency list come from the network; everything else works offline. There is no iOS app: publishing for iPhone is not free.

## Install

1. On the Android phone, download the APK:
   - from a published release: `TipCalculator.apk` on the [Releases page](https://github.com/t605/TipCalculator/releases);
   - or a test build: **Actions > Android APK >** the newest green run **> Artifacts > TipCalculator-apk** (a zip; sign in to GitHub, download it and unzip it).
2. Uninstall an earlier Tip Calculator APK if there is one: a test build is signed with a new key every time.
3. Open `TipCalculator.apk`. Android asks to allow installs from this browser or file manager: allow it for this one app.
4. On Samsung phones, **Auto Blocker** can stop the install: Settings > Security and privacy > Auto Blocker. Turn it off, install, and turn it on again.

Android 7 (API 24) or newer. The app is not on Google Play.

## How it is built and tested

The workflow **Android APK** (`.github/workflows/android.yml`):

- on a pull request, or by hand (**Actions > Android APK > Run workflow**): unit tests, the APK, and on-screen tests on an Android emulator;
- when a release is published: the signed `TipCalculator.apk` is attached to the release.

## Names for UI tests

Every control and result has the same name as the website's `data-testid` (see the README). On Android it is the element's `resource-id`, for example `bill-input`, `total`, `share-button`. Items of the two drop-down lists are `currency-select-option-EUR`, `convert-select-option-ILS` and `convert-select-option-none`.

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

Needs JDK 17 or newer and the Android SDK (Android Studio installs both): `./gradlew assembleDebug` in `android/`.
