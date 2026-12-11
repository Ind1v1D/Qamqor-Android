package com.example.qamqorapp.data.local

import android.content.Context
import android.net.Uri
import androidx.core.content.FileProvider
import java.io.File
import java.io.InputStream
import java.util.UUID

class PostPhotoStore(
    private val dir: File,
    private val authority: String,
) {
    private val tmp = File(dir, "capture_tmp.jpg")

    fun newCaptureUri(context: Context): Uri {
        dir.mkdirs()
        tmp.delete()
        tmp.createNewFile()
        return FileProvider.getUriForFile(context, authority, tmp)
    }

    fun commitCapture(): String? {
        if (!tmp.isFile || tmp.length() == 0L) {
            tmp.delete()
            return null
        }
        dir.mkdirs()
        val target = File(dir, "post_${UUID.randomUUID()}.jpg")
        val saved = runCatching {
            tmp.copyTo(target, overwrite = true)
        }.isSuccess
        tmp.delete()
        return if (saved && target.isFile) target.absolutePath else {
            target.delete()
            null
        }
    }

    fun discardCapture() {
        tmp.delete()
    }

    fun saveFromStream(input: InputStream): String? {
        dir.mkdirs()
        val target = File(dir, "post_${UUID.randomUUID()}.jpg")
        val saved = runCatching {
            target.outputStream().use { out -> input.copyTo(out) }
        }.isSuccess
        return if (saved && target.isFile && target.length() > 0L) {
            target.absolutePath
        } else {
            target.delete()
            null
        }
    }
}
