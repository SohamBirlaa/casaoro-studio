package com.casaoro.studio.core.security

import android.content.Context
import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyProperties
import android.util.Base64
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.casaoro.studio.domain.model.AppThemeMode
import com.casaoro.studio.domain.model.UserProfile
import com.casaoro.studio.domain.model.UserRole
import dagger.hilt.android.qualifiers.ApplicationContext
import java.security.KeyStore
import javax.crypto.Cipher
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey
import javax.crypto.spec.GCMParameterSpec
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

private val Context.casaOroDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "casaoro_secure_prefs",
)

interface TokenStorage {
    val userFlow: Flow<UserProfile?>
    val themeFlow: Flow<AppThemeMode>

    suspend fun saveSession(
        accessToken: String,
        refreshToken: String,
        user: UserProfile,
    )

    suspend fun saveUser(user: UserProfile)
    suspend fun getAccessToken(): String?
    suspend fun getRefreshToken(): String?
    suspend fun clearSession()
    suspend fun setThemeMode(mode: AppThemeMode)
}

@Singleton
class EncryptedDataStoreTokenStorage @Inject constructor(
    @ApplicationContext private val context: Context,
) : TokenStorage {

    private val accessKey = stringPreferencesKey("enc_access_token")
    private val refreshKey = stringPreferencesKey("enc_refresh_token")
    private val userIdKey = stringPreferencesKey("user_id")
    private val userEmailKey = stringPreferencesKey("user_email")
    private val userNameKey = stringPreferencesKey("user_name")
    private val userPhoneKey = stringPreferencesKey("user_phone")
    private val userRoleKey = stringPreferencesKey("user_role")
    private val themeKey = stringPreferencesKey("app_theme_mode")

    override val userFlow: Flow<UserProfile?> = context.casaOroDataStore.data.map { prefs ->
        val id = prefs[userIdKey] ?: return@map null
        val email = prefs[userEmailKey] ?: return@map null
        val name = prefs[userNameKey] ?: return@map null
        val role = prefs[userRoleKey] ?: return@map null
        UserProfile(
            id = id,
            email = email,
            fullName = name,
            phone = prefs[userPhoneKey],
            role = UserRole.fromWire(role),
            isActive = true,
        )
    }

    override val themeFlow: Flow<AppThemeMode> = context.casaOroDataStore.data.map { prefs ->
        val raw = prefs[themeKey]
        AppThemeMode.entries.firstOrNull { it.name == raw } ?: AppThemeMode.SYSTEM
    }

    override suspend fun saveSession(
        accessToken: String,
        refreshToken: String,
        user: UserProfile,
    ) {
        val encAccess = KeystoreCrypto.encrypt(accessToken)
        val encRefresh = KeystoreCrypto.encrypt(refreshToken)
        context.casaOroDataStore.edit { prefs ->
            prefs[accessKey] = encAccess
            prefs[refreshKey] = encRefresh
            prefs[userIdKey] = user.id
            prefs[userEmailKey] = user.email
            prefs[userNameKey] = user.fullName
            if (user.phone != null) prefs[userPhoneKey] = user.phone else prefs.remove(userPhoneKey)
            prefs[userRoleKey] = user.role.wireValue
        }
    }

    override suspend fun saveUser(user: UserProfile) {
        context.casaOroDataStore.edit { prefs ->
            prefs[userIdKey] = user.id
            prefs[userEmailKey] = user.email
            prefs[userNameKey] = user.fullName
            if (user.phone != null) prefs[userPhoneKey] = user.phone else prefs.remove(userPhoneKey)
            prefs[userRoleKey] = user.role.wireValue
        }
    }

    override suspend fun getAccessToken(): String? {
        val raw = context.casaOroDataStore.data.first()[accessKey] ?: return null
        return KeystoreCrypto.decrypt(raw)
    }

    override suspend fun getRefreshToken(): String? {
        val raw = context.casaOroDataStore.data.first()[refreshKey] ?: return null
        return KeystoreCrypto.decrypt(raw)
    }

    override suspend fun clearSession() {
        context.casaOroDataStore.edit { prefs ->
            prefs.remove(accessKey)
            prefs.remove(refreshKey)
            prefs.remove(userIdKey)
            prefs.remove(userEmailKey)
            prefs.remove(userNameKey)
            prefs.remove(userPhoneKey)
            prefs.remove(userRoleKey)
        }
    }

    override suspend fun setThemeMode(mode: AppThemeMode) {
        context.casaOroDataStore.edit { prefs ->
            prefs[themeKey] = mode.name
        }
    }
}

internal object KeystoreCrypto {
    private const val KEY_ALIAS = "casaoro_token_aes_key"
    private const val KEYSTORE_PROVIDER = "AndroidKeyStore"
    private const val TRANSFORMATION = "AES/GCM/NoPadding"
    private const val IV_LENGTH = 12
    private const val TAG_BITS = 128

    private fun getOrCreateKey(): SecretKey? = runCatching {
        val ks = KeyStore.getInstance(KEYSTORE_PROVIDER).apply { load(null) }
        val existing = ks.getKey(KEY_ALIAS, null) as? SecretKey
        if (existing != null) return@runCatching existing

        val generator = KeyGenerator.getInstance(KeyProperties.KEY_ALGORITHM_AES, KEYSTORE_PROVIDER)
        generator.init(
            KeyGenParameterSpec.Builder(
                KEY_ALIAS,
                KeyProperties.PURPOSE_ENCRYPT or KeyProperties.PURPOSE_DECRYPT,
            )
                .setBlockModes(KeyProperties.BLOCK_MODE_GCM)
                .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE)
                .setKeySize(256)
                .build(),
        )
        generator.generateKey()
    }.getOrNull()

    fun encrypt(plainText: String): String {
        val key = getOrCreateKey() ?: return "PLAIN:${Base64.encodeToString(plainText.toByteArray(), Base64.NO_WRAP)}"
        val cipher = Cipher.getInstance(TRANSFORMATION)
        cipher.init(Cipher.ENCRYPT_MODE, key)
        val combined = cipher.iv + cipher.doFinal(plainText.toByteArray(Charsets.UTF_8))
        return "AES:${Base64.encodeToString(combined, Base64.NO_WRAP)}"
    }

    fun decrypt(cipherText: String): String? {
        if (cipherText.startsWith("PLAIN:")) {
            return runCatching {
                String(Base64.decode(cipherText.removePrefix("PLAIN:"), Base64.NO_WRAP), Charsets.UTF_8)
            }.getOrNull()
        }
        if (!cipherText.startsWith("AES:")) return null
        val key = getOrCreateKey() ?: return null
        return runCatching {
            val bytes = Base64.decode(cipherText.removePrefix("AES:"), Base64.NO_WRAP)
            val iv = bytes.copyOfRange(0, IV_LENGTH)
            val payload = bytes.copyOfRange(IV_LENGTH, bytes.size)
            val cipher = Cipher.getInstance(TRANSFORMATION)
            cipher.init(Cipher.DECRYPT_MODE, key, GCMParameterSpec(TAG_BITS, iv))
            String(cipher.doFinal(payload), Charsets.UTF_8)
        }.getOrNull()
    }
}
