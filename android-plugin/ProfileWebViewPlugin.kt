package com.yafi.igcreator

import android.content.Intent
import android.net.Uri
import android.webkit.CookieManager
import com.getcapacitor.JSObject
import com.getcapacitor.Plugin
import com.getcapacitor.PluginCall
import com.getcapacitor.PluginMethod
import com.getcapacitor.annotation.CapacitorPlugin

@CapacitorPlugin(name = "ProfileWebView")
class ProfileWebViewPlugin : Plugin() {

    @PluginMethod
    fun openWebView(call: PluginCall) {
        val url = call.getString("url") ?: "https://www.instagram.com/"
        val profileId = call.getString("profileId") ?: "default"

        try {
            val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url))
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            activity?.startActivity(intent)

            val ret = JSObject()
            ret.put("opened", true)
            ret.put("profileId", profileId)
            ret.put("url", url)
            ret.put("mode", "external_browser")
            call.resolve(ret)
        } catch (e: Exception) {
            call.reject("Failed to open: ${e.message}")
        }
    }

    @PluginMethod
    fun closeWebView(call: PluginCall) {
        val ret = JSObject()
        ret.put("closed", true)
        call.resolve(ret)
    }

    @PluginMethod
    fun getCookies(call: PluginCall) {
        val url = call.getString("url") ?: "https://www.instagram.com/"
        try {
            val cookieManager = CookieManager.getInstance()
            cookieManager.setAcceptCookie(true)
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
