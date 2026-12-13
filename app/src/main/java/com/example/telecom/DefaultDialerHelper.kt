package com.example.telecom

import android.Manifest
import android.app.role.RoleManager
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import android.telecom.TelecomManager
import androidx.core.content.ContextCompat

/**
 * Cross-version helper (Android 7–16+) to check and request the Default Phone (Dialer) App role
 * and place real carrier calls via TelecomManager when acting as the system default dialer.
 */
object DefaultDialerHelper {

    fun isDefaultPhoneApp(context: Context): Boolean {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            val roleManager = context.getSystemService(Context.ROLE_SERVICE) as? RoleManager
            if (roleManager != null && roleManager.isRoleHeld(RoleManager.ROLE_DIALER)) {
                return true
            }
        }
        val telecomManager = context.getSystemService(Context.TELECOM_SERVICE) as? TelecomManager
        return telecomManager?.defaultDialerPackage == context.packageName
    }

    /**
     * Creates the official Android system prompt Intent to set this app as the Default Phone App.
     * Supports RoleManager.ROLE_DIALER on Android 10+ and TelecomManager.ACTION_CHANGE_DEFAULT_DIALER
     * on Android 7–9.
     */
    fun createDefaultPhoneRequestIntent(context: Context): Intent? {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            val roleManager = context.getSystemService(Context.ROLE_SERVICE) as? RoleManager
            if (roleManager != null &&
                roleManager.isRoleAvailable(RoleManager.ROLE_DIALER) &&
                !roleManager.isRoleHeld(RoleManager.ROLE_DIALER)
            ) {
                return roleManager.createRequestRoleIntent(RoleManager.ROLE_DIALER)
            }
        }
        return Intent(TelecomManager.ACTION_CHANGE_DEFAULT_DIALER).apply {
            putExtra(
                TelecomManager.EXTRA_CHANGE_DEFAULT_DIALER_PACKAGE_NAME,
                context.packageName
            )
        }
    }

    /**
     * Fallback shortcut to Android's Default Apps settings screen for OEM skins (MIUI/HyperOS,
     * One UI, ColorOS, FunTouch) if the inline role sheet is dismissed or restricted.
     */
    fun openDefaultAppsSettings(context: Context) {
        val defaultAppsIntent = Intent(Settings.ACTION_MANAGE_DEFAULT_APPS_SETTINGS).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        val launched = runCatching {
            context.startActivity(defaultAppsIntent)
            true
        }.getOrDefault(false)

        if (!launched) {
            runCatching {
                val fallback = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
                    data = Uri.fromParts("package", context.packageName, null)
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                }
                context.startActivity(fallback)
            }
        }
    }

    fun hasCallPhonePermission(context: Context): Boolean {
        return ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.CALL_PHONE
        ) == PackageManager.PERMISSION_GRANTED
    }

    /**
     * Places a real cellular call using TelecomManager.placeCall when this app holds the
     * Default Phone App role and CALL_PHONE permission is granted.
     */
    @Suppress("MissingPermission")
    fun placeCarrierCallIfDefault(context: Context, rawPhoneNumber: String): Boolean {
        if (!isDefaultPhoneApp(context) || !hasCallPhonePermission(context)) return false
        val safeNumber = FullScreenCallNotifier.sanitizePhoneNumber(rawPhoneNumber) ?: return false
        val telecomManager = context.getSystemService(Context.TELECOM_SERVICE) as? TelecomManager
            ?: return false
        return runCatching {
            val uri = Uri.fromParts("tel", safeNumber, null)
            telecomManager.placeCall(uri, Bundle())
            true
        }.getOrDefault(false)
    }
}
