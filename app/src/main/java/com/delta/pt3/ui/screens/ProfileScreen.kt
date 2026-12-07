package com.delta.pt3.ui.screens

import android.Manifest
import android.content.Intent
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.AcUnit
import androidx.compose.material.icons.filled.AccessTime
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.CloudDone
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Sync
import androidx.compose.material.icons.filled.VolumeOff
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.delta.pt3.data.AchievementBadgeUi
import com.delta.pt3.data.DayActivity
import com.delta.pt3.data.GoalTierConfig
import com.delta.pt3.data.PT3GoalTiers
import com.delta.pt3.data.ProfileState
import com.delta.pt3.data.ServerChapter
import com.delta.pt3.notifications.NotificationScheduleItem
import com.delta.pt3.notifications.PT3NotificationType
import com.delta.pt3.ui.ReminderSettings
import com.delta.pt3.ui.TabCrossfadeScale
import com.delta.pt3.ui.WeeklyReportCardUi
import com.delta.pt3.ui.animatePillColor
import com.delta.pt3.ui.animateProgressValue
import com.delta.pt3.ui.pressScaleClick
import com.delta.pt3.ui.rememberTickPopScale
import com.delta.pt3.ui.staggeredEntrance
import com.delta.pt3.ui.theme.LocalPT3Palette
import com.delta.pt3.ui.theme.PT3NearBlack
import com.delta.pt3.ui.theme.PT3White
import com.delta.pt3.ui.theme.ThemeMode
import java.time.LocalDate

@Composable
fun ProfileScreen(
    studentName: String,
    profile: ProfileState,
    daysMap: Map<String, DayActivity>,
    chapters: List<ServerChapter>,
    allServerChaptersCount: Int,
    syncStatusMessage: String,
    themeMode: ThemeMode,
    reminderSettings: ReminderSettings,
    weeklyReport: WeeklyReportCardUi,
    achievements: List<AchievementBadgeUi>,
    celebrationSoundEnabled: Boolean,
    notificationSchedules: List<NotificationScheduleItem>,
    hasNotificationPermission: Boolean,
    onSelectGoalXp: (Int) -> Unit,
    onSetThemeMode: (ThemeMode) -> Unit,
    onToggleCelebrationSound: (Boolean) -> Unit,
    onUpdateNotificationSchedule: (PT3NotificationType, Boolean, Int, Int) -> Unit,
    onTestNotification: (PT3NotificationType) -> Unit,
    onNotificationPermissionResult: () -> Unit,
    onToggleMorningReminder: (Boolean) -> Unit,
    onToggleEveningReminder: (Boolean) -> Unit,
    onToggleNotesTimer: () -> Unit,
    onRepairStreakClick: () -> Unit,
    onSyncNowClick: () -> Unit,
    onBuildExportSummary: () -> String,
    onLogoutClick: () -> Unit,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalPT3Palette.current
    val context = LocalContext.current

    var editingNotificationItem by remember { mutableStateOf<NotificationScheduleItem?>(null) }

    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { _ ->
        onNotificationPermissionResult()
    }

    val pt3Only = remember(chapters) { chapters.filter { it.id in 1..22 } }
    val totalLectures = pt3Only.sumOf { it.lecturesDone }
    val totalRevisions = pt3Only.sumOf { it.revisionCount }
    val doneChapters = pt3Only.count { it.done }

    val selectedTier = PT3GoalTiers.find { it.xpPerDay == profile.goalXp } ?: PT3GoalTiers[2]

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(palette.background)
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .testTag("profile_screen"),
            contentPadding = PaddingValues(
                start = 20.dp,
                end = 20.dp,
                top = 12.dp,
                bottom = 125.dp
            ),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // 1. Back Circle + Centered "Profile" Title
            item(key = "profile_top_bar") {
                ScreenTopHeader(
                    title = "Profile",
                    trailingBadgeText = "Lv.${profile.level}",
                    onBackClick = onBackClick,
                    modifier = Modifier.staggeredEntrance(index = 0)
                )
            }

            // 2. Dark / Light / Auto Theme Toggle Strip
            item(key = "theme_toggle_card") {
                ThemeSwitcherRow(
                    currentMode = themeMode,
                    onSelectMode = onSetThemeMode,
                    modifier = Modifier.staggeredEntrance(index = 1)
                )
            }

            // 3. v1.5 Weekly Report Card (XP earned this week, lectures done, best day, streak)
            item(key = "weekly_report_card") {
                WeeklyReportSummaryCard(
                    report = weeklyReport,
                    modifier = Modifier.staggeredEntrance(index = 2)
                )
            }

            // 4. v1.5 Achievements & Badges Showcase (with unlock animations)
            item(key = "achievements_showcase_card") {
                AchievementsShowcaseCard(
                    achievements = achievements,
                    modifier = Modifier.staggeredEntrance(index = 3)
                )
            }

            // 5. v1.5 Real Local Notifications + Full Hour/Minute Selector + Celebration Sound Toggle
            item(key = "real_local_notifications_card") {
                RealNotificationsAndSoundCard(
                    schedules = notificationSchedules,
                    hasPermission = hasNotificationPermission,
                    celebrationSoundEnabled = celebrationSoundEnabled,
                    onRequestPermission = {
                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                            notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                        } else {
                            onNotificationPermissionResult()
                        }
                    },
                    onToggleSound = onToggleCelebrationSound,
                    onToggleSchedule = { item, enabled ->
                        onUpdateNotificationSchedule(item.type, enabled, item.hour, item.minute)
                    },
                    onOpenTimePicker = { item ->
                        editingNotificationItem = item
                    },
                    onTestClick = onTestNotification,
                    modifier = Modifier.staggeredEntrance(index = 4)
                )
            }

            // 6. Stepper ("Tier N of 4") + Big Headline
            item(key = "tier_stepper_header") {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .staggeredEntrance(index = 5)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(
                            text = "Tier ${selectedTier.tierNumber} of ${PT3GoalTiers.size}",
                            style = MaterialTheme.typography.labelLarge.copy(
                                color = palette.subtleText,
                                fontWeight = FontWeight.Bold
                            )
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            PT3GoalTiers.forEach { tier ->
                                val isActive = tier.tierNumber <= selectedTier.tierNumber
                                Box(
                                    modifier = Modifier
                                        .width(if (tier.tierNumber == selectedTier.tierNumber) 22.dp else 10.dp)
                                        .height(5.dp)
                                        .clip(CircleShape)
                                        .background(if (isActive) palette.primaryBlue else palette.borderGrey)
                                )
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "Choose Daily XP Goal",
                        style = MaterialTheme.typography.headlineLarge.copy(
                            fontSize = 28.sp,
                            fontWeight = FontWeight.ExtraBold
                        ),
                        color = palette.ink
                    )
                }
            }

            // 7. 4 Goal-Tier Plan Cards with Radio Circles
            itemsIndexed(
                items = PT3GoalTiers,
                key = { _, tier -> "goal_tier_${tier.tierNumber}" }
            ) { index, tier ->
                val isSelected = tier.xpPerDay == selectedTier.xpPerDay
                GoalTierPlanCard(
                    tier = tier,
                    isSelected = isSelected,
                    onSelect = { onSelectGoalXp(tier.xpPerDay) },
                    modifier = Modifier.staggeredEntrance(index = 6 + index)
                )
            }

            // 8. Weekly XP Bar Chart (Last 7 Days from real daysMap)
            item(key = "weekly_xp_chart") {
                WeeklyXpBarChartCard(
                    daysMap = daysMap,
                    goalXp = profile.goalXp,
                    modifier = Modifier.staggeredEntrance(index = 10)
                )
            }

            // 9. Streak Calendar (Which days studied + Longest Streak + Freezes)
            item(key = "streak_calendar_card") {
                StreakCalendarCard(
                    profile = profile,
                    daysMap = daysMap,
                    modifier = Modifier.staggeredEntrance(index = 11)
                )
            }

            // 10. Student Stats Overview + Export Shareable Progress Button
            item(key = "stats_and_export_card") {
                ProfileStatsAndExportCard(
                    studentName = studentName.ifBlank { "Mishbah" },
                    profile = profile,
                    doneChapters = doneChapters,
                    totalChapters = 22,
                    totalLectures = totalLectures,
                    totalRevisions = totalRevisions,
                    onExportClick = {
                        val summary = onBuildExportSummary()
                        val shareIntent = Intent(Intent.ACTION_SEND).apply {
                            type = "text/plain"
                            putExtra(Intent.EXTRA_SUBJECT, "PT-3 Planner Progress Summary")
                            putExtra(Intent.EXTRA_TEXT, summary)
                        }
                        runCatching {
                            context.startActivity(
                                Intent.createChooser(shareIntent, "Share PT-3 Progress Summary")
                                    .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                            )
                        }
                    },
                    modifier = Modifier.staggeredEntrance(index = 12)
                )
            }

            // 11. In-App Focus Timer & Notes Sprint Countdown Card
            item(key = "reminders_card") {
                InAppRemindersCard(
                    settings = reminderSettings,
                    onToggleMorning = onToggleMorningReminder,
                    onToggleEvening = onToggleEveningReminder,
                    onToggleNotesTimer = onToggleNotesTimer,
                    modifier = Modifier.staggeredEntrance(index = 13)
                )
            }

            // 12. Streak Repair & Freeze Shield Card
            item(key = "streak_repair_card") {
                StreakRepairCard(
                    profile = profile,
                    onRepairClick = onRepairStreakClick,
                    modifier = Modifier.staggeredEntrance(index = 14)
                )
            }

            // 13. Sync Status Card (showing all 107 server chapters preserved)
            item(key = "sync_status_card") {
                SyncStatusCard(
                    lastSyncLabel = "$syncStatusMessage • $allServerChaptersCount total server chapters",
                    onSyncNowClick = onSyncNowClick,
                    modifier = Modifier.staggeredEntrance(index = 15)
                )
            }

            // 14. Logout Button
            item(key = "logout_button") {
                LogoutCardButton(
                    onLogoutClick = onLogoutClick,
                    modifier = Modifier.staggeredEntrance(index = 16)
                )
            }
        }

        // Full Hour (00-23) and Minute (00-59) Selector Modal
        TabCrossfadeScale(targetState = editingNotificationItem) { activeItem ->
            if (activeItem != null) {
                NotificationHourMinutePickerModal(
                    item = activeItem,
                    onSaveTime = { hour, minute ->
                        onUpdateNotificationSchedule(activeItem.type, true, hour, minute)
                        editingNotificationItem = null
                    },
                    onDismiss = {
                        editingNotificationItem = null
                    }
                )
            }
        }
    }
}

