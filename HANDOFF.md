## Completed
- Scaffolded project docs and public GitHub repo (DutchProcrastinator/bibliotheekmb-app); no app code yet.
- Researched auth: Keycloak (iam-emea.wise.oclc.org, realm middenbrabant), client `opac-via-external-idp`, access token 5 min, refresh 30 min, SSO max 10 h, login via kb.nl (Auth0). Passwords must be stored on device for re-login.
- Installed Android Studio (`~/Android/android-studio`), SDK (`~/Android/Sdk`: platform 37, build-tools 36.0.0), adb added to PATH in `~/.bashrc`.
- Phone SM-S948B (Android 17) works over USB and wireless debugging (was 192.168.0.162:37045).

## Current State
- Clean working tree on `main`, pushed. Nothing built yet.
- Android Studio not yet used to create a project.

## Next Step
Create the empty Compose project in this repo (via Android Studio or by hand: `settings.gradle.kts`, `app/build.gradle.kts`, `app/src/main/`), build with `./gradlew assembleDebug` and run it on the phone. Reference logic: `~/Documents/Projects/bibliotheekmb-reserveringen/bin/bibliotheekmb`.
