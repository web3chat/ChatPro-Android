package com.fzm.chat.core.net.source.impl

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
import com.fzm.chat.core.net.api.BackupService
import com.fzm.chat.core.net.nApiCall
import com.fzm.chat.core.net.source.BackupDataSource
import com.fzm.chat.router.core.CoreModule
import com.fzm.chat.router.core.CoreService
import com.fzm.chat.router.route
import com.zjy.architecture.data.Result
import com.zjy.architecture.exception.ApiException
import com.zjy.architecture.ext.SUCCESS_CODE
import com.zjy.architecture.ext.apiCall
import com.zjy.architecture.ext.handleException
import com.zjy.architecture.net.HttpResult
import kotlinx.coroutines.CancellationException
import retrofit2.HttpException

/**
 * @author zhengjy
 * @since 2021/01/13
 * Description:
 */
class NetBackupDataSource(
    private val service: BackupService
) : BackupDataSource {

    private val coreService by route<CoreService>(CoreModule.SERVICE)

    override suspend fun sendPhoneCode(phone: String): Result<Any> {
        return apiCall { service.sendPhoneCode(mapOf("phone" to phone)) }
    }

    override suspend fun sendEmailCode(email: String): Result<Any> {
        return apiCall { service.sendEmailCode(mapOf("email" to email)) }
    }

    override suspend fun sendPhoneCodeV2(phone: String, codeType: CodeType): Result<Any> {
        return apiCall {
            service.sendPhoneCodeV2(
                mapOf(
                    "phone" to phone,
                    "codeType" to codeType.value
                )
            )
        }
    }

    override suspend fun newSendPhoneCode(phone: String, codeType: CodeType): Result<Any> {
        return apiCall {
            service.newSendPhoneCode(
                mapOf(
                    "phone" to phone,
                    "purpose" to codeType.value
                )
            )
        }
    }

    override suspend fun storeShard(
        phone: String,
        code: String,
        chataddress: String,
        shard_key: String
    ): Result<Any> {
        return apiCall {
            service.storeShard(
                mapOf(
                    "phone" to phone,
                    "code" to code,
                    "chataddress" to chataddress,
                    "shard_key" to shard_key
                )
            )
        }
    }

    override suspend fun resetShard(
        phone: String,
        code: String,
        chataddress: String,
        shard_key: String
    ): Result<Any> {
        return apiCall {
            service.resetShard(
                mapOf(
                    "phone" to phone,
                    "code" to code,
                    "chataddress" to chataddress,
                    "shard_key" to shard_key
                )
            )
        }
    }

    override suspend fun bindAccount(
        phone: String,
        wechat_id: String,
        xiaohongshu_id: String,
        douyin_id: String,
        chataddress: String
    ): Result<BindAccount> {
        return apiCall {
            val paramMap = mutableMapOf<String, String>()

            if (phone.isNotEmpty()) {
                paramMap["phone"] = phone
            }
            if (wechat_id.isNotEmpty()) {
                paramMap["wechat_id"] = wechat_id
            }
            if (xiaohongshu_id.isNotEmpty()) {
                paramMap["xiaohongshu_id"] = xiaohongshu_id
            }
            if (douyin_id.isNotEmpty()) {
                paramMap["douyin_id"] = douyin_id
            }
            if (chataddress.isNotEmpty()) {
                paramMap["chataddress"] = chataddress
            }
            service.bindAccount(paramMap)

        }
    }

    override suspend fun queryChataddress(
        keyword: String,
    ): Result<BindAccount> {
        return apiCall {
            service.queryChataddress(
                mapOf(
                    "keyword" to keyword
                )
            )
        }
    }
    override suspend fun queryAccounts(
        chataddress: String
    ): Result<BindAccount> {
        return apiCall {
            service.queryAccounts(
                mapOf(
                    "chataddress" to chataddress
                )
            )
        }
    }

    override suspend fun getShard(phone: String, code: String): Result<GetShard> {
        return nApiCall { service.getShard(mapOf("phone" to phone, "code" to code)) }
    }

    override suspend fun checkShardExists(phone: String): Result<CheckSE> {
        return nApiCall { service.checkShardExists(mapOf("phone" to phone)) }
    }

    override suspend fun sendEmailCodeV2(email: String, codeType: CodeType): Result<Any> {
        return apiCall {
            service.sendEmailCodeV2(
                mapOf(
                    "email" to email,
                    "codeType" to codeType.value
                )
            )
        }
    }

    override suspend fun fetchBackupByPhone(phone: String, code: String): Result<BackupMnemonic> {
        return apiCall { service.fetchBackupByPhoneV2(mapOf("phone" to phone, "code" to code)) }
    }

    override suspend fun fetchBackupByEmail(email: String, code: String): Result<BackupMnemonic> {
        return apiCall { service.fetchBackupByEmailV2(mapOf("email" to email, "code" to code)) }
    }

    override suspend fun fetchBackupByAddress(): Result<BackupMnemonic> {
        return apiCall { service.fetchBackupByAddress() }
    }

    override suspend fun bindPhone(phone: String, code: String, mnemonic: String): Result<Any> {
        val map = mapOf(
            "phone" to phone,
            "code" to code,
            "mnemonic" to mnemonic
        )
        return apiCall { service.bindPhone(map) }
    }

    override suspend fun bindEmail(email: String, code: String, mnemonic: String): Result<Any> {
        val map = mapOf(
            "email" to email,
            "code" to code,
            "mnemonic" to mnemonic
        )
        return apiCall { service.bindEmail(map) }
    }

    override suspend fun bindPhoneV2(phone: String, code: String, mnemonic: String): Result<Any> {
        val map = mapOf(
            "phone" to phone,
            "code" to code,
            "mnemonic" to mnemonic
        )
        return apiCall { service.bindPhoneV2(map) }
    }

    override suspend fun bindEmailV2(email: String, code: String, mnemonic: String): Result<Any> {
        val map = mapOf(
            "email" to email,
            "code" to code,
            "mnemonic" to mnemonic
        )
        return apiCall { service.bindEmailV2(map) }
    }

    override suspend fun phoneExport(phone: String, code: String, address: String): Result<Any> {
        val map = mapOf(
            "phone" to phone,
            "code" to code,
            "address" to address
        )
        return apiCall { service.phoneExport(map) }
    }

    override suspend fun emailExport(email: String, code: String, address: String): Result<Any> {
        val map = mapOf(
            "email" to email,
            "code" to code,
            "address" to address
        )
        return apiCall { service.emailExport(map) }
    }

    override suspend fun phoneQuery(phone: String): Result<Map<String, *>> {
        return apiCall { service.phoneQuery(mapOf("phone" to phone)) }
    }

    override suspend fun emailQuery(email: String): Result<Map<String, *>> {
        return apiCall { service.emailQuery(mapOf("email" to email)) }
    }

    override suspend fun updateMnemonic(mnemonic: String): Result<Any> {
        return apiCall { service.updateMnemonic(mapOf("mnemonic" to mnemonic)) }
    }

    override suspend fun getAddress(query: String): Result<BackupMnemonic> {
        return apiCall { service.getAddress(mapOf("query" to query)) }
    }

    override suspend fun accountLogin(phone: String, code: String, area: String): Result<HostedAccount> {
        return apiCall {
            service.accountLogin(
                mapOf(
                    "phone" to phone,
                    "code" to code,
                    "area" to area,
                    "purpose" to CodeType.LOGIN.value
                )
            )
        }
    }

    override suspend fun refreshAccountToken(): Result<HostedAuthToken> {
        return apiCall { service.refreshAccountToken() }
    }

    override suspend fun friendList(): Result<FriendListData> {
        return hostedCall { service.friendList() }
    }

    override suspend fun friendAdd(friendAddress: String, remark: String): Result<FriendAddData> {
        return hostedCall {
            service.friendAdd(
                mapOf(
                    "friendAddress" to friendAddress,
                    "remark" to remark
                )
            )
        }
    }

    override suspend fun friendDelete(friendAddress: String): Result<Any> {
        return hostedCall { service.friendDelete(mapOf("friendAddress" to friendAddress)) }
    }

    override suspend fun friendSearch(address: String): Result<FriendSearchData> {
        return hostedCall { service.friendSearch(mapOf("address" to address)) }
    }

    override suspend fun updateProfile(nickname: String?, avatar: String?): Result<Any> {
        val param = mutableMapOf<String, Any>()
        if (!nickname.isNullOrEmpty()) param["nickname"] = nickname
        if (!avatar.isNullOrEmpty()) param["avatar"] = avatar
        return hostedCall { service.updateProfile(param) }
    }

    override suspend fun getProfile(): Result<ProfileData> {
        return hostedCall { service.getProfile() }
    }

    override suspend fun registerMessageKey(
        deviceId: String,
        pubKey: String,
        keyVersion: Int
    ): Result<MessageKeyRegisterData> {
        return hostedCall {
            service.registerMessageKey(
                mapOf(
                    "device_id" to deviceId,
                    "pub_key" to pubKey,
                    "key_version" to keyVersion
                )
            )
        }
    }

    override suspend fun getMessageKeys(address: String): Result<MessageKeyData> {
        return hostedCall { service.getMessageKeys(mapOf("address" to address)) }
    }

    override suspend fun deleteAccount(): Result<Any> {
        return hostedCall { service.deleteAccount() }
    }

    /**
     * 托管接口调用：401 时用本地旧 token 同步换一个新 token，再用新 token 重试一次。
     *
     * apiCall 会把 401 统一转成 REQUEST_ERROR，这里先自行调用以保留状态码；
     * 刷新由 CoreServiceImpl.refreshHostedToken 完成（会写回 AppPreference），
     * 因此重试请求的 FZM-SIGNATURE 由 ChatInterceptor 取到的是新 token。
     */
    private suspend fun <T> hostedCall(call: suspend () -> HttpResult<T>): Result<T> {
        return try {
            val result = call()
            if (result.code == SUCCESS_CODE) {
                Result.Success(result.data)
            } else {
                Result.Error(ApiException(result.code, result.message))
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: HttpException) {
            if (e.code() == 401 && coreService?.refreshHostedToken() == true) {
                try {
                    val result = call()
                    if (result.code == SUCCESS_CODE) {
                        Result.Success(result.data)
                    } else {
                        Result.Error(ApiException(result.code, result.message))
                    }
                } catch (e2: Exception) {
                    if (e2 is CancellationException) throw e2
                    Result.Error(handleException(e2))
                }
            } else {
                Result.Error(handleException(e))
            }
        } catch (e: Exception) {
            Result.Error(handleException(e))
        }
    }
}