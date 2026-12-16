package com.dinakataeva.hubtelegram.ui.screens

import androidx.compose.foundation.background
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ArrowBack
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.PhoneAndroid
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.dinakataeva.hubtelegram.config.AppPreferencesState
import com.dinakataeva.hubtelegram.tdlib.SessionItem
import com.dinakataeva.hubtelegram.tdlib.UserInfo
import com.dinakataeva.hubtelegram.ui.components.WallpaperLayer
import com.dinakataeva.hubtelegram.ui.theme.BloodOledColors
import com.dinakataeva.hubtelegram.ui.theme.bloodGlassCard

@Composable
fun PhoneCheckScreen(
    prefs: AppPreferencesState,
    currentUser: UserInfo?,
    connectionState: String,
    sessions: List<SessionItem>,
    onBack: () -> Unit,
    onRefreshSessions: () -> Unit,
    onTerminateSession: (Long) -> Unit
) {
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
                .padding(horizontal = 14.dp)
        ) {
            Spacer(Modifier.height(10.dp))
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
                Text(
                    text = "Проверка телефона и сеансов",
                    color = BloodOledColors.TextPrimary,
                    fontSize = 17.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.weight(1f)
                )
                IconButton(onClick = onRefreshSessions) {
                    Icon(Icons.Rounded.Refresh, contentDescription = "Обновить", tint = BloodOledColors.TextPrimary)
                }
            }

            Spacer(Modifier.height(14.dp))

            // Карточка привязанного номера
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .bloodGlassCard(prefs.glassOpacity, 22.dp, prefs.bloodGlowIntensity)
                    .padding(18.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(CircleShape)
                            .background(BloodOledColors.DeepCrimson.copy(alpha = 0.4f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Rounded.VerifiedUser, contentDescription = null, tint = BloodOledColors.NeonBlood)
                    }
                    Spacer(Modifier.width(12.dp))
                    Column {
                        Text(
                            text = currentUser?.phoneNumber?.ifBlank { "Номер не авторизован" } ?: "Не выполнен вход",
                            color = BloodOledColors.TextPrimary,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = if (currentUser != null) {
                                "${currentUser.firstName} ${currentUser.lastName} (@${currentUser.username.ifBlank { "id${currentUser.id}" }})"
                            } else {
                                "Войдите в аккаунт через крутилку"
                            },
                            color = BloodOledColors.TextSecondary,
                            fontSize = 12.sp
                        )
                    }
                }
                Spacer(Modifier.height(12.dp))
                Text(
                    text = "Статус соединения: $connectionState",
                    color = BloodOledColors.OnlineGreen,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium
                )
            }

            Spacer(Modifier.height(16.dp))
            Text(
                text = "Активные устройства (${sessions.size})",
                color = BloodOledColors.TextSecondary,
                fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier.padding(horizontal = 4.dp)
            )
            Spacer(Modifier.height(8.dp))

            LazyColumn(
                contentPadding = PaddingValues(bottom = 20.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(sessions, key = { it.id }) { s ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .bloodGlassCard(prefs.glassOpacity, 18.dp, prefs.bloodGlowIntensity)
                            .padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Rounded.PhoneAndroid, contentDescription = null, tint = BloodOledColors.RoseAccent)
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = s.deviceModel,
                                color = BloodOledColors.TextPrimary,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                            Text(
                                text = "${s.applicationName} • ${s.country} (${s.ip})",
                                color = BloodOledColors.TextSecondary,
                                fontSize = 12.sp
                            )
                            Text(
                                text = s.lastActive,
                                color = if (s.isCurrent) BloodOledColors.OnlineGreen else BloodOledColors.TextMuted,
                                fontSize = 11.sp
                            )
                        }
                        if (!s.isCurrent) {
                            IconButton(onClick = { onTerminateSession(s.id) }) {
                                Icon(Icons.Rounded.DeleteOutline, contentDescription = "Завершить", tint = BloodOledColors.NeonBlood)
                            }
                        } else {
                            Text("Текущий", color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }
}
