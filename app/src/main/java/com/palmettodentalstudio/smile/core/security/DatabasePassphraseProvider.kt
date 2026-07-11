package com.palmettodentalstudio.smile.core.security

import android.content.Context
import android.util.Base64
import androidx.security.crypto.EncryptedSharedPreferences
import androidx.security.crypto.MasterKey
import dagger.hilt.android.qualifiers.ApplicationContext
import java.security.SecureRandom
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Generates and stores (in EncryptedSharedPreferences, itself backed by the
 * Android Keystore) a random passphrase used to encrypt the Room/SQLCipher
 * database that holds assessment drafts and locally cached leads. The
 * passphrase never leaves the device and is not derived from anything
 * guessable, so losing device access (factory reset, app uninstall) makes
 * the on-disk database unreadable, which is the desired behavior for
 * protected health information.
 */
@Singleton
class DatabasePassphraseProvider @Inject constructor(
    @ApplicationContext context: Context,
) {
    private val masterKey = MasterKey.Builder(context)
        .setKeyScheme(MasterKey.KeyScheme.AES256_GCM)
        .build()

    private val prefs = EncryptedSharedPreferences.create(
        context,
        "palmetto_db_key_store",
        masterKey,
        EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV,
        EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM,
    )

    fun getOrCreatePassphrase(): CharArray {
        val existing = prefs.getString(KEY_DB_PASSPHRASE, null)
        if (existing != null) return existing.toCharArray()

        val randomBytes = ByteArray(32).also { SecureRandom().nextBytes(it) }
        val encoded = Base64.encodeToString(randomBytes, Base64.NO_WRAP)
        prefs.edit().putString(KEY_DB_PASSPHRASE, encoded).apply()
        return encoded.toCharArray()
    }

    private companion object {
        const val KEY_DB_PASSPHRASE = "db_passphrase"
    }
}
