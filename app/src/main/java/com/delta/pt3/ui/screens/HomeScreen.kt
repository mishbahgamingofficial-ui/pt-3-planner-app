package com.delta.pt3.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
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
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.AcUnit
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material.icons.filled.CardGiftcard
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.NotificationsNone
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Science
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Translate
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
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
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.delta.pt3.data.HinglishQuote
import com.delta.pt3.data.PlannerTask
import com.delta.pt3.data.ProfileState
import com.delta.pt3.data.ServerChapter
import com.delta.pt3.data.SubjectGroup
import com.delta.pt3.ui.DailyQuestStatus
import com.delta.pt3.practice.PracticeDayKind
import com.delta.pt3.practice.PracticeDaySpec
import com.delta.pt3.practice.PracticePlanCatalog
import com.delta.pt3.practice.PracticeUiSnapshot
import com.delta.pt3.ui.screens.PracticeTickItemRow
import com.delta.pt3.ui.animateProgressValue
import com.delta.pt3.ui.pressScaleClick
import com.delta.pt3.ui.rememberLevelUpScale
import com.delta.pt3.ui.rememberTickPopScale
import com.delta.pt3.ui.staggeredEntrance
import com.delta.pt3.ui.theme.LocalPT3Palette
import com.delta.pt3.ui.theme.PT3NearBlack
import com.delta.pt3.ui.theme.PT3White
import com.delta.pt3.R

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    studentName: String,
    profile: ProfileState,
    todayEarnedXp: Int,
    countdownDays: Int,
    pt3Chapters: List<ServerChapter>,
    todayTasks: List<PlannerTask>,
    checklistSearchQuery: String,
    dailyQuests: List<DailyQuestStatus>,
    dailyQuote: HinglishQuote,
    isChallengeDone: Boolean,
    isChestClaimed: Boolean,
    isRefreshing: Boolean,
    isSyncing: Boolean,
    levelUpCelebrationLevel: Int?,
    onPullToRefresh: () -> Unit,
    onSearchChecklistChange: (String) -> Unit,
    onShuffleQuoteClick: () -> Unit,
    onAddTaskToday: (String) -> Unit,
    onToggleTaskDone: (String) -> Unit,
    onDeleteTask: (String) -> Unit,
    onOpenFullPlanTasks: () -> Unit,
    onSubjectTileClick: (SubjectGroup) -> Unit,
    onSeeRevisionPlanClick: () -> Unit,
    journeyDoneCount: Int,
    journeyTotalCount: Int,
    journeyNextTitle: String,
    onOpenJourneyClick: () -> Unit,
    practiceSnapshot: PracticeUiSnapshot,
    onTogglePracticeTick: (itemId: String, day: PracticeDaySpec) -> Unit,
    onOpenPracticePlanClick: () -> Unit,
    onCompleteDailyChallenge: () -> Unit,
    onClaimRewardChest: () -> Unit,
    onDismissLevelUp: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalPT3Palette.current
    var quickTaskTitle by remember { mutableStateOf("") }

    val filteredTasks = remember(todayTasks, checklistSearchQuery) {
        if (checklistSearchQuery.isBlank()) {
            todayTasks
        } else {
            todayTasks.filter {
                it.title.contains(checklistSearchQuery, ignoreCase = true) ||
                    it.date.contains(checklistSearchQuery, ignoreCase = true)
            }
        }
    }

    val doneChaptersCount = pt3Chapters.count { it.done }
    val totalChaptersCount = pt3Chapters.size.coerceAtLeast(1) // Always 22
    val overallProgress = doneChaptersCount.toFloat() / totalChaptersCount.toFloat()

    PullToRefreshBox(
        isRefreshing = isRefreshing,
        onRefresh = onPullToRefresh,
        modifier = modifier
            .fillMaxSize()
            .background(palette.background)
            .testTag("home_pull_to_refresh")
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .testTag("home_screen_list"),
            contentPadding = PaddingValues(
                start = 20.dp,
                end = 20.dp,
                top = 12.dp,
                bottom = 125.dp
            ),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // 1. Greeting Header (Logo + "Hi, Mishbah" + Reactive Level/XP/Streak Flame/Stars/Freezes + Sync Bell)
            item(key = "greeting_header") {
                GreetingHeaderRow(
                    studentName = studentName.ifBlank { "Mishbah" },
                    profile = profile,
                    todayEarnedXp = todayEarnedXp,
                    isSyncing = isSyncing,
                    onRefreshClick = onPullToRefresh,
                    modifier = Modifier.staggeredEntrance(index = 0)
                )
            }

            // Level-Up Celebration Banner (Transform Scale + Alpha ONLY)
            if (levelUpCelebrationLevel != null) {
                item(key = "level_up_banner") {
                    LevelUpCelebrationCard(
                        newLevel = levelUpCelebrationLevel,
                        totalXp = profile.xp,
                        onDismiss = onDismissLevelUp
                    )
                }
            }

            // 2. Big Bold Headline "PT-3 Planner"
            item(key = "big_headline") {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .staggeredEntrance(index = 1)
                ) {
                    Text(
                        text = "PT-3 Planner",
                        style = MaterialTheme.typography.displayLarge.copy(
                            fontSize = 34.sp,
                            lineHeight = 40.sp,
                            fontWeight = FontWeight.ExtraBold
                        ),
                        color = palette.ink
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Class 10 PT-3 • Fri 4 & Sat 5 Dec 2026 • 22 Chapters",
                        style = MaterialTheme.typography.bodyMedium,
                        color = palette.subtleText
                    )
                }
            }

            // 2.5 Daily Hinglish Motivational Quote Card (rotates daily + tap to shuffle)
            item(key = "daily_motivational_quote") {
                DailyMotivationalQuoteCard(
                    quote = dailyQuote,
                    onShuffleClick = onShuffleQuoteClick,
                    modifier = Modifier.staggeredEntrance(index = 2)
                )
            }

            // 3. Pill Search Bar (filters today's checklist)
            item(key = "pill_search") {
                HomePillSearchBar(
                    query = checklistSearchQuery,
                    onQueryChange = onSearchChecklistChange,
                    placeholder = "Search today's checklist...",
                    modifier = Modifier.staggeredEntrance(index = 2)
                )
            }

            // 4. STEP 0 — AAJ KA FULL CHECKLIST (FIRST on Home per v1.4/v1.5 spec!)
            item(key = "step0_checklist_header") {
                val doneCount = todayTasks.count { it.done }
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .staggeredEntrance(index = 3),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .clip(CircleShape)
                                    .background(palette.primaryBlue)
                                    .padding(horizontal = 10.dp, vertical = 4.dp)
                            ) {
                                Text(
                                    text = "STEP 0",
                                    style = MaterialTheme.typography.labelMedium.copy(
                                        color = PT3White,
                                        fontWeight = FontWeight.ExtraBold
                                    )
                                )
                            }
                            Text(
                                text = "AAJ KA FULL CHECKLIST",
                                style = MaterialTheme.typography.labelLarge.copy(
                                    fontSize = 13.sp,
                                    letterSpacing = 0.7.sp,
                                    fontWeight = FontWeight.ExtraBold
                                ),
                                color = palette.ink
                            )
                        }

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .clip(CircleShape)
                                    .background(palette.pillGrey)
                                    .padding(horizontal = 10.dp, vertical = 4.dp)
                            ) {
                                Text(
                                    text = "$doneCount/${todayTasks.size} Done",
                                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.ExtraBold),
                                    color = palette.ink
                                )
                            }

                            Box(
                                modifier = Modifier
                                    .clip(CircleShape)
                                    .background(palette.blueSoft)
                                    .pressScaleClick(onClick = onOpenFullPlanTasks)
                                    .padding(horizontal = 10.dp, vertical = 4.dp)
                                    .testTag("open_plan_tasks_btn")
                            ) {
                                Text(
                                    text = "All Tasks →",
                                    style = MaterialTheme.typography.labelMedium.copy(
                                        color = palette.primaryBlue,
                                        fontWeight = FontWeight.ExtraBold
                                    )
                                )
                            }
                        }
                    }

                    // Inline Quick Add Task Row for Today
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .clip(CircleShape)
                            .background(palette.pillGrey)
                            .padding(start = 16.dp, end = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier.weight(1f),
                            contentAlignment = Alignment.CenterStart
                        ) {
                            if (quickTaskTitle.isEmpty()) {
                                Text(
                                    text = "Add task to today's checklist (+10 XP)...",
                                    style = MaterialTheme.typography.bodyMedium,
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
                                            onAddTaskToday(quickTaskTitle)
                                            quickTaskTitle = ""
                                        }
                                    }
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("home_quick_add_task_input")
                            )
                        }
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .clip(CircleShape)
                                .background(palette.primaryBlue)
                                .pressScaleClick {
                                    if (quickTaskTitle.isNotBlank()) {
                                        onAddTaskToday(quickTaskTitle)
                                        quickTaskTitle = ""
                                    }
                                }
                                .testTag("home_quick_add_task_btn"),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Add,
                                contentDescription = "Add Today Task",
                                tint = PT3White,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }
            }

            if (filteredTasks.isEmpty()) {
                item(key = "empty_checklist") {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(20.dp))
                            .background(palette.cardGrey)
                            .padding(18.dp)
                            .staggeredEntrance(index = 4),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = if (checklistSearchQuery.isNotBlank()) {
                                "No tasks match \"$checklistSearchQuery\""
                            } else {
                                "No tasks for today yet — add your first PT-3 task above!"
                            },
                            style = MaterialTheme.typography.bodyMedium,
                            color = palette.subtleText
                        )
                    }
                }
            } else {
                itemsIndexed(
                    items = filteredTasks,
                    key = { _, item -> "home_task_${item.id}" }
                ) { index, task ->
                    ChecklistTaskRowCard(
                        task = task,
                        onToggle = { onToggleTaskDone(task.id) },
                        onDelete = { onDeleteTask(task.id) },
                        modifier = Modifier.staggeredEntrance(index = 4 + (index % 4))
                    )
                }
            }

            // 5. PURPLE "Subjects" Card (#D8B4FE) with 4 Subject Tiles (Maths, Science, SST, Languages)
            item(key = "purple_subjects_card") {
                PurpleSubjectsCard(
                    chapters = pt3Chapters,
                    onSubjectTileClick = onSubjectTileClick,
                    modifier = Modifier.staggeredEntrance(index = 5)
                )
            }

            // 6. Divider with center pill (Dropbox demo: line + "420 Files • 6 Folder")
            item(key = "center_divider_pill") {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .staggeredEntrance(index = 6),
                    contentAlignment = Alignment.Center
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(1.dp)
                            .background(palette.borderGrey)
                    )
                    Box(
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(palette.pillGrey)
                            .border(
                                width = 1.dp,
                                color = palette.borderGrey,
                                shape = CircleShape
                            )
                            .padding(horizontal = 14.dp, vertical = 6.dp)
                    ) {
                        Text(
                            text = "${todayTasks.size} tasks • $doneChaptersCount/$totalChaptersCount chapters",
                            style = MaterialTheme.typography.labelMedium.copy(
                                fontWeight = FontWeight.ExtraBold
                            ),
                            color = palette.subtleText
                        )
                    }
                }
            }

            // 7. YELLOW "PT-3 Exam" Card (#FDE68A)
            item(key = "yellow_exam_card") {
                YellowPT3ExamCard(
                    countdownDays = countdownDays,
                    doneChapters = doneChaptersCount,
                    totalChapters = totalChaptersCount,
                    progress = overallProgress,
                    onSeeRevisionPlanClick = onSeeRevisionPlanClick,
                    modifier = Modifier.staggeredEntrance(index = 7)
                )
            }

            // 7.5 v1.6 — "Teri Journey" card: exam tak ka rasta (opens the map)
            item(key = "journey_home_card") {
                JourneyHomeCard(
                    doneCount = journeyDoneCount,
                    totalCount = journeyTotalCount,
                    nextTitle = journeyNextTitle,
                    onOpenClick = onOpenJourneyClick,
                    modifier = Modifier.staggeredEntrance(index = 7)
                )
            }

            // 7.6 v1.9 — "Speed + Writing" card (AI Studio v1.9): interactive
            // today ticks directly on Home + Mistake Notebook summary.
            item(key = "practice_home_card") {
                HomePracticePlanCard(
                    practiceSnapshot = practiceSnapshot,
                    onTogglePracticeTick = onTogglePracticeTick,
                    onOpenPracticePlanClick = onOpenPracticePlanClick,
                    modifier = Modifier.staggeredEntrance(index = 7)
                )
            }

            // 8. Daily Challenge Hero Card (+10 XP auto-awarded bonus)
            item(key = "daily_challenge_card") {
                DailyChallengeHeroCard(
                    isCompleted = isChallengeDone,
                    onActionClick = onCompleteDailyChallenge,
                    modifier = Modifier.staggeredEntrance(index = 8)
                )
            }

            // 9. Daily Quests + Animated XP Progress Ring + Reward Chest (+25 Stars)
            item(key = "daily_quests_and_chest") {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .staggeredEntrance(index = 9),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    DailyQuestsAndGoalRingCard(
                        dailyEarnedXp = todayEarnedXp,
                        dailyTargetXp = profile.goalXp,
                        totalXp = profile.xp,
                        level = profile.level,
                        quests = dailyQuests
                    )
                    RewardChestCard(
                        isUnlocked = dailyQuests.all { it.isDone },
                        isClaimed = isChestClaimed,
                        currentStars = profile.stars,
                        onClaimClick = onClaimRewardChest
                    )
                }
            }
        }
    }
}

