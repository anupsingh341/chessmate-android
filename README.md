# ChessMate Android WebView V2

This is an independent Android wrapper for the published Base44 site:
https://chessmate-app.base44.app/

V2 adds:
- delayed check for a blank page after the JavaScript app has time to render
- up to four automatic retries with increasing delay
- 30-second load timeout
- a visible Try Again screen after repeated failures
- recovery by replacing the WebView if its renderer crashes
- JavaScript, DOM storage, cookies, and compatibility mixed-content settings

## Build APK with GitHub Actions
1. Upload/replace these project files in your existing `chessmate-android` repository.
2. Keep the `.github/workflows/build-apk.yml` file in the repository.
3. Open the Actions tab and run **Build ChessMate APK** (or push a commit to `main`).
4. Open the successful workflow run, scroll to Artifacts, and download `ChessMate-V2-debug-APK`.
5. Extract the ZIP and install `app-debug.apk` on your Android phone.

The APK is a debug build. It loads the website from Base44, so the app still needs internet access and the published site must remain available. It does not use Appilix.
