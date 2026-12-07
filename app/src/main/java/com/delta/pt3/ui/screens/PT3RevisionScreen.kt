package com.delta.pt3.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.EventAvailable
import androidx.compose.material.icons.filled.Timer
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
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.delta.pt3.data.NotesSectionSpec
import com.delta.pt3.data.PT3HubSubTab
import com.delta.pt3.practice.PracticeDaySpec
import com.delta.pt3.practice.PracticeUiSnapshot
import com.delta.pt3.data.PT3NotesCatalog
import com.delta.pt3.data.PT3RevisionSchedule11Days
import com.delta.pt3.data.PlannerTask
import com.delta.pt3.data.RevisionDaySchedule
import com.delta.pt3.data.ServerChapter
import com.delta.pt3.ui.ReminderSettings
import com.delta.pt3.ui.TabCrossfadeScale
import com.delta.pt3.ui.animatePillColor
import com.delta.pt3.ui.animateProgressValue
import com.delta.pt3.ui.pressScaleClick
import com.delta.pt3.ui.rememberTickPopScale
import com.delta.pt3.ui.staggeredEntrance
import com.delta.pt3.ui.theme.LocalPT3Palette
import com.delta.pt3.ui.theme.PT3NearBlack
import com.delta.pt3.ui.theme.PT3White
import java.time.LocalDate

@Composable
fun PT3RevisionScreen(
    selectedSubTab: PT3HubSubTab,
    isPracticeSubTabSelected: Boolean,
    practiceSnapshot: PracticeUiSnapshot,
    countdownDays: Int,
    chapters: List<ServerChapter>,
    pt3RevisedMap: Map<Int, Boolean>,
    allDailyTasks: List<PlannerTask>,
    selectedTaskDate: String,
    reminderSettings: ReminderSettings,
    isNotesSectionDone: (String) -> Boolean,
    onSelectSubTab: (PT3HubSubTab) -> Unit,
    onSelectPracticeSubTab: () -> Unit,
    onTogglePracticeTick: (itemId: String, day: PracticeDaySpec) -> Unit,
    onAddMistake: (text: String, subjectTag: String) -> Unit,
    onToggleMistakeResolved: (mistakeId: String) -> Unit,
    onDeleteMistake: (mistakeId: String) -> Unit,
    onToggleRevisionTick: (chapterId: Int) -> Unit,
    onSelectTaskDate: (String) -> Unit,
    onAddTask: (title: String, date: String) -> Unit,
    onToggleTaskDone: (taskId: String) -> Unit,
    onDeleteTask: (taskId: String) -> Unit,
    onToggleNotesSection: (sectionId: String) -> Unit,
    onToggleNotesTimer: () -> Unit,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalPT3Palette.current

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(palette.background)
            .padding(horizontal = 20.dp)
            .testTag("pt3_hub_screen")
    ) {
        Spacer(modifier = Modifier.height(12.dp))

        // Top Bar: Back Circle + Centered Active Sub-Tab Title
        // v1.9: Practice tab shows its own title + "X/13 Din" badge.
        ScreenTopHeader(
            title = if (isPracticeSubTabSelected) "Practice Plan" else selectedSubTab.label,
            trailingBadgeText = if (isPracticeSubTabSelected) "${practiceSnapshot.completedDaysCount}/13 Din" else "${countdownDays}d Left",
            onBackClick = onBackClick,
            modifier = Modifier.staggeredEntrance(index = 0)
        )

        Spacer(modifier = Modifier.height(14.dp))

        // Top Pill Switcher: PT-3 Revision | Practice | Plan / Tasks | Notes
        HubTopPillSwitcher(
            selectedSubTab = selectedSubTab,
            isPracticeSelected = isPracticeSubTabSelected,
            onSelectSubTab = onSelectSubTab,
            onSelectPractice = onSelectPracticeSubTab,
            modifier = Modifier.staggeredEntrance(index = 1)
        )

        Spacer(modifier = Modifier.height(14.dp))

        val transitionKey = if (isPracticeSubTabSelected) "PRACTICE" else selectedSubTab.name
        TabCrossfadeScale(
            targetState = transitionKey,
            modifier = Modifier.fillMaxSize()
        ) { target ->
            when (target) {
                "PRACTICE" -> {
                    PracticePlanSubScreen(
                        practiceSnapshot = practiceSnapshot,
                        onTogglePracticeTick = onTogglePracticeTick,
                        onAddMistake = onAddMistake,
                        onToggleMistakeResolved = onToggleMistakeResolved,
                        onDeleteMistake = onDeleteMistake
                    )
                }
                PT3HubSubTab.REVISION.name -> {
                    RevisionPlanSubScreen(
                        countdownDays = countdownDays,
                        chapters = chapters,
                        pt3RevisedMap = pt3RevisedMap,
                        onToggleRevisionTick = onToggleRevisionTick
                    )
                }
                PT3HubSubTab.PLAN_TASKS.name -> {
                    PlanTasksSubScreen(
                        allDailyTasks = allDailyTasks,
                        selectedDate = selectedTaskDate,
                        onSelectDate = onSelectTaskDate,
                        onAddTask = onAddTask,
                        onToggleTaskDone = onToggleTaskDone,
                        onDeleteTask = onDeleteTask
                    )
                }
                PT3HubSubTab.NOTES.name -> {
                    NotesChecklistSubScreen(
                        reminderSettings = reminderSettings,
                        isNotesSectionDone = isNotesSectionDone,
                        onToggleNotesSection = onToggleNotesSection,
                        onToggleNotesTimer = onToggleNotesTimer
                    )
                }
            }
        }
    }
}

