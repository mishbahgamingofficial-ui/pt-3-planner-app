package com.delta.pt3.ui

import com.delta.pt3.data.EXAM_WINDOW_START
import com.delta.pt3.data.KOLKATA
import com.delta.pt3.data.PREBOARD_WINDOW_START
import com.delta.pt3.data.PT3_REVISION_DAYS
import com.delta.pt3.data.PT3_REVISION_START
import com.delta.pt3.data.PlannerServerState
import com.delta.pt3.data.daysUntil
import java.time.LocalDate
import java.time.temporal.ChronoUnit

/**
 * v1.6 — Journey Map ("Exam tak ka rasta").
 *
 * Pure display model, computed ONLY from live server state (proven data
 * layer) + the real calendar + the persisted achieved-rung set (the
 * adapter owns that set — see PlannerViewModel.openJourneyMap).
 * No sample/demo data anywhere: every number (chapters done, revision
 * ticks, XP, streak, countdowns) comes from PlannerServerState.
 * Pre-board chapters are NOT listed here — the app stays PT-3 only
 * (22 chapters); pre-boards and boards appear only as exam-date
 * milestones on the road.
 *
 * Rolling goals (XP rungs 1000/2000/3000…, streak rungs 7/14/30) are
 * the tricky part: a naive "next rung" node could never show DONE and
 * the progress count would go BACKWARDS when a rung advances. So
 * achieved rungs stay on the road as DONE nodes (id "xp-<n>" /
 * "streak-<n>"), and the current rung follows them — the road grows
 * with achievements and progress never regresses.
 */
enum class JourneyNodeState {
    DONE,       // Achieved — checkmark, purple/gold fill
    CURRENT,    // Live goal right now — blue, gentle pulse
    LOCKED      // Future exam date — grey, lock
}

enum class JourneyDestination {
    NONE,
    PT3_REVISION,
    SYLLABUS,
    PROFILE
}

data class JourneyMilestone(
    val id: String,
    val title: String,
    val subtitle: String,
    val dateLabel: String,
    val state: JourneyNodeState,
    /** e.g. "19/22" — null when the milestone has no numeric progress. */
    val progressText: String?,
    /** 0f..1f for the progress bar — null when there is no progress. */
    val progressFraction: Float?,
    val destination: JourneyDestination
)

data class JourneyData(
    val milestones: List<JourneyMilestone>,
    /** Index of the node the paper plane sits on (first CURRENT, else last DONE). */
    val currentIndex: Int,
    val doneCount: Int,
    val totalCount: Int,
    /** Title of the next stop after the plane — shown on the Home card. */
    val nextTitle: String,
    val pt3DaysLeft: Int,
    val preboardDaysLeft: Int,
    val boardsDaysLeft: Int,
    val currentXp: Int,
    val nextXpTarget: Int
) {
    val progressFraction: Float
        get() = if (totalCount > 0) doneCount.toFloat() / totalCount.toFloat() else 0f
}

const val BOARD_WINDOW_START = "2027-02-16"
const val BOARD_WINDOW_END = "2027-03-09"
const val PREBOARD_WINDOW_END = "2026-12-15"
const val EXAM_WINDOW_END = "2026-12-05"

/**
 * Next XP milestone: the next multiple of 1000 above the current XP
 * (2964 XP -> 3000 XP). Once reached, the target rolls to the next 1000
 * and the achieved rung stays on the road as a DONE node.
 */
fun nextXpMilestone(xp: Int): Int = ((xp / 1000) + 1) * 1000

/** Next streak milestone from 7 / 14 / 30 days (30 is the cap). */
fun nextStreakMilestone(streak: Int): Int = when {
    streak < 7 -> 7
    streak < 14 -> 14
    else -> 30
}

private fun rungValue(id: String, prefix: String): Int? =
    id.removePrefix(prefix).toIntOrNull().takeIf { id.startsWith(prefix) }

