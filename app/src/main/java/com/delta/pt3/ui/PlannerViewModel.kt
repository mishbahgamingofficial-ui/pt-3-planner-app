package com.delta.pt3.ui

import android.app.Application
import android.content.Context
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.delta.pt3.data.AchievementBadgeUi
import com.delta.pt3.practice.MistakeNoteItem
import com.delta.pt3.practice.PracticeDaySpec
import com.delta.pt3.practice.PracticeLocalStore
import com.delta.pt3.practice.PracticeUiSnapshot
import com.delta.pt3.data.BootOutcome
import com.delta.pt3.data.ChapterFilterStatus
import com.delta.pt3.data.DayActivity
import com.delta.pt3.data.EXAM_WINDOW_START
import com.delta.pt3.data.HinglishQuote
import com.delta.pt3.data.KOLKATA
import com.delta.pt3.data.PT3GoalTiers
import com.delta.pt3.data.PT3HubSubTab
import com.delta.pt3.data.PT3NotesCatalog
import com.delta.pt3.data.PT3Tab
import com.delta.pt3.data.PlannerApi
import com.delta.pt3.data.PlannerRepository
import com.delta.pt3.data.PlannerServerState
import com.delta.pt3.data.PlannerState
import com.delta.pt3.data.PlannerTask
import com.delta.pt3.data.ProfileState
import com.delta.pt3.data.ServerChapter
import com.delta.pt3.data.SubjectGroup
import com.delta.pt3.data.SyncState
import com.delta.pt3.data.addRevision
import com.delta.pt3.data.award
import com.delta.pt3.data.awardXp
import com.delta.pt3.data.checkChest
import com.delta.pt3.data.computeDailyChallenge
import com.delta.pt3.data.computeDerived
import com.delta.pt3.data.computeLiveAchievements
import com.delta.pt3.data.daysUntil
import com.delta.pt3.data.doChapterDone
import com.delta.pt3.data.doLecturePlus
import com.delta.pt3.data.doToggleTask
import com.delta.pt3.data.getDailyHinglishQuote
import com.delta.pt3.data.levelOf
import com.delta.pt3.data.repairStreak
import com.delta.pt3.data.runDailyAutomation
import com.delta.pt3.data.todayStr
import com.delta.pt3.data.undoChapter
import com.delta.pt3.notifications.NotificationScheduleItem
import com.delta.pt3.notifications.PT3NotificationScheduler
import com.delta.pt3.notifications.PT3NotificationType
import com.delta.pt3.ui.components.CelebrationEvent
import com.delta.pt3.ui.components.CelebrationKind
import com.delta.pt3.ui.theme.ThemeMode
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import org.json.JSONArray
import org.json.JSONObject
import java.time.LocalDate
import java.time.LocalTime

data class DailyQuestStatus(
    val id: Int,
    val title: String,
    val progress: Int,
    val target: Int,
    val isDone: Boolean
)

data class ReminderSettings(
    val morningReminderEnabled: Boolean = true,
    val eveningIncompleteReminderEnabled: Boolean = true,
    val notesCountdownEnabled: Boolean = true,
    val notesTimerRemainingSec: Int = 0,
    val isNotesTimerRunning: Boolean = false
)

/**
 * Weekly Report Card (v1.5) — ProfileScreen imports this type from the
 * ui package. Field names match what the screen reads (xpEarnedThisWeek,
 * lecturesDoneThisWeek, bestDayLabel, bestDayXp, currentStreak,
 * daysStudiedThisWeek). lecturesDoneThisWeek is the cumulative PT-3
 * lecture total (days records carry XP, not lecture counts — same
 * approximation the AI Studio v1.5 code used).
 */
data class WeeklyReportCardUi(
    val xpEarnedThisWeek: Int,
    val lecturesDoneThisWeek: Int,
    val bestDayLabel: String,
    val bestDayXp: Int,
    val currentStreak: Int,
    val daysStudiedThisWeek: Int
)

