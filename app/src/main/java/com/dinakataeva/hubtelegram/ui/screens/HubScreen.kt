package com.dinakataeva.hubtelegram.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ArrowForward
import androidx.compose.material.icons.rounded.Favorite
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.dinakataeva.hubtelegram.config.AppPreferencesState
import com.dinakataeva.hubtelegram.config.TelegramConfig
import com.dinakataeva.hubtelegram.tdlib.ChatItem
import com.dinakataeva.hubtelegram.tdlib.UserInfo
import com.dinakataeva.hubtelegram.ui.components.HubDestination
import com.dinakataeva.hubtelegram.ui.components.InertialWheelSpinner
import com.dinakataeva.hubtelegram.ui.components.WallpaperLayer
import com.dinakataeva.hubtelegram.ui.theme.BloodOledColors
import com.dinakataeva.hubtelegram.ui.theme.bloodGlassCard

@Composable
fun HubScreen(
    prefs: AppPreferencesState,
    connectionState: String,
    currentUser: UserInfo?,
    chats: List<ChatItem>,
    onNavigate: (HubDestination) -> Unit,
    onOpenSettings: () -> Unit
) {
    var selectedDest by remember { mutableStateOf(HubDestination.CHATS) }
    val totalUnread = remember(chats) { chats.sumOf { it.unreadCount } }
    val botsCount = remember(chats) { chats.count { it.isBot } }

    Box(modifier = Modifier.fillMaxSize()) {
        WallpaperLayer(
            wallpaperPath = prefs.hubWallpaperPath,
            dimAlpha = prefs.wallpaperDim,
            blurEnabled = prefs.blurEnabled,
            bloodGlowIntensity = prefs.bloodGlowIntensity
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(horizontal = 18.dp, vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Верхняя стеклянная панель hub_telegram
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .bloodGlassCard(
                        alpha = prefs.glassOpacity,
                        cornerRadius = 20.dp,
                        glowIntensity = prefs.bloodGlowIntensity
                    )
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(9.dp)
                                .clip(CircleShape)
                                .background(BloodOledColors.NeonBlood)
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = TelegramConfig.APP_NAME,
                            color = BloodOledColors.TextPrimary,
                            fontSize = 19.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 0.6.sp
                        )
                    }
                    Spacer(Modifier.height(2.dp))
                    Text(
                        text = "$connectionState • v${TelegramConfig.APP_VERSION}",
                        color = BloodOledColors.TextSecondary,
                        fontSize = 11.sp
                    )
                }

                IconButton(
                    onClick = onOpenSettings,
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(BloodOledColors.CrimsonElevated.copy(alpha = 0.7f))
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Tune,
                        contentDescription = "Обои и прозрачность",
                        tint = BloodOledColors.TextPrimary
                    )
                }
            }

            Spacer(Modifier.height(16.dp))

            // Быстрая плашка "Чат с любимым ❤️"
            if (prefs.belovedChatTitle.isNotBlank()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .bloodGlassCard(
                            alpha = prefs.glassOpacity,
                            cornerRadius = 16.dp,
                            glowIntensity = prefs.bloodGlowIntensity
                        )
                        .clickable { onNavigate(HubDestination.BELOVED) }
                        .padding(horizontal = 16.dp, vertical = 11.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Favorite,
                        contentDescription = null,
                        tint = BloodOledColors.NeonBlood,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(Modifier.width(10.dp))
                    Text(
                        text = prefs.belovedChatTitle,
                        color = BloodOledColors.TextPrimary,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.weight(1f)
                    )
                    Text(
                        text = "Открыть",
                        color = BloodOledColors.RoseAccent,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
                Spacer(Modifier.height(14.dp))
            }

            // Карточка предпросмотра выбранного сектора
            AnimatedContent(
                targetState = selectedDest,
                label = "hub_preview"
            ) { dest ->
                val detailLine = when (dest) {
                    HubDestination.CHATS -> "Чатов: ${chats.size} • Непрочитанных: $totalUnread"
                    HubDestination.BELOVED -> if (prefs.belovedChatTitle.isNotBlank()) {
                        "Закреплено: ${prefs.belovedChatTitle}"
                    } else {
                        "Нажмите, чтобы выбрать любимый контакт ❤️"
                    }
                    HubDestination.BOTS -> "Доступных ботов: $botsCount"
                    HubDestination.PHONE_CHECK -> currentUser?.phoneNumber?.ifBlank { "Аккаунт подключён" }
                        ?: "Проверка номера и активных сеансов"
                    HubDestination.ACCOUNT_LOGIN -> if (currentUser != null) {
                        "Профиль: ${currentUser.firstName} ${currentUser.lastName}"
                    } else {
                        "Вход по номеру телефона без API-ключей"
                    }
                }

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .bloodGlassCard(
                            alpha = prefs.glassOpacity,
                            cornerRadius = 24.dp,
                            glowIntensity = prefs.bloodGlowIntensity
                        )
                        .clickable { onNavigate(dest) }
                        .padding(18.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(42.dp)
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(dest.accentColor.copy(alpha = 0.25f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = dest.icon,
                                    contentDescription = null,
                                    tint = dest.accentColor
                                )
                            }
                            Spacer(Modifier.width(12.dp))
                            Column {
                                Text(
                                    text = dest.title,
                                    color = BloodOledColors.TextPrimary,
                                    fontSize = 18.sp,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = dest.subtitle,
                                    color = BloodOledColors.TextSecondary,
                                    fontSize = 12.sp
                                )
                            }
                        }

                        Icon(
                            imageVector = Icons.Rounded.ArrowForward,
                            contentDescription = "Перейти",
                            tint = BloodOledColors.NeonBlood
                        )
                    }

                    Spacer(Modifier.height(12.dp))
                    Text(
                        text = detailLine,
                        color = Color.White.copy(alpha = 0.88f),
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Medium
                    )
                }
            }

            Spacer(Modifier.weight(1f))

            Text(
                text = "Крутаните колесо — плавная остановка 3–5 сек",
                color = BloodOledColors.TextSecondary,
                fontSize = 11.sp
            )
            Spacer(Modifier.height(8.dp))

            // Инерционная крутилка снизу экрана hub_telegram
            InertialWheelSpinner(
                selectedDestination = selectedDest,
                glassOpacity = prefs.glassOpacity,
                glowIntensity = prefs.bloodGlowIntensity,
                onDestinationChanged = { selectedDest = it },
                onOpenSelected = { onNavigate(it) }
            )

            Spacer(Modifier.height(6.dp))
            Text(
                text = "Автор: ${TelegramConfig.APP_AUTHOR}",
                color = BloodOledColors.TextMuted,
                fontSize = 11.sp
            )
        }
    }
}