@Composable
private fun GreetingHeaderRow(
    studentName: String,
    profile: ProfileState,
    todayEarnedXp: Int,
    isSyncing: Boolean,
    onRefreshClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalPT3Palette.current
    val levelScale = rememberLevelUpScale(triggerKey = profile.level)
    val streakFlameScale = rememberLevelUpScale(triggerKey = profile.streak * 1000 + todayEarnedXp)
    val xpPillScale = rememberLevelUpScale(triggerKey = profile.xp)

    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.weight(1f)
        ) {
            // 3. Home header: small version of the supplied app logo as the app branding
            Box(
                modifier = Modifier
                    .size(50.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(Color(0xFFFFFDF6))
                    .border(1.dp, palette.borderGrey, RoundedCornerShape(16.dp))
                    .padding(3.dp)
                    .testTag("home_header_logo"),
                contentAlignment = Alignment.Center
            ) {
                Image(
                    painter = painterResource(id = R.drawable.app_logo_score),
                    contentDescription = "Score 95+ in Exams Branding",
                    contentScale = ContentScale.Fit,
                    modifier = Modifier.fillMaxSize()
                )
            }

            Column {
                Text(
                    text = "Hi, $studentName",
                    style = MaterialTheme.typography.titleLarge.copy(
                        fontSize = 18.sp,
                        fontWeight = FontWeight.ExtraBold
                    ),
                    color = palette.ink
                )
                Spacer(modifier = Modifier.height(4.dp))
                Row(
                    horizontalArrangement = Arrangement.spacedBy(5.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Level badge with level-up pop scale
                    Box(
                        modifier = Modifier
                            .graphicsLayer {
                                scaleX = levelScale
                                scaleY = levelScale
                            }
                            .clip(CircleShape)
                            .background(palette.blueSoft)
                            .padding(horizontal = 8.dp, vertical = 3.dp)
                    ) {
                        Text(
                            text = "Lv.${profile.level}",
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.ExtraBold),
                            color = palette.primaryBlue
                        )
                    }

                    // XP badge with reactive pop
                    Box(
                        modifier = Modifier.graphicsLayer {
                            scaleX = xpPillScale
                            scaleY = xpPillScale
                        }
                    ) {
                        MiniStatPill(
                            text = "${profile.xp} XP",
                            bgColor = palette.pillGrey,
                            textColor = palette.ink
                        )
                    }

                    // Reactive Streak Flame badge (pops on progress + highlights when studied today)
                    Row(
                        modifier = Modifier
                            .graphicsLayer {
                                scaleX = streakFlameScale
                                scaleY = streakFlameScale
                            }
                            .clip(CircleShape)
                            .background(if (todayEarnedXp > 0) palette.orangeStreak else palette.orangeSoft)
                            .padding(horizontal = 7.dp, vertical = 3.dp)
                            .testTag("header_streak_flame_badge"),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.LocalFireDepartment,
                            contentDescription = "Streak Flame",
                            tint = if (todayEarnedXp > 0) PT3White else palette.orangeStreak,
                            modifier = Modifier.size(13.dp)
                        )
                        Spacer(modifier = Modifier.width(2.dp))
                        Text(
                            text = "${profile.streak}d",
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.ExtraBold),
                            color = if (todayEarnedXp > 0) PT3White else palette.orangeStreak
                        )
                    }

                    // Stars badge
                    Row(
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(palette.yellowTile)
                            .padding(horizontal = 7.dp, vertical = 3.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.Star,
                            contentDescription = "Stars",
                            tint = palette.yellowOnCardText,
                            modifier = Modifier.size(12.dp)
                        )
                        Spacer(modifier = Modifier.width(2.dp))
                        Text(
                            text = "${profile.stars}",
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.ExtraBold),
                            color = palette.yellowOnCardText
                        )
                    }

                    if (profile.freezes > 0) {
                        Row(
                            modifier = Modifier
                                .clip(CircleShape)
                                .background(palette.blueSoft)
                                .padding(horizontal = 6.dp, vertical = 3.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Default.AcUnit,
                                contentDescription = "Freezes",
                                tint = palette.primaryBlue,
                                modifier = Modifier.size(11.dp)
                            )
                            Text(
                                text = "${profile.freezes}",
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.ExtraBold),
                                color = palette.primaryBlue
                            )
                        }
                    }
                }
            }
        }

        // Sync / Bell Circle Button
        Box(
            modifier = Modifier
                .size(48.dp)
                .clip(CircleShape)
                .background(palette.pillGrey)
                .pressScaleClick(onClick = onRefreshClick)
                .testTag("home_sync_bell_button"),
            contentAlignment = Alignment.Center
        ) {
            if (isSyncing) {
                CircularProgressIndicator(
                    color = palette.primaryBlue,
                    strokeWidth = 2.dp,
                    modifier = Modifier.size(20.dp)
                )
            } else {
                Icon(
                    imageVector = Icons.Default.Refresh,
                    contentDescription = "Sync now",
                    tint = palette.ink,
                    modifier = Modifier.size(20.dp)
                )
            }
        }
    }
}

