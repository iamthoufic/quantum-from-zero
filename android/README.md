# Quantum from Zero for Android

The whole Quantum from Zero site packaged as an Android app for phones and tablets.
Everything works offline: the lessons, the qubit lab, the maths (KaTeX) and the fonts
are all inside the app. The only thing that needs a network connection is playing the
optional YouTube videos.

- **Permissions:** only `INTERNET`, which Android grants at install time with no prompt.
  It is used for the YouTube embeds and nothing else. No storage or other permissions:
  progress, theme and font settings live in the WebView's localStorage.
- **Size:** the release APK is about 3–4 MB.
- **Requirements:** Android 8.0 (API 26) or newer. Target and compile SDK: 37.

## How it works

`MainActivity` shows a single WebView. The page is served from the app's assets through
`WebViewAssetLoader` at `https://appassets.androidplatform.net/assets/web/index.html`,
so it has a normal https origin and localStorage persists between launches.

- Links to other sites open in the phone's browser, never inside the app.
- Back goes back through sections visited in the page, then leaves the app.
- Rotation, split screen and tablet resizing keep the page in place (no reload).
- The site's Lab theme follows the system's light/dark setting. The strip behind the
  status and navigation bars takes the page's background colour for every theme.
- When a YouTube video can't load (offline), its player shows a short note instead.

### Where the page comes from

The website's own build, `python build.py` in the repo root, produces
`dist/quantum-from-zero.html`: `index.html` with every image in `assets/` embedded.
The Gradle task `bundleWebPage` copies that file into the app as `assets/web/index.html`
and points its KaTeX and Google Fonts tags at local copies in
`app/src/main/assets/web/vendor/`. Nothing about how the website is built or deployed
changes (`android/` is listed in `.vercelignore`).

## Build

You need JDK 17 or newer and the Android SDK (platform `android-37.0`, build-tools
`36.0.0`). Point Gradle at the SDK with `ANDROID_HOME` or an `android/local.properties`
file containing `sdk.dir=...`.

```powershell
python build.py
```

```powershell
cd android; .\gradlew.bat assembleDebug
```

The APK is written to `android/app/build/outputs/apk/debug/app-debug.apk`. Install it on a
connected device or emulator:

```powershell
adb install -r android\app\build\outputs\apk\debug\app-debug.apk
```

On this machine the toolchain lives on F: (C: is nearly full). Set these first:

```powershell
$env:JAVA_HOME='F:\android-toolchain\jdk21'; $env:GRADLE_USER_HOME='F:\android-toolchain\gradle-home'; $env:TEMP='F:\android-toolchain\tmp'; $env:TMP=$env:TEMP
```

## Update the bundled page

Whenever the website changes:

1. Run `python build.py` in the repo root to rebuild `dist/quantum-from-zero.html`.
2. Raise `versionCode` (and `versionName`) in `app/build.gradle.kts`.
3. Build again. `bundleWebPage` always takes the current `dist/` file.

If `index.html` changes its KaTeX version or its Google Fonts link, the build stops with a
message. Refresh the offline copies, then build again:

```powershell
python android/tools/vendor_web_deps.py
```

The script reads the versions from `index.html`, checks KaTeX against the page's
integrity hashes and records the source URLs in `vendor/SOURCES.txt`.

## Release signing

1. Create an upload key once and keep it safe (losing it means you can't update the app):

   ```powershell
   keytool -genkeypair -v -keystore android\release.jks -alias qfz -keyalg RSA -keysize 4096 -validity 10000
   ```

2. Create `android/keystore.properties` (git-ignored, like the `.jks` file):

   ```properties
   storeFile=release.jks
   storePassword=...
   keyAlias=qfz
   keyPassword=...
   ```

3. Build:

   ```powershell
   cd android; .\gradlew.bat assembleRelease
   ```

   For Google Play, build an App Bundle instead with `.\gradlew.bat bundleRelease`.

The signed release is shrunk with R8 and written to `app/build/outputs/apk/release/` (or
`bundle/release/` for the bundle). Without `keystore.properties` the release build is
unsigned.
