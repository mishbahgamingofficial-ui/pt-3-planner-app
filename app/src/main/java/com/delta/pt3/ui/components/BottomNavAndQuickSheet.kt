package com.delta.pt3.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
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
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Autorenew
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.outlined.CalendarToday
import androidx.compose.material.icons.outlined.GridView
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.delta.pt3.data.PT3Tab
import com.delta.pt3.data.ServerChapter
import com.delta.pt3.data.SubjectGroup
import com.delta.pt3.ui.animatePillColor
import com.delta.pt3.ui.pressScaleClick
import com.delta.pt3.ui.theme.LocalPT3Palette
import com.delta.pt3.ui.theme.PT3NearBlack
import com.delta.pt3.ui.theme.PT3White
import kotlinx.coroutines.launch
import java.time.LocalDate

/**
 * 5. BOTTOM NAV:
 * Black pill nav (#0A0A0A), icons only, active icon in a white circle (#FFFFFF),
 * BLUE round + button (#2563EB) raised in the center.
 */
@Composable
fun PT3BottomNavBar(
    selectedTab: PT3Tab,
    onSelectTab: (PT3Tab) -> Unit,
    onCenterPlusClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalPT3Palette.current

    Box(
        modifier = modifier
            .fillMaxWidth()
            .windowInsetsPadding(WindowInsets.navigationBars)
            .padding(horizontal = 24.dp, vertical = 12.dp)
            .testTag("bottom_nav_container"),
        contentAlignment = Alignment.BottomCenter
    ) {
        // Black Pill Bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(68.dp)
                .clip(CircleShape)
                .background(palette.bottomNavPill)
                .border(
                    width = if (palette.isDark) 1.dp else 0.dp,
                    color = if (palette.isDark) palette.borderGrey else Color.Transparent,
                    shape = CircleShape
                )
                .padding(horizontal = 14.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            BottomNavIconItem(
                tab = PT3Tab.HOME,
                selected = selectedTab == PT3Tab.HOME,
                activeIcon = Icons.Filled.Home,
                inactiveIcon = Icons.Outlined.Home,
                onClick = { onSelectTab(PT3Tab.HOME) }
            )

            BottomNavIconItem(
                tab = PT3Tab.SYLLABUS,
                selected = selectedTab == PT3Tab.SYLLABUS,
                activeIcon = Icons.Filled.GridView,
                inactiveIcon = Icons.Outlined.GridView,
                onClick = { onSelectTab(PT3Tab.SYLLABUS) }
            )

            Spacer(modifier = Modifier.width(58.dp))

            BottomNavIconItem(
                tab = PT3Tab.PT3_HUB,
                selected = selectedTab == PT3Tab.PT3_HUB,
                activeIcon = Icons.Filled.CalendarToday,
                inactiveIcon = Icons.Outlined.CalendarToday,
                onClick = { onSelectTab(PT3Tab.PT3_HUB) }
            )

            BottomNavIconItem(
                tab = PT3Tab.PROFILE,
                selected = selectedTab == PT3Tab.PROFILE,
                activeIcon = Icons.Filled.Person,
                inactiveIcon = Icons.Outlined.Person,
                onClick = { onSelectTab(PT3Tab.PROFILE) }
            )
        }

        // Raised Center Blue + Button
        Box(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .offset(y = (-14).dp)
                .size(62.dp)
                .clip(CircleShape)
                .background(palette.background)
                .padding(4.dp)
                .clip(CircleShape)
                .background(palette.primaryBlue)
                .pressScaleClick(onClick = onCenterPlusClick)
                .testTag("nav_center_plus_button"),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Default.Add,
                contentDescription = "Quick Add Sheet",
                tint = PT3White,
                modifier = Modifier.size(30.dp)
            )
        }
    }
}

