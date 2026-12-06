package com.docmind.data.utils

import android.content.Context
import android.net.Uri
import android.os.ParcelFileDescriptor
import android.provider.OpenableColumns
import android.graphics.pdf.PdfRenderer
import dagger.hilt.android.qualifiers.ApplicationContext
import java.io.File
import java.io.FileInputStream
import java.io.FileOutputStream
import java.security.MessageDigest
import javax.inject.Inject

data class ImportedPdf(
    val displayName: String,
    val localFile: File,
    val fileSize: Long,
    val pageCount: Int,
    val contentHash: String
)

class PdfStorage @Inject constructor(@ApplicationContext private val context: Context) {
    private val documentsDirectory: File
        get() = File(context.filesDir, "documents").apply { mkdirs() }

    fun import(uri: Uri): ImportedPdf {
        val displayName = resolveName(uri)
        require(displayName.lowercase().endsWith(".pdf")) { "Only PDF files can be imported." }
        val safeName = displayName.replace(Regex("[^A-Za-z0-9._ -]"), "_")
        val tempFile = File.createTempFile("import_", ".pdf", documentsDirectory)
        context.contentResolver.openInputStream(uri).use { input ->
            requireNotNull(input) { "Could not open $displayName." }
            FileOutputStream(tempFile).use { output -> input.copyTo(output) }
        }
        val hash = sha256(tempFile)
        val destination = File(documentsDirectory, "${hash.take(16)}_$safeName")
        if (destination.exists()) destination.delete()
        check(tempFile.renameTo(destination)) { "Could not save $displayName." }
        val pageCount = countPages(destination)
        return ImportedPdf(displayName, destination, destination.length(), pageCount, hash)
    }

    fun delete(filePath: String) {
        File(filePath).takeIf { it.exists() }?.delete()
    }

    private fun resolveName(uri: Uri): String {
        var name: String? = null
        context.contentResolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)?.use { cursor ->
            if (cursor.moveToFirst()) name = cursor.getString(0)
        }
        return name ?: uri.lastPathSegment?.substringAfterLast('/') ?: "document.pdf"
    }

    private fun countPages(file: File): Int {
        val descriptor = ParcelFileDescriptor.open(file, ParcelFileDescriptor.MODE_READ_ONLY)
        return descriptor.use { PdfRenderer(it).use(PdfRenderer::getPageCount) }
    }

    private fun sha256(file: File): String {
        val digest = MessageDigest.getInstance("SHA-256")
        FileInputStream(file).use { input ->
            val buffer = ByteArray(DEFAULT_BUFFER_SIZE)
            var read: Int
            while (input.read(buffer).also { read = it } != -1) digest.update(buffer, 0, read)
        }
        return digest.digest().joinToString("") { "%02x".format(it) }
    }
}
