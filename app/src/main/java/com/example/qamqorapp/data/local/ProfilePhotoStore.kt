package com.example.qamqorapp.data.local

import android.content.Context
import android.net.Uri
import androidx.core.content.FileProvider
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.io.File
import java.io.InputStream

class ProfilePhotoStore(
    private val dir: File,
    private val authority: String,
) {
    private val avatar = File(dir, "avatar.jpg")
    private val tmp = File(dir, "avatar_tmp.jpg")
    private val staging = File(dir, "avatar_new.jpg")

    private val _version = MutableStateFlow(if (avatar.isFile) avatar.lastModified() else 0L)
    val version: StateFlow<Long> = _version.asStateFlow()

    fun newCaptureUri(context: Context): Uri {
        dir.mkdirs()
        tmp.delete()
        tmp.createNewFile()
        return FileProvider.getUriForFile(context, authority, tmp)
    }

    fun saveFromStream(input: InputStream): Boolean {
        dir.mkdirs()
        tmp.delete()
        val copied = runCatching {
            tmp.outputStream().use { out -> input.copyTo(out) }
        }.isSuccess
        if (!copied) {
            tmp.delete()
            return false
        }
        return commitCapture()
    }

    fun commitCapture(): Boolean {
        if (!tmp.isFile || tmp.length() == 0L) {
            tmp.delete()
            return false
        }
        if (avatar.isDirectory) {
            staging.delete()
            tmp.delete()
            return false
        }
        val moved = runCatching {
            tmp.copyTo(staging, overwrite = true)
            if (avatar.isFile) {
                avatar.delete()
            }
            check(staging.renameTo(avatar))
        }.isSuccess
        staging.delete()
        tmp.delete()
        if (moved) _version.value = maxOf(System.currentTimeMillis(), _version.value + 1)
        return moved
    }

    fun discardCapture() {
        tmp.delete()
    }

    fun photoFile(): File? = avatar.takeIf { it.isFile && it.length() > 0L }

    fun delete() {
        tmp.delete()
        staging.delete()
        avatar.delete()
        _version.value = 0L
    }
}
