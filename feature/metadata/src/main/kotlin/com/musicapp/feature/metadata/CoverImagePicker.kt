package com.musicapp.feature.metadata

import android.content.Context
import android.net.Uri
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.util.UUID

class CoverImagePicker(
    private val context: Context
) {
    suspend fun persistCover(sourceUri: Uri): String = withContext(Dispatchers.IO) {
        val coversDir = File(context.filesDir, "covers").apply { mkdirs() }
        val destFile = File(coversDir, "${UUID.randomUUID()}.jpg")
        context.contentResolver.openInputStream(sourceUri)?.use { input ->
            destFile.outputStream().use { output ->
                input.copyTo(output)
            }
        }
        destFile.absolutePath
    }

    fun deleteCover(path: String) {
        val file = File(path)
        if (file.exists()) file.delete()
    }
}
