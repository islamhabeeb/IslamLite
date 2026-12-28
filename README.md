# Islam Lite 0.2

A minimal Android browser starter built with Kotlin + Android WebView (Chromium) and a Rust URL-filtering core connected through JNI.

## Version 0.2 features

- Bottom navigation: Back, Forward, Home, Tabs, Reload.
- Automatic light/dark palette following Android system appearance.
- Two-column grid tab overview with active-tab marker, new-tab action and per-tab close button.
- Independent WebView per tab; switching tabs preserves each WebView's in-memory page state.
- Third-party cookies disabled, Safe Browsing enabled, geolocation disabled, mixed content blocked, file/content access disabled.
- Rust domain blocklist called from WebView request interception.

## Requirements

- Android Studio with JDK 17
- Android SDK platform 35 and Android NDK
- Rust stable toolchain
- `cargo-ndk` (`cargo install cargo-ndk`)

## Build Rust libraries

From the project root:

```bash
cd rust-core
cargo test
cargo install cargo-ndk
cargo ndk -t arm64-v8a -t armeabi-v7a -o ../app/src/main/jniLibs build --release
cd ..
```

For x86_64 emulator builds, also add `-t x86_64`.

## Build APK

Open this folder in Android Studio, allow Gradle sync, then choose **Build > Build Bundle(s) / APK(s) > Build APK(s)**. The debug APK is normally written to `app/build/outputs/apk/debug/app-debug.apk`.

A Gradle wrapper is not included; Android Studio can sync the project, or install Gradle 8.9 and run `gradle assembleDebug`.

## Notes and limitations

- This is a source project, not a prebuilt APK.
- Android System WebView is the Chromium engine supplied/updated by the device. This project does not bundle Chromium.
- The starter Rust filter is a small domain denylist, not a complete ad-blocking engine. It does not yet parse EasyList/uBlock filter syntax, cosmetic filters, CNAME cloaking rules or redirect rules. Some ads will remain.
- Cleartext HTTP is disabled. HTTP navigations are not loaded; use HTTPS URLs.
- The tab overview currently uses title and hostname cards rather than live screenshots.
- Tabs are in-memory only and are not restored after process death.
- Do not treat this starter as a security-audited privacy product.
