# DECISIONS.md — Architecture Decision Log

[2026-12-14] Native Android (Kotlin + Compose) — chosen over Capacitor/PWA; owner wants a real app and widget/notification support.
[2026-12-14] Log in through a WebView and capture the site's own headers — no public API exists; same approach as the Python bot.
[2026-12-14] Store username/password encrypted on the device — refresh token only lasts 30 min and the SSO session 10 h, so unattended re-login needs them.
[2026-12-14] Scope v1: one-time login, reservation list with queue position, pull-to-refresh. v2: widget and change notifications (hourly WorkManager check).
[2026-12-19] minSdk 31 (Android 12) — needed for Material You dynamic colours; owner's phone runs Android 17.
[2026-12-19] Distribute by sideloading (adb/APK), not Google Play — personal use; Play costs $25 and needs a 12-tester/14-day closed test for new personal accounts.