data class PlannerUiState(
    val isCheckingSession: Boolean = true,
    val isAuthenticated: Boolean = false,
    val isLoading: Boolean = false,
    val isRefreshing: Boolean = false,
    val isSyncing: Boolean = false,
    val username: String = "Mishbah",
    val authError: String? = null,
    val syncStatusMessage: String = "Connected to glaxfy.in",
    val bannerMessage: String? = null,
    val levelUpCelebrationLevel: Int? = null,
    // v1.5: celebrations, quotes, notifications (see PlannerViewModel header).
    val activeCelebration: CelebrationEvent? = null,
    val lastBurstChapterId: Int? = null,
    val lastBurstChapterText: String = "+10 XP",
    val celebrationSoundEnabled: Boolean = true,
    val quoteIndexOffset: Int = 0,
    val notificationSchedules: List<NotificationScheduleItem> = emptyList(),
    val hasNotificationPermission: Boolean = true,
    val achievementsList: List<AchievementBadgeUi> = emptyList(),
    val serverState: PlannerServerState = PlannerServerState(),
    val selectedTab: PT3Tab = PT3Tab.HOME,
    val selectedHubSubTab: PT3HubSubTab = PT3HubSubTab.REVISION,
    val isQuickAddSheetOpen: Boolean = false,
    // v1.6: Journey Map — achieved-rung ids + current XP target persist in
    // SharedPreferences ("journey_achieved" / "journey_xp_target"); the
    // road itself is computed from live server state (see JourneyModel.kt).
    val showJourneyMap: Boolean = false,
    val journeyAchievedIds: Set<String> = emptySet(),
    val journeyXpTarget: Int = 0,
    // v1.9: Practice Plan (AI Studio v1.9, practice/PracticePlanManager.kt)
    // — ticks + Mistake Notebook persist in SharedPreferences
    // ("practice_ticks" / "practice_mistakes", same keys as v1.8, so
    // v1.8 ticks carry over); LOCAL ONLY, no XP (same as pt3Revised).
    // Practice lives as a pill tab inside the PT-3 Hub.
    val isPracticeSubTabSelected: Boolean = false,
    val practiceSnapshot: PracticeUiSnapshot = PracticeUiSnapshot(),
    val homeChecklistQuery: String = "",
    val syllabusSearchQuery: String = "",
    val syllabusStatusFilter: ChapterFilterStatus = ChapterFilterStatus.ALL,
    val syllabusSubjectFilter: SubjectGroup? = null,
    val focusedChapterId: Int? = null,
    val selectedTaskDate: String = todayStr(),
    val themeMode: ThemeMode = ThemeMode.SYSTEM,
    val reminderSettings: ReminderSettings = ReminderSettings(),
    // Real derived values (Logic.kt) backing the computed properties below.
    // The AI Studio UI computed quests/challenge/chest from its own rules;
    // the real app's quests (2 lectures / 1 task-or-notes / 1 revision),
    // challenge bonus (auto-dc-bonus-<today>) and chest (day.chestClaimed)
    // come from the proven web-planner logic and must stay identical.
    val realQuests: List<DailyQuestStatus> = emptyList(),
    val realTodayXp: Int = 0,
    val realCountdownDays: Int = daysUntil(EXAM_WINDOW_START),
    val realChallengeDone: Boolean = false,
    val realChestClaimed: Boolean = false
) {
    val todayIso: String get() = todayStr()

    val countdownDaysToPt3: Int get() = realCountdownDays

    val todayEarnedXp: Int get() = realTodayXp

    val dailyTasksOnly: List<PlannerTask>
        get() = serverState.tasks.filter { it.type != "notes" && !it.id.startsWith("notes-") }

    val todayTasks: List<PlannerTask>
        get() {
            val today = todayIso
            val matchingToday = dailyTasksOnly.filter { it.date == today || it.date.isBlank() }
            return if (matchingToday.isNotEmpty()) matchingToday else dailyTasksOnly
        }

    val dailyQuests: List<DailyQuestStatus> get() = realQuests

    val isDailyChallengeCompletedToday: Boolean get() = realChallengeDone

    val isRewardChestClaimedToday: Boolean get() = realChestClaimed

    // v1.6: Journey Map data — live server state + persisted achieved rungs.
    // The XP target falls back to the next 1000 above current XP until the
    // adapter persists a stored target (first real state emission).
    val journeyData: JourneyData
        get() = buildJourneyData(
            serverState,
            journeyAchievedIds,
            if (journeyXpTarget > 0) journeyXpTarget else nextXpMilestone(serverState.profile.xp)
        )

    // v1.5: daily Hinglish quote (rotates by Asia/Kolkata dayOfYear, shuffle
    // offset from the quote card's "Next Quote" tap).
    val currentDailyQuote: HinglishQuote get() = getDailyHinglishQuote(quoteIndexOffset)

    // v1.5: weekly report from the last 7 days of real server data.
    val weeklyReportCard: WeeklyReportCardUi
        get() {
            val today = LocalDate.now(KOLKATA)
            var weekXp = 0
            var bestLabel = "Today"
            var bestXp = 0
            var studiedDays = 0
            for (offset in 6L downTo 0L) {
                val d = today.minusDays(offset)
                val iso = d.toString()
                val xp = serverState.days[iso]?.xp ?: 0
                weekXp += xp
                if (xp > 0 || serverState.days[iso]?.studied == true) studiedDays++
                if (xp > bestXp) {
                    bestXp = xp
                    bestLabel = "${d.dayOfWeek.name.take(3).lowercase().replaceFirstChar { it.uppercase() }} (${d.dayOfMonth}/${d.monthValue})"
                }
            }
            return WeeklyReportCardUi(
                xpEarnedThisWeek = weekXp,
                lecturesDoneThisWeek = serverState.pt3ChaptersOnly.sumOf { it.lecturesDone },
                bestDayLabel = bestLabel,
                bestDayXp = bestXp,
                currentStreak = serverState.profile.streak,
                daysStudiedThisWeek = studiedDays
            )
        }
}

/**
 * v1.4 adapter ViewModel — SAME public API the AI Studio v1.4 screens were
 * written against (PlannerUiState + all action functions), but backed by the
 * PROVEN data layer (data/PlannerRepository + Logic.kt), NOT by the AI
 * Studio data layer that shipped in the export.
 *
 * v1.5 EXTENSION (24 Nov 2026): the AI Studio v1.5 screens expect the same
 * adapter PLUS celebrations (activeCelebration, lastBurstChapterId/Text),
 * the daily Hinglish quote (currentDailyQuote), the weekly report card
 * (weeklyReportCard), achievements (achievementsList), celebration-sound
 * toggle, and local-notification schedules (notificationSchedules,
 * hasNotificationPermission) with the matching action functions. All of
 * those are implemented HERE on top of the proven layer — the AI Studio
 * v1.5 ViewModel/Repository were again NOT adopted (same contract breaks
 * as v1.4, plus new ones: task ids from System.currentTimeMillis,
 * notes looked up by catalog string id, chest via xpEvents "chest-<date>"
 * instead of day.chestClaimed, daily-challenge bonus without checking the
 * 3 steps, its own reimplemented streak rules, and a WeeklyReportCardUi /
 * AchievementBadgeUi / HinglishQuote shape that does not match its own
 * screens). The reconciled display types live in data/MotivationModels.kt
 * (shaped to what HomeScreen/ProfileScreen actually read) and
 * WeeklyReportCardUi is defined in this file (ProfileScreen imports it
 * from the ui package).
 *
 * Why the AI data layer stays out: the AI Studio PlannerRepository /
 * PlannerServerModels do not implement the real planner-api.php contract
 * — login sends {username,password} (the API takes password-only JSON and
 * counts failures toward a 10-min block), save posts the raw state (the
 * API expects {"state": ...}), tasks are modelled as {id:String, date,
 * done, type} (the server uses {id:Int, plannedDate, isDone, subject,
 * chapterId} — adopting it would WIPE every task's date/done state on
 * first save), chapters read `lectures`/`done` (the server uses
 * `lecturesTotal`/`status`), profile drops `repairMonth`, and the
 * challenge/chest rules use different event ids than the web app (double
 * XP). The AI models survive only as DISPLAY types (PlannerServerState
 * etc.); they are built from the real PlannerState on every emission and
 * never serialised back to the server.
 */
class PlannerViewModel(application: Application) : AndroidViewModel(application) {

    // Proven data layer (v1.0–v1.3): raw-JSONObject state, load-before-save,
    // full-state save of all 107 chapters, boot-clobber guard, idempotent XP.
    private val repo = PlannerRepository(application.applicationContext)
    private val prefs = application.getSharedPreferences("pt3_ui_prefs", Context.MODE_PRIVATE)

    // v1.9: Practice Plan local store (ticks + Mistake Notebook).
    private val practiceStore = PracticeLocalStore(application.applicationContext)

    private var notesTimerJob: Job? = null

    private val _uiState = MutableStateFlow(
        PlannerUiState(
            themeMode = loadSavedThemeMode(),
            reminderSettings = loadSavedReminders(),
            celebrationSoundEnabled = prefs.getBoolean("celebration_sound", true),
            notificationSchedules = PT3NotificationScheduler.loadAllSchedules(application.applicationContext),
            hasNotificationPermission = PT3NotificationScheduler.hasNotificationPermission(application.applicationContext),
            journeyAchievedIds = loadJourneyAchievedIds(),
            journeyXpTarget = prefs.getInt("journey_xp_target", 0),
            practiceSnapshot = practiceStore.loadSnapshot()
        )
    )
    val uiState: StateFlow<PlannerUiState> = _uiState.asStateFlow()

