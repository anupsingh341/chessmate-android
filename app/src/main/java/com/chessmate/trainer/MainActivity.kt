package com.chessmate.trainer

import android.app.Activity
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.webkit.CookieManager
import android.webkit.WebChromeClient
import android.webkit.WebResourceError
import android.webkit.WebResourceRequest
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.Button
import android.widget.FrameLayout
import android.widget.LinearLayout
import android.widget.ProgressBar
import android.widget.TextView
import android.widget.Toast

class MainActivity : Activity() {

    private val homeUrl = "https://chessmate-app.base44.app/"
    private val handler = Handler(Looper.getMainLooper())

    private lateinit var container: FrameLayout
    private lateinit var progress: ProgressBar
    private lateinit var statusText: TextView
    private lateinit var retryButton: Button
    private var webView: WebView? = null

    private var retryCount = 0
    private var loadGeneration = 0
    private var pageLoaded = false
    private var isShowingError = false

    private val maxRetries = 4
    private val loadTimeoutMs = 30_000L
    private val blankCheckDelayMs = 3_000L

    private val timeoutRunnable = Runnable {
        if (!pageLoaded) retryOrShowError("The page is taking too long to load.")
    }

    private val blankCheckRunnable = Runnable {
        checkForVisiblePage()
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        buildScreen()
        createWebView()
        loadHomePage()
    }

    private fun buildScreen() {
        container = FrameLayout(this)
        container.setBackgroundColor(0xFFFFFFFF.toInt())

        progress = ProgressBar(this, null, android.R.attr.progressBarStyleHorizontal)
        progress.isIndeterminate = true

        val errorPanel = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setPadding(36, 36, 36, 36)
            visibility = View.GONE
            setBackgroundColor(0xFFFFFFFF.toInt())
        }

        statusText = TextView(this).apply {
            text = "ChessMate could not load. Check your internet connection and try again."
            textSize = 16f
            gravity = Gravity.CENTER
            setTextColor(0xFF222222.toInt())
        }

        retryButton = Button(this).apply {
            text = "Try Again"
            setOnClickListener {
                retryCount = 0
                isShowingError = false
                errorPanel.visibility = View.GONE
                loadHomePage()
            }
        }

