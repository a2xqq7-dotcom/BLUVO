package com.bluvo.vault.data

import android.content.Context
import android.net.Uri
import android.os.Environment
import android.provider.MediaStore
import androidx.documentfile.provider.DocumentFile
import com.bluvo.vault.VaultItem
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.util.UUID

class VaultRepository(private val context: Context) {
    private val vaultDir: File = File(context.filesDir, "vault").apply { mkdirs() }
    private val crypto = Crypto(context)

    private fun listVaultFiles(): List<File> =
        vaultDir.listFiles()?.filter { it.isFile } ?: emptyList()

    suspend fun listItems(): List<VaultItem> = withContext(Dispatchers.IO) {
        listVaultFiles().map { f ->
            VaultItem(
                id = f.name.substringBefore("_"),
                name = f.name.substringAfter("_"),
                type = if (f.name.substringAfter("_").contains(".").not()) "unknown"
                       else if (isVideoExt(f.name.substringAfterLast("."))) "video" else "image",
                size = f.length(),
                addedAt = f.lastModified(),
                filePath = f.absolutePath
            )
        }.sortedByDescending { it.addedAt }
    }

    suspend fun importFromUri(uri: Uri): Boolean = withContext(Dispatchers.IO) {
        try {
            val contentResolver = context.contentResolver
            val name = queryDisplayName(uri) ?: "file_${System.currentTimeMillis()}"
            val tmp = File(vaultDir, "tmp_$name")
            contentResolver.openInputStream(uri)?.use { inp ->
                tmp.outputStream().use { out -> inp.copyTo(out) }
            } ?: return@withContext false
            val id = UUID.randomUUID().toString().take(8)
            val finalName = "${id}_$name"
            val dest = File(vaultDir, finalName)
            crypto.encryptFile(tmp, dest)
            tmp.delete()
            // حذف الأصل من المعرض
            try {
                contentResolver.delete(uri, null, null)
            } catch (_: Exception) { /* بعض الصور لا يمكن حذفها */ }
            true
        } catch (e: Exception) {
            e.printStackTrace()
            false
        }
    }

    suspend fun restoreItem(item: VaultItem): Boolean = withContext(Dispatchers.IO) {
        try {
            val src = File(item.filePath)
            val outDir = File(Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_PICTURES), "BLUVO")
            outDir.mkdirs()
            val dest = File(outDir, item.name)
            crypto.decryptFile(src, dest)
            // إبلاغ المعرض بالملف الجديد
            try {
                val values = android.content.ContentValues().apply {
                    put(MediaStore.Images.Media.DISPLAY_NAME, item.name)
                    put(MediaStore.Images.Media.MIME_TYPE, if (item.type == "video") "video/mp4" else "image/jpeg")
                    put(MediaStore.Images.Media.DATA, dest.absolutePath)
                }
                context.contentResolver.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, values)
            } catch (_: Exception) {}
            src.delete()
            true
        } catch (e: Exception) {
            e.printStackTrace()
            false
        }
    }

    suspend fun deleteItem(item: VaultItem): Boolean = withContext(Dispatchers.IO) {
        try { File(item.filePath).delete() } catch (e: Exception) { false }
    }

    fun createTempDecrypted(item: VaultItem): File {
        val tmp = File(context.cacheDir, "view_${item.id}_${item.name}")
        crypto.decryptFile(File(item.filePath), tmp)
        return tmp
    }

    private fun queryDisplayName(uri: Uri): String? {
        var name: String? = null
        context.contentResolver.query(uri, arrayOf(MediaStore.MediaColumns.DISPLAY_NAME), null, null, null)?.use { c ->
            if (c.moveToFirst()) name = c.getString(0)
        }
        return name
    }

    private fun isVideoExt(ext: String): Boolean =
        listOf("mp4", "mkv", "mov", "avi", "3gp", "webm").contains(ext.lowercase())
}
