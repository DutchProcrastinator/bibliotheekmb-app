# TASKS.md — Project State & Continuity Tracker

## Current Focus
Bootstrap done (builds); first run on the phone pending. Next: WebView login prototype.

## Immediate Next Steps
1. Install the debug APK on the phone and check it starts.
2. Prototype the WebView login and capture `authorization` + `wise_key` headers.
3. Fetch `/restapi/patron/<id>/library/I055/hold` and show title + queue position.

## Active Bugs / Blockers
- None.

## Recently Completed
- [2026-12-19] Compose project skeleton (AGP 9.5.3, Gradle 9.9.4, Kotlin 2.5.0, Compose BOM 2026.12.00, compileSdk 37.2, minSdk 31); `assembleDebug` + `test` pass.
- [2026-12-14] Android Studio 2026.2.3, SDK (platform 37, build-tools 36.0.0), adb in PATH; phone (SM-S948B, Android 17) connected via USB and wireless debugging.
- [2026-12-14] Initialized project scaffold and repository.