@Composable
private fun HubTopPillSwitcher(
    selectedSubTab: PT3HubSubTab,
    isPracticeSelected: Boolean,
    onSelectSubTab: (PT3HubSubTab) -> Unit,
    onSelectPractice: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalPT3Palette.current

    data class HubPillOption(
        val key: String,
        val label: String,
        val selected: Boolean,
        val onClick: () -> Unit
    )

    val options = listOf(
        HubPillOption(
            key = "REVISION",
            label = "Revision",
            selected = !isPracticeSelected && selectedSubTab == PT3HubSubTab.REVISION,
            onClick = { onSelectSubTab(PT3HubSubTab.REVISION) }
        ),
        HubPillOption(
            key = "PRACTICE",
            label = "Practice",
            selected = isPracticeSelected,
            onClick = onSelectPractice
        ),
        HubPillOption(
            key = "PLAN_TASKS",
            label = "Tasks",
            selected = !isPracticeSelected && selectedSubTab == PT3HubSubTab.PLAN_TASKS,
            onClick = { onSelectSubTab(PT3HubSubTab.PLAN_TASKS) }
        ),
        HubPillOption(
            key = "NOTES",
            label = "Notes",
            selected = !isPracticeSelected && selectedSubTab == PT3HubSubTab.NOTES,
            onClick = { onSelectSubTab(PT3HubSubTab.NOTES) }
        )
    )

    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(CircleShape)
            .background(palette.pillGrey)
            .padding(4.dp),
        horizontalArrangement = Arrangement.spacedBy(5.dp)
    ) {
        options.forEach { option ->
            val pillBg by animatePillColor(if (option.selected) palette.ink else Color.Transparent)
            val pillText by animatePillColor(if (option.selected) palette.background else palette.ink)

            Box(
                modifier = Modifier
                    .weight(1f)
                    .height(40.dp)
                    .clip(CircleShape)
                    .background(pillBg)
                    .pressScaleClick(onClick = option.onClick)
                    .testTag("hub_subtab_${option.key}"),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = option.label,
                    style = MaterialTheme.typography.labelLarge.copy(
                        color = pillText,
                        fontWeight = if (option.selected) FontWeight.ExtraBold else FontWeight.SemiBold,
                        fontSize = 11.5.sp
                    ),
                    maxLines = 1
                )
            }
        }
    }
}

// ============================================================================
// SUB-SCREEN 1: PT-3 REVISION (23 Nov – 3 Dec 2026, 2 chapters/day, 0 XP ticks)
// ============================================================================

