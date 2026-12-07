package com.delta.pt3.data

import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.time.temporal.ChronoUnit
import org.json.JSONObject

/**
 * Faithful port of the web planner's logic (index.html, Dropbox Edition v4).
 * Every rule below mirrors the web code line-for-line in behaviour:
 * XP values, idempotent event IDs, streak/freeze rules, chest rules,
 * runDailyAutomation, PT-3 revision ordering. Only the rendering differs.
 *
 * All dates use Asia/Kolkata, matching the server and the user's phone.
 */

val KOLKATA: ZoneId = ZoneId.of("Asia/Kolkata")
private val DATE_FMT: DateTimeFormatter = DateTimeFormatter.ISO_LOCAL_DATE

val XP_VALUES = mapOf(
    "lecture" to 10,
    "task" to 10,
    "notes" to 15,
    "chapter" to 30,
    "revision" to 5,
)
val STREAK_MILESTONES = listOf(3, 7, 14, 21, 30, 60, 100, 200, 365)
const val FREEZE_COST = 40
const val CHEST_STARS = 25

val LEVEL_TITLES = listOf(
    "", "Shuruaat", "Padhaku", "Focused", "Note Master", "PT-3 Ready",
    "Revision Racer", "Topper Mode", "95% Club", "Exam Slayer", "Legend",
)

val GOAL_TIERS = listOf(
    GoalTier(10, "Chill", "1 lecture"),
    GoalTier(20, "Steady", "2 lectures"),
    GoalTier(30, "Serious", "3 lectures + notes"),
    GoalTier(50, "Pre-Board Mode", "4 lectures + revision"),
)
data class GoalTier(val xp: Int, val name: String, val desc: String)

/** Dropbox Edition subject palette (WARM_SUBJECT_PALETTE in the web app). */
val SUBJECT_COLORS = mapOf(
    "History" to 0xFFEAB308.toInt(),
    "Geography" to 0xFF16A34A.toInt(),
    "Political Science" to 0xFF9333EA.toInt(),
    "Economics" to 0xFF0D9488.toInt(),
    "Physics" to 0xFF2563EB.toInt(),
    "Chemistry" to 0xFFDB2777.toInt(),
    "Biology" to 0xFF059669.toInt(),
    "Maths" to 0xFF7C3AED.toInt(),
    "Hindi" to 0xFFDC2626.toInt(),
    "English" to 0xFF0891B2.toInt(),
)
fun subjectColor(subject: String): Int = SUBJECT_COLORS[subject] ?: 0xFF2563EB.toInt()

const val PT3_SEED_COUNT = 22
const val EXAM_WINDOW_START = "2026-12-04"
const val EXAM_WINDOW_LABEL = "4–5 Dec 2026 (Fri–Sat)"
const val PREBOARD_WINDOW_START = "2026-12-10"
const val PT3_REVISION_START = "2026-11-23"
const val PT3_REVISION_DAYS = 11

fun todayStr(): String = LocalDate.now(KOLKATA).format(DATE_FMT)

fun shiftDateStr(dateStr: String, days: Int): String {
    return try {
        LocalDate.parse(dateStr, DATE_FMT).plusDays(days.toLong()).format(DATE_FMT)
    } catch (e: Exception) {
        dateStr
    }
}

fun daysUntil(dateStr: String): Int {
    return try {
        ChronoUnit.DAYS.between(LocalDate.now(KOLKATA), LocalDate.parse(dateStr, DATE_FMT)).toInt()
    } catch (e: Exception) {
        0
    }
}

fun levelOf(xp: Int): Int = xp / 100 + 1

fun levelTitle(level: Int): String =
    LEVEL_TITLES.getOrElse(level.coerceAtMost(LEVEL_TITLES.size - 1)) { "Legend" }.ifEmpty { "Legend" }

fun isAreasUpcoming(c: Chapter): Boolean =
    c.title == "Areas Related to Circles" && c.status != "done"

/** PT-3 = original 22 chapters: track "pt3", with id<=22 fallback when track is missing. */
fun pt3Chapters(state: PlannerState): List<Chapter> =
    state.chapters().filter { it.track == "pt3" || (it.track == null && it.id <= PT3_SEED_COUNT) }

