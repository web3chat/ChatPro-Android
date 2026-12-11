package com.fzm.chat.core.repo

import com.fzm.chat.W
import com.fzm.chat.core.data.AppPreference
import com.fzm.chat.core.data.ChatConfig
import com.fzm.chat.core.data.ChatConst
import com.fzm.chat.core.data.ChatDatabase
import com.fzm.chat.core.data.ChatDatabaseProvider
import com.fzm.chat.core.data.bean.*
import com.fzm.chat.core.data.po.FriendUser
import com.fzm.chat.core.logic.ServerManager
import com.fzm.chat.core.net.source.ContractDataSource
import com.fzm.chat.core.net.source.TransactionSource
import com.fzm.chat.core.session.LoginDelegate
import com.zjy.architecture.data.Result

/**
 * @author zhengjy
 * @since 2020/12/22
 * Description:
 */
class ContractRepository(
    private val dataSource: ContractDataSource,
    private val transaction: TransactionSource,
    delegate: LoginDelegate,
    private val backupRepository: BackupRepository
) : LoginDelegate by delegate {

    private val database: ChatDatabase
        get() = ChatDatabaseProvider.provide()

    suspend fun getFriendList(): List<FriendUser> {
        return getRelativeUser(Contact.RELATION)
    }

    suspend fun getBlockList(): List<FriendUser> {
        return getRelativeUser(Contact.BLOCK)
    }

    suspend fun getServerGroup(): List<ServerGroupInfo> {
        // 上架版不查询链上服务器分组，由页面使用本地服务器列表
        if (W.PHONE_LOGIN_ONLY) return listOf()
        val query = ChatQuery.serverGroupQuery(preference.ADDRESS, "", preference.getKeyPair())
        return dataSource.getServerGroup(query).dataOrNull()?.groups?.also { list ->
            updateInfo {
                servers.clear()
                servers.addAll(list.map { Server(it.id, it.name, it.value) }.toMutableList())
            }
        } ?: listOf()
    }

    suspend fun getFriendUser(address: String, saveFlag: Int = 0, save: Boolean = false, remark: String = ""): Result<FriendUser> {
        if (W.PHONE_LOGIN_ONLY) {
            return getHostedFriendUser(address, saveFlag, save, remark)
        }
        val result = dataSource.getUser(ChatQuery.userQuery(preference.ADDRESS, address, "", preference.getKeyPair()))
        return if (result.isSucceed()) {
            val data = result.data()
            val builder = FriendUser.Builder(address)
                .setServers(data.chatServers.toMutableList())
                .setGroups(data.groups.toMutableList())
            val map = mutableMapOf<String, String>()
            data.fields.forEach {
                when {
                    it.name == ChatConst.UserField.NICKNAME -> builder.setNickname(it.value)
                    it.name == ChatConst.UserField.AVATAR -> builder.setAvatar(it.value)
                    it.name == ChatConst.UserField.PUB_KEY -> builder.setPublicKey(it.value)
                    it.name.startsWith(ChatConst.UserField.CHAIN_PREFIX) -> {
                        map[it.name.substring(ChatConst.UserField.CHAIN_PREFIX.length)] = it.value
                    }
                }
            }
            builder.setChainAddress(map)
            saveFriendUser(builder.build(), address, saveFlag, save, remark)
        } else {
            Result.Error(result.error())
        }
    }

    /** 托管模式：用户资料从后端 DB 查询，不再查链。 */
    private suspend fun getHostedFriendUser(
        address: String,
        saveFlag: Int,
        save: Boolean,
        remark: String
    ): Result<FriendUser> {
        val result = backupRepository.friendSearch(address)
        if (!result.isSucceed()) {
            return Result.Error(result.error())
        }
        val data = result.data().user ?: return Result.Error(Exception("user not found"))
        val builder = FriendUser.Builder(address)
            .setNickname(data.nickname ?: "")
            .setAvatar(data.avatar ?: "")
        // 托管模式不再从链上取接收服务器；用当前聊天服务器，保证私聊消息能发出去
        val chatServer = AppPreference.CHAT_URL.ifEmpty { ServerManager.defaultChatUrl }
        if (chatServer.isNotEmpty()) {
            builder.setServers(mutableListOf(Server("1", "default", chatServer)))
        }
        return saveFriendUser(builder.build(), address, saveFlag, save, remark)
    }

    private suspend fun saveFriendUser(
        friendUser: FriendUser,
        address: String,
        saveFlag: Int,
        save: Boolean,
        remark: String
    ): Result<FriendUser> {
        val local = database.friendUserDao().getFriendUser(address)
        if (local != null) {
            // 本地数据库包含这个用户，则更新信息
            friendUser.flag = local.flag or saveFlag
            friendUser.remark = remark.ifEmpty { local.remark }
            database.friendUserDao().insert(friendUser)
        } else if (saveFlag != 0) {
            // 本地数据库不包含这个用户，且saveFlag不为0，则插入数据库
            friendUser.flag = saveFlag
            friendUser.remark = remark
            database.friendUserDao().insert(friendUser)
        } else if (save) {
            friendUser.remark = remark
            database.friendUserDao().insert(friendUser)
        }
        return Result.Success(friendUser)
    }

    private suspend fun getRelativeUser(flag: Int): List<FriendUser> {
        // 上架版黑名单尚未接入后端 DB，直接返回空，避免触发链上查询
        if (W.PHONE_LOGIN_ONLY && flag and Contact.BLOCK == Contact.BLOCK) {
            return emptyList()
        }
        if (W.PHONE_LOGIN_ONLY && flag and Contact.BLOCK != Contact.BLOCK) {
            val result = backupRepository.friendList()
            if (result.isSucceed()) {
                val friends = arrayListOf<FriendUser>()
                result.data().friends.orEmpty().forEach { f ->
                    val addr = f.chatAddress ?: return@forEach
                    getHostedFriendUser(addr, flag, false, f.remark ?: "")
                        .dataOrNull()?.also { friends.add(it) }
                }
                return friends
            }
        }
        val mainAddress = preference.ADDRESS
        val friendAddress = getRelativeUserAddress(mainAddress, "", flag).map { it.friendAddress }
        val friends = arrayListOf<FriendUser>()
        for (address in friendAddress) {
            getFriendUser(address, flag).dataOrNull()?.also { friends.add(it) }
        }
        return friends
    }

    private suspend fun getRelativeUserAddress(address: String?, index: String?, flag: Int): List<UserAddress> {
        val count = ChatConfig.PAGE_SIZE
        val result = if (flag and Contact.BLOCK == Contact.BLOCK) {
            dataSource.getBlockList(ChatQuery.blockQuery(address, index, preference.getKeyPair()))
        } else {
            dataSource.getFriendList(ChatQuery.friendsQuery(address, index, preference.getKeyPair()))
        }
        return if (result.isSucceed()) {
            if (result.data().friends.isNullOrEmpty()) {
                emptyList()
            } else {
                val list = arrayListOf<UserAddress>()
                list.addAll(result.data().friends)
                if (result.data().friends.size == count) {
                    list.addAll(getRelativeUserAddress(address, result.data().friends.last().friendAddress, flag))
                }
                return list
            }
        } else {
            emptyList()
        }
    }

    suspend fun addFriends(address: List<String?>, groups: List<String>, remark: String = ""): Result<String> {
        if (W.PHONE_LOGIN_ONLY) {
            for (addr in address.filterNotNull()) {
                val result = backupRepository.friendAdd(addr, remark)
                if (!result.isSucceed()) {
                    return Result.Error(result.error())
                }
            }
            address.filterNotNull().forEach {
                getHostedFriendUser(it, Contact.RELATION, false, remark)
            }
            return Result.Success("ok")
        }
        val result = transaction.handle { dataSource.modifyFriend(address, 1, groups) }
        if (result.isSucceed()) {
            address.forEach {
                if (it != null) {
                    getFriendUser(it, Contact.RELATION, remark = remark)
                }
            }
        }
        return result
    }

    suspend fun addFriendsSkipDatabase(address: List<String?>, groups: List<String>): Result<String> {
        if (W.PHONE_LOGIN_ONLY) {
            for (addr in address.filterNotNull()) {
                val result = backupRepository.friendAdd(addr, "")
                if (!result.isSucceed()) {
                    return Result.Error(result.error())
                }
            }
            return Result.Success("ok")
        }
        return transaction.handle { dataSource.modifyFriend(address, 1, groups) }
    }

    suspend fun deleteFriends(address: List<String?>): Result<String> {
        if (W.PHONE_LOGIN_ONLY) {
            for (addr in address.filterNotNull()) {
                val result = backupRepository.friendDelete(addr)
                if (!result.isSucceed()) {
                    return Result.Error(result.error())
                }
            }
            address.filterNotNull().forEach {
                database.friendUserDao().deleteFlag(it, Contact.RELATION)
                database.recentSessionDao().deleteSession(it, ChatConst.PRIVATE_CHANNEL)
                database.messageDao().deleteContactMessage(it, ChatConst.PRIVATE_CHANNEL)
            }
            return Result.Success("ok")
        }
        val result = transaction.handle { dataSource.modifyFriend(address, 2, emptyList()) }
        if (result.isSucceed()) {
            address.forEach {
                if (it != null) {
                    database.friendUserDao().deleteFlag(it, Contact.RELATION)
                    database.recentSessionDao().deleteSession(it, ChatConst.PRIVATE_CHANNEL)
                    database.messageDao().deleteContactMessage(it, ChatConst.PRIVATE_CHANNEL)
                }
            }
        }
        return result
    }

    suspend fun blockUser(address: List<String?>): Result<String> {
        if (W.PHONE_LOGIN_ONLY) {
            return Result.Error(Exception("黑名单功能暂未开放"))
        }
        val result = transaction.handle { dataSource.modifyBlock(address, 1) }
        if (result.isSucceed()) {
            address.forEach {
                if (it != null) {
                    database.recentSessionDao().deleteSession(it, ChatConst.PRIVATE_CHANNEL)
                    getFriendUser(it, Contact.BLOCK)
                }
            }
        }
        return result
    }

    suspend fun blockUserSkipDatabase(address: List<String?>): Result<String> {
        if (W.PHONE_LOGIN_ONLY) {
            return Result.Error(Exception("黑名单功能暂未开放"))
        }
        return transaction.handle { dataSource.modifyBlock(address, 1) }
    }

    suspend fun unBlockUser(address: List<String?>): Result<String> {
        if (W.PHONE_LOGIN_ONLY) {
            return Result.Error(Exception("黑名单功能暂未开放"))
        }
        val result = transaction.handle { dataSource.modifyBlock(address, 2) }
        if (result.isSucceed()) {
            address.forEach {
                if (it != null) {
                    database.friendUserDao().deleteFlag(it, Contact.BLOCK)
                }
            }
        }
        return result
    }

    suspend fun modifyServerGroup(groupInfo: List<ServerGroupInfo>): Result<String> {
        // 上架版服务器分组只存本地 ServerHistory，不写链
        if (W.PHONE_LOGIN_ONLY) return Result.Success("ok")
        return transaction.handle { dataSource.modifyServerGroup(groupInfo) }
    }
}