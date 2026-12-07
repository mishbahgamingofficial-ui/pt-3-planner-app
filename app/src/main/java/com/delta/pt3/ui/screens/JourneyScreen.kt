package com.delta.pt3.ui.screens

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.delta.pt3.R
import com.delta.pt3.ui.JourneyData
import com.delta.pt3.ui.JourneyMilestone
import com.delta.pt3.ui.JourneyNodeState
import com.delta.pt3.ui.animateProgressValue
import com.delta.pt3.ui.pressScaleClick
import com.delta.pt3.ui.staggeredEntrance
import com.delta.pt3.ui.theme.LocalPT3Palette
import com.delta.pt3.ui.theme.PT3NearBlack
import com.delta.pt3.ui.theme.PT3White

/**
 * v1.6 — Journey Map ("Exam tak ka rasta").
 *
 * Vertical road from today through PT-3 (4–5 Dec 2026), Pre-Boards
 * (10–15 Dec 2026) to CBSE Boards (16 Feb – 9 Mar 2027). Every node is
 * driven by live state (see JourneyModel.kt) — never sample data.
 * The paper-plane drawable (ic_logo_plane_mark) is his avatar on the
 * road at the current node. Animations are transform/alpha ONLY
 * (gentle pulse on the current node, press-scale, staggered entrance)
 * — no blur, no particles, no shadow animation.
 */
@Composable
fun JourneyScreen(
    journey: JourneyData,
    onBackClick: () -> Unit,
    onMilestoneClick: (JourneyMilestone) -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalPT3Palette.current

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(palette.background)
            .testTag("journey_screen"),
        contentPadding = PaddingValues(
            start = 20.dp,
            end = 20.dp,
            top = 12.dp,
            bottom = 125.dp
        ),
        verticalArrangement = Arrangement.spacedBy(0.dp)
    ) {
        // Top bar: back circle + title
        item(key = "journey_top_bar") {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .staggeredEntrance(index = 0),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(CircleShape)
                        .background(palette.pillGrey)
                        .pressScaleClick(onClick = onBackClick)
                        .testTag("journey_back_btn"),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Back",
                        tint = palette.ink,
                        modifier = Modifier.size(22.dp)
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Teri Journey 🗺️",
                        style = MaterialTheme.typography.headlineMedium.copy(
                            fontSize = 24.sp,
                            fontWeight = FontWeight.ExtraBold
                        ),
                        color = palette.ink
                    )
                    Text(
                        text = "PT-3 → Pre-Board → Boards",
                        style = MaterialTheme.typography.bodyMedium,
                        color = palette.subtleText
                    )
                }
            }
            Spacer(modifier = Modifier.height(16.dp))
        }

        // Countdown chips: PT-3 / Pre-board / Boards (live days)
        item(key = "journey_countdowns") {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .staggeredEntrance(index = 1),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                JourneyCountdownChip(
                    label = "PT-3",
                    days = journey.pt3DaysLeft,
                    modifier = Modifier.weight(1f)
                )
                JourneyCountdownChip(
                    label = "Pre-Board",
                    days = journey.preboardDaysLeft,
                    modifier = Modifier.weight(1f)
                )
                JourneyCountdownChip(
                    label = "Boards",
                    days = journey.boardsDaysLeft,
                    modifier = Modifier.weight(1f)
                )
            }
            Spacer(modifier = Modifier.height(16.dp))
        }

        // Progress header: X/Y stops + animated bar + next stop
        item(key = "journey_progress_header") {
            val progress by animateProgressValue(journey.progressFraction)
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(24.dp))
                    .background(palette.cardGrey)
                    .border(1.dp, palette.borderGrey, RoundedCornerShape(24.dp))
                    .padding(18.dp)
                    .staggeredEntrance(index = 2)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "${journey.doneCount}/${journey.totalCount} stops complete",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                        color = palette.ink
                    )
                    Text(
                        text = "${(progress * 100).toInt()}%",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                        color = palette.primaryBlue
                    )
                }
                Spacer(modifier = Modifier.height(10.dp))
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(10.dp)
                        .clip(CircleShape)
                        .background(palette.borderGrey)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(progress)
                            .height(10.dp)
                            .clip(CircleShape)
                            .background(palette.primaryBlue)
                    )
                }
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "Agle stop: ${journey.nextTitle} ✈️",
                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                    color = palette.subtleText
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
        }

        // The road: one row per milestone
        itemsIndexed(
            items = journey.milestones,
            key = { _, m -> "journey_node_${m.id}" }
        ) { index, milestone ->
            val isPlaneNode = index == journey.currentIndex
            val isLast = index == journey.milestones.lastIndex
            JourneyNodeRow(
                milestone = milestone,
                isPlaneNode = isPlaneNode,
                isLast = isLast,
                onClick = { onMilestoneClick(milestone) },
                modifier = Modifier.staggeredEntrance(index = 3 + (index % 5))
            )
        }

        // Finish line
        item(key = "journey_finish") {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Spacer(modifier = Modifier.height(20.dp))
                Text(
                    text = "🏁 Boards ke baad — Score 95+ 🏆",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                    color = palette.primaryBlue
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "Ek stop ek baar me. Aaj ka stop poora karo, plane aage badhega.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = palette.subtleText
                )
            }
        }
    }
}

