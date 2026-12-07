package com.delta.pt3.data

import java.time.LocalDate
import java.time.ZoneId

/**
 * PT-3 Planner v1.5 Motivation Features (display-only — no server data):
 * 1. Daily Hinglish Motivational Quotes (rotates daily by Asia/Kolkata
 *    dayOfYear + tap-to-shuffle offset)
 * 2. Achievements / Badges computed live from the real display state
 * 3. (Weekly Report Card is computed in ui/PlannerViewModel — its
 *    WeeklyReportCardUi type lives in the ui package, as ProfileScreen
 *    imports it from there.)
 *
 * v1.5 integration note: the AI Studio export defined these types THREE
 * different ways (MotivationModels.kt, the AI ViewModel's inline list, and
 * what ProfileScreen/HomeScreen actually read) — none of them agreed:
 * HinglishQuote had no `tag` (HomeScreen reads quote.tag), and
 * AchievementBadgeUi had `description`/`progressLabel` (ProfileScreen
 * reads badge.subtitle / badge.emoji / badge.progressText). This file is
 * the reconciled version, shaped to what the SCREENS read. The quote
 * texts are the AI Studio v1.5 ones (one fixed: "bachayega" was written
 * with Urdu-script letters in the export).
 */

data class HinglishQuote(
    val quote: String,
    val subtext: String,
    val tag: String
)

val HinglishQuotesCatalog: List<HinglishQuote> = listOf(
    HinglishQuote(
        quote = "PT-3 bas kuch din door hai — aaj ka STEP 0 khatam kar, 95+ pakka!",
        subtext = "Discipline beats last-minute panic • Start with 1 task now",
        tag = "PT-3 FOCUS"
    ),
    HinglishQuote(
        quote = "Abhi ka ek lecture kal ke 3 ghante ka tension bachayega!",
        subtext = "+10 XP per lecture • Build momentum chapter by chapter",
        tag = "MOMENTUM"
    ),
    HinglishQuote(
        quote = "Aaj aalas kiya to streak toot jayega — uth aur 20 XP maar de!",
        subtext = "Consistency is your superpower for 4–5 Dec PT-3 exams",
        tag = "STREAK"
    ),
    HinglishQuote(
        quote = "Maths ke Circles aur Physics ke Numericals — jitna practice, utna full marks!",
        subtext = "Tick your Notes & Revision chapters today",
        tag = "PRACTICE"
    ),
    HinglishQuote(
        quote = "Topper koi alag nahi hota, bas roz apna Daily Goal complete karta hai.",
        subtext = "Complete all 3 Daily Quests to unlock +25 Stars Chest",
        tag = "DAILY GOAL"
    ),
    HinglishQuote(
        quote = "22 chapters hi to hain — roz 2 revise kar, 3 Dec tak full syllabus lock!",
        subtext = "Follow the 11-Day PT-3 Revision Plan step by step",
        tag = "REVISION PLAN"
    ),
    HinglishQuote(
        quote = "Chhote-chhote wins se hi bada score banta hai — ek aur tick lagao!",
        subtext = "Every lecture, task, and notes section pushes your Level up",
        tag = "SMALL WINS"
    )
)

fun getDailyHinglishQuote(shuffleOffset: Int = 0): HinglishQuote {
    val daySeed = LocalDate.now(ZoneId.of("Asia/Kolkata")).dayOfYear + shuffleOffset
    val index = daySeed.coerceAtLeast(0) % HinglishQuotesCatalog.size
    return HinglishQuotesCatalog[index]
}

data class AchievementBadgeUi(
    val id: String,
    val title: String,
    val subtitle: String,
    val emoji: String,
    val progressText: String,
    val progressFraction: Float,
    val isUnlocked: Boolean
)

/**
 * Live badges from the real display state. `isNotesSectionDone` is the
 * adapter's title-mapped check ("Notes · <section>" task) — the AI
 * string-id lookup ("task-<sectionId>") never matches a real task.
 * hasOpenedChest: stars only ever come from chests (+25 each), so
 * stars >= 25 means at least one chest was opened.
 */
