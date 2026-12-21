package com.example.weather_android_app

import android.Manifest
import android.app.Activity
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.provider.Settings
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat

object LocationPermissions {

    private const val PREFS_NAME = "location_permissions"
    private const val KEY_DENIED = "location_denied"

    val permissions = arrayOf(
        Manifest.permission.ACCESS_FINE_LOCATION,
        Manifest.permission.ACCESS_COARSE_LOCATION
    )

    // Czy użytkownik zezwolił na dokładną lokalizację?
    fun hasFineLocation(context: Context): Boolean {

        return ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.ACCESS_FINE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED
    }

    // Czy użytkownik zezwolił na przybliżoną lokalizację?
    fun hasCoarseLocation(context: Context): Boolean {

        return ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.ACCESS_COARSE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED
    }

    // Wystarczy jedno z dwóch uprawnień
    fun hasLocationPermission(context: Context): Boolean {

        return hasFineLocation(context) ||
                hasCoarseLocation(context)
    }

    // Czy powinniśmy wyjaśnić potrzebę uprawnienia?
    fun shouldShowRationale(activity: Activity): Boolean {

        return permissions.any { permission ->

            ActivityCompat.shouldShowRequestPermissionRationale(
                activity,
                permission
            )
        }
    }

    // Zapamiętanie odmowy
    fun saveDenied(context: Context, denied: Boolean) {

        context.getSharedPreferences(
            PREFS_NAME,
            Context.MODE_PRIVATE
        ).edit()
            .putBoolean(KEY_DENIED, denied)
            .apply()
    }

    fun wasDenied(context: Context): Boolean {

        return context.getSharedPreferences(
            PREFS_NAME,
            Context.MODE_PRIVATE
        ).getBoolean(KEY_DENIED, false)
    }

    // Otwarcie ustawień naszej aplikacji
    fun openAppSettings(context: Context) {

        val intent = Intent(
            Settings.ACTION_APPLICATION_DETAILS_SETTINGS
        ).apply {

            data = Uri.fromParts(
                "package",
                context.packageName,
                null
            )
        }

        context.startActivity(intent)
    }
}