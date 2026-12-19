## Completed
- Docs + public GitHub repo (DutchProcrastinator/bibliotheekmb-app).
- Auth research: Keycloak (iam-emea.wise.oclc.org, realm middenbrabant), client `opac-via-external-idp`, access token 5 min, refresh 30 min, SSO max 10 h, login via kb.nl (Auth0). Passwords must be stored on device for re-login.
- Android Studio (`~/Android/android-studio`), SDK (`~/Android/Sdk`: platforms 37.0 + 37.2, build-tools 36.0.0), adb in PATH.
- 2026-12-19: Compose skeleton (package `nl.dutchprocrastinator.bibliotheekmb`, one placeholder screen). Versions in `gradle/libs.versions.toml`. `./gradlew assembleDebug test` passes.

- 2026-12-19: runs on the emulator (AVD `Medium_Phone_API_37.0`). Login screen + hidden-WebView login (`auth/LoginWebView.kt`) + holds list (`api/`, `ui/HoldsScreen.kt`), state in `AppViewModel`. Verified in a desktop browser: XPath finds the "Klik hier…" button, site uses XHR, kb.nl has `#username`/`#password` on one page.

## Current State
- 2026-12-19: owner's real login on the emulator works; holds list loads. If login ever hangs: make the WebView visible (it's 1dp/alpha 0 in `MainActivity.App`) and watch.
- Build needs `JAVA_HOME=~/Android/android-studio/jbr`; compileSdk 37.2 because Compose 1.13 needs 37.1+.

- 2026-12-19: v0.1.0 debug APK published as GitHub Release (APKs are gitignored; attach to releases with `gh release create`).

## Next Step
Test on the real phone (SM-S948B). List is polished; the pickup-deadline field name is still unconfirmed (no ready holds yet). Reference: `~/Documents/Projects/bibliotheekmb-reserveringen/bin/bibliotheekmb`.
