package com.yafi.igcreator

import android.annotation.SuppressLint
import android.os.Build
import android.view.ViewGroup
import android.webkit.CookieManager
import android.webkit.WebChromeClient
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.FrameLayout
import com.getcapacitor.JSObject
import com.getcapacitor.Plugin
import com.getcapacitor.PluginCall
import com.getcapacitor.PluginMethod
import com.getcapacitor.annotation.CapacitorPlugin

@CapacitorPlugin(name = "ProfileWebView")
class ProfileWebViewPlugin : Plugin() {

    private var webView: WebView? = null
    private val webViews = mutableMapOf<String, WebView>()

    @SuppressLint("SetJavaScriptEnabled")
    @PluginMethod
    fun openWebView(call: PluginCall) {
        val url = call.getString("url") ?: "https://www.instagram.com/"
        val profileId = call.getString("profileId") ?: "default"
        val userAgent = call.getString("userAgent")

        try {
            val activity = activity
            if (activity == null) {
                call.reject("No activity")
                return
            }

            webViews[profileId]?.let { old ->
                (old.parent as? ViewGroup)?.removeView(old)
                old.destroy()
                webViews.remove(profileId)
            }

            val wv = WebView(activity)
            wv.layoutParams = FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT,
                FrameLayout.LayoutParams.MATCH_PARENT
            )

            val settings = wv.settings
            settings.javaScriptEnabled = true
            settings.domStorageEnabled = true
            settings.databaseEnabled = true
            settings.setSupportZoom(true)
            settings.builtInZoomControls = true
            settings.displayZoomControls = false
            settings.useWideViewPort = true
            settings.loadWithOverviewMode = true
            settings.allowFileAccess = true
            settings.allowContentAccess = true
            settings.setSupportMultipleWindows(true)
            settings.javaScriptCanOpenWindowsAutomatically = true
            settings.cacheMode = WebSettings.LOAD_DEFAULT

            if (!userAgent.isNullOrEmpty()) {
                settings.userAgentString = userAgent
            }

            val cookieManager = CookieManager.getInstance()
            cookieManager.setAcceptCookie(true)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
                cookieManager.setAcceptThirdPartyCookies(wv, true)
            }
            cookieManager.flush()

            wv.webViewClient = WebViewClient()
            wv.webChromeClient = WebChromeClient()

            val root = activity.findViewById<ViewGroup>(android.R.id.content)
            root.addView(wv)

            wv.loadUrl(url)
            wv.visibility = WebView.VISIBLE
            webView = wv
            webViews[profileId] = wv

            val ret = JSObject()
            ret.put("opened", true)
            ret.put("profileId", profileId)
            ret.put("url", url)
            call.resolve(ret)
        } catch (e: Exception) {
            call.reject("Failed to open WebView: ${e.message}")
        }
    }

    @PluginMethod
    fun closeWebView(call: PluginCall) {
        val profileId = call.getString("profileId") ?: "default"
        try {
            webViews[profileId]?.let { wv ->
                (wv.parent as? ViewGroup)?.removeView(wv)
                wv.destroy()
                webViews.remove(profileId)
            }
            if (webViews.isEmpty()) {
                webView = null
            }
            val ret = JSObject()
            ret.put("closed", true)
            call.resolve(ret)
        } catch (e: Exception) {
            call.reject("Failed to close WebView: ${e.message}")
        }
    }

    @PluginMethod
    fun getCookies(call: PluginCall) {
        val url = call.getString("url") ?: "https://www.instagram.com/"
        try {
            val cookieManager = CookieManager.getInstance()
            val cookies = cookieManager.getCookie(url) ?: ""
            val ret = JSObject()
            ret.put("cookies", cookies)
            ret.put("length", cookies.length)
            call.resolve(ret)
        } catch (e: Exception) {
            call.reject("Failed to get cookies: ${e.message}")
        }
    }

    @PluginMethod
    fun clearCookies(call: PluginCall) {
        try {
            val cookieManager = CookieManager.getInstance()
            cookieManager.removeAllCookies(null)
            cookieManager.flush()
            val ret = JSObject()
            ret.put("cleared", true)
            call.resolve(ret)
        } catch (e: Exception) {
            call.reject("Failed to clear cookies: ${e.message}")
        }
    }
}