@Composable
private fun RevisionPlanSubScreen(
    countdownDays: Int,
    chapters: List<ServerChapter>,
    pt3RevisedMap: Map<Int, Boolean>,
    onToggleRevisionTick: (Int) -> Unit
) {
    val palette = LocalPT3Palette.current
    val chapterById = remember(chapters) { chapters.associateBy { it.id } }
    val totalRevised = (1..22).count { pt3RevisedMap[it] == true }
    val revisionProgress = totalRevised / 22f
    val completedDays = PT3RevisionSchedule11Days.count { day ->
        // Day 11 is a review-only day (no chapters) — it never counts as
        // "completed" on its own; the 22 revision ticks are the progress.
        day.chapterIds.isNotEmpty() && day.chapterIds.all { pt3RevisedMap[it] == true }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("pt3_revision_list"),
        contentPadding = PaddingValues(bottom = 125.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item(key = "yellow_countdown_card") {
            RevisionYellowCountdownCard(
                countdownDays = countdownDays,
                modifier = Modifier.staggeredEntrance(index = 0)
            )
        }

        item(key = "revision_progress_card") {
            RevisionProgressOverviewCard(
                revisedCount = totalRevised,
                totalCount = 22,
                progress = revisionProgress,
                completedDaysCount = completedDays,
                totalDaysCount = PT3RevisionSchedule11Days.size,
                modifier = Modifier.staggeredEntrance(index = 1)
            )
        }

        item(key = "day_wise_title") {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 4.dp)
                    .staggeredEntrance(index = 2),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "DAY-WISE PLAN (23 NOV – 3 DEC 2026)",
                    style = MaterialTheme.typography.labelLarge.copy(
                        fontSize = 12.sp,
                        letterSpacing = 0.7.sp,
                        fontWeight = FontWeight.ExtraBold
                    ),
                    color = palette.ink
                )
                Text(
                    text = "Exam-day order • Persists (0 XP)",
                    style = MaterialTheme.typography.labelMedium.copy(
                        color = palette.primaryBlue,
                        fontWeight = FontWeight.ExtraBold
                    )
                )
            }
        }

        itemsIndexed(
            items = PT3RevisionSchedule11Days,
            key = { _, day -> "rev_day_${day.dayIndex}" }
        ) { index, day ->
            RevisionDayCard(
                dayPlan = day,
                chapterById = chapterById,
                pt3RevisedMap = pt3RevisedMap,
                onToggleChapter = onToggleRevisionTick,
                modifier = Modifier.staggeredEntrance(index = 3 + (index % 5))
            )
        }
    }
}

@Composable
private fun RevisionYellowCountdownCard(
    countdownDays: Int,
    modifier: Modifier = Modifier
) {
    val palette = LocalPT3Palette.current
    val titleColor = if (palette.isDark) PT3White else PT3NearBlack

    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(28.dp))
            .background(palette.yellowCard)
            .padding(20.dp)
            .testTag("revision_yellow_countdown_card")
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.weight(1f)
            ) {
                Box(
                    modifier = Modifier
                        .size(42.dp)
                        .clip(CircleShape)
                        .background(PT3NearBlack),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.CalendarMonth,
                        contentDescription = "PT-3 Exam Dates",
                        tint = Color(0xFFFDE68A),
                        modifier = Modifier.size(20.dp)
                    )
                }
                Column {
                    Text(
                        text = "Class 10 PT-3 Exams",
                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.ExtraBold),
                        color = titleColor
                    )
                    Text(
                        text = "Fri 4 Dec & Sat 5 Dec 2026",
                        style = MaterialTheme.typography.bodyMedium,
                        color = palette.yellowOnCardText
                    )
                }
            }

            Box(
                modifier = Modifier
                    .clip(CircleShape)
                    .background(PT3NearBlack)
                    .padding(horizontal = 14.dp, vertical = 8.dp)
            ) {
                Text(
                    text = "$countdownDays Days",
                    style = MaterialTheme.typography.titleMedium.copy(
                        color = Color(0xFFFDE68A),
                        fontWeight = FontWeight.ExtraBold
                    )
                )
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(18.dp))
                .background(palette.yellowTile)
                .padding(horizontal = 14.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "11-Day Revision Window",
                style = MaterialTheme.typography.labelLarge,
                color = titleColor
            )
            Text(
                text = "23 Nov → 3 Dec • 22 Chapters",
                style = MaterialTheme.typography.labelMedium.copy(
                    color = palette.yellowOnCardText,
                    fontWeight = FontWeight.ExtraBold
                )
            )
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Real date sheet (school notice, 25 Nov 2026) — the plan order
        // follows this split: 4 Dec papers are revised last.
        Text(
            text = "Fri 4 Dec: Maths • Hindi • IT • SST\nSat 5 Dec: English • Physics • Chemistry • Biology",
            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.ExtraBold),
            color = titleColor
        )
    }
}

