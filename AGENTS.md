# AGENTS.md — bibliotheekmb-app

Android app (Kotlin + Jetpack Compose) that shows your reservations and queue position (wachtplek) at Bibliotheek Midden-Brabant, which the official app cannot do. Owner is new to Android: explain steps briefly.

## Cold start
- Read `HANDOFF.md` (if present), `TASKS.md`, `DECISIONS.md` before exploring or editing.
- Reference implementation of login + API calls: `~/Documents/Projects/home/bibliotheekmb-reserveringen/bin/bibliotheekmb` (Python/Playwright). Port its logic, don't reinvent it.

## State sync
- Verify the build (and tests) works before and after changes.
- Keep `TASKS.md`, `DECISIONS.md`, `README.md`, `HANDOFF.md` current.
- Keep this file under 60 lines and `HANDOFF.md` under 40.

## Stack and standards
- Kotlin, Jetpack Compose, Gradle (Kotlin DSL), WorkManager for background checks.
- Login: hidden/visible WebView against `middenbrabant.hostedwise.nl`; capture `authorization` + `wise_key` headers from the site's own `/restapi/` requests.
- Credentials: Android Keystore / EncryptedSharedPreferences only. Never log or commit tokens, passwords or patron ids.
- Access token lives 5 min, refresh token 30 min, SSO session max 10 h: re-login with stored credentials when needed.
- Android SDK at `~/Android/Sdk`, Android Studio at `~/Android/android-studio`.

## Verification
- `./gradlew assembleDebug` (once the project exists); `./gradlew test`.
- adb is in PATH (`~/.bashrc`). Wireless debugging: port changes after wifi/phone restart, re-run `adb connect <ip>:<port>`.
- Emulator (no phone needed): AVD `Medium_Phone_API_37.0`; start `~/Android/Sdk/emulator/emulator -avd Medium_Phone_API_37.0` in background, `adb wait-for-device`, install, screenshot with `adb exec-out screencap -p > /tmp/s.png`.
- Release: bump `versionName`/`versionCode` in `app/build.gradle.kts`, build, then `gh release create vX.Y.Z` without the APK. Never publish or commit APKs: they contain the owner's branch number.
- Install on phone: `adb install -r app/build/outputs/apk/debug/app-debug.apk`.

## Git
- Small atomic commits after verified changes; `git push` to `origin` (main) without asking.
- `local.properties` must contain `libraryBranch=<number>` (the owner's branch; built into the APK, so APKs reveal it).
- Never commit `local.properties`, keystores, credentials.
