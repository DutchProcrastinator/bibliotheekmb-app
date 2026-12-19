## Completed
- Docs + public GitHub repo (DutchProcrastinator/bibliotheekmb-app).
- Auth research: Keycloak (iam-emea.wise.oclc.org, realm middenbrabant), client `opac-via-external-idp`, access token 5 min, refresh 30 min, SSO max 10 h, login via kb.nl (Auth0). Passwords must be stored on device for re-login.
- Android Studio (`~/Android/android-studio`), SDK (`~/Android/Sdk`: platforms 37.0 + 37.2, build-tools 36.0.0), adb in PATH.
- 2026-12-19: Compose skeleton (package `nl.dutchprocrastinator.bibliotheekmb`, one placeholder screen). Versions in `gradle/libs.versions.toml`. `./gradlew assembleDebug test` passes.

## Current State
- 2026-12-19: runs on the emulator (AVD `Medium_Phone_API_37.0`), placeholder screen shows. Not yet tried on the real phone (SM-S948B).
- Build needs `JAVA_HOME=~/Android/android-studio/jbr` (system JDK 25 untested).
- Compose 1.13 requires compileSdk 37.1+, hence `release(37) { minorApiLevel = 2 }`.

## Next Step
Prototype the WebView login capturing `authorization` + `wise_key` (port from `~/Documents/Projects/bibliotheekmb-reserveringen/bin/bibliotheekmb`).
