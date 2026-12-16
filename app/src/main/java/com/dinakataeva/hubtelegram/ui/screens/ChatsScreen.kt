package com.dinakataeva.hubtelegram.ui.screens

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.PushPin
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.dinakataeva.hubtelegram.config.AppPreferencesState
import com.dinakataeva.hubtelegram.tdlib.ChatFolder
import com.dinakataeva.hubtelegram.tdlib.ChatItem
import com.dinakataeva.hubtelegram.ui.components.WallpaperLayer
import com.dinakataeva.hubtelegram.ui.theme.BloodOledColors
import com.dinakataeva.hubtelegram.ui.theme.bloodGlassCard

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun ChatsScreen(
    prefs: AppPreferencesState,
    chats: List<ChatItem>,
    initialFolder: ChatFolder = ChatFolder.ALL,
    selectingBeloved: Boolean = false,
    onBack: () -> Unit,
    onOpenChat: (ChatItem) -> Unit,
    onSetBelovedChat: (ChatItem) -> Unit,
    onOpenSettings: () -> Unit
) {
    var selectedFolder by remember { mutableStateOf(initialFolder) }
    var searchQuery by remember { mutableStateOf("") }

    val filteredChats = remember(chats, selectedFolder, searchQuery) {
        chats.filter { chat ->
            val folderMatch = when (selectedFolder) {
                ChatFolder.ALL -> true
                ChatFolder.UNREAD -> chat.unreadCount > 0
                ChatFolder.PERSONAL -> !chat.isBot && !chat.isChannel && !chat.isGroup
                ChatFolder.CHANNELS -> chat.isChannel
                ChatFolder.BOTS -> chat.isBot
            }
            val queryMatch = searchQuery.isBlank() ||
                chat.title.contains(searchQuery, ignoreCase = true) ||
                chat.lastMessage.contains(searchQuery, ignoreCase = true)
            folderMatch && queryMatch
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        WallpaperLayer(
            wallpaperPath = prefs.chatsWallpaperPath,
            dimAlpha = prefs.wallpaperDim,
            blurEnabled = prefs.blurEnabled,
            bloodGlowIntensity = prefs.bloodGlowIntensity
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(horizontal = 14.dp)
        ) {
            Spacer(Modifier.height(10.dp))

            // Верхний стеклянный бар
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .bloodGlassCard(prefs.glassOpacity, 20.dp, prefs.bloodGlowIntensity)
                    .padding(horizontal = 8.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onBack) {
                    Icon(Icons.Rounded.ArrowBack, contentDescription = "Назад", tint = BloodOledColors.TextPrimary)
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = if (selectingBeloved) "Выберите 1 «Любимый чат ❤️»" else "Чаты Telegram",
                        color = BloodOledColors.TextPrimary,
                        fontSize = 17.sp,
                        fontWeight = FontWeight.Bold
                    )
                    if (selectingBeloved) {
                        Text(
                            text = "Может быть только один — сразу откроется переписка",
                            color = BloodOledColors.RoseAccent,
                            fontSize = 11.sp
                        )
                    }
                }
                IconButton(onClick = onOpenSettings) {
                    Icon(Icons.Rounded.Tune, contentDescription = "Обои", tint = BloodOledColors.TextPrimary)
                }
            }

            Spacer(Modifier.height(10.dp))

            // Поиск
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .bloodGlassCard(prefs.glassOpacity, 16.dp, prefs.bloodGlowIntensity)
                    .padding(horizontal = 14.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(Icons.Rounded.Search, contentDescription = null, tint = BloodOledColors.TextSecondary, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(8.dp))
                Box(modifier = Modifier.weight(1f)) {
                    if (searchQuery.isEmpty()) {
                        Text("Поиск по чатам и сообщениям...", color = BloodOledColors.TextMuted, fontSize = 14.sp)
                    }
                    BasicTextField(
                        value = searchQuery,
                        onValueChange = { searchQuery = it },
                        singleLine = true,
                        textStyle = TextStyle(color = BloodOledColors.TextPrimary, fontSize = 14.sp),
                        cursorBrush = SolidColor(BloodOledColors.NeonBlood),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }

            Spacer(Modifier.height(10.dp))

            // Папки Telegram
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                ChatFolder.entries.forEach { folder ->
                    val active = folder == selectedFolder
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(14.dp))
                            .background(
                                if (active) BloodOledColors.DeepCrimson.copy(alpha = 0.85f)
                                else BloodOledColors.CrimsonSurface.copy(alpha = prefs.glassOpacity)
                            )
                            .combinedClickable(onClick = { selectedFolder = folder })
                            .padding(horizontal = 14.dp, vertical = 8.dp)
                    ) {
                        Text(
                            text = folder.title,
                            color = if (active) Color.White else BloodOledColors.TextSecondary,
                            fontSize = 13.sp,
                            fontWeight = if (active) FontWeight.Bold else FontWeight.Medium
                        )
                    }
                }
            }

            Spacer(Modifier.height(10.dp))

            LazyColumn(
                contentPadding = PaddingValues(bottom = 20.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(filteredChats, key = { it.id }) { chat ->
                    val isBeloved = chat.id == prefs.belovedChatId
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .bloodGlassCard(prefs.glassOpacity, 18.dp, prefs.bloodGlowIntensity)
                            .combinedClickable(
                                onClick = {
                                    if (selectingBeloved) {
                                        onSetBelovedChat(chat)
                                    } else {
                                        onOpenChat(chat)
                                    }
                                },
                                onLongClick = { onSetBelovedChat(chat) }
                            )
                            .padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // Аватар с индикатором онлайн
                        Box(modifier = Modifier.size(48.dp)) {
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .clip(CircleShape)
                                    .background(Color(chat.avatarColorHex)),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = chat.title.take(1).uppercase(),
                                    color = Color.White,
                                    fontSize = 19.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            if (chat.isOnline) {
                                Box(
                                    modifier = Modifier
                                        .size(12.dp)
                                        .align(Alignment.BottomEnd)
                                        .clip(CircleShape)
                                        .background(BloodOledColors.OnlineGreen)
                                )
                            }
                        }

                        Spacer(Modifier.width(12.dp))

                        Column(modifier = Modifier.weight(1f)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = chat.title,
                                    color = BloodOledColors.TextPrimary,
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f, fill = false)
                                )
                                if (isBeloved) {
                                    Spacer(Modifier.width(6.dp))
                                    Icon(
                                        Icons.Rounded.Favorite,
                                        contentDescription = "Любимый",
                                        tint = BloodOledColors.NeonBlood,
                                        modifier = Modifier.size(14.dp)
                                    )
                                }
                                if (chat.isPinned) {
                                    Spacer(Modifier.width(4.dp))
                                    Icon(
                                        Icons.Rounded.PushPin,
                                        contentDescription = "Закреплён",
                                        tint = BloodOledColors.TextSecondary,
                                        modifier = Modifier.size(13.dp)
                                    )
                                }
                            }
                            Spacer(Modifier.height(3.dp))
                            Text(
                                text = chat.lastMessage.ifBlank { "Нет сообщений" },
                                color = BloodOledColors.TextSecondary,
                                fontSize = 13.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }

                        Spacer(Modifier.width(8.dp))

                        Column(horizontalAlignment = Alignment.End) {
                            Text(
                                text = chat.lastMessageTime,
                                color = BloodOledColors.TextMuted,
                                fontSize = 11.sp
                            )
                            if (chat.unreadCount > 0) {
                                Spacer(Modifier.height(5.dp))
                                Box(
                                    modifier = Modifier
                                        .clip(CircleShape)
                                        .background(BloodOledColors.NeonBlood)
                                        .padding(horizontal = 7.dp, vertical = 2.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = chat.unreadCount.toString(),
                                        color = Color.White,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
