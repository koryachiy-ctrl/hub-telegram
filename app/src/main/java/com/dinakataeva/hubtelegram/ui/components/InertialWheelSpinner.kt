package com.dinakataeva.hubtelegram.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ChatBubble
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.Login
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material.icons.rounded.SmartToy
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.dinakataeva.hubtelegram.ui.theme.BloodOledColors
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sign
import kotlin.math.sin

enum class HubDestination(
    val title: String,
    val shortTitle: String,
    val subtitle: String,
    val icon: ImageVector,
    val accentColor: Color
) {
    CHATS(
        title = "Чаты",
        shortTitle = "Чаты",
        subtitle = "Все диалоги, папки и каналы",
        icon = Icons.Rounded.ChatBubble,
        accentColor = Color(0xFFFF1744)
    ),
    BELOVED(
        title = "Чат с любимым",
        shortTitle = "Любимый",
        subtitle = "Быстрый вход в личный чат ❤️",
        icon = Icons.Rounded.Favorite,
        accentColor = Color(0xFFFF4081)
    ),
    BOTS(
        title = "Боты",
        shortTitle = "Боты",
        subtitle = "Умные боты и мини-приложения",
        icon = Icons.Rounded.SmartToy,
        accentColor = Color(0xFFD50000)
    ),
    PHONE_CHECK(
        title = "Проверка телефона",
        shortTitle = "Телефон",
        subtitle = "Номер, активные сеансы и DC-пинг",
        icon = Icons.Rounded.Security,
        accentColor = Color(0xFFB71C1C)
    ),
    ACCOUNT_LOGIN(
        title = "Вход в аккаунт",
        shortTitle = "Аккаунт",
        subtitle = "Авторизация и смена профиля",
        icon = Icons.Rounded.Login,
        accentColor = Color(0xFF8B0000)
    )
}