@Composable
private fun DailyMotivationalQuoteCard(
    quote: HinglishQuote,
    onShuffleClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalPT3Palette.current
    val popScale = rememberLevelUpScale(triggerKey = quote.quote.hashCode())

    Column(
        modifier = modifier
            .fillMaxWidth()
            .graphicsLayer {
                scaleX = popScale
                scaleY = popScale
            }
            .clip(RoundedCornerShape(24.dp))
            .background(palette.yellowCard)
            .border(1.dp, palette.borderGrey, RoundedCornerShape(24.dp))
            .pressScaleClick(onClick = onShuffleClick)
            .padding(18.dp)
            .testTag("daily_motivational_quote_card")
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Box(
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(PT3NearBlack)
                        .padding(horizontal = 10.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = "AAJ KA MOTIVATION 🔥",
                        style = MaterialTheme.typography.labelMedium.copy(
                            color = Color(0xFFFDE68A),
                            fontWeight = FontWeight.ExtraBold
                        )
                    )
                }
                Text(
                    text = quote.tag,
                    style = MaterialTheme.typography.labelMedium.copy(
                        color = palette.yellowOnCardText,
                        fontWeight = FontWeight.Bold
                    )
                )
            }

            Box(
                modifier = Modifier
                    .clip(CircleShape)
                    .background(PT3White)
                    .padding(horizontal = 10.dp, vertical = 4.dp)
                    .testTag("shuffle_quote_button")
            ) {
                Text(
                    text = "Next Quote ↻",
                    style = MaterialTheme.typography.labelMedium.copy(
                        color = PT3NearBlack,
                        fontWeight = FontWeight.ExtraBold
                    )
                )
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        Text(
            text = "“${quote.quote}”",
            style = MaterialTheme.typography.titleMedium.copy(
                fontSize = 16.sp,
                lineHeight = 22.sp,
                fontWeight = FontWeight.ExtraBold,
                color = if (palette.isDark) PT3White else PT3NearBlack
            )
        )

        Spacer(modifier = Modifier.height(6.dp))

        Text(
            text = quote.subtext,
            style = MaterialTheme.typography.bodyMedium.copy(
                color = palette.yellowOnCardText,
                fontWeight = FontWeight.SemiBold
            )
        )
    }
}

