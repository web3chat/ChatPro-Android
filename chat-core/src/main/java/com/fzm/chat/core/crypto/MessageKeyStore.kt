package com.fzm.chat.core.crypto

import android.content.Context
import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyProperties
import android.util.Base64
import com.zjy.architecture.Arch
import com.zjy.architecture.ext.bytes2Hex
import java.security.KeyStore
import java.security.MessageDigest
import javax.crypto.Cipher
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey
import javax.crypto.spec.GCMParameterSpec

/**
 * 阶段 4：消息身份密钥的本地存储。
 *
 * - 私钥由设备端随机生成（secp256k1），不上传后台；
 * - 私钥用 Android Keystore 中不可导出的 AES-256 密钥加密后存 App 私有 SharedPreferences；
 * - 公钥/地址绑定证书明文存储（都是公开信息）。
 */
object MessageKeyStore {

    private const val ANDROID_KEYSTORE = "AndroidKeyStore"
    private const val PREFIX_PRIV = "msg_priv_"
    private const val PREFIX_PUB = "msg_pub_"
    private const val PREFIX_CERT = "msg_cert_"
    private const val GCM_TAG_BITS = 128
    private const val GCM_IV_LENGTH = 12

    private val prefs by lazy {
        Arch.context.getSharedPreferences(
            "${Arch.context.packageName}.MessageKeys",
            Context.MODE_PRIVATE
        )
    }

    data class KeyPairHex(val publicKey: String, val privateKey: String)

    @Synchronized
    fun getOrCreate(address: String): KeyPairHex? {
        if (address.isEmpty()) return null
        val storedPub = prefs.getString(PREFIX_PUB + address, null)
        val storedCipher = prefs.getString(PREFIX_PRIV + address, null)
        if (!storedPub.isNullOrEmpty() && !storedCipher.isNullOrEmpty()) {
            val priv = decrypt(storedCipher, address)?.let { String(it) }
            if (!priv.isNullOrEmpty() && priv.length == 64) {
                return KeyPairHex(storedPub, priv)
            }
        }
        return generate(address)
    }

    fun privateKeyHex(address: String): String? = getOrCreate(address)?.privateKey

    fun publicKeyHex(address: String): String? = getOrCreate(address)?.publicKey

    fun cert(address: String): String? = prefs.getString(PREFIX_CERT + address, null)

    fun setCert(address: String, cert: String) {
        prefs.edit().putString(PREFIX_CERT + address, cert).apply()
    }

    fun clearCert(address: String) {
        prefs.edit().remove(PREFIX_CERT + address).apply()
    }

    private fun generate(address: String): KeyPairHex? {
        return try {
            val keyPair = ECCUtils.genECKeyPair()
            val privBytes = with(ECCUtils) { keyPair.private.toBytes() }
            val pubBytes = with(ECCUtils) { keyPair.public.toBytes(true) }
            val privHex = normalizePrivate(privBytes).bytes2Hex()
            val pubHex = pubBytes.bytes2Hex()
            val cipher = encrypt(privHex.toByteArray(), address)
            prefs.edit()
                .putString(PREFIX_PUB + address, pubHex)
                .putString(PREFIX_PRIV + address, cipher)
                .remove(PREFIX_CERT + address)
                .apply()
            KeyPairHex(pubHex, privHex)
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }

    /** BigInteger(1, bytes).toByteArray() 可能带符号位或不足 32 字节，统一为 32 字节。 */
    private fun normalizePrivate(bytes: ByteArray): ByteArray {
        var raw = bytes
        if (raw.size > 32) {
            raw = raw.copyOfRange(raw.size - 32, raw.size)
        }
        if (raw.size < 32) {
            val padded = ByteArray(32)
            System.arraycopy(raw, 0, padded, 32 - raw.size, raw.size)
            raw = padded
        }
        return raw
    }

    private fun encrypt(plain: ByteArray, address: String): String {
        val cipher = Cipher.getInstance("AES/GCM/NoPadding")
        cipher.init(Cipher.ENCRYPT_MODE, aesKey(address))
        val iv = cipher.iv
        val encrypted = cipher.doFinal(plain)
        return Base64.encodeToString(iv + encrypted, Base64.NO_WRAP)
    }

    private fun decrypt(data: String, address: String): ByteArray? {
        return try {
            val raw = Base64.decode(data, Base64.NO_WRAP)
            if (raw.size <= GCM_IV_LENGTH) return null
            val iv = raw.copyOfRange(0, GCM_IV_LENGTH)
            val encrypted = raw.copyOfRange(GCM_IV_LENGTH, raw.size)
            val cipher = Cipher.getInstance("AES/GCM/NoPadding")
            cipher.init(Cipher.DECRYPT_MODE, aesKey(address), GCMParameterSpec(GCM_TAG_BITS, iv))
            cipher.doFinal(encrypted)
        } catch (e: Exception) {
            null
        }
    }

    private fun aesKey(address: String): SecretKey {
        val alias = alias(address)
        val keyStore = KeyStore.getInstance(ANDROID_KEYSTORE).apply { load(null) }
        (keyStore.getEntry(alias, null) as? KeyStore.SecretKeyEntry)?.let {
            return it.secretKey
        }
        val generator = KeyGenerator.getInstance(KeyProperties.KEY_ALGORITHM_AES, ANDROID_KEYSTORE)
        generator.init(
            KeyGenParameterSpec.Builder(
                alias,
                KeyProperties.PURPOSE_ENCRYPT or KeyProperties.PURPOSE_DECRYPT
            )
                .setBlockModes(KeyProperties.BLOCK_MODE_GCM)
                .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE)
                .setKeySize(256)
                .build()
        )
        return generator.generateKey()
    }

    private fun alias(address: String): String {
        val digest = MessageDigest.getInstance("SHA-256").digest(address.toByteArray())
        return "txchat-msg-" + digest.bytes2Hex().take(24)
    }
}
