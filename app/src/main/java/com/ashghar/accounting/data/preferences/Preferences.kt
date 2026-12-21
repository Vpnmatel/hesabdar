package com.ashghar.accounting.data.preferences

import android.content.Context
import androidx.security.crypto.EncryptedSharedPreferences
import androidx.security.crypto.MasterKeys

class SecurePreferences(private val prefs: android.content.SharedPreferences) {
    companion object {
        /**
         * Creates encrypted prefs, falling back to plain SharedPreferences if
         * the Android Keystore is broken/unavailable (a known issue on some
         * MIUI/HyperOS devices). Better a working app than a crash loop.
         */
        fun create(context: Context): SecurePreferences {
            return try {
                val masterKeyAlias = MasterKeys.getOrCreate(MasterKeys.AES256_GCM_SPEC)
                val sharedPrefs = EncryptedSharedPreferences.create(
                    "secure_prefs",
                    masterKeyAlias,
                    context,
                    EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV,
                    EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM
                )
                SecurePreferences(sharedPrefs)
            } catch (e: Throwable) {
                SecurePreferences(context.getSharedPreferences("secure_prefs_fallback", Context.MODE_PRIVATE))
            }
        }

        const val KEY_PIN_HASH = "pin_hash"
        const val KEY_BIOMETRIC_ENABLED = "biometric_enabled"
        const val KEY_THEME = "theme"
        const val KEY_CURRENCY = "currency"
        const val KEY_FIRST_RUN = "first_run"
        const val KEY_BACKUP_PASSWORD = "backup_password"
        const val KEY_AUTO_BACKUP = "auto_backup"
        const val KEY_SMS_PERMISSION_GRANTED = "sms_permission_granted"
    }

    fun putString(key: String, value: String?) {
        prefs.edit().putString(key, value).apply()
    }

    fun getString(key: String, default: String = ""): String = prefs.getString(key, default) ?: default

    fun putBoolean(key: String, value: Boolean) {
        prefs.edit().putBoolean(key, value).apply()
    }

    fun getBoolean(key: String, default: Boolean = false): Boolean = prefs.getBoolean(key, default)

    fun putLong(key: String, value: Long) {
        prefs.edit().putLong(key, value).apply()
    }

    fun getLong(key: String, default: Long = 0L): Long = prefs.getLong(key, default)

    fun putInt(key: String, value: Int) {
        prefs.edit().putInt(key, value).apply()
    }

    fun getInt(key: String, default: Int = 0): Int = prefs.getInt(key, default)

    fun clear() {
        prefs.edit().clear().apply()
    }
}

class AppPreferences(private val prefs: android.content.SharedPreferences) {
    companion object {
        fun create(context: Context): AppPreferences {
            return AppPreferences(context.getSharedPreferences("app_prefs", Context.MODE_PRIVATE))
        }

        const val KEY_THEME = "theme_mode"
        const val KEY_LANGUAGE = "language"
        const val KEY_DEFAULT_ACCOUNT = "default_account"
        const val KEY_SHOW_BALANCE = "show_balance"
        const val KEY_DATE_FORMAT = "date_format"
    }

    fun putString(key: String, value: String?) {
        prefs.edit().putString(key, value).apply()
    }

    fun getString(key: String, default: String = ""): String = prefs.getString(key, default) ?: default

    fun putBoolean(key: String, value: Boolean) {
        prefs.edit().putBoolean(key, value).apply()
    }

    fun getBoolean(key: String, default: Boolean = false): Boolean = prefs.getBoolean(key, default)

    fun putLong(key: String, value: Long) {
        prefs.edit().putLong(key, value).apply()
    }

    fun getLong(key: String, default: Long = 0L): Long = prefs.getLong(key, default)

    fun putInt(key: String, value: Int) {
        prefs.edit().putInt(key, value).apply()
    }

    fun getInt(key: String, default: Int = 0): Int = prefs.getInt(key, default)

    fun putStringSet(key: String, value: Set<String>) {
        prefs.edit().putStringSet(key, value).apply()
    }

    fun getStringSet(key: String, default: Set<String> = emptySet()): Set<String> = prefs.getStringSet(key, default) ?: default
}
