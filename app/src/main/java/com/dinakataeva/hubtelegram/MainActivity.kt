package com.dinakataeva.hubtelegram

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.dinakataeva.hubtelegram.config.AppPreferences
import com.dinakataeva.hubtelegram.tdlib.ChatFolder
import com.dinakataeva.hubtelegram.tdlib.TdLibManager
import com.dinakataeva.hubtelegram.ui.components.HubDestination
import com.dinakataeva.hubtelegram.ui.screens.AuthScreen
import com.dinakataeva.hubtelegram.ui.screens.ChatRoomScreen
import com.dinakataeva.hubtelegram.ui.screens.ChatsScreen
import com.dinakataeva.hubtelegram.ui.screens.HubScreen
import com.dinakataeva.hubtelegram.ui.screens.PhoneCheckScreen
import com.dinakataeva.hubtelegram.ui.screens.SettingsScreen
import com.dinakataeva.hubtelegram.ui.theme.HubTelegramTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val preferences = AppPreferences(applicationContext)
        val tdLibManager = TdLibManager(applicationContext, preferences)
        tdLibManager.start()

        setContent {
            HubTelegramTheme {
                HubTelegramApp(preferences, tdLibManager)
            }
        }
    }
}

@Composable
private fun HubTelegramApp(
    preferences: AppPreferences,
    tdLibManager: TdLibManager
) {
    val navController = rememberNavController()
    val prefs by preferences.state.collectAsState()
    val authState by tdLibManager.authState.collectAsState()
    val connectionState by tdLibManager.connectionState.collectAsState()
    val chats by tdLibManager.chats.collectAsState()
    val messagesByChat by tdLibManager.messagesByChat.collectAsState()
    val sessions by tdLibManager.sessions.collectAsState()
    val currentUser by tdLibManager.currentUser.collectAsState()
    val lastError by tdLibManager.lastError.collectAsState()

    NavHost(
        navController = navController,
        startDestination = "hub_telegram"
    ) {
        composable("hub_telegram") {
            HubScreen(
                prefs = prefs,
                connectionState = connectionState,
                currentUser = currentUser,
                chats = chats,
                onNavigate = { dest ->
                    when (dest) {
                        HubDestination.CHATS -> navController.navigate("chats/ALL/false")
                        HubDestination.BELOVED -> {
                            if (prefs.belovedChatId != 0L && chats.any { it.id == prefs.belovedChatId }) {
                                tdLibManager.openChat(prefs.belovedChatId)
                                navController.navigate("chat/${prefs.belovedChatId}")
                            } else {
                                navController.navigate("chats/PERSONAL/true")
                            }
                        }
                        HubDestination.BOTS -> navController.navigate("chats/BOTS/false")
                        HubDestination.PHONE_CHECK -> {
                            tdLibManager.loadActiveSessions()
                            navController.navigate("phone_check")
                        }
                        HubDestination.ACCOUNT_LOGIN -> navController.navigate("auth")
                    }
                },
                onOpenSettings = { navController.navigate("settings") }
            )
        }

        composable(
            route = "chats/{folder}/{selectingBeloved}",
            arguments = listOf(
                navArgument("folder") { type = NavType.StringType },
                navArgument("selectingBeloved") { type = NavType.BoolType }
            )
        ) { backStackEntry ->
            val folderName = backStackEntry.arguments?.getString("folder") ?: "ALL"
            val selectingBeloved = backStackEntry.arguments?.getBoolean("selectingBeloved") ?: false
            val initialFolder = remember(folderName) {
                runCatching { ChatFolder.valueOf(folderName) }.getOrDefault(ChatFolder.ALL)
            }
            ChatsScreen(
                prefs = prefs,
                chats = chats,
                initialFolder = initialFolder,
                selectingBeloved = selectingBeloved,
                onBack = { navController.popBackStack() },
                onOpenChat = { chat ->
                    tdLibManager.openChat(chat.id)
                    navController.navigate("chat/${chat.id}")
                },
                onSetBelovedChat = { chat ->
                    preferences.setBelovedChat(chat.id, chat.title)
                    if (selectingBeloved) {
                        tdLibManager.openChat(chat.id)
                        navController.navigate("chat/${chat.id}") {
                            popUpTo("hub_telegram")
                        }
                    }
                },
                onOpenSettings = { navController.navigate("settings") }
            )
        }

        composable(
            route = "chat/{chatId}",
            arguments = listOf(navArgument("chatId") { type = NavType.LongType })
        ) { backStackEntry ->
            val chatId = backStackEntry.arguments?.getLong("chatId") ?: 0L
            val chat = chats.find { it.id == chatId }
            val messages = messagesByChat[chatId].orEmpty()

            LaunchedEffect(chatId) {
                tdLibManager.openChat(chatId)
            }

            if (chat != null) {
                ChatRoomScreen(
                    prefs = prefs,
                    chat = chat,
                    messages = messages,
                    onBack = { navController.popBackStack() },
                    onSendMessage = { text, replyToId -> tdLibManager.sendMessage(chatId, text, replyToId) },
                    onAddReaction = { msgId, emoji -> tdLibManager.addReaction(chatId, msgId, emoji) },
                    onDeleteMessage = { msgId -> tdLibManager.deleteMessage(chatId, msgId) },
                    onToggleBeloved = {
                        if (prefs.belovedChatId == chatId) {
                            preferences.setBelovedChat(0L, "")
                        } else {
                            preferences.setBelovedChat(chatId, chat.title)
                        }
                    },
                    onOpenSettings = { navController.navigate("settings") }
                )
            }
        }

        composable("phone_check") {
            PhoneCheckScreen(
                prefs = prefs,
                currentUser = currentUser,
                connectionState = connectionState,
                sessions = sessions,
                onBack = { navController.popBackStack() },
                onRefreshSessions = { tdLibManager.loadActiveSessions() },
                onTerminateSession = { tdLibManager.terminateSession(it) }
            )
        }

        composable("auth") {
            AuthScreen(
                prefs = prefs,
                authState = authState,
                currentUser = currentUser,
                errorMessage = lastError,
                onBack = { navController.popBackStack() },
                onSubmitPhone = { tdLibManager.sendPhoneNumber(it) },
                onSubmitCode = { tdLibManager.checkAuthCode(it) },
                onSubmitPassword = { tdLibManager.checkPassword(it) },
                onEnableDemoPreview = {
                    tdLibManager.enableDemoPreview()
                    navController.popBackStack()
                },
                onLogOut = { tdLibManager.logOut() }
            )
        }

        composable("settings") {
            SettingsScreen(
                prefsState = prefs,
                preferences = preferences,
                onBack = { navController.popBackStack() },
                onApiUpdated = { tdLibManager.restartWithNewApi() }
            )
        }
    }
}
