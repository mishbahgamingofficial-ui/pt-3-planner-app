package com.delta.pt3.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Undo
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Autorenew
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.OpenInFull
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.Science
import androidx.compose.material.icons.filled.Translate
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.delta.pt3.data.ChapterFilterStatus
import com.delta.pt3.data.ServerChapter
import com.delta.pt3.data.SubjectGroup
import com.delta.pt3.ui.TabCrossfadeScale
import com.delta.pt3.ui.animatePillColor
import com.delta.pt3.ui.animateProgressValue
import com.delta.pt3.ui.pressScaleClick
import com.delta.pt3.ui.rememberTickPopScale
import com.delta.pt3.ui.staggeredEntrance
import com.delta.pt3.ui.theme.LocalPT3Palette
import com.delta.pt3.ui.theme.PT3NearBlack
import com.delta.pt3.ui.theme.PT3White

import androidx.compose.animation.core.Animatable
import androidx.compose.runtime.LaunchedEffect
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.launch

@Composable
fun SyllabusScreen(
    chapters: List<ServerChapter>,
    searchQuery: String,
    selectedFilter: ChapterFilterStatus,
    selectedSubjectFilter: SubjectGroup?,
    focusedChapterId: Int?,
    lastBurstChapterId: Int? = null,
    lastBurstText: String = "+10 XP ⚡",
    onSearchQueryChange: (String) -> Unit,
    onSelectFilter: (ChapterFilterStatus) -> Unit,
    onSelectSubjectFilter: (SubjectGroup?) -> Unit,
    onFocusChapter: (Int?) -> Unit,
    onAddLecture: (Int) -> Unit,
    onAddRevision: (Int) -> Unit,
    onMarkDone: (Int) -> Unit,
    onUndoChapter: (Int) -> Unit,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalPT3Palette.current
    var expandedChapterId by remember { mutableStateOf<Int?>(null) }

    // Enforce PT-3 ONLY (chapters 1..22)
    val pt3Only = remember(chapters) {
        chapters.filter { it.id in 1..22 }.sortedBy { it.id }
    }

    val filteredChapters = remember(pt3Only, searchQuery, selectedFilter, selectedSubjectFilter) {
        pt3Only.filter { chapter ->
            val matchesStatus = when (selectedFilter) {
                ChapterFilterStatus.ALL -> true
                else -> chapter.filterStatus == selectedFilter
            }
            val matchesSubject = selectedSubjectFilter == null || chapter.subjectGroup == selectedSubjectFilter
            val matchesSearch = searchQuery.isBlank() ||
                chapter.canonicalTitle.contains(searchQuery, ignoreCase = true) ||
                chapter.subjectLabel.contains(searchQuery, ignoreCase = true) ||
                chapter.detailTag.contains(searchQuery, ignoreCase = true) ||
                chapter.id.toString() == searchQuery.trim()
            matchesStatus && matchesSubject && matchesSearch
        }
    }

    val chapterPairs = remember(filteredChapters) {
        filteredChapters.chunked(2)
    }

    val focusedChapter = remember(pt3Only, focusedChapterId) {
        pt3Only.find { it.id == focusedChapterId }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(palette.background)
            .testTag("syllabus_screen")
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 20.dp)
        ) {
            Spacer(modifier = Modifier.height(12.dp))

            // 1. Top Bar: Back Circle + Centered "Syllabus" Title (matching reference screen 2 "Photos")
            ScreenTopHeader(
                title = "Syllabus",
                trailingBadgeText = "${pt3Only.count { it.done }}/22 Done",
                onBackClick = onBackClick,
                modifier = Modifier.staggeredEntrance(index = 0)
            )

            Spacer(modifier = Modifier.height(14.dp))

            // 2. Pill Search Bar
            HomePillSearchBar(
                query = searchQuery,
                onQueryChange = onSearchQueryChange,
                placeholder = "Search 22 PT-3 chapters...",
                modifier = Modifier.staggeredEntrance(index = 1)
            )

            Spacer(modifier = Modifier.height(12.dp))

            // 3. Subject Filter Chips (All 22, Maths, Science, SST, Languages)
            LazyRow(
                modifier = Modifier
                    .fillMaxWidth()
                    .staggeredEntrance(index = 2),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                item {
                    val isAll = selectedSubjectFilter == null
                    val bg by animatePillColor(if (isAll) palette.primaryBlue else palette.pillGrey)
                    val fg by animatePillColor(if (isAll) PT3White else palette.ink)
                    Box(
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(bg)
                            .pressScaleClick { onSelectSubjectFilter(null) }
                            .padding(horizontal = 14.dp, vertical = 7.dp)
                            .testTag("subject_chip_ALL")
                    ) {
                        Text(
                            text = "All Subjects (22)",
                            style = MaterialTheme.typography.labelLarge.copy(
                                color = fg,
                                fontWeight = FontWeight.ExtraBold
                            )
                        )
                    }
                }
                items(SubjectGroup.entries) { group ->
                    val isSelected = selectedSubjectFilter == group
                    val count = pt3Only.count { it.subjectGroup == group }
                    val bg by animatePillColor(if (isSelected) palette.primaryBlue else palette.pillGrey)
                    val fg by animatePillColor(if (isSelected) PT3White else palette.ink)
                    Box(
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(bg)
                            .pressScaleClick {
                                onSelectSubjectFilter(if (isSelected) null else group)
                            }
                            .padding(horizontal = 14.dp, vertical = 7.dp)
                            .testTag("subject_chip_${group.name}")
                    ) {
                        Text(
                            text = "${group.displayName} ($count)",
                            style = MaterialTheme.typography.labelLarge.copy(
                                color = fg,
                                fontWeight = FontWeight.ExtraBold
                            )
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // 4. Status Toggle Pills: All / Done / Doing / To Do
            SyllabusFilterPillsRow(
                selectedFilter = selectedFilter,
                onSelectFilter = onSelectFilter,
                modifier = Modifier.staggeredEntrance(index = 3)
            )

            Spacer(modifier = Modifier.height(14.dp))

            // 5. 2-Column Grid of Chapter Cards (IDs 1–22) with Inline Expansion + Shared Detail Trigger
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .testTag("syllabus_grid_list"),
                contentPadding = PaddingValues(bottom = 125.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                itemsIndexed(
                    items = chapterPairs,
                    key = { _, pair -> "pair_${pair.first().id}" }
                ) { rowIndex, pair ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .staggeredEntrance(index = 4 + (rowIndex % 6)),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalAlignment = Alignment.Top
                    ) {
                        pair.forEach { chapter ->
                            val isExpanded = expandedChapterId == chapter.id
                            SyllabusChapterGridCard(
                                chapter = chapter,
                                isExpanded = isExpanded,
                                isBurstActive = lastBurstChapterId == chapter.id,
                                burstText = lastBurstText,
                                onCardClick = {
                                    expandedChapterId = if (isExpanded) null else chapter.id
                                },
                                onOpenDetailClick = {
                                    onFocusChapter(chapter.id)
                                },
                                onAddLecture = { onAddLecture(chapter.id) },
                                onAddRevision = { onAddRevision(chapter.id) },
                                onMarkDone = { onMarkDone(chapter.id) },
                                onUndo = { onUndoChapter(chapter.id) },
                                modifier = Modifier.weight(1f)
                            )
                        }
                        if (pair.size == 1) {
                            Spacer(modifier = Modifier.weight(1f))
                        }
                    }
                }
            }
        }

        // Shared-Element Style Chapter Detail Overlay (Transform Scale + Alpha 200ms)
        TabCrossfadeScale(targetState = focusedChapter) { detailChapter ->
            if (detailChapter != null) {
                SharedChapterDetailModal(
                    chapter = detailChapter,
                    onAddLecture = { onAddLecture(detailChapter.id) },
                    onAddRevision = { onAddRevision(detailChapter.id) },
                    onMarkDone = { onMarkDone(detailChapter.id) },
                    onUndo = { onUndoChapter(detailChapter.id) },
                    onDismiss = { onFocusChapter(null) }
                )
            }
        }
    }
}

@Composable
fun ScreenTopHeader(
    title: String,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier,
    trailingBadgeText: String? = null
) {
    val palette = LocalPT3Palette.current

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(48.dp)
    ) {
        Box(
            modifier = Modifier
                .align(Alignment.CenterStart)
                .size(48.dp)
                .clip(CircleShape)
                .background(palette.pillGrey)
                .pressScaleClick(onClick = onBackClick)
                .testTag("header_back_button"),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                contentDescription = "Back",
                tint = palette.ink,
                modifier = Modifier.size(20.dp)
            )
        }

        Text(
            text = title,
            style = MaterialTheme.typography.headlineMedium.copy(
                fontSize = 20.sp,
                fontWeight = FontWeight.ExtraBold
            ),
            color = palette.ink,
            modifier = Modifier.align(Alignment.Center)
        )

        if (trailingBadgeText != null) {
            Box(
                modifier = Modifier
                    .align(Alignment.CenterEnd)
                    .clip(CircleShape)
                    .background(palette.pillGrey)
                    .padding(horizontal = 12.dp, vertical = 6.dp)
            ) {
                Text(
                    text = trailingBadgeText,
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.ExtraBold),
                    color = palette.ink
                )
            }
        }
    }
}

