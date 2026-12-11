package com.fzm.chat.core.net.api

import com.fzm.chat.core.data.ChatConst
import com.fzm.chat.core.data.bean.BackupMnemonic
import com.fzm.chat.core.data.bean.BindAccount
import com.fzm.chat.core.data.bean.CheckSE
import com.fzm.chat.core.data.bean.GetShard
import com.fzm.chat.core.data.bean.FriendAddData
import com.fzm.chat.core.data.bean.FriendListData
import com.fzm.chat.core.data.bean.FriendSearchData
import com.fzm.chat.core.data.bean.HostedAccount
import com.fzm.chat.core.data.bean.HostedAuthToken
import com.fzm.chat.core.data.bean.MessageKeyData
import com.fzm.chat.core.data.bean.MessageKeyRegisterData
import com.fzm.chat.core.data.bean.ProfileData
import com.zjy.architecture.net.HttpResult
import me.jessyan.retrofiturlmanager.RetrofitUrlManager
import retrofit2.http.Body
import retrofit2.http.Headers
import retrofit2.http.POST

/**
 * @author zhengjy
 * @since 2021/01/13
 * Description:
 */
@JvmSuppressWildcards
interface BackupService {

    @Headers(value = [RetrofitUrlManager.DOMAIN_NAME_HEADER + ChatConst.CENTRALIZED_DOMAIN])
    @POST("/backup/v2/phone-send")
    suspend fun sendPhoneCodeV2(@Body map: Map<String, Any>): HttpResult<Any>
    @Headers(value = [RetrofitUrlManager.DOMAIN_NAME_HEADER + ChatConst.CENTRALIZED_DOMAIN])
    @POST("/backup/v2/email-send")
    suspend fun sendEmailCodeV2(@Body map: Map<String, Any>): HttpResult<Any>

    @Headers(value = [RetrofitUrlManager.DOMAIN_NAME_HEADER + ChatConst.CENTRALIZED_DOMAIN])
    @POST("/backup/v2/phone-retrieve")
    suspend fun fetchBackupByPhoneV2(@Body map: Map<String, Any>): HttpResult<BackupMnemonic>

    @Headers(value = [RetrofitUrlManager.DOMAIN_NAME_HEADER + ChatConst.CENTRALIZED_DOMAIN])
    @POST("/backup/v2/email-retrieve")
    suspend fun fetchBackupByEmailV2(@Body map: Map<String, Any>): HttpResult<BackupMnemonic>

    @Headers(value = [RetrofitUrlManager.DOMAIN_NAME_HEADER + ChatConst.CENTRALIZED_DOMAIN])
    @POST("/backup/address-retrieve")
    suspend fun fetchBackupByAddress(): HttpResult<BackupMnemonic>

    @Headers(value = [RetrofitUrlManager.DOMAIN_NAME_HEADER + ChatConst.CENTRALIZED_DOMAIN])
    @POST("/backup/v2/phone-binding")
    suspend fun bindPhoneV2(@Body map: Map<String, Any>): HttpResult<Any>

    @Headers(value = [RetrofitUrlManager.DOMAIN_NAME_HEADER + ChatConst.CENTRALIZED_DOMAIN])
    @POST("/backup/v2/email-binding")
    suspend fun bindEmailV2(@Body map: Map<String, Any>): HttpResult<Any>

    @Headers(value = [RetrofitUrlManager.DOMAIN_NAME_HEADER + ChatConst.CENTRALIZED_DOMAIN])
    @POST("/backup/v2/phone-export")
    suspend fun phoneExport(@Body map: Map<String, Any>): HttpResult<Any>

    @Headers(value = [RetrofitUrlManager.DOMAIN_NAME_HEADER + ChatConst.CENTRALIZED_DOMAIN])
    @POST("/backup/v2/email-export")
    suspend fun emailExport(@Body map: Map<String, Any>): HttpResult<Any>

    @Headers(value = [RetrofitUrlManager.DOMAIN_NAME_HEADER + ChatConst.CENTRALIZED_DOMAIN])
    @POST("/backup/phone-query")
    suspend fun phoneQuery(@Body map: Map<String, Any>): HttpResult<Map<String, *>>

