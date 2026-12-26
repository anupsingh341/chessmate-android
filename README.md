# ChessMate Android wrapper

This project creates an independent Android WebView app for the existing public ChessMate website.

Website loaded:
`https://chessmate-app.base44.app/`

## Build from an Android phone using GitHub

1. Download and unzip this project.
2. In GitHub, create a **new empty repository** named `chessmate-android`.
3. Upload the contents of this ZIP to the repository root. Make sure `.github/workflows/build-apk.yml` is included.
4. Commit the files to the `main` branch.
5. Open the repository's **Actions** tab.
6. Select **Build ChessMate APK**, then tap **Run workflow** (or wait for the first push build).
7. When the workflow finishes, open its run and download the `ChessMate-debug-APK` artifact.
8. Extract the downloaded artifact ZIP on your phone and install `app-debug.apk`.

## Important notes

- This is a debug APK for testing and sideloading. It is not a Play Store release.
- The app loads your live Base44 website. It does not export or copy the Base44 source code.
- Base44 hosting, authentication, database, and any Base44 services used by the website remain dependencies.
- This project does not include Appilix SDKs or Appilix licensing code.
- The app ID is `com.chessmate.trainer.debug` for this test build.
- If you later want a Play Store release, configure a release signing key securely using GitHub Actions secrets. Never commit signing keys or passwords.
- If your Base44 site uses a custom authentication flow or opens popups/new tabs, test those flows. This basic wrapper may need adjustments for the exact website behavior.
