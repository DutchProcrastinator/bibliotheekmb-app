# DECISIONS.md — Architecture Decision Log

[2026-12-14] Native Android (Kotlin + Compose) — chosen over Capacitor/PWA; owner wants a real app and widget/notification support.
[2026-12-14] Log in through a WebView and capture the site's own headers — no public API exists; same approach as the Python bot.
[2026-12-14] Store username/password encrypted on the device — refresh token only lasts 30 min and the SSO session 10 h, so unattended re-login needs them.
[2026-12-14] Scope v1: one-time login, reservation list with queue position, pull-to-refresh. v2: widget and change notifications (hourly WorkManager check).
