package com.dinakataeva.hubtelegram.ui.screens

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Image
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.dinakataeva.hubtelegram.config.AppPreferences
import com.dinakataeva.hubtelegram.config.AppPreferencesState
import com.dinakataeva.hubtelegram.config.TelegramConfig
import com.dinakataeva.hubtelegram.config.WallpaperSlot
import com.dinakataeva.hubtelegram.ui.components.WallpaperLayer
import com.dinakataeva.hubtelegram.ui.theme.BloodOledColors
import com.dinakataeva.hubtelegram.ui.theme.bloodGlassCard
import kotlin.math.roundToInt

@Composable
fun SettingsScreen(
    prefsState: AppPreferencesState,
    preferences: AppPreferences,
    onBack: () -> Unit,
    onApiUpdated: () -> Unit
) {
    var activeSlot by remember { mutableStateOf(WallpaperSlot.HUB) }
    var versionTaps by remember { mutableIntStateOf(0) }
    var showDevApiDialog by remember { mutableStateOf(false) }

    val pickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri ->
        if (uri != null) {
            preferences.saveWallpaperFromUri(activeSlot, uri)
        }
    }

    val sliderColors = SliderDefaults.colors(
        thumbColor = BloodOledColors.NeonBlood,
        activeTrackColor = BloodOledColors.NeonBlood,
        inactiveTrackColor = BloodOledColors.BloodRed.copy(alpha = 0.3f)
    )

    Box(modifier = Modifier.fillMaxSize()) {
        WallpaperLayer(
            wallpaperPath = prefsState.hubWallpaperPath,
            dimAlpha = prefsState.wallpaperDim,
            blurEnabled = prefsState.blurEnabled,
            bloodGlowIntensity = prefsState.bloodGlowIntensity
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(horizontal = 14.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Spacer(Modifier.height(10.dp))

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .bloodGlassCard(prefsState.glassOpacity, 20.dp, prefsState.bloodGlowIntensity)
                    .padding(horizontal = 8.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onBack) {
                    Icon(Icons.Rounded.ArrowBack, contentDescription = "Назад", tint = BloodOledColors.TextPrimary)
                }
                Text(
                    text = "Обои, Прозрачность и О приложении",
                    color = BloodOledColors.TextPrimary,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            // Обои для 3 экранов раздельно
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .bloodGlassCard(prefsState.glassOpacity, 22.dp, prefsState.bloodGlowIntensity)
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = "Собственные обои Telegram",
                    color = BloodOledColors.TextPrimary,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold
                )

                WallpaperSlot.entries.forEach { slot ->
                    val hasCustom = when (slot) {
                        WallpaperSlot.HUB -> !prefsState.hubWallpaperPath.isNullOrBlank()
                        WallpaperSlot.CHATS -> !prefsState.chatsWallpaperPath.isNullOrBlank()
                        WallpaperSlot.CHAT_ROOM -> !prefsState.chatRoomWallpaperPath.isNullOrBlank()
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(slot.label, color = BloodOledColors.TextPrimary, fontSize = 13.sp, fontWeight = FontWeight.Medium)
                            Text(
                                text = if (hasCustom) "Установлены свои обои" else "Кроваво-чёрный OLED по умолчанию",
                                color = BloodOledColors.TextSecondary,
                                fontSize = 11.sp
                            )
                        }
                        IconButton(onClick = {
                            activeSlot = slot
                            pickerLauncher.launch("image/*")
                        }) {
                            Icon(Icons.Rounded.Image, contentDescription = "Выбрать", tint = BloodOledColors.NeonBlood)
                        }
                        if (hasCustom) {
                            IconButton(onClick = { preferences.clearWallpaper(slot) }) {
                                Icon(Icons.Rounded.Delete, contentDescription = "Сбросить", tint = BloodOledColors.TextSecondary)
                            }
                        }
                    }
                }
            }

            // Прозрачность и стекло (Glassmorphism)
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .bloodGlassCard(prefsState.glassOpacity, 22.dp, prefsState.bloodGlowIntensity)
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = "Прозрачность и стекло (Glass OLED)",
                    color = BloodOledColors.TextPrimary,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold
                )

                Text("Прозрачность панелей: ${(prefsState.glassOpacity * 100).roundToInt()}%", color = BloodOledColors.TextSecondary, fontSize = 12.sp)
                Slider(
                    value = prefsState.glassOpacity,
                    onValueChange = { preferences.setGlassOpacity(it) },
                    valueRange = 0.15f..0.95f,
                    colors = sliderColors
                )

                Text("Прозрачность пузырей чата: ${(prefsState.bubbleOpacity * 100).roundToInt()}%", color = BloodOledColors.TextSecondary, fontSize = 12.sp)
                Slider(
                    value = prefsState.bubbleOpacity,
                    onValueChange = { preferences.setBubbleOpacity(it) },
                    valueRange = 0.25f..0.95f,
                    colors = sliderColors
                )

                Text("Затемнение обоев: ${(prefsState.wallpaperDim * 100).roundToInt()}%", color = BloodOledColors.TextSecondary, fontSize = 12.sp)
                Slider(
                    value = prefsState.wallpaperDim,
                    onValueChange = { preferences.setWallpaperDim(it) },
                    valueRange = 0.05f..0.92f,
                    colors = sliderColors
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("Размытие фона (Blur)", color = BloodOledColors.TextPrimary, fontSize = 14.sp)
                    Switch(
                        checked = prefsState.blurEnabled,
                        onCheckedChange = { preferences.setBlurEnabled(it) },
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = Color.White,
                            checkedTrackColor = BloodOledColors.NeonBlood
                        )
                    )
                }
            }

            // О приложении (Автор и зафиксированная версия 26.06.27)
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .bloodGlassCard(prefsState.glassOpacity, 22.dp, prefsState.bloodGlowIntensity)
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    text = TelegramConfig.APP_NAME,
                    color = BloodOledColors.TextPrimary,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "Автор: ${TelegramConfig.APP_AUTHOR}",
                    color = BloodOledColors.RoseAccent,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold
                )
                Text(
                    text = "Версия: ${TelegramConfig.APP_VERSION}",
                    color = BloodOledColors.TextSecondary,
                    fontSize = 13.sp,
                    modifier = Modifier.clickable {
                        versionTaps++
                        if (versionTaps >= 5) {
                            versionTaps = 0
                            showDevApiDialog = true
                        }
                    }
                )
            }

            Spacer(Modifier.height(20.dp))
        }
    }

    if (showDevApiDialog) {
        var apiIdInput by remember { mutableStateOf(prefsState.devOverrideApiId.takeIf { it != 0 }?.toString() ?: "") }
        var apiHashInput by remember { mutableStateOf(prefsState.devOverrideApiHash) }
        AlertDialog(
            onDismissRequest = { showDevApiDialog = false },
            containerColor = BloodOledColors.CrimsonSurface,
            title = { Text("Конфигурация TDLib (скрыто)", color = BloodOledColors.TextPrimary) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = apiIdInput,
                        onValueChange = { apiIdInput = it },
                        label = { Text("API ID") }
                    )
                    OutlinedTextField(
                        value = apiHashInput,
                        onValueChange = { apiHashInput = it },
                        label = { Text("API HASH") }
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        preferences.setDevApiOverride(apiIdInput.toIntOrNull() ?: 0, apiHashInput)
                        showDevApiDialog = false
                        onApiUpdated()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = BloodOledColors.NeonBlood)
                ) {
                    Text("Сохранить")
                }
            },
            dismissButton = {
                TextButton(onClick = { showDevApiDialog = false }) {
                    Text("Отмена", color = BloodOledColors.TextSecondary)
                }
            }
        )
    }
}
