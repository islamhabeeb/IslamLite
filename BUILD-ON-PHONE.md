# Build Islam Lite from an Android phone (cloud build)

The phone is used to upload the source and download the APK. Compilation runs on a GitHub-hosted Linux runner, so no Android Studio, Android NDK, or local Rust compiler is needed on the phone.

## 1. Create a GitHub repository

1. Sign in at https://github.com/.
2. Create a new repository named `IslamLite`.
3. Choose **Private** if you want to keep the source private.
4. Do not initialize it with a README or license.

## 2. Upload the project files

1. Extract `IslamLite-v0.2-source.zip` on your phone using Samsung My Files or another archive app.
2. Open the `IslamLite-v0.2` folder.
3. On the GitHub repository page, choose **Add file → Upload files**.
4. Upload the *contents* of `IslamLite-v0.2` directly into the repository root (the `app`, `rust-core`, `gradle.properties`, `settings.gradle.kts`, and other files). Include the `.github` folder.
5. If the mobile upload page hides `.github`, create `.github/workflows/android-apk.yml` on GitHub using **Add file → Create new file**, then paste the contents of that file from the extracted project.
6. Commit the files to the `main` branch.

## 3. Run the build

1. In the repository, open **Actions**.
2. Select **Build Islam Lite APK**.
3. Press **Run workflow** and confirm.
4. Wait for the job to finish. A green check means the build succeeded.
5. Open the completed workflow run, scroll to **Artifacts**, and download `IslamLite-debug-apk`.
6. Extract the artifact ZIP. It contains `app-debug.apk`.
7. Tap the APK and allow the browser or file manager to install unknown apps if Android asks.

## Notes

- The workflow builds the ARM64 Rust native library for the Galaxy S21 and packages it into the debug APK.
- This is a debug APK, not a Play Store release. A release build needs a private signing key and a separate release workflow.
- The included Rust blocklist is only a starter denylist, not a complete EasyList/uBlock-compatible ad blocker.
- Never share GitHub tokens or signing keys in chat or commit them to the repository.
