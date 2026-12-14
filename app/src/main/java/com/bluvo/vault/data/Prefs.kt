package com.bluvo.vault.data

import android.content.Context
import android.content.SharedPreferences
import java.security.MessageDigest
import java.security.SecureRandom

class Prefs(context: Context) {
    private val sp: SharedPreferences = context.getSharedPreferences("bluvo_prefs", Context.MODE_PRIVATE)

    // Password
    fun isSetupDone(): Boolean = sp.getBoolean("setup_done", false)
    fun setSetupDone(v: Boolean) { sp.edit().putBoolean("setup_done", v).apply() }

    fun setPassword(pass: String) {
        val salt = randomSalt()
        sp.edit()
            .putString("pwd_salt", salt)
            .putString("pwd_hash", hash(pass, salt))
            .apply()
    }

    fun verifyPassword(pass: String): Boolean {
        val salt = sp.getString("pwd_salt", null) ?: return false
        val hashStored = sp.getString("pwd_hash", null) ?: return false
        return hash(pass, salt) == hashStored
    }

    // Security questions
    fun setSecurityQuestions(qs: List<Pair<String, String>>) {
        // qs = [(question, answer), ...]
        val e = sp.edit()
        qs.forEachIndexed { i, (q, a) ->
            val salt = randomSalt()
            e.putString("sq_q$i", q)
            e.putString("sq_salt$i", salt)
            e.putString("sq_hash$i", hash(a, salt))
        }
        e.apply()
    }

    fun getSecurityQuestion(index: Int): String? = sp.getString("sq_q$index", null)

    fun verifySecurityAnswer(index: Int, answer: String): Boolean {
        val salt = sp.getString("sq_salt$index", null) ?: return false
        val hashStored = sp.getString("sq_hash$index", null) ?: return false
        return hash(answer, salt) == hashStored
    }

    // Lockout
    fun getFailedAttempts(): Int = sp.getInt("failed_attempts", 0)
    fun incrementFailedAttempts() { sp.edit().putInt("failed_attempts", getFailedAttempts() + 1).apply() }
    fun resetFailedAttempts() { sp.edit().putInt("failed_attempts", 0).apply() }

    fun getLockoutUntil(): Long = sp.getLong("lockout_until", 0L)
    fun setLockoutUntil(t: Long) { sp.edit().putLong("lockout_until", t).apply() }

    // Biometric
    fun isBiometricEnabled(): Boolean = sp.getBoolean("bio_enabled", false)
    fun setBiometricEnabled(v: Boolean) { sp.edit().putBoolean("bio_enabled", v).apply() }

    // Theme
    fun isDarkTheme(): Boolean = sp.getBoolean("dark_theme", true)
    fun setDarkTheme(v: Boolean) { sp.edit().putBoolean("dark_theme", v).apply() }

    // Helpers
    private fun randomSalt(): String {
        val bytes = ByteArray(16)
        SecureRandom().nextBytes(bytes)
        return bytes.joinToString("") { "%02x".format(it) }
    }

    private fun hash(input: String, salt: String): String {
        val md = MessageDigest.getInstance("SHA-256")
        val bytes = md.digest((salt + input).toByteArray(Charsets.UTF_8))
        return bytes.joinToString("") { "%02x".format(it) }
    }
    fun getLockTimeoutSeconds(): Int = sp.getInt("lock_timeout", 0)
    fun setLockTimeoutSeconds(v: Int) { sp.edit().putInt("lock_timeout", v).apply() }
}
