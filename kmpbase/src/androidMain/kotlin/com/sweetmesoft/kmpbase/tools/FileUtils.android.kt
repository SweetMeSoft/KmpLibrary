package com.sweetmesoft.kmpbase.tools

import android.content.Intent
import androidx.core.content.FileProvider
import com.sweetmesoft.kmpbase.BaseAndroid
import java.io.File
import java.io.FileOutputStream

actual fun shareFile(bytes: ByteArray, fileName: String) {
    val context = BaseAndroid.getContext()
    val file = File(context.cacheDir, fileName)
    FileOutputStream(file).use {
        it.write(bytes)
    }
    val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
    val intent = Intent(Intent.ACTION_SEND).apply {
        type = "image/png"
        putExtra(Intent.EXTRA_STREAM, uri)
        addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
    }

    val chooser = Intent.createChooser(intent, "Share file").apply {
        if (BaseAndroid.getCurrentActivity() == null) {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
    }
    context.startActivity(chooser)
}
