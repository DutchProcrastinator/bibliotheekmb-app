package nl.dutchprocrastinator.bibliotheekmb.auth

import android.annotation.SuppressLint
import android.content.Context
import android.webkit.CookieManager
import android.webkit.JavascriptInterface
import android.webkit.WebResourceRequest
import android.webkit.WebResourceResponse
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.webkit.WebViewCompat
import androidx.webkit.WebViewFeature
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.delay
import kotlinx.coroutines.suspendCancellableCoroutine
import org.json.JSONObject
import kotlin.coroutines.resume

sealed interface LoginResult {
    data class Success(val session: WiseSession) : LoginResult
    data object WrongPassword : LoginResult
    data class Failed(val reason: String) : LoginResult
}

/**
 * Logs in to the library site in a WebView, the same way the Python bot does with Playwright:
 * open "my holds", click the direct-login link, fill the kb.nl form and submit, then capture
 * `wise_key`, `authorization` and the patron id from the web app's own /restapi/ requests.
 */
class LoginWebView(context: Context) {
    val webView = WebView(context)

    private var wiseKey: String? = null
    private var authorization: String? = null
    private var patronId: String? = null
    private var done = CompletableDeferred<Unit>()

    private inner class Bridge {
        @JavascriptInterface
        fun onRequest(url: String, headersJson: String) {
            try {
                val h = JSONObject(headersJson)
                record(url, h.optString("wise_key").ifEmpty { null }, h.optString("authorization").ifEmpty { null })
            } catch (_: Exception) {
            }
        }
    }

    @Synchronized
    private fun record(url: String, key: String?, auth: String?) {
        if (!url.contains("/restapi/")) return
        key?.let { wiseKey = it }
        auth?.let { authorization = it }
        Wise.patronFromUrl(url)?.let { patronId = it }
        if (wiseKey != null && authorization != null && patronId != null) done.complete(Unit)
    }

    init {
        setup()
    }

    @SuppressLint("SetJavaScriptEnabled")
    private fun setup() {
        CookieManager.getInstance().setAcceptCookie(true)
        webView.settings.javaScriptEnabled = true
        webView.settings.domStorageEnabled = true
        webView.addJavascriptInterface(Bridge(), "BibBridge")
        if (WebViewFeature.isFeatureSupported(WebViewFeature.DOCUMENT_START_SCRIPT)) {
            WebViewCompat.addDocumentStartJavaScript(webView, HOOK_JS, setOf(Wise.SITE))
        }
        webView.webViewClient = object : WebViewClient() {
            // Second source: Chromium passes most request headers here too.
            override fun shouldInterceptRequest(view: WebView, request: WebResourceRequest): WebResourceResponse? {
                val h = request.requestHeaders.mapKeys { it.key.lowercase() }
                record(request.url.toString(), h["wise_key"], h["authorization"])
                return null
            }
        }
    }

    /** Runs the whole login; must be called on the main thread. */
    suspend fun login(creds: Credentials, timeoutMs: Long = 45_000): LoginResult {
        synchronized(this) { wiseKey = null; authorization = null; patronId = null; done = CompletableDeferred() }
        webView.loadUrl(Wise.HOLDS_PAGE)
        val user = JSONObject.quote(creds.username)
        val pass = JSONObject.quote(creds.password)
        val deadline = System.currentTimeMillis() + timeoutMs
        while (System.currentTimeMillis() < deadline) {
            if (done.isCompleted) {
                return synchronized(this) { LoginResult.Success(WiseSession(wiseKey!!, authorization!!, patronId!!)) }
            }
            when (eval("($STEP_JS)($user, $pass)")) {
                "\"wrong_password\"" -> return LoginResult.WrongPassword
                else -> Unit
            }
            delay(500)
        }
        return LoginResult.Failed(
            when {
                wiseKey == null -> "De bibliotheeksite reageert niet"
                else -> "Inloggen duurde te lang"
            }
        )
    }

    /** The current page state, for debugging: host only, no query (may hold auth codes). */
    fun currentHost(): String = webView.url?.let { android.net.Uri.parse(it).host } ?: "-"

    private suspend fun eval(js: String): String = suspendCancellableCoroutine { cont ->
        webView.evaluateJavascript(js) { cont.resume(it ?: "null") }
    }

    fun destroy() = webView.destroy()

    private companion object {
        /** Wraps fetch/XHR before the site's scripts run, so we see the headers its app sets. */
        val HOOK_JS = """
            (function () {
              if (window.__bibHook) return; window.__bibHook = 1;
              function rep(url, h) {
                try { url = new URL(url, location.href).href; if (url.indexOf('/restapi/') < 0) return;
                      BibBridge.onRequest(url, JSON.stringify(h)); } catch (e) {}
              }
              function norm(src, h) {
                if (!src) return;
                if (typeof Headers !== 'undefined' && src instanceof Headers) src.forEach(function (v, k) { h[k.toLowerCase()] = v; });
                else if (Array.isArray(src)) src.forEach(function (p) { h[String(p[0]).toLowerCase()] = p[1]; });
                else for (var k in src) h[k.toLowerCase()] = src[k];
              }
              var of = window.fetch;
              if (of) window.fetch = function (input, init) {
                try { var h = {}; norm(input && input.headers, h); norm(init && init.headers, h);
                      rep(typeof input === 'string' ? input : (input && input.url), h); } catch (e) {}
                return of.apply(this, arguments);
              };
              var P = XMLHttpRequest.prototype, oo = P.open, os = P.setRequestHeader, osend = P.send;
              P.open = function (m, u) { this.__u = u; this.__h = {}; return oo.apply(this, arguments); };
              P.setRequestHeader = function (k, v) { if (this.__h) this.__h[k.toLowerCase()] = v; return os.apply(this, arguments); };
              P.send = function () { rep(this.__u, this.__h || {}); return osend.apply(this, arguments); };
            })();
        """.trimIndent()

        /** One step of the login form automation; safe to run repeatedly. Returns a state string. */
        val STEP_JS = """
            function (user, pass) {
              if (document.querySelector('.ulp-input-error-message, #error-element-password')) return 'wrong_password';
              var u = document.querySelector('#username'), p = document.querySelector('#password');
              if (u && p) {
                if (window.__bibSubmitted) return 'submitted';
                var set = Object.getOwnPropertyDescriptor(HTMLInputElement.prototype, 'value').set;
                [[u, user], [p, pass]].forEach(function (x) {
                  set.call(x[0], x[1]);
                  x[0].dispatchEvent(new Event('input', { bubbles: true }));
                  x[0].dispatchEvent(new Event('change', { bubbles: true }));
                });
                window.__bibSubmitted = 1;
                var f = p.form;
                // Submit like pressing Enter: via the form's first submit button, so Auth0 gets action=default.
                var btn = f && f.querySelector('button[type=submit], input[type=submit]');
                if (f && f.requestSubmit) f.requestSubmit(btn || undefined); else if (btn) btn.click();
                return 'submitted';
              }
              if (!window.__bibClicked) {
                var it = document.evaluate("//*[contains(text(),'Klik hier om direct in te loggen')]", document, null,
                  XPathResult.FIRST_ORDERED_NODE_TYPE, null).singleNodeValue;
                if (it) { window.__bibClicked = 1; it.click(); return 'clicked'; }
              }
              return 'waiting';
            }
        """.trimIndent()
    }
}