@Composable
private fun ThemeSwitcherRow(
    currentMode: ThemeMode,
    onSelectMode: (ThemeMode) -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalPT3Palette.current

    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(22.dp))
            .background(palette.cardGrey)
            .padding(horizontal = 16.dp, vertical = 12.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Icon(
                imageVector = Icons.Default.DarkMode,
                contentDescription = "Theme Mode",
                tint = palette.ink,
                modifier = Modifier.size(20.dp)
            )
            Text(
                text = "Appearance",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                color = palette.ink
            )
        }

        Row(
            modifier = Modifier
                .clip(CircleShape)
                .background(palette.pillGrey)
                .padding(3.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            ThemeMode.entries.forEach { mode ->
                val isSel = currentMode == mode
                val bg by animatePillColor(if (isSel) palette.primaryBlue else Color.Transparent)
                val fg by animatePillColor(if (isSel) PT3White else palette.ink)
                Box(
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(bg)
                        .pressScaleClick { onSelectMode(mode) }
                        .padding(horizontal = 12.dp, vertical = 6.dp)
                        .testTag("theme_mode_${mode.name}")
                ) {
                    Text(
                        text = mode.label,
                        style = MaterialTheme.typography.labelMedium.copy(
                            color = fg,
                            fontWeight = FontWeight.ExtraBold
                        )
                    )
                }
            }
        }
    }
}

