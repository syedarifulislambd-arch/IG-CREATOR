package com.yafi.igcreator

import android.annotation.SuppressLint
import android.os.Bundle
import android.view.KeyEvent
import android.webkit.CookieManager
import android.webkit.WebChromeClient
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.ImageButton
import android.widget.LinearLayout
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity

class WebViewActivity : AppCompatActivity() {

    private var webView: WebView? = null
    private var urlText: TextView? = null

    @SuppressLint("SetJavaScriptEnabled")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val url = intent.getStringExtra("url") ?: "https://www.instagram.com/"
        val ua = intent.getStringExtra("userAgent")

        val root = LinearLayout(this)
        root.orientation = LinearLayout.VERTICAL
        root.setBackgroundColor(0xFF0A0A0A.toInt())

        // TOP BAR
        val topBar = LinearLayout(this)
        topBar.orientation = LinearLayout.HORIZONTAL
        topBar.setBackgroundColor(0xFF121212.toInt())
        topBar.setPadding(16, 16, 16, 16)

        urlText = TextView(this)
        urlText?.text = "Instagram"
        urlText?.setTextColor(0xFFE8E8E8.toInt())
        urlText?.textSize = 15f
        urlText?.layoutParams = LinearLayout.LayoutParams(
            0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f
        )
        topBar.addView(urlText)

        val refreshBtn = ImageButton(this)
        refreshBtn.setImageResource(android.R.drawable.ic_menu_rotate)
        refreshBtn.setBackgroundColor(0x00000000)
        refreshBtn.setOnClickListener { webView?.reload() }
        topBar.addView(refreshBtn)

        root.addView(topBar, LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT,
            LinearLayout.LayoutParams.WRAP_CONTENT
        ))

        // WEBVIEW
        val wv = WebView(this)
        wv.layoutParams = LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT, 0, 1f
        )

        val s = wv.settings
        s.javaScriptEnabled = true
        s.domStorageEnabled = true
        s.databaseEnabled = true
        s.useWideViewPort = true
        s.loadWithOverviewMode = true
        s.allowFileAccess = true
        s.allowContentAccess = true
        s.setSupportMultipleWindows(true)
        s.javaScriptCanOpenWindowsAutomatically = true
        if (!ua.isNullOrEmpty()) s.userAgentString = ua

        val cm = CookieManager.getInstance()
        cm.setAcceptCookie(true)
        cm.setAcceptThirdPartyCookies(wv, true)
        cm.flush()

        wv.webViewClient = object : WebViewClient() {
            override fun onPageFinished(view: WebView?, url: String?) {
                super.onPageFinished(view, url)
                urlText?.text = url?.let { extractDomain(it) } ?: "Instagram"
            }
        }
        wv.webChromeClient = WebChromeClient()
        wv.loadUrl(url)
        webView = wv

        root.addView(wv)

        // BOTTOM NAV
        val bottomNav = LinearLayout(this)
        bottomNav.orientation = LinearLayout.HORIZONTAL
        bottomNav.setBackgroundColor(0xFF121212.toInt())
        bottomNav.setPadding(8, 8, 8, 8)

        val backBtn = makeNavBtn(android.R.drawable.ic_media_previous) {
            if (webView?.canGoBack() == true) webView?.goBack()
            else finish()
        }
        val forwardBtn = makeNavBtn(android.R.drawable.ic_media_next) {
            if (webView?.canGoForward() == true) webView?.goForward()
        }
        val homeBtn = makeNavBtn(android.R.drawable.ic_menu_compass) {
            webView?.loadUrl("https://www.instagram.com/")
        }
        val tabsBtn = makeNavBtn(android.R.drawable.ic_menu_agenda) {
            // single tab
        }
        val menuBtn = makeNavBtn(android.R.drawable.ic_menu_more) {
            finish()
        }

        listOf(backBtn, forwardBtn, homeBtn, tabsBtn, menuBtn).forEach { btn ->
            btn.layoutParams = LinearLayout.LayoutParams(
                0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f
            )
            bottomNav.addView(btn)
        }

        root.addView(bottomNav, LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT,
            LinearLayout.LayoutParams.WRAP_CONTENT
        ))

        setContentView(root)
    }

    private fun makeNavBtn(iconRes: Int, onClick: () -> Unit): ImageButton {
        val btn = ImageButton(this)
        btn.setImageResource(iconRes)
        btn.setBackgroundColor(0x00000000)
        btn.setOnClickListener { onClick() }
        return btn
    }

    private fun extractDomain(url: String): String {
        return try {
            val host = java.net.URI(url).host ?: url
            host.removePrefix("www.")
        } catch (e: Exception) {
            url
        }
    }

    override fun onKeyDown(keyCode: Int, event: KeyEvent?): Boolean {
        if (keyCode == KeyEvent.KEYCODE_BACK) {
            if (webView?.canGoBack() == true) {
                webView?.goBack()
                return true
            }
            finish()
        }
        return super.onKeyDown(keyCode, event)
    }
}
