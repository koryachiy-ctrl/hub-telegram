package com.dinakataeva.hubtelegram.ui.theme

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

object BloodOledColors {
    val PureOledBlack = Color(0xFF000000)
    val DeepBloodBlack = Color(0xFF090102)
    val CrimsonSurface = Color(0xFF160306)
    val CrimsonElevated = Color(0xFF22050A)
    val BloodRed = Color(0xFF8B0000)
    val DeepCrimson = Color(0xFFB71C1C)
    val VividCrimson = Color(0xFFD50000)
    val NeonBlood = Color(0xFFFF1744)
    val RoseAccent = Color(0xFFFF5277)
    val TextPrimary = Color(0xFFFFF5F6)
    val TextSecondary = Color(0xFFBFA1A6)
    val TextMuted = Color(0xFF7D5C62)
    val OnlineGreen = Color(0xFF00E676)
}

private val BloodOledColorScheme = darkColorScheme(
    primary = BloodOledColors.NeonBlood,
    onPrimary = Color.White,
    primaryContainer = BloodOledColors.BloodRed,
    onPrimaryContainer = BloodOledColors.TextPrimary,
    secondary = BloodOledColors.DeepCrimson,
    onSecondary = Color.White,
    background = BloodOledColors.PureOledBlack,
    onBackground = BloodOledColors.TextPrimary,
    surface = BloodOledColors.DeepBloodBlack,
    onSurface = BloodOledColors.TextPrimary,
    surfaceVariant = BloodOledColors.CrimsonSurface,
    onSurfaceVariant = BloodOledColors.TextSecondary,
    outline = BloodOledColors.DeepCrimson.copy(alpha = 0.45f)
)

@Composable
fun HubTelegramTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = BloodOledColorScheme,
        content = content
    )
}

fun Modifier.bloodGlassCard(
    alpha: Float = 0.45f,
    cornerRadius: Dp = 22.dp,
    glowIntensity: Float = 0.75f
): Modifier {
    val shape = RoundedCornerShape(cornerRadius)
    return this
        .clip(shape)
        .background(
            Brush.verticalGradient(
                colors = listOf(
                    BloodOledColors.CrimsonElevated.copy(alpha = (alpha + 0.08f).coerceAtMost(0.96f)),
                    BloodOledColors.PureOledBlack.copy(alpha = alpha)
                )
            )
        )
        .border(
            width = 1.dp,
            brush = Brush.linearGradient(
                colors = listOf(
                    BloodOledColors.NeonBlood.copy(alpha = 0.34f * glowIntensity),
                    BloodOledColors.BloodRed.copy(alpha = 0.14f * glowIntensity),
                    Color.White.copy(alpha = 0.06f)
                )
            ),
            shape = shape
        )
}
