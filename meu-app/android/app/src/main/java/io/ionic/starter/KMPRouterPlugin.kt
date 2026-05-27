package io.ionic.starter

import android.app.Activity
import android.content.Intent
import com.getcapacitor.*
import com.getcapacitor.annotation.CapacitorPlugin

@CapacitorPlugin(name = "KMPRouter")
@Suppress("DEPRECATION")
class KMPRouterPlugin : Plugin() {

    private var pendingCall: PluginCall? = null

    @PluginMethod
    fun navigateTo(call: PluginCall) {
        pendingCall = call
        val route = call.getString("route") ?: "/"
        val params = call.getObject("params")?.toString() ?: "{}"

        val intent = Intent(context, KMPRouterActivity::class.java).apply {
            putExtra("route", route)
            putExtra("params", params)
        }
        startActivityForResult(call, intent, REQUEST_CODE)
    }

    @Suppress("DEPRECATION", "OVERRIDE_DEPRECATION")
    override fun handleOnActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.handleOnActivityResult(requestCode, resultCode, data)
        if (requestCode != REQUEST_CODE) return

        val call = pendingCall ?: return
        pendingCall = null

        if (resultCode == Activity.RESULT_OK) {
            val json = data?.getStringExtra("result") ?: "{}"
            val js = JSObject(json)
            call.resolve(JSObject().apply {
                put("completed", true)
                put("data", js)
            })
        } else {
            call.resolve(JSObject().apply {
                put("completed", false)
            })
        }
    }

    companion object {
        private const val REQUEST_CODE = 1001
    }
}