package com.yafi.igcreator

import android.webkit.CookieManager
import com.getcapacitor.JSObject
import com.getcapacitor.Plugin
import com.getcapacitor.PluginCall
import com.getcapacitor.PluginMethod
import com.getcapacitor.annotation.CapacitorPlugin

@CapacitorPlugin(name = "CookiePlugin")
class CookiePlugin : Plugin() {

    @PluginMethod
    fun getCookies(call: PluginCall) {
        val url = call.getString("url") ?: "https://www.instagram.com/"
        try {
            val cookieManager = CookieManager.getInstance()
            cookieManager.setAcceptCookie(true)
            val cookies = cookieManager.getCookie(url) ?: ""
            val ret = JSObject()
            ret.put("cookies", cookies)
            ret.put("url", url)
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
