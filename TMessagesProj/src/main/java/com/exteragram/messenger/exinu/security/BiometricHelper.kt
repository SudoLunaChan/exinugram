/*
 * ExInuGram: client-side biometric confirmation for destructive actions.
 * Adapted from Inugram's BiometricHelper (MIT, Copyright 2026 alina sireneva).
 */

package com.exteragram.messenger.exinu.security

import android.app.Activity
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import androidx.biometric.BiometricManager
import androidx.biometric.BiometricPrompt
import androidx.core.content.ContextCompat
import androidx.fragment.app.FragmentActivity
import com.exteragram.messenger.exinu.ExInuConfig
import org.telegram.messenger.ApplicationLoader
import org.telegram.messenger.FileLog
import org.telegram.messenger.LocaleController.getString
import org.telegram.messenger.R

object BiometricHelper {
    @JvmStatic
    fun canAuthenticate(): Boolean {
        val manager = BiometricManager.from(ApplicationLoader.applicationContext)
        if (manager.canAuthenticate(BiometricManager.Authenticators.BIOMETRIC_STRONG) == BiometricManager.BIOMETRIC_SUCCESS) {
            return true
        }
        if (ExInuConfig.biometricAllowDeviceCredential && Build.VERSION.SDK_INT >= 30) {
            return manager.canAuthenticate(BiometricManager.Authenticators.DEVICE_CREDENTIAL) == BiometricManager.BIOMETRIC_SUCCESS
        }
        return false
    }

    @JvmStatic
    fun isSupported(): Boolean {
        val manager = BiometricManager.from(ApplicationLoader.applicationContext)
        if (manager.canAuthenticate(BiometricManager.Authenticators.BIOMETRIC_STRONG) == BiometricManager.BIOMETRIC_SUCCESS) {
            return true
        }
        if (Build.VERSION.SDK_INT >= 30) {
            return manager.canAuthenticate(BiometricManager.Authenticators.DEVICE_CREDENTIAL) == BiometricManager.BIOMETRIC_SUCCESS
        }
        return false
    }

    // confirmationRequired only affects passive biometrics, and AndroidX ignores it before Android 10
    @JvmStatic
    fun hasPassiveBiometricSensor(): Boolean {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.Q) return false
        val pm = ApplicationLoader.applicationContext.packageManager
        return pm.hasSystemFeature(PackageManager.FEATURE_FACE) || pm.hasSystemFeature(PackageManager.FEATURE_IRIS)
    }

    /**
     * Runs [onSuccess] immediately when gating is disabled or unavailable, otherwise only after
     * a successful biometric (or device credential) prompt.
     */
    @JvmStatic
    fun gate(context: Context?, enabled: Boolean, onSuccess: Runnable) {
        val activity = context as? Activity
        if (!enabled || activity !is FragmentActivity || !canAuthenticate()) {
            onSuccess.run()
            return
        }
        val executor = ContextCompat.getMainExecutor(activity)
        val prompt = BiometricPrompt(activity, executor, object : BiometricPrompt.AuthenticationCallback() {
            override fun onAuthenticationSucceeded(result: BiometricPrompt.AuthenticationResult) {
                onSuccess.run()
            }
        })
        val allowCredential = ExInuConfig.biometricAllowDeviceCredential
        val builder = BiometricPrompt.PromptInfo.Builder()
            .setTitle(getString(R.string.ExinuBiometricConfirmTitle))
            .setConfirmationRequired(ExInuConfig.biometricRequireConfirmation)
            .setDeviceCredentialAllowed(allowCredential)
        if (!allowCredential) {
            builder.setNegativeButtonText(getString(R.string.Cancel))
        }
        try {
            prompt.authenticate(builder.build())
        } catch (e: Exception) {
            FileLog.e(e)
        }
    }

    /** Convenience for Java: gates a confirmation dialog callback, only when [condition] is true. */
    @JvmStatic
    fun gateIf(context: Context?, condition: Boolean, enabled: Boolean, onSuccess: Runnable) {
        if (condition) {
            gate(context, enabled, onSuccess)
        } else {
            onSuccess.run()
        }
    }
}
