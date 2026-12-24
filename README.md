# bibliotheekmb-app

Android app that shows your reservations at [Bibliotheek Midden-Brabant](https://www.bibliotheekmb.nl) **including your place in the queue (wachtplek)**, which the official library app does not show. You log in once; the app stores your details on the device.

Companion to [bibliotheekmb-reserveringen](https://github.com/DutchProcrastinator/bibliotheekmb-reserveringen), the CLI/bot this is based on.

## Install
Download `bibliotheekmb-<version>.apk` from [Releases](https://github.com/DutchProcrastinator/bibliotheekmb-app/releases) on your phone, open it and allow "install unknown apps" for your browser/file manager. Debug-signed for now.

## Planned features
- One-time login (credentials stored encrypted with the Android Keystore).
- Reservation list with queue position and "ready for pickup".
- Later: home-screen widget and notifications when something changes.

## Tech stack
Kotlin, Jetpack Compose, WebView-based login, WorkManager. Status: login + reservation list implemented, working on the emulator with a real account (v0.1.1).

## How it works
The library site has no public API. After login (Keycloak, via kb.nl) the web app calls `/restapi/patron/<id>/library/I055/hold` with a bearer token and a public `wise_key` header; the app captures those from the site's own requests, like the CLI does with Playwright. Tokens expire after 5 minutes, so the app logs in again with the stored credentials when needed.

## Development
Android Studio + Android SDK (platform 37.2). Use Android Studio's JDK: `export JAVA_HOME=~/Android/android-studio/jbr`. Put `libraryBranch=<number>` in `local.properties` (your branch: the number after `/branch/` in the library site's URLs). Build: `./gradlew assembleDebug`. Install: `adb install -r app/build/outputs/apk/debug/app-debug.apk` (USB debugging on).

Continuity docs for agents/sessions: `AGENTS.md`, `TASKS.md`, `DECISIONS.md`, `HANDOFF.md`.

## License
GPL-3.0-or-later.
