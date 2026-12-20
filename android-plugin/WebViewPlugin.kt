package com.yafi.igcreator

import android.annotation.SuppressLint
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

        activity?.runOnUiThread {
            try {
                val act = activity
                if (act == null) {
                    call.reject("No activity")
                    return@runOnUiThread
                }

                webView?.let { old ->
                    (old.parent as? ViewGroup)?.removeView(old)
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

                val root = act.findViewById<ViewGroup>(android.R.id.content)
                root.addView(wv)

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
        activity?.runOnUiThread {
            try {
                webView?.let { wv ->
                    (wv.parent as? ViewGroup)?.removeView(wv)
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
