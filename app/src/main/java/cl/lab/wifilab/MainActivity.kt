package cl.lab.wifilab

import android.Manifest
import android.app.Activity
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.pm.PackageManager
import android.location.LocationManager
import android.net.wifi.WifiManager
import android.os.Build
import android.os.Bundle
import android.webkit.JavascriptInterface
import android.webkit.WebChromeClient
import android.webkit.WebView
import android.webkit.WebViewClient
import org.json.JSONArray
import org.json.JSONObject

class MainActivity : Activity() {
    private lateinit var web: WebView
    private lateinit var wifi: WifiManager
    private var receiverRegistered = false

    private val scanReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context?, intent: Intent?) {
            if (intent?.action == WifiManager.SCAN_RESULTS_AVAILABLE_ACTION) {
                publishScanResults()
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        wifi = applicationContext.getSystemService(Context.WIFI_SERVICE) as WifiManager
        web = WebView(this)
        web.settings.javaScriptEnabled = true
        web.settings.domStorageEnabled = true
        web.webViewClient = WebViewClient()
        web.webChromeClient = WebChromeClient()
        web.addJavascriptInterface(WifiBridge(), "AndroidWifi")
        setContentView(web)
        web.loadUrl("file:///android_asset/index.html")
        registerScanReceiver()
    }

    private fun registerScanReceiver() {
        if (receiverRegistered) return
        val filter = IntentFilter(WifiManager.SCAN_RESULTS_AVAILABLE_ACTION)
        if (Build.VERSION.SDK_INT >= 33) {
            registerReceiver(scanReceiver, filter, Context.RECEIVER_NOT_EXPORTED)
        } else {
            @Suppress("DEPRECATION")
            registerReceiver(scanReceiver, filter)
        }
        receiverRegistered = true
    }

    private fun hasWifiPermissions(): Boolean {
        val fine = checkSelfPermission(Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED
        val nearby = Build.VERSION.SDK_INT < 33 ||
            checkSelfPermission(Manifest.permission.NEARBY_WIFI_DEVICES) == PackageManager.PERMISSION_GRANTED
        return fine && nearby
    }

    private fun requestWifiPermissions() {
        val requested = mutableListOf(Manifest.permission.ACCESS_FINE_LOCATION)
        if (Build.VERSION.SDK_INT >= 33) requested.add(Manifest.permission.NEARBY_WIFI_DEVICES)
        requestPermissions(requested.toTypedArray(), 410)
    }

    private fun locationEnabled(): Boolean {
        if (Build.VERSION.SDK_INT < 28) return true
        val manager = getSystemService(Context.LOCATION_SERVICE) as LocationManager
        return manager.isLocationEnabled
    }

    private fun channelFor(freq: Int): String = when {
        freq in 2412..2472 -> ((freq - 2407) / 5).toString()
        freq == 2484 -> "14"
        freq in 5000..5895 -> ((freq - 5000) / 5).toString()
        freq in 5955..7115 -> ((freq - 5950) / 5).toString()
        else -> "desconocido"
    }

    private fun scanJson(): String {
        val result = JSONObject()
        if (!hasWifiPermissions()) return result.put("status", "permission_required").toString()
        if (!wifi.isWifiEnabled) return result.put("status", "wifi_disabled").toString()
        if (!locationEnabled()) return result.put("status", "location_disabled").toString()

        val networks = JSONArray()
        try {
            for (item in wifi.scanResults) {
                val ageMs = ((System.currentTimeMillis() * 1000L) - item.timestamp).coerceAtLeast(0L) / 1000L
                val entry = JSONObject()
                entry.put("ssid", item.SSID?.takeIf { it.isNotBlank() } ?: "(SSID no anunciado)")
                entry.put("bssid", item.BSSID ?: "no disponible")
                entry.put("rssi_dbm", item.level)
                entry.put("frequency_mhz", item.frequency)
                entry.put("channel", channelFor(item.frequency))
                entry.put("capabilities", item.capabilities ?: "")
                entry.put("age_seconds", ageMs)
                entry.put("hidden_or_blank_ssid", item.SSID.isNullOrBlank())
                networks.put(entry)
            }
            result.put("status", "ok")
            result.put("scan_started", wifi.startScan())
            result.put("count", networks.length())
            result.put("networks", networks)
            result.put("source", "Android WifiManager scanResults")
            result.put("captured_at_ms", System.currentTimeMillis())
        } catch (security: SecurityException) {
            result.put("status", "permission_required")
            result.put("detail", "Android no concedió permiso para consultar resultados Wi-Fi.")
        } catch (error: Exception) {
            result.put("status", "error")
            result.put("detail", error.message ?: "Error de lectura Wi-Fi")
        }
        return result.toString()
    }

    private fun publishScanResults() {
        if (!::web.isInitialized) return
        val json = scanJson().replace("\\", "\\\\").replace("'", "\\'")
        runOnUiThread { web.evaluateJavascript("window.onNativeWifiScan && window.onNativeWifiScan('$json')", null) }
    }

    inner class WifiBridge {
        @JavascriptInterface
        fun scanWifi(): String = scanJson()

        @JavascriptInterface
        fun requestWifiPermissions() {
            runOnUiThread {
                if (hasWifiPermissions()) publishScanResults() else this@MainActivity.requestWifiPermissions()
            }
        }

        @JavascriptInterface
        fun wifiEnabled(): Boolean = wifi.isWifiEnabled
    }

    @Deprecated("Deprecated in Java")
    override fun onRequestPermissionsResult(requestCode: Int, permissions: Array<out String>, grantResults: IntArray) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        if (requestCode == 410) {
            val granted = hasWifiPermissions()
            web.evaluateJavascript("window.onNativeWifiPermissionResult && window.onNativeWifiPermissionResult($granted)", null)
            if (granted) publishScanResults()
        }
    }

    override fun onDestroy() {
        if (receiverRegistered) {
            unregisterReceiver(scanReceiver)
            receiverRegistered = false
        }
        web.removeJavascriptInterface("AndroidWifi")
        super.onDestroy()
    }

    @Deprecated("Deprecated in Java")
    override fun onBackPressed() {
        if (::web.isInitialized && web.canGoBack()) web.goBack() else super.onBackPressed()
    }
}