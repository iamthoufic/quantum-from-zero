package com.iamthoufic.quantumfromzero

import android.annotation.SuppressLint
import android.content.ActivityNotFoundException
import android.content.Intent
import android.content.pm.ApplicationInfo
import android.graphics.Color
import android.net.Uri
import android.os.Bundle
import android.view.View
import android.view.ViewGroup.LayoutParams.MATCH_PARENT
import android.webkit.WebChromeClient
import android.webkit.WebResourceError
import android.webkit.WebResourceRequest
import android.webkit.WebResourceResponse
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.FrameLayout
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.OnBackPressedCallback
import androidx.activity.enableEdgeToEdge
import androidx.core.graphics.ColorUtils
import androidx.core.view.ViewCompat
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.webkit.WebViewAssetLoader
import androidx.webkit.WebViewCompat
import androidx.webkit.WebViewFeature

/**
 * Shows the bundled "Quantum from Zero" page (assets/web/index.html) in a WebView.
 *
 * The page is served from https://appassets.androidplatform.net through
 * [WebViewAssetLoader], so it has a real https origin: localStorage (progress, theme,
 * font settings) persists across launches and no file:// access is needed. Every
 * other http(s) link opens in the user's browser; nothing else is loaded into the
 * WebView except the optional YouTube embeds, which simply fail offline.
 */
class MainActivity : ComponentActivity() {

    private lateinit var root: FrameLayout
    private lateinit var webView: WebView
    private var fullscreenView: View? = null
    private var fullscreenCallback: WebChromeClient.CustomViewCallback? = null

    private val backCallback = object : OnBackPressedCallback(false) {
        override fun handleOnBackPressed() {
            when {
                fullscreenView != null -> fullscreenCallback?.onCustomViewHidden()
                webView.canGoBack() -> webView.goBack()
            }
        }
    }

