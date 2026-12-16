package com.dinakataeva.hubtelegram.tdlib

sealed class AuthState {
    data object Initializing : AuthState()
    data object NeedDevApiSetup : AuthState()
    data object WaitPhoneNumber : AuthState()
    data class WaitCode(val phoneNumber: String) : AuthState()
    data class WaitPassword(val hint: String) : AuthState()
    data object Ready : AuthState()
}

enum class ChatFolder(val title: String) {
    ALL("Все"),
    UNREAD("Непрочитанные"),
    PERSONAL("Личные"),
    CHANNELS("Каналы"),
    BOTS("Боты")
}

data class ChatItem(
    val id: Long,
    val title: String,
    val lastMessage: String,
    val lastMessageTime: String,
    val unreadCount: Int = 0,
    val isPinned: Boolean = false,
    val isBot: Boolean = false,
    val isChannel: Boolean = false,
    val isGroup: Boolean = false,
    val isOnline: Boolean = false,
    val avatarColorHex: Long = 0xFF8B0000,
    val avatarPath: String? = null
)

data class MessageReaction(
    val emoji: String,
    val count: Int,
    val isChosen: Boolean = false
)

data class MessageItem(
    val id: Long,
    val chatId: Long,
    val senderName: String,
    val text: String,
    val timeText: String,
    val isOutgoing: Boolean,
    val isRead: Boolean = false,
    val isEdited: Boolean = false,
    val replyToText: String? = null,
    val mediaLabel: String? = null,
    val reactions: List<MessageReaction> = emptyList()
)

data class SessionItem(
    val id: Long,
    val deviceModel: String,
    val applicationName: String,
    val country: String,
    val ip: String,
    val isCurrent: Boolean,
    val lastActive: String
)

data class UserInfo(
    val id: Long,
    val firstName: String,
    val lastName: String,
    val username: String,
    val phoneNumber: String
)