@Composable
private fun RevisionProgressOverviewCard(
    revisedCount: Int,
    totalCount: Int,
    progress: Float,
    completedDaysCount: Int,
    totalDaysCount: Int,
    modifier: Modifier = Modifier
) {
    val palette = LocalPT3Palette.current
    val animatedProgress by animateProgressValue(progress)
    val percent = (animatedProgress * 100).toInt()
    val titleColor = if (palette.isDark) PT3White else PT3NearBlack

    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(26.dp))
            .background(palette.purpleCard)
            .padding(20.dp)
            .testTag("revision_progress_card")
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = "PT-3 Revision Progress",
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.ExtraBold),
                    color = titleColor
                )
                Text(
                    text = "$revisedCount of $totalCount PT-3 chapters ticked",
                    style = MaterialTheme.typography.bodyMedium,
                    color = palette.purpleOnCardText
                )
            }

            Box(
                modifier = Modifier
                    .clip(CircleShape)
                    .background(PT3NearBlack)
                    .padding(horizontal = 14.dp, vertical = 6.dp)
            ) {
                Text(
                    text = "$percent%",
                    style = MaterialTheme.typography.titleMedium.copy(
                        color = PT3White,
                        fontWeight = FontWeight.ExtraBold
                    )
                )
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(10.dp)
                .clip(CircleShape)
                .background(PT3White.copy(alpha = 0.5f))
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(animatedProgress)
                    .height(10.dp)
                    .clip(CircleShape)
                    .background(titleColor)
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.EventAvailable,
                    contentDescription = "Days completed",
                    tint = titleColor,
                    modifier = Modifier.size(16.dp)
                )
                Text(
                    text = "$completedDaysCount / $totalDaysCount Full Days Cleared",
                    style = MaterialTheme.typography.labelLarge,
                    color = titleColor
                )
            }
            Text(
                text = "${totalCount - revisedCount} Left",
                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.ExtraBold),
                color = palette.purpleOnCardText
            )
        }
    }
}

