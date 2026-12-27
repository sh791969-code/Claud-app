package com.example.local.system

import android.content.Context
import android.net.Uri
import android.provider.OpenableColumns
import java.io.File

data class ProfileSandboxFile(
    val relativePath: String,
    val name: String,
    val isDirectory: Boolean,
    val sizeBytes: Long,
    val lastModifiedMs: Long
)

/**
 * Isolated per-profile file storage confined strictly inside `filesDir/profiles/<folderName>/`.
 * Path traversal outside the profile sandbox is strictly blocked.
 */
object ProfileSandboxStorage {
    private const val MAX_FILE_NAME_LEN = 80

    fun getProfileRoot(context: Context, folderName: String): File {
        val safeFolder = sanitizeSegment(folderName).ifBlank { "profile_default" }
        val dir = File(context.filesDir, "profiles/$safeFolder")
        if (!dir.exists()) dir.mkdirs()
        return dir
    }

    fun list(context: Context, folderName: String, subPath: String = ""): List<ProfileSandboxFile> {
        val root = getProfileRoot(context, folderName)
        val target = resolveSafe(root, subPath) ?: root
        if (!target.exists()) target.mkdirs()
        val rootCanonical = root.canonicalPath
        return target.listFiles().orEmpty()
            .map { file ->
                val rel = file.canonicalPath.removePrefix(rootCanonical).trimStart(File.separatorChar)
                ProfileSandboxFile(
                    relativePath = rel,
                    name = file.name,
                    isDirectory = file.isDirectory,
                    sizeBytes = if (file.isDirectory) 0L else file.length(),
                    lastModifiedMs = file.lastModified()
                )
            }
            .sortedWith(compareBy<ProfileSandboxFile> { !it.isDirectory }.thenBy { it.name.lowercase() })
    }

    fun createFolder(context: Context, folderName: String, subPath: String, name: String): Boolean {
        val clean = sanitizeSegment(name)
        if (clean.isBlank()) return false
        val root = getProfileRoot(context, folderName)
        val parent = resolveSafe(root, subPath) ?: return false
        val target = resolveSafe(parent, clean) ?: return false
        return target.mkdirs() || target.isDirectory
    }

    fun writeTextFile(context: Context, folderName: String, subPath: String, name: String, content: String): Boolean {
        val clean = sanitizeSegment(name).let { if (it.contains('.')) it else "$it.txt" }
        if (clean.isBlank()) return false
        val root = getProfileRoot(context, folderName)
        val parent = resolveSafe(root, subPath) ?: return false
        val target = resolveSafe(parent, clean) ?: return false
        return runCatching {
            target.writeText(content, Charsets.UTF_8)
            true
        }.getOrDefault(false)
    }

    fun readTextFile(context: Context, folderName: String, relativePath: String): String? {
        val root = getProfileRoot(context, folderName)
        val target = resolveSafe(root, relativePath) ?: return null
        if (!target.exists() || target.isDirectory || target.length() > 512_000L) return null
        return runCatching { target.readText(Charsets.UTF_8) }.getOrNull()
    }

    fun delete(context: Context, folderName: String, relativePath: String): Boolean {
        if (relativePath.isBlank()) return false
        val root = getProfileRoot(context, folderName)
        val target = resolveSafe(root, relativePath) ?: return false
        if (target.canonicalPath == root.canonicalPath) return false
        return runCatching { target.deleteRecursively() }.getOrDefault(false)
    }

    fun importFromUri(context: Context, folderName: String, subPath: String, uri: Uri): Result<String> {
        return runCatching {
            val rawName = context.contentResolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)?.use { c ->
                if (c.moveToFirst()) c.getString(0) else null
            } ?: "imported_file"
            val clean = sanitizeSegment(rawName).ifBlank { "imported_file" }
            val root = getProfileRoot(context, folderName)
            val parent = resolveSafe(root, subPath) ?: error("Invalid target folder")
            val dest = resolveSafe(parent, clean) ?: error("Invalid destination file")
            context.contentResolver.openInputStream(uri)?.use { input ->
                dest.outputStream().use { output -> input.copyTo(output) }
            } ?: error("Unable to read selected file")
            clean
        }
    }

    fun clearAll(context: Context, folderName: String): Boolean {
        val root = getProfileRoot(context, folderName)
        return runCatching {
            root.listFiles().orEmpty().forEach { it.deleteRecursively() }
            true
        }.getOrDefault(false)
    }

    fun sanitizeSegment(raw: String): String {
        return raw.trim()
            .replace(Regex("[/\\\\:*?\"<>|\\r\\n]"), "_")
            .replace("..", "_")
            .take(MAX_FILE_NAME_LEN)
            .trim('.')
    }

    private fun resolveSafe(base: File, relative: String): File? {
        if (relative.isBlank()) return base
        return runCatching {
            val baseCanon = base.canonicalFile
            val candidate = File(baseCanon, relative).canonicalFile
            if (candidate == baseCanon || candidate.path.startsWith(baseCanon.path + File.separator)) {
                candidate
            } else {
                null
            }
        }.getOrNull()
    }
}
