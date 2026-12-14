package com.bluvo.vault.data

import android.content.ContentValues
import android.content.Context
import android.net.Uri
import android.os.Environment
import android.provider.MediaStore
import androidx.security.crypto.EncryptedFile
import androidx.security.crypto.MasterKey
import com.bluvo.vault.VaultItem
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.util.UUID

class VaultRepository(private val context: Context) {
    private val vaultDir: File = File(context.filesDir, "vault").apply { mkdirs() }
    private val masterKey = MasterKey.Builder(context)
        .setKeyScheme(MasterKey.KeyScheme.AES256_GCM)
        .build()

    private fun listVaultFiles(): List<File> =
        vaultDir.listFiles()?.filter { it.isFile && !it.name.startsWith("tmp_") } ?: emptyList()

    suspend fun listItems(): List<VaultItem> = withContext(Dispatchers.IO) {
        listVaultFiles().map { f ->
            val id = f.name.substringBefore("_")
            val name = f.name.substringAfter("_")
            val ext = name.substringAfterLast(".", "").lowercase()
            VaultItem(
                id = id,
                name = name,
                type = if (listOf("mp4","mkv","mov","avi","3gp","webm").contains(ext)) "video" else "image",
                size = f.length(),
                addedAt = f.lastModified(),
                filePath = f.absolutePath
            )
        }.sortedByDescending { it.addedAt }
    }

    suspend fun importFromUri(uri: Uri): Boolean = withContext(Dispatchers.IO) {
        try {
            val name = queryDisplayName(uri) ?: "file_${System.currentTimeMillis()}.jpg"
            val tmp = File(context.cacheDir, "import_tmp_${System.currentTimeMillis()}")
            context.contentResolver.openInputStream(uri)?.use { inp ->
                tmp.outputStream().use { out -> inp.copyTo(out) }
            } ?: return@withContext false

            val id = UUID.randomUUID().toString().take(8)
            val dest = File(vaultDir, "${id}_$name")
            if (dest.exists()) dest.delete()

            val encrypted = EncryptedFile.Builder(
                context,
                dest,
                masterKey,
                EncryptedFile.FileEncryptionScheme.AES256_GCM_HKDF_4KB
            ).build()
            encrypted.openFileOutput().use { out ->
                tmp.inputStream().use { inp -> inp.copyTo(out) }
            }
            tmp.delete()

            // احذف الأصل من المعرض (به quietly)
            try { context.contentResolver.delete(uri, null, null) } catch (_: Exception) {}

            dest.exists() && dest.length() > 0
        } catch (e: Exception) {
            e.printStackTrace()
            false
        }
    }

    suspend fun restoreItem(item: VaultItem): Boolean = withContext(Dispatchers.IO) {
        try {
            val src = File(item.filePath)
            val outDir = File(
                Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_PICTURES),
                "BLUVO"
            ).apply { mkdirs() }
            val dest = File(outDir, item.name)
            val dec = EncryptedFile.Builder(
                context, src, masterKey,
                EncryptedFile.FileEncryptionScheme.AES256_GCM_HKDF_4KB
            ).build()
            dec.openFileInput().use { inp ->
                dest.outputStream().use { out -> inp.copyTo(out) }
            }
            try {
                val values = ContentValues().apply {
                    put(MediaStore.MediaColumns.DISPLAY_NAME, item.name)
                    put(MediaStore.MediaColumns.MIME_TYPE, if (item.type == "video") "video/mp4" else "image/jpeg")
                    put(MediaStore.MediaColumns.DATA, dest.absolutePath)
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
        try { File(item.filePath).delete() } catch (_: Exception) { false }
    }

    fun createTempDecrypted(item: VaultItem): File {
        val tmp = File(context.cacheDir, "view_${item.id}_${item.name}")
        val dec = EncryptedFile.Builder(
            context, File(item.filePath), masterKey,
            EncryptedFile.FileEncryptionScheme.AES256_GCM_HKDF_4KB
        ).build()
        dec.openFileInput().use { inp ->
            tmp.outputStream().use { out -> inp.copyTo(out) }
        }
        return tmp
    }

    private fun queryDisplayName(uri: Uri): String? {
        var name: String? = null
        context.contentResolver.query(
            uri, arrayOf(MediaStore.MediaColumns.DISPLAY_NAME), null, null, null
        )?.use { c -> if (c.moveToFirst()) name = c.getString(0) }
        return name
    }
}