@Composable
private fun RevisionDayCard(
    dayPlan: RevisionDaySchedule,
    chapterById: Map<Int, ServerChapter>,
    pt3RevisedMap: Map<Int, Boolean>,
    onToggleChapter: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalPT3Palette.current
    // Day 11 (3 Dec) is a REVIEW day — no chapters, so it is never
    // "all done" on its own and never shows a 0/0 count.
    val isReviewDay = dayPlan.chapterIds.isEmpty()
    val doneInDay = dayPlan.chapterIds.count { pt3RevisedMap[it] == true }
    val allDayDone = !isReviewDay && doneInDay == dayPlan.chapterIds.size

    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(24.dp))
            .background(if (allDayDone) palette.cardGrey else palette.background)
            .border(
                width = 1.5.dp,
                color = if (allDayDone) palette.greenSuccess else palette.borderGrey,
                shape = RoundedCornerShape(24.dp)
            )
            .padding(16.dp)
            .testTag("revision_day_card_${dayPlan.dayIndex}")
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.weight(1f)
            ) {
                Box(
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(if (allDayDone) palette.greenSuccess else PT3NearBlack)
                        .padding(horizontal = 12.dp, vertical = 5.dp)
                ) {
                    Text(
                        text = dayPlan.dateLabel,
                        style = MaterialTheme.typography.labelLarge.copy(
                            color = PT3White,
                            fontWeight = FontWeight.ExtraBold
                        )
                    )
                }

                Text(
                    text = "Day ${dayPlan.dayIndex} • ${dayPlan.focusTitle}",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                    color = palette.ink,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Box(
                modifier = Modifier
                    .clip(CircleShape)
                    .background(if (allDayDone) palette.greenSoft else palette.pillGrey)
                    .padding(horizontal = 10.dp, vertical = 4.dp)
            ) {
                Text(
                    text = if (isReviewDay) "Review" else "$doneInDay/${dayPlan.chapterIds.size} Done",
                    style = MaterialTheme.typography.labelMedium.copy(
                        color = if (allDayDone) palette.greenSuccess else palette.ink,
                        fontWeight = FontWeight.ExtraBold
                    )
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            if (isReviewDay) {
                // 3 Dec — full revision of the Fri 4 Dec papers (no new chapters).
                Text(
                    text = "Maths (Circles + Areas) • Hindi (Top, Ab Kahan, Aatmatran, Samas, Muhavare, Aupcharik Patra) • SST (Print Culture, Agriculture, Political Parties, Globalisation) — dobara padho, kuch naya nahi.",
                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                    color = palette.subtleText
                )
            }
            dayPlan.chapterIds.forEach { chapterId ->
                val chapter = chapterById[chapterId]
                if (chapter != null) {
                    val isTicked = pt3RevisedMap[chapterId] == true
                    RevisionChapterTickRow(
                        chapter = chapter,
                        isTicked = isTicked,
                        onToggle = { onToggleChapter(chapterId) }
                    )
                }
            }
        }
    }
}

@Composable
private fun RevisionChapterTickRow(
    chapter: ServerChapter,
    isTicked: Boolean,
    onToggle: () -> Unit
) {
    val palette = LocalPT3Palette.current
    val tickScale = rememberTickPopScale(checked = isTicked)

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(if (isTicked) palette.background else palette.pillGrey)
            .pressScaleClick(onClick = onToggle)
            .padding(horizontal = 14.dp, vertical = 12.dp)
            .testTag("revision_tick_ch_${chapter.id}"),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(26.dp)
                .graphicsLayer {
                    scaleX = tickScale
                    scaleY = tickScale
                }
                .clip(CircleShape)
                .background(if (isTicked) palette.primaryBlue else Color.Transparent)
                .border(
                    width = 2.dp,
                    color = if (isTicked) palette.primaryBlue else palette.ink,
                    shape = CircleShape
                ),
            contentAlignment = Alignment.Center
        ) {
            if (isTicked) {
                Icon(
                    imageVector = Icons.Default.Check,
                    contentDescription = "Revised",
                    tint = PT3White,
                    modifier = Modifier.size(15.dp)
                )
            }
        }

        Spacer(modifier = Modifier.width(12.dp))

        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = "#${chapter.id} ${chapter.canonicalTitle}",
                style = MaterialTheme.typography.titleMedium.copy(
                    fontSize = 14.sp,
                    fontWeight = FontWeight.ExtraBold,
                    textDecoration = if (isTicked) TextDecoration.LineThrough else TextDecoration.None
                ),
                color = if (isTicked) palette.mutedText else palette.ink,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = "${chapter.subjectLabel} (${chapter.detailTag})",
                style = MaterialTheme.typography.labelMedium,
                color = palette.subtleText,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }

        Spacer(modifier = Modifier.width(8.dp))

        Box(
            modifier = Modifier
                .clip(CircleShape)
                .background(if (isTicked) palette.greenSoft else palette.blueSoft)
                .padding(horizontal = 9.dp, vertical = 3.dp)
        ) {
            Text(
                text = if (isTicked) "Revised" else "Tick",
                style = MaterialTheme.typography.labelMedium.copy(
                    color = if (isTicked) palette.greenSuccess else palette.primaryBlue,
                    fontWeight = FontWeight.ExtraBold
                )
            )
        }
    }
}

// ============================================================================
// SUB-SCREEN 2: PLAN / TASKS PAGE (Full CRUD: Add with Date, Tick +10 XP, Delete)
// ============================================================================

