package com.sweetmesoft.kmpbase.tools

import android.content.Intent
import android.net.Uri
import android.util.Base64
import com.sweetmesoft.kmpbase.BaseAndroid
import java.util.Locale

actual fun getCurrentLanguage(): String {
    return Locale.getDefault().language
}

actual fun openUrl(url: String) {
    val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url)).apply {
        if (BaseAndroid.getCurrentActivity() == null) {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
    }
    BaseAndroid.getContext().startActivity(intent)
}

actual fun ByteArray.toBase64(): String {
    return Base64.encodeToString(this, Base64.DEFAULT)
}
