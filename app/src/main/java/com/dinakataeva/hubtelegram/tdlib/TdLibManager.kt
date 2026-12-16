package com.dinakataeva.hubtelegram.tdlib

import android.content.Context
import android.os.Build
import com.dinakataeva.hubtelegram.config.AppPreferences
import com.dinakataeva.hubtelegram.config.TelegramConfig
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import org.drinkless.tdlib.Client
import org.drinkless.tdlib.TdApi
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class TdLibManager(
    private val context: Context,
    private val appPreferences: AppPreferences
) {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private var client: Client? = null

    private val _authState = MutableStateFlow<AuthState>(AuthState.Initializing)
    val authState: StateFlow<AuthState> = _authState.asStateFlow()

    private val _connectionState = MutableStateFlow("Подключение...")
    val connectionState: StateFlow<String> = _connectionState.asStateFlow()

    private val _chats = MutableStateFlow<List<ChatItem>>(emptyList())
    val chats: StateFlow<List<ChatItem>> = _chats.asStateFlow()

    private val _messagesByChat = MutableStateFlow<Map<Long, List<MessageItem>>>(emptyMap())
    val messagesByChat: StateFlow<Map<Long, List<MessageItem>>> = _messagesByChat.asStateFlow()

    private val _sessions = MutableStateFlow<List<SessionItem>>(emptyList())
    val sessions: StateFlow<List<SessionItem>> = _sessions.asStateFlow()

    private val _currentUser = MutableStateFlow<UserInfo?>(null)
    val currentUser: StateFlow<UserInfo?> = _currentUser.asStateFlow()

    private val _lastError = MutableStateFlow<String?>(null)
    val lastError: StateFlow<String?> = _lastError.asStateFlow()

    private val _isDemoMode = MutableStateFlow(false)
    val isDemoMode: StateFlow<Boolean> = _isDemoMode.asStateFlow()

    private val timeFormat = SimpleDateFormat("HH:mm", Locale.getDefault())
    private var lastSubmittedPhone: String = ""

    fun start() {
        if (client != null) return
        val prefsState = appPreferences.state.value
        val apiId = TelegramConfig.resolveApiId(prefsState)
        val apiHash = TelegramConfig.resolveApiHash(prefsState)

        if (apiId == 0 || apiHash.isBlank()) {
            _authState.value = AuthState.NeedDevApiSetup
            _connectionState.value = "Ожидает конфигурации"
            return
        }

        try {
            Client.execute(TdApi.SetLogVerbosityLevel(1))
        } catch (_: Throwable) {
        }

        client = Client.create(
            { obj -> handleUpdate(obj) },
            null,
            null
        )
    }

    fun restartWithNewApi() {
        client = null
        _isDemoMode.value = false
        _authState.value = AuthState.Initializing
        start()
    }

    fun enableDemoPreview() {
        _isDemoMode.value = true
        _connectionState.value = "Локальный режим (предпросмотр)"
        _authState.value = AuthState.Ready
        _currentUser.value = UserInfo(
            id = 777260627L,
            firstName = "Dina",
            lastName = "Kataeva",
            username = "dina_kataeva",
            phoneNumber = "+7 999 000-26-27"
        )
        val demoChats = listOf(
            ChatItem(
                id = 1001L,
                title = "моя любовь Dina kataeva ❤️",
                lastMessage = "Люблю тебя бесконечно ❤️",
                lastMessageTime = "22:10",
                unreadCount = 2,
                isPinned = true,
                isOnline = true,
                avatarColorHex = 0xFFD50000
            ),
            ChatItem(
                id = 1002L,
                title = "Избранное",
                lastMessage = "Версия hub_telegram 26.06.27",
                lastMessageTime = "21:45",
                isPinned = true,
                avatarColorHex = 0xFF8B0000
            ),
            ChatItem(
                id = 1003L,
                title = "HubBot Assistant",
                lastMessage = "/start — Панель управления ботом",
                lastMessageTime = "20:15",
                isBot = true,
                avatarColorHex = 0xFFB71C1C
            ),
            ChatItem(
                id = 1004L,
                title = "OLED & Glass Themes",
                lastMessage = "Новые кроваво-чёрные обои и прозрачность",
                lastMessageTime = "18:30",
                unreadCount = 5,
                isChannel = true,
                avatarColorHex = 0xFF4A000A
            )
        )
        _chats.value = demoChats
        if (appPreferences.state.value.belovedChatId == 0L) {
            appPreferences.setBelovedChat(1001L, "моя любовь Dina kataeva ❤️")
        }
        _messagesByChat.value = mapOf(
            1001L to listOf(
                MessageItem(1L, 1001L, "Dina", "Привет! Как тебе наш новый hub_telegram?", "22:08", isOutgoing = false, isRead = true, reactions = listOf(MessageReaction("❤️", 1, true))),
                MessageItem(2L, 1001L, "Вы", "Кроваво-чёрный OLED и крутилка снизу — просто космос 🔥", "22:09", isOutgoing = true, isRead = true),
                MessageItem(3L, 1001L, "Dina", "Люблю тебя бесконечно ❤️", "22:10", isOutgoing = false, isRead = false)
            ),
            1003L to listOf(
                MessageItem(10L, 1003L, "HubBot", "Привет! Я бот hub_telegram. Доступные команды: /start, /ping, /theme", "20:15", isOutgoing = false, isRead = true)
            )
        )
        _sessions.value = listOf(
            SessionItem(1L, Build.MODEL, "hub_telegram ${TelegramConfig.APP_VERSION}", "Russia", "127.0.0.1", true, "В сети сейчас")
        )
    }

    private fun handleUpdate(obj: TdApi.Object) {
        when (obj) {
            is TdApi.UpdateAuthorizationState -> handleAuthState(obj.authorizationState)
            is TdApi.UpdateConnectionState -> {
                _connectionState.value = when (obj.state) {
                    is TdApi.ConnectionStateReady -> "В сети (TDLib)"
                    is TdApi.ConnectionStateConnecting -> "Подключение..."
                    is TdApi.ConnectionStateUpdating -> "Обновление..."
                    is TdApi.ConnectionStateWaitingForNetwork -> "Ожидание сети"
                    else -> "Подключение..."
                }
            }
            is TdApi.UpdateNewChat -> upsertChat(obj.chat)
            is TdApi.UpdateChatTitle -> {
                _chats.update { list -> list.map { if (it.id == obj.chatId) it.copy(title = obj.title) else it } }
            }
            is TdApi.UpdateChatLastMessage -> {
                val msgText = extractMessageText(obj.lastMessage)
                val msgTime = obj.lastMessage?.date?.let { timeFormat.format(Date(it * 1000L)) } ?: ""
                _chats.update { list ->
                    list.map {
                        if (it.id == obj.chatId) it.copy(lastMessage = msgText, lastMessageTime = msgTime) else it
                    }
                }
            }
            is TdApi.UpdateChatReadInbox -> {
                _chats.update { list ->
                    list.map { if (it.id == obj.chatId) it.copy(unreadCount = obj.unreadCount) else it }
                }
            }
            is TdApi.UpdateNewMessage -> {
                val item = mapTdMessage(obj.message)
                _messagesByChat.update { map ->
                    val current = map[item.chatId].orEmpty()
                    if (current.any { it.id == item.id }) map else map + (item.chatId to (current + item))
                }
            }
        }
    }

    private fun handleAuthState(state: TdApi.AuthorizationState) {
        when (state) {
            is TdApi.AuthorizationStateWaitTdlibParameters -> {
                val prefs = appPreferences.state.value
                val params = TdApi.SetTdlibParameters().apply {
                    useTestDc = false
                    databaseDirectory = File(context.filesDir, "tdlib").absolutePath
                    filesDirectory = File(context.filesDir, "tdlib/files").absolutePath
                    databaseEncryptionKey = ByteArray(0)
                    useFileDatabase = true
                    useChatInfoDatabase = true
                    useMessageDatabase = true
                    useSecretChats = true
                    apiId = TelegramConfig.resolveApiId(prefs)
                    apiHash = TelegramConfig.resolveApiHash(prefs)
                    systemLanguageCode = Locale.getDefault().language
                    deviceModel = Build.MODEL
                    systemVersion = Build.VERSION.RELEASE
                    applicationVersion = TelegramConfig.APP_VERSION
                }
                client?.send(params) { res ->
                    if (res is TdApi.Error) _lastError.value = res.message
                }
            }
            is TdApi.AuthorizationStateWaitPhoneNumber -> {
                _authState.value = AuthState.WaitPhoneNumber
            }
            is TdApi.AuthorizationStateWaitCode -> {
                _authState.value = AuthState.WaitCode(lastSubmittedPhone)
            }
            is TdApi.AuthorizationStateWaitPassword -> {
                _authState.value = AuthState.WaitPassword(state.passwordHint ?: "")
            }
            is TdApi.AuthorizationStateReady -> {
                _authState.value = AuthState.Ready
                fetchMe()
                loadChats()
                loadActiveSessions()
            }
            is TdApi.AuthorizationStateClosed -> {
                client = null
            }
        }
    }

    fun sendPhoneNumber(phone: String) {
        _lastError.value = null
        lastSubmittedPhone = phone
        client?.send(TdApi.SetAuthenticationPhoneNumber(phone, null)) { res ->
            if (res is TdApi.Error) _lastError.value = res.message
        }
    }

    fun checkAuthCode(code: String) {
        _lastError.value = null
        client?.send(TdApi.CheckAuthenticationCode(code)) { res ->
            if (res is TdApi.Error) _lastError.value = res.message
        }
    }

    fun checkPassword(password: String) {
        _lastError.value = null
        client?.send(TdApi.CheckAuthenticationPassword(password)) { res ->
            if (res is TdApi.Error) _lastError.value = res.message
        }
    }

    fun loadChats(limit: Int = 60) {
        if (_isDemoMode.value) return
        client?.send(TdApi.LoadChats(TdApi.ChatListMain(), limit)) { _ -> }
    }

    fun openChat(chatId: Long) {
        if (_isDemoMode.value) return
        client?.send(TdApi.GetChatHistory(chatId, 0L, 0, 40, false)) { res ->
            if (res is TdApi.Messages) {
                val items = res.messages.map { mapTdMessage(it) }.reversed()
                _messagesByChat.update { it + (chatId to items) }
            }
        }
    }

    fun sendMessage(chatId: Long, text: String, replyToMessageId: Long = 0L) {
        if (text.isBlank()) return
        if (_isDemoMode.value) {
            val newMsg = MessageItem(
                id = System.currentTimeMillis(),
                chatId = chatId,
                senderName = "Вы",
                text = text,
                timeText = timeFormat.format(Date()),
                isOutgoing = true,
                isRead = true
            )
            _messagesByChat.update { map ->
                map + (chatId to (map[chatId].orEmpty() + newMsg))
            }
            _chats.update { list ->
                list.map { if (it.id == chatId) it.copy(lastMessage = text, lastMessageTime = newMsg.timeText) else it }
            }
            return
        }

        val replyTo = if (replyToMessageId != 0L) TdApi.InputMessageReplyToMessage(replyToMessageId, null, 0, "") else null
        val content = TdApi.InputMessageText(TdApi.FormattedText(text, null), null, false)
        client?.send(TdApi.SendMessage(chatId, null, replyTo, null, null, content)) { res ->
            if (res is TdApi.Error) _lastError.value = res.message
        }
    }

    fun addReaction(chatId: Long, messageId: Long, emoji: String) {
        if (_isDemoMode.value) {
            _messagesByChat.update { map ->
                val updated = map[chatId].orEmpty().map { msg ->
                    if (msg.id == messageId) {
                        val existing = msg.reactions.find { it.emoji == emoji }
                        val newList = if (existing != null) {
                            msg.reactions.map { if (it.emoji == emoji) it.copy(count = it.count + 1, isChosen = true) else it }
                        } else {
                            msg.reactions + MessageReaction(emoji, 1, true)
                        }
                        msg.copy(reactions = newList)
                    } else msg
                }
                map + (chatId to updated)
            }
            return
        }
        client?.send(TdApi.AddMessageReaction(chatId, messageId, TdApi.ReactionTypeEmoji(emoji), false, true)) { _ -> }
    }

    fun deleteMessage(chatId: Long, messageId: Long) {
        if (_isDemoMode.value) {
            _messagesByChat.update { map ->
                map + (chatId to map[chatId].orEmpty().filterNot { it.id == messageId })
            }
            return
        }
        client?.send(TdApi.DeleteMessages(chatId, longArrayOf(messageId), true)) { _ -> }
    }

    fun loadActiveSessions() {
        if (_isDemoMode.value) return
        client?.send(TdApi.GetActiveSessions()) { res ->
            if (res is TdApi.Sessions) {
                _sessions.value = res.sessions.map { s ->
                    SessionItem(
                        id = s.id,
                        deviceModel = s.deviceModel,
                        applicationName = "${s.applicationName} ${s.applicationVersion}",
                        country = s.location,
                        ip = s.ipAddress,
                        isCurrent = s.isCurrent,
                        lastActive = if (s.isCurrent) "Активен сейчас" else timeFormat.format(Date(s.lastActiveDate * 1000L))
                    )
                }
            }
        }
    }

    fun terminateSession(sessionId: Long) {
        if (_isDemoMode.value) return
        client?.send(TdApi.TerminateSession(sessionId)) { res ->
            if (res is TdApi.Ok) loadActiveSessions()
        }
    }

    fun logOut() {
        if (_isDemoMode.value) {
            _isDemoMode.value = false
            _authState.value = AuthState.NeedDevApiSetup
            return
        }
        client?.send(TdApi.LogOut()) { _ -> }
    }

    private fun fetchMe() {
        client?.send(TdApi.GetMe()) { res ->
            if (res is TdApi.User) {
                _currentUser.value = UserInfo(
                    id = res.id,
                    firstName = res.firstName,
                    lastName = res.lastName,
                    username = res.usernames?.activeUsernames?.firstOrNull() ?: "",
                    phoneNumber = res.phoneNumber
                )
            }
        }
    }

    private fun upsertChat(chat: TdApi.Chat) {
        val isChannel = (chat.type as? TdApi.ChatTypeSupergroup)?.isChannel == true
        val isGroup = chat.type is TdApi.ChatTypeBasicGroup || (chat.type is TdApi.ChatTypeSupergroup && !isChannel)
        val item = ChatItem(
            id = chat.id,
            title = chat.title,
            lastMessage = extractMessageText(chat.lastMessage),
            lastMessageTime = chat.lastMessage?.date?.let { timeFormat.format(Date(it * 1000L)) } ?: "",
            unreadCount = chat.unreadCount,
            isPinned = chat.positions.any { it.isPinned },
            isBot = false,
            isChannel = isChannel,
            isGroup = isGroup
        )
        _chats.update { list ->
            val filtered = list.filterNot { it.id == item.id }
            listOf(item) + filtered
        }
    }

    private fun mapTdMessage(msg: TdApi.Message): MessageItem {
        return MessageItem(
            id = msg.id,
            chatId = msg.chatId,
            senderName = if (msg.isOutgoing) "Вы" else "Собеседник",
            text = extractMessageText(msg),
            timeText = timeFormat.format(Date(msg.date * 1000L)),
            isOutgoing = msg.isOutgoing,
            isRead = true,
            isEdited = msg.editDate > 0
        )
    }

    private fun extractMessageText(msg: TdApi.Message?): String {
        if (msg == null) return ""
        return when (val c = msg.content) {
            is TdApi.MessageText -> c.text.text
            is TdApi.MessagePhoto -> c.caption.text.ifBlank { "📷 Фото" }
            is TdApi.MessageVideo -> c.caption.text.ifBlank { "🎥 Видео" }
            is TdApi.MessageVoiceNote -> "🎤 Голосовое сообщение"
            is TdApi.MessageSticker -> "${c.sticker.emoji} Стикер"
            is TdApi.MessageDocument -> "📎 ${c.document.fileName}"
            else -> "Сообщение"
        }
    }

    fun clearError() {
        _lastError.value = null
    }
}