fun computeLiveAchievements(
    state: PlannerServerState,
    isNotesSectionDone: (String) -> Boolean
): List<AchievementBadgeUi> {
    val profile = state.profile
    val pt3Chapters = state.pt3ChaptersOnly
    val bestStreak = maxOf(profile.streak, profile.longestStreak, profile.savedStreak)
    val totalLectures = pt3Chapters.sumOf { it.lecturesDone }
    val revisedCount = (1..22).count { state.pt3Revised[it] == true }
    val doneChaptersCount = pt3Chapters.count { it.done }
    val notesDoneCount = PT3NotesCatalog.count { isNotesSectionDone(it.id) }
    val hasOpenedChest = profile.stars >= 25 || state.xpEvents.keys.any { it.startsWith("chest-") }

    return listOf(
        AchievementBadgeUi(
            id = "badge_7d_streak",
            title = "7-Day Streak Flame",
            subtitle = "Study 7 days in a row & earn a Streak Freeze",
            emoji = "🔥",
            progressText = "${bestStreak.coerceAtMost(7)} / 7 days",
            progressFraction = (bestStreak / 7f).coerceIn(0f, 1f),
            isUnlocked = bestStreak >= 7
        ),
        AchievementBadgeUi(
            id = "badge_1000_xp",
            title = "1000 XP Scholar",
            subtitle = "Reach 1,000 total XP (Level 11+)",
            emoji = "⚡",
            progressText = "${profile.xp.coerceAtMost(1000)} / 1000 XP",
            progressFraction = (profile.xp / 1000f).coerceIn(0f, 1f),
            isUnlocked = profile.xp >= 1000
        ),
        AchievementBadgeUi(
            id = "badge_22_revised",
            title = "All 22 PT-3 Revised",
            subtitle = "Tick all 22 PT-3 chapters in the Revision Plan",
            emoji = "📚",
            progressText = "$revisedCount / 22 revised",
            progressFraction = (revisedCount / 22f).coerceIn(0f, 1f),
            isUnlocked = revisedCount >= 22
        ),
        AchievementBadgeUi(
            id = "badge_first_chest",
            title = "First Reward Chest",
            subtitle = "Complete all 3 Daily Quests & open the +25★ Chest",
            emoji = "🎁",
            progressText = if (hasOpenedChest) "Unlocked" else "0 / 1 chest",
            progressFraction = if (hasOpenedChest) 1f else (profile.stars / 25f).coerceIn(0f, 1f),
            isUnlocked = hasOpenedChest
        ),
        AchievementBadgeUi(
            id = "badge_50_lectures",
            title = "50 Lectures Master",
            subtitle = "Complete 50 lectures across your PT-3 syllabus",
            emoji = "🎓",
            progressText = "${totalLectures.coerceAtMost(50)} / 50 lectures",
            progressFraction = (totalLectures / 50f).coerceIn(0f, 1f),
            isUnlocked = totalLectures >= 50
        ),
        AchievementBadgeUi(
            id = "badge_22_done",
            title = "PT-3 Syllabus Conqueror",
            subtitle = "Mark all 22 PT-3 chapters Done",
            emoji = "🏆",
            progressText = "$doneChaptersCount / 22 done",
            progressFraction = (doneChaptersCount / 22f).coerceIn(0f, 1f),
            isUnlocked = doneChaptersCount >= 22
        ),
        AchievementBadgeUi(
            id = "badge_notes_champ",
            title = "Notes Champion",
            subtitle = "Complete all ${PT3NotesCatalog.size} Chemistry, Physics & Maths notes",
            emoji = "📝",
            progressText = "$notesDoneCount / ${PT3NotesCatalog.size} sections",
            progressFraction = (notesDoneCount.toFloat() / PT3NotesCatalog.size.coerceAtLeast(1)).coerceIn(0f, 1f),
            isUnlocked = notesDoneCount >= PT3NotesCatalog.size
        ),
        AchievementBadgeUi(
            id = "badge_14d_streak",
            title = "14-Day Unstoppable",
            subtitle = "Maintain a 14-day study streak",
            emoji = "🔥",
            progressText = "${bestStreak.coerceAtMost(14)} / 14 days",
            progressFraction = (bestStreak / 14f).coerceIn(0f, 1f),
            isUnlocked = bestStreak >= 14
        )
    )
}