@Composable
private fun LevelUpCelebrationCard(
    newLevel: Int,
    totalXp: Int,
    onDismiss: () -> Unit
) {
    val palette = LocalPT3Palette.current
    val popScale = rememberLevelUpScale(triggerKey = newLevel)

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .graphicsLayer {
                scaleX = popScale
                scaleY = popScale
            }
            .clip(RoundedCornerShape(24.dp))
            .background(palette.primaryBlue)
            .pressScaleClick(onClick = onDismiss)
            .padding(18.dp)
            .testTag("level_up_celebration_card"),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.weight(1f)
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(CircleShape)
                    .background(PT3NearBlack),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.EmojiEvents,
                    contentDescription = "Level Up",
                    tint = Color(0xFFFDE68A),
                    modifier = Modifier.size(24.dp)
                )
            }
            Column {
                Text(
                    text = "LEVEL UP! You reached Level $newLevel",
                    style = MaterialTheme.typography.titleMedium.copy(
                        color = PT3White,
                        fontWeight = FontWeight.ExtraBold
                    )
                )
                Text(
                    text = "$totalXp total XP • Next level at ${newLevel * 100} XP",
                    style = MaterialTheme.typography.bodyMedium.copy(color = PT3White.copy(alpha = 0.85f))
                )
            }
        }
        Icon(
            imageVector = Icons.Default.Close,
            contentDescription = "Dismiss Level Up",
            tint = PT3White,
            modifier = Modifier.size(20.dp)
        )
    }
}

@Composable
private fun MiniStatPill(
    text: String,
    bgColor: Color,
    textColor: Color
) {
    Box(
        modifier = Modifier
            .clip(CircleShape)
            .background(bgColor)
            .padding(horizontal = 8.dp, vertical = 3.dp)
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.ExtraBold),
            color = textColor
        )
    }
}

@Composable
fun HomePillSearchBar(
    query: String,
    onQueryChange: (String) -> Unit,
    placeholder: String,
    modifier: Modifier = Modifier
) {
    val palette = LocalPT3Palette.current

    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(52.dp)
            .clip(CircleShape)
            .background(palette.pillGrey)
            .padding(horizontal = 18.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = Icons.Default.Search,
            contentDescription = "Search",
            tint = palette.subtleText,
            modifier = Modifier.size(20.dp)
        )
        Spacer(modifier = Modifier.width(12.dp))
        Box(
            modifier = Modifier.weight(1f),
            contentAlignment = Alignment.CenterStart
        ) {
            if (query.isEmpty()) {
                Text(
                    text = placeholder,
                    style = MaterialTheme.typography.bodyLarge,
                    color = palette.mutedText
                )
            }
            BasicTextField(
                value = query,
                onValueChange = onQueryChange,
                singleLine = true,
                textStyle = MaterialTheme.typography.bodyLarge.copy(color = palette.ink),
                cursorBrush = SolidColor(palette.primaryBlue),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("pill_search_input")
            )
        }
        if (query.isNotEmpty()) {
            Box(
                modifier = Modifier
                    .size(28.dp)
                    .clip(CircleShape)
                    .background(palette.borderGrey)
                    .pressScaleClick { onQueryChange("") },
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Close,
                    contentDescription = "Clear search",
                    tint = palette.ink,
                    modifier = Modifier.size(16.dp)
                )
            }
        }
    }
}