@Composable
private fun JourneyCountdownChip(
    label: String,
    days: Int,
    modifier: Modifier = Modifier
) {
    val palette = LocalPT3Palette.current
    val text = when {
        days > 1 -> "$days din"
        days == 1 -> "Kal!"
        days == 0 -> "Aaj!"
        else -> "Ho gaya ✓"
    }
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(18.dp))
            .background(palette.pillGrey)
            .padding(horizontal = 12.dp, vertical = 12.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
            color = palette.subtleText
        )
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = text,
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
            color = palette.ink
        )
    }
}

@Composable
private fun JourneyNodeRow(
    milestone: JourneyMilestone,
    isPlaneNode: Boolean,
    isLast: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalPT3Palette.current

    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(IntrinsicSize.Max),
        verticalAlignment = Alignment.Top
    ) {
        // Rail: node + dashed connector down to the next node.
        // IntrinsicSize.Max makes the row as tall as the card, so the
        // weighted line spans exactly node-bottom -> next node.
        Column(
            modifier = Modifier
                .width(56.dp)
                .fillMaxHeight(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            JourneyNodeDot(
                milestone = milestone,
                isPlaneNode = isPlaneNode
            )
            if (!isLast) {
                val lineColor = palette.borderGrey
                Canvas(
                    modifier = Modifier
                        .width(2.dp)
                        .weight(1f)
                        .padding(top = 4.dp, bottom = 4.dp)
                ) {
                    val pathEffect = PathEffect.dashPathEffect(floatArrayOf(8f, 8f), 0f)
                    drawLine(
                        color = lineColor,
                        start = androidx.compose.ui.geometry.Offset(size.width / 2f, 0f),
                        end = androidx.compose.ui.geometry.Offset(size.width / 2f, size.height),
                        strokeWidth = 2.dp.toPx(),
                        pathEffect = pathEffect
                    )
                }
            }
        }

        Spacer(modifier = Modifier.width(4.dp))

        // Node card
        JourneyNodeCard(
            milestone = milestone,
            isPlaneNode = isPlaneNode,
            onClick = onClick,
            modifier = Modifier
                .weight(1f)
                .padding(bottom = if (isLast) 0.dp else 14.dp)
        )
    }
}

