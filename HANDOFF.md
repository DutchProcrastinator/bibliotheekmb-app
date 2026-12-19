## Completed
- Public repo DutchProcrastinator/bibliotheekmb-app; auth research (Keycloak realm middenbrabant via kb.nl; access 5 min, refresh 30 min, SSO 10 h).
- Compose app (`nl.dutchprocrastinator.bibliotheekmb`): login screen + hidden-WebView login (`auth/LoginWebView.kt`), holds list (`api/`, `ui/HoldsScreen.kt`), state in `AppViewModel`, Bibliotheek house-style theme.
- Owner's real login works on the emulator; holds list loads.
- 2026-12-19 (this session): built debug APK, published GitHub Release v0.1.0 (`bibliotheekmb-0.1.0.apk`); README got an Install section; AGENTS.md got the release procedure.
- 2026-12-19: Bibliotheek logo as launcher icon; released v0.1.1.

## Current State
- `./gradlew assembleDebug test` passes (needs `JAVA_HOME=~/Android/android-studio/jbr`; compileSdk 37.2).
- No uncommitted changes. APK is debug-signed.
- If login ever hangs: make the WebView visible (1dp/alpha 0 in `MainActivity.App`) and watch.

## Next Step
Test v0.1.0 on the real phone (SM-S948B). Confirm the pickup-deadline field name once a hold is ready.
Files: `app/src/main/java/nl/dutchprocrastinator/bibliotheekmb/api/`, `ui/HoldsScreen.kt`; reference `~/Documents/Projects/bibliotheekmb-reserveringen/bin/bibliotheekmb`.
