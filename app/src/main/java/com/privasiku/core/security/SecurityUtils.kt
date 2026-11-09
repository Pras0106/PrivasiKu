package com.privasiku.core.security

import android.app.Activity
import android.content.Context
import android.content.SharedPreferences
import android.view.WindowManager
import androidx.security.crypto.EncryptedSharedPreferences
import androidx.security.crypto.MasterKey
import java.security.SecureRandom

/**
 * Security utilities implementing window protection (FLAG_SECURE) and
 * hardware-backed Keystore / EncryptedSharedPreferences for SQLCipher key derivation.
 */
object SecurityUtils {

    private const val SECURE_PREFS_NAME = "privasiku_secure_prefs"
    private const val KEY_SQLCIPHER_PASSPHRASE = "sqlcipher_db_passphrase"

    /**
     * Enforces FLAG_SECURE on the target activity window to block screenshots,
     * screen recordings, and recent app thumbnails of sensitive security data.
     */
    fun enableWindowSecure(activity: Activity) {
        activity.window.setFlags(
            WindowManager.LayoutParams.FLAG_SECURE,
            WindowManager.LayoutParams.FLAG_SECURE
        )
    }

    /**
     * Provides an instance of hardware-backed EncryptedSharedPreferences (AES256-GCM).
     */
    fun getEncryptedSharedPreferences(context: Context): SharedPreferences {
        val masterKey = MasterKey.Builder(context)
            .setKeyScheme(MasterKey.KeyScheme.AES256_GCM)
            .build()

        return EncryptedSharedPreferences.create(
            context,
            SECURE_PREFS_NAME,
            masterKey,
            EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV,
            EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM
        )
    }

    /**
     * Retrieves or lazily generates a high-entropy 256-bit passphrase for SQLCipher database encryption.
     */
    fun getOrCreateDatabasePassphrase(context: Context): ByteArray {
        val prefs = getEncryptedSharedPreferences(context)
        var hexPassphrase = prefs.getString(KEY_SQLCIPHER_PASSPHRASE, null)

        if (hexPassphrase == null) {
            // Generate 32 bytes (256-bit) cryptographically strong random key
            val randomBytes = ByteArray(32)
            SecureRandom().nextBytes(randomBytes)
            hexPassphrase = bytesToHex(randomBytes)
            prefs.edit().putString(KEY_SQLCIPHER_PASSPHRASE, hexPassphrase).apply()
        }

        return hexToBytes(hexPassphrase)
    }

    private fun bytesToHex(bytes: ByteArray): String {
        val hexChars = "0123456789ABCDEF"
        val result = StringBuilder(bytes.size * 2)
        for (b in bytes) {
            val i = b.toInt() and 0xFF
            result.append(hexChars[i ushr 4])
            result.append(hexChars[i and 0x0F])
        }
        return result.toString()
    }

    private fun hexToBytes(hex: String): ByteArray {
        val len = hex.length
        val data = ByteArray(len / 2)
        var i = 0
        while (i < len) {
            data[i / 2] = ((Character.digit(hex[i], 16) shl 4) +
                    Character.digit(hex[i + 1], 16)).toByte()
            i += 2
        }
        return data
    }
}
