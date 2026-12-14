## Completed
- Scaffolded project continuity docs and initialized the Git repository.
- Researched the auth flow: Keycloak (iam-emea.wise.oclc.org, realm middenbrabant), client `opac-via-external-idp`, access token 5 min, refresh token 30 min, SSO max 10 h; login via kb.nl (Auth0).

## Current State
- Clean working tree on `main`. No Android code yet.
- Android Studio / SDK being installed in `~/Android` (no sudo available to Claude).

## Next Step
Finish the Android toolchain, then create the empty Compose project in this repo (files: `settings.gradle.kts`, `app/build.gradle.kts`, `app/src/main/...`) and run it on the phone.
