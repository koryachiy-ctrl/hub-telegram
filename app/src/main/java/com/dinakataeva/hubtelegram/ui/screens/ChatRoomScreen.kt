package com.dinakataeva.hubtelegram.ui.screens

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ArrowBack
import androidx.compose.material.icons.rounded.AttachFile
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DoneAll
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.Send
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.dinakataeva.hubtelegram.config.AppPreferencesState
import com.dinakataeva.hubtelegram.tdlib.ChatItem
import com.dinakataeva.hubtelegram.tdlib.MessageItem
import com.dinakataeva.hubtelegram.ui.components.WallpaperLayer
import com.dinakataeva.hubtelegram.ui.theme.BloodOledColors
import com.dinakataeva.hubtelegram.ui.theme.bloodGlassCard

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun ChatRoomScreen(
    prefs: AppPreferencesState,
    chat: ChatItem,
    messages: List<MessageItem>,
    onBack: () -> Unit,
    onSendMessage: (text: String, replyToId: Long) -> Unit,
    onAddReaction: (messageId: Long, emoji: String) -> Unit,
    onDeleteMessage: (messageId: Long) -> Unit,
    onToggleBeloved: () -> Unit,
    onOpenSettings: () -> Unit
) {
    var inputText by remember { mutableStateOf("") }
    var replyTo by remember { mutableStateOf<MessageItem?>(null) }
    var menuMessageId by remember { mutableStateOf<Long?>(null) }
    val isBeloved = chat.id == prefs.belovedChatId

    Box(modifier = Modifier.fillMaxSize()) {
        WallpaperLayer(
            wallpaperPath = prefs.chatRoomWallpaperPath,
            dimAlpha = prefs.wallpaperDim,
            blurEnabled = prefs.blurEnabled,
            bloodGlowIntensity = prefs.bloodGlowIntensity
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .imePadding()
        ) {
            // Полупрозрачная верхняя шапка чата
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 8.dp)
                    .bloodGlassCard(prefs.glassOpacity, 20.dp, prefs.bloodGlowIntensity)
                    .padding(horizontal = 6.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onBack) {
                    Icon(Icons.Rounded.ArrowBack, contentDescription = "Назад", tint = BloodOledColors.TextPrimary)
                }
                Box(
                    modifier = Modifier
                        .size(38.dp)
                        .clip(CircleShape)
                        .background(Color(chat.avatarColorHex)),
                    contentAlignment = Alignment.Center
                ) {
                    Text(chat.title.take(1).uppercase(), color = Color.White, fontWeight = FontWeight.Bold)
                }
                Spacer(Modifier.width(10.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = chat.title,
                        color = BloodOledColors.TextPrimary,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1
                    )
                    Text(
                        text = if (chat.isOnline) "в сети" else if (chat.isBot) "бот" else "был(а) недавно",
                        color = if (chat.isOnline) BloodOledColors.OnlineGreen else BloodOledColors.TextSecondary,
                        fontSize = 11.sp
                    )
                }
                IconButton(onClick = onToggleBeloved) {
                    Icon(
                        Icons.Rounded.Favorite,
                        contentDescription = "Любимый чат",
                        tint = if (isBeloved) BloodOledColors.NeonBlood else BloodOledColors.TextSecondary
                    )
                }
                IconButton(onClick = onOpenSettings) {
                    Icon(Icons.Rounded.Tune, contentDescription = "Обои чата", tint = BloodOledColors.TextPrimary)
                }
            }

            // Список сообщений
            LazyColumn(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp),
                contentPadding = PaddingValues(vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(messages, key = { it.id }) { msg ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = if (msg.isOutgoing) Arrangement.End else Arrangement.Start
                    ) {
                        Box {
                            val bubbleBrush = if (msg.isOutgoing) {
                                Brush.linearGradient(
                                    colors = listOf(
                                        BloodOledColors.DeepCrimson.copy(alpha = prefs.bubbleOpacity),
                                        BloodOledColors.BloodRed.copy(alpha = (prefs.bubbleOpacity + 0.08f).coerceAtMost(0.96f))
                                    )
                                )
                            } else {
                                Brush.linearGradient(
                                    colors = listOf(
                                        BloodOledColors.CrimsonElevated.copy(alpha = prefs.bubbleOpacity),
                                        BloodOledColors.PureOledBlack.copy(alpha = (prefs.bubbleOpacity + 0.1f).coerceAtMost(0.95f))
                                    )
                                )
                            }

                            Column(
                                modifier = Modifier
                                    .widthIn(max = 295.dp)
                                    .clip(
                                        RoundedCornerShape(
                                            topStart = 18.dp,
                                            topEnd = 18.dp,
                                            bottomStart = if (msg.isOutgoing) 18.dp else 4.dp,
                                            bottomEnd = if (msg.isOutgoing) 4.dp else 18.dp
                                        )
                                    )
                                    .background(bubbleBrush)
                                    .combinedClickable(
                                        onClick = { menuMessageId = msg.id },
                                        onLongClick = { replyTo = msg }
                                    )
                                    .padding(horizontal = 13.dp, vertical = 9.dp)
                            ) {
                                if (!msg.replyToText.isNullOrBlank()) {
                                    Text(
                                        text = "↩ ${msg.replyToText}",
                                        color = BloodOledColors.RoseAccent,
                                        fontSize = 11.sp,
                                        maxLines = 1
                                    )
                                    Spacer(Modifier.height(3.dp))
                                }

                                Text(
                                    text = msg.text,
                                    color = BloodOledColors.TextPrimary,
                                    fontSize = 14.sp,
                                    lineHeight = 19.sp
                                )

                                if (msg.reactions.isNotEmpty()) {
                                    Spacer(Modifier.height(6.dp))
                                    Row(horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                                        msg.reactions.forEach { reaction ->
                                            Box(
                                                modifier = Modifier
                                                    .clip(RoundedCornerShape(10.dp))
                                                    .background(Color.Black.copy(alpha = 0.35f))
                                                    .clickable { onAddReaction(msg.id, reaction.emoji) }
                                                    .padding(horizontal = 7.dp, vertical = 2.dp)
                                            ) {
                                                Text(
                                                    text = "${reaction.emoji} ${reaction.count}",
                                                    color = Color.White,
                                                    fontSize = 11.sp
                                                )
                                            }
                                        }
                                    }
                                }

                                Spacer(Modifier.height(3.dp))
                                Row(
                                    modifier = Modifier.align(Alignment.End),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    if (msg.isEdited) {
                                        Text("изм. ", color = BloodOledColors.TextSecondary, fontSize = 10.sp)
                                    }
                                    Text(
                                        text = msg.timeText,
                                        color = BloodOledColors.TextSecondary,
                                        fontSize = 10.sp
                                    )
                                    if (msg.isOutgoing) {
                                        Spacer(Modifier.width(4.dp))
                                        Icon(
                                            imageVector = Icons.Rounded.DoneAll,
                                            contentDescription = null,
                                            tint = if (msg.isRead) BloodOledColors.RoseAccent else BloodOledColors.TextSecondary,
                                            modifier = Modifier.size(13.dp)
                                        )
                                    }
                                }
                            }

                            DropdownMenu(
                                expanded = menuMessageId == msg.id,
                                onDismissRequest = { menuMessageId = null },
                                modifier = Modifier.background(BloodOledColors.CrimsonSurface)
                            ) {
                                DropdownMenuItem(
                                    text = { Text("Ответить", color = BloodOledColors.TextPrimary) },
                                    onClick = {
                                        replyTo = msg
                                        menuMessageId = null
                                    }
                                )
                                DropdownMenuItem(
                                    text = { Text("Реакция ❤️", color = BloodOledColors.TextPrimary) },
                                    onClick = {
                                        onAddReaction(msg.id, "❤️")
                                        menuMessageId = null
                                    }
                                )
                                DropdownMenuItem(
                                    text = { Text("Реакция 🔥", color = BloodOledColors.TextPrimary) },
                                    onClick = {
                                        onAddReaction(msg.id, "🔥")
                                        menuMessageId = null
                                    }
                                )
                                DropdownMenuItem(
                                    text = { Text("Удалить", color = BloodOledColors.NeonBlood) },
                                    onClick = {
                                        onDeleteMessage(msg.id)
                                        menuMessageId = null
                                    }
                                )
                            }
                        }
                    }
                }
            }

            // Плашка ответа (Reply)
            if (replyTo != null) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 4.dp)
                        .bloodGlassCard(prefs.glassOpacity, 14.dp, prefs.bloodGlowIntensity)
                        .padding(horizontal = 12.dp, vertical = 7.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Ответ: ${replyTo?.text.orEmpty()}",
                        color = BloodOledColors.RoseAccent,
                        fontSize = 12.sp,
                        maxLines = 1,
                        modifier = Modifier.weight(1f)
                    )
                    Icon(
                        Icons.Rounded.Close,
                        contentDescription = "Отменить",
                        tint = BloodOledColors.TextSecondary,
                        modifier = Modifier
                            .size(18.dp)
                            .clickable { replyTo = null }
                    )
                }
            }

            // Нижняя стеклянная панель ввода сообщения
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 8.dp)
                    .bloodGlassCard(prefs.glassOpacity, 24.dp, prefs.bloodGlowIntensity)
                    .padding(horizontal = 8.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = { /* Вложения/обои */ }) {
                    Icon(Icons.Rounded.AttachFile, contentDescription = "Прикрепить", tint = BloodOledColors.TextSecondary)
                }

                Box(modifier = Modifier.weight(1f)) {
                    if (inputText.isEmpty()) {
                        Text("Сообщение...", color = BloodOledColors.TextMuted, fontSize = 14.sp)
                    }
                    BasicTextField(
                        value = inputText,
                        onValueChange = { inputText = it },
                        textStyle = TextStyle(color = BloodOledColors.TextPrimary, fontSize = 14.sp),
                        cursorBrush = SolidColor(BloodOledColors.NeonBlood),
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                if (inputText.isBlank()) {
                    IconButton(onClick = { onSendMessage("🎤 Голосовое сообщение", replyTo?.id ?: 0L) }) {
                        Icon(Icons.Rounded.Mic, contentDescription = "Голосовое", tint = BloodOledColors.TextSecondary)
                    }
                } else {
                    IconButton(
                        onClick = {
                            onSendMessage(inputText, replyTo?.id ?: 0L)
                            inputText = ""
                            replyTo = null
                        },
                        modifier = Modifier
                            .size(38.dp)
                            .clip(CircleShape)
                            .background(BloodOledColors.NeonBlood)
                    ) {
                        Icon(Icons.Rounded.Send, contentDescription = "Отправить", tint = Color.White, modifier = Modifier.size(18.dp))
                    }
                }
            }
        }
    }
}