@Composable
private fun PlanTasksSubScreen(
    allDailyTasks: List<PlannerTask>,
    selectedDate: String,
    onSelectDate: (String) -> Unit,
    onAddTask: (title: String, date: String) -> Unit,
    onToggleTaskDone: (String) -> Unit,
    onDeleteTask: (String) -> Unit
) {
    val palette = LocalPT3Palette.current
    var newTaskTitle by remember { mutableStateOf("") }
    var filterBySelectedDateOnly by remember { mutableStateOf(false) }

    val todayIso = remember { LocalDate.now().toString() }
    val tomorrowIso = remember { LocalDate.now().plusDays(1).toString() }
    val quickDates = remember {
        (0L..6L).map { offset ->
            val d = LocalDate.now().plusDays(offset)
            val label = when (offset) {
                0L -> "Today (${d.dayOfMonth} ${d.month.name.take(3)})"
                1L -> "Tomorrow (${d.dayOfMonth} ${d.month.name.take(3)})"
                else -> "${d.dayOfMonth} ${d.month.name.take(3)}"
            }
            d.toString() to label
        }
    }

    val displayedTasks = remember(allDailyTasks, selectedDate, filterBySelectedDateOnly) {
        if (!filterBySelectedDateOnly) {
            allDailyTasks
        } else {
            allDailyTasks.filter { it.date == selectedDate || (selectedDate == todayIso && it.date.isBlank()) }
        }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("plan_tasks_subscreen"),
        contentPadding = PaddingValues(bottom = 125.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Add New Task Card with Date Selector
        item(key = "add_task_card") {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(24.dp))
                    .background(palette.cardGrey)
                    .padding(18.dp)
                    .staggeredEntrance(0),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = "Add Daily Task (+10 XP on completion)",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                    color = palette.ink
                )

                // Date Picker Strip
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(quickDates) { (iso, label) ->
                        val isSel = selectedDate == iso
                        val bg by animatePillColor(if (isSel) palette.primaryBlue else palette.background)
                        val fg by animatePillColor(if (isSel) PT3White else palette.ink)
                        Box(
                            modifier = Modifier
                                .clip(CircleShape)
                                .background(bg)
                                .pressScaleClick { onSelectDate(iso) }
                                .padding(horizontal = 12.dp, vertical = 6.dp)
                        ) {
                            Text(
                                text = label,
                                style = MaterialTheme.typography.labelMedium.copy(
                                    color = fg,
                                    fontWeight = FontWeight.ExtraBold
                                )
                            )
                        }
                    }
                }

                // Task Title Input + Add Button
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .clip(CircleShape)
                        .background(palette.background)
                        .border(1.dp, palette.borderGrey, CircleShape)
                        .padding(start = 16.dp, end = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(modifier = Modifier.weight(1f), contentAlignment = Alignment.CenterStart) {
                        if (newTaskTitle.isEmpty()) {
                            Text(
                                text = "Task title for $selectedDate...",
                                style = MaterialTheme.typography.bodyMedium,
                                color = palette.mutedText
                            )
                        }
                        BasicTextField(
                            value = newTaskTitle,
                            onValueChange = { newTaskTitle = it },
                            singleLine = true,
                            textStyle = MaterialTheme.typography.bodyLarge.copy(color = palette.ink),
                            cursorBrush = SolidColor(palette.primaryBlue),
                            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                            keyboardActions = KeyboardActions(
                                onDone = {
                                    if (newTaskTitle.isNotBlank()) {
                                        onAddTask(newTaskTitle, selectedDate)
                                        newTaskTitle = ""
                                    }
                                }
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("plan_new_task_input")
                        )
                    }
                    Row(
                        modifier = Modifier
                            .height(38.dp)
                            .clip(CircleShape)
                            .background(palette.primaryBlue)
                            .pressScaleClick {
                                if (newTaskTitle.isNotBlank()) {
                                    onAddTask(newTaskTitle, selectedDate)
                                    newTaskTitle = ""
                                }
                            }
                            .padding(horizontal = 14.dp)
                            .testTag("plan_add_task_btn"),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.Add,
                            contentDescription = "Add Task",
                            tint = PT3White,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "Add",
                            style = MaterialTheme.typography.labelLarge.copy(color = PT3White)
                        )
                    }
                }
            }
        }

        // Filter toggle: All Tasks vs Selected Date
        item(key = "tasks_filter_header") {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .staggeredEntrance(1),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "TASKS (${displayedTasks.count { it.done }}/${displayedTasks.size} DONE)",
                    style = MaterialTheme.typography.labelLarge.copy(
                        fontWeight = FontWeight.ExtraBold,
                        letterSpacing = 0.7.sp
                    ),
                    color = palette.ink
                )

                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Box(
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(if (!filterBySelectedDateOnly) palette.ink else palette.pillGrey)
                            .pressScaleClick { filterBySelectedDateOnly = false }
                            .padding(horizontal = 10.dp, vertical = 5.dp)
                    ) {
                        Text(
                            text = "All Dates",
                            style = MaterialTheme.typography.labelMedium.copy(
                                color = if (!filterBySelectedDateOnly) palette.background else palette.ink,
                                fontWeight = FontWeight.ExtraBold
                            )
                        )
                    }
                    Box(
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(if (filterBySelectedDateOnly) palette.ink else palette.pillGrey)
                            .pressScaleClick { filterBySelectedDateOnly = true }
                            .padding(horizontal = 10.dp, vertical = 5.dp)
                    ) {
                        Text(
                            text = selectedDate,
                            style = MaterialTheme.typography.labelMedium.copy(
                                color = if (filterBySelectedDateOnly) palette.background else palette.ink,
                                fontWeight = FontWeight.ExtraBold
                            )
                        )
                    }
                }
            }
        }

        itemsIndexed(
            items = displayedTasks,
            key = { _, t -> "plan_task_${t.id}" }
        ) { index, task ->
            val tickScale = rememberTickPopScale(checked = task.done)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(20.dp))
                    .background(if (task.done) palette.pillGrey else palette.background)
                    .border(1.dp, palette.borderGrey, RoundedCornerShape(20.dp))
                    .pressScaleClick { onToggleTaskDone(task.id) }
                    .padding(horizontal = 14.dp, vertical = 13.dp)
                    .staggeredEntrance(2 + (index % 5)),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(28.dp)
                        .graphicsLayer {
                            scaleX = tickScale
                            scaleY = tickScale
                        }
                        .clip(CircleShape)
                        .background(if (task.done) palette.primaryBlue else Color.Transparent)
                        .border(2.dp, if (task.done) palette.primaryBlue else palette.ink, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    if (task.done) {
                        Icon(
                            imageVector = Icons.Default.Check,
                            contentDescription = "Done",
                            tint = PT3White,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.width(12.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = task.title,
                        style = MaterialTheme.typography.titleMedium.copy(
                            textDecoration = if (task.done) TextDecoration.LineThrough else TextDecoration.None
                        ),
                        color = if (task.done) palette.mutedText else palette.ink
                    )
                    Text(
                        text = "Date: ${task.date.ifBlank { todayIso }} • id: task-${task.id} (+10 XP)",
                        style = MaterialTheme.typography.labelMedium,
                        color = palette.subtleText
                    )
                }

                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .clip(CircleShape)
                        .pressScaleClick { onDeleteTask(task.id) },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.DeleteOutline,
                        contentDescription = "Delete Task",
                        tint = palette.redDanger,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }
    }
}

