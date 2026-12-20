package com.yafi.igcreator

import android.annotation.SuppressLint
import android.os.Handler
import android.os.Looper
import android.view.ViewGroup
import android.webkit.CookieManager
import android.webkit.WebChromeClient
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.FrameLayout
import com.getcapacitor.JSObject
import com.getcapacitor.Plugin
import com.getcapacitor.PluginCall
import com.getcapacitor.PluginMethod
import com.getcapacitor.annotation.CapacitorPlugin

@CapacitorPlugin(name = "WebViewPlugin")
class WebViewPlugin : Plugin() {

    private var webView: WebView? = null

    @SuppressLint("SetJavaScriptEnabled")
    @PluginMethod
    fun open(call: PluginCall) {
        val url = call.getString("url") ?: "https://www.instagram.com/"
        val ua = call.getString("userAgent")

        val act = activity
        if (act == null) {
            call.reject("No activity")
            return
        }

        // Must run on main thread + post to avoid bridge layout conflict
        Handler(Looper.getMainLooper()).post {
            try {
                // remove old webview
                webView?.let { old ->
                    val p = old.parent
                    if (p is ViewGroup) p.removeView(old)
                    old.destroy()
                    webView = null
                }

                val wv = WebView(act)
                wv.layoutParams = FrameLayout.LayoutParams(
                    FrameLayout.LayoutParams.MATCH_PARENT,
                    FrameLayout.LayoutParams.MATCH_PARENT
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

                wv.webViewClient = WebViewClient()
                wv.webChromeClient = WebChromeClient()

                // Add to content root — safely
                val root = act.findViewById<ViewGroup>(android.R.id.content)
                if (root == null) {
                    call.reject("Root view not found")
                    return@post
                }

                root.addView(wv, 0)
                wv.loadUrl(url)
                webView = wv

                val ret = JSObject()
                ret.put("opened", true)
                call.resolve(ret)
            } catch (e: Exception) {
                call.reject("WebView error: ${e.message}")
            }
        }
    }

    @PluginMethod
    fun close(call: PluginCall) {
        Handler(Looper.getMainLooper()).post {
            try {
                webView?.let { wv ->
                    val p = wv.parent
                    if (p is ViewGroup) p.removeView(wv)
                    wv.destroy()
                    webView = null
                }
                call.resolve()
            } catch (e: Exception) {
                call.reject("Close error: ${e.message}")
            }
        }
    }

    @PluginMethod
    fun getCookies(call: PluginCall) {
        try {
            val url = call.getString("url") ?: "https://www.instagram.com/"
            val cm = CookieManager.getInstance()
            val cookies = cm.getCookie(url) ?: ""
            val ret = JSObject()
            ret.put("cookies", cookies)
            ret.put("length", cookies.length)
            call.resolve(ret)
        } catch (e: Exception) {
            call.reject("Cookie error: ${e.message}")
        }
    }
}
