package com.fzm.chat.core.data.bean

import com.google.gson.annotations.SerializedName

/** 阶段 4：消息身份公钥（后台只存公钥与地址绑定证书，私钥在设备安全存储）。 */
data class MessageKeyView(
    @SerializedName("user_id") val userId: String?,
    @SerializedName("chat_address") val chatAddress: String?,
    @SerializedName("device_id") val deviceId: String?,
    @SerializedName("pub_key") val pubKey: String?,
    @SerializedName("cert") val cert: String?,
    @SerializedName("chain_pub_key") val chainPubKey: String?,
    @SerializedName("key_version") val keyVersion: Int?
)

data class MessageKeyRegisterData(
    @SerializedName("key") val key: MessageKeyView?
)

data class MessageKeyData(
    @SerializedName("chat_address") val chatAddress: String?,
    @SerializedName("chain_pub_key") val chainPubKey: String?,
    @SerializedName("keys") val keys: List<MessageKeyView>?
)