    init {
        // v1.5: (re)schedule all enabled local notifications on launch
        // (idempotent — same PendingIntent per type; alarms survive reboot
        // only via the receiver's own reschedule, so a launch re-arm
        // covers the common case).
        PT3NotificationScheduler.scheduleAllEnabled(application.applicationContext)
        viewModelScope.launch {
            repo.state.collect { s -> s?.let { emitMapped(it) } }
        }
        viewModelScope.launch {
            repo.sync.collect { sync ->
                _uiState.update {
                    it.copy(
                        isSyncing = sync == SyncState.SYNCING || sync == SyncState.CHECKING,
                        syncStatusMessage = syncLabel(sync, repo.lastSyncMs)
                    )
                }
            }
        }
        viewModelScope.launch {
            repo.authExpired.collect { expired ->
                if (expired) {
                    repo.clearAuthExpired()
                    _uiState.update {
                        it.copy(
                            isAuthenticated = false,
                            authError = "Session khatam ho gaya — dobara login karo."
                        )
                    }
                }
            }
        }
        bootstrapSession()
        startInAppReminderLoop()
    }

    private fun loadSavedThemeMode(): ThemeMode {
        val raw = prefs.getString("theme_mode", ThemeMode.SYSTEM.name) ?: ThemeMode.SYSTEM.name
        return runCatching { ThemeMode.valueOf(raw) }.getOrDefault(ThemeMode.SYSTEM)
    }

    private fun loadSavedReminders(): ReminderSettings {
        return ReminderSettings(
            morningReminderEnabled = prefs.getBoolean("rem_morning", true),
            eveningIncompleteReminderEnabled = prefs.getBoolean("rem_evening", true),
            notesCountdownEnabled = prefs.getBoolean("rem_notes", true)
        )
    }

    // v1.6: Journey Map persistence — achieved milestone ids (append-only,
    // so the road never shrinks) + the current XP rung target.
    private fun loadJourneyAchievedIds(): Set<String> {
        return prefs.getStringSet("journey_achieved", emptySet())?.toSet() ?: emptySet()
    }

    fun setThemeMode(mode: ThemeMode) {
        prefs.edit().putString("theme_mode", mode.name).apply()
        _uiState.update { it.copy(themeMode = mode, bannerMessage = "Theme: ${mode.label}") }
    }

    // ---- v1.5: daily quote, celebration sound, local notifications ----------

    fun shuffleDailyQuote() {
        _uiState.update { it.copy(quoteIndexOffset = it.quoteIndexOffset + 1) }
    }

    fun setCelebrationSoundEnabled(enabled: Boolean) {
        prefs.edit().putBoolean("celebration_sound", enabled).apply()
        _uiState.update {
            it.copy(
                celebrationSoundEnabled = enabled,
                bannerMessage = if (enabled) "Celebration Sound ON 🔊" else "Celebration Sound Muted 🔇"
            )
        }
    }

    fun refreshNotificationPermissionStatus() {
        val ctx = getApplication<Application>().applicationContext
        _uiState.update {
            it.copy(
                hasNotificationPermission = PT3NotificationScheduler.hasNotificationPermission(ctx),
                notificationSchedules = PT3NotificationScheduler.loadAllSchedules(ctx)
            )
        }
    }

    fun updateNotificationSchedule(
        type: PT3NotificationType,
        enabled: Boolean,
        hour: Int,
        minute: Int
    ) {
        val ctx = getApplication<Application>().applicationContext
        val updatedList = PT3NotificationScheduler.saveAndSchedule(
            context = ctx,
            type = type,
            enabled = enabled,
            hour = hour,
            minute = minute
        )
        val timeFmt = "%02d:%02d".format(hour.coerceIn(0, 23), minute.coerceIn(0, 59))
        _uiState.update {
            it.copy(
                notificationSchedules = updatedList,
                bannerMessage = if (enabled) "${type.title} scheduled for $timeFmt" else "${type.title} turned OFF"
            )
        }
    }

    fun sendTestLocalNotification(type: PT3NotificationType) {
        val ctx = getApplication<Application>().applicationContext
        val sent = PT3NotificationScheduler.triggerImmediateNotification(
            context = ctx,
            type = type,
            isManualTest = true
        )
        _uiState.update {
            it.copy(
                hasNotificationPermission = PT3NotificationScheduler.hasNotificationPermission(ctx),
                bannerMessage = if (sent) "Sent '${type.title}' notification!" else "Grant Notification Permission first"
            )
        }
    }

    /**
     * Deep-link navigation when tapping a local notification. Destinations
     * come from PT3NotificationType.targetDestination ("HOME",
     * "PT3_REVISION", "NOTES", "PLAN_TASKS").
     */
    fun handleNotificationDestination(destination: String?) {
        if (destination.isNullOrBlank()) return
        when (destination) {
            "HOME" -> _uiState.update { it.copy(selectedTab = PT3Tab.HOME) }
            "PT3_REVISION" -> _uiState.update {
                it.copy(
                    selectedTab = PT3Tab.PT3_HUB,
                    selectedHubSubTab = PT3HubSubTab.REVISION
                )
            }
            "NOTES" -> _uiState.update {
                it.copy(
                    selectedTab = PT3Tab.PT3_HUB,
                    selectedHubSubTab = PT3HubSubTab.NOTES
                )
            }
            "PLAN_TASKS" -> _uiState.update {
                it.copy(
                    selectedTab = PT3Tab.PT3_HUB,
                    selectedHubSubTab = PT3HubSubTab.PLAN_TASKS
                )
            }
        }
    }

    // ---- mapping: real PlannerState -> display models -----------------------

    private fun mapToDisplay(s: PlannerState): PlannerServerState {
        val p = s.profile()
        val profile = ProfileState(
            xp = p.xp,
            level = levelOf(p.xp),
            streak = p.streak,
            savedStreak = p.savedStreak,
            longestStreak = p.longestStreak,
            lastStudyDate = p.lastStudyDate,
            stars = p.stars,
            freezes = p.freezes,
            goalXp = p.goalXp
        )
        val chapters = s.chapters().map { c ->
            ServerChapter(
                id = c.id,
                title = c.title,
                subject = c.subject,
                lectures = c.lecturesTotal,
                lecturesDone = c.lecturesDone,
                done = c.status == "done",
                revisionCount = c.revisionCount,
                track = c.track ?: if (c.id in 1..22) "pt3" else "preboard"
            )
        }
        val tasks = s.tasks().map { t ->
            PlannerTask(
                id = t.id.toString(),
                title = t.title,
                date = t.plannedDate,
                done = t.isDone,
                type = if (t.isNotes) "notes" else "task"
            )
        }
        val xpEvents = mutableMapOf<String, Any>()
        val xpObj = s.xpEventsJson()
        val xpKeys = xpObj.keys()
        while (xpKeys.hasNext()) xpEvents[xpKeys.next()] = 1
        val days = mutableMapOf<String, DayActivity>()
        val daysObj = s.daysJson()
        val dayKeys = daysObj.keys()
        while (dayKeys.hasNext()) {
            val k = dayKeys.next()
            val o = daysObj.optJSONObject(k) ?: continue
            val xp = o.optInt("xp", 0)
            days[k] = DayActivity(date = k, xp = xp, studied = xp > 0)
        }
        val revised = s.pt3RevisedIds().associateWith { true }
        return PlannerServerState(
            profile = profile,
            allChapters = chapters,
            tasks = tasks,
            xpEvents = xpEvents,
            days = days,
            pt3Revised = revised
        )
    }