// ============================================================================
// SUB-SCREEN 3: SECTION-WISE NOTES CHECKLIST (Chemistry, Physics, Maths -> +15 XP)
// ============================================================================

@Composable
private fun NotesChecklistSubScreen(
    reminderSettings: ReminderSettings,
    isNotesSectionDone: (String) -> Boolean,
    onToggleNotesSection: (String) -> Unit,
    onToggleNotesTimer: () -> Unit
) {
    val palette = LocalPT3Palette.current
    var selectedCategory by remember { mutableStateOf("All") }
    val categories = listOf("All", "Chemistry", "Physics", "Maths")

    val totalDone = PT3NotesCatalog.count { isNotesSectionDone(it.id) }
    val totalSections = PT3NotesCatalog.size.coerceAtLeast(1)
    val notesProgress by animateProgressValue(totalDone.toFloat() / totalSections.toFloat())

    val filteredNotes = remember(selectedCategory) {
        if (selectedCategory == "All") PT3NotesCatalog
        else PT3NotesCatalog.filter { it.subjectCategory == selectedCategory }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("notes_checklist_subscreen"),
        contentPadding = PaddingValues(bottom = 125.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Notes Progress + In-App Countdown Timer Card
        item(key = "notes_overview_card") {
            val titleColor = if (palette.isDark) PT3White else PT3NearBlack
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(26.dp))
                    .background(palette.purpleCard)
                    .padding(20.dp)
                    .staggeredEntrance(0)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Section-Wise Notes Checklist",
                            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.ExtraBold),
                            color = titleColor
                        )
                        Text(
                            text = "$totalDone / $totalSections sections completed (+15 XP each)",
                            style = MaterialTheme.typography.bodyMedium,
                            color = palette.purpleOnCardText
                        )
                    }

                    // In-App Notes Countdown Timer Button
                    Row(
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(PT3NearBlack)
                            .pressScaleClick(onClick = onToggleNotesTimer)
                            .padding(horizontal = 12.dp, vertical = 8.dp)
                            .testTag("notes_timer_btn"),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Timer,
                            contentDescription = "Notes Timer",
                            tint = Color(0xFFFDE68A),
                            modifier = Modifier.size(16.dp)
                        )
                        val sec = reminderSettings.notesTimerRemainingSec
                        val timerText = if (reminderSettings.isNotesTimerRunning) {
                            "%02d:%02d".format(sec / 60, sec % 60)
                        } else {
                            "25m Timer"
                        }
                        Text(
                            text = timerText,
                            style = MaterialTheme.typography.labelLarge.copy(
                                color = PT3White,
                                fontWeight = FontWeight.ExtraBold
                            )
                        )
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(10.dp)
                        .clip(CircleShape)
                        .background(PT3White.copy(alpha = 0.5f))
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(notesProgress)
                            .height(10.dp)
                            .clip(CircleShape)
                            .background(titleColor)
                    )
                }
            }
        }

        // Category Filter Pills: All | Chemistry | Physics | Maths
        item(key = "notes_category_pills") {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .staggeredEntrance(1),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                categories.forEach { cat ->
                    val isSel = selectedCategory == cat
                    val bg by animatePillColor(if (isSel) palette.primaryBlue else palette.pillGrey)
                    val fg by animatePillColor(if (isSel) PT3White else palette.ink)
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(38.dp)
                            .clip(CircleShape)
                            .background(bg)
                            .pressScaleClick { selectedCategory = cat },
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = cat,
                            style = MaterialTheme.typography.labelLarge.copy(
                                color = fg,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 12.sp
                            )
                        )
                    }
                }
            }
        }

        itemsIndexed(
            items = filteredNotes,
            key = { _, spec -> spec.id }
        ) { index, spec ->
            val isDone = isNotesSectionDone(spec.id)
            NotesSectionRowCard(
                spec = spec,
                isDone = isDone,
                onToggle = { onToggleNotesSection(spec.id) },
                modifier = Modifier.staggeredEntrance(2 + (index % 5))
            )
        }
    }
}