@Composable
fun InertialWheelSpinner(
    selectedDestination: HubDestination,
    glassOpacity: Float,
    glowIntensity: Float,
    onDestinationChanged: (HubDestination) -> Unit,
    onOpenSelected: (HubDestination) -> Unit,
    modifier: Modifier = Modifier
) {
    val destinations = HubDestination.entries
    val sectorCount = destinations.size
    val sectorSweep = 360f / sectorCount

    val haptic = LocalHapticFeedback.current
    val scope = rememberCoroutineScope()

    val rotationAnim = remember { Animatable(0f) }
    var isSpinning by remember { mutableStateOf(false) }
    var lastSectorIdx by remember { mutableIntStateOf(0) }

    // Вычисляем индекс сектора под верхним указателем (-90 градусов)
    fun sectorIndexForRotation(rotationDeg: Float): Int {
        val normalized = ((-rotationDeg % 360f) + 360f) % 360f
        val shifted = (normalized + sectorSweep / 2f) % 360f
        return (shifted / sectorSweep).toInt().coerceIn(0, sectorCount - 1)
    }

    LaunchedEffect(rotationAnim.value) {
        val idx = sectorIndexForRotation(rotationAnim.value)
        if (idx != lastSectorIdx) {
            lastSectorIdx = idx
            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
            onDestinationChanged(destinations[idx])
        }
    }

    // Плавное замедление (3–5 секунд) при сильном броске пальцем
    val inertialEaseOut = remember { CubicBezierEasing(0.08f, 0.88f, 0.18f, 1.0f) }

    Box(
        modifier = modifier.size(292.dp),
        contentAlignment = Alignment.Center
    ) {
        var centerOffset by remember { mutableStateOf(Offset.Zero) }
        var lastTouchAngle by remember { mutableFloatStateOf(0f) }
        var angularVelocityDegPerSec by remember { mutableFloatStateOf(0f) }
        var lastEventTimeNanos by remember { mutableStateOf(0L) }

        Canvas(
            modifier = Modifier
                .fillMaxSize()
                .pointerInput(Unit) {
                    detectDragGestures(
                        onDragStart = { startOffset ->
                            centerOffset = Offset(size.width / 2f, size.height / 2f)
                            val dx = startOffset.x - centerOffset.x
                            val dy = startOffset.y - centerOffset.y
                            lastTouchAngle = (atan2(dy, dx) * 180f / PI).toFloat()
                            angularVelocityDegPerSec = 0f
                            lastEventTimeNanos = System.nanoTime()
                            scope.launch {
                                rotationAnim.stop()
                                isSpinning = false
                            }
                        },
                        onDrag = { change, _ ->
                            change.consume()
                            val dx = change.position.x - centerOffset.x
                            val dy = change.position.y - centerOffset.y
                            val angle = (atan2(dy, dx) * 180f / PI).toFloat()
                            var delta = angle - lastTouchAngle
                            while (delta > 180f) delta -= 360f
                            while (delta < -180f) delta += 360f

                            val now = System.nanoTime()
                            val dtSec = ((now - lastEventTimeNanos) / 1_000_000_000f).coerceAtLeast(0.004f)
                            val instantVel = delta / dtSec
                            angularVelocityDegPerSec = angularVelocityDegPerSec * 0.55f + instantVel * 0.45f
                            lastTouchAngle = angle
                            lastEventTimeNanos = now

                            scope.launch {
                                rotationAnim.snapTo(rotationAnim.value + delta)
                            }
                        },
                        onDragEnd = {
                            scope.launch {
                                val speed = abs(angularVelocityDegPerSec)
                                val dir = if (angularVelocityDegPerSec == 0f) 1f else sign(angularVelocityDegPerSec)

                                val targetRaw = if (speed > 110f) {
                                    // Сильная крутка: несколько оборотов + плавная остановка за 3.2 - 5.0 секунд
                                    val normalizedStrength = ((speed - 110f) / 1400f).coerceIn(0f, 1f)
                                    val extraDegrees = 540f + normalizedStrength * 1440f
                                    rotationAnim.value + dir * extraDegrees
                                } else {
                                    rotationAnim.value
                                }

                                // Магнитная доводка к центру ближайшего сектора
                                val snapped = (targetRaw / sectorSweep).roundToInt() * sectorSweep
                                val durationMs = if (speed > 110f) {
                                    val strength = ((speed - 110f) / 1400f).coerceIn(0f, 1f)
                                    (3200 + (strength * 1800)).toInt().coerceIn(3000, 5000)
                                } else {
                                    420
                                }

                                isSpinning = true
                                rotationAnim.animateTo(
                                    targetValue = snapped,
                                    animationSpec = tween(
                                        durationMillis = durationMs,
                                        easing = inertialEaseOut
                                    )
                                )
                                isSpinning = false
                            }
                        }
                    )
                }
        ) {
            val radius = size.minDimension / 2f - 10.dp.toPx()
            val center = Offset(size.width / 2f, size.height / 2f)
            val topLeft = Offset(center.x - radius, center.y - radius)
            val arcSize = Size(radius * 2f, radius * 2f)

            // Внешнее кровавое свечение OLED
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        BloodOledColors.NeonBlood.copy(alpha = 0.25f * glowIntensity),
                        Color.Transparent
                    ),
                    center = center,
                    radius = radius + 16.dp.toPx()
                ),
                radius = radius + 16.dp.toPx(),
                center = center
            )

            // 5 стеклянных секторов крутилки
            destinations.forEachIndexed { index, dest ->
                val startAngle = -90f - sectorSweep / 2f + index * sectorSweep + rotationAnim.value
                val isCurrent = dest == selectedDestination

                drawArc(
                    brush = Brush.radialGradient(
                        colors = if (isCurrent) {
                            listOf(
                                dest.accentColor.copy(alpha = (glassOpacity + 0.35f).coerceAtMost(0.92f)),
                                BloodOledColors.BloodRed.copy(alpha = (glassOpacity + 0.15f).coerceAtMost(0.85f))
                            )
                        } else {
                            listOf(
                                BloodOledColors.CrimsonSurface.copy(alpha = glassOpacity),
                                BloodOledColors.PureOledBlack.copy(alpha = (glassOpacity + 0.25f).coerceAtMost(0.95f))
                            )
                        },
                        center = center,
                        radius = radius
                    ),
                    startAngle = startAngle + 1.8f,
                    sweepAngle = sectorSweep - 3.6f,
                    useCenter = true,
                    topLeft = topLeft,
                    size = arcSize
                )

                drawArc(
                    color = if (isCurrent) {
                        BloodOledColors.NeonBlood.copy(alpha = 0.85f)
                    } else {
                        BloodOledColors.DeepCrimson.copy(alpha = 0.28f)
                    },
                    startAngle = startAngle + 1.8f,
                    sweepAngle = sectorSweep - 3.6f,
                    useCenter = true,
                    topLeft = topLeft,
                    size = arcSize,
                    style = Stroke(width = if (isCurrent) 2.2.dp.toPx() else 1.dp.toPx())
                )
            }

            // Внешнее кольцо
            drawCircle(
                color = BloodOledColors.NeonBlood.copy(alpha = 0.35f * glowIntensity),
                radius = radius,
                center = center,
                style = Stroke(width = 1.5.dp.toPx())
            )

            // Верхний указатель (кровавый треугольник)
            val pointerPath = Path().apply {
                moveTo(center.x, center.y - radius + 14.dp.toPx())
                lineTo(center.x - 10.dp.toPx(), center.y - radius - 4.dp.toPx())
                lineTo(center.x + 10.dp.toPx(), center.y - radius - 4.dp.toPx())
                close()
            }
            drawPath(pointerPath, color = BloodOledColors.NeonBlood)
        }

        // Иконки по кругу поверх секторов
        val iconOrbitDp = 96.dp
        destinations.forEachIndexed { index, dest ->
            val angleDeg = -90.0 + index * sectorSweep + rotationAnim.value
            val angleRad = Math.toRadians(angleDeg)
            val offsetX = (cos(angleRad) * iconOrbitDp.value).dp
            val offsetY = (sin(angleRad) * iconOrbitDp.value).dp
            val isCurrent = dest == selectedDestination

            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier
                    .padding(0.dp)
                    .align(Alignment.Center)
                    .let { mod ->
                        // Используем layout-смещение через graphicsLayer-подобный offset
                        mod
                    }
            ) {}

            Box(
                modifier = Modifier
                    .align(Alignment.Center)
                    .size(56.dp)
                    .padding(0.dp)
            )

            // Размещаем иконку + подпись на орбите
            androidx.compose.foundation.layout.BoxWithConstraints(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                Box(
                    modifier = Modifier
                        .size(64.dp)
                        .align(Alignment.Center)
                        .padding(0.dp)
                        .let { m ->
                            androidx.compose.ui.layout.Layout(
                                content = {
                                    Column(
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        modifier = Modifier
                                            .clip(CircleShape)
                                            .clickable(enabled = !isSpinning) {
                                                if (isCurrent) {
                                                    onOpenSelected(dest)
                                                } else {
                                                    scope.launch {
                                                        val target = -index * sectorSweep
                                                        rotationAnim.animateTo(
                                                            targetValue = target,
                                                            animationSpec = tween(550, easing = inertialEaseOut)
                                                        )
                                                    }
                                                }
                                            }
                                            .padding(4.dp)
                                    ) {
                                        Icon(
                                            imageVector = dest.icon,
                                            contentDescription = dest.title,
                                            tint = if (isCurrent) Color.White else BloodOledColors.TextSecondary,
                                            modifier = Modifier.size(if (isCurrent) 24.dp else 20.dp)
                                        )
                                        Spacer(Modifier.height(2.dp))
                                        Text(
                                            text = dest.shortTitle,
                                            color = if (isCurrent) Color.White else BloodOledColors.TextSecondary,
                                            fontSize = 10.sp,
                                            fontWeight = if (isCurrent) FontWeight.Bold else FontWeight.Medium,
                                            textAlign = TextAlign.Center,
                                            maxLines = 1
                                        )
                                    }
                                }
                            ) { measurables, constraints ->
                                val placeable = measurables.first().measure(constraints)
                                layout(constraints.maxWidth, constraints.maxHeight) {
                                    val px = (cos(angleRad) * iconOrbitDp.toPx()).roundToInt()
                                    val py = (sin(angleRad) * iconOrbitDp.toPx()).roundToInt()
                                    placeable.placeRelative(
                                        x = (constraints.maxWidth - placeable.width) / 2 + px,
                                        y = (constraints.maxHeight - placeable.height) / 2 + py
                                    )
                                }
                            }
                        }
                )
            }
        }

        // Центральная стеклянная кнопка "ОТКРЫТЬ"
        Box(
            modifier = Modifier
                .size(86.dp)
                .clip(CircleShape)
                .background(
                    Brush.radialGradient(
                        colors = listOf(
                            BloodOledColors.DeepCrimson.copy(alpha = 0.92f),
                            BloodOledColors.PureOledBlack.copy(alpha = 0.96f)
                        )
                    )
                )
                .border(
                    width = 1.5.dp,
                    color = BloodOledColors.NeonBlood.copy(alpha = 0.8f),
                    shape = CircleShape
                )
                .clickable { onOpenSelected(selectedDestination) },
            contentAlignment = Alignment.Center
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Icon(
                    imageVector = selectedDestination.icon,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(22.dp)
                )
                Spacer(Modifier.height(2.dp))
                Text(
                    text = if (isSpinning) "КРУТИМ..." else "ВОЙТИ",
                    color = Color.White,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 0.8.sp
                )
            }
        }
    }
}
