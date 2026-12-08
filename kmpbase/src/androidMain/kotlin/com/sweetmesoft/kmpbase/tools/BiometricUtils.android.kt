package com.sweetmesoft.kmpbase.tools

import android.content.Context
import android.content.ContextWrapper
import androidx.biometric.BiometricManager
import androidx.biometric.BiometricPrompt
import androidx.core.content.ContextCompat
import androidx.fragment.app.FragmentActivity
import com.sweetmesoft.kmpbase.BaseAndroid
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlin.coroutines.resume

private tailrec fun Context.findFragmentActivity(): FragmentActivity? = when (this) {
    is FragmentActivity -> this
    is ContextWrapper -> baseContext?.findFragmentActivity()
    else -> null
}

actual fun isBiometricAvailable(): BiometricStatus {
    val context = BaseAndroid.getContext()
    val biometricManager = BiometricManager.from(context)
    return when (biometricManager.canAuthenticate(BiometricManager.Authenticators.BIOMETRIC_STRONG)) {
        BiometricManager.BIOMETRIC_SUCCESS -> BiometricStatus.AVAILABLE
        BiometricManager.BIOMETRIC_ERROR_NO_HARDWARE -> BiometricStatus.NOT_AVAILABLE
        BiometricManager.BIOMETRIC_ERROR_HW_UNAVAILABLE -> BiometricStatus.SUPPORTED_BUT_DISABLED
        BiometricManager.BIOMETRIC_ERROR_NONE_ENROLLED -> BiometricStatus.NOT_ENROLLED
        else -> BiometricStatus.UNKNOWN_ERROR
    }
}

actual suspend fun authenticateBiometric(
    title: String,
    subtitle: String,
    negativeButtonText: String
): Result<Boolean> = suspendCancellableCoroutine { continuation ->
    val activity = (BaseAndroid.getCurrentActivity() as? FragmentActivity)
        ?: BaseAndroid.getContext().findFragmentActivity()

    if (activity == null) {
        if (continuation.isActive) {
            continuation.resume(
                Result.failure(
                    IllegalStateException(
                        "BiometricPrompt requires the host MainActivity to subclass FragmentActivity (or AppCompatActivity)."
                    )
                )
            )
        }
        return@suspendCancellableCoroutine
    }

    val executor = ContextCompat.getMainExecutor(activity)
    val biometricPrompt = BiometricPrompt(
        activity,
        executor,
        object : BiometricPrompt.AuthenticationCallback() {
            override fun onAuthenticationError(errorCode: Int, errString: CharSequence) {
                super.onAuthenticationError(errorCode, errString)
                if (!continuation.isActive) return
                if (
                    errorCode == BiometricPrompt.ERROR_USER_CANCELED ||
                    errorCode == BiometricPrompt.ERROR_NEGATIVE_BUTTON ||
                    errorCode == BiometricPrompt.ERROR_CANCELED
                ) {
                    continuation.resume(Result.success(false))
                } else {
                    continuation.resume(
                        Result.failure(IllegalStateException("Biometric error ($errorCode): $errString"))
                    )
                }
            }

            override fun onAuthenticationSucceeded(result: BiometricPrompt.AuthenticationResult) {
                super.onAuthenticationSucceeded(result)
                if (continuation.isActive) {
                    continuation.resume(Result.success(true))
                }
            }

            override fun onAuthenticationFailed() {
                super.onAuthenticationFailed()
            }
        }
    )

    continuation.invokeOnCancellation {
        biometricPrompt.cancelAuthentication()
    }

    val promptInfo = BiometricPrompt.PromptInfo.Builder()
        .setTitle(title)
        .setSubtitle(subtitle)
        .setNegativeButtonText(negativeButtonText)
        .setAllowedAuthenticators(BiometricManager.Authenticators.BIOMETRIC_STRONG)
        .build()

    biometricPrompt.authenticate(promptInfo)
}