/** Unfinished first (doing, then todo), done chapters last; consecutive picks mix subjects. */
fun pt3RevisionOrder(pt3: List<Chapter>): List<Chapter> {
    val unfinished = pt3.filter { it.status != "done" }
        .sortedWith(compareBy { if (it.status == "doing") 0 else 1 })
    val pool = (unfinished + pt3.filter { it.status == "done" }).toMutableList()
    val out = ArrayList<Chapter>()
    var lastSubj = ""
    while (pool.isNotEmpty()) {
        var idx = pool.indexOfFirst { it.subject != lastSubj }
        if (idx < 0) idx = 0
        val pick = pool.removeAt(idx)
        out.add(pick)
        lastSubj = pick.subject
    }
    return out
}

fun ensureDayJson(state: PlannerState, date: String): JSONObject {
    val days = state.daysJson()
    var day = days.optJSONObject(date)
    if (day == null) {
        day = JSONObject()
        day.put("date", date)
        day.put("xp", 0)
        day.put("lectures", 0)
        day.put("tasksDone", 0)
        day.put("revisions", 0)
        day.put("chestClaimed", false)
        day.put("freezeUsed", false)
        days.put(date, day)
        state.root.put("days", days)
    }
    return day
}

data class AwardResult(
    val awarded: Int,
    val freezeUsedNow: Boolean,
    val milestone: Int,
    val level: Int,
)

/**
 * Port of awardXp(): idempotent per eventId, streak rules, day counters.
 * Does NOT save — the caller (repository) saves after the action.
 */
fun awardXp(state: PlannerState, kind: String, eventId: String): AwardResult {
    var p = state.profile()
    if (state.hasXpEvent(eventId)) {
        return AwardResult(0, false, 0, levelOf(p.xp))
    }
    val amount = XP_VALUES[kind] ?: 0
    state.xpEventsJson().put(eventId, 1)
    val today = todayStr()
    val day = ensureDayJson(state, today)
    day.put("xp", day.optInt("xp", 0) + amount)
    when (kind) {
        "lecture", "chapter" -> day.put("lectures", day.optInt("lectures", 0) + 1)
        "task", "notes" -> day.put("tasksDone", day.optInt("tasksDone", 0) + 1)
        "revision" -> day.put("revisions", day.optInt("revisions", 0) + 1)
    }
    var freezeUsedNow = false
    var milestone = 0
    if (p.lastStudyDate != today) {
        if (p.lastStudyDate == shiftDateStr(today, -1)) {
            p = p.copy(streak = p.streak + 1)
        } else if (p.lastStudyDate == shiftDateStr(today, -2) && p.freezes > 0) {
            p = p.copy(freezes = p.freezes - 1, streak = p.streak + 1)
            freezeUsedNow = true
            ensureDayJson(state, shiftDateStr(today, -1)).put("freezeUsed", true)
        } else if (p.lastStudyDate == "") {
            p = p.copy(streak = 1)
        } else {
            if (p.streak > 0) p = p.copy(savedStreak = p.streak)
            p = p.copy(streak = 1)
        }
        if (p.streak > p.longestStreak) p = p.copy(longestStreak = p.streak)
        if (STREAK_MILESTONES.contains(p.streak)) milestone = p.streak
        p = p.copy(lastStudyDate = today)
    }
    p = p.copy(xp = p.xp + amount)
    state.putProfile(p)
    return AwardResult(amount, freezeUsedNow, milestone, levelOf(p.xp))
}

/** Port of the auto-chest check inside award()/runDailyAutomation. */
fun checkChest(state: PlannerState): Boolean {
    val today = todayStr()
    val day = state.day(today) ?: return false
    if (day.chestClaimed) return false
    if (!(day.lectures >= 2 && day.tasksDone >= 1 && day.revisions >= 1)) return false
    var p = state.profile()
    val freezeGranted = p.streak > 0 && p.streak % 7 == 0 && p.freezes < 2
    p = p.copy(
        stars = p.stars + CHEST_STARS,
        freezes = if (freezeGranted) p.freezes + 1 else p.freezes,
    )
    state.putProfile(p)
    state.dayJson(today)?.put("chestClaimed", true)
    return true
}

/** Port of award(): XP + auto-chest. Returns the award result. */
fun award(state: PlannerState, kind: String, eventId: String): AwardResult {
    val res = awardXp(state, kind, eventId)
    if (res.awarded > 0) checkChest(state)
    return res
}