    private fun emitMapped(s: PlannerState) {
        val display = mapToDisplay(s)
        val d = computeDerived(s)
        val ch = computeDailyChallenge(s, d)
        val quests = d.quests.mapIndexed { i, q ->
            DailyQuestStatus(id = i + 1, title = q.label, progress = q.have, target = q.need, isDone = q.done)
        }
        _uiState.update { cur ->
            cur.copy(
                serverState = display,
                realQuests = quests,
                realTodayXp = d.todayXp,
                realCountdownDays = d.examDaysLeft,
                realChallengeDone = ch.allDone,
                realChestClaimed = d.chestClaimed,
                // v1.6: persist the first real XP rung target (next 1000
                // above current XP) so the journey's XP node has a stable
                // target instead of recomputing on every emission.
                journeyXpTarget = if (cur.journeyXpTarget > 0) cur.journeyXpTarget
                    else if (display.profile.xp > 0) {
                        val t = nextXpMilestone(display.profile.xp)
                        prefs.edit().putInt("journey_xp_target", t).apply()
                        t
                    } else 0,
                // v1.5: badges from the real display state (title-mapped
                // notes check — same function the Notes tab uses).
                achievementsList = computeLiveAchievements(display, ::isNotesSectionDone),
                syncStatusMessage = syncLabel(repo.sync.value, repo.lastSyncMs)
            )
        }
    }

    private fun syncLabel(sync: SyncState, lastSyncMs: Long): String {
        if (sync == SyncState.SYNCED && lastSyncMs > 0) {
            val mins = ((System.currentTimeMillis() - lastSyncMs) / 60000).toInt()
            return if (mins <= 0) "Synced just now ✓" else "Synced $mins min ago ✓"
        }
        return when (sync) {
            SyncState.SYNCED -> "Synced ✓"
            SyncState.SYNCING, SyncState.CHECKING -> "Syncing…"
            SyncState.OFFLINE -> "Offline — saved on this phone"
            SyncState.ERROR, SyncState.PENDING -> "Sync pending — tap Sync"
            SyncState.IDLE -> "Not synced yet"
        }
    }

    // ---- auth (password-only, like the web planner) --------------------------

    fun bootstrapSession() {
        viewModelScope.launch {
            _uiState.update { it.copy(isCheckingSession = true, authError = null) }
            when (repo.boot()) {
                BootOutcome.OK, BootOutcome.OFFLINE_CACHED ->
                    _uiState.update { it.copy(isCheckingSession = false, isAuthenticated = true) }
                BootOutcome.NOT_AUTHED, BootOutcome.FAILED ->
                    _uiState.update { it.copy(isCheckingSession = false, isAuthenticated = false) }
            }
        }
    }