@Composable
private fun GoalTierPlanCard(
    tier: GoalTierConfig,
    isSelected: Boolean,
    onSelect: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalPT3Palette.current
    val cardBg by animatePillColor(if (isSelected) palette.cardGrey else palette.background)
    val borderColor by animatePillColor(if (isSelected) palette.ink else palette.borderGrey)
    val pillBg by animatePillColor(if (isSelected) palette.primaryBlue else palette.pillGrey)
    val pillText by animatePillColor(if (isSelected) PT3White else palette.ink)

    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(24.dp))
            .background(cardBg)
            .border(
                width = if (isSelected) 1.5.dp else 1.dp,
                color = borderColor,
                shape = RoundedCornerShape(24.dp)
            )
            .pressScaleClick(onClick = onSelect)
            .padding(18.dp)
            .testTag("goal_tier_card_${tier.tierNumber}")
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = tier.name,
                    style = MaterialTheme.typography.titleLarge.copy(
                        fontSize = 19.sp,
                        fontWeight = FontWeight.ExtraBold
                    ),
                    color = palette.ink
                )
                Box(
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(if (isSelected) palette.blueSoft else palette.pillGrey)
                        .padding(horizontal = 9.dp, vertical = 3.dp)
                ) {
                    Text(
                        text = tier.badgeTag,
                        style = MaterialTheme.typography.labelMedium.copy(
                            color = if (isSelected) palette.primaryBlue else palette.subtleText,
                            fontWeight = FontWeight.ExtraBold
                        )
                    )
                }
            }

            // Radio Circle Top-Right (exact reference screen 3 style)
            Box(
                modifier = Modifier
                    .size(26.dp)
                    .clip(CircleShape)
                    .background(if (isSelected) palette.ink else Color.Transparent)
                    .border(
                        width = 1.8.dp,
                        color = if (isSelected) palette.ink else palette.subtleText,
                        shape = CircleShape
                    ),
                contentAlignment = Alignment.Center
            ) {
                if (isSelected) {
                    Icon(
                        imageVector = Icons.Default.Check,
                        contentDescription = "Selected tier",
                        tint = palette.background,
                        modifier = Modifier.size(15.dp)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(6.dp))

        Text(
            text = "Daily Pace: ${tier.description}",
            style = MaterialTheme.typography.bodyMedium,
            color = palette.subtleText
        )

        Spacer(modifier = Modifier.height(14.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .clip(CircleShape)
                    .background(pillBg)
                    .padding(horizontal = 16.dp, vertical = 8.dp)
            ) {
                Text(
                    text = if (isSelected) "Active Goal Tier" else "Select Tier",
                    style = MaterialTheme.typography.labelLarge.copy(
                        color = pillText,
                        fontWeight = FontWeight.ExtraBold
                    )
                )
            }

            Row(verticalAlignment = Alignment.Bottom) {
                Text(
                    text = "${tier.xpPerDay} XP",
                    style = MaterialTheme.typography.headlineMedium.copy(
                        fontSize = 22.sp,
                        fontWeight = FontWeight.ExtraBold
                    ),
                    color = palette.ink
                )
                Spacer(modifier = Modifier.width(3.dp))
                Text(
                    text = "/day",
                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                    color = palette.subtleText,
                    modifier = Modifier.padding(bottom = 2.dp)
                )
            }
        }
    }
}

@Composable
private fun WeeklyXpBarChartCard(
    daysMap: Map<String, DayActivity>,
    goalXp: Int,
    modifier: Modifier = Modifier
) {
    val palette = LocalPT3Palette.current
    val today = remember { LocalDate.now() }
    val last7Days = remember(daysMap, today) {
        (6L downTo 0L).map { offset ->
            val date = today.minusDays(offset)
            val iso = date.toString()
            val xp = daysMap[iso]?.xp ?: 0
            val dayLabel = date.dayOfWeek.name.take(3).lowercase().replaceFirstChar { it.uppercase() }
            Triple(iso, dayLabel, xp)
        }
    }
    val maxDayXp = remember(last7Days, goalXp) {
        maxOf(last7Days.maxOfOrNull { it.third } ?: 0, goalXp, 30)
    }
    val weeklyTotalXp = last7Days.sumOf { it.third }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(24.dp))
            .background(palette.cardGrey)
            .padding(20.dp)
            .testTag("weekly_xp_chart_card")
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
                Icon(
                    imageVector = Icons.Default.BarChart,
                    contentDescription = "Weekly XP Chart",
                    tint = palette.primaryBlue,
                    modifier = Modifier.size(20.dp)
                )
                Column {
                    Text(
                        text = "Weekly XP Bar Chart",
                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.ExtraBold),
                        color = palette.ink
                    )
                    Text(
                        text = "Last 7 days • Goal: $goalXp XP/day",
                        style = MaterialTheme.typography.bodyMedium,
                        color = palette.subtleText
                    )
                }
            }

            Box(
                modifier = Modifier
                    .clip(CircleShape)
                    .background(palette.blueSoft)
                    .padding(horizontal = 12.dp, vertical = 6.dp)
            ) {
                Text(
                    text = "$weeklyTotalXp XP / 7d",
                    style = MaterialTheme.typography.labelLarge.copy(
                        color = palette.primaryBlue,
                        fontWeight = FontWeight.ExtraBold
                    )
                )
            }
        }

        Spacer(modifier = Modifier.height(18.dp))

        // 7 Animated Bars
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(130.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.Bottom
        ) {
            last7Days.forEach { (iso, dayLabel, xpVal) ->
                val isToday = iso == today.toString()
                val hitGoal = xpVal >= goalXp
                val fraction by animateProgressValue(
                    (xpVal.toFloat() / maxDayXp.toFloat()).coerceIn(0.06f, 1f)
                )

                Column(
                    modifier = Modifier.weight(1f),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "$xpVal",
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontSize = 10.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = if (hitGoal) palette.greenSuccess else palette.subtleText
                        )
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(84.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(palette.pillGrey),
                        contentAlignment = Alignment.BottomCenter
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(84.dp * fraction)
                                .clip(RoundedCornerShape(10.dp))
                                .background(
                                    when {
                                        hitGoal -> palette.greenSuccess
                                        isToday -> palette.primaryBlue
                                        xpVal > 0 -> palette.purpleAccent
                                        else -> palette.borderGrey
                                    }
                                )
                        )
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = dayLabel,
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontWeight = if (isToday) FontWeight.ExtraBold else FontWeight.SemiBold,
                            color = if (isToday) palette.primaryBlue else palette.ink
                        )
                    )
                }
            }
        }
    }
}

