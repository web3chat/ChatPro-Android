package com.fzm.chat.core.repo

import android.util.Base64
import android.util.Log
import com.fzm.chat.W
import com.fzm.chat.core.crypto.ECCUtils
import com.fzm.chat.core.crypto.MessageKeyStore
import com.fzm.chat.core.data.bean.MessageKeyView
import com.fzm.chat.core.utils.CipherUtils
import com.zjy.architecture.ext.hex2Bytes
import java.util.concurrent.ConcurrentHashMap

/**
 * 阶段 4：消息身份公钥的注册、缓存与证书校验。
 *
 * - 自己的私钥只存在设备安全存储（[MessageKeyStore]），从不上传；
 * - 后台保存公钥 + 链账号密钥签发的地址绑定证书；
 * - 好友公钥按地址拉取并缓存，使用前校验证书链（地址 -> 链公钥 -> 消息公钥）。
 */
class MessageKeyRepository(
    private val backupRepository: BackupRepository
) {

    companion object {
        private const val TAG = "MessageKey"
        private const val CACHE_TTL_MS = 5 * 60 * 1000L
        private const val CERT_DOMAIN = "tanxin-msg-key-v1"
    }

    private data class Cached(val at: Long, val keys: List<MessageKeyView>)

    private val cache = ConcurrentHashMap<String, Cached>()

    /**
     * 确保当前账号在本设备的消息公钥已注册（幂等）。注册成功后缓存证书。
     */
    suspend fun ensureOwnKeyRegistered(address: String, deviceId: String): Boolean {
        if (!W.PHONE_LOGIN_ONLY || address.isEmpty()) return false
        val keyPair = MessageKeyStore.getOrCreate(address) ?: return false
        val storedCert = MessageKeyStore.cert(address)
        if (!storedCert.isNullOrEmpty() && MessageKeyStore.publicKeyHex(address) == keyPair.publicKey) {
            return true
        }
        val result = backupRepository.registerMessageKey(deviceId, keyPair.publicKey, 1)
        val view = result.dataOrNull()?.key
        if (result.isSucceed() && !view?.cert.isNullOrEmpty()) {
            MessageKeyStore.setCert(address, view!!.cert!!)
            cache.remove(address)
            Log.d(TAG, "own message key registered: ${keyPair.publicKey}")
            return true
        }
        Log.w(TAG, "register message key failed: ${result.errorOrNull()?.message}")
        return false
    }

    /** 对方所有通过证书校验的生效公钥（最新在前）。 */
    suspend fun getActiveKeys(address: String): List<MessageKeyView> {
        if (address.isEmpty()) return emptyList()
        val now = System.currentTimeMillis()
        cache[address]?.let {
            if (now - it.at < CACHE_TTL_MS) return it.keys
        }
        val data = backupRepository.getMessageKeys(address).dataOrNull()
        if (data == null) {
            return cache[address]?.keys.orEmpty()
        }
        val chainPubKey = data.chainPubKey.orEmpty()
        val verified = data.keys.orEmpty().filter { verify(address, chainPubKey, it) }
        if (verified.size != data.keys.orEmpty().size) {
            Log.w(TAG, "some msg keys failed cert verify, address=$address")
        }
        cache[address] = Cached(now, verified)
        return verified
    }

    /** 发送时使用的对方公钥；取最新一台通过校验的设备。 */
    suspend fun getEncryptionKey(address: String): String? =
        getActiveKeys(address).firstOrNull()?.pubKey

    fun ownPrivateKey(address: String): String? =
        MessageKeyStore.getOrCreate(address)?.privateKey

    private fun verify(address: String, chainPubKey: String, view: MessageKeyView): Boolean {
        val pubKey = view.pubKey ?: return false
        val cert = view.cert ?: return false
        if (chainPubKey.isEmpty()) return false
        return try {
            val parts = cert.split('.', limit = 2)
            if (parts.size != 2) return false
            val payload = Base64.decode(parts[0], Base64.DEFAULT)
            val signature = parts[1].hex2Bytes()
            val chainPubBytes = chainPubKey.hex2Bytes()
            // 链公钥必须能推导出该地址
            if (CipherUtils.pubToAddress(chainPubBytes) != address) return false
            // 证书签名必须由该链公钥签发
            if (!ECCUtils.btcCoinVerify(payload, signature, chainPubBytes)) return false
            val lines = String(payload).split('\n')
            if (lines.size < 8) return false
            if (lines[0] != CERT_DOMAIN) return false
            if (lines[1] != address) return false
            if (lines[3] != pubKey) return false
            val notBefore = lines[6].toLongOrNull() ?: return false
            val notAfter = lines[7].toLongOrNull() ?: return false
            val now = System.currentTimeMillis() / 1000
            now in notBefore..notAfter
        } catch (e: Exception) {
            Log.w(TAG, "verify cert failed: ${e.message}")
            false
        }
    }
}
