// com.learn.imajireborn.utils.FileUtil.kt
package com.learn.imajireborn.utils

import android.content.Context
import android.net.Uri
import java.io.File
import java.util.*

object FileUtil {
    fun from(context: Context, uri: Uri): File {
        val inputStream = context.contentResolver.openInputStream(uri)
        val file = File(context.cacheDir, UUID.randomUUID().toString())
        file.outputStream().use { inputStream!!.copyTo(it) }
        return file
    }
}