fun buildJourneyData(
    serverState: PlannerServerState,
    achievedIds: Set<String> = emptySet(),
    xpTarget: Int = nextXpMilestone(serverState.profile.xp),
    today: LocalDate = LocalDate.now(KOLKATA)
): JourneyData {
    val profile = serverState.profile
    val pt3 = serverState.pt3ChaptersOnly
    val chaptersDone = pt3.count { it.done }
    val revisedCount = serverState.pt3Revised.size
    val xp = profile.xp
    val streak = profile.streak

    val revisionStart = LocalDate.parse(PT3_REVISION_START)
    val revisionEnd = revisionStart.plusDays((PT3_REVISION_DAYS - 1).toLong())
    val revisionDay = ChronoUnit.DAYS.between(revisionStart, today).toInt() + 1

    val streakTarget = nextStreakMilestone(streak)

    val pt3Days = daysUntil(EXAM_WINDOW_START)
    val preboardDays = daysUntil(PREBOARD_WINDOW_START)
    val boardsDays = daysUntil(BOARD_WINDOW_START)

    val examStart = LocalDate.parse(EXAM_WINDOW_START)
    val examEnd = LocalDate.parse(EXAM_WINDOW_END)
    val preboardStart = LocalDate.parse(PREBOARD_WINDOW_START)
    val preboardEnd = LocalDate.parse(PREBOARD_WINDOW_END)
    val boardsStart = LocalDate.parse(BOARD_WINDOW_START)
    val boardsEnd = LocalDate.parse(BOARD_WINDOW_END)

    fun examState(start: LocalDate, end: LocalDate): JourneyNodeState = when {
        today.isAfter(end) -> JourneyNodeState.DONE
        !today.isBefore(start) -> JourneyNodeState.CURRENT
        else -> JourneyNodeState.LOCKED
    }

    val milestones = ArrayList<JourneyMilestone>()

    milestones += JourneyMilestone(
        id = "revision-plan",
        title = "PT-3 Revision Plan",
        subtitle = "11 din ka day-wise plan — exam-day order",
        dateLabel = "23 Nov – 3 Dec 2026",
        state = if (today.isAfter(revisionEnd)) JourneyNodeState.DONE else JourneyNodeState.CURRENT,
        progressText = "Day ${revisionDay.coerceIn(1, PT3_REVISION_DAYS)}/$PT3_REVISION_DAYS",
        progressFraction = (revisionDay.coerceIn(0, PT3_REVISION_DAYS)).toFloat() / PT3_REVISION_DAYS.toFloat(),
        destination = JourneyDestination.PT3_REVISION
    )
    milestones += JourneyMilestone(
        id = "pt3-chapters",
        title = "PT-3 Chapters Done",
        subtitle = "Saare 22 chapters complete karne hain",
        dateLabel = "Syllabus • 22 chapters",
        state = if (chaptersDone >= 22) JourneyNodeState.DONE else JourneyNodeState.CURRENT,
        progressText = "$chaptersDone/22",
        progressFraction = chaptersDone.toFloat() / 22f,
        destination = JourneyDestination.SYLLABUS
    )
    milestones += JourneyMilestone(
        id = "pt3-revision",
        title = "22/22 Revision Ticks",
        subtitle = "Har chapter ek baar revise — PT-3 page pe tick",
        dateLabel = "Revision • no XP, sirf tracking",
        state = if (revisedCount >= 22) JourneyNodeState.DONE else JourneyNodeState.CURRENT,
        progressText = "$revisedCount/22",
        progressFraction = revisedCount.toFloat() / 22f,
        destination = JourneyDestination.PT3_REVISION
    )

    // XP rungs: achieved rungs stay as DONE nodes, then the current rung.
    val achievedXpRungs = achievedIds.mapNotNull { rungValue(it, "xp-") }.sorted()
    for (rung in achievedXpRungs) {
        milestones += JourneyMilestone(
            id = "xp-$rung",
            title = "$rung XP",
            subtitle = "XP milestone reached!",
            dateLabel = "$rung XP",
            state = JourneyNodeState.DONE,
            progressText = "$rung/$rung XP",
            progressFraction = 1f,
            destination = JourneyDestination.PROFILE
        )
    }
    milestones += JourneyMilestone(
        id = "xp-$xpTarget",
        title = "$xpTarget XP Tak",
        subtitle = "Agla XP milestone — lectures, tasks aur revision se",
        dateLabel = "$xp XP abhi",
        state = if (xp >= xpTarget) JourneyNodeState.DONE else JourneyNodeState.CURRENT,
        progressText = "$xp/$xpTarget XP",
        progressFraction = (xp.toFloat() / xpTarget.toFloat()).coerceIn(0f, 1f),
        destination = JourneyDestination.PROFILE
    )

    // Streak rungs: same pattern (7 / 14 / 30).
    val achievedStreakRungs = achievedIds.mapNotNull { rungValue(it, "streak-") }.sorted()
    for (rung in achievedStreakRungs) {
        milestones += JourneyMilestone(
            id = "streak-$rung",
            title = "$rung-Day Streak",
            subtitle = "Streak milestone reached!",
            dateLabel = "$rung din",
            state = JourneyNodeState.DONE,
            progressText = "$rung/$rung din",
            progressFraction = 1f,
            destination = JourneyDestination.PROFILE
        )
    }
    milestones += JourneyMilestone(
        id = "streak-$streakTarget",
        title = "$streakTarget-Day Streak",
        subtitle = "Roz padho, aag bujhne mat do",
        dateLabel = "$streak din ki streak abhi",
        state = if (streak >= streakTarget) JourneyNodeState.DONE else JourneyNodeState.CURRENT,
        progressText = "$streak/$streakTarget din",
        progressFraction = (streak.toFloat() / streakTarget.toFloat()).coerceIn(0f, 1f),
        destination = JourneyDestination.PROFILE
    )

    milestones += JourneyMilestone(
        id = "pt3-exam",
        title = "PT-3 Exam Day",
        subtitle = "Fri 4 Dec + Sat 5 Dec 2026 — pehla bada stop",
        dateLabel = "4–5 Dec 2026",
        state = examState(examStart, examEnd),
        progressText = null,
        progressFraction = null,
        destination = JourneyDestination.PT3_REVISION
    )
    milestones += JourneyMilestone(
        id = "preboard-exam",
        title = "Pre-Board Exams",
        subtitle = "10–15 Dec 2026 — poora syllabus, asli test",
        dateLabel = "10–15 Dec 2026",
        state = examState(preboardStart, preboardEnd),
        progressText = null,
        progressFraction = null,
        destination = JourneyDestination.NONE
    )
    milestones += JourneyMilestone(
        id = "boards-exam",
        title = "CBSE Boards 2027",
        subtitle = "16 Feb – 9 Mar 2027 — final destination",
        dateLabel = "16 Feb – 9 Mar 2027",
        state = examState(boardsStart, boardsEnd),
        progressText = null,
        progressFraction = null,
        destination = JourneyDestination.NONE
    )

    val doneCount = milestones.count { it.state == JourneyNodeState.DONE }
    val currentIndex = milestones.indexOfFirst { it.state == JourneyNodeState.CURRENT }
        .takeIf { it >= 0 }
        ?: milestones.indexOfLast { it.state == JourneyNodeState.DONE }.coerceAtLeast(0)
    val nextTitle = milestones.getOrNull(currentIndex)?.title ?: "CBSE Boards 2027"

    return JourneyData(
        milestones = milestones,
        currentIndex = currentIndex,
        doneCount = doneCount,
        totalCount = milestones.size,
        nextTitle = nextTitle,
        pt3DaysLeft = pt3Days,
        preboardDaysLeft = preboardDays,
        boardsDaysLeft = boardsDays,
        currentXp = xp,
        nextXpTarget = xpTarget
    )
}