    /**
     * The username field on the login screen is cosmetic: planner-api.php
     * takes a password-only JSON login. The username is ignored on purpose.
     */
    fun login(username: String, password: String) {
        if (password.isBlank()) {
            _uiState.update { it.copy(authError = "Password daalo") }
            return
        }
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, authError = null) }
            when (repo.login(password)) {
                is PlannerApi.LoginResult.Ok ->
                    _uiState.update { it.copy(isLoading = false, isAuthenticated = true, bannerMessage = "Welcome back!") }
                is PlannerApi.LoginResult.WrongPassword ->
                    _uiState.update { it.copy(isLoading = false, authError = "Galat password — dobara try karo") }
                is PlannerApi.LoginResult.Blocked ->
                    _uiState.update { it.copy(isLoading = false, authError = "Bahut baar galat — 10 minute baad try karo") }
                is PlannerApi.LoginResult.NetworkError ->
                    _uiState.update { it.copy(isLoading = false, authError = "Login nahi ho paya — net check karke dobara try karo.") }
            }
        }
    }

    fun logout() {
        viewModelScope.launch {
            repo.logout()
            _uiState.update {
                it.copy(
                    isAuthenticated = false,
                    serverState = PlannerServerState(),
                    selectedTab = PT3Tab.HOME,
                    bannerMessage = "Signed out of glaxfy.in"
                )
            }
        }
    }

    // ---- mutations (all through the proven Logic.kt, XP feedback like v1.3) --
    // v1.5: celebrations. A mutation may carry a base celebration (task /
    // lecture / revision / chapter) plus an XP burst on a chapter card.
    // Milestone celebrations take priority over the base one: level-up >
    // daily-goal-met > streak milestone (7/14/30 or any multiple of 7).
    // When a celebration fires the banner is suppressed (the app only
    // shows the banner pill while no celebration is active) — the
    // celebration itself carries the message. All XP still comes from the
    // proven Logic.kt event ids; celebrations are display-only.

    private fun mutateWithXpFeedback(
        baseCelebration: CelebrationEvent? = null,
        burstChapterId: Int? = null,
        burstText: String = "+10 XP",
        action: (PlannerState) -> Unit
    ) {
        val before = repo.currentState()
        val beforeXp = before?.profile()?.xp ?: 0
        val beforeLevel = levelOf(beforeXp)
        val beforeTodayXp = before?.let { computeDerived(it).todayXp } ?: 0
        val beforeStreak = before?.profile()?.streak ?: 0
        val goalXp = before?.profile()?.goalXp ?: 30
        repo.mutate(action)
        checkDailyBonus()
        val after = repo.currentState()
        val afterXp = after?.profile()?.xp ?: beforeXp
        val gained = afterXp - beforeXp
        val newLevel = levelOf(afterXp)
        val afterTodayXp = after?.let { computeDerived(it).todayXp } ?: beforeTodayXp
        val afterStreak = after?.profile()?.streak ?: beforeStreak

        val milestone: CelebrationEvent? = when {
            newLevel > beforeLevel -> CelebrationEvent(
                kind = CelebrationKind.LEVEL_UP,
                title = "LEVEL UP! You reached Level $newLevel!",
                subtitle = "$afterXp Total XP • Next level at ${newLevel * 100} XP",
                xpText = "Lv.$newLevel ⚡"
            )
            beforeTodayXp < goalXp && afterTodayXp >= goalXp -> CelebrationEvent(
                kind = CelebrationKind.DAILY_GOAL_MET,
                title = "Daily Goal Complete! ($afterTodayXp / $goalXp XP)",
                subtitle = "Shandaar! Aaj ka XP target hit ho gaya!",
                xpText = "Goal Hit! 🎯"
            )
            afterStreak > beforeStreak &&
                (afterStreak == 7 || afterStreak == 14 || afterStreak == 30 || afterStreak % 7 == 0) -> CelebrationEvent(
                kind = CelebrationKind.STREAK_MILESTONE,
                title = "🔥 $afterStreak-Day Streak Milestone!",
                subtitle = "Freeze Shield earned! Keep the fire burning!",
                xpText = "$afterStreak d 🔥"
            )
            else -> baseCelebration
        }

        _uiState.update {
            it.copy(
                bannerMessage = if (milestone != null) null
                    else if (gained > 0) "+$gained XP ⚡" else it.bannerMessage,
                activeCelebration = milestone ?: it.activeCelebration,
                lastBurstChapterId = burstChapterId ?: it.lastBurstChapterId,
                lastBurstChapterText = if (burstChapterId != null) burstText else it.lastBurstChapterText,
                levelUpCelebrationLevel = if (newLevel > beforeLevel) newLevel else it.levelUpCelebrationLevel
            )
        }
        if (burstChapterId != null) {
            viewModelScope.launch {
                delay(900L)
                _uiState.update { state ->
                    if (state.lastBurstChapterId == burstChapterId) state.copy(lastBurstChapterId = null)
                    else state
                }
            }
        }
    }

    fun clearActiveCelebration() {
        _uiState.update { it.copy(activeCelebration = null) }
    }

    /** Daily Challenge all-done bonus (+10 XP, event auto-dc-bonus-<today>). */
    private fun checkDailyBonus() {
        val s = repo.currentState() ?: return
        val d = computeDerived(s)
        val ch = computeDailyChallenge(s, d)
        if (ch.bonusDue) {
            repo.mutate { awardXp(it, "task", "auto-dc-bonus-" + todayStr()) }
            _uiState.update { it.copy(bannerMessage = "🏆 Daily Challenge complete! +10 BONUS XP") }
        }
    }

    fun refreshFromServer(showPullIndicator: Boolean = true) {
        viewModelScope.launch {
            _uiState.update { it.copy(isRefreshing = showPullIndicator, isSyncing = true) }
            val ok = repo.refresh()
            _uiState.update {
                it.copy(
                    isRefreshing = false,
                    isSyncing = false,
                    syncStatusMessage = if (ok) "Synced from glaxfy.in ✓" else "Sync warning — dobara try karo",
                    bannerMessage = if (ok) "Fresh state loaded from server" else it.bannerMessage
                )
            }
        }
    }

    // ---- chapters (IDs 1–22 only; all 107 preserved by the repo) -------------

    fun addLectureToChapter(chapterId: Int) {
        if (chapterId !in 1..22) return
        val chTitle = repo.currentState()?.chapters()?.find { it.id == chapterId }?.title
            ?: "Chapter #$chapterId"
        mutateWithXpFeedback(
            baseCelebration = CelebrationEvent(
                kind = CelebrationKind.LECTURE_ADDED,
                title = "+1 Lecture Logged!",
                subtitle = "#$chapterId $chTitle",
                xpText = "+10 XP",
                chapterId = chapterId
            ),
            burstChapterId = chapterId,
            burstText = "+10 XP ⚡"
        ) { doLecturePlus(it, chapterId) }
    }

    fun addRevisionToChapter(chapterId: Int) {
        if (chapterId !in 1..22) return
        val chTitle = repo.currentState()?.chapters()?.find { it.id == chapterId }?.title
            ?: "Chapter #$chapterId"
        mutateWithXpFeedback(
            baseCelebration = CelebrationEvent(
                kind = CelebrationKind.REVISION_ADDED,
                title = "Revision Logged!",
                subtitle = "#$chapterId $chTitle",
                xpText = "+5 XP",
                chapterId = chapterId
            ),
            burstChapterId = chapterId,
            burstText = "+5 XP 🔁"
        ) { addRevision(it, chapterId) }
    }

    fun markChapterDone(chapterId: Int) {
        if (chapterId !in 1..22) return
        val chTitle = repo.currentState()?.chapters()?.find { it.id == chapterId }?.title
            ?: "Chapter #$chapterId"
        mutateWithXpFeedback(
            baseCelebration = CelebrationEvent(
                kind = CelebrationKind.CHAPTER_COMPLETE,
                title = "Chapter Complete! 🏆",
                subtitle = "#$chapterId $chTitle conquered!",
                xpText = "+30 XP",
                chapterId = chapterId
            ),
            burstChapterId = chapterId,
            burstText = "+30 XP 🏆"
        ) { doChapterDone(it, chapterId) }
    }

    fun undoChapterProgress(chapterId: Int) {
        if (chapterId !in 1..22) return
        repo.mutate { undoChapter(it, chapterId) }
        _uiState.update { it.copy(bannerMessage = "Chapter wapas Doing me kar diya") }
    }

    // ---- tasks CRUD -----------------------------------------------------------

    fun addTask(title: String, date: String = _uiState.value.selectedTaskDate, type: String = "task") {
        val cleanTitle = title.trim()
        if (cleanTitle.isEmpty()) return
        val effectiveDate = date.ifBlank { todayStr() }
        val finalTitle = if (type == "notes" && !cleanTitle.startsWith("Notes")) "Notes · $cleanTitle" else cleanTitle
        repo.mutate { state ->
            val newId = state.nextTaskId()
            val nt = JSONObject()
            nt.put("id", newId)
            nt.put("title", finalTitle)
            nt.put("subject", "")
            nt.put("plannedDate", effectiveDate)
            nt.put("isDone", false)
            nt.put("chapterId", JSONObject.NULL)
            val arr = state.tasksJson()
            val rebuilt = JSONArray()
            rebuilt.put(nt)
            for (i in 0 until arr.length()) rebuilt.put(arr.get(i))
            state.root.put("tasks", rebuilt)
            state.root.put("nextTaskId", newId + 1)
        }
        _uiState.update { it.copy(bannerMessage = "Task added for $effectiveDate") }
    }

    fun toggleTaskDone(taskId: String) {
        val id = taskId.toIntOrNull() ?: return
        val current = repo.currentState()?.task(id) ?: return
        val willBeDone = !current.isDone
        val xpValue = if (current.isNotes) 15 else 10
        val celebration = if (willBeDone) {
            CelebrationEvent(
                kind = CelebrationKind.TASK_DONE,
                title = "Task Completed! ✓",
                subtitle = current.title,
                xpText = "+$xpValue XP"
            )
        } else null
        mutateWithXpFeedback(baseCelebration = celebration) { doToggleTask(it, id, willBeDone) }
        if (!willBeDone) _uiState.update { it.copy(bannerMessage = "Task unchecked") }
    }

    fun deleteTask(taskId: String) {
        val id = taskId.toIntOrNull() ?: return
        repo.mutate { state ->
            val arr = state.tasksJson()
            val rebuilt = JSONArray()
            for (i in 0 until arr.length()) {
                val o = arr.optJSONObject(i) ?: continue
                if (o.optInt("id") != id) rebuilt.put(o)
            }
            state.root.put("tasks", rebuilt)
        }
        _uiState.update { it.copy(bannerMessage = "Task deleted") }
    }

    // ---- notes checklist ------------------------------------------------------
    // Notes sections map to real server tasks by deterministic title
    // ("Notes · <section title>"); toggling creates/ticks the task and awards
    // +15 XP via the standard task-<id> event, exactly like the web planner.
    // The AI catalog's string ids ("notes-chem-1") are NOT task ids and are
    // never stored; previously-done notes under older titles won't match a
    // catalog section (known limitation — data itself is untouched).

    private fun notesTaskTitle(sectionId: String): String? {
        val spec = PT3NotesCatalog.find { it.id == sectionId } ?: return null
        return "Notes · ${spec.sectionTitle}"
    }

    fun isNotesSectionDone(sectionId: String): Boolean {
        val title = notesTaskTitle(sectionId) ?: return false
        val s = repo.currentState() ?: return false
        val task = s.tasks().find { it.title == title } ?: return false
        return task.isDone || s.hasXpEvent("task-${task.id}")
    }

    fun toggleNotesSection(sectionId: String) {
        val spec = PT3NotesCatalog.find { it.id == sectionId } ?: return
        val title = "Notes · ${spec.sectionTitle}"
        val s = repo.currentState() ?: return
        val existing = s.tasks().find { it.title == title }
        val nextDone = !(existing?.isDone ?: false)
        if (existing == null && !nextDone) return
        if (existing == null) {
            mutateWithXpFeedback(
                baseCelebration = CelebrationEvent(
                    kind = CelebrationKind.TASK_DONE,
                    title = "Notes Section Complete!",
                    subtitle = "${spec.subjectCategory}: ${spec.sectionTitle}",
                    xpText = "+15 XP"
                )
            ) { state ->
                val newId = state.nextTaskId()
                val nt = JSONObject()
                nt.put("id", newId)
                nt.put("title", title)
                nt.put("subject", spec.subjectCategory)
                nt.put("plannedDate", todayStr())
                nt.put("isDone", true)
                nt.put("chapterId", JSONObject.NULL)
                val arr = state.tasksJson()
                val rebuilt = JSONArray()
                rebuilt.put(nt)
                for (i in 0 until arr.length()) rebuilt.put(arr.get(i))
                state.root.put("tasks", rebuilt)
                state.root.put("nextTaskId", newId + 1)
                award(state, "notes", "task-$newId")
                runDailyAutomation(state, "advance")
            }
            _uiState.update { it.copy(bannerMessage = "Notes completed: ${spec.sectionTitle} (+15 XP)") }
        } else {
            val celebration = if (nextDone) {
                CelebrationEvent(
                    kind = CelebrationKind.TASK_DONE,
                    title = "Notes Section Complete!",
                    subtitle = "${spec.subjectCategory}: ${spec.sectionTitle}",
                    xpText = "+15 XP"
                )
            } else null
            mutateWithXpFeedback(baseCelebration = celebration) { doToggleTask(it, existing.id, nextDone) }
            _uiState.update {
                it.copy(
                    bannerMessage = if (nextDone) "Notes completed: ${spec.sectionTitle} (+15 XP)" else "Notes section unchecked"
                )
            }
        }
    }

    // ---- PT-3 revision ticks (0 XP) --------------------------------------------

    fun togglePt3RevisionChapter(chapterId: Int) {
        if (chapterId !in 1..22) return
        repo.togglePt3Revised(chapterId)
        val revised = repo.currentState()?.pt3RevisedIds()?.contains(chapterId) == true
        _uiState.update {
            it.copy(
                bannerMessage = if (revised) "PT-3 Revision ticked (#$chapterId)" else "Revision tick cleared (#$chapterId)"
            )
        }
    }

    // ---- daily challenge, chest, goal tiers, streak repair ---------------------

    fun triggerDailyChallenge() {
        val s = repo.currentState() ?: return
        val d = computeDerived(s)
        val ch = computeDailyChallenge(s, d)
        when {
            !ch.allDone ->
                _uiState.update { it.copy(bannerMessage = "Pehle 3 steps poore karo — phir +10 BONUS XP") }
            ch.bonusDue -> {
                mutateWithXpFeedback(
                    baseCelebration = CelebrationEvent(
                        kind = CelebrationKind.LECTURE_ADDED,
                        title = "Daily Challenge Complete!",
                        subtitle = "High-Yield PT-3 Sprint Bonus Awarded",
                        xpText = "+10 XP"
                    )
                ) { awardXp(it, "task", "auto-dc-bonus-" + todayStr()) }
                _uiState.update { it.copy(bannerMessage = "🏆 Daily Challenge complete! +10 BONUS XP") }
            }
            else ->
                _uiState.update { it.copy(bannerMessage = "Daily Challenge already awarded today (+10 XP)") }
        }
    }

    fun claimRewardChest() {
        val s = repo.currentState() ?: return
        val d = computeDerived(s)
        if (d.chestClaimed) {
            _uiState.update { it.copy(bannerMessage = "Reward Chest already claimed today (+25 Stars)") }
            return
        }
        var claimed = false
        repo.mutate { claimed = checkChest(it) }
        _uiState.update {
            it.copy(
                activeCelebration = if (claimed) CelebrationEvent(
                    kind = CelebrationKind.CHEST_OPENED,
                    title = "Reward Chest Opened! ★",
                    subtitle = "All 3 Daily Quests Completed!",
                    xpText = "+25 Stars"
                ) else it.activeCelebration,
                bannerMessage = if (claimed) null
                else "Chest ke liye aaj chahiye: 2 lectures + 1 task + 1 revision"
            )
        }
    }

    fun selectDailyGoalTier(goalXp: Int) {
        val tier = PT3GoalTiers.find { it.xpPerDay == goalXp } ?: PT3GoalTiers[2]
        repo.mutate { it.putProfile(it.profile().copy(goalXp = tier.xpPerDay)) }
        _uiState.update { it.copy(bannerMessage = "Daily Goal set to ${tier.name} (${tier.xpPerDay} XP/day)") }
    }

    fun repairStreakFromSaved() {
        var repaired = false
        repo.mutate { repaired = repairStreak(it) }
        _uiState.update {
            it.copy(bannerMessage = if (repaired) "Streak repair ho gayi!" else "Repair abhi available nahi hai")
        }
    }

    // ---- in-app reminders (local only, 45s loop like the web planner) ----------

    private fun startInAppReminderLoop() {
        viewModelScope.launch {
            var morningShownToday = false
            var eveningShownToday = false
            var lastDay = todayStr()
            while (isActive) {
                delay(45_000L)
                val state = _uiState.value
                if (!state.isAuthenticated) continue
                val today = todayStr()
                if (today != lastDay) {
                    lastDay = today
                    morningShownToday = false
                    eveningShownToday = false
                }
                val hour = LocalTime.now(KOLKATA).hour
                val earnedToday = state.realTodayXp
                val goalXp = state.serverState.profile.goalXp
                if (state.reminderSettings.morningReminderEnabled && hour in 6..11 && !morningShownToday) {
                    morningShownToday = true
                    _uiState.update {
                        it.copy(bannerMessage = "Morning Reminder: Start STEP 0 Aaj Ka Checklist for PT-3!")
                    }
                } else if (
                    state.reminderSettings.eveningIncompleteReminderEnabled &&
                    hour >= 17 && earnedToday < goalXp && !eveningShownToday
                ) {
                    eveningShownToday = true
                    val remaining = (goalXp - earnedToday).coerceAtLeast(0)
                    _uiState.update {
                        it.copy(bannerMessage = "Evening Goal Alert: $remaining XP left to hit your $goalXp XP goal!")
                    }
                }
            }
        }
    }

    fun toggleMorningReminder(enabled: Boolean) {
        prefs.edit().putBoolean("rem_morning", enabled).apply()
        _uiState.update {
            it.copy(
                reminderSettings = it.reminderSettings.copy(morningReminderEnabled = enabled),
                bannerMessage = if (enabled) "Morning Kickoff Reminder ON" else "Morning Reminder OFF"
            )
        }
    }

    fun toggleEveningReminder(enabled: Boolean) {
        prefs.edit().putBoolean("rem_evening", enabled).apply()
        _uiState.update {
            it.copy(
                reminderSettings = it.reminderSettings.copy(eveningIncompleteReminderEnabled = enabled),
                bannerMessage = if (enabled) "Evening Goal Alert ON" else "Evening Goal Alert OFF"
            )
        }
    }

    fun startOrStopNotesCountdown(minutes: Int = 25) {
        val current = _uiState.value.reminderSettings
        if (current.isNotesTimerRunning) {
            notesTimerJob?.cancel()
            _uiState.update {
                it.copy(
                    reminderSettings = it.reminderSettings.copy(isNotesTimerRunning = false, notesTimerRemainingSec = 0),
                    bannerMessage = "Notes focus timer stopped"
                )
            }
            return
        }
        notesTimerJob?.cancel()
        val totalSeconds = minutes * 60
        _uiState.update {
            it.copy(
                reminderSettings = it.reminderSettings.copy(isNotesTimerRunning = true, notesTimerRemainingSec = totalSeconds),
                bannerMessage = "Notes Focus Timer started ($minutes min)"
            )
        }
        notesTimerJob = viewModelScope.launch {
            var remaining = totalSeconds
            while (remaining > 0 && isActive) {
                delay(1000L)
                remaining--
                _uiState.update {
                    it.copy(
                        reminderSettings = it.reminderSettings.copy(
                            notesTimerRemainingSec = remaining,
                            isNotesTimerRunning = remaining > 0
                        )
                    )
                }
            }
            if (remaining == 0) {
                _uiState.update { it.copy(bannerMessage = "Notes Sprint Complete! Tick your section for +15 XP.") }
            }
        }
    }

    // ---- shareable export -------------------------------------------------------

    fun buildShareableProgressSummary(): String {
        val s = repo.currentState() ?: return "PT-3 Planner — no data yet"
        val d = computeDerived(s)
        val p = s.profile()
        val totalRevised = s.pt3RevisedIds().size
        val todayTasksDone = d.todayTasks.count { it.isDone }
        return buildString {
            appendLine("📚 PT-3 Planner v1.6 — Progress Report")
            appendLine("Student: Mishbah • Class 10 PT-3 (4–5 Dec 2026)")
            appendLine("⏳ Exam Countdown: ${d.examDaysLeft} Days Left")
            appendLine("────────────────────────────────")
            appendLine("⚡ Level ${d.level} • ${p.xp} XP (Today: ${d.todayXp}/${d.goalXpVal} XP)")
            appendLine("🔥 Streak: ${p.streak} days (Best: ${p.longestStreak}d • Freezes: ${p.freezes}/2)")
            appendLine("⭐ Stars: ${p.stars}")
            appendLine("📖 PT-3 Chapters Done: ${d.pt3Done} / 22")
            appendLine("🗓️ PT-3 Revision Ticks: $totalRevised / 22 chapters")
            appendLine("🎯 Practice Plan: ${_uiState.value.practiceSnapshot.completedDaysCount}/13 din done (${_uiState.value.practiceSnapshot.resolvedMistakesCount}/${_uiState.value.practiceSnapshot.mistakes.size} mistakes fixed)")
            appendLine("📝 Notes Checklist: ${d.notesDone} / ${d.notesTasks.size} sections")
            appendLine("✅ Today's Checklist: $todayTasksDone / ${d.todayTasks.size} completed")
        }.trim()
    }

    // ---- navigation & filters ----------------------------------------------------

    fun selectTab(tab: PT3Tab) {
        _uiState.update { it.copy(selectedTab = tab) }
    }

    fun selectHubSubTab(subTab: PT3HubSubTab) {
        _uiState.update {
            it.copy(
                selectedTab = PT3Tab.PT3_HUB,
                selectedHubSubTab = subTab,
                isPracticeSubTabSelected = false
            )
        }
    }

    // ---- v1.6: Journey Map ------------------------------------------------------
    // Opening the map is when newly-completed milestones are detected: any
    // node that is DONE now but was not in the persisted achieved set gets
    // celebrated ONCE (existing v1.5 CelebrationOverlay — no second system)
    // and added to the set, so the road never shrinks. If the current XP
    // rung was crossed, the stored target rolls to the next 1000 and the
    // achieved rung stays on the road as a DONE node (see JourneyModel.kt).

    fun openJourneyMap() {
        val cur = _uiState.value
        val data = cur.journeyData
        val achieved = cur.journeyAchievedIds.toMutableSet()
        val newlyDone = data.milestones.filter {
            it.state == JourneyNodeState.DONE && it.id !in achieved
        }
        var xpTarget = if (cur.journeyXpTarget > 0) cur.journeyXpTarget
            else nextXpMilestone(data.currentXp)
        if (newlyDone.any { it.id == "xp-$xpTarget" }) {
            xpTarget = nextXpMilestone(data.currentXp)
            prefs.edit().putInt("journey_xp_target", xpTarget).apply()
        }
        if (newlyDone.isNotEmpty()) {
            achieved.addAll(newlyDone.map { it.id })
            prefs.edit().putStringSet("journey_achieved", achieved).apply()
            val first = newlyDone.first()
            _uiState.update {
                it.copy(
                    showJourneyMap = true,
                    journeyAchievedIds = achieved,
                    journeyXpTarget = xpTarget,
                    activeCelebration = CelebrationEvent(
                        kind = CelebrationKind.CHAPTER_COMPLETE,
                        title = "Journey Milestone! 🎉",
                        subtitle = first.title,
                        xpText = "Maza aa gaya! ✈️"
                    )
                )
            }
        } else {
            _uiState.update {
                it.copy(showJourneyMap = true, journeyXpTarget = xpTarget)
            }
        }
    }

    fun closeJourneyMap() {
        _uiState.update { it.copy(showJourneyMap = false) }
    }

    // ---- v1.9: Practice Plan (AI Studio v1.9) --------------------------------
    // Ticks + Mistake Notebook are local only (SharedPreferences) and give
    // NO XP — never touch the server state or the proven data/ layer.
    // Practice lives as a pill tab inside the PT-3 Hub (no full-screen
    // overlay); the Home card ticks directly.

    fun openPracticePlanScreen() {
        _uiState.update {
            it.copy(
                selectedTab = PT3Tab.PT3_HUB,
                isPracticeSubTabSelected = true
            )
        }
    }

    fun togglePracticeTick(itemId: String, day: PracticeDaySpec) {
        if (!day.isTickable) return
        val current = _uiState.value.practiceSnapshot
        val wasDayDone = current.isDayComplete(day)
        val wasItemTicked = current.isItemTicked(itemId)

        val updatedTicks = current.completedTicks.toMutableSet().apply {
            if (wasItemTicked) remove(itemId) else add(itemId)
        }
        practiceStore.saveCompletedTicks(updatedTicks)
        val updatedSnapshot = current.copy(completedTicks = updatedTicks)
        val nowDayDone = updatedSnapshot.isDayComplete(day)

        // A day JUST completed fires the existing v1.5 CelebrationOverlay
        // confetti burst — small, non-blocking, tap-through. NO XP.
        val celebration = if (!wasDayDone && nowDayDone) {
            CelebrationEvent(
                kind = CelebrationKind.CHAPTER_COMPLETE,
                title = "${day.dateLabel} Practice Done! 🔥",
                subtitle = "Maths Speed + Hindi Writing complete (${updatedSnapshot.completedDaysCount}/13 din done)",
                xpText = "${updatedSnapshot.completedDaysCount}/13 DIN"
            )
        } else {
            null
        }

        val banner = when {
            celebration != null -> null
            !wasItemTicked -> "Practice drill ticked! Roz thoda thoda, exam tak 💪"
            else -> "Practice drill unticked"
        }

        _uiState.update {
            it.copy(
                practiceSnapshot = updatedSnapshot,
                activeCelebration = celebration ?: it.activeCelebration,
                bannerMessage = banner ?: it.bannerMessage
            )
        }
    }

    fun addMistakeNote(text: String, subjectTag: String) {
        val trimmed = text.trim()
        if (trimmed.isEmpty()) return
        val current = _uiState.value.practiceSnapshot
        val newItem = MistakeNoteItem(
            id = "mistake_${System.currentTimeMillis()}",
            text = trimmed,
            subjectTag = subjectTag,
            isResolved = false,
            createdAtLabel = "Today"
        )
        val updatedList = listOf(newItem) + current.mistakes
        practiceStore.saveMistakes(updatedList)
        val updatedSnapshot = current.copy(mistakes = updatedList)
        _uiState.update {
            it.copy(
                practiceSnapshot = updatedSnapshot,
                bannerMessage = "Mistake saved in Notebook! 7 Dec tak re-solve karna ✍️"
            )
        }
    }

    fun toggleMistakeResolved(mistakeId: String) {
        val current = _uiState.value.practiceSnapshot
        val updatedList = current.mistakes.map { item ->
            if (item.id == mistakeId) item.copy(isResolved = !item.isResolved) else item
        }
        practiceStore.saveMistakes(updatedList)
        val updatedSnapshot = current.copy(mistakes = updatedList)
        _uiState.update {
            it.copy(
                practiceSnapshot = updatedSnapshot,
                bannerMessage = if (updatedSnapshot.resolvedMistakesCount > current.resolvedMistakesCount) {
                    "Shabash! Mistake re-solved (${updatedSnapshot.resolvedMistakesCount}/${updatedList.size} fixed) 🛠️"
                } else {
                    "Marked mistake for re-solving"
                }
            )
        }
    }

    fun deleteMistakeNote(mistakeId: String) {
        val current = _uiState.value.practiceSnapshot
        val updatedList = current.mistakes.filterNot { it.id == mistakeId }
        practiceStore.saveMistakes(updatedList)
        val updatedSnapshot = current.copy(mistakes = updatedList)
        _uiState.update {
            it.copy(
                practiceSnapshot = updatedSnapshot,
                bannerMessage = "Mistake removed from Notebook"
            )
        }
    }

    fun navigateFromJourney(milestone: JourneyMilestone) {
        _uiState.update { it.copy(showJourneyMap = false) }
        when (milestone.destination) {
            JourneyDestination.PT3_REVISION -> selectHubSubTab(PT3HubSubTab.REVISION)
            JourneyDestination.SYLLABUS -> selectTab(PT3Tab.SYLLABUS)
            JourneyDestination.PROFILE -> selectTab(PT3Tab.PROFILE)
            JourneyDestination.NONE -> Unit
        }
    }

    fun setQuickAddSheetOpen(open: Boolean) {
        _uiState.update { it.copy(isQuickAddSheetOpen = open) }
    }

    fun setHomeChecklistQuery(query: String) {
        _uiState.update { it.copy(homeChecklistQuery = query) }
    }

    fun setSyllabusSearchQuery(query: String) {
        _uiState.update { it.copy(syllabusSearchQuery = query) }
    }

    fun setSyllabusStatusFilter(filter: ChapterFilterStatus) {
        _uiState.update { it.copy(syllabusStatusFilter = filter) }
    }

    fun navigateToSubjectInSyllabus(group: SubjectGroup?) {
        _uiState.update { it.copy(selectedTab = PT3Tab.SYLLABUS, syllabusSubjectFilter = group) }
    }

    fun setFocusedChapterId(chapterId: Int?) {
        _uiState.update { it.copy(focusedChapterId = chapterId) }
    }

    fun setSelectedTaskDate(dateIso: String) {
        _uiState.update { it.copy(selectedTaskDate = dateIso) }
    }

    fun dismissBanner() {
        _uiState.update { it.copy(bannerMessage = null) }
    }

    fun dismissLevelUpCelebration() {
        _uiState.update { it.copy(levelUpCelebrationLevel = null) }
    }
}
