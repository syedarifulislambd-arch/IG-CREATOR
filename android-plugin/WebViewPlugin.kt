package com.yafi.igcreator

import android.content.Intent
import com.getcapacitor.JSObject
import com.getcapacitor.Plugin
import com.getcapacitor.PluginCall
import com.getcapacitor.PluginMethod
import com.getcapacitor.annotation.CapacitorPlugin

@CapacitorPlugin(name = "WebViewPlugin")
class WebViewPlugin : Plugin() {

    @PluginMethod
    fun open(call: PluginCall) {
        val url = call.getString("url") ?: "https://www.instagram.com/"
        val ua = call.getString("userAgent")

        try {
            val intent = Intent(activity, WebViewActivity::class.java)
            intent.putExtra("url", url)
            if (!ua.isNullOrEmpty()) intent.putExtra("userAgent", ua)
            activity?.startActivity(intent)

            val ret = JSObject()
            ret.put("opened", true)
            call.resolve(ret)
        } catch (e: Exception) {
            call.reject("Failed to open WebViewActivity: ${e.message}")
        }
    }

    @PluginMethod
    fun close(call: PluginCall) {
        val ret = JSObject()
        ret.put("closed", true)
        call.resolve(ret)
    }

    @PluginMethod
    fun getCookies(call: PluginCall) {
        val url = call.getString("url") ?: "https://www.instagram.com/"
        try {
            val cm = android.webkit.CookieManager.getInstance()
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