@Composable
private fun StreakCalendarCard(
    profile: ProfileState,
    daysMap: Map<String, DayActivity>,
    modifier: Modifier = Modifier
) {
    val palette = LocalPT3Palette.current
    val today = remember { LocalDate.now() }
    val last14Days = remember(daysMap, today) {
        (13L downTo 0L).map { offset ->
            val d = today.minusDays(offset)
            val iso = d.toString()
            val act = daysMap[iso]
            val studied = (act?.studied == true) || ((act?.xp ?: 0) > 0) || (iso == profile.lastStudyDate)
            Triple(d.dayOfMonth.toString(), d.dayOfWeek.name.take(1), studied)
        }
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(24.dp))
            .background(palette.cardGrey)
            .padding(20.dp)
            .testTag("streak_calendar_card")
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
                Icon(
                    imageVector = Icons.Default.CalendarMonth,
                    contentDescription = "Streak Calendar",
                    tint = palette.orangeStreak,
                    modifier = Modifier.size(20.dp)
                )
                Column {
                    Text(
                        text = "Streak Calendar (14-Day Window)",
                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.ExtraBold),
                        color = palette.ink
                    )
                    Text(
                        text = "Current: ${profile.streak}d • Longest: ${profile.longestStreak}d • Freezes: ${profile.freezes}/2",
                        style = MaterialTheme.typography.bodyMedium,
                        color = palette.subtleText
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        // 2 rows of 7 days
        last14Days.chunked(7).forEachIndexed { rowIdx, weekChunk ->
            if (rowIdx > 0) Spacer(modifier = Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                weekChunk.forEach { (dayNum, dowLetter, studied) ->
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(14.dp))
                            .background(if (studied) palette.orangeSoft else palette.background)
                            .border(
                                width = 1.dp,
                                color = if (studied) palette.orangeStreak else palette.borderGrey,
                                shape = RoundedCornerShape(14.dp)
                            )
                            .padding(vertical = 8.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = dowLetter,
                            style = MaterialTheme.typography.labelMedium.copy(
                                fontSize = 10.sp,
                                color = palette.subtleText
                            )
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = dayNum,
                            style = MaterialTheme.typography.labelLarge.copy(
                                fontWeight = FontWeight.ExtraBold,
                                color = if (studied) palette.orangeStreak else palette.ink
                            )
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ProfileStatsAndExportCard(
    studentName: String,
    profile: ProfileState,
    doneChapters: Int,
    totalChapters: Int,
    totalLectures: Int,
    totalRevisions: Int,
    onExportClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalPT3Palette.current
    val titleColor = if (palette.isDark) PT3White else PT3NearBlack

    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(24.dp))
            .background(palette.purpleCard)
            .padding(20.dp)
            .testTag("profile_stats_card")
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = "$studentName • Class 10 PT-3",
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.ExtraBold),
                    color = titleColor
                )
                Text(
                    text = "Level ${profile.level} • ${profile.xp} XP • ${profile.stars} Stars",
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
                Text(
                    text = "Lv.${profile.level}",
                    style = MaterialTheme.typography.labelLarge.copy(color = PT3White)
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            StatBoxTile(
                value = "$doneChapters/$totalChapters",
                label = "PT-3 Done",
                modifier = Modifier.weight(1f)
            )
            StatBoxTile(
                value = "$totalLectures",
                label = "Lectures",
                modifier = Modifier.weight(1f)
            )
            StatBoxTile(
                value = "$totalRevisions",
                label = "Revisions",
                modifier = Modifier.weight(1f)
            )
        }

        Spacer(modifier = Modifier.height(14.dp))

        // Export Shareable Progress Pill Button
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
                .clip(CircleShape)
                .background(PT3White)
                .pressScaleClick(onClick = onExportClick)
                .padding(horizontal = 18.dp)
                .testTag("export_progress_button"),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Default.Share,
                contentDescription = "Export Progress",
                tint = PT3NearBlack,
                modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = "Export Shareable Progress Summary",
                style = MaterialTheme.typography.titleMedium.copy(
                    color = PT3NearBlack,
                    fontWeight = FontWeight.ExtraBold
                )
            )
        }
    }
}

@Composable
private fun StatBoxTile(
    value: String,
    label: String,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .background(PT3White)
            .padding(vertical = 12.dp, horizontal = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = value,
            style = MaterialTheme.typography.titleLarge.copy(
                fontSize = 18.sp,
                fontWeight = FontWeight.ExtraBold
            ),
            color = PT3NearBlack
        )
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = Color(0xFF52525B)
        )
    }
}

@Composable
private fun InAppRemindersCard(
    settings: ReminderSettings,
    onToggleMorning: (Boolean) -> Unit,
    onToggleEvening: (Boolean) -> Unit,
    onToggleNotesTimer: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalPT3Palette.current

    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(24.dp))
            .background(palette.cardGrey)
            .padding(18.dp)
            .testTag("in_app_reminders_card"),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(
                imageVector = Icons.Default.NotificationsActive,
                contentDescription = "In-App Reminders",
                tint = palette.primaryBlue,
                modifier = Modifier.size(20.dp)
            )
            Column {
                Text(
                    text = "In-App Timer Reminders",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                    color = palette.ink
                )
                Text(
                    text = "Local timer alerts while planning (no external push server)",
                    style = MaterialTheme.typography.labelMedium,
                    color = palette.subtleText
                )
            }
        }

        ReminderToggleRow(
            title = "Morning Kickoff Alert",
            subtitle = "Reminds you to start STEP 0 Aaj Ka Checklist",
            enabled = settings.morningReminderEnabled,
            onToggle = { onToggleMorning(!settings.morningReminderEnabled) }
        )

        ReminderToggleRow(
            title = "Evening Goal Incomplete Alert",
            subtitle = "Triggers after 5 PM if today's XP < goalXp",
            enabled = settings.eveningIncompleteReminderEnabled,
            onToggle = { onToggleEvening(!settings.eveningIncompleteReminderEnabled) }
        )

        val timerText = if (settings.isNotesTimerRunning) {
            val s = settings.notesTimerRemainingSec
            "Running: %02d:%02d left".format(s / 60, s % 60)
        } else {
            "25-min Notes Focus Countdown"
        }

        ReminderToggleRow(
            title = "Notes Sprint Countdown",
            subtitle = timerText,
            enabled = settings.isNotesTimerRunning,
            onToggle = onToggleNotesTimer,
            actionLabel = if (settings.isNotesTimerRunning) "Stop" else "Start 25m"
        )
    }
}