@Composable
private fun SyllabusFilterPillsRow(
    selectedFilter: ChapterFilterStatus,
    onSelectFilter: (ChapterFilterStatus) -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalPT3Palette.current
    val filters = listOf(
        ChapterFilterStatus.ALL,
        ChapterFilterStatus.DONE,
        ChapterFilterStatus.DOING,
        ChapterFilterStatus.TODO
    )

    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(CircleShape)
            .background(palette.pillGrey)
            .padding(4.dp),
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        filters.forEach { status ->
            val isSelected = selectedFilter == status
            val pillBg by animatePillColor(
                targetColor = if (isSelected) palette.ink else Color.Transparent
            )
            val pillText by animatePillColor(
                targetColor = if (isSelected) palette.background else palette.ink
            )

            Box(
                modifier = Modifier
                    .weight(1f)
                    .height(40.dp)
                    .clip(CircleShape)
                    .background(pillBg)
                    .pressScaleClick { onSelectFilter(status) }
                    .testTag("filter_pill_${status.name}"),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = status.label,
                    style = MaterialTheme.typography.labelLarge.copy(
                        color = pillText,
                        fontWeight = if (isSelected) FontWeight.ExtraBold else FontWeight.SemiBold
                    )
                )
            }
        }
    }
}

@Composable
private fun SyllabusChapterGridCard(
    chapter: ServerChapter,
    isExpanded: Boolean,
    isBurstActive: Boolean,
    burstText: String,
    onCardClick: () -> Unit,
    onOpenDetailClick: () -> Unit,
    onAddLecture: () -> Unit,
    onAddRevision: () -> Unit,
    onMarkDone: () -> Unit,
    onUndo: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalPT3Palette.current
    val tickPopScale = rememberTickPopScale(checked = chapter.done)
    val burstProgress = remember { Animatable(0f) }

    LaunchedEffect(isBurstActive, chapter.lecturesDone, chapter.revisionCount, chapter.done) {
        if (isBurstActive) {
            burstProgress.snapTo(0f)
            burstProgress.animateTo(
                targetValue = 1f,
                animationSpec = tween(durationMillis = 850, easing = FastOutSlowInEasing)
            )
        }
    }

    val tileTint = when (chapter.subjectGroup) {
        SubjectGroup.SST -> palette.purpleTile
        SubjectGroup.SCIENCE -> palette.blueSoft
        SubjectGroup.MATHS -> palette.yellowTile
        SubjectGroup.LANGUAGES -> palette.cardGrey
    }

    val subjectIcon = when (chapter.subjectGroup) {
        SubjectGroup.SST -> Icons.Default.Public
        SubjectGroup.SCIENCE -> Icons.Default.Science
        SubjectGroup.MATHS -> Icons.Default.Calculate
        SubjectGroup.LANGUAGES -> Icons.Default.Translate
    }

    Column(
        modifier = modifier
            .clip(RoundedCornerShape(22.dp))
            .background(palette.background)
            .border(
                width = if (isExpanded) 2.dp else 1.dp,
                color = if (isExpanded) palette.ink else palette.borderGrey,
                shape = RoundedCornerShape(22.dp)
            )
            .pressScaleClick(onClick = onCardClick)
            .padding(10.dp)
            .testTag("chapter_card_${chapter.id}")
    ) {
        // Top Visual Tile with Count Badge Top-Right (matching reference screen 2 "Photos" tiles)
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(104.dp)
                .clip(RoundedCornerShape(16.dp))
                .background(tileTint)
                .padding(10.dp)
        ) {
            // Chapter ID Tag top-left
            Box(
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .clip(CircleShape)
                    .background(PT3White.copy(alpha = 0.9f))
                    .padding(horizontal = 8.dp, vertical = 3.dp)
            ) {
                Text(
                    text = "#${chapter.id}",
                    style = MaterialTheme.typography.labelMedium.copy(
                        fontWeight = FontWeight.ExtraBold,
                        color = PT3NearBlack
                    )
                )
            }

            // Count Badge Top-Right with spring tick-pop
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .graphicsLayer {
                        scaleX = tickPopScale
                        scaleY = tickPopScale
                    }
                    .clip(CircleShape)
                    .background(PT3NearBlack)
                    .padding(horizontal = 10.dp, vertical = 4.dp)
            ) {
                Text(
                    text = "${chapter.totalBadgeCount}",
                    style = MaterialTheme.typography.labelMedium.copy(
                        color = PT3White,
                        fontWeight = FontWeight.ExtraBold
                    )
                )
            }

            // v1.5 XP Burst Animation on the chapter card (+1 Lecture / +Rev / Chapter Done)
            if (isBurstActive && burstProgress.value < 0.99f) {
                val p = burstProgress.value
                val burstAlpha = when {
                    p < 0.18f -> (p / 0.18f).coerceIn(0f, 1f)
                    p < 0.72f -> 1f
                    else -> ((1f - p) / 0.28f).coerceIn(0f, 1f)
                }
                val burstScale = if (p < 0.25f) 0.75f + (p / 0.25f) * 0.35f else 1.1f - (p - 0.25f) * 0.12f
                Box(
                    modifier = Modifier
                        .align(Alignment.Center)
                        .graphicsLayer {
                            translationY = -26f * p
                            scaleX = burstScale
                            scaleY = burstScale
                            alpha = burstAlpha
                        }
                        .clip(CircleShape)
                        .background(palette.primaryBlue)
                        .border(1.5.dp, PT3White, CircleShape)
                        .padding(horizontal = 10.dp, vertical = 4.dp)
                        .testTag("chapter_xp_burst_${chapter.id}")
                ) {
                    Text(
                        text = burstText,
                        style = MaterialTheme.typography.labelMedium.copy(
                            color = PT3White,
                            fontWeight = FontWeight.ExtraBold
                        )
                    )
                }
            }

            // Bottom-Left Subject Icon + Shared Detail Focus Trigger
            Row(
                modifier = Modifier.align(Alignment.BottomStart),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(32.dp)
                        .clip(CircleShape)
                        .background(PT3White),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = subjectIcon,
                        contentDescription = chapter.subjectLabel,
                        tint = PT3NearBlack,
                        modifier = Modifier.size(17.dp)
                    )
                }

                Box(
                    modifier = Modifier
                        .size(28.dp)
                        .clip(CircleShape)
                        .background(PT3White.copy(alpha = 0.85f))
                        .pressScaleClick(onClick = onOpenDetailClick)
                        .testTag("chapter_focus_btn_${chapter.id}"),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.OpenInFull,
                        contentDescription = "Expand Detail",
                        tint = PT3NearBlack,
                        modifier = Modifier.size(13.dp)
                    )
                }
            }

            // Status Pill Bottom-Right
            val statusBg = when (chapter.filterStatus) {
                ChapterFilterStatus.DONE -> Color(0xFFDCFCE7)
                ChapterFilterStatus.DOING -> Color(0xFFFDE68A)
                else -> PT3White
            }
            val statusText = when (chapter.filterStatus) {
                ChapterFilterStatus.DONE -> Color(0xFF16A34A)
                else -> PT3NearBlack
            }
            Box(
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .clip(CircleShape)
                    .background(statusBg)
                    .padding(horizontal = 9.dp, vertical = 3.dp)
            ) {
                Text(
                    text = chapter.filterStatus.label,
                    style = MaterialTheme.typography.labelMedium.copy(
                        fontWeight = FontWeight.ExtraBold,
                        color = statusText
                    )
                )
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Chapter Title + Subject Below
        Text(
            text = chapter.canonicalTitle,
            style = MaterialTheme.typography.titleMedium.copy(
                fontSize = 14.sp,
                lineHeight = 18.sp,
                fontWeight = FontWeight.ExtraBold
            ),
            color = palette.ink,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.padding(horizontal = 4.dp)
        )

        Spacer(modifier = Modifier.height(3.dp))

        Text(
            text = "${chapter.subjectLabel} • ${chapter.detailTag}",
            style = MaterialTheme.typography.labelMedium,
            color = palette.subtleText,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.padding(horizontal = 4.dp)
        )

        Spacer(modifier = Modifier.height(4.dp))

        Text(
            text = "${chapter.lecturesDone}/${chapter.lectures} Lec • ${chapter.revisionCount} Rev",
            style = MaterialTheme.typography.labelMedium.copy(
                color = palette.primaryBlue,
                fontWeight = FontWeight.Bold
            ),
            modifier = Modifier.padding(horizontal = 4.dp)
        )

        // Inline Expansion with +1 Lecture (+10 XP) / +Rev (+5 XP) / Done (+30 XP) / Undo Buttons
        AnimatedVisibility(
            visible = isExpanded,
            enter = expandVertically(tween(220, easing = FastOutSlowInEasing)) +
                fadeIn(tween(180, easing = FastOutSlowInEasing)),
            exit = shrinkVertically(tween(200, easing = FastOutSlowInEasing)) +
                fadeOut(tween(150, easing = FastOutSlowInEasing))
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 10.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    InlineActionButton(
                        label = "+1 Lecture",
                        bgColor = palette.primaryBlue,
                        textColor = PT3White,
                        icon = Icons.Default.Add,
                        onClick = onAddLecture,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("btn_add_lecture_${chapter.id}")
                    )
                    InlineActionButton(
                        label = "+Rev",
                        bgColor = palette.purpleCard,
                        textColor = if (palette.isDark) PT3White else PT3NearBlack,
                        icon = Icons.Default.Autorenew,
                        onClick = onAddRevision,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("btn_add_rev_${chapter.id}")
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    InlineActionButton(
                        label = "Done",
                        bgColor = palette.ink,
                        textColor = palette.background,
                        icon = Icons.Default.Check,
                        onClick = onMarkDone,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("btn_done_${chapter.id}")
                    )
                    InlineActionButton(
                        label = "Undo",
                        bgColor = palette.pillGrey,
                        textColor = palette.ink,
                        icon = Icons.AutoMirrored.Filled.Undo,
                        onClick = onUndo,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("btn_undo_${chapter.id}")
                    )
                }
            }
        }
    }
}

