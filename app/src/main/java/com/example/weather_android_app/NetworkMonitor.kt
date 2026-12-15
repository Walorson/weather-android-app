
package com.example.weather_android_app

import android.content.Context
import android.net.ConnectivityManager
import android.net.Network
import android.net.NetworkCapabilities
import android.os.Handler
import android.os.Looper
import android.util.Log

class NetworkMonitor(context: Context) {

    private val connectivityManager =
        context.applicationContext.getSystemService(
            Context.CONNECTIVITY_SERVICE
        ) as ConnectivityManager

    private val mainHandler =
        Handler(Looper.getMainLooper())

    private var networkCallback:
            ConnectivityManager.NetworkCallback? = null

    // Sprawdzenie aktualnego dostępu do Internetu

    fun isConnected(): Boolean {

        val network = connectivityManager.activeNetwork
        val capabilities = connectivityManager
            .getNetworkCapabilities(network)

        val hasInternet = capabilities?.hasCapability(
            NetworkCapabilities.NET_CAPABILITY_INTERNET
        ) == true

        val isValidated = capabilities?.hasCapability(
            NetworkCapabilities.NET_CAPABILITY_VALIDATED
        ) == true

        val connected = hasInternet && isValidated

        Log.d(
            "WeatherAppNetwork",
            "INTERNET=$hasInternet, VALIDATED=$isValidated, ONLINE=$connected"
        )

        return connected
    }


    // Rozpoczęcie monitorowania
    fun start(onConnectionChanged: (Boolean) -> Unit) {
        Log.d("WeatherAppNetwork", "Uruchomiono monitor")
        if (networkCallback != null) return

        val callback =
            object : ConnectivityManager.NetworkCallback() {

                private fun notifyChange() {

                    // Przekazanie zdarzenia na główny wątek
                    mainHandler.post {

                        if (networkCallback === this) {

                            onConnectionChanged(isConnected())
                        }
                    }
                }

                override fun onAvailable(network: Network) {
                    notifyChange()
                }

                override fun onLost(network: Network) {
                    notifyChange()
                }

                override fun onCapabilitiesChanged(
                    network: Network,
                    capabilities: NetworkCapabilities
                ) {
                    notifyChange()
                }
            }

        networkCallback = callback

        connectivityManager.registerDefaultNetworkCallback(
            callback
        )

        // Sprawdzenie początkowego stanu połączenia
        onConnectionChanged(isConnected())
    }

    // Zakończenie monitorowania
    fun stop() {

        networkCallback?.let { callback ->

            networkCallback = null

            connectivityManager.unregisterNetworkCallback(
                callback
            )
        }
    }
}