package vn.vpmed.tivi

import android.annotation.SuppressLint
import android.graphics.Color
import android.os.Bundle
import android.view.KeyEvent
import android.view.View
import android.view.WindowManager
import android.webkit.CookieManager
import android.webkit.WebChromeClient
import android.webkit.WebResourceError
import android.webkit.WebResourceRequest
import android.webkit.WebResourceResponse
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.FrameLayout
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat

class MainActivity : AppCompatActivity() {

    private lateinit var webView: WebView
    private lateinit var fullscreenContainer: FrameLayout
    private var customView: View? = null
    private var customViewCallback: WebChromeClient.CustomViewCallback? = null
    private var lastBackAt = 0L

    @SuppressLint("SetJavaScriptEnabled")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Giu man hinh luon sang tren tivi sanh cho benh vien
        window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        hideSystemBars()

        val root = FrameLayout(this).apply {
            setBackgroundColor(Color.parseColor("#09090B"))
        }

        webView = WebView(this).apply {
            setBackgroundColor(Color.parseColor("#09090B"))
            isFocusable = true
            isFocusableInTouchMode = true
            keepScreenOn = true
        }

        fullscreenContainer = FrameLayout(this).apply {
            setBackgroundColor(Color.BLACK)
            visibility = View.GONE
        }

        root.addView(
            webView,
            FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT,
                FrameLayout.LayoutParams.MATCH_PARENT
            )
        )
        root.addView(
            fullscreenContainer,
            FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT,
                FrameLayout.LayoutParams.MATCH_PARENT
            )
        )
        setContentView(root)

        val settings = webView.settings
        settings.javaScriptEnabled = true
        settings.domStorageEnabled = true
        settings.databaseEnabled = true
        settings.mediaPlaybackRequiresUserGesture = false
        settings.mixedContentMode = WebSettings.MIXED_CONTENT_ALWAYS_ALLOW
        settings.loadWithOverviewMode = true
        settings.useWideViewPort = true
        settings.builtInZoomControls = false
        settings.displayZoomControls = false
        settings.cacheMode = WebSettings.LOAD_DEFAULT
        settings.userAgentString =
            "${settings.userAgentString} VPMED-TIVI-AndroidTV/1.0"

        CookieManager.getInstance().setAcceptCookie(true)
        CookieManager.getInstance().setAcceptThirdPartyCookies(webView, true)

        webView.webViewClient = object : WebViewClient() {
            override fun shouldOverrideUrlLoading(
                view: WebView?,
                request: WebResourceRequest?
            ): Boolean = false

            // Mat mang / server chua chay: hien trang bao loi va tu thu lai, khong de
            // man hinh loi mac dinh cua Chrome (khong bam duoc bang remote).
            override fun onReceivedError(
                view: WebView?,
                request: WebResourceRequest?,
                error: WebResourceError?
            ) {
                super.onReceivedError(view, request, error)
                if (request?.isForMainFrame == true) showOfflinePage()
            }

            override fun onReceivedHttpError(
                view: WebView?,
                request: WebResourceRequest?,
                errorResponse: WebResourceResponse?
            ) {
                super.onReceivedHttpError(view, request, errorResponse)
                if (request?.isForMainFrame == true && (errorResponse?.statusCode ?: 0) >= 500) {
                    showOfflinePage()
                }
            }
        }

        webView.webChromeClient = object : WebChromeClient() {
            override fun onShowCustomView(view: View?, callback: CustomViewCallback?) {
                if (customView != null) {
                    callback?.onCustomViewHidden()
                    return
                }
                customView = view
                customViewCallback = callback
                fullscreenContainer.addView(view)
                fullscreenContainer.visibility = View.VISIBLE
                webView.visibility = View.GONE
                hideSystemBars()
            }

            override fun onHideCustomView() {
                if (customView == null) return
                fullscreenContainer.removeView(customView)
                customView = null
                fullscreenContainer.visibility = View.GONE
                webView.visibility = View.VISIBLE
                customViewCallback?.onCustomViewHidden()
                customViewCallback = null
                hideSystemBars()
            }
        }

        if (savedInstanceState == null) {
            webView.loadUrl(BuildConfig.VPMED_WEB_URL)
        } else {
            webView.restoreState(savedInstanceState)
        }
    }

    private fun showOfflinePage() {
        val url = BuildConfig.VPMED_WEB_URL
        val html = """
            <html><body style="margin:0;background:#09090B;color:#F4F4F5;font-family:sans-serif;
            display:flex;align-items:center;justify-content:center;height:100vh;text-align:center">
            <div><h1 style="color:#FF6900">VPMED-TIVI</h1>
            <p style="font-size:28px">Khong ket noi duoc may chu. Dang tu thu lai...</p>
            <p style="font-size:18px;opacity:.6">$url</p></div>
            <script>setTimeout(function(){location.href='$url';},5000);</script>
            </body></html>
        """.trimIndent()
        webView.loadDataWithBaseURL(url, html, "text/html", "UTF-8", null)
    }

    private fun hideSystemBars() {
        WindowCompat.setDecorFitsSystemWindows(window, false)
        val controller = WindowInsetsControllerCompat(window, window.decorView)
        controller.hide(WindowInsetsCompat.Type.systemBars())
        controller.systemBarsBehavior =
            WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
    }

    override fun dispatchKeyEvent(event: KeyEvent): Boolean {
        if (event.action == KeyEvent.ACTION_DOWN && event.keyCode == KeyEvent.KEYCODE_BACK) {
            if (customView != null) {
                webView.webChromeClient?.onHideCustomView()
                return true
            }
            // Gui phim Escape de web app tu dong player / ban phim ao / drawer.
            // Neu khong co player toan man hinh dang mo thi bam Back 2 lan (trong 2 giay) de thoat.
            webView.evaluateJavascript(
                """
                (function(){
                  var open = !!document.querySelector('[data-fullscreen-overlay]');
                  window.dispatchEvent(new KeyboardEvent('keydown',{key:'Escape',bubbles:true}));
                  return open;
                })();
                """.trimIndent()
            ) { overlayWasOpen ->
                if (overlayWasOpen == "true") {
                    lastBackAt = 0L
                    return@evaluateJavascript
                }
                val now = System.currentTimeMillis()
                if (now - lastBackAt < 2000L) {
                    finish()
                } else {
                    lastBackAt = now
                    Toast.makeText(this, "Nhan Back lan nua de thoat", Toast.LENGTH_SHORT).show()
                }
            }
            return true
        }
        return super.dispatchKeyEvent(event)
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        webView.saveState(outState)
    }

    override fun onResume() {
        super.onResume()
        webView.onResume()
        hideSystemBars()
    }

    override fun onPause() {
        webView.onPause()
        super.onPause()
    }

    override fun onDestroy() {
        webView.destroy()
        super.onDestroy()
    }
}