/**
 * Port of runDailyAutomation(reason). Sections 1-6, exactly as the web app:
 * 1. streak/freeze reconciliation, 2. overdue rollover, 3. notes target pull,
 * 4. chapter promotion (min 2 active), 5. daily lecture task generation,
 * 6. auto chest claim. Returns true if the state was mutated.
 * (autoDetectSlot for "boot"/"midnight" is UI-only and skipped.)
 */
fun runDailyAutomation(state: PlannerState, reason: String): Boolean {
    val today = todayStr()
    var mutated = false
    var p = state.profile()
    val yesterday = shiftDateStr(today, -1)
    val twoDaysAgo = shiftDateStr(today, -2)

    // 1. AUTO STREAK & SILENT FREEZE RECONCILIATION
    if (p.lastStudyDate == twoDaysAgo && p.freezes > 0) {
        val yDay = ensureDayJson(state, yesterday)
        if (!yDay.optBoolean("freezeUsed", false)) {
            p = p.copy(freezes = p.freezes - 1, lastStudyDate = yesterday)
            yDay.put("freezeUsed", true)
            mutated = true
        }
    } else if (p.lastStudyDate.isNotEmpty() && p.lastStudyDate < yesterday &&
        !(p.lastStudyDate == twoDaysAgo && p.freezes > 0)
    ) {
        if (p.streak > 0) {
            p = p.copy(
                savedStreak = maxOf(p.savedStreak, p.streak),
                streak = 0,
            )
            mutated = true
        }
    }
    state.putProfile(p)

    // 2. AUTO ROLLOVER: pending tasks before today move to today.
    val tasksArr = state.tasksJson()
    for (i in 0 until tasksArr.length()) {
        val t = tasksArr.optJSONObject(i) ?: continue
        if (!t.optBoolean("isDone", false) && t.optString("plannedDate", "") < today) {
            if (!t.has("rolledFrom")) t.put("rolledFrom", t.optString("plannedDate", ""))
            t.put("plannedDate", today)
            mutated = true
        }
    }

    // 3. AUTO NOTES TARGET PULL: ensure today has a copy-notes target.
    val allTasks = state.tasks()
    val pendingNotesAll = allTasks.filter { it.isNotes && !it.isDone }
    val todayNotesActive = allTasks.filter { it.isNotes && it.plannedDate == today }
    if (pendingNotesAll.isNotEmpty() && todayNotesActive.isEmpty()) {
        val nextNote = pendingNotesAll.minByOrNull { it.plannedDate }!!
        val tj = state.taskJson(nextNote.id)
        if (tj != null) {
            if (!tj.has("rolledFrom") && tj.optString("plannedDate", "") != today) {
                tj.put("rolledFrom", tj.optString("plannedDate", ""))
            }
            tj.put("plannedDate", today)
            mutated = true
        }
    }

    // 4. AUTO CHAPTER PROMOTION: at least 2 active (doing/focus) chapters.
    val chapters = state.chapters()
    var activeChaps = chapters.filter { it.status != "done" && !isAreasUpcoming(it) && (it.status == "doing" || it.isFocus) }
    if (activeChaps.size < 2) {
        val todoChaps = chapters.filter { it.status == "todo" && !isAreasUpcoming(it) }
        var idx = 0
        while (activeChaps.size < 2 && idx < todoChaps.size) {
            val pick = todoChaps[idx++]
            state.chapterJson(pick.id)?.put("status", "doing")?.put("isFocus", true)
            activeChaps = activeChaps + pick.copy(status = "doing", isFocus = true)
            mutated = true
        }
    }

    // 5. AUTO DAILY PLAN LECTURE TASK GENERATION
    val focusActive = state.chapters()
        .filter { it.status != "done" && !isAreasUpcoming(it) && (it.isFocus || it.status == "doing") }
        .sortedByDescending { if (it.isFocus) 1 else 0 }
    if (focusActive.isNotEmpty()) {
        val topChap = focusActive[0]
        val nextLecNum = (if (topChap.lecturesTotal > 0) minOf(topChap.lecturesDone, topChap.lecturesTotal) else topChap.lecturesDone) + 1
        val expectedTitle = if (topChap.lecturesTotal > 0 && topChap.lecturesDone >= topChap.lecturesTotal) {
            topChap.title + " — Final Revision & Chapter Done"
        } else {
            topChap.title + " — Lecture " + nextLecNum
        }
        val hasTodayLecTask = state.tasks().any { t ->
            t.plannedDate == today && !t.isNotes &&
                (t.chapterId == topChap.id || t.title.startsWith(topChap.title))
        }
        if (!hasTodayLecTask) {
            val newId = state.nextTaskId()
            val nt = JSONObject()
            nt.put("id", newId)
            nt.put("title", expectedTitle)
            nt.put("subject", topChap.subject)
            nt.put("plannedDate", today)
            nt.put("isDone", false)
            nt.put("chapterId", topChap.id)
            nt.put("autoGenerated", true)
            // unshift: new task first
            val rebuilt = org.json.JSONArray()
            rebuilt.put(nt)
            for (i in 0 until tasksArr.length()) rebuilt.put(tasksArr.get(i))
            state.root.put("tasks", rebuilt)
            state.root.put("nextTaskId", newId + 1)
            mutated = true
        }
    }

    // 6. AUTO CHEST CLAIM IF ALL 3 QUESTS DONE TODAY
    if (checkChest(state)) mutated = true

    if (mutated) {
        state.root.put("updatedAt", java.time.Instant.now().toString())
    }
    return mutated
}