@Composable
private fun ChecklistTaskRowCard(
    task: PlannerTask,
    onToggle: () -> Unit,
    onDelete: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalPT3Palette.current
    val tickScale = rememberTickPopScale(checked = task.done)

    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .background(if (task.done) palette.pillGrey else palette.background)
            .border(
                width = 1.dp,
                color = if (task.done) palette.borderGrey else palette.ink.copy(alpha = 0.14f),
                shape = RoundedCornerShape(20.dp)
            )
            .pressScaleClick(onClick = onToggle)
            .padding(horizontal = 14.dp, vertical = 13.dp)
            .testTag("checklist_row_${task.id}"),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Tick Circle with Spring Pop
        Box(
            modifier = Modifier
                .size(28.dp)
                .graphicsLayer {
                    scaleX = tickScale
                    scaleY = tickScale
                }
                .clip(CircleShape)
                .background(if (task.done) palette.primaryBlue else Color.Transparent)
                .border(
                    width = 2.dp,
                    color = if (task.done) palette.primaryBlue else palette.ink,
                    shape = CircleShape
                ),
            contentAlignment = Alignment.Center
        ) {
            if (task.done) {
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
                text = task.title,
                style = MaterialTheme.typography.titleMedium.copy(
                    textDecoration = if (task.done) TextDecoration.LineThrough else TextDecoration.None
                ),
                color = if (task.done) palette.mutedText else palette.ink,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = "${task.date.ifBlank { "Today" }} • +10 XP",
                style = MaterialTheme.typography.labelMedium,
                color = palette.subtleText
            )
        }

        Spacer(modifier = Modifier.width(8.dp))

        Box(
            modifier = Modifier
                .clip(CircleShape)
                .background(if (task.done) palette.greenSoft else palette.blueSoft)
                .padding(horizontal = 9.dp, vertical = 4.dp)
        ) {
            Text(
                text = if (task.done) "Done" else "+10 XP",
                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.ExtraBold),
                color = if (task.done) palette.greenSuccess else palette.primaryBlue
            )
        }

        Spacer(modifier = Modifier.width(6.dp))

        Box(
            modifier = Modifier
                .size(32.dp)
                .clip(CircleShape)
                .pressScaleClick(onClick = onDelete)
                .testTag("delete_task_${task.id}"),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Default.DeleteOutline,
                contentDescription = "Delete Task",
                tint = palette.subtleText,
                modifier = Modifier.size(18.dp)
            )
        }
    }
}

@Composable
private fun PurpleSubjectsCard(
    chapters: List<ServerChapter>,
    onSubjectTileClick: (SubjectGroup) -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalPT3Palette.current
    val mathsChapters = chapters.filter { it.subjectGroup == SubjectGroup.MATHS }
    val scienceChapters = chapters.filter { it.subjectGroup == SubjectGroup.SCIENCE }
    val sstChapters = chapters.filter { it.subjectGroup == SubjectGroup.SST }
    val langChapters = chapters.filter { it.subjectGroup == SubjectGroup.LANGUAGES }
    val cardTextColor = if (palette.isDark) PT3White else PT3NearBlack

    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(28.dp))
            .background(palette.purpleCard)
            .padding(20.dp)
            .testTag("purple_subjects_card")
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = "Subjects",
                    style = MaterialTheme.typography.headlineMedium.copy(
                        fontSize = 22.sp,
                        fontWeight = FontWeight.ExtraBold
                    ),
                    color = cardTextColor
                )
                Text(
                    text = "22 PT-3 chapters across 4 subject groups",
                    style = MaterialTheme.typography.bodyMedium,
                    color = palette.purpleOnCardText
                )
            }
            Box(
                modifier = Modifier
                    .clip(CircleShape)
                    .background(PT3NearBlack)
                    .padding(horizontal = 12.dp, vertical = 6.dp)
            ) {
                val totalDone = chapters.count { it.done }
                Text(
                    text = "$totalDone/${chapters.size} Ch",
                    style = MaterialTheme.typography.labelLarge.copy(color = PT3White)
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            SubjectTileItem(
                title = "Maths",
                doneCount = mathsChapters.count { it.done },
                totalCount = mathsChapters.size,
                icon = Icons.Default.Calculate,
                onClick = { onSubjectTileClick(SubjectGroup.MATHS) },
                modifier = Modifier.weight(1f)
            )
            SubjectTileItem(
                title = "Science",
                doneCount = scienceChapters.count { it.done },
                totalCount = scienceChapters.size,
                icon = Icons.Default.Science,
                onClick = { onSubjectTileClick(SubjectGroup.SCIENCE) },
                modifier = Modifier.weight(1f)
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            SubjectTileItem(
                title = "SST",
                doneCount = sstChapters.count { it.done },
                totalCount = sstChapters.size,
                icon = Icons.Default.Public,
                onClick = { onSubjectTileClick(SubjectGroup.SST) },
                modifier = Modifier.weight(1f)
            )
            SubjectTileItem(
                title = "Languages",
                doneCount = langChapters.count { it.done },
                totalCount = langChapters.size,
                icon = Icons.Default.Translate,
                onClick = { onSubjectTileClick(SubjectGroup.LANGUAGES) },
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
private fun SubjectTileItem(
    title: String,
    doneCount: Int,
    totalCount: Int,
    icon: ImageVector,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalPT3Palette.current
    val progress by animateProgressValue(
        if (totalCount > 0) doneCount.toFloat() / totalCount.toFloat() else 0f
    )
    val tileTextColor = if (palette.isDark) PT3White else PT3NearBlack

    Column(
        modifier = modifier
            .clip(RoundedCornerShape(20.dp))
            .background(palette.purpleTile)
            .pressScaleClick(onClick = onClick)
            .padding(14.dp)
            .testTag("subject_tile_$title")
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(34.dp)
                    .clip(CircleShape)
                    .background(PT3White),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = title,
                    tint = PT3NearBlack,
                    modifier = Modifier.size(18.dp)
                )
            }

            Box(
                modifier = Modifier
                    .clip(CircleShape)
                    .background(PT3White)
                    .padding(horizontal = 9.dp, vertical = 4.dp)
            ) {
                Text(
                    text = "$doneCount/$totalCount",
                    style = MaterialTheme.typography.labelMedium.copy(
                        fontWeight = FontWeight.ExtraBold,
                        color = PT3NearBlack
                    )
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium.copy(
                fontSize = 16.sp,
                fontWeight = FontWeight.ExtraBold
            ),
            color = tileTextColor
        )

        Spacer(modifier = Modifier.height(8.dp))

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(6.dp)
                .clip(CircleShape)
                .background(PT3White.copy(alpha = 0.5f))
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(progress)
                    .height(6.dp)
                    .clip(CircleShape)
                    .background(tileTextColor)
            )
        }
    }
}

@Composable
private fun YellowPT3ExamCard(
    countdownDays: Int,
    doneChapters: Int,
    totalChapters: Int,
    progress: Float,
    onSeeRevisionPlanClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalPT3Palette.current
    val animatedProgress by animateProgressValue(progress)
    val percentInt = (animatedProgress * 100).toInt()
    val cardTitleColor = if (palette.isDark) PT3White else PT3NearBlack

    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(28.dp))
            .background(palette.yellowCard)
            .padding(20.dp)
            .testTag("yellow_exam_card")
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Top
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "PT-3 Exam",
                    style = MaterialTheme.typography.headlineMedium.copy(
                        fontSize = 22.sp,
                        fontWeight = FontWeight.ExtraBold
                    ),
                    color = cardTitleColor
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = "Fri 4 – Sat 5 Dec 2026 • 22 PT-3 Chapters",
                    style = MaterialTheme.typography.bodyMedium,
                    color = palette.yellowOnCardText
                )
            }

            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(16.dp))
                    .background(PT3NearBlack)
                    .padding(horizontal = 12.dp, vertical = 8.dp)
            ) {
                Text(
                    text = "$countdownDays Days Left",
                    style = MaterialTheme.typography.labelLarge.copy(
                        color = Color(0xFFFDE68A),
                        fontWeight = FontWeight.ExtraBold
                    )
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Chapters Done: $doneChapters of $totalChapters",
                style = MaterialTheme.typography.labelLarge,
                color = cardTitleColor
            )
            Text(
                text = "$percentInt%",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                color = cardTitleColor
            )
        }

        Spacer(modifier = Modifier.height(8.dp))

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(10.dp)
                .clip(CircleShape)
                .background(palette.yellowTile)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(animatedProgress)
                    .height(10.dp)
                    .clip(CircleShape)
                    .background(cardTitleColor)
            )
        }

        Spacer(modifier = Modifier.height(18.dp))

        // "See Revision Plan" White Pill Button with Black Arrow
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(50.dp)
                .clip(CircleShape)
                .background(PT3White)
                .pressScaleClick(onClick = onSeeRevisionPlanClick)
                .padding(horizontal = 20.dp)
                .testTag("see_revision_plan_button"),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "See Revision Plan",
                style = MaterialTheme.typography.titleMedium.copy(
                    fontWeight = FontWeight.ExtraBold,
                    color = PT3NearBlack
                )
            )
            Box(
                modifier = Modifier
                    .size(32.dp)
                    .clip(CircleShape)
                    .background(PT3NearBlack),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                    contentDescription = "See Revision Plan",
                    tint = PT3White,
                    modifier = Modifier.size(16.dp)
                )
            }
        }
    }
}

