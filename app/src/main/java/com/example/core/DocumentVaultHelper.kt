package com.example.core

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.provider.OpenableColumns
import androidx.core.content.FileProvider
import java.io.File
import java.io.FileOutputStream
import java.util.Locale
import java.util.UUID

data class ImportedDocument(
    val displayName: String,
    val mimeType: String,
    val sizeBytes: Long,
    val localPath: String,
    val extractedText: String?
)

object DocumentVaultHelper {
    private const val MAX_FILE_BYTES = 15L * 1024L * 1024L // 15 MB safe limit

    fun importFromUri(context: Context, uri: Uri): Result<ImportedDocument> = runCatching {
        val resolver = context.contentResolver
        val mimeType = resolver.getType(uri) ?: "application/octet-stream"
        var displayName = "document_${System.currentTimeMillis()}"
        var sizeBytes = 0L

        resolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME, OpenableColumns.SIZE), null, null, null)
            ?.use { cursor ->
                if (cursor.moveToFirst()) {
                    val nameIdx = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                    val sizeIdx = cursor.getColumnIndex(OpenableColumns.SIZE)
                    if (nameIdx >= 0 && !cursor.isNull(nameIdx)) {
                        displayName = cursor.getString(nameIdx)
                    }
                    if (sizeIdx >= 0 && !cursor.isNull(sizeIdx)) {
                        sizeBytes = cursor.getLong(sizeIdx)
                    }
                }
            }

        val sanitized = displayName.replace(Regex("[^a-zA-Z0-9._-]"), "_").take(80)
        val vaultDir = File(context.filesDir, "vault").apply { mkdirs() }
        val targetFile = File(vaultDir, "${UUID.randomUUID().toString().take(8)}_$sanitized")

        var copiedBytes = 0L
        resolver.openInputStream(uri)?.use { input ->
            FileOutputStream(targetFile).use { output ->
                val buffer = ByteArray(8192)
                while (true) {
                    val read = input.read(buffer)
                    if (read == -1) break
                    copiedBytes += read
                    if (copiedBytes > MAX_FILE_BYTES) {
                        targetFile.delete()
                        error("File exceeds the 15 MB upload limit.")
                    }
                    output.write(buffer, 0, read)
                }
            }
        } ?: error("Unable to open the selected document.")

        val finalSize = if (sizeBytes > 0L) sizeBytes else copiedBytes
        val extractedText = extractReadableText(targetFile, mimeType, displayName)

        ImportedDocument(
            displayName = displayName.take(180),
            mimeType = mimeType.take(120),
            sizeBytes = finalSize,
            localPath = targetFile.absolutePath,
            extractedText = extractedText
        )
    }

    fun deleteFileSafely(context: Context, path: String) {
        if (path.isBlank()) return
        runCatching {
            val vaultDir = File(context.filesDir, "vault").canonicalFile
            val target = File(path).canonicalFile
            if (target.path.startsWith(vaultDir.path) && target.exists()) {
                target.delete()
            }
        }
    }

    fun clearVault(context: Context) {
        runCatching {
            val vaultDir = File(context.filesDir, "vault")
            if (vaultDir.exists()) {
                vaultDir.deleteRecursively()
            }
        }
    }

    fun openVaultDocument(
        context: Context,
        localPath: String,
        mimeType: String = "application/pdf"
    ): Result<Unit> = runCatching {
        if (localPath.isBlank()) error("No document file is attached.")
        val vaultDir = File(context.filesDir, "vault").canonicalFile
        val target = File(localPath).canonicalFile
        if (!target.path.startsWith(vaultDir.path) || !target.exists()) {
            error("The attached document file could not be found on this device.")
        }
        val uri = FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            target
        )
        val intent = Intent(Intent.ACTION_VIEW).apply {
            setDataAndType(uri, mimeType.ifBlank { "application/pdf" })
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        context.startActivity(Intent.createChooser(intent, "Open document"))
    }

    private fun extractReadableText(file: File, mimeType: String, fileName: String): String? {
        val lowerName = fileName.lowercase(Locale.US)
        val isPlainText = mimeType.startsWith("text/") ||
            lowerName.endsWith(".txt") ||
            lowerName.endsWith(".md") ||
            lowerName.endsWith(".csv") ||
            lowerName.endsWith(".rtf")
        return if (isPlainText) {
            runCatching {
                file.readText(Charsets.UTF_8)
                    .replace(Regex("\\s+"), " ")
                    .trim()
                    .take(7500)
            }.getOrNull()?.takeIf { it.isNotBlank() }
        } else {
            null
        }
    }

    fun isMultimodalCvSupported(mimeType: String, fileName: String): Boolean {
        val lowerName = fileName.lowercase(Locale.US)
        val lowerMime = mimeType.lowercase(Locale.US)
        return lowerMime == "application/pdf" ||
            lowerName.endsWith(".pdf") ||
            lowerMime.startsWith("image/") ||
            lowerName.endsWith(".png") ||
            lowerName.endsWith(".jpg") ||
            lowerName.endsWith(".jpeg") ||
            lowerName.endsWith(".webp")
    }

    fun normalizeMimeForAi(mimeType: String, fileName: String): String {
        val lowerName = fileName.lowercase(Locale.US)
        return when {
            lowerName.endsWith(".pdf") -> "application/pdf"
            lowerName.endsWith(".png") -> "image/png"
            lowerName.endsWith(".jpg") || lowerName.endsWith(".jpeg") -> "image/jpeg"
            lowerName.endsWith(".webp") -> "image/webp"
            lowerName.endsWith(".txt") -> "text/plain"
            mimeType.isNotBlank() && mimeType != "application/octet-stream" -> mimeType
            else -> "application/pdf"
        }
    }

    fun readBytesForAi(context: Context, localPath: String, maxBytes: Long = 18L * 1024L * 1024L): ByteArray? =
        runCatching {
            val vaultDir = File(context.filesDir, "vault").canonicalFile
            val target = File(localPath).canonicalFile
            if (!target.path.startsWith(vaultDir.path) || !target.exists()) return null
            if (target.length() <= 0L || target.length() > maxBytes) return null
            target.readBytes()
        }.getOrNull()

    fun formatSize(bytes: Long): String {
        if (bytes <= 0L) return "No file attached"
        return when {
            bytes < 1024L -> "$bytes B"
            bytes < 1024L * 1024L -> "${bytes / 1024L} KB"
            else -> String.format(Locale.US, "%.1f MB", bytes / (1024.0 * 1024.0))
        }
    }
}
