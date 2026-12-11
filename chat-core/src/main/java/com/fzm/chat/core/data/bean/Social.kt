package com.fzm.chat.core.data.bean

import com.google.gson.annotations.SerializedName

/** 阶段 2：好友/用户资料视图（后端 DB 权威）。 */
data class FriendView(
    @SerializedName("user_id") val userId: String?,
    @SerializedName("chat_address") val chatAddress: String?,
    @SerializedName("nickname") val nickname: String?,
    @SerializedName("avatar") val avatar: String?,
    @SerializedName("remark") val remark: String?
)

data class FriendListData(
    @SerializedName("friends") val friends: List<FriendView>?
)

data class FriendAddData(
    @SerializedName("friend") val friend: FriendView?,
    @SerializedName("is_new") val isNew: Boolean = false
)

data class FriendSearchData(
    @SerializedName("user") val user: FriendView?
)

data class ProfileData(
    @SerializedName("profile") val profile: ProfileView?
)

/** 本人资料视图（后端 DB）。 */
data class ProfileView(
    @SerializedName("user_id") val userId: String?,
    @SerializedName("chat_address") val chatAddress: String?,
    @SerializedName("nickname") val nickname: String?,
    @SerializedName("avatar") val avatar: String?
)