        errorPanel.addView(statusText, LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT
        ))
        errorPanel.addView(retryButton, LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT
        ).apply { topMargin = 18 })

        container.addView(progress, FrameLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, 8, Gravity.TOP
        ))
        container.addView(errorPanel, FrameLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT
        ).apply { topMargin = 8 })

        // Keep the error panel accessible to the retry handler.
        container.tag = errorPanel
        setContentView(container)
    }

    private fun createWebView() {
        val view = WebView(this)
        view.setBackgroundColor(0xFFFFFFFF.toInt())

        val settings = view.settings
        settings.javaScriptEnabled = true
        settings.domStorageEnabled = true
        settings.databaseEnabled = true
        settings.loadsImagesAutomatically = true
        settings.javaScriptCanOpenWindowsAutomatically = true
        settings.allowFileAccess = false
        settings.allowContentAccess = true
        settings.mixedContentMode = WebSettings.MIXED_CONTENT_COMPATIBILITY_MODE
        settings.cacheMode = WebSettings.LOAD_DEFAULT
        settings.userAgentString = settings.userAgentString + " ChessMateAndroid/2.0"

        CookieManager.getInstance().setAcceptCookie(true)
        CookieManager.getInstance().setAcceptThirdPartyCookies(view, true)

        view.webChromeClient = WebChromeClient()
        view.webViewClient = object : WebViewClient() {
            override fun onPageStarted(view: WebView?, url: String?, favicon: android.graphics.Bitmap?) {
                super.onPageStarted(view, url, favicon)
                pageLoaded = false
                isShowingError = false
                progress.visibility = View.VISIBLE
                hideErrorPanel()
                handler.removeCallbacks(timeoutRunnable)
                handler.removeCallbacks(blankCheckRunnable)
                handler.postDelayed(timeoutRunnable, loadTimeoutMs)
            }

            override fun onPageFinished(view: WebView?, url: String?) {
                super.onPageFinished(view, url)
                handler.removeCallbacks(timeoutRunnable)
                // Base44 is a JavaScript app. Allow its client-side app to finish rendering.
                handler.removeCallbacks(blankCheckRunnable)
                handler.postDelayed(blankCheckRunnable, blankCheckDelayMs)
            }

            override fun onReceivedError(
                view: WebView?,
                request: WebResourceRequest?,
                error: WebResourceError?
            ) {
                super.onReceivedError(view, request, error)
                if (request?.isForMainFrame == true) {
                    retryOrShowError("Unable to connect. Please check your internet connection.")
                }
            }

            override fun onRenderProcessGone(view: WebView?, detail: android.webkit.RenderProcessGoneDetail?): Boolean {
                // A crashed WebView renderer must be removed and replaced with a fresh instance.
                replaceWebView()
                retryCount = 0
                handler.postDelayed({ loadHomePage() }, 500)
                return true
            }
        }

        webView = view
        val errorPanel = container.tag as View
        container.removeView(errorPanel)
        container.addView(view, 0, FrameLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT
        ))
        container.addView(errorPanel, FrameLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT
        ).apply { topMargin = 8 })
        progress.bringToFront()
    }

    private fun replaceWebView() {
        handler.removeCallbacks(timeoutRunnable)
        handler.removeCallbacks(blankCheckRunnable)
        val old = webView
        if (old != null) {
            container.removeView(old)
            old.stopLoading()
            old.webViewClient = WebViewClient()
            old.destroy()
        }
        webView = null
        createWebView()
    }

    private fun loadHomePage() {
        loadGeneration++
        pageLoaded = false
        isShowingError = false
        hideErrorPanel()
        progress.visibility = View.VISIBLE
        handler.removeCallbacks(timeoutRunnable)
        handler.removeCallbacks(blankCheckRunnable)
        webView?.loadUrl(homeUrl)
    }

    private fun checkForVisiblePage() {
        val current = webView ?: return
        current.evaluateJavascript(
            "(function(){var b=document.body; return !!(document.documentElement && b && (b.children.length>0 || b.innerText.trim().length>0 || document.documentElement.scrollHeight>100));})()"
        ) { result ->
            val visible = result == "true"
            if (visible) {
                pageLoaded = true
                retryCount = 0
                progress.visibility = View.GONE
                hideErrorPanel()
            } else {
                retryOrShowError("The page opened but did not display correctly.")
            }
        }
    }

    private fun retryOrShowError(message: String) {
        if (pageLoaded || isShowingError) return
        handler.removeCallbacks(timeoutRunnable)
        handler.removeCallbacks(blankCheckRunnable)

        if (retryCount < maxRetries) {
            retryCount++
            progress.visibility = View.VISIBLE
            val delay = (1_000L * retryCount).coerceAtMost(4_000L)
            handler.postDelayed({
                if (!isFinishing) webView?.loadUrl(homeUrl)
            }, delay)
        } else {
            progress.visibility = View.GONE
            statusText.text = "$message\n\nTap Try Again when your connection is ready."
            showErrorPanel()
        }
    }

    private fun showErrorPanel() {
        isShowingError = true
        (container.tag as? View)?.visibility = View.VISIBLE
    }

    private fun hideErrorPanel() {
        (container.tag as? View)?.visibility = View.GONE
    }

    override fun onBackPressed() {
        val current = webView
        if (current != null && current.canGoBack()) {
            current.goBack()
        } else {
            super.onBackPressed()
        }
    }

    override fun onDestroy() {
        handler.removeCallbacksAndMessages(null)
        webView?.let {
            it.stopLoading()
            it.destroy()
        }
        webView = null
        super.onDestroy()
    }
}