@Composable
private fun ReminderToggleRow(
    title: String,
    subtitle: String,
    enabled: Boolean,
    onToggle: () -> Unit,
    actionLabel: String? = null
) {
    val palette = LocalPT3Palette.current
    val pillBg by animatePillColor(if (enabled) palette.primaryBlue else palette.pillGrey)
    val pillFg by animatePillColor(if (enabled) PT3White else palette.ink)

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(palette.background)
            .pressScaleClick(onClick = onToggle)
            .padding(horizontal = 14.dp, vertical = 10.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium.copy(fontSize = 14.sp),
                color = palette.ink
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.labelMedium,
                color = palette.subtleText
            )
        }
        Box(
            modifier = Modifier
                .clip(CircleShape)
                .background(pillBg)
                .padding(horizontal = 12.dp, vertical = 5.dp)
        ) {
            Text(
                text = actionLabel ?: if (enabled) "ON" else "OFF",
                style = MaterialTheme.typography.labelMedium.copy(
                    color = pillFg,
                    fontWeight = FontWeight.ExtraBold
                )
            )
        }
    }
}

@Composable
private fun StreakRepairCard(
    profile: ProfileState,
    onRepairClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalPT3Palette.current
    val titleColor = if (palette.isDark) PT3White else PT3NearBlack

    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(24.dp))
            .background(palette.yellowCard)
            .padding(18.dp)
            .testTag("streak_repair_card"),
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
                    imageVector = if (profile.freezes > 0) Icons.Default.AcUnit else Icons.Default.LocalFireDepartment,
                    contentDescription = "Streak Repair",
                    tint = Color(0xFFFDE68A),
                    modifier = Modifier.size(22.dp)
                )
            }
            Column {
                Text(
                    text = "${profile.streak}-Day Streak • ${profile.freezes}/2 Freezes",
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontSize = 16.sp,
                        fontWeight = FontWeight.ExtraBold
                    ),
                    color = titleColor
                )
                Text(
                    text = if (profile.savedStreak > profile.streak) {
                        "Banked savedStreak: ${profile.savedStreak}d available to restore"
                    } else {
                        "Freeze earned every 7 streak days (max 2 held)"
                    },
                    style = MaterialTheme.typography.bodyMedium,
                    color = palette.yellowOnCardText
                )
            }
        }

        Box(
            modifier = Modifier
                .clip(CircleShape)
                .background(PT3NearBlack)
                .pressScaleClick(onClick = onRepairClick)
                .padding(horizontal = 14.dp, vertical = 8.dp)
                .testTag("streak_repair_button")
        ) {
            Text(
                text = "Repair",
                style = MaterialTheme.typography.labelLarge.copy(
                    color = PT3White,
                    fontWeight = FontWeight.ExtraBold
                )
            )
        }
    }
}

@Composable
private fun SyncStatusCard(
    lastSyncLabel: String,
    onSyncNowClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalPT3Palette.current

    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(22.dp))
            .background(palette.cardGrey)
            .padding(18.dp)
            .testTag("sync_status_card"),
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
                    .size(42.dp)
                    .clip(CircleShape)
                    .background(palette.greenSoft),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.CloudDone,
                    contentDescription = "Sync Status",
                    tint = palette.greenSuccess,
                    modifier = Modifier.size(20.dp)
                )
            }
            Column {
                Text(
                    text = "glaxfy.in Cloud Sync Safety",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                    color = palette.ink
                )
                Text(
                    text = lastSyncLabel,
                    style = MaterialTheme.typography.bodyMedium,
                    color = palette.subtleText
                )
            }
        }

        Row(
            modifier = Modifier
                .clip(CircleShape)
                .background(palette.background)
                .border(1.dp, palette.borderGrey, CircleShape)
                .pressScaleClick(onClick = onSyncNowClick)
                .padding(horizontal = 12.dp, vertical = 8.dp)
                .testTag("sync_now_button"),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Icon(
                imageVector = Icons.Default.Sync,
                contentDescription = "Sync Now",
                tint = palette.ink,
                modifier = Modifier.size(15.dp)
            )
            Text(
                text = "Sync",
                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.ExtraBold),
                color = palette.ink
            )
        }
    }
}

@Composable
private fun LogoutCardButton(
    onLogoutClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(54.dp)
            .clip(CircleShape)
            .background(PT3NearBlack)
            .pressScaleClick(onClick = onLogoutClick)
            .padding(horizontal = 20.dp)
            .testTag("logout_button"),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = Icons.AutoMirrored.Filled.Logout,
            contentDescription = "Logout",
            tint = PT3White,
            modifier = Modifier.size(18.dp)
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text(
            text = "Log Out of glaxfy.in",
            style = MaterialTheme.typography.titleMedium.copy(
                color = PT3White,
                fontWeight = FontWeight.ExtraBold
            )
        )
    }
}

