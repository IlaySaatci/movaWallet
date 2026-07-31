package com.mova.wallet.security

import android.content.Context
import android.content.SharedPreferences
import android.os.Build
import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyPermanentlyInvalidatedException
import android.security.keystore.KeyProperties
import android.util.Base64
import androidx.biometric.BiometricManager
import androidx.biometric.BiometricManager.Authenticators.BIOMETRIC_STRONG
import androidx.biometric.BiometricPrompt
import androidx.core.content.ContextCompat
import androidx.fragment.app.FragmentActivity
import androidx.security.crypto.EncryptedSharedPreferences
import androidx.security.crypto.MasterKey
import java.security.KeyStore
import javax.crypto.Cipher
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey
import javax.crypto.spec.GCMParameterSpec

/**
 * Production-oriented auth helper for the case study (Q2).
 *
 * Not wired into the wallet UI on purpose — brief asks for a corrected class,
 * not a full login flow.
 */
class AuthManager private constructor(context: Context) {

    private val appContext = context.applicationContext

    @Volatile
    private var sessionToken: String? = null

    private val encryptedPrefs: SharedPreferences by lazy {
        val masterKey = MasterKey.Builder(appContext)
            .setKeyScheme(MasterKey.KeyScheme.AES256_GCM)
            .build()

        EncryptedSharedPreferences.create(
            appContext,
            PREFS_NAME,
            masterKey,
            EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV,
            EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM
        )
    }

    val isLoggedIn: Boolean
        get() = !sessionToken.isNullOrBlank() || encryptedPrefs.contains(KEY_AUTH_TOKEN)

    fun saveUserCredentials(token: String, pin: String) {
        require(token.isNotBlank()) { "token must not be blank" }
        require(pin.length in 4..8 && pin.all(Char::isDigit)) { "pin must be 4–8 digits" }

        encryptedPrefs.edit()
            .putString(KEY_AUTH_TOKEN, token)
            .putString(KEY_WALLET_PIN, pin)
            .apply()

        sessionToken = token
        ensureBiometricKey()
    }

    fun unlockSession(): Boolean {
        val token = encryptedPrefs.getString(KEY_AUTH_TOKEN, null) ?: return false
        sessionToken = token
        return true
    }

    fun getSessionToken(): String? = sessionToken

    fun verifyPin(pin: String): Boolean {
        val stored = encryptedPrefs.getString(KEY_WALLET_PIN, null) ?: return false
        return stored == pin
    }

    fun canUseStrongBiometric(): Boolean {
        val manager = BiometricManager.from(appContext)
        return manager.canAuthenticate(BIOMETRIC_STRONG) == BiometricManager.BIOMETRIC_SUCCESS
    }

    fun authenticateWithBiometrics(
        activity: FragmentActivity,
        onResult: (BiometricAuthResult) -> Unit
    ) {
        if (!canUseStrongBiometric()) {
            onResult(BiometricAuthResult.Unavailable)
            return
        }

        val cipher = try {
            getCipherForBiometricDecrypt()
        } catch (_: KeyPermanentlyInvalidatedException) {
            clearBiometricKeyAndBlob()
            onResult(BiometricAuthResult.KeyInvalidated)
            return
        } catch (_: Exception) {
            onResult(BiometricAuthResult.Error("Biometric crypto setup failed"))
            return
        }

        val executor = ContextCompat.getMainExecutor(activity)
        val prompt = BiometricPrompt(
            activity,
            executor,
            object : BiometricPrompt.AuthenticationCallback() {
                override fun onAuthenticationSucceeded(result: BiometricPrompt.AuthenticationResult) {
                    val cryptoCipher = result.cryptoObject?.cipher
                    if (cryptoCipher == null) {
                        onResult(BiometricAuthResult.Error("Missing CryptoObject"))
                        return
                    }
                    try {
                        decryptAuthBlob(cryptoCipher)
                        if (!unlockSession()) {
                            onResult(BiometricAuthResult.Error("No stored credentials"))
                            return
                        }
                        onResult(BiometricAuthResult.Success)
                    } catch (_: KeyPermanentlyInvalidatedException) {
                        clearBiometricKeyAndBlob()
                        onResult(BiometricAuthResult.KeyInvalidated)
                    } catch (e: Exception) {
                        onResult(BiometricAuthResult.Error(e.message ?: "Decrypt failed"))
                    }
                }

                override fun onAuthenticationError(errorCode: Int, errString: CharSequence) {
                    if (errorCode == BiometricPrompt.ERROR_USER_CANCELED ||
                        errorCode == BiometricPrompt.ERROR_NEGATIVE_BUTTON
                    ) {
                        onResult(BiometricAuthResult.Cancelled)
                    } else {
                        onResult(BiometricAuthResult.Error(errString.toString()))
                    }
                }

                override fun onAuthenticationFailed() {
                    // Wrong biometric attempt; prompt stays open.
                }
            }
        )

        val promptInfo = BiometricPrompt.PromptInfo.Builder()
            .setTitle("Unlock your wallet")
            .setSubtitle("Confirm biometrics to continue")
            .setNegativeButtonText("Cancel")
            .setAllowedAuthenticators(BIOMETRIC_STRONG)
            .build()

        prompt.authenticate(promptInfo, BiometricPrompt.CryptoObject(cipher))
    }

