package com.fzm.chat.core.data.bean

import com.google.gson.annotations.SerializedName

/**
 * 中心化托管账号登录结果。
 *
 * userId/chatAddress 均为链地址（App 用它作为账号 ID）；不返回助记词/私钥。
 */
data class HostedAccount(
    @SerializedName("user_id") val userId: String?,
    @SerializedName("chat_address") val chatAddress: String?,
    @SerializedName("is_new") val isNew: Boolean = false,
    @SerializedName("fzm_signature") val fzmSignature: String?
)

/** 认证 token 刷新结果。 */
data class HostedAuthToken(
    @SerializedName("fzm_signature") val fzmSignature: String?
)