@Composable
private fun NotesSectionRowCard(
    spec: NotesSectionSpec,
    isDone: Boolean,
    onToggle: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalPT3Palette.current
    val tickScale = rememberTickPopScale(checked = isDone)

    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .background(if (isDone) palette.pillGrey else palette.background)
            .border(1.dp, palette.borderGrey, RoundedCornerShape(20.dp))
            .pressScaleClick(onClick = onToggle)
            .padding(horizontal = 14.dp, vertical = 14.dp)
            .testTag("notes_row_${spec.id}"),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(28.dp)
                .graphicsLayer {
                    scaleX = tickScale
                    scaleY = tickScale
                }
                .clip(CircleShape)
                .background(if (isDone) palette.primaryBlue else Color.Transparent)
                .border(2.dp, if (isDone) palette.primaryBlue else palette.ink, CircleShape),
            contentAlignment = Alignment.Center
        ) {
            if (isDone) {
                Icon(
                    imageVector = Icons.Default.Check,
                    contentDescription = "Completed",
                    tint = PT3White,
                    modifier = Modifier.size(16.dp)
                )
            }
        }

        Spacer(modifier = Modifier.width(12.dp))

        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = spec.sectionTitle,
                style = MaterialTheme.typography.titleMedium.copy(
                    fontWeight = FontWeight.ExtraBold,
                    textDecoration = if (isDone) TextDecoration.LineThrough else TextDecoration.None
                ),
                color = if (isDone) palette.mutedText else palette.ink
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = "${spec.subjectCategory} • ${spec.chapterTitle}",
                style = MaterialTheme.typography.labelMedium,
                color = palette.subtleText
            )
        }

        Spacer(modifier = Modifier.width(8.dp))

        Box(
            modifier = Modifier
                .clip(CircleShape)
                .background(if (isDone) palette.greenSoft else palette.blueSoft)
                .padding(horizontal = 10.dp, vertical = 4.dp)
        ) {
            Text(
                text = if (isDone) "Done" else "+15 XP",
                style = MaterialTheme.typography.labelMedium.copy(
                    color = if (isDone) palette.greenSuccess else palette.primaryBlue,
                    fontWeight = FontWeight.ExtraBold
                )
            )
        }
    }
}