@Composable
private fun JourneyHomeCard(
    doneCount: Int,
    totalCount: Int,
    nextTitle: String,
    onOpenClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalPT3Palette.current
    val progress by animateProgressValue(
        if (totalCount > 0) doneCount.toFloat() / totalCount.toFloat() else 0f
    )

    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(28.dp))
            .background(palette.primaryBlue)
            .pressScaleClick(onClick = onOpenClick)
            .padding(20.dp)
            .testTag("journey_home_card")
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.weight(1f)
            ) {
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(PT3White)
                        .padding(6.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.ic_logo_plane_mark),
                        contentDescription = "Paper plane — your journey",
                        contentScale = ContentScale.Fit,
                        modifier = Modifier.fillMaxSize()
                    )
                }
                Column {
                    Text(
                        text = "Teri Journey 🗺️",
                        style = MaterialTheme.typography.headlineMedium.copy(
                            fontSize = 22.sp,
                            fontWeight = FontWeight.ExtraBold
                        ),
                        color = PT3White
                    )
                    Text(
                        text = "Exam tak ka rasta",
                        style = MaterialTheme.typography.bodyMedium,
                        color = PT3White.copy(alpha = 0.85f)
                    )
                }
            }
            Box(
                modifier = Modifier
                    .clip(CircleShape)
                    .background(PT3White)
                    .padding(horizontal = 12.dp, vertical = 7.dp)
            ) {
                Text(
                    text = "Map dekho →",
                    style = MaterialTheme.typography.labelLarge.copy(
                        color = palette.primaryBlue,
                        fontWeight = FontWeight.ExtraBold
                    )
                )
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "$doneCount/$totalCount stops complete",
                style = MaterialTheme.typography.labelLarge,
                color = PT3White
            )
            Text(
                text = "Agle stop: $nextTitle",
                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.ExtraBold),
                color = PT3White
            )
        }

        Spacer(modifier = Modifier.height(8.dp))

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(10.dp)
                .clip(CircleShape)
                .background(PT3White.copy(alpha = 0.35f))
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(progress)
                    .height(10.dp)
                    .clip(CircleShape)
                    .background(PT3White)
            )
        }
    }
}