    fun enrollBiometricUnlock(): Boolean {
        if (!canUseStrongBiometric()) return false
        return try {
            ensureBiometricKey()
            val cipher = Cipher.getInstance(TRANSFORMATION)
            cipher.init(Cipher.ENCRYPT_MODE, getBiometricSecretKey())
            val iv = cipher.iv
            val ciphertext = cipher.doFinal(AUTH_BLOB_PAYLOAD.toByteArray(Charsets.UTF_8))
            encryptedPrefs.edit()
                .putString(KEY_BIOMETRIC_IV, Base64.encodeToString(iv, Base64.NO_WRAP))
                .putString(KEY_BIOMETRIC_BLOB, Base64.encodeToString(ciphertext, Base64.NO_WRAP))
                .apply()
            true
        } catch (_: Exception) {
            false
        }
    }

    fun logout() {
        sessionToken = null
        encryptedPrefs.edit().clear().apply()
        deleteBiometricKey()
    }

    private fun ensureBiometricKey() {
        val keyStore = KeyStore.getInstance(ANDROID_KEYSTORE).apply { load(null) }
        if (keyStore.containsAlias(BIOMETRIC_KEY_ALIAS)) return

        val keyGenerator = KeyGenerator.getInstance(
            KeyProperties.KEY_ALGORITHM_AES,
            ANDROID_KEYSTORE
        )

        val builder = KeyGenParameterSpec.Builder(
            BIOMETRIC_KEY_ALIAS,
            KeyProperties.PURPOSE_ENCRYPT or KeyProperties.PURPOSE_DECRYPT
        )
            .setBlockModes(KeyProperties.BLOCK_MODE_GCM)
            .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE)
            .setKeySize(256)
            .setUserAuthenticationRequired(true)
            .setInvalidatedByBiometricEnrollment(true)

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            builder.setUserAuthenticationParameters(
                0,
                KeyProperties.AUTH_BIOMETRIC_STRONG
            )
        } else {
            @Suppress("DEPRECATION")
            builder.setUserAuthenticationValidityDurationSeconds(-1)
        }

        keyGenerator.init(builder.build())
        keyGenerator.generateKey()
    }

    private fun getBiometricSecretKey(): SecretKey {
        val keyStore = KeyStore.getInstance(ANDROID_KEYSTORE).apply { load(null) }
        return keyStore.getKey(BIOMETRIC_KEY_ALIAS, null) as SecretKey
    }

    private fun getCipherForBiometricDecrypt(): Cipher {
        ensureBiometricKey()
        val ivB64 = encryptedPrefs.getString(KEY_BIOMETRIC_IV, null)
            ?: error("Biometric unlock not enrolled")
        val iv = Base64.decode(ivB64, Base64.NO_WRAP)

        val cipher = Cipher.getInstance(TRANSFORMATION)
        cipher.init(
            Cipher.DECRYPT_MODE,
            getBiometricSecretKey(),
            GCMParameterSpec(128, iv)
        )
        return cipher
    }

    private fun decryptAuthBlob(cipher: Cipher) {
        val blobB64 = encryptedPrefs.getString(KEY_BIOMETRIC_BLOB, null)
            ?: error("Biometric unlock not enrolled")
        val blob = Base64.decode(blobB64, Base64.NO_WRAP)
        val plain = cipher.doFinal(blob)
        check(String(plain, Charsets.UTF_8) == AUTH_BLOB_PAYLOAD) {
            "Unexpected auth blob"
        }
    }

    private fun clearBiometricKeyAndBlob() {
        encryptedPrefs.edit()
            .remove(KEY_BIOMETRIC_IV)
            .remove(KEY_BIOMETRIC_BLOB)
            .apply()
        deleteBiometricKey()
    }

    private fun deleteBiometricKey() {
        runCatching {
            val keyStore = KeyStore.getInstance(ANDROID_KEYSTORE).apply { load(null) }
            if (keyStore.containsAlias(BIOMETRIC_KEY_ALIAS)) {
                keyStore.deleteEntry(BIOMETRIC_KEY_ALIAS)
            }
        }
    }

    sealed class BiometricAuthResult {
        data object Success : BiometricAuthResult()
        data object Cancelled : BiometricAuthResult()
        data object Unavailable : BiometricAuthResult()
        data object KeyInvalidated : BiometricAuthResult()
        data class Error(val message: String) : BiometricAuthResult()
    }

    companion object {
        private const val ANDROID_KEYSTORE = "AndroidKeyStore"
        private const val BIOMETRIC_KEY_ALIAS = "mova_wallet_biometric_aes"
        private const val TRANSFORMATION = "AES/GCM/NoPadding"
        private const val AUTH_BLOB_PAYLOAD = "mova.wallet.biometric.unlock"

        private const val PREFS_NAME = "mova_secure_auth"
        private const val KEY_AUTH_TOKEN = "auth_token"
        private const val KEY_WALLET_PIN = "wallet_pin"
        private const val KEY_BIOMETRIC_IV = "biometric_iv"
        private const val KEY_BIOMETRIC_BLOB = "biometric_blob"

        @Volatile
        private var instance: AuthManager? = null

        fun getInstance(context: Context): AuthManager {
            return instance ?: synchronized(this) {
                instance ?: AuthManager(context.applicationContext).also { instance = it }
            }
        }
    }
}
