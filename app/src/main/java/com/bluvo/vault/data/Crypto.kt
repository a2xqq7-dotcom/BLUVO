package com.bluvo.vault.data

import androidx.security.crypto.EncryptedFile
import androidx.security.crypto.MasterKey
import android.content.Context
import java.io.File

class Crypto(private val context: Context) {
    private val masterKey = MasterKey.Builder(context)
        .setKeyScheme(MasterKey.KeyScheme.AES256_GCM)
        .build()

    fun encryptFile(source: File, dest: File) {
        val encrypted = EncryptedFile.Builder(
            context,
            dest,
            masterKey,
            EncryptedFile.FileEncryptionScheme.AES256_GCM_HKDF_4KB
        ).build()
        encrypted.openFileOutput().use { out ->
            source.inputStream().use { inp -> inp.copyTo(out) }
        }
    }

    fun decryptFile(source: File, dest: File) {
        val encrypted = EncryptedFile.Builder(
            context,
            source,
            masterKey,
            EncryptedFile.FileEncryptionScheme.AES256_GCM_HKDF_4KB
        ).build()
        encrypted.openFileInput().use { inp ->
            dest.outputStream().use { out -> inp.copyTo(out) }
        }
    }
}