fun repairStreak(state: PlannerState): Boolean {
    var p = state.profile()
    val today = todayStr()
    val month = today.substring(0, 7)
    if (p.savedStreak <= 0) return false
    if (p.repairMonth == month) return false
    if (p.lastStudyDate != today) return false
    p = p.copy(
        streak = p.savedStreak + p.streak,
        longestStreak = maxOf(p.longestStreak, p.savedStreak + p.streak),
        savedStreak = 0,
        repairMonth = month,
    )
    state.putProfile(p)
    return true
}

fun doToggleTask(state: PlannerState, taskId: Int, done: Boolean) {
    val tj = state.taskJson(taskId) ?: return
    tj.put("isDone", done)
    if (!done) return
    val title = tj.optString("title", "")
    award(state, if (title.startsWith("Notes")) "notes" else "task", "task-$taskId")
    runDailyAutomation(state, "advance")
}

fun doChapterDone(state: PlannerState, chapterId: Int) {
    val cj = state.chapterJson(chapterId) ?: return
    val title = cj.optString("title", "")
    cj.put("status", "done")
    cj.put("isFocus", false)
    val today = todayStr()
    val tasksArr = state.tasksJson()
    for (i in 0 until tasksArr.length()) {
        val t = tasksArr.optJSONObject(i) ?: continue
        if (!t.optBoolean("isDone", false) && t.optString("plannedDate", "") == today &&
            (t.optInt("chapterId", -1) == chapterId || t.optString("title", "").startsWith(title))
        ) {
            t.put("isDone", true)
        }
    }
    award(state, "chapter", "chap-$chapterId")
    runDailyAutomation(state, "advance")
}

fun doLecturePlus(state: PlannerState, chapterId: Int) {
    val cj = state.chapterJson(chapterId) ?: return
    val total = cj.optInt("lecturesTotal", 0)
    val done = cj.optInt("lecturesDone", 0)
    val nd = if (total > 0) minOf(total, done + 1) else done + 1
    if (nd <= done) return
    cj.put("lecturesDone", nd)
    val title = cj.optString("title", "")
    val today = todayStr()
    val tasksArr = state.tasksJson()
    for (i in 0 until tasksArr.length()) {
        val t = tasksArr.optJSONObject(i) ?: continue
        if (!t.optBoolean("isDone", false) && t.optString("plannedDate", "") == today &&
            !t.optString("title", "").startsWith("Notes") &&
            (t.optInt("chapterId", -1) == chapterId || t.optString("title", "").startsWith(title))
        ) {
            if (total > 0 && nd >= total) t.put("isDone", true)
            else t.put("title", "$title — Lecture ${nd + 1}")
        }
    }
    award(state, "lecture", "lec-$chapterId-$nd")
    if (total > 0 && nd >= total) {
        doChapterDone(state, chapterId)
    }
}

fun addRevision(state: PlannerState, chapterId: Int) {
    val cj = state.chapterJson(chapterId) ?: return
    val nr = minOf(50, cj.optInt("revisionCount", 0) + 1)
    if (nr > cj.optInt("revisionCount", 0)) {
        cj.put("revisionCount", nr)
        award(state, "revision", "rev-$chapterId-$nr")
    }
}