@Composable
private fun HomePracticePlanCard(
    practiceSnapshot: PracticeUiSnapshot,
    onTogglePracticeTick: (itemId: String, day: PracticeDaySpec) -> Unit,
    onOpenPracticePlanClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalPT3Palette.current
    val activeDay = remember(practiceSnapshot) { practiceSnapshot.activeHomePracticeDay() }
    val isActiveDayDone = practiceSnapshot.isDayComplete(activeDay)
    val animatedProgress by animateProgressValue(practiceSnapshot.progressFraction)
    val progressBadgeScale = rememberLevelUpScale(triggerKey = practiceSnapshot.completedDaysCount)
    val titleColor = if (palette.isDark) PT3White else PT3NearBlack

    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(24.dp))
            .background(palette.yellowCard)
            .border(
                width = if (palette.isDark) 1.dp else 0.dp,
                color = if (palette.isDark) palette.borderGrey else Color.Transparent,
                shape = RoundedCornerShape(24.dp)
            )
            .padding(20.dp)
            .testTag("home_practice_plan_card"),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Header Row: Tag + Title + "X/13 din done" badge
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Top
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(PT3NearBlack)
                            .padding(horizontal = 10.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = "27 NOV – 15 DEC • PRACTICE PLAN",
                            style = MaterialTheme.typography.labelSmall.copy(
                                color = Color(0xFFFDE68A),
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 10.sp
                            )
                        )
                    }
                }
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "Maths Speed + Hindi Writing",
                    style = MaterialTheme.typography.headlineSmall.copy(
                        fontSize = 22.sp,
                        lineHeight = 27.sp,
                        fontWeight = FontWeight.ExtraBold
                    ),
                    color = titleColor
                )
            }

            Spacer(modifier = Modifier.width(8.dp))

            Box(
                modifier = Modifier
                    .graphicsLayer {
                        scaleX = progressBadgeScale
                        scaleY = progressBadgeScale
                    }
                    .clip(CircleShape)
                    .background(palette.primaryBlue)
                    .padding(horizontal = 13.dp, vertical = 7.dp)
            ) {
                Text(
                    text = "${practiceSnapshot.completedDaysCount}/13 din done",
                    style = MaterialTheme.typography.labelLarge.copy(
                        color = PT3White,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 12.sp
                    )
                )
            }
        }

        // Playful Hinglish microcopy
        Text(
            text = PracticePlanCatalog.HEADER_TAGLINE,
            style = MaterialTheme.typography.bodyMedium.copy(
                fontWeight = FontWeight.SemiBold,
                lineHeight = 19.sp
            ),
            color = palette.yellowOnCardText
        )

        // Smooth Animated Progress Bar
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(10.dp)
                .clip(CircleShape)
                .background(if (palette.isDark) Color(0xFF18181B) else PT3White)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(animatedProgress.coerceAtLeast(0.05f))
                    .height(10.dp)
                    .clip(CircleShape)
                    .background(palette.primaryBlue)
            )
        }

        // Today's / Active Day Interactive Drill Section directly on Home
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(18.dp))
                .background(if (palette.isDark) Color(0xFF18181B) else PT3White)
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(palette.purpleCard)
                            .padding(horizontal = 10.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = "${activeDay.dateLabel} ${activeDay.dayOfWeekLabel}",
                            style = MaterialTheme.typography.labelMedium.copy(
                                color = PT3NearBlack,
                                fontWeight = FontWeight.ExtraBold
                            )
                        )
                    }
                    Text(
                        text = if (activeDay.isTickable) "Active Practice Target" else "Exam Mode Status",
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                        color = palette.subtleText
                    )
                }

                if (activeDay.isTickable) {
                    val doneCount = activeDay.items.count { practiceSnapshot.isItemTicked(it.id) }
                    Box(
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(if (isActiveDayDone) palette.greenSuccess else palette.pillGrey)
                            .padding(horizontal = 10.dp, vertical = 3.dp)
                    ) {
                        Text(
                            text = if (isActiveDayDone) "DIN DONE 🔥" else "$doneCount/${activeDay.items.size} Ticked",
                            style = MaterialTheme.typography.labelSmall.copy(
                                color = if (isActiveDayDone) PT3White else palette.ink,
                                fontWeight = FontWeight.ExtraBold
                            )
                        )
                    }
                }
            }

            if (activeDay.kind == PracticeDayKind.EXAM_STATUS_ONLY) {
                Text(
                    text = activeDay.statusTitle,
                    style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.ExtraBold),
                    color = palette.ink
                )
                Text(
                    text = activeDay.encouragingLine,
                    style = MaterialTheme.typography.bodySmall,
                    color = palette.subtleText
                )
            } else {
                activeDay.items.forEach { itemSpec ->
                    PracticeTickItemRow(
                        item = itemSpec,
                        isTicked = practiceSnapshot.isItemTicked(itemSpec.id),
                        isBigSpeedRun = activeDay.kind == PracticeDayKind.SPEED_RUN_SINGLE,
                        onToggle = { onTogglePracticeTick(itemSpec.id, activeDay) }
                    )
                }
            }
        }

        // Bottom CTA Row: Mistake Notebook summary + Open Full Practice Screen button
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Mistakes: ${practiceSnapshot.resolvedMistakesCount}/${practiceSnapshot.mistakes.size} fixed",
                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.ExtraBold),
                color = titleColor
            )

            Row(
                modifier = Modifier
                    .clip(CircleShape)
                    .background(PT3NearBlack)
                    .pressScaleClick(onClick = onOpenPracticePlanClick)
                    .padding(horizontal = 16.dp, vertical = 10.dp)
                    .testTag("open_practice_plan_screen_btn"),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    text = "Full Practice + Mistakes",
                    style = MaterialTheme.typography.labelLarge.copy(
                        color = PT3White,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 12.sp
                    )
                )
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                    contentDescription = "Open Practice Plan",
                    tint = Color(0xFFFDE68A),
                    modifier = Modifier.size(16.dp)
                )
            }
        }
    }
}

@Composable
private fun DailyChallengeHeroCard(
    isCompleted: Boolean,
    onActionClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalPT3Palette.current

    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(24.dp))
            .background(PT3NearBlack)
            .border(
                width = if (palette.isDark) 1.dp else 0.dp,
                color = if (palette.isDark) palette.borderGrey else Color.Transparent,
                shape = RoundedCornerShape(24.dp)
            )
            .padding(20.dp)
            .testTag("daily_challenge_card")
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(32.dp)
                        .clip(CircleShape)
                        .background(palette.primaryBlue),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Bolt,
                        contentDescription = "Daily Challenge",
                        tint = PT3White,
                        modifier = Modifier.size(18.dp)
                    )
                }
                Text(
                    text = "DAILY CHALLENGE",
                    style = MaterialTheme.typography.labelLarge.copy(
                        color = Color(0xFFFDE68A),
                        letterSpacing = 0.8.sp
                    )
                )
            }

            Box(
                modifier = Modifier
                    .clip(CircleShape)
                    .background(PT3White.copy(alpha = 0.14f))
                    .padding(horizontal = 10.dp, vertical = 4.dp)
            ) {
                Text(
                    text = "+10 XP Bonus",
                    style = MaterialTheme.typography.labelMedium.copy(
                        color = PT3White,
                        fontWeight = FontWeight.ExtraBold
                    )
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        Text(
            text = "PT-3 High-Yield Sprint: Complete 1 Lecture + 1 Checklist Task Today",
            style = MaterialTheme.typography.titleLarge.copy(
                color = PT3White,
                fontWeight = FontWeight.ExtraBold
            )
        )

        Spacer(modifier = Modifier.height(6.dp))

        Text(
            text = "Auto-awarded when you hit 20 XP today, or tap below after finishing your sprint.",
            style = MaterialTheme.typography.bodyMedium.copy(color = Color(0xFFD4D4D8))
        )

        Spacer(modifier = Modifier.height(16.dp))

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
                .clip(CircleShape)
                .background(if (isCompleted) palette.greenSuccess else palette.primaryBlue)
                .pressScaleClick(onClick = onActionClick)
                .testTag("daily_challenge_button"),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = if (isCompleted) "Daily Challenge Awarded ✓ (+10 XP)" else "Claim Daily Challenge (+10 XP)",
                style = MaterialTheme.typography.titleMedium.copy(
                    color = PT3White,
                    fontWeight = FontWeight.ExtraBold
                )
            )
        }
    }
}

