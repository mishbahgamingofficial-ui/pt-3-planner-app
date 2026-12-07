package com.delta.pt3.ui.components

import android.media.AudioManager
import android.media.ToneGenerator
import android.view.HapticFeedbackConstants
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.CardGiftcard
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.WorkspacePremium
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.delta.pt3.ui.theme.LocalPT3Palette
import com.delta.pt3.ui.theme.PT3NearBlack
import com.delta.pt3.ui.theme.PT3White
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.cos
import kotlin.math.sin

enum class CelebrationKind {
    TASK_DONE,         // Confetti burst + floating "+10 XP" / "+15 XP" text rising and fading
    LECTURE_ADDED,     // XP burst animation (+10 XP)
    REVISION_ADDED,    // XP burst animation (+5 XP)
    CHAPTER_COMPLETE,  // Badge-unlock animation + 12-shape confetti + "Chapter Complete! +30 XP"
    DAILY_GOAL_MET,    // Full-screen non-blocking celebration with level-up / goal pop
    LEVEL_UP,          // Level-up celebration pop
    STREAK_MILESTONE,  // Flame animation + 7/14/30-day milestone celebration
    CHEST_OPENED       // Chest-opening animation with stars flying out (+25 Stars)
}

data class CelebrationEvent(
    val id: Long = System.currentTimeMillis(),
    val kind: CelebrationKind,
    val title: String,
    val subtitle: String,
    val xpText: String,
    val chapterId: Int? = null
)

/**
 * Lightweight, hardware-safe Celebration Overlay Host:
 * - Strictly transform (`translationX`, `translationY`, `scaleX`, `scaleY`, `rotationZ`) + `alpha` ONLY.
 * - Fixed small set of shapes (10 geometric confetti pills / 8 stars).
 * - ZERO blur, ZERO continuous particle loops, ZERO shadow animations.
 * - Completely non-blocking (tap-through enabled, auto-fades in 1.6s).
 */