    @Headers(value = [RetrofitUrlManager.DOMAIN_NAME_HEADER + ChatConst.CENTRALIZED_DOMAIN])
    @POST("/backup/email-query")
    suspend fun emailQuery(@Body map: Map<String, Any>): HttpResult<Map<String, *>>

    @Headers(value = [RetrofitUrlManager.DOMAIN_NAME_HEADER + ChatConst.CENTRALIZED_DOMAIN])
    @POST("/backup/edit-mnemonic")
    suspend fun updateMnemonic(@Body map: Map<String, Any>): HttpResult<Any>

    @Headers(value = [RetrofitUrlManager.DOMAIN_NAME_HEADER + ChatConst.CENTRALIZED_DOMAIN])
    @POST("/backup/get-address")
    suspend fun getAddress(@Body map: Map<String, Any>): HttpResult<BackupMnemonic>


    /**------------------------------------已废弃v1接口------------------------------------**/
    @Deprecated("使用v2接口")
    @Headers(value = [RetrofitUrlManager.DOMAIN_NAME_HEADER + ChatConst.CENTRALIZED_DOMAIN])
    @POST("/backup/phone-send")
    suspend fun sendPhoneCode(@Body map: Map<String, Any>): HttpResult<Any>

    @Deprecated("使用v2接口")
    @Headers(value = [RetrofitUrlManager.DOMAIN_NAME_HEADER + ChatConst.CENTRALIZED_DOMAIN])
    @POST("/backup/email-send")
    suspend fun sendEmailCode(@Body map: Map<String, Any>): HttpResult<Any>

    @Deprecated("使用v2接口")
    @Headers(value = [RetrofitUrlManager.DOMAIN_NAME_HEADER + ChatConst.CENTRALIZED_DOMAIN])
    @POST("/backup/email-binding")
    suspend fun bindEmail(@Body map: Map<String, Any>): HttpResult<Any>

    @Deprecated("使用v2接口")
    @Headers(value = [RetrofitUrlManager.DOMAIN_NAME_HEADER + ChatConst.CENTRALIZED_DOMAIN])
    @POST("/backup/phone-binding")
    suspend fun bindPhone(@Body map: Map<String, Any>): HttpResult<Any>

    @Deprecated("使用v2接口")
    @Headers(value = [RetrofitUrlManager.DOMAIN_NAME_HEADER + ChatConst.CENTRALIZED_DOMAIN])
    @POST("/backup/phone-retrieve")
    suspend fun fetchBackupByPhone(@Body map: Map<String, Any>): HttpResult<BackupMnemonic>

    @Deprecated("使用v2接口")
    @Headers(value = [RetrofitUrlManager.DOMAIN_NAME_HEADER + ChatConst.CENTRALIZED_DOMAIN])
    @POST("/backup/email-retrieve")
    suspend fun fetchBackupByEmail(@Body map: Map<String, Any>): HttpResult<BackupMnemonic>



    // NEW API FOR S1 S2
    @Headers(value = [RetrofitUrlManager.DOMAIN_NAME_HEADER + ChatConst.GO_NEW_DOMAIN])
    @POST("/api/v1/send-code")
    suspend fun newSendPhoneCode(@Body map: Map<String, Any>): HttpResult<Any>
    @Headers(value = [RetrofitUrlManager.DOMAIN_NAME_HEADER + ChatConst.GO_NEW_DOMAIN])
    @POST("/api/v1/store-shard")
    suspend fun storeShard(@Body map: Map<String, Any>): HttpResult<Any>
    @Headers(value = [RetrofitUrlManager.DOMAIN_NAME_HEADER + ChatConst.GO_NEW_DOMAIN])
    @POST("/api/v1/get-shard")
    suspend fun getShard(@Body map: Map<String, Any>): HttpResult<GetShard>
    @Headers(value = [RetrofitUrlManager.DOMAIN_NAME_HEADER + ChatConst.GO_NEW_DOMAIN])
    @POST("/api/v1/check-shard-exists")
    suspend fun checkShardExists(@Body map: Map<String, Any>): HttpResult<CheckSE>
    @Headers(value = [RetrofitUrlManager.DOMAIN_NAME_HEADER + ChatConst.GO_NEW_DOMAIN])
    @POST("/api/v1/reset-shard")
    suspend fun resetShard(@Body map: Map<String, Any>): HttpResult<Any>

