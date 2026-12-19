# DECISIONS.md — Architecture Decision Log

[2026-12-14] Native Android (Kotlin + Compose) — chosen over Capacitor/PWA; owner wants a real app and widget/notification support.
[2026-12-14] Log in through a WebView and capture the site's own headers — no public API exists; same approach as the Python bot.
[2026-12-14] Store username/password encrypted on the device — refresh token only lasts 30 min and the SSO session 10 h, so unattended re-login needs them.
[2026-12-14] Scope v1: one-time login, reservation list with queue position, pull-to-refresh. v2: widget and change notifications (hourly WorkManager check).
[2026-12-19] minSdk 31 (Android 12) — needed for Material You dynamic colours; owner's phone runs Android 17.
[2026-12-19] Distribute by sideloading (adb/APK), not Google Play — personal use; Play costs $25 and needs a 12-tester/14-day closed test for new personal accounts.
[2026-12-19] Own Keystore AES-GCM wrapper instead of EncryptedSharedPreferences — androidx security-crypto is deprecated.
[2026-12-19] Native Compose login form + hidden WebView that fills kb.nl — one UI, and the same code path re-logs in silently when the 5-min token expires.
[2026-12-19] Capture headers with a document-start JS hook on fetch/XHR (plus shouldInterceptRequest) — the site's Angular app uses XHR; WebView has no request-listener like Playwright.
[2026-12-19] Submit the kb.nl form with requestSubmit(first submit button) — Auth0 needs `action=default` in the form data.
[2026-12-19] Tokens kept in memory only; only username/password are persisted (encrypted).
[2026-12-19] Hold status `IN_TRANSPORT` (what the API sends) = Onderweg; sort ready > in transit > queue position.
[2026-12-19] Follow the landelijke huisstijl (huisstijlhandboek juni 2026): beige #FDE5D0, antraciet #39373A, wit; no orange (logo only, too little contrast); white rounded blocks on beige, pill labels. Replaces Material You dynamic colours.
[2026-12-19] No The Mix font in the app (licensed to VOB members only); system sans with light-weight headings instead.
[2026-12-19] Launcher icon = Bibliotheek logo (owner request, overrides the earlier "no logo" call; logo is VOB-licensed, fine for personal use). Adaptive icon from debibliotheken.nl `logo-bieb.jpg` (232 px, no larger/SVG version found) on white.