@Composable
private fun DailyQuestsAndGoalRingCard(
    dailyEarnedXp: Int,
    dailyTargetXp: Int,
    totalXp: Int,
    level: Int,
    quests: List<DailyQuestStatus>,
    modifier: Modifier = Modifier
) {
    val palette = LocalPT3Palette.current
    val dailyRingProgress by animateProgressValue(
        if (dailyTargetXp > 0) dailyEarnedXp.toFloat() / dailyTargetXp.toFloat() else 0f
    )
    val levelProgress by animateProgressValue((totalXp % 100) / 100f)
    val ringPopScale = rememberLevelUpScale(triggerKey = dailyEarnedXp * 100 + totalXp)
    val isDailyGoalReached = dailyEarnedXp >= dailyTargetXp && dailyTargetXp > 0

    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(24.dp))
            .background(palette.cardGrey)
            .padding(20.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = if (isDailyGoalReached) "Daily Goal Crushed! 🔥" else "Daily Quests & XP Ring",
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.ExtraBold),
                    color = palette.ink
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = "$dailyEarnedXp / $dailyTargetXp XP today • Lv.$level (${totalXp % 100}/100 XP)",
                    style = MaterialTheme.typography.bodyMedium,
                    color = palette.subtleText
                )
            }

            // Dual Animated XP Progress Ring (Outer = Daily Goal XP, Inner = Level XP)
            Box(
                modifier = Modifier
                    .size(68.dp)
                    .graphicsLayer {
                        scaleX = ringPopScale
                        scaleY = ringPopScale
                    }
                    .testTag("home_animated_xp_ring"),
                contentAlignment = Alignment.Center
            ) {
                val trackColor = palette.borderGrey
                val primaryColor = if (isDailyGoalReached) palette.greenSuccess else palette.primaryBlue
                val purpleColor = palette.purpleAccent
                Canvas(modifier = Modifier.size(62.dp)) {
                    // Outer ring: Daily Goal
                    drawArc(
                        color = trackColor,
                        startAngle = -90f,
                        sweepAngle = 360f,
                        useCenter = false,
                        style = Stroke(width = 6.dp.toPx(), cap = StrokeCap.Round)
                    )
                    drawArc(
                        color = primaryColor,
                        startAngle = -90f,
                        sweepAngle = 360f * dailyRingProgress,
                        useCenter = false,
                        style = Stroke(width = 6.dp.toPx(), cap = StrokeCap.Round)
                    )
                }
                Canvas(modifier = Modifier.size(46.dp)) {
                    // Inner ring: Level progress (floor(XP/100)+1)
                    drawArc(
                        color = trackColor.copy(alpha = 0.5f),
                        startAngle = -90f,
                        sweepAngle = 360f,
                        useCenter = false,
                        style = Stroke(width = 4.dp.toPx(), cap = StrokeCap.Round)
                    )
                    drawArc(
                        color = purpleColor,
                        startAngle = -90f,
                        sweepAngle = 360f * levelProgress,
                        useCenter = false,
                        style = Stroke(width = 4.dp.toPx(), cap = StrokeCap.Round)
                    )
                }
                Text(
                    text = "${(dailyRingProgress * 100).toInt()}%",
                    style = MaterialTheme.typography.labelLarge.copy(
                        fontSize = 11.sp,
                        fontWeight = FontWeight.ExtraBold
                    ),
                    color = if (isDailyGoalReached) palette.greenSuccess else palette.ink
                )
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        quests.forEach { quest ->
            val qProgress by animateProgressValue(
                quest.progress.toFloat() / quest.target.coerceAtLeast(1).toFloat()
            )
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 6.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(
                            imageVector = if (quest.isDone) Icons.Default.Check else Icons.Default.EmojiEvents,
                            contentDescription = quest.title,
                            tint = if (quest.isDone) palette.greenSuccess else palette.primaryBlue,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = quest.title,
                            style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Bold),
                            color = palette.ink
                        )
                    }
                    Text(
                        text = "${quest.progress}/${quest.target}",
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.ExtraBold),
                        color = if (quest.isDone) palette.greenSuccess else palette.subtleText
                    )
                }
                Spacer(modifier = Modifier.height(6.dp))
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(6.dp)
                        .clip(CircleShape)
                        .background(palette.background)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(qProgress)
                            .height(6.dp)
                            .clip(CircleShape)
                            .background(if (quest.isDone) palette.greenSuccess else palette.primaryBlue)
                    )
                }
            }
        }
    }
}

@Composable
private fun RewardChestCard(
    isUnlocked: Boolean,
    isClaimed: Boolean,
    currentStars: Int,
    onClaimClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalPT3Palette.current

    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(24.dp))
            .background(if (isClaimed) palette.greenSoft else palette.yellowTile)
            .border(
                width = 1.5.dp,
                color = if (isClaimed) palette.greenSuccess else palette.ink,
                shape = RoundedCornerShape(24.dp)
            )
            .pressScaleClick(onClick = onClaimClick)
            .padding(18.dp)
            .testTag("reward_chest_card"),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp),
            modifier = Modifier.weight(1f)
        ) {
            Box(
                modifier = Modifier
                    .size(46.dp)
                    .clip(CircleShape)
                    .background(PT3NearBlack),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.CardGiftcard,
                    contentDescription = "Reward Chest",
                    tint = Color(0xFFFDE68A),
                    modifier = Modifier.size(22.dp)
                )
            }
            Column {
                Text(
                    text = "Reward Chest (+25 Stars)",
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontSize = 16.sp,
                        fontWeight = FontWeight.ExtraBold
                    ),
                    color = palette.ink
                )
                Text(
                    text = when {
                        isClaimed -> "Claimed today! Balance: $currentStars Stars"
                        isUnlocked -> "All 3 Daily Quests complete! Tap for +25 Stars"
                        else -> "Complete all 3 Daily Quests to unlock +25 Stars"
                    },
                    style = MaterialTheme.typography.bodyMedium,
                    color = palette.subtleText
                )
            }
        }

        Box(
            modifier = Modifier
                .clip(CircleShape)
                .background(if (isClaimed) palette.greenSuccess else palette.primaryBlue)
                .padding(horizontal = 14.dp, vertical = 8.dp)
        ) {
            Text(
                text = if (isClaimed) "+25 ★" else "Claim",
                style = MaterialTheme.typography.labelLarge.copy(color = PT3White)
            )
        }
    }
}
