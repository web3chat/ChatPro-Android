package com.fzm.chat.core.processor

import com.fzm.arch.connection.exception.CipherException
import com.fzm.arch.connection.processor.Processor
import com.fzm.chat.W
import com.fzm.chat.core.crypto.decrypt
import com.fzm.chat.core.data.AppPreference
import com.fzm.chat.core.data.ChatConst
import com.fzm.chat.core.data.bean.getPubKey
import com.fzm.chat.core.data.local.ContactManager
import com.fzm.chat.core.repo.MessageKeyRepository
import com.fzm.chat.core.session.LoginDelegate
import com.fzm.chat.core.utils.CipherUtils
import walletapi.Walletapi
import com.google.protobuf.ByteString
import com.zjy.architecture.util.logD
import com.zjy.architecture.util.logE
import com.zjy.architecture.util.logI
import dtalk.biz.Biz

/**
 * @author zhengjy
 * @since 2020/12/07
 * Description:消息解密相关操作
 */
class DecryptProcessor(
    private val contactManager: ContactManager,
    private val delegate: LoginDelegate,
    private val messageKeyRepository: MessageKeyRepository
) : Processor<Biz.Message> {

    override suspend fun process(server: String, message: Biz.Message): Biz.Message? {
        logD(
            "MsgFlow",
            "[recv] decrypt msgId=${message.msgId} logId=${message.logId} channel=${message.channelType} " +
                "from=${message.from} target=${message.target} type=${message.msgType} size=${message.msg.size()}"
        )
        if (message.channelType == ChatConst.GROUP_CHANNEL) {
            val sender = contactManager.getGroupInfo(message.target, server)
            try {
                val start = System.nanoTime()
                if (sender.key == null || sender.key == ChatConst.INVALID_AES_KEY) {
                    throw CipherException("Decrypt failed! group: empty key")
                }
                val decrypted = message.msg.toByteArray().decrypt(sender.key)
                val end = System.nanoTime()
                logI("Decrypt time group: ${(end - start) / 1e6}ms")
                logD("MsgFlow", "[recv] decrypt ok group=${message.target} logId=${message.logId} size=${decrypted.size}")
                return message.rebuildContent(decrypted)
            } catch (e: Exception) {
                logD("Decrypt failed! group:${message.target}, logId:${message.logId}, aes_key:${sender.key}")
                logE("MsgFlow", "[recv] decrypt failed group=${message.target} logId=${message.logId}: ${e.message}")
                if (sender.key == ChatConst.INVALID_AES_KEY) {
                    throw Exception("can't get group key, ignore message")
                } else {
                    throw CipherException("Decrypt failed! group:${message.target}, logId:${message.logId}", e)
                }
            }
        } else if (W.PHONE_LOGIN_ONLY) {
            return decryptHostedPrivate(message)
        } else {
            val target = getTargetAddress(message)
            val sender = contactManager.getUserInfo(target, true)
            try {
                val start = System.nanoTime()
                val pub = sender.getPubKey()
                val pri = delegate.preference.PRI_KEY
                if (pub.isEmpty()) {
                    throw CipherException("Decrypt failed! user: empty public key")
                }
                if (pri.isEmpty()) {
                    throw CipherException("Decrypt failed! user: empty private key")
                }
                val decrypted = CipherUtils.decrypt(message.msg.toByteArray(), pub, pri)
                val end = System.nanoTime()
                logI("Decrypt time user: ${(end - start) / 1e6}ms")
                logD("MsgFlow", "[recv] decrypt ok user=$target logId=${message.logId} size=${decrypted.size}")
                return message.rebuildContent(decrypted)
            } catch (e: Exception) {
                // 不打印私钥等敏感材料
                logD("Decrypt failed! user:$target, logId:${message.logId}")
                logE("MsgFlow", "[recv] decrypt failed user=$target logId=${message.logId}: ${e.message}")
                throw CipherException("Decrypt failed! user:$target, logId:${message.logId}", e)
            }
        }
    }

    /**
     * 托管模式私聊：用客户端生成的消息身份密钥解密（私钥只在设备上）。
     * - 对方没有注册消息公钥：按明文兼容（旧客户端/未注册设备）；
     * - 有公钥但全部解不开：丢弃，避免把密文当成正文展示。
     */
    private suspend fun decryptHostedPrivate(message: Biz.Message): Biz.Message? {
        val myPriv = messageKeyRepository.ownPrivateKey(AppPreference.ADDRESS)
        if (myPriv.isNullOrEmpty()) return message
        val peer = getTargetAddress(message)
        val keys = messageKeyRepository.getActiveKeys(peer)
        if (keys.isEmpty()) return message
        for (key in keys) {
            val pub = key.pubKey ?: continue
            try {
                val decrypted = Walletapi.decryptWithDHKeyPair(myPriv, pub, message.msg.toByteArray())
                logD("MsgFlow", "[recv] decrypt ok msg-key peer=$peer logId=${message.logId}")
                return message.rebuildContent(decrypted)
            } catch (e: Exception) {
                logD(
                    "MsgFlow",
                    "[recv] decrypt try msg-key failed peer=$peer logId=${message.logId}: ${e.message}"
                )
            }
        }
        logE("MsgFlow", "[recv] decrypt failed msg-key peer=$peer logId=${message.logId}")
        return null
    }

    private fun Biz.Message.rebuildContent(content: ByteArray) : Biz.Message {
        return Biz.Message.newBuilder()
            .setLogId(logId)
            .setMsgId(msgId)
            .setChannelType(channelType)
            .setFrom(from)
            .setTarget(target)
            .setMsgType(msgType)
            .setMsg(ByteString.copyFrom(content))
            .setDatetime(datetime)
            .apply {
                if (this@rebuildContent.hasSource()) {
                    source = this@rebuildContent.source
                }
                if (this@rebuildContent.hasReference()) {
                    reference = this@rebuildContent.reference
                }
            }
            .build()
    }

    private fun getTargetAddress(message: Biz.Message): String {
        return if (AppPreference.ADDRESS == message.from) {
            message.target
        } else {
            message.from
        }
    }
}