@Composable
fun CelebrationOverlayHost(
    event: CelebrationEvent?,
    soundEnabled: Boolean,
    onFinished: () -> Unit,
    modifier: Modifier = Modifier
) {
    if (event == null) return

    val view = LocalView.current
    val density = LocalDensity.current
    val palette = LocalPT3Palette.current

    val burstProgress = remember(event.id) { Animatable(0f) }
    val bannerScale = remember(event.id) { Animatable(0.75f) }
    val bannerAlpha = remember(event.id) { Animatable(0f) }
    val floatY = remember(event.id) { Animatable(0f) }

    val maxFloatRisePx = with(density) { (-54).dp.toPx() }
    val maxBurstRadiusPx = with(density) { 125.dp.toPx() }

    LaunchedEffect(event.id) {
        // 1. Subtle Haptic Feedback on every win
        runCatching {
            val constant = when (event.kind) {
                CelebrationKind.CHAPTER_COMPLETE,
                CelebrationKind.DAILY_GOAL_MET,
                CelebrationKind.LEVEL_UP,
                CelebrationKind.STREAK_MILESTONE,
                CelebrationKind.CHEST_OPENED -> HapticFeedbackConstants.LONG_PRESS
                else -> HapticFeedbackConstants.KEYBOARD_TAP
            }
            view.performHapticFeedback(constant)
        }

        // 2. Optional Celebration Sound Chime (if enabled on Profile)
        if (soundEnabled) {
            runCatching {
                val toneGen = ToneGenerator(AudioManager.STREAM_NOTIFICATION, 65)
                val tone = when (event.kind) {
                    CelebrationKind.CHAPTER_COMPLETE,
                    CelebrationKind.DAILY_GOAL_MET,
                    CelebrationKind.LEVEL_UP,
                    CelebrationKind.CHEST_OPENED -> ToneGenerator.TONE_PROP_ACK
                    else -> ToneGenerator.TONE_PROP_BEEP
                }
                toneGen.startTone(tone, 140)
            }
        }

        // 3. Run lightweight transform + alpha animations (total ~1.6s, never blocks UI)
        launch {
            bannerAlpha.animateTo(1f, tween(160, easing = FastOutSlowInEasing))
        }
        launch {
            bannerScale.animateTo(
                targetValue = 1f,
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioMediumBouncy,
                    stiffness = Spring.StiffnessMedium
                )
            )
        }
        launch {
            burstProgress.animateTo(
                targetValue = 1f,
                animationSpec = tween(durationMillis = 820, easing = FastOutSlowInEasing)
            )
        }
        launch {
            floatY.animateTo(
                targetValue = maxFloatRisePx,
                animationSpec = tween(durationMillis = 950, easing = FastOutSlowInEasing)
            )
        }

        delay(1350L)
        bannerAlpha.animateTo(0f, tween(240, easing = FastOutSlowInEasing))
        onFinished()
    }

    val shapeColors = remember {
        listOf(
            Color(0xFF2563EB),
            Color(0xFFD8B4FE),
            Color(0xFFFDE68A),
            Color(0xFF16A34A),
            Color(0xFFEA580C),
            Color(0xFF7C3AED)
        )
    }

    // Non-blocking overlay (does NOT consume pointer input so user can keep tapping immediately)
    Box(
        modifier = modifier
            .fillMaxSize()
            .windowInsetsPadding(WindowInsets.statusBars)
            .padding(top = 18.dp, start = 20.dp, end = 20.dp)
            .testTag("celebration_overlay_host"),
        contentAlignment = Alignment.TopCenter
    ) {
        // Fixed 10-shape radial confetti / star burst (Transform & Alpha ONLY)
        val shapeCount = if (event.kind == CelebrationKind.CHEST_OPENED) 8 else 10
        for (i in 0 until shapeCount) {
            val angleRad = (i * (360.0 / shapeCount) - 90.0) * (Math.PI / 180.0)
            val distanceFactor = if (i % 2 == 0) 1f else 0.72f
            val tx = (cos(angleRad) * maxBurstRadiusPx * distanceFactor * burstProgress.value).toFloat()
            val ty = (sin(angleRad) * (maxBurstRadiusPx * 0.65f) * distanceFactor * burstProgress.value).toFloat()
            val shapeAlpha = ((1f - burstProgress.value) * 1.15f).coerceIn(0f, 1f) * bannerAlpha.value
            val shapeScale = (1.15f - 0.55f * burstProgress.value).coerceAtLeast(0.3f)
            val shapeRotation = (i * 35f) + (burstProgress.value * 110f)
            val tint = shapeColors[i % shapeColors.size]

            if (event.kind == CelebrationKind.CHEST_OPENED || event.kind == CelebrationKind.DAILY_GOAL_MET) {
                Icon(
                    imageVector = Icons.Default.Star,
                    contentDescription = null,
                    tint = Color(0xFFFACC15),
                    modifier = Modifier
                        .padding(top = 28.dp)
                        .size(20.dp)
                        .graphicsLayer {
                            translationX = tx
                            translationY = ty
                            scaleX = shapeScale
                            scaleY = shapeScale
                            rotationZ = shapeRotation
                            alpha = shapeAlpha
                        }
                )
            } else {
                Box(
                    modifier = Modifier
                        .padding(top = 28.dp)
                        .width(12.dp)
                        .height(6.dp)
                        .graphicsLayer {
                            translationX = tx
                            translationY = ty
                            scaleX = shapeScale
                            scaleY = shapeScale
                            rotationZ = shapeRotation
                            alpha = shapeAlpha
                        }
                        .clip(CircleShape)
                        .background(tint)
                )
            }
        }

        // Rising Floating "+10 XP" / "+30 XP" / "+25 Stars" Pill
        Box(
            modifier = Modifier
                .padding(top = 62.dp)
                .graphicsLayer {
                    translationY = floatY.value
                    alpha = ((1f - (burstProgress.value * 0.7f)).coerceIn(0f, 1f)) * bannerAlpha.value
                    scaleX = bannerScale.value
                    scaleY = bannerScale.value
                }
                .clip(CircleShape)
                .background(
                    when (event.kind) {
                        CelebrationKind.CHEST_OPENED -> Color(0xFFFDE68A)
                        CelebrationKind.STREAK_MILESTONE -> Color(0xFFEA580C)
                        else -> palette.primaryBlue
                    }
                )
                .padding(horizontal = 16.dp, vertical = 6.dp)
        ) {
            Text(
                text = event.xpText,
                style = MaterialTheme.typography.titleMedium.copy(
                    fontWeight = FontWeight.ExtraBold,
                    color = if (event.kind == CelebrationKind.CHEST_OPENED) PT3NearBlack else PT3White
                )
            )
        }

        // Top Non-Blocking Celebration Card Banner
        val bannerBg = when (event.kind) {
            CelebrationKind.CHAPTER_COMPLETE -> palette.purpleCard
            CelebrationKind.DAILY_GOAL_MET, CelebrationKind.LEVEL_UP -> palette.primaryBlue
            CelebrationKind.STREAK_MILESTONE -> Color(0xFFEA580C)
            CelebrationKind.CHEST_OPENED -> Color(0xFFFDE68A)
            else -> PT3NearBlack
        }
        val bannerTextCol = when (event.kind) {
            CelebrationKind.CHAPTER_COMPLETE -> if (palette.isDark) PT3White else PT3NearBlack
            CelebrationKind.CHEST_OPENED -> PT3NearBlack
            else -> PT3White
        }
        val badgeIcon = when (event.kind) {
            CelebrationKind.TASK_DONE -> Icons.Default.Check
            CelebrationKind.LECTURE_ADDED, CelebrationKind.REVISION_ADDED -> Icons.Default.Bolt
            CelebrationKind.CHAPTER_COMPLETE -> Icons.Default.WorkspacePremium
            CelebrationKind.DAILY_GOAL_MET, CelebrationKind.LEVEL_UP -> Icons.Default.EmojiEvents
            CelebrationKind.STREAK_MILESTONE -> Icons.Default.LocalFireDepartment
            CelebrationKind.CHEST_OPENED -> Icons.Default.CardGiftcard
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .graphicsLayer {
                    alpha = bannerAlpha.value
                    scaleX = bannerScale.value
                    scaleY = bannerScale.value
                }
                .clip(RoundedCornerShape(24.dp))
                .background(bannerBg)
                .border(
                    width = 1.5.dp,
                    color = PT3NearBlack.copy(alpha = 0.2f),
                    shape = RoundedCornerShape(24.dp)
                )
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.weight(1f)
            ) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(PT3NearBlack),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = badgeIcon,
                        contentDescription = event.title,
                        tint = Color(0xFFFDE68A),
                        modifier = Modifier.size(22.dp)
                    )
                }
                Column {
                    Text(
                        text = event.title,
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontSize = 15.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = bannerTextCol
                        )
                    )
                    Text(
                        text = event.subtitle,
                        style = MaterialTheme.typography.labelMedium.copy(
                            color = bannerTextCol.copy(alpha = 0.85f),
                            fontWeight = FontWeight.SemiBold
                        )
                    )
                }
            }

            Spacer(modifier = Modifier.width(8.dp))

            Box(
                modifier = Modifier
                    .clip(CircleShape)
                    .background(PT3NearBlack)
                    .padding(horizontal = 12.dp, vertical = 6.dp)
            ) {
                Text(
                    text = event.xpText,
                    style = MaterialTheme.typography.labelLarge.copy(
                        color = Color(0xFFFDE68A),
                        fontWeight = FontWeight.ExtraBold
                    )
                )
            }
        }
    }
}
