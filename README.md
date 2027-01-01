# MyTV Home

A minimal Android HOME launcher for Android TV / PRO-M2.

## Behaviour
- Registers as a HOME app so Android can offer it as a default launcher.
- First launch shows installed launchable apps.
- The first selected app is saved permanently.
- Every later HOME launch opens that saved app directly.
- There is intentionally no in-app way to change the selection.
- If the selected app is removed or cannot be launched, the first-run picker appears again.

## Build without Android Studio
GitHub Actions builds the APK automatically on every push to main, or manually:
1. Open the repository's Actions tab.
2. Choose "Build MyTV Home APK".
3. Select "Run workflow".
4. When complete, download the "MyTV-Home-debug" artifact ZIP.
5. Extract it to get app-debug.apk.

## Install
Install app-debug.apk on the TV, then choose MyTV Home under Android Settings > Apps > Default apps > Home app (menu wording varies by firmware).

## Compatibility
Some vendor firmware blocks third-party HOME apps or hides system apps from package queries. If MyTV Home does not appear in the Home-app chooser, the firmware may restrict custom launchers.