@Composable
private fun SharedChapterDetailModal(
    chapter: ServerChapter,
    onAddLecture: () -> Unit,
    onAddRevision: () -> Unit,
    onMarkDone: () -> Unit,
    onUndo: () -> Unit,
    onDismiss: () -> Unit
) {
    val palette = LocalPT3Palette.current
    val lectureProgress by animateProgressValue(
        chapter.lecturesDone.toFloat() / chapter.lectures.coerceAtLeast(1).toFloat()
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(PT3NearBlack.copy(alpha = 0.55f))
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onDismiss
            )
            .padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(28.dp))
                .background(palette.background)
                .border(1.5.dp, palette.borderGrey, RoundedCornerShape(28.dp))
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = {}
                )
                .padding(22.dp)
                .testTag("shared_chapter_detail_modal")
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(palette.purpleCard)
                        .padding(horizontal = 12.dp, vertical = 5.dp)
                ) {
                    Text(
                        text = "PT-3 Chapter #${chapter.id}",
                        style = MaterialTheme.typography.labelLarge.copy(
                            color = if (palette.isDark) PT3White else PT3NearBlack,
                            fontWeight = FontWeight.ExtraBold
                        )
                    )
                }

                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(CircleShape)
                        .background(palette.pillGrey)
                        .pressScaleClick(onClick = onDismiss),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = "Close Detail",
                        tint = palette.ink,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            Text(
                text = chapter.canonicalTitle,
                style = MaterialTheme.typography.headlineMedium.copy(
                    fontSize = 22.sp,
                    fontWeight = FontWeight.ExtraBold
                ),
                color = palette.ink
            )

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text = "${chapter.subjectLabel} • ${chapter.detailTag}",
                style = MaterialTheme.typography.bodyLarge,
                color = palette.subtleText
            )

            Spacer(modifier = Modifier.height(18.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "Lectures: ${chapter.lecturesDone} / ${chapter.lectures}",
                    style = MaterialTheme.typography.labelLarge,
                    color = palette.ink
                )
                Text(
                    text = "Revisions: ${chapter.revisionCount}",
                    style = MaterialTheme.typography.labelLarge.copy(color = palette.primaryBlue)
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(10.dp)
                    .clip(CircleShape)
                    .background(palette.pillGrey)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(lectureProgress)
                        .height(10.dp)
                        .clip(CircleShape)
                        .background(if (chapter.done) palette.greenSuccess else palette.primaryBlue)
                )
            }

            Spacer(modifier = Modifier.height(18.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                InlineActionButton(
                    label = "+1 Lecture (+10 XP)",
                    bgColor = palette.primaryBlue,
                    textColor = PT3White,
                    icon = Icons.Default.Add,
                    onClick = onAddLecture,
                    modifier = Modifier
                        .weight(1f)
                        .height(44.dp)
                )
                InlineActionButton(
                    label = "+Rev (+5 XP)",
                    bgColor = palette.purpleCard,
                    textColor = if (palette.isDark) PT3White else PT3NearBlack,
                    icon = Icons.Default.Autorenew,
                    onClick = onAddRevision,
                    modifier = Modifier
                        .weight(1f)
                        .height(44.dp)
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                InlineActionButton(
                    label = "Mark Done (+30 XP)",
                    bgColor = palette.ink,
                    textColor = palette.background,
                    icon = Icons.Default.Check,
                    onClick = onMarkDone,
                    modifier = Modifier
                        .weight(1f)
                        .height(44.dp)
                )
                InlineActionButton(
                    label = "Undo Step",
                    bgColor = palette.pillGrey,
                    textColor = palette.ink,
                    icon = Icons.AutoMirrored.Filled.Undo,
                    onClick = onUndo,
                    modifier = Modifier
                        .weight(1f)
                        .height(44.dp)
                )
            }
        }
    }
}

@Composable
private fun InlineActionButton(
    label: String,
    bgColor: Color,
    textColor: Color,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .height(34.dp)
            .clip(CircleShape)
            .background(bgColor)
            .pressScaleClick(onClick = onClick)
            .padding(horizontal = 6.dp),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icon,
            contentDescription = label,
            tint = textColor,
            modifier = Modifier.size(12.dp)
        )
        Spacer(modifier = Modifier.width(3.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium.copy(
                color = textColor,
                fontWeight = FontWeight.ExtraBold,
                fontSize = 10.sp
            ),
            maxLines = 1
        )
    }
}
