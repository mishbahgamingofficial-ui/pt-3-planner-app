package com.delta.pt3.ui

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.delta.pt3.data.PT3HubSubTab
import com.delta.pt3.data.PT3Tab
import com.delta.pt3.ui.components.CelebrationOverlayHost
import com.delta.pt3.ui.components.PT3BottomNavBar
import com.delta.pt3.ui.components.QuickLectureBottomSheet
import com.delta.pt3.ui.screens.HomeScreen
import com.delta.pt3.ui.screens.JourneyScreen
import com.delta.pt3.ui.screens.LoginScreen
import com.delta.pt3.ui.screens.PT3RevisionScreen
import com.delta.pt3.ui.screens.ProfileScreen
import com.delta.pt3.ui.screens.SyllabusScreen
import com.delta.pt3.ui.theme.LocalPT3Palette
import com.delta.pt3.ui.theme.PT3NearBlack
import com.delta.pt3.ui.theme.PT3PlannerTheme
import com.delta.pt3.ui.theme.PT3White
import com.delta.pt3.R
import kotlinx.coroutines.delay

@Composable
fun PT3PlannerApp(
    notificationDestination: String? = null,
    onConsumeNotificationDestination: () -> Unit = {},
    plannerViewModel: PlannerViewModel = viewModel()
) {
    val state by plannerViewModel.uiState.collectAsStateWithLifecycle()
    var minSplashElapsed by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        delay(900L)
        minSplashElapsed = true
    }

    LaunchedEffect(notificationDestination, state.isAuthenticated) {
        if (!notificationDestination.isNullOrBlank() && state.isAuthenticated) {
            plannerViewModel.handleNotificationDestination(notificationDestination)
            onConsumeNotificationDestination()
        }
    }

    LaunchedEffect(state.bannerMessage) {
        if (state.bannerMessage != null) {
            delay(2400L)
            plannerViewModel.dismissBanner()
        }
    }

    PT3PlannerTheme(themeMode = state.themeMode) {
        val palette = LocalPT3Palette.current

        // Back handling for modals, quick sheet, journey map, practice plan, and secondary tabs
        BackHandler(
            enabled = state.focusedChapterId != null ||
                state.isQuickAddSheetOpen ||
                state.showJourneyMap ||
                (state.isAuthenticated && state.selectedTab != PT3Tab.HOME)
        ) {
            when {
                state.focusedChapterId != null -> plannerViewModel.setFocusedChapterId(null)
                state.isQuickAddSheetOpen -> plannerViewModel.setQuickAddSheetOpen(false)
                state.showJourneyMap -> plannerViewModel.closeJourneyMap()
                state.selectedTab != PT3Tab.HOME -> plannerViewModel.selectTab(PT3Tab.HOME)
            }
        }

        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(palette.background)
        ) {
            when {
                state.isCheckingSession || !minSplashElapsed -> {
                    // 1. Splash screen: large, centred, on its exact cream background (#FFFDF6)
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(Color(0xFFFFFDF6))
                            .testTag("splash_screen"),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            Image(
                                painter = painterResource(id = R.drawable.app_logo_score),
                                contentDescription = "Score 95+ in Exams App Logo",
                                contentScale = ContentScale.Fit,
                                modifier = Modifier
                                    .size(280.dp)
                                    .staggeredEntrance(0)
                            )
                            Spacer(modifier = Modifier.height(16.dp))
                            CircularProgressIndicator(
                                color = PT3NearBlack,
                                strokeWidth = 2.5.dp,
                                modifier = Modifier.size(24.dp)
                            )
                        }
                    }
                }

                !state.isAuthenticated -> {
                    LoginScreen(
                        initialUsername = state.username,
                        isLoading = state.isLoading,
                        errorMessage = state.authError,
                        onLoginClick = { user, pass ->
                            plannerViewModel.login(user, pass)
                        },
                        modifier = Modifier.windowInsetsPadding(WindowInsets.statusBars)
                    )
                }

                else -> {
                    // Strictly 22 PT-3 chapters exposed to UI
                    val pt3Chapters = state.serverState.pt3ChaptersOnly

                    TabCrossfadeScale(
                        targetState = state.selectedTab,
                        modifier = Modifier
                            .fillMaxSize()
                            .windowInsetsPadding(WindowInsets.statusBars)
                    ) { currentTab ->
                        when (currentTab) {
                            PT3Tab.HOME -> {
                                // v1.6: Journey Map opens as a full screen over
                                // Home (bottom nav unchanged — 5 slots stay).
                                // v1.9: Practice Plan lives as a pill tab inside
                                // the PT-3 Hub (no full-screen overlay).
                                if (state.showJourneyMap) {
                                    JourneyScreen(
                                        journey = state.journeyData,
                                        onBackClick = plannerViewModel::closeJourneyMap,
                                        onMilestoneClick = plannerViewModel::navigateFromJourney
                                    )
                                } else {
                                    HomeScreen(
                                        studentName = state.username,
                                        profile = state.serverState.profile,
                                        todayEarnedXp = state.todayEarnedXp,
                                        countdownDays = state.countdownDaysToPt3,
                                        pt3Chapters = pt3Chapters,
                                        todayTasks = state.todayTasks,
                                        checklistSearchQuery = state.homeChecklistQuery,
                                        dailyQuests = state.dailyQuests,
                                        dailyQuote = state.currentDailyQuote,
                                        isChallengeDone = state.isDailyChallengeCompletedToday,
                                        isChestClaimed = state.isRewardChestClaimedToday,
                                        isRefreshing = state.isRefreshing,
                                        isSyncing = state.isSyncing,
                                        levelUpCelebrationLevel = state.levelUpCelebrationLevel,
                                    onPullToRefresh = {
                                        plannerViewModel.refreshFromServer(showPullIndicator = true)
                                    },
                                    onSearchChecklistChange = plannerViewModel::setHomeChecklistQuery,
                                    onShuffleQuoteClick = plannerViewModel::shuffleDailyQuote,
                                    onAddTaskToday = { title ->
                                        plannerViewModel.addTask(title = title, date = state.todayIso)
                                    },
                                    onToggleTaskDone = plannerViewModel::toggleTaskDone,
                                    onDeleteTask = plannerViewModel::deleteTask,
                                    onOpenFullPlanTasks = {
                                        plannerViewModel.selectHubSubTab(PT3HubSubTab.PLAN_TASKS)
                                    },
                                    onSubjectTileClick = { subjectGroup ->
                                        plannerViewModel.navigateToSubjectInSyllabus(subjectGroup)
                                    },
                                    onSeeRevisionPlanClick = {
                                        plannerViewModel.selectHubSubTab(PT3HubSubTab.REVISION)
                                    },
                                    journeyDoneCount = state.journeyData.doneCount,
                                    journeyTotalCount = state.journeyData.totalCount,
                                    journeyNextTitle = state.journeyData.nextTitle,
                                    onOpenJourneyClick = plannerViewModel::openJourneyMap,
                                    practiceSnapshot = state.practiceSnapshot,
                                    onTogglePracticeTick = plannerViewModel::togglePracticeTick,
                                    onOpenPracticePlanClick = plannerViewModel::openPracticePlanScreen,
                                    onCompleteDailyChallenge = plannerViewModel::triggerDailyChallenge,
                                    onClaimRewardChest = plannerViewModel::claimRewardChest,
                                    onDismissLevelUp = plannerViewModel::dismissLevelUpCelebration
                                    )
                                }
                            }

                            PT3Tab.SYLLABUS -> {
                                SyllabusScreen(
                                    chapters = pt3Chapters,
                                    searchQuery = state.syllabusSearchQuery,
                                    selectedFilter = state.syllabusStatusFilter,
                                    selectedSubjectFilter = state.syllabusSubjectFilter,
                                    focusedChapterId = state.focusedChapterId,
                                    lastBurstChapterId = state.lastBurstChapterId,
                                    lastBurstText = state.lastBurstChapterText,
                                    onSearchQueryChange = plannerViewModel::setSyllabusSearchQuery,
                                    onSelectFilter = plannerViewModel::setSyllabusStatusFilter,
                                    onSelectSubjectFilter = plannerViewModel::navigateToSubjectInSyllabus,
                                    onFocusChapter = plannerViewModel::setFocusedChapterId,
                                    onAddLecture = plannerViewModel::addLectureToChapter,
                                    onAddRevision = plannerViewModel::addRevisionToChapter,
                                    onMarkDone = plannerViewModel::markChapterDone,
                                    onUndoChapter = plannerViewModel::undoChapterProgress,
                                    onBackClick = {
                                        plannerViewModel.selectTab(PT3Tab.HOME)
                                    }
                                )
                            }

                            PT3Tab.PT3_HUB -> {
                                PT3RevisionScreen(
                                    selectedSubTab = state.selectedHubSubTab,
                                    isPracticeSubTabSelected = state.isPracticeSubTabSelected,
                                    practiceSnapshot = state.practiceSnapshot,
                                    countdownDays = state.countdownDaysToPt3,
                                    chapters = pt3Chapters,
                                    pt3RevisedMap = state.serverState.pt3Revised,
                                    allDailyTasks = state.dailyTasksOnly,
                                    selectedTaskDate = state.selectedTaskDate,
                                    reminderSettings = state.reminderSettings,
                                    isNotesSectionDone = plannerViewModel::isNotesSectionDone,
                                    onSelectSubTab = plannerViewModel::selectHubSubTab,
                                    onSelectPracticeSubTab = plannerViewModel::openPracticePlanScreen,
                                    onTogglePracticeTick = plannerViewModel::togglePracticeTick,
                                    onAddMistake = plannerViewModel::addMistakeNote,
                                    onToggleMistakeResolved = plannerViewModel::toggleMistakeResolved,
                                    onDeleteMistake = plannerViewModel::deleteMistakeNote,
                                    onToggleRevisionTick = plannerViewModel::togglePt3RevisionChapter,
                                    onSelectTaskDate = plannerViewModel::setSelectedTaskDate,
                                    onAddTask = { title, date ->
                                        plannerViewModel.addTask(title = title, date = date)
                                    },
                                    onToggleTaskDone = plannerViewModel::toggleTaskDone,
                                    onDeleteTask = plannerViewModel::deleteTask,
                                    onToggleNotesSection = plannerViewModel::toggleNotesSection,
                                    onToggleNotesTimer = {
                                        plannerViewModel.startOrStopNotesCountdown(25)
                                    },
                                    onBackClick = {
                                        plannerViewModel.selectTab(PT3Tab.HOME)
                                    }
                                )
                            }

                            PT3Tab.PROFILE -> {
                                ProfileScreen(
                                    studentName = state.username,
                                    profile = state.serverState.profile,
                                    daysMap = state.serverState.days,
                                    chapters = pt3Chapters,
                                    allServerChaptersCount = state.serverState.allChapters.size,
                                    syncStatusMessage = state.syncStatusMessage,
                                    themeMode = state.themeMode,
                                    reminderSettings = state.reminderSettings,
                                    weeklyReport = state.weeklyReportCard,
                                    achievements = state.achievementsList,
                                    celebrationSoundEnabled = state.celebrationSoundEnabled,
                                    notificationSchedules = state.notificationSchedules,
                                    hasNotificationPermission = state.hasNotificationPermission,
                                    onSelectGoalXp = plannerViewModel::selectDailyGoalTier,
                                    onSetThemeMode = plannerViewModel::setThemeMode,
                                    onToggleCelebrationSound = plannerViewModel::setCelebrationSoundEnabled,
                                    onUpdateNotificationSchedule = plannerViewModel::updateNotificationSchedule,
                                    onTestNotification = plannerViewModel::sendTestLocalNotification,
                                    onNotificationPermissionResult = plannerViewModel::refreshNotificationPermissionStatus,
                                    onToggleMorningReminder = plannerViewModel::toggleMorningReminder,
                                    onToggleEveningReminder = plannerViewModel::toggleEveningReminder,
                                    onToggleNotesTimer = {
                                        plannerViewModel.startOrStopNotesCountdown(25)
                                    },
                                    onRepairStreakClick = plannerViewModel::repairStreakFromSaved,
                                    onSyncNowClick = {
                                        plannerViewModel.refreshFromServer(showPullIndicator = false)
                                    },
                                    onBuildExportSummary = plannerViewModel::buildShareableProgressSummary,
                                    onLogoutClick = plannerViewModel::logout,
                                    onBackClick = {
                                        plannerViewModel.selectTab(PT3Tab.HOME)
                                    }
                                )
                            }
                        }
                    }

                    // Bottom Black Pill Nav with Raised Center Blue + Button
                    PT3BottomNavBar(
                        selectedTab = state.selectedTab,
                        onSelectTab = plannerViewModel::selectTab,
                        onCenterPlusClick = {
                            plannerViewModel.setQuickAddSheetOpen(true)
                        },
                        modifier = Modifier.align(Alignment.BottomCenter)
                    )

                    // Slide-up Bottom Sheet for the + Button
                    QuickLectureBottomSheet(
                        visible = state.isQuickAddSheetOpen,
                        chapters = pt3Chapters,
                        onAddLecture = plannerViewModel::addLectureToChapter,
                        onAddRevision = plannerViewModel::addRevisionToChapter,
                        onAddTask = { title, date ->
                            plannerViewModel.addTask(title = title, date = date)
                        },
                        onDismiss = {
                            plannerViewModel.setQuickAddSheetOpen(false)
                        }
                    )
                }
            }

            // Top Floating Feedback Pill Toast (Alpha only, 180ms)
            AnimatedVisibility(
                visible = state.bannerMessage != null && state.activeCelebration == null,
                enter = fadeIn(tween(180, easing = FastOutSlowInEasing)),
                exit = fadeOut(tween(180, easing = FastOutSlowInEasing)),
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .windowInsetsPadding(WindowInsets.statusBars)
                    .padding(top = 8.dp)
            ) {
                Box(
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(PT3NearBlack)
                        .padding(horizontal = 18.dp, vertical = 10.dp)
                ) {
                    Text(
                        text = state.bannerMessage.orEmpty(),
                        style = MaterialTheme.typography.labelLarge.copy(
                            color = PT3White,
                            fontWeight = FontWeight.ExtraBold
                        )
                    )
                }
            }

            // v1.5 Non-Blocking Celebration Overlay Host (Transform + Alpha ONLY, tap-through enabled)
            CelebrationOverlayHost(
                event = state.activeCelebration,
                soundEnabled = state.celebrationSoundEnabled,
                onFinished = plannerViewModel::clearActiveCelebration,
                modifier = Modifier
                    .fillMaxSize()
                    .windowInsetsPadding(WindowInsets.statusBars)
            )
        }
    }
}

