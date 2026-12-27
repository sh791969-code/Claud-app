package com.example.local.system

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.provider.DocumentsContract
import android.provider.OpenableColumns
import androidx.core.content.FileProvider
import java.io.File

data class SafFileEntry(
    val uri: Uri,
    val documentId: String,
    val name: String,
    val mimeType: String,
    val isDirectory: Boolean,
    val sizeBytes: Long,
    val lastModifiedMs: Long
)

enum class SafFileCategory(val label: String) {
    ALL("All"),
    FOLDERS("Folders"),
    DOCUMENTS("Docs"),
    IMAGES("Images"),
    VIDEOS("Videos"),
    APKS("APKs");

    fun matches(entry: SafFileEntry): Boolean = when (this) {
        ALL -> true
        FOLDERS -> entry.isDirectory
        DOCUMENTS -> !entry.isDirectory && (
            entry.mimeType.startsWith("text/") ||
                entry.mimeType.contains("pdf") ||
                entry.mimeType.contains("document") ||
                entry.mimeType.contains("sheet") ||
                entry.name.endsWith(".pdf", true) ||
                entry.name.endsWith(".txt", true) ||
                entry.name.endsWith(".doc", true) ||
                entry.name.endsWith(".docx", true)
            )
        IMAGES -> !entry.isDirectory && (
            entry.mimeType.startsWith("image/") ||
                entry.name.matches(Regex(".*\\.(jpg|jpeg|png|webp|gif)$", RegexOption.IGNORE_CASE))
            )
        VIDEOS -> !entry.isDirectory && (
            entry.mimeType.startsWith("video/") ||
                entry.name.matches(Regex(".*\\.(mp4|mkv|webm|mov|avi)$", RegexOption.IGNORE_CASE))
            )
        APKS -> !entry.isDirectory && (
            entry.mimeType == "application/vnd.android.package-archive" ||
                entry.name.endsWith(".apk", true)
            )
    }
}

object LocalFileHelper {
    fun listTreeChildren(context: Context, treeUri: Uri, parentDocId: String): List<SafFileEntry> {
        val childrenUri = DocumentsContract.buildChildDocumentsUriUsingTree(treeUri, parentDocId)
        val projection = arrayOf(
            DocumentsContract.Document.COLUMN_DOCUMENT_ID,
            DocumentsContract.Document.COLUMN_DISPLAY_NAME,
            DocumentsContract.Document.COLUMN_MIME_TYPE,
            DocumentsContract.Document.COLUMN_SIZE,
            DocumentsContract.Document.COLUMN_LAST_MODIFIED
        )
        val result = mutableListOf<SafFileEntry>()
        context.contentResolver.query(childrenUri, projection, null, null, null)?.use { cursor ->
            val idIdx = cursor.getColumnIndex(DocumentsContract.Document.COLUMN_DOCUMENT_ID)
            val nameIdx = cursor.getColumnIndex(DocumentsContract.Document.COLUMN_DISPLAY_NAME)
            val mimeIdx = cursor.getColumnIndex(DocumentsContract.Document.COLUMN_MIME_TYPE)
            val sizeIdx = cursor.getColumnIndex(DocumentsContract.Document.COLUMN_SIZE)
            val modIdx = cursor.getColumnIndex(DocumentsContract.Document.COLUMN_LAST_MODIFIED)

            while (cursor.moveToNext()) {
                val docId = if (idIdx >= 0) cursor.getString(idIdx) else continue
                val name = if (nameIdx >= 0) cursor.getString(nameIdx) ?: "Unnamed" else "Unnamed"
                val mime = if (mimeIdx >= 0) cursor.getString(mimeIdx) ?: "application/octet-stream" else "application/octet-stream"
                val size = if (sizeIdx >= 0 && !cursor.isNull(sizeIdx)) cursor.getLong(sizeIdx) else 0L
                val mod = if (modIdx >= 0 && !cursor.isNull(modIdx)) cursor.getLong(modIdx) else 0L
                val entryUri = DocumentsContract.buildDocumentUriUsingTree(treeUri, docId)
                result.add(
                    SafFileEntry(
                        uri = entryUri,
                        documentId = docId,
                        name = name,
                        mimeType = mime,
                        isDirectory = mime == DocumentsContract.Document.MIME_TYPE_DIR,
                        sizeBytes = size,
                        lastModifiedMs = mod
                    )
                )
            }
        }
        return result.sortedWith(compareBy<SafFileEntry> { !it.isDirectory }.thenBy { it.name.lowercase() })
    }

