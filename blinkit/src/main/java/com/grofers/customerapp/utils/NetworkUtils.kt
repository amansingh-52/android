package com.grofers.customerapp.utils

import android.content.Context
import android.content.Context.CONNECTIVITY_SERVICE
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.net.wifi.WifiManager
import android.os.Build
import android.text.format.Formatter
import androidx.core.content.ContextCompat.getSystemService
import com.zomato.commons.logging.ZLogger
import java.net.InetAddress
import java.net.NetworkInterface
import java.util.*


object NetworkUtils {
    private const val NETWORK_TYPE_WIFI = "Wifi"
    private const val NETWORK_TYPE_CELLULAR = "Cellular"
    private const val NETWORK_TYPE_NOT_FOUND = "Network type not found"

    const val UNKNOWN_SSID = "<unknown ssid>"

    fun getSSID(context: Context): String {
        if (getNetworkType(context) == NETWORK_TYPE_WIFI) {
            val connectivityManager =
                context.getSystemService(CONNECTIVITY_SERVICE) as ConnectivityManager
            if (!connectivityManager.isActiveNetworkMetered) {
                return (context.getSystemService(Context.WIFI_SERVICE) as WifiManager).connectionInfo.ssid
                    ?: return UNKNOWN_SSID
            }
        }
        return UNKNOWN_SSID
    }

    fun isConnectionMetered(context: Context): Boolean {
        val connectivityManager =
            context.getSystemService(CONNECTIVITY_SERVICE) as ConnectivityManager
        return connectivityManager.isActiveNetworkMetered
    }

    fun getNetworkType(context: Context): String {
        val connectivityManager =
            context.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            val activeNetwork =
                connectivityManager.getNetworkCapabilities(connectivityManager.activeNetwork)
                    ?: return NETWORK_TYPE_NOT_FOUND
            return when {
                activeNetwork.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) -> NETWORK_TYPE_WIFI
                activeNetwork.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR) -> NETWORK_TYPE_CELLULAR
                else -> NETWORK_TYPE_NOT_FOUND
            }
        } else {
            return when (connectivityManager.activeNetworkInfo?.type) {
                ConnectivityManager.TYPE_WIFI -> NETWORK_TYPE_WIFI
                ConnectivityManager.TYPE_MOBILE -> NETWORK_TYPE_CELLULAR
                else -> NETWORK_TYPE_NOT_FOUND
            }
        }
    }

    fun getIpAddress(): String? {
        try {
            val en: Enumeration<NetworkInterface?>? = NetworkInterface.getNetworkInterfaces()
            while (en?.hasMoreElements() == true) {
                val intf = en.nextElement()
                val enumIpAddr: Enumeration<InetAddress?>? = intf?.inetAddresses
                while (enumIpAddr?.hasMoreElements() == true) {
                    val inetAddress = enumIpAddr.nextElement()
                    if (inetAddress?.isLoopbackAddress == false) {
                        return Formatter.formatIpAddress(inetAddress.hashCode())
                    }
                }
            }
        } catch (ex: Exception) {
            ZLogger.log(ex)
        }
        return null
    }
}