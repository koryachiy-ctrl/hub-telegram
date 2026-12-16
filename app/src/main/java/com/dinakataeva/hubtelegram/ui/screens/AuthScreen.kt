package com.dinakataeva.hubtelegram.ui.screens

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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.dinakataeva.hubtelegram.config.AppPreferencesState
import com.dinakataeva.hubtelegram.config.TelegramConfig
import com.dinakataeva.hubtelegram.tdlib.AuthState
import com.dinakataeva.hubtelegram.tdlib.UserInfo
import com.dinakataeva.hubtelegram.ui.components.WallpaperLayer
import com.dinakataeva.hubtelegram.ui.theme.BloodOledColors
import com.dinakataeva.hubtelegram.ui.theme.bloodGlassCard

/**
 * Экран входа в аккаунт.
 * Никаких полей для ввода API_ID / API_HASH здесь нет — ключи задаются один раз
 * в конфигурации сборки или GitHub Secrets, поэтому при пересылке APK меню API не появляется.
 */
@Composable
fun AuthScreen(
    prefs: AppPreferencesState,
    authState: AuthState,
    currentUser: UserInfo?,
    errorMessage: String?,
    onBack: () -> Unit,
    onSubmitPhone: (String) -> Unit,
    onSubmitCode: (String) -> Unit,
    onSubmitPassword: (String) -> Unit,
    onEnableDemoPreview: () -> Unit,
    onLogOut: () -> Unit
) {
    var phone by remember { mutableStateOf("+7") }
    var code by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }

    val fieldColors = OutlinedTextFieldDefaults.colors(
        focusedBorderColor = BloodOledColors.NeonBlood,
        unfocusedBorderColor = BloodOledColors.DeepCrimson.copy(alpha = 0.5f),
        focusedTextColor = BloodOledColors.TextPrimary,
        unfocusedTextColor = BloodOledColors.TextPrimary,
        cursorColor = BloodOledColors.NeonBlood,
        focusedLabelColor = BloodOledColors.RoseAccent,
        unfocusedLabelColor = BloodOledColors.TextSecondary
    )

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
                .padding(horizontal = 16.dp)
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
                    text = "Вход в аккаунт",
                    color = BloodOledColors.TextPrimary,
                    fontSize = 17.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            Spacer(Modifier.height(24.dp))

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .bloodGlassCard(prefs.glassOpacity, 24.dp, prefs.bloodGlowIntensity)
                    .padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Text(
                    text = "${TelegramConfig.APP_NAME} • v${TelegramConfig.APP_VERSION}",
                    color = BloodOledColors.RoseAccent,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold
                )

                when (authState) {
                    is AuthState.Initializing -> {
                        Text(
                            text = "Инициализация защищённого соединения Telegram...",
                            color = BloodOledColors.TextPrimary,
                            fontSize = 15.sp
                        )
                    }

                    is AuthState.NeedDevApiSetup -> {
                        Text(
                            text = "Подключение к Telegram",
                            color = BloodOledColors.TextPrimary,
                            fontSize = 19.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Для реального входа в Telegram разработчик задаёт TELEGRAM_API_ID и TELEGRAM_API_HASH один раз в GitHub Secrets (или в TelegramConfig.kt). Пока ключи не добавлены, вы можете открыть полный предпросмотр интерфейса.",
                            color = BloodOledColors.TextSecondary,
                            fontSize = 13.sp,
                            lineHeight = 18.sp
                        )
                        Button(
                            onClick = onEnableDemoPreview,
                            colors = ButtonDefaults.buttonColors(containerColor = BloodOledColors.NeonBlood),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("Открыть предпросмотр интерфейса", color = Color.White, fontWeight = FontWeight.Bold)
                        }
                    }

                    is AuthState.WaitPhoneNumber -> {
                        Text(
                            text = "Введите номер телефона",
                            color = BloodOledColors.TextPrimary,
                            fontSize = 19.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Мы отправим код подтверждения в Telegram или по SMS.",
                            color = BloodOledColors.TextSecondary,
                            fontSize = 13.sp
                        )
                        OutlinedTextField(
                            value = phone,
                            onValueChange = { phone = it },
                            label = { Text("Номер телефона") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                            singleLine = true,
                            colors = fieldColors,
                            modifier = Modifier.fillMaxWidth()
                        )
                        Button(
                            onClick = { onSubmitPhone(phone) },
                            colors = ButtonDefaults.buttonColors(containerColor = BloodOledColors.NeonBlood),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("Продолжить", color = Color.White, fontWeight = FontWeight.Bold)
                        }
                    }

                    is AuthState.WaitCode -> {
                        Text(
                            text = "Код подтверждения",
                            color = BloodOledColors.TextPrimary,
                            fontSize = 19.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Код отправлен на ${authState.phoneNumber}",
                            color = BloodOledColors.TextSecondary,
                            fontSize = 13.sp
                        )
                        OutlinedTextField(
                            value = code,
                            onValueChange = { code = it },
                            label = { Text("Код из Telegram / SMS") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            colors = fieldColors,
                            modifier = Modifier.fillMaxWidth()
                        )
                        Button(
                            onClick = { onSubmitCode(code) },
                            colors = ButtonDefaults.buttonColors(containerColor = BloodOledColors.NeonBlood),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("Подтвердить код", color = Color.White, fontWeight = FontWeight.Bold)
                        }
                    }

                    is AuthState.WaitPassword -> {
                        Text(
                            text = "Облачный пароль (2FA)",
                            color = BloodOledColors.TextPrimary,
                            fontSize = 19.sp,
                            fontWeight = FontWeight.Bold
                        )
                        if (authState.hint.isNotBlank()) {
                            Text("Подсказка: ${authState.hint}", color = BloodOledColors.TextSecondary, fontSize = 13.sp)
                        }
                        OutlinedTextField(
                            value = password,
                            onValueChange = { password = it },
                            label = { Text("Пароль") },
                            visualTransformation = PasswordVisualTransformation(),
                            singleLine = true,
                            colors = fieldColors,
                            modifier = Modifier.fillMaxWidth()
                        )
                        Button(
                            onClick = { onSubmitPassword(password) },
                            colors = ButtonDefaults.buttonColors(containerColor = BloodOledColors.NeonBlood),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("Войти", color = Color.White, fontWeight = FontWeight.Bold)
                        }
                    }

                    is AuthState.Ready -> {
                        Text(
                            text = "Вы авторизованы",
                            color = BloodOledColors.OnlineGreen,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "${currentUser?.firstName.orEmpty()} ${currentUser?.lastName.orEmpty()}\n${currentUser?.phoneNumber.orEmpty()}",
                            color = BloodOledColors.TextPrimary,
                            fontSize = 14.sp
                        )
                        OutlinedButton(
                            onClick = onLogOut,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("Выйти из аккаунта", color = BloodOledColors.NeonBlood)
                        }
                    }
                }

                if (!errorMessage.isNullOrBlank()) {
                    Text(
                        text = errorMessage,
                        color = BloodOledColors.NeonBlood,
                        fontSize = 12.sp
                    )
                }
            }
        }
    }
}