    fun resolveTreeDisplayName(context: Context, treeUri: Uri): String {
        val docId = DocumentsContract.getTreeDocumentId(treeUri)
        val docUri = DocumentsContract.buildDocumentUriUsingTree(treeUri, docId)
        context.contentResolver.query(docUri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)?.use { c ->
            if (c.moveToFirst()) {
                val name = c.getString(0)
                if (!name.isNullOrBlank()) return name
            }
        }
        return docId.substringAfterLast(':').substringAfterLast('/').ifBlank { "Selected Folder" }
    }

    fun createSubfolder(context: Context, treeUri: Uri, parentDocId: String, name: String): Boolean {
        val clean = name.trim().replace("/", "_")
        if (clean.isBlank()) return false
        return runCatching {
            val parentUri = DocumentsContract.buildDocumentUriUsingTree(treeUri, parentDocId)
            DocumentsContract.createDocument(
                context.contentResolver,
                parentUri,
                DocumentsContract.Document.MIME_TYPE_DIR,
                clean
            ) != null
        }.getOrDefault(false)
    }

    fun renameDocument(context: Context, documentUri: Uri, newName: String): Boolean {
        val clean = newName.trim().replace("/", "_")
        if (clean.isBlank()) return false
        return runCatching {
            DocumentsContract.renameDocument(context.contentResolver, documentUri, clean) != null
        }.getOrDefault(false)
    }

    fun deleteDocument(context: Context, documentUri: Uri): Boolean {
        return runCatching {
            DocumentsContract.deleteDocument(context.contentResolver, documentUri)
        }.getOrDefault(false)
    }

    fun copyFileToFolder(
        context: Context,
        source: SafFileEntry,
        targetTreeUri: Uri,
        targetParentDocId: String
    ): Boolean {
        if (source.isDirectory) return false
        return runCatching {
            val parentUri = DocumentsContract.buildDocumentUriUsingTree(targetTreeUri, targetParentDocId)
            val created = DocumentsContract.createDocument(
                context.contentResolver,
                parentUri,
                source.mimeType.ifBlank { "application/octet-stream" },
                source.name
            ) ?: return false
            context.contentResolver.openInputStream(source.uri)?.use { input ->
                context.contentResolver.openOutputStream(created)?.use { output ->
                    input.copyTo(output)
                } ?: return false
            } ?: return false
            true
        }.getOrDefault(false)
    }

    fun moveFileToFolder(
        context: Context,
        source: SafFileEntry,
        targetTreeUri: Uri,
        targetParentDocId: String
    ): Boolean {
        if (source.isDirectory) return false
        val copied = copyFileToFolder(context, source, targetTreeUri, targetParentDocId)
        if (!copied) return false
        return deleteDocument(context, source.uri)
    }

    fun shareFile(context: Context, entry: SafFileEntry): Boolean {
        return runCatching {
            val intent = Intent(Intent.ACTION_SEND).apply {
                type = entry.mimeType.ifBlank { "*/*" }
                putExtra(Intent.EXTRA_STREAM, entry.uri)
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            val chooser = Intent.createChooser(intent, "Share ${entry.name}").apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(chooser)
            true
        }.getOrDefault(false)
    }

    fun openFile(context: Context, entry: SafFileEntry): Boolean {
        return runCatching {
            val intent = Intent(Intent.ACTION_VIEW).apply {
                setDataAndType(entry.uri, entry.mimeType.ifBlank { "*/*" })
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
            true
        }.getOrDefault(false)
    }

    fun launchApkInstaller(context: Context, apkUri: Uri, fallbackName: String = "package.apk"): Result<Unit> {
        return runCatching {
            val cleanName = fallbackName.replace(Regex("[^a-zA-Z0-9._-]"), "_").let {
                if (it.endsWith(".apk", ignoreCase = true)) it else "$it.apk"
            }
            val staged = File(context.cacheDir, cleanName)
            context.contentResolver.openInputStream(apkUri)?.use { input ->
                staged.outputStream().use { output -> input.copyTo(output) }
            } ?: error("Unable to read APK file.")

            val providerUri = FileProvider.getUriForFile(
                context,
                "${context.packageName}.fileprovider",
                staged
            )
            val intent = Intent(Intent.ACTION_VIEW).apply {
                setDataAndType(providerUri, "application/vnd.android.package-archive")
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
        }
    }

    fun computeDirectorySizeBytes(dir: File): Long {
        if (!dir.exists()) return 0L
        return runCatching {
            dir.walkTopDown().filter { it.isFile }.sumOf { it.length() }
        }.getOrDefault(0L)
    }
}
