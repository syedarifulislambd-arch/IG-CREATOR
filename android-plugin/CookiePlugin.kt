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
        try {
            val url = call.getString("url") ?: "https://www.instagram.com/"
            val cm = CookieManager.getInstance()
            cm.setAcceptCookie(true)
            val cookies = cm.getCookie(url) ?: ""
            val ret = JSObject()
            ret.put("cookies", cookies)
            ret.put("length", cookies.length)
            call.resolve(ret)
        } catch (e: Exception) {
            call.reject("err: ${e.message}")
        }
    }

    @PluginMethod
    fun clearCookies(call: PluginCall) {
        try {
            val cm = CookieManager.getInstance()
            cm.removeAllCookies(null)
            cm.flush()
            val ret = JSObject()
            ret.put("cleared", true)
            call.resolve(ret)
        } catch (e: Exception) {
            call.reject("err: ${e.message}")
        }
    }
}