@Composable
private fun WeeklyReportSummaryCard(
    report: WeeklyReportCardUi,
    modifier: Modifier = Modifier
) {
    val palette = LocalPT3Palette.current
    val titleColor = if (palette.isDark) PT3White else PT3NearBlack

    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(24.dp))
            .background(palette.yellowCard)
            .border(1.dp, palette.borderGrey, RoundedCornerShape(24.dp))
            .padding(20.dp)
            .testTag("weekly_report_card")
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
                        .size(36.dp)
                        .clip(CircleShape)
                        .background(PT3NearBlack),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.AutoAwesome,
                        contentDescription = "Weekly Report Card",
                        tint = Color(0xFFFDE68A),
                        modifier = Modifier.size(18.dp)
                    )
                }
                Column {
                    Text(
                        text = "Weekly Report Card",
                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.ExtraBold),
                        color = titleColor
                    )
                    Text(
                        text = "Last 7 days live performance",
                        style = MaterialTheme.typography.labelMedium,
                        color = palette.yellowOnCardText
                    )
                }
            }

            Box(
                modifier = Modifier
                    .clip(CircleShape)
                    .background(PT3NearBlack)
                    .padding(horizontal = 12.dp, vertical = 6.dp)
            ) {
                Text(
                    text = "${report.daysStudiedThisWeek}/7 Days Active",
                    style = MaterialTheme.typography.labelMedium.copy(
                        color = Color(0xFFFDE68A),
                        fontWeight = FontWeight.ExtraBold
                    )
                )
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            WeeklyReportMetricBox(
                label = "XP This Week",
                value = "+${report.xpEarnedThisWeek} XP",
                modifier = Modifier.weight(1f)
            )
            WeeklyReportMetricBox(
                label = "Lectures Done",
                value = "${report.lecturesDoneThisWeek} Lec",
                modifier = Modifier.weight(1f)
            )
        }

        Spacer(modifier = Modifier.height(10.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            WeeklyReportMetricBox(
                label = "Best Day",
                value = "${report.bestDayLabel} (${report.bestDayXp} XP)",
                modifier = Modifier.weight(1f)
            )
            WeeklyReportMetricBox(
                label = "Active Streak",
                value = "${report.currentStreak} Days 🔥",
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
private fun WeeklyReportMetricBox(
    label: String,
    value: String,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .background(PT3White)
            .padding(horizontal = 12.dp, vertical = 10.dp)
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = Color(0xFF52525B)
        )
        Spacer(modifier = Modifier.height(3.dp))
        Text(
            text = value,
            style = MaterialTheme.typography.titleMedium.copy(
                fontSize = 15.sp,
                fontWeight = FontWeight.ExtraBold,
                color = PT3NearBlack
            ),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun AchievementsShowcaseCard(
    achievements: List<AchievementBadgeUi>,
    modifier: Modifier = Modifier
) {
    val palette = LocalPT3Palette.current
    val unlockedCount = achievements.count { it.isUnlocked }
    val pairs = remember(achievements) { achievements.chunked(2) }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(24.dp))
            .background(palette.cardGrey)
            .border(1.dp, palette.borderGrey, RoundedCornerShape(24.dp))
            .padding(20.dp)
            .testTag("achievements_showcase_card"),
        verticalArrangement = Arrangement.spacedBy(12.dp)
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
                Icon(
                    imageVector = Icons.Default.EmojiEvents,
                    contentDescription = "Achievements & Badges",
                    tint = palette.primaryBlue,
                    modifier = Modifier.size(22.dp)
                )
                Column {
                    Text(
                        text = "Achievements & Badges",
                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.ExtraBold),
                        color = palette.ink
                    )
                    Text(
                        text = "Live milestones unlocked from your study progress",
                        style = MaterialTheme.typography.labelMedium,
                        color = palette.subtleText
                    )
                }
            }

            Box(
                modifier = Modifier
                    .clip(CircleShape)
                    .background(palette.blueSoft)
                    .padding(horizontal = 12.dp, vertical = 6.dp)
            ) {
                Text(
                    text = "$unlockedCount/${achievements.size} Unlocked",
                    style = MaterialTheme.typography.labelMedium.copy(
                        color = palette.primaryBlue,
                        fontWeight = FontWeight.ExtraBold
                    )
                )
            }
        }

        pairs.forEach { rowBadges ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                rowBadges.forEach { badge ->
                    AchievementBadgeTile(
                        badge = badge,
                        modifier = Modifier.weight(1f)
                    )
                }
                if (rowBadges.size == 1) {
                    Spacer(modifier = Modifier.weight(1f))
                }
            }
        }
    }
}

@Composable
private fun AchievementBadgeTile(
    badge: AchievementBadgeUi,
    modifier: Modifier = Modifier
) {
    val palette = LocalPT3Palette.current
    val unlockScale = rememberTickPopScale(checked = badge.isUnlocked)
    val animatedProgress by animateProgressValue(badge.progressFraction)

    val bgColor = if (badge.isUnlocked) palette.purpleCard else palette.background
    val borderColor = if (badge.isUnlocked) palette.purpleAccent else palette.borderGrey
    val textColor = if (badge.isUnlocked) {
        if (palette.isDark) PT3White else PT3NearBlack
    } else {
        palette.ink
    }

    Column(
        modifier = modifier
            .graphicsLayer {
                scaleX = unlockScale
                scaleY = unlockScale
                alpha = if (badge.isUnlocked) 1f else 0.78f
            }
            .clip(RoundedCornerShape(18.dp))
            .background(bgColor)
            .border(
                width = if (badge.isUnlocked) 1.5.dp else 1.dp,
                color = borderColor,
                shape = RoundedCornerShape(18.dp)
            )
            .padding(12.dp)
            .testTag("achievement_badge_${badge.id}")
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
                    .background(if (badge.isUnlocked) PT3NearBlack else palette.pillGrey),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = badge.emoji,
                    fontSize = 16.sp
                )
            }

            Box(
                modifier = Modifier
                    .clip(CircleShape)
                    .background(
                        if (badge.isUnlocked) palette.greenSuccess else palette.pillGrey
                    )
                    .padding(horizontal = 8.dp, vertical = 3.dp)
            ) {
                Text(
                    text = if (badge.isUnlocked) "UNLOCKED" else badge.progressText,
                    style = MaterialTheme.typography.labelMedium.copy(
                        fontSize = 10.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = if (badge.isUnlocked) PT3White else palette.subtleText
                    )
                )
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = badge.title,
            style = MaterialTheme.typography.titleMedium.copy(
                fontSize = 13.sp,
                fontWeight = FontWeight.ExtraBold,
                color = textColor
            ),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )

        Spacer(modifier = Modifier.height(2.dp))

        Text(
            text = badge.subtitle,
            style = MaterialTheme.typography.labelMedium.copy(
                fontSize = 11.sp,
                color = if (badge.isUnlocked) palette.purpleOnCardText else palette.subtleText
            ),
            maxLines = 2,
            overflow = TextOverflow.Ellipsis
        )

        Spacer(modifier = Modifier.height(8.dp))

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(5.dp)
                .clip(CircleShape)
                .background(PT3White.copy(alpha = 0.5f))
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(animatedProgress)
                    .height(5.dp)
                    .clip(CircleShape)
                    .background(if (badge.isUnlocked) palette.greenSuccess else palette.primaryBlue)
            )
        }
    }
}