fun undoChapter(state: PlannerState, chapterId: Int) {
    val cj = state.chapterJson(chapterId) ?: return
    if (cj.optString("status", "") == "done") cj.put("status", "doing")
    val total = cj.optInt("lecturesTotal", 0)
    val done = cj.optInt("lecturesDone", 0)
    if (total > 0 && done >= total) cj.put("lecturesDone", total - 1)
}

data class Quest(val label: String, val have: Int, val need: Int) {
    val done: Boolean get() = have >= need
}

data class Derived(
    val todayTasks: List<Task>,
    val overdueTasks: List<Task>,
    val notesTasks: List<Task>,
    val notesDone: Int,
    val todayNotesTasks: List<Task>,
    val overdueNotesTasks: List<Task>,
    val todayOtherTasks: List<Task>,
    val lectureTargets: List<Chapter>,
    val focusChapters: List<Chapter>,
    val doingChapters: List<Chapter>,
    val weakestSubject: String?,
    val todayXp: Int,
    val goalXpVal: Int,
    val goalPct: Int,
    val quests: List<Quest>,
    val questsDoneCount: Int,
    val allQuestsDone: Boolean,
    val chestClaimed: Boolean,
    val pt3Chapters: List<Chapter>,
    val pt3Done: Int,
    val pt3Pct: Int,
    val examDaysLeft: Int,
    val level: Int,
    val xpInLevel: Int,
    val todayPendingCount: Int,
)

/** Port of derived() — computed live from state. Weakest is computed over PT-3 only (display). */
fun computeDerived(state: PlannerState): Derived {
    val chapters = state.chapters()
    val tasks = state.tasks()
    val p = state.profile()
    val today = todayStr()
    val todayTasks = tasks.filter { it.plannedDate == today }
    val overdueTasks = tasks.filter { it.plannedDate < today && !it.isDone }
    val notesTasks = tasks.filter { it.isNotes }
    val notesDone = notesTasks.count { it.isDone }
    val todayNotesTasks = notesTasks.filter { it.plannedDate == today }
    val overdueNotesTasks = notesTasks.filter { it.plannedDate < today && !it.isDone }
    val todayOtherTasks = todayTasks.filter { !it.isNotes }
    val lectureTargets = chapters.filter { it.status != "done" && !isAreasUpcoming(it) && (it.status == "doing" || it.isFocus) }
    val focusChapters = chapters.filter { it.isFocus && it.status != "done" && !isAreasUpcoming(it) }
    val doingChapters = chapters.filter { it.status == "doing" && !isAreasUpcoming(it) }
    // Weakest PT-3 subject by chapters left.
    var weakest: String? = null
    var weakestLeft = 0
    var weakestRatio = 0.0
    val bySubject = LinkedHashMap<String, Pair<Int, Int>>() // subject -> (total, left)
    for (c in pt3Chapters(state)) {
        if (isAreasUpcoming(c)) continue
        val e = bySubject[c.subject] ?: (0 to 0)
        bySubject[c.subject] = (e.first + 1) to (e.second + if (c.status != "done") 1 else 0)
    }
    for ((subject, e) in bySubject) {
        if (e.second == 0) continue
        val ratio = e.second.toDouble() / e.first
        if (weakest == null || e.second > weakestLeft || (e.second == weakestLeft && ratio > weakestRatio)) {
            weakest = subject; weakestLeft = e.second; weakestRatio = ratio
        }
    }
    val day = state.day(today)
    val todayXp = day?.xp ?: 0
    val goalXpVal = if (p.goalXp > 0) p.goalXp else 20
    val goalPct = minOf(100, (todayXp * 100 / maxOf(1, goalXpVal)))
    val quests = listOf(
        Quest("2 lectures khatam karo", day?.lectures ?: 0, 2),
        Quest("1 task / notes task tick karo", day?.tasksDone ?: 0, 1),
        Quest("Kisi 1 topic ki revision", day?.revisions ?: 0, 1),
    )
    val questsDoneCount = quests.count { it.done }
    val pt3 = pt3Chapters(state)
    val pt3Done = pt3.count { it.status == "done" }
    val pt3Pct = if (pt3.isNotEmpty()) (pt3Done * 100 / pt3.size) else 0
    return Derived(
        todayTasks = todayTasks,
        overdueTasks = overdueTasks,
        notesTasks = notesTasks,
        notesDone = notesDone,
        todayNotesTasks = todayNotesTasks,
        overdueNotesTasks = overdueNotesTasks,
        todayOtherTasks = todayOtherTasks,
        lectureTargets = lectureTargets,
        focusChapters = focusChapters,
        doingChapters = doingChapters,
        weakestSubject = weakest,
        todayXp = todayXp,
        goalXpVal = goalXpVal,
        goalPct = goalPct,
        quests = quests,
        questsDoneCount = questsDoneCount,
        allQuestsDone = questsDoneCount == 3,
        chestClaimed = day?.chestClaimed ?: false,
        pt3Chapters = pt3,
        pt3Done = pt3Done,
        pt3Pct = pt3Pct,
        examDaysLeft = daysUntil(EXAM_WINDOW_START),
        level = levelOf(p.xp),
        xpInLevel = p.xp % 100,
        todayPendingCount = todayTasks.count { !it.isDone } + overdueNotesTasks.size + lectureTargets.size,
    )
}

