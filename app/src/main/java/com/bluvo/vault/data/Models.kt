package com.bluvo.vault

import android.net.Uri

data class VaultItem(
    val id: String,
    val name: String,
    val type: String, // "image" or "video"
    val size: Long,
    val addedAt: Long,
    val filePath: String
)

enum class Screen {
    SPLASH, SETUP, LOCK, HOME, VIEWER, SETTINGS
}

data class SecurityQuestion(
    val id: Int,
    val text: String
)