@Composable
private fun RealNotificationsAndSoundCard(
    schedules: List<NotificationScheduleItem>,
    hasPermission: Boolean,
    celebrationSoundEnabled: Boolean,
    onRequestPermission: () -> Unit,
    onToggleSound: (Boolean) -> Unit,
    onToggleSchedule: (NotificationScheduleItem, Boolean) -> Unit,
    onOpenTimePicker: (NotificationScheduleItem) -> Unit,
    onTestClick: (PT3NotificationType) -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalPT3Palette.current

    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(24.dp))
            .background(palette.cardGrey)
            .border(1.dp, palette.borderGrey, RoundedCornerShape(24.dp))
            .padding(18.dp)
            .testTag("real_notifications_card"),
        verticalArrangement = Arrangement.spacedBy(12.dp)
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
                    imageVector = Icons.Default.NotificationsActive,
                    contentDescription = "Real Local Notifications",
                    tint = palette.primaryBlue,
                    modifier = Modifier.size(20.dp)
                )
                Column {
                    Text(
                        text = "Study Notifications & Sound",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                        color = palette.ink
                    )
                    Text(
                        text = "AlarmManager + NotificationManager • Tap time pill for HH:mm",
                        style = MaterialTheme.typography.labelMedium,
                        color = palette.subtleText
                    )
                }
            }
        }

        // Permission status banner for Android 13+
        if (!hasPermission) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(palette.yellowCard)
                    .pressScaleClick(onClick = onRequestPermission)
                    .padding(horizontal = 14.dp, vertical = 10.dp)
                    .testTag("grant_notification_permission_btn"),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Enable Android Notification Permission",
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontSize = 13.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = PT3NearBlack
                        )
                    )
                    Text(
                        text = "Required on Android 13+ to deliver scheduled study nudges",
                        style = MaterialTheme.typography.labelMedium.copy(color = palette.yellowOnCardText)
                    )
                }
                Box(
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(PT3NearBlack)
                        .padding(horizontal = 12.dp, vertical = 6.dp)
                ) {
                    Text(
                        text = "Allow",
                        style = MaterialTheme.typography.labelMedium.copy(
                            color = PT3White,
                            fontWeight = FontWeight.ExtraBold
                        )
                    )
                }
            }
        }

        // Celebration Sound Toggle Row
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .background(palette.background)
                .pressScaleClick { onToggleSound(!celebrationSoundEnabled) }
                .padding(horizontal = 14.dp, vertical = 11.dp)
                .testTag("celebration_sound_toggle_row"),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.weight(1f)
            ) {
                Icon(
                    imageVector = if (celebrationSoundEnabled) Icons.Default.VolumeUp else Icons.Default.VolumeOff,
                    contentDescription = "Celebration Sound",
                    tint = if (celebrationSoundEnabled) palette.primaryBlue else palette.subtleText,
                    modifier = Modifier.size(18.dp)
                )
                Column {
                    Text(
                        text = "Celebration Chime & Haptics",
                        style = MaterialTheme.typography.titleMedium.copy(fontSize = 14.sp),
                        color = palette.ink
                    )
                    Text(
                        text = "Play sound chime + haptic pop on XP wins & milestones",
                        style = MaterialTheme.typography.labelMedium,
                        color = palette.subtleText
                    )
                }
            }
            val soundBg by animatePillColor(if (celebrationSoundEnabled) palette.primaryBlue else palette.pillGrey)
            val soundFg by animatePillColor(if (celebrationSoundEnabled) PT3White else palette.ink)
            Box(
                modifier = Modifier
                    .clip(CircleShape)
                    .background(soundBg)
                    .padding(horizontal = 12.dp, vertical = 5.dp)
            ) {
                Text(
                    text = if (celebrationSoundEnabled) "SOUND ON" else "MUTED",
                    style = MaterialTheme.typography.labelMedium.copy(
                        color = soundFg,
                        fontWeight = FontWeight.ExtraBold
                    )
                )
            }
        }

        // Scheduled Notification Rows with Hour:Minute Pill + Toggle + Test Trigger
        schedules.forEach { item ->
            val pillBg by animatePillColor(if (item.enabled) palette.primaryBlue else palette.pillGrey)
            val pillFg by animatePillColor(if (item.enabled) PT3White else palette.ink)

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(18.dp))
                    .background(palette.background)
                    .border(1.dp, palette.borderGrey, RoundedCornerShape(18.dp))
                    .padding(horizontal = 14.dp, vertical = 12.dp)
                    .testTag("notification_row_${item.type.key}"),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = item.type.title,
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontSize = 14.sp,
                                fontWeight = FontWeight.ExtraBold
                            ),
                            color = palette.ink
                        )
                        Text(
                            text = item.type.description,
                            style = MaterialTheme.typography.labelMedium,
                            color = palette.subtleText
                        )
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Clickable HH:mm Picker Pill (Full Hour & Minute Selector)
                    Row(
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(palette.blueSoft)
                            .pressScaleClick { onOpenTimePicker(item) }
                            .padding(horizontal = 12.dp, vertical = 6.dp)
                            .testTag("time_picker_pill_${item.type.key}"),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.AccessTime,
                            contentDescription = "Pick Hour and Minute",
                            tint = palette.primaryBlue,
                            modifier = Modifier.size(14.dp)
                        )
                        Text(
                            text = "${item.formattedTime} (${item.formatted24h})",
                            style = MaterialTheme.typography.labelMedium.copy(
                                color = palette.primaryBlue,
                                fontWeight = FontWeight.ExtraBold
                            )
                        )
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        // Test Live Notification Now button
                        Box(
                            modifier = Modifier
                                .clip(CircleShape)
                                .background(palette.pillGrey)
                                .pressScaleClick { onTestClick(item.type) }
                                .padding(horizontal = 10.dp, vertical = 6.dp)
                                .testTag("test_notif_btn_${item.type.key}")
                        ) {
                            Text(
                                text = "Test Now",
                                style = MaterialTheme.typography.labelMedium.copy(
                                    color = palette.ink,
                                    fontWeight = FontWeight.ExtraBold
                                )
                            )
                        }

                        // ON / OFF Toggle Pill
                        Box(
                            modifier = Modifier
                                .clip(CircleShape)
                                .background(pillBg)
                                .pressScaleClick { onToggleSchedule(item, !item.enabled) }
                                .padding(horizontal = 12.dp, vertical = 6.dp)
                                .testTag("toggle_notif_btn_${item.type.key}")
                        ) {
                            Text(
                                text = if (item.enabled) "ON" else "OFF",
                                style = MaterialTheme.typography.labelMedium.copy(
                                    color = pillFg,
                                    fontWeight = FontWeight.ExtraBold
                                )
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun NotificationHourMinutePickerModal(
    item: NotificationScheduleItem,
    onSaveTime: (hour: Int, minute: Int) -> Unit,
    onDismiss: () -> Unit
) {
    val palette = LocalPT3Palette.current
    var selectedHour by remember(item) { mutableIntStateOf(item.hour) }
    var selectedMinute by remember(item) { mutableIntStateOf(item.minute) }

    val hours = remember { (0..23).toList() }
    val minutes = remember { (0..59).toList() }

    val amPmPreview = remember(selectedHour, selectedMinute) {
        val amPm = if (selectedHour < 12) "AM" else "PM"
        val h12 = when {
            selectedHour == 0 -> 12
            selectedHour > 12 -> selectedHour - 12
            else -> selectedHour
        }
        "%02d:%02d %s (%02d:%02d)".format(h12, selectedMinute, amPm, selectedHour, selectedMinute)
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(PT3NearBlack.copy(alpha = 0.55f))
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onDismiss
            )
            .padding(20.dp),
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
                .testTag("hour_minute_picker_modal"),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = item.type.title,
                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.ExtraBold),
                        color = palette.ink
                    )
                    Text(
                        text = "Select exact Hour (00–23) and Minute (00–59)",
                        style = MaterialTheme.typography.bodyMedium,
                        color = palette.subtleText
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
                        contentDescription = "Close Time Picker",
                        tint = palette.ink,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }

            // Live Selected Time Preview Pill
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(18.dp))
                    .background(palette.blueSoft)
                    .padding(vertical = 12.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = amPmPreview,
                    style = MaterialTheme.typography.headlineMedium.copy(
                        fontSize = 22.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = palette.primaryBlue
                    )
                )
            }

            // Hour Selector (00..23)
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "HOUR (00–23)",
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.ExtraBold),
                        color = palette.subtleText
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Box(
                            modifier = Modifier
                                .clip(CircleShape)
                                .background(palette.pillGrey)
                                .pressScaleClick { selectedHour = (selectedHour + 23) % 24 }
                                .padding(horizontal = 10.dp, vertical = 4.dp)
                        ) {
                            Text(
                                text = "−1h",
                                style = MaterialTheme.typography.labelMedium.copy(
                                    color = palette.ink,
                                    fontWeight = FontWeight.ExtraBold
                                )
                            )
                        }
                        Box(
                            modifier = Modifier
                                .clip(CircleShape)
                                .background(palette.pillGrey)
                                .pressScaleClick { selectedHour = (selectedHour + 1) % 24 }
                                .padding(horizontal = 10.dp, vertical = 4.dp)
                        ) {
                            Text(
                                text = "+1h",
                                style = MaterialTheme.typography.labelMedium.copy(
                                    color = palette.ink,
                                    fontWeight = FontWeight.ExtraBold
                                )
                            )
                        }
                    }
                }

                LazyRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(hours) { h ->
                        val isSel = h == selectedHour
                        Box(
                            modifier = Modifier
                                .clip(CircleShape)
                                .background(if (isSel) palette.primaryBlue else palette.pillGrey)
                                .pressScaleClick { selectedHour = h }
                                .padding(horizontal = 14.dp, vertical = 9.dp)
                                .testTag("picker_hour_$h")
                        ) {
                            Text(
                                text = "%02d".format(h),
                                style = MaterialTheme.typography.labelLarge.copy(
                                    color = if (isSel) PT3White else palette.ink,
                                    fontWeight = FontWeight.ExtraBold
                                )
                            )
                        }
                    }
                }
            }

            // Minute Selector (00..59)
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "MINUTE (00–59)",
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.ExtraBold),
                        color = palette.subtleText
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf(0, 15, 30, 45).forEach { quickMin ->
                            val isQuickSel = selectedMinute == quickMin
                            Box(
                                modifier = Modifier
                                    .clip(CircleShape)
                                    .background(if (isQuickSel) palette.primaryBlue else palette.pillGrey)
                                    .pressScaleClick { selectedMinute = quickMin }
                                    .padding(horizontal = 9.dp, vertical = 4.dp)
                            ) {
                                Text(
                                    text = ":%02d".format(quickMin),
                                    style = MaterialTheme.typography.labelMedium.copy(
                                        color = if (isQuickSel) PT3White else palette.ink,
                                        fontWeight = FontWeight.ExtraBold
                                    )
                                )
                            }
                        }
                        Box(
                            modifier = Modifier
                                .clip(CircleShape)
                                .background(palette.pillGrey)
                                .pressScaleClick { selectedMinute = (selectedMinute + 1) % 60 }
                                .padding(horizontal = 9.dp, vertical = 4.dp)
                        ) {
                            Text(
                                text = "+1m",
                                style = MaterialTheme.typography.labelMedium.copy(
                                    color = palette.ink,
                                    fontWeight = FontWeight.ExtraBold
                                )
                            )
                        }
                    }
                }

                LazyRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(minutes) { m ->
                        val isSel = m == selectedMinute
                        Box(
                            modifier = Modifier
                                .clip(CircleShape)
                                .background(if (isSel) palette.primaryBlue else palette.pillGrey)
                                .pressScaleClick { selectedMinute = m }
                                .padding(horizontal = 13.dp, vertical = 9.dp)
                                .testTag("picker_minute_$m")
                        ) {
                            Text(
                                text = "%02d".format(m),
                                style = MaterialTheme.typography.labelLarge.copy(
                                    color = if (isSel) PT3White else palette.ink,
                                    fontWeight = FontWeight.ExtraBold
                                )
                            )
                        }
                    }
                }
            }

            // Save Schedule Pill Button
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
                    .clip(CircleShape)
                    .background(palette.primaryBlue)
                    .pressScaleClick { onSaveTime(selectedHour, selectedMinute) }
                    .testTag("save_notification_time_btn"),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Default.Check,
                    contentDescription = "Save Notification Schedule",
                    tint = PT3White,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Save Schedule ($amPmPreview)",
                    style = MaterialTheme.typography.titleMedium.copy(
                        color = PT3White,
                        fontWeight = FontWeight.ExtraBold
                    )
                )
            }
        }
    }
}