@Composable
private fun BottomNavIconItem(
    tab: PT3Tab,
    selected: Boolean,
    activeIcon: ImageVector,
    inactiveIcon: ImageVector,
    onClick: () -> Unit
) {
    val palette = LocalPT3Palette.current
    val circleBg by animatePillColor(
        targetColor = if (selected) palette.bottomNavActiveCircle else Color.Transparent
    )
    val iconTint by animatePillColor(
        targetColor = if (selected) palette.bottomNavActiveIcon else palette.bottomNavInactiveIcon
    )

    Box(
        modifier = Modifier
            .size(48.dp)
            .clip(CircleShape)
            .background(circleBg)
            .pressScaleClick(onClick = onClick)
            .testTag("nav_tab_${tab.name}"),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = if (selected) activeIcon else inactiveIcon,
            contentDescription = tab.label,
            tint = iconTint,
            modifier = Modifier.size(22.dp)
        )
    }
}

/**
 * Slide-up Quick-Add Bottom Sheet for the center + button (transform translationY + alpha ONLY).
 * Modes:
 * 1. Quick Lecture / Revision Log on any of the 22 PT-3 chapters (+10 XP / +5 XP)
 * 2. Quick Add Task with Date (+10 XP on completion)
 */
@Composable
fun QuickLectureBottomSheet(
    visible: Boolean,
    chapters: List<ServerChapter>,
    onAddLecture: (chapterId: Int) -> Unit,
    onAddRevision: (chapterId: Int) -> Unit,
    onAddTask: (title: String, date: String) -> Unit,
    onDismiss: () -> Unit
) {
    val palette = LocalPT3Palette.current
    val density = LocalDensity.current
    val slideDistancePx = with(density) { 460.dp.toPx() }
    val alphaAnim = remember { Animatable(0f) }
    val translationYAnim = remember { Animatable(slideDistancePx) }
    var keepInComposition by remember { mutableStateOf(false) }

    LaunchedEffect(visible) {
        if (visible) {
            keepInComposition = true
            launch {
                alphaAnim.animateTo(
                    targetValue = 1f,
                    animationSpec = tween(durationMillis = 220, easing = FastOutSlowInEasing)
                )
            }
            translationYAnim.animateTo(
                targetValue = 0f,
                animationSpec = tween(durationMillis = 250, easing = FastOutSlowInEasing)
            )
        } else if (keepInComposition) {
            launch {
                alphaAnim.animateTo(
                    targetValue = 0f,
                    animationSpec = tween(durationMillis = 180, easing = FastOutSlowInEasing)
                )
            }
            translationYAnim.animateTo(
                targetValue = slideDistancePx,
                animationSpec = tween(durationMillis = 210, easing = FastOutSlowInEasing)
            )
            keepInComposition = false
        }
    }

    if (!keepInComposition && !visible) return

    val pt3Only = remember(chapters) { chapters.filter { it.id in 1..22 }.sortedBy { it.id } }
    var sheetMode by remember { mutableIntStateOf(0) } // 0 = Chapter Lecture/Rev, 1 = Add Daily Task
    var selectedSubject by remember { mutableStateOf<SubjectGroup?>(null) }
    var selectedChapterId by remember { mutableIntStateOf(pt3Only.firstOrNull()?.id ?: 1) }

    var quickTaskTitle by remember { mutableStateOf("") }
    var quickTaskDate by remember { mutableStateOf(LocalDate.now().toString()) }

    val filteredChapters = remember(pt3Only, selectedSubject) {
        if (selectedSubject == null) pt3Only
        else pt3Only.filter { it.subjectGroup == selectedSubject }
    }

    LaunchedEffect(selectedSubject) {
        if (filteredChapters.none { it.id == selectedChapterId }) {
            filteredChapters.firstOrNull()?.let { selectedChapterId = it.id }
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .testTag("quick_lecture_sheet_overlay")
    ) {
        // Dim scrim (pure alpha, NO blur)
        Box(
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer { alpha = alphaAnim.value * 0.5f }
                .background(PT3NearBlack)
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = onDismiss
                )
        )

        // Slide-up Sheet Surface
        Column(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .graphicsLayer {
                    alpha = alphaAnim.value
                    translationY = translationYAnim.value
                }
                .clip(RoundedCornerShape(topStart = 32.dp, topEnd = 32.dp))
                .background(palette.background)
                .windowInsetsPadding(WindowInsets.navigationBars)
                .padding(horizontal = 20.dp, vertical = 18.dp)
                .testTag("quick_lecture_sheet_content")
        ) {
            Box(
                modifier = Modifier.fillMaxWidth(),
                contentAlignment = Alignment.Center
            ) {
                Box(
                    modifier = Modifier
                        .width(44.dp)
                        .height(5.dp)
                        .clip(CircleShape)
                        .background(palette.borderGrey)
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Sheet Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = if (sheetMode == 0) "Quick Lecture / Revision" else "Quick-Add Daily Task",
                        style = MaterialTheme.typography.titleLarge.copy(
                            fontSize = 20.sp,
                            fontWeight = FontWeight.ExtraBold
                        ),
                        color = palette.ink
                    )
                    Text(
                        text = if (sheetMode == 0) "22 PT-3 Chapters (+10 XP / +5 XP)" else "Adds to Plan & Home STEP 0 Checklist",
                        style = MaterialTheme.typography.bodyMedium,
                        color = palette.subtleText
                    )
                }

                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(palette.pillGrey)
                        .pressScaleClick(onClick = onDismiss)
                        .testTag("quick_sheet_close_button"),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = "Close quick sheet",
                        tint = palette.ink,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Mode Toggle Switcher: Lecture/Revision vs Add Task
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(CircleShape)
                    .background(palette.pillGrey)
                    .padding(4.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                listOf(0 to "Log Lecture / Rev", 1 to "Add Daily Task").forEach { (idx, label) ->
                    val isSel = sheetMode == idx
                    val bg by animatePillColor(if (isSel) palette.ink else Color.Transparent)
                    val fg by animatePillColor(if (isSel) palette.background else palette.ink)
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(38.dp)
                            .clip(CircleShape)
                            .background(bg)
                            .pressScaleClick { sheetMode = idx },
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = label,
                            style = MaterialTheme.typography.labelLarge.copy(
                                color = fg,
                                fontWeight = FontWeight.ExtraBold
                            )
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            if (sheetMode == 0) {
                // Subject Filter Chips
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    contentPadding = PaddingValues(vertical = 2.dp)
                ) {
                    item {
                        SubjectFilterChip(
                            label = "All (22)",
                            selected = selectedSubject == null,
                            onClick = { selectedSubject = null }
                        )
                    }
                    items(SubjectGroup.entries) { group ->
                        val count = pt3Only.count { it.subjectGroup == group }
                        SubjectFilterChip(
                            label = "${group.displayName} ($count)",
                            selected = selectedSubject == group,
                            onClick = { selectedSubject = group }
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(230.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(
                        items = filteredChapters,
                        key = { "quick_ch_${it.id}" }
                    ) { chapter ->
                        val isSelected = chapter.id == selectedChapterId
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(18.dp))
                                .background(if (isSelected) palette.cardGrey else palette.background)
                                .border(
                                    width = if (isSelected) 1.5.dp else 1.dp,
                                    color = if (isSelected) palette.ink else palette.borderGrey,
                                    shape = RoundedCornerShape(18.dp)
                                )
                                .pressScaleClick { selectedChapterId = chapter.id }
                                .padding(horizontal = 14.dp, vertical = 12.dp)
                                .testTag("quick_pick_chapter_${chapter.id}"),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "#${chapter.id} ${chapter.canonicalTitle}",
                                    style = MaterialTheme.typography.titleMedium.copy(
                                        fontSize = 14.sp,
                                        fontWeight = FontWeight.ExtraBold
                                    ),
                                    color = palette.ink,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = "${chapter.subjectLabel} • ${chapter.lecturesDone}/${chapter.lectures} Lec, ${chapter.revisionCount} Rev",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = palette.subtleText,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }

                            Spacer(modifier = Modifier.width(10.dp))

                            Box(
                                modifier = Modifier
                                    .size(24.dp)
                                    .clip(CircleShape)
                                    .background(if (isSelected) palette.primaryBlue else Color.Transparent)
                                    .border(
                                        width = 1.5.dp,
                                        color = if (isSelected) palette.primaryBlue else palette.subtleText,
                                        shape = CircleShape
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                if (isSelected) {
                                    Icon(
                                        imageVector = Icons.Default.Check,
                                        contentDescription = "Selected",
                                        tint = PT3White,
                                        modifier = Modifier.size(14.dp)
                                    )
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .weight(1f)
                            .height(52.dp)
                            .clip(CircleShape)
                            .background(palette.primaryBlue)
                            .pressScaleClick {
                                onAddLecture(selectedChapterId)
                                onDismiss()
                            }
                            .testTag("quick_sheet_add_lecture_btn"),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.Add,
                            contentDescription = "+1 Lecture",
                            tint = PT3White,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "+1 Lecture (+10 XP)",
                            style = MaterialTheme.typography.titleMedium.copy(
                                color = PT3White,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 14.sp
                            )
                        )
                    }

                    Row(
                        modifier = Modifier
                            .weight(1f)
                            .height(52.dp)
                            .clip(CircleShape)
                            .background(palette.purpleCard)
                            .pressScaleClick {
                                onAddRevision(selectedChapterId)
                                onDismiss()
                            }
                            .testTag("quick_sheet_add_rev_btn"),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        val revTextCol = if (palette.isDark) PT3White else PT3NearBlack
                        Icon(
                            imageVector = Icons.Default.Autorenew,
                            contentDescription = "+1 Revision",
                            tint = revTextCol,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "+1 Rev (+5 XP)",
                            style = MaterialTheme.typography.titleMedium.copy(
                                color = revTextCol,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 14.sp
                            )
                        )
                    }
                }
            } else {
                // Quick-Add Daily Task Form
                val dateOptions = remember {
                    listOf(
                        LocalDate.now().toString() to "Today",
                        LocalDate.now().plusDays(1).toString() to "Tomorrow",
                        LocalDate.now().plusDays(2).toString() to "+2 Days"
                    )
                }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    dateOptions.forEach { (iso, label) ->
                        val isSel = quickTaskDate == iso
                        SubjectFilterChip(
                            label = "$label ($iso)",
                            selected = isSel,
                            onClick = { quickTaskDate = iso }
                        )
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(54.dp)
                        .clip(CircleShape)
                        .background(palette.pillGrey)
                        .padding(horizontal = 18.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(modifier = Modifier.weight(1f), contentAlignment = Alignment.CenterStart) {
                        if (quickTaskTitle.isEmpty()) {
                            Text(
                                text = "Enter task title (e.g. Solve 15 Ray Diagrams)...",
                                style = MaterialTheme.typography.bodyLarge,
                                color = palette.mutedText
                            )
                        }
                        BasicTextField(
                            value = quickTaskTitle,
                            onValueChange = { quickTaskTitle = it },
                            singleLine = true,
                            textStyle = MaterialTheme.typography.bodyLarge.copy(color = palette.ink),
                            cursorBrush = SolidColor(palette.primaryBlue),
                            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                            keyboardActions = KeyboardActions(
                                onDone = {
                                    if (quickTaskTitle.isNotBlank()) {
                                        onAddTask(quickTaskTitle, quickTaskDate)
                                        quickTaskTitle = ""
                                        onDismiss()
                                    }
                                }
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("quick_sheet_task_input")
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                        .clip(CircleShape)
                        .background(palette.primaryBlue)
                        .pressScaleClick {
                            if (quickTaskTitle.isNotBlank()) {
                                onAddTask(quickTaskTitle, quickTaskDate)
                                quickTaskTitle = ""
                                onDismiss()
                            }
                        }
                        .testTag("quick_sheet_save_task_btn"),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.Add,
                        contentDescription = "Save Task",
                        tint = PT3White,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "Add Task to $quickTaskDate",
                        style = MaterialTheme.typography.titleMedium.copy(
                            color = PT3White,
                            fontWeight = FontWeight.ExtraBold
                        )
                    )
                }
            }
        }
    }
}

@Composable
private fun SubjectFilterChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    val palette = LocalPT3Palette.current
    val bg by animatePillColor(if (selected) palette.ink else palette.pillGrey)
    val fg by animatePillColor(if (selected) palette.background else palette.ink)

    Box(
        modifier = Modifier
            .clip(CircleShape)
            .background(bg)
            .pressScaleClick(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 8.dp)
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelLarge.copy(
                color = fg,
                fontWeight = FontWeight.ExtraBold
            )
        )
    }
}
