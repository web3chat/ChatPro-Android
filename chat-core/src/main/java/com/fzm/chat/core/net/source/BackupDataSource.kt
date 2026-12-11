package com.fzm.chat.core.net.source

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
import com.fzm.chat.core.data.enum.CodeType
import com.zjy.architecture.data.Result

/**
 * @author zhengjy
 * @since 2021/01/13
 * Description:
 */
interface BackupDataSource {

    /**
     * 发送手机验证码
     */
    @Deprecated("使用v2接口")
    suspend fun sendPhoneCode(phone: String): Result<Any>

    /**
     * 发送邮箱验证码
     */
    @Deprecated("使用v2接口")
    suspend fun sendEmailCode(email: String): Result<Any>

    /**
     * 发送手机验证码
     */
    suspend fun sendPhoneCodeV2(phone: String, codeType: CodeType): Result<Any>

    /**
     * 发送手机验证码新
     */
    suspend fun newSendPhoneCode(phone: String, codeType: CodeType): Result<Any>

    suspend fun storeShard(
        phone: String,
        code: String,
        chataddress: String,
        shard_key: String
    ): Result<Any>

    suspend fun resetShard(
        phone: String,
        code: String,
        chataddress: String,
        shard_key: String
    ): Result<Any>

    suspend fun bindAccount(
        phone: String,
        wechat_id: String,
        xiaohongshu_id: String,
        douyin_id: String,
        chataddress: String
    ): Result<BindAccount>

    suspend fun queryChataddress(
        keyword: String,
    ): Result<BindAccount>

    suspend fun queryAccounts(chataddress: String): Result<BindAccount>
    suspend fun getShard(phone: String, code: String): Result<GetShard>

    suspend fun checkShardExists(phone: String): Result<CheckSE>

    /**
     * 发送邮箱验证码
     */
    suspend fun sendEmailCodeV2(email: String, codeType: CodeType): Result<Any>

    /**
     * 获取备份的恢复码
     */
    suspend fun fetchBackupByPhone(phone: String, code: String): Result<BackupMnemonic>

    /**
     * 获取备份的恢复码
     */
    suspend fun fetchBackupByEmail(email: String, code: String): Result<BackupMnemonic>

    /**
     * 获取备份的恢复码
     */
    suspend fun fetchBackupByAddress(): Result<BackupMnemonic>

    /**
     * 绑定手机号，并备份恢复码
     */
    suspend fun bindPhone(phone: String, code: String, mnemonic: String): Result<Any>

    /**
     * 绑定邮箱，并备份恢复码
     */
    suspend fun bindEmail(email: String, code: String, mnemonic: String): Result<Any>

    /**
     * 绑定手机号，并备份恢复码
     */
    suspend fun bindPhoneV2(phone: String, code: String, mnemonic: String): Result<Any>

    /**
     * 绑定邮箱，并备份恢复码
     */
    suspend fun bindEmailV2(email: String, code: String, mnemonic: String): Result<Any>

    /**
     * 使用手机号验证，导出本地账户
     */
    suspend fun phoneExport(phone: String, code: String, address: String): Result<Any>

    /**
     * 使用邮箱验证，导出本地账户
     */
    suspend fun emailExport(email: String, code: String, address: String): Result<Any>

    /**
     * 手机绑定查询
     */
    suspend fun phoneQuery(phone: String): Result<Map<String, *>>

    /**
     * 邮箱绑定查询
     */
    suspend fun emailQuery(email: String): Result<Map<String, *>>

    /**
     * 修改加密恢复码
     */
    suspend fun updateMnemonic(mnemonic: String): Result<Any>

    /**
     * 通过邮箱或者手机号获取地址
     */
    suspend fun getAddress(query: String): Result<BackupMnemonic>

    /**
     * 中心化托管账号登录/注册：验证码通过后由后台创建/登录，返回链地址与认证 token。
     */
    suspend fun accountLogin(phone: String, code: String, area: String): Result<HostedAccount>

    /**
     * 刷新服务端签发的认证 token（使用当前 FZM-SIGNATURE）。
     */
    suspend fun refreshAccountToken(): Result<HostedAuthToken>

    /** 阶段 2：好友列表（后端 DB）。 */
    suspend fun friendList(): Result<FriendListData>

    /** 阶段 2：添加好友（后端 DB + outbox 写链）。 */
    suspend fun friendAdd(friendAddress: String, remark: String): Result<FriendAddData>

    /** 阶段 2：删除好友。 */
    suspend fun friendDelete(friendAddress: String): Result<Any>

    /** 阶段 2：按地址搜索用户资料。 */
    suspend fun friendSearch(address: String): Result<FriendSearchData>

    /** 阶段 2：更新昵称/头像（后端 DB 权威，outbox 异步写链）。 */
    suspend fun updateProfile(nickname: String?, avatar: String?): Result<Any>

    /** 阶段 2：读取本人资料（后端 DB）。 */
    suspend fun getProfile(): Result<ProfileData>

    /** 阶段 4：注册本设备的消息身份公钥，后台返回地址绑定证书。 */
    suspend fun registerMessageKey(deviceId: String, pubKey: String, keyVersion: Int = 1): Result<MessageKeyRegisterData>

    /** 阶段 4：按地址获取对方的消息身份公钥与证书。 */
    suspend fun getMessageKeys(address: String): Result<MessageKeyData>

    /** 阶段 5：注销账号。 */
    suspend fun deleteAccount(): Result<Any>
}