    @SuppressLint("SetJavaScriptEnabled")
    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)

        if (applicationInfo.flags and ApplicationInfo.FLAG_DEBUGGABLE != 0) {
            WebView.setWebContentsDebuggingEnabled(true)
        }

        root = FrameLayout(this)
        webView = WebView(this)
        root.addView(webView, FrameLayout.LayoutParams(MATCH_PARENT, MATCH_PARENT))
        setContentView(root)

        // Edge to edge: the window draws behind the system bars, the page does not.
        // The strip behind the bars takes the page's own background colour (see below).
        ViewCompat.setOnApplyWindowInsetsListener(root) { v, insets ->
            val bars = insets.getInsets(
                WindowInsetsCompat.Type.systemBars() or WindowInsetsCompat.Type.displayCutout()
            )
            val ime = insets.getInsets(WindowInsetsCompat.Type.ime())
            if (fullscreenView == null) {
                v.setPadding(bars.left, bars.top, bars.right, maxOf(bars.bottom, ime.bottom))
            }
            WindowInsetsCompat.CONSUMED
        }

        val assetLoader = WebViewAssetLoader.Builder()
            .addPathHandler("/assets/", WebViewAssetLoader.AssetsPathHandler(this))
            .build()

        webView.settings.apply {
            javaScriptEnabled = true
            domStorageEnabled = true
            allowFileAccess = false
            allowContentAccess = false
            // The page only starts a video after a tap on its poster.
            mediaPlaybackRequiresUserGesture = false
            setSupportMultipleWindows(false) // target=_blank comes to shouldOverrideUrlLoading
        }

        webView.webViewClient = object : WebViewClient() {
            override fun shouldInterceptRequest(view: WebView, request: WebResourceRequest): WebResourceResponse? =
                assetLoader.shouldInterceptRequest(request.url)

            override fun shouldOverrideUrlLoading(view: WebView, request: WebResourceRequest): Boolean {
                if (!request.isForMainFrame) return false
                if (request.url.host == APP_HOST) return false
                openExternally(request.url)
                return true
            }

            override fun onReceivedError(view: WebView, request: WebResourceRequest, error: WebResourceError) {
                // Offline (or YouTube unreachable): replace the broken embed with a short note.
                val host = request.url.host.orEmpty()
                if (!request.isForMainFrame && host.contains("youtube")) {
                    view.evaluateJavascript(VIDEO_OFFLINE_JS, null)
                }
            }

            override fun onPageFinished(view: WebView, url: String) {
                view.evaluateJavascript(REPORT_BACKGROUND_JS, null)
            }

            override fun doUpdateVisitedHistory(view: WebView, url: String, isReload: Boolean) {
                updateBackCallback()
            }
        }

        webView.webChromeClient = object : WebChromeClient() {
            override fun onShowCustomView(view: View, callback: CustomViewCallback) {
                if (fullscreenView != null) {
                    callback.onCustomViewHidden(); return
                }
                fullscreenView = view
                fullscreenCallback = callback
                root.setPadding(0, 0, 0, 0)
                root.addView(view, FrameLayout.LayoutParams(MATCH_PARENT, MATCH_PARENT))
                WindowCompat.getInsetsController(window, root).apply {
                    systemBarsBehavior = WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
                    hide(WindowInsetsCompat.Type.systemBars())
                }
                updateBackCallback()
            }

            override fun onHideCustomView() {
                root.removeView(fullscreenView ?: return)
                fullscreenView = null
                fullscreenCallback = null
                WindowCompat.getInsetsController(window, root).show(WindowInsetsCompat.Type.systemBars())
                ViewCompat.requestApplyInsets(root)
                updateBackCallback()
            }
        }

        // The page reports its background colour so the status/navigation bar strip matches
        // every theme. Only the app's own origin may post here (not the YouTube iframes).
        if (WebViewFeature.isFeatureSupported(WebViewFeature.WEB_MESSAGE_LISTENER)) {
            WebViewCompat.addWebMessageListener(webView, "qfzAndroid", setOf("https://$APP_HOST")) { _, message, _, _, _ ->
                parseCssColor(message.data)?.let(::applyBarColour)
            }
        }

        onBackPressedDispatcher.addCallback(this, backCallback)

        if (savedInstanceState == null || webView.restoreState(savedInstanceState) == null) {
            webView.loadUrl(START_URL)
        }
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        webView.saveState(outState)
    }

    override fun onResume() {
        super.onResume()
        webView.onResume()
    }

    override fun onPause() {
        webView.onPause()
        super.onPause()
    }

    override fun onDestroy() {
        root.removeView(webView)
        webView.destroy()
        super.onDestroy()
    }

    private fun updateBackCallback() {
        backCallback.isEnabled = fullscreenView != null || webView.canGoBack()
    }

    private fun openExternally(uri: Uri) {
        val scheme = uri.scheme?.lowercase()
        if (scheme !in setOf("http", "https", "mailto", "tel")) return
        try {
            startActivity(Intent(Intent.ACTION_VIEW, uri).addCategory(Intent.CATEGORY_BROWSABLE))
        } catch (_: ActivityNotFoundException) {
            Toast.makeText(this, R.string.no_browser, Toast.LENGTH_SHORT).show()
        }
    }

    private fun applyBarColour(colour: Int) {
        root.setBackgroundColor(colour)
        val light = ColorUtils.calculateLuminance(colour) > 0.5
        WindowCompat.getInsetsController(window, root).apply {
            isAppearanceLightStatusBars = light
            isAppearanceLightNavigationBars = light
        }
    }

    /** Parses the rgb()/rgba() strings getComputedStyle returns. */
    private fun parseCssColor(css: String?): Int? {
        val nums = Regex("""[\d.]+""").findAll(css ?: return null).map { it.value.toFloat() }.toList()
        if (!css.startsWith("rgb") || nums.size < 3) return null
        val alpha = nums.getOrNull(3) ?: 1f
        if (alpha < 0.5f) return null
        return Color.rgb(nums[0].toInt(), nums[1].toInt(), nums[2].toInt())
    }

    private companion object {
        const val APP_HOST = WebViewAssetLoader.DEFAULT_DOMAIN
        const val START_URL = "https://$APP_HOST/assets/web/index.html"

        /** Posts the page background to the app now and whenever the theme changes. */
        const val REPORT_BACKGROUND_JS = """
(function(){
  if (window.__qfzBars || !window.qfzAndroid) return; window.__qfzBars = 1;
  var last = '';
  function send(){
    var c = getComputedStyle(document.body).backgroundColor;
    if (c && c !== last) { last = c; qfzAndroid.postMessage(c); }
  }
  function soon(){ send(); setTimeout(send, 450); }
  send();
  new MutationObserver(soon).observe(document.documentElement, {attributes: true});
  matchMedia('(prefers-color-scheme: dark)').addEventListener('change', soon);
})();
"""

        const val VIDEO_OFFLINE_JS = """
(function(){
  var p = document.getElementById('player'); if (!p) return;
  var f = p.querySelector('iframe'); if (!f) return;
  f.remove();
  var d = document.createElement('div');
  d.setAttribute('role', 'status');
  d.style.cssText = 'position:absolute;inset:0;display:flex;align-items:center;justify-content:center;' +
    'padding:24px;text-align:center;background:var(--panel,#222);color:var(--ink,#eee);font:inherit;line-height:1.5';
  d.textContent = 'Videos need an internet connection. Everything else in the app works offline.';
  p.appendChild(d);
})();
"""
    }
}