@Composable
private fun JourneyNodeDot(
    milestone: JourneyMilestone,
    isPlaneNode: Boolean
) {
    val palette = LocalPT3Palette.current

    if (isPlaneNode) {
        // The paper plane IS his avatar on the road — gentle scale pulse only.
        val pulse = rememberInfiniteTransition(label = "planePulse")
        val scale by pulse.animateFloat(
            initialValue = 1f,
            targetValue = 1.12f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 900),
                repeatMode = RepeatMode.Reverse
            ),
            label = "planeScale"
        )
        val alpha by pulse.animateFloat(
            initialValue = 1f,
            targetValue = 0.85f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 900),
                repeatMode = RepeatMode.Reverse
            ),
            label = "planeAlpha"
        )
        Box(
            modifier = Modifier
                .size(56.dp)
                .graphicsLayer {
                    scaleX = scale
                    scaleY = scale
                    this.alpha = alpha
                    rotationZ = -8f
                }
                .testTag("journey_plane_marker"),
            contentAlignment = Alignment.Center
        ) {
            Image(
                painter = painterResource(id = R.drawable.ic_logo_plane_mark),
                contentDescription = "You are here — paper plane",
                contentScale = ContentScale.Fit,
                modifier = Modifier.fillMaxSize()
            )
        }
        return
    }

    when (milestone.state) {
        JourneyNodeState.DONE -> {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(CircleShape)
                    .background(palette.purpleAccent)
                    .border(2.dp, PT3White, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Check,
                    contentDescription = "Done",
                    tint = PT3White,
                    modifier = Modifier.size(22.dp)
                )
            }
        }
        JourneyNodeState.CURRENT -> {
            // Live goal: blue dot with a slow pulsing ring (scale + alpha only).
            val pulse = rememberInfiniteTransition(label = "nodePulse")
            val ringScale by pulse.animateFloat(
                initialValue = 1f,
                targetValue = 1.35f,
                animationSpec = infiniteRepeatable(
                    animation = tween(durationMillis = 1100),
                    repeatMode = RepeatMode.Restart
                ),
                label = "ringScale"
            )
            val ringAlpha by pulse.animateFloat(
                initialValue = 0.55f,
                targetValue = 0f,
                animationSpec = infiniteRepeatable(
                    animation = tween(durationMillis = 1100),
                    repeatMode = RepeatMode.Restart
                ),
                label = "ringAlpha"
            )
            Box(
                modifier = Modifier.size(44.dp),
                contentAlignment = Alignment.Center
            ) {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .graphicsLayer {
                            scaleX = ringScale
                            scaleY = ringScale
                            alpha = ringAlpha
                        }
                        .clip(CircleShape)
                        .border(2.dp, palette.primaryBlue, CircleShape)
                )
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(CircleShape)
                        .background(palette.primaryBlue)
                        .border(2.dp, PT3White, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Box(
                        modifier = Modifier
                            .size(12.dp)
                            .clip(CircleShape)
                            .background(PT3White)
                    )
                }
            }
        }
        JourneyNodeState.LOCKED -> {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(CircleShape)
                    .background(palette.cardGrey)
                    .border(1.5.dp, palette.borderGrey, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Lock,
                    contentDescription = "Locked",
                    tint = palette.mutedText,
                    modifier = Modifier.size(20.dp)
                )
            }
        }
    }
}

@Composable
private fun JourneyNodeCard(
    milestone: JourneyMilestone,
    isPlaneNode: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalPT3Palette.current
    val progress by animateProgressValue(milestone.progressFraction ?: 0f)

    val (pillText, pillBg, pillTextColor) = when (milestone.state) {
        JourneyNodeState.DONE -> Triple("Done ✓", palette.greenSoft, palette.greenSuccess)
        JourneyNodeState.CURRENT -> Triple(
            if (isPlaneNode) "Yahin ho ✈️" else "Chal raha hai",
            palette.blueSoft,
            palette.primaryBlue
        )
        JourneyNodeState.LOCKED -> Triple("Locked", palette.pillGrey, palette.mutedText)
    }

    Column(
        modifier = modifier
            .clip(RoundedCornerShape(20.dp))
            .background(
                if (isPlaneNode) palette.blueSoft
                else if (milestone.state == JourneyNodeState.DONE) palette.purpleTile
                else palette.cardGrey
            )
            .border(
                width = if (isPlaneNode) 2.dp else 1.dp,
                color = if (isPlaneNode) palette.primaryBlue else palette.borderGrey,
                shape = RoundedCornerShape(20.dp)
            )
            .pressScaleClick(onClick = onClick)
            .padding(16.dp)
            .testTag("journey_card_${milestone.id}")
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = milestone.title,
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                color = palette.ink,
                modifier = Modifier.weight(1f)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Box(
                modifier = Modifier
                    .clip(CircleShape)
                    .background(pillBg)
                    .padding(horizontal = 10.dp, vertical = 4.dp)
            ) {
                Text(
                    text = pillText,
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.ExtraBold),
                    color = pillTextColor
                )
            }
        }

        Spacer(modifier = Modifier.height(4.dp))

        Text(
            text = milestone.subtitle,
            style = MaterialTheme.typography.bodyMedium,
            color = palette.subtleText
        )

        Spacer(modifier = Modifier.height(6.dp))

        Text(
            text = milestone.dateLabel,
            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
            color = palette.primaryBlue
        )

        if (milestone.progressText != null && milestone.progressFraction != null) {
            Spacer(modifier = Modifier.height(10.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(8.dp)
                        .clip(CircleShape)
                        .background(palette.borderGrey)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(progress)
                            .height(8.dp)
                            .clip(CircleShape)
                            .background(
                                if (milestone.state == JourneyNodeState.DONE) palette.greenSuccess
                                else palette.primaryBlue
                            )
                    )
                }
                Spacer(modifier = Modifier.width(10.dp))
                Text(
                    text = milestone.progressText,
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.ExtraBold),
                    color = palette.ink
                )
            }
        }

        if (milestone.destination != com.delta.pt3.ui.JourneyDestination.NONE) {
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = "Tap karke kholo →",
                style = MaterialTheme.typography.labelMedium,
                color = palette.mutedText
            )
        }
    }
}
