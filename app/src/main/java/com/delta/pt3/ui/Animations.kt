package com.delta.pt3.ui

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.waitForUpOrCancellation
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.State
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/**
 * Hardware-friendly animations strictly using transform (translationY, scaleX, scaleY)
 * and alpha ONLY.
 * NO blur, NO particles, NO shadow animations (optimized for TECNO hardware).
 * Every animation is 150–300ms.
 */

/**
 * 1. Staggered card entrance: fade (0f -> 1f) + 26.dp vertical rise,
 *    45ms stagger steps, 260ms duration.
 */
fun Modifier.staggeredEntrance(
    index: Int,
    key: Any = Unit
): Modifier = composed {
    val density = LocalDensity.current
    val startOffsetPx = with(density) { 26.dp.toPx() }
    val alphaAnim = remember(key) { Animatable(0f) }
    val translationYAnim = remember(key) { Animatable(startOffsetPx) }

    LaunchedEffect(key) {
        val delayMs = (index.coerceAtMost(10)) * 45L
        if (delayMs > 0) delay(delayMs)
        launch {
            alphaAnim.animateTo(
                targetValue = 1f,
                animationSpec = tween(durationMillis = 260, easing = FastOutSlowInEasing)
            )
        }
        launch {
            translationYAnim.animateTo(
                targetValue = 0f,
                animationSpec = tween(durationMillis = 260, easing = FastOutSlowInEasing)
            )
        }
    }

    this.graphicsLayer {
        alpha = alphaAnim.value
        translationY = translationYAnim.value
    }
}

/**
 * 2. Press-scale 0.95f on cards, rows, and nav buttons (150ms transform only).
 */
fun Modifier.pressScaleClick(
    targetScale: Float = 0.95f,
    enabled: Boolean = true,
    onClick: () -> Unit
): Modifier = composed {
    var isPressed by remember { mutableStateOf(false) }
    val scale by animateFloatAsState(
        targetValue = if (isPressed) targetScale else 1f,
        animationSpec = tween(durationMillis = 150, easing = FastOutSlowInEasing),
        label = "pressScale"
    )
    val interactionSource = remember { MutableInteractionSource() }

    this
        .graphicsLayer {
            scaleX = scale
            scaleY = scale
        }
        .pointerInput(enabled) {
            if (!enabled) return@pointerInput
            awaitPointerEventScope {
                while (true) {
                    awaitFirstDown(requireUnconsumed = false)
                    isPressed = true
                    waitForUpOrCancellation()
                    isPressed = false
                }
            }
        }
        .clickable(
            interactionSource = interactionSource,
            indication = null,
            enabled = enabled,
            onClick = onClick
        )
}

/**
 * 3. Tick pop spring animation when checking/unchecking lectures, tasks, notes, or chapters.
 */
@Composable
fun rememberTickPopScale(checked: Boolean): Float {
    val scale = remember { Animatable(1f) }
    var initialized by remember { mutableStateOf(false) }

    LaunchedEffect(checked) {
        if (!initialized) {
            initialized = true
            return@LaunchedEffect
        }
        scale.animateTo(
            targetValue = if (checked) 1.24f else 0.88f,
            animationSpec = tween(durationMillis = 110, easing = FastOutSlowInEasing)
        )
        scale.animateTo(
            targetValue = 1f,
            animationSpec = spring(
                dampingRatio = Spring.DampingRatioMediumBouncy,
                stiffness = Spring.StiffnessMedium
            )
        )
    }
    return scale.value
}

/**
 * 4. Tab-switch & shared-element transition crossfade + 0.98f scale in 200ms (transform & alpha only).
 */
@Composable
fun <T> TabCrossfadeScale(
    targetState: T,
    modifier: Modifier = Modifier,
    content: @Composable (T) -> Unit
) {
    val alphaAnim = remember { Animatable(1f) }
    val scaleAnim = remember { Animatable(1f) }
    var displayedState by remember { mutableStateOf(targetState) }

    LaunchedEffect(targetState) {
        if (targetState != displayedState) {
            launch {
                alphaAnim.animateTo(0f, tween(75, easing = FastOutSlowInEasing))
            }
            scaleAnim.animateTo(0.98f, tween(75, easing = FastOutSlowInEasing))
            displayedState = targetState
            launch {
                alphaAnim.animateTo(1f, tween(125, easing = FastOutSlowInEasing))
            }
            scaleAnim.animateTo(1f, tween(125, easing = FastOutSlowInEasing))
        }
    }

    Box(
        modifier = modifier.graphicsLayer {
            alpha = alphaAnim.value
            scaleX = scaleAnim.value
            scaleY = scaleAnim.value
        }
    ) {
        content(displayedState)
    }
}

/**
 * 5. Level-up celebration scale & alpha pop animation (no particles, no blur).
 */
@Composable
fun rememberLevelUpScale(triggerKey: Int): Float {
    val scale = remember { Animatable(1f) }
    var lastLevel by remember { mutableStateOf(triggerKey) }

    LaunchedEffect(triggerKey) {
        if (triggerKey > lastLevel) {
            lastLevel = triggerKey
            scale.animateTo(1.16f, tween(140, easing = FastOutSlowInEasing))
            scale.animateTo(
                targetValue = 1f,
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioMediumBouncy,
                    stiffness = Spring.StiffnessMedium
                )
            )
        } else {
            lastLevel = triggerKey
        }
    }
    return scale.value
}

/**
 * 6. Toggle-pill color animation (180ms).
 */
@Composable
fun animatePillColor(targetColor: Color): State<Color> {
    return animateColorAsState(
        targetValue = targetColor,
        animationSpec = tween(durationMillis = 180, easing = FastOutSlowInEasing),
        label = "pillColor"
    )
}

/**
 * 7. Progress-bar and XP ring smooth float animation (260ms).
 */
@Composable
fun animateProgressValue(targetProgress: Float): State<Float> {
    return animateFloatAsState(
        targetValue = targetProgress.coerceIn(0f, 1f),
        animationSpec = tween(durationMillis = 260, easing = FastOutSlowInEasing),
        label = "progressAnimation"
    )
}
