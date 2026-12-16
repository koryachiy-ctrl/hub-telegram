package com.dinakataeva.hubtelegram.ui.components

import android.os.Build
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asComposeRenderEffect
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import coil.compose.AsyncImage
import com.dinakataeva.hubtelegram.ui.theme.BloodOledColors
import java.io.File

@Composable
fun WallpaperLayer(
    wallpaperPath: String?,
    dimAlpha: Float,
    blurEnabled: Boolean,
    bloodGlowIntensity: Float,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(BloodOledColors.PureOledBlack)
    ) {
        if (!wallpaperPath.isNullOrBlank()) {
            val cleanPath = wallpaperPath.substringBefore("?t=")
            val file = File(cleanPath)
            if (file.exists()) {
                val blurMod = if (blurEnabled && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                    Modifier.graphicsLayer {
                        renderEffect = android.graphics.RenderEffect.createBlurEffect(
                            22f,
                            22f,
                            android.graphics.Shader.TileMode.CLAMP
                        ).asComposeRenderEffect()
                    }
                } else {
                    Modifier
                }

                AsyncImage(
                    model = file,
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .fillMaxSize()
                        .then(blurMod)
                )

                // Затемнение и кроваво-чёрная OLED виньетка поверх пользовательских обоев
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(
                                    BloodOledColors.PureOledBlack.copy(alpha = (dimAlpha + 0.15f).coerceAtMost(0.95f)),
                                    BloodOledColors.DeepBloodBlack.copy(alpha = dimAlpha),
                                    BloodOledColors.PureOledBlack.copy(alpha = (dimAlpha + 0.22f).coerceAtMost(0.96f))
                                )
                            )
                        )
                )
            }
        } else {
            // Фирменный глубокий кроваво-чёрный OLED фон по умолчанию
            Canvas(modifier = Modifier.fillMaxSize()) {
                drawRect(color = BloodOledColors.PureOledBlack)
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            BloodOledColors.BloodRed.copy(alpha = 0.28f * bloodGlowIntensity),
                            Color.Transparent
                        ),
                        center = Offset(size.width * 0.2f, size.height * 0.18f),
                        radius = size.width * 0.85f
                    )
                )
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            BloodOledColors.NeonBlood.copy(alpha = 0.16f * bloodGlowIntensity),
                            Color.Transparent
                        ),
                        center = Offset(size.width * 0.85f, size.height * 0.82f),
                        radius = size.width * 0.75f
                    )
                )
            }
        }
    }
}