data class ChallengeStep(
    val num: Int,
    val done: Boolean,
    val title: String,
    val sub: String,
    val buttonText: String,
    /** "lecture" | "notes" | "revision" | "goto" */
    val kind: String,
    val chapterId: Int?,
    val taskId: Int?,
)

data class DailyChallenge(
    val steps: List<ChallengeStep>,
    val doneCount: Int,
    val allDone: Boolean,
    /** True when the all-done +10 XP bonus still needs awarding. */
    val bonusDue: Boolean,
)

/** Port of getAutoDailyChallenge(). Bonus awarding is left to the caller (idempotent). */
fun computeDailyChallenge(state: PlannerState, d: Derived): DailyChallenge {
    val today = todayStr()
    val day = state.day(today)
    val lecturesToday = day?.lectures ?: 0
    val tasksDoneToday = day?.tasksDone ?: 0
    val revisionsToday = day?.revisions ?: 0
    val sortedLec = d.lectureTargets.sortedByDescending { if (it.isFocus) 1 else 0 }
    val topChap = sortedLec.firstOrNull()
        ?: state.chapters().firstOrNull { it.status != "done" }
        ?: state.chapters().firstOrNull()
    val nextLecN = topChap?.let {
        (if (it.lecturesTotal > 0) minOf(it.lecturesDone, it.lecturesTotal) else it.lecturesDone) + 1
    } ?: 1
    val pendingNote = (d.overdueNotesTasks + d.todayNotesTasks.filter { !it.isDone }).firstOrNull()
        ?: d.notesTasks.firstOrNull { !it.isDone }
    val doneTodayNote = d.todayNotesTasks.any { it.isDone } || tasksDoneToday >= 1
    val steps = listOf(
        ChallengeStep(
            num = 1, done = lecturesToday >= 1,
            title = topChap?.let { "${it.subject} · ${it.title} — Lecture $nextLecN" } ?: "1 Lecture Complete Karo",
            sub = "Auto-selected focus lecture · +10 XP",
            buttonText = if (lecturesToday >= 1) "Done ✓" else "▶ Done (+10 XP)",
            kind = if (topChap != null) "lecture" else "goto",
            chapterId = topChap?.id, taskId = null,
        ),
        ChallengeStep(
            num = 2, done = doneTodayNote,
            title = pendingNote?.title?.removePrefix("Notes · ") ?: "Aaj ka Copy Note Complete!",
            sub = "17 Nov Copy Target · +15 XP",
            buttonText = if (doneTodayNote && (pendingNote == null || pendingNote.isDone)) "Done ✓" else "✓ Likh Liya (+15 XP)",
            kind = if (pendingNote != null && !pendingNote.isDone) "notes" else "goto",
            chapterId = null, taskId = pendingNote?.id,
        ),
        ChallengeStep(
            num = 3, done = revisionsToday >= 1,
            title = "${d.weakestSubject ?: topChap?.subject ?: "NCERT"} — Quick 10-Min Formula/Point Recall",
            sub = "Weakest subject auto-boost · +5 XP",
            buttonText = if (revisionsToday >= 1) "Done ✓" else "+1 Rev (+5 XP)",
            kind = if (topChap != null) "revision" else "goto",
            chapterId = topChap?.id, taskId = null,
        ),
    )
    val doneCount = steps.count { it.done }
    val allDone = doneCount == 3
    val bonusKey = "auto-dc-bonus-$today"
    return DailyChallenge(
        steps = steps,
        doneCount = doneCount,
        allDone = allDone,
        bonusDue = allDone && !state.hasXpEvent(bonusKey),
    )
}
