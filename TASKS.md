# TASKS.md — Project State & Continuity Tracker

## Current Focus
Reservation list polished on the emulator; next: real phone.

## Immediate Next Steps
1. Install on the real phone (SM-S948B) and test.
2. When a hold becomes ready: confirm the pickup-deadline field name in the API (none seen yet; parser takes any `*expir*`/`pickup*date*` key).
3. v2: widget + WorkManager change notifications.

## Active Bugs / Blockers
- None.

## Recently Completed
- [2026-12-19] Released v0.1.1 (launcher icon).
- [2026-12-19] Launcher icon: Bibliotheek logo (adaptive icon, white background).
- [2026-12-19] Huisstijl theme (beige/antraciet/wit, rounded cards, status pills, light + dark) per the national Bibliotheek style guide.
- [2026-12-19] List polish: reserved date, pickup-by date (when sent), last-updated time, empty state; `IN_TRANSPORT` shown as Onderweg and sorted above the queue.
- [2026-12-19] First real login on the emulator works (owner-tested); holds list loads.
- [2026-12-19] Login screen, Keystore-encrypted credentials, hidden-WebView login (header capture via fetch/XHR hook), holds list with pull-to-refresh.
- [2026-12-19] Compose project skeleton (AGP 9.5.3, Gradle 9.9.4, Kotlin 2.5.0, Compose BOM 2026.12.00, compileSdk 37.2, minSdk 31); `assembleDebug` + `test` pass.
- [2026-12-14] Android Studio 2026.2.3, SDK (platform 37, build-tools 36.0.0), adb in PATH; phone (SM-S948B, Android 17) connected via USB and wireless debugging.
- [2026-12-14] Initialized project scaffold and repository.