    @Headers(value = [RetrofitUrlManager.DOMAIN_NAME_HEADER + ChatConst.GO_NEW_DOMAIN])
    @POST("/api/v1/bind-account")
    suspend fun bindAccount(@Body map: Map<String, Any>): HttpResult<BindAccount>
    @Headers(value = [RetrofitUrlManager.DOMAIN_NAME_HEADER + ChatConst.GO_NEW_DOMAIN])
    @POST("/api/v1/query-chataddress")
    suspend fun queryChataddress(@Body map: Map<String, Any>): HttpResult<BindAccount>

    @Headers(value = [RetrofitUrlManager.DOMAIN_NAME_HEADER + ChatConst.GO_NEW_DOMAIN])
    @POST("/api/v1/query-accounts")
    suspend fun queryAccounts(@Body map: Map<String, Any>): HttpResult<BindAccount>

    // 中心化托管账号：短信验证后由后台创建/登录，返回链地址（账号 ID）与服务端签发的认证 token
    @Headers(value = [RetrofitUrlManager.DOMAIN_NAME_HEADER + ChatConst.GO_NEW_DOMAIN])
    @POST("/api/v1/account/login")
    suspend fun accountLogin(@Body map: Map<String, Any>): HttpResult<HostedAccount>

    // 用当前 FZM-SIGNATURE 刷新认证 token（120 秒有效）
    @Headers(value = [RetrofitUrlManager.DOMAIN_NAME_HEADER + ChatConst.GO_NEW_DOMAIN])
    @POST("/api/v1/account/auth-token")
    suspend fun refreshAccountToken(): HttpResult<HostedAuthToken>

    // 阶段 2：好友/资料（后端 DB 权威，outbox 异步写链）
    @Headers(value = [RetrofitUrlManager.DOMAIN_NAME_HEADER + ChatConst.GO_NEW_DOMAIN])
    @POST("/api/v1/friend/list")
    suspend fun friendList(): HttpResult<FriendListData>

    @Headers(value = [RetrofitUrlManager.DOMAIN_NAME_HEADER + ChatConst.GO_NEW_DOMAIN])
    @POST("/api/v1/friend/add")
    suspend fun friendAdd(@Body map: Map<String, Any>): HttpResult<FriendAddData>

    @Headers(value = [RetrofitUrlManager.DOMAIN_NAME_HEADER + ChatConst.GO_NEW_DOMAIN])
    @POST("/api/v1/friend/delete")
    suspend fun friendDelete(@Body map: Map<String, Any>): HttpResult<Any>

    @Headers(value = [RetrofitUrlManager.DOMAIN_NAME_HEADER + ChatConst.GO_NEW_DOMAIN])
    @POST("/api/v1/friend/search")
    suspend fun friendSearch(@Body map: Map<String, Any>): HttpResult<FriendSearchData>

    @Headers(value = [RetrofitUrlManager.DOMAIN_NAME_HEADER + ChatConst.GO_NEW_DOMAIN])
    @POST("/api/v1/profile/update")
    suspend fun updateProfile(@Body map: Map<String, Any>): HttpResult<Any>

    @Headers(value = [RetrofitUrlManager.DOMAIN_NAME_HEADER + ChatConst.GO_NEW_DOMAIN])
    @POST("/api/v1/profile/get")
    suspend fun getProfile(): HttpResult<ProfileData>

    // 阶段 4：消息身份公钥（客户端生成，私钥不上传）
    @Headers(value = [RetrofitUrlManager.DOMAIN_NAME_HEADER + ChatConst.GO_NEW_DOMAIN])
    @POST("/api/v1/keys/register")
    suspend fun registerMessageKey(@Body map: Map<String, Any>): HttpResult<MessageKeyRegisterData>

    @Headers(value = [RetrofitUrlManager.DOMAIN_NAME_HEADER + ChatConst.GO_NEW_DOMAIN])
    @POST("/api/v1/keys/get")
    suspend fun getMessageKeys(@Body map: Map<String, Any>): HttpResult<MessageKeyData>

    /** 注销账号（PIPL/商店要求）：清除资料、托管密钥与消息公钥。 */
    @Headers(value = [RetrofitUrlManager.DOMAIN_NAME_HEADER + ChatConst.GO_NEW_DOMAIN])
    @POST("/api/v1/account/delete")
    suspend fun deleteAccount(): HttpResult<Any>
}