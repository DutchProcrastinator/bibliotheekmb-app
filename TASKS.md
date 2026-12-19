# TASKS.md — Project State & Continuity Tracker

## Current Focus
Login + reservation list written; waiting for the first real login test.

## Immediate Next Steps
1. Owner tests a real login on the emulator; fix whatever breaks (hidden WebView may need a visible debug mode).
2. Polish the list (pickup dates, empty state), then try on the real phone.
3. v2: widget + WorkManager change notifications.

## Active Bugs / Blockers
- None.

## Recently Completed
- [2026-12-19] Login screen, Keystore-encrypted credentials, hidden-WebView login (header capture via fetch/XHR hook), holds list with pull-to-refresh. Untested against the real login.
- [2026-12-19] Compose project skeleton (AGP 9.5.3, Gradle 9.9.4, Kotlin 2.5.0, Compose BOM 2026.12.00, compileSdk 37.2, minSdk 31); `assembleDebug` + `test` pass.
- [2026-12-14] Android Studio 2026.2.3, SDK (platform 37, build-tools 36.0.0), adb in PATH; phone (SM-S948B, Android 17) connected via USB and wireless debugging.
- [2026-12-14] Initialized project scaffold and repository.
