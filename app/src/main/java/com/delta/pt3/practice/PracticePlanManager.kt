package com.delta.pt3.practice

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject
import java.time.LocalDate
import com.delta.pt3.data.KOLKATA

enum class PracticeDayKind {
    NORMAL_DUAL,
    SPEED_RUN_SINGLE,
    EXAM_STATUS_ONLY
}

data class PracticeTickItemSpec(
    val id: String,
    val badgeLabel: String,
    val title: String,
    val durationBadge: String,
    val isMaths: Boolean
)

data class PracticeDaySpec(
    val id: String,
    val isoDate: String,
    val dateLabel: String,
    val dayOfWeekLabel: String,
    val kind: PracticeDayKind,
    val items: List<PracticeTickItemSpec>,
    val statusTitle: String = "",
    val encouragingLine: String
) {
    val isTickable: Boolean
        get() = kind != PracticeDayKind.EXAM_STATUS_ONLY && items.isNotEmpty()
}

data class MistakeNoteItem(
    val id: String,
    val text: String,
    val subjectTag: String,
    val isResolved: Boolean,
    val createdAtLabel: String
) {
    fun toJson(): JSONObject = JSONObject().apply {
        put("id", id)
        put("text", text)
        put("subjectTag", subjectTag)
        put("isResolved", isResolved)
        put("createdAtLabel", createdAtLabel)
    }

    companion object {
        fun fromJson(obj: JSONObject): MistakeNoteItem = MistakeNoteItem(
            id = obj.optString("id", "m_${System.currentTimeMillis()}"),
            text = obj.optString("text", ""),
            subjectTag = obj.optString("subjectTag", "Maths"),
            isResolved = obj.optBoolean("isResolved", obj.optBoolean("resolved", false)),
            createdAtLabel = obj.optString("createdAtLabel", "Today")
        )
    }
}

data class PracticeUiSnapshot(
    val completedTicks: Set<String> = emptySet(),
    val mistakes: List<MistakeNoteItem> = emptyList(),
    val selectedFilterSubject: String = "All"
) {
    fun isItemTicked(itemId: String): Boolean = completedTicks.contains(itemId)

    fun isDayComplete(day: PracticeDaySpec): Boolean {
        if (!day.isTickable) return false
        return day.items.all { completedTicks.contains(it.id) }
    }

    /**
     * Progress header "X/13 din done" across the 27 Nov – 9 Dec schedule.
     * Each of the 11 tickable practice days increments X when completed;
     * if all 11 tickable days are complete, exam days 4 & 5 Dec are also counted (13/13),
     * or if 4/5 Dec have passed while prior practice days are done.
     */
    val completedDaysCount: Int
        get() {
            val tickableDaysDone = PracticePlanCatalog.schedule.count { day ->
                day.isTickable && isDayComplete(day)
            }
            val prePt3AllDone = PracticePlanCatalog.schedule
                .filter { it.isTickable && it.isoDate < "2026-12-04" }
                .all { isDayComplete(it) }
            val postPt3AnyDone = PracticePlanCatalog.schedule
                .filter { it.isTickable && it.isoDate >= "2026-12-06" }
                .any { isDayComplete(it) }
            val examDaysBonus = when {
                tickableDaysDone == 11 -> 2
                prePt3AllDone && postPt3AnyDone -> 2
                else -> 0
            }
            return (tickableDaysDone + examDaysBonus).coerceIn(0, 13)
        }

    val totalDaysTarget: Int get() = 13

    val progressFraction: Float
        get() = (completedDaysCount.toFloat() / totalDaysTarget.toFloat()).coerceIn(0f, 1f)

    val totalItemsTickedCount: Int
        get() = PracticePlanCatalog.schedule
            .flatMap { it.items }
            .count { completedTicks.contains(it.id) }

    val totalTickableItemsCount: Int
        get() = PracticePlanCatalog.schedule.sumOf { it.items.size } // 21 items

    val unresolvedMistakesCount: Int
        get() = mistakes.count { !it.isResolved }

    val resolvedMistakesCount: Int
        get() = mistakes.count { it.isResolved }

    /**
     * Picks the best day to highlight on the Home screen Practice Card:
     * 1. Today's exact schedule entry if within 2026-11-27..2026-12-15
     * 2. Otherwise the first uncompleted tickable practice day (starting 27 Nov Fri)
     * 3. Or the last tickable day if all are done.
     */
    fun activeHomePracticeDay(todayIso: String = LocalDate.now(KOLKATA).toString()): PracticeDaySpec {
        val exactMatch = PracticePlanCatalog.schedule.firstOrNull { it.isoDate == todayIso }
        if (exactMatch != null) return exactMatch
        if (todayIso in "2026-12-10".."2026-12-15") {
            return PracticePlanCatalog.schedule.last()
        }
        return PracticePlanCatalog.schedule.firstOrNull { it.isTickable && !isDayComplete(it) }
            ?: PracticePlanCatalog.schedule.first()
    }
}

object PracticePlanCatalog {
    const val HEADER_TAGLINE =
        "Maths ki speed badhao, Hindi ki writing sudharo — roz thoda thoda, exam tak"

    const val RULE_MATHS =
        "timer lagao, solution dekhe bina end-to-end solve karo, galti pakdo aur Mistake Notebook me likho."

    const val RULE_HINDI =
        "pehle padho, phir bina dekhe likho, NCERT se match karo, galat words 3–4 baar sahi likho."

    const val RULE_SCIENCE_SST =
        "keywords + bullet points (CBSE marking scheme)."

    val schedule: List<PracticeDaySpec> = listOf(
        PracticeDaySpec(
            id = "day_2026_11_27",
            isoDate = "2026-11-27",
            dateLabel = "27 Nov",
            dayOfWeekLabel = "Fri",
            kind = PracticeDayKind.NORMAL_DUAL,
            items = listOf(
                PracticeTickItemSpec(
                    id = "practice-2026-11-27-maths",
                    badgeLabel = "Maths Speed",
                    title = "Maths Circles + Areas, timed PYQs 30 min",
                    durationBadge = "30 min",
                    isMaths = true
                ),
                PracticeTickItemSpec(
                    id = "practice-2026-11-27-hindi",
                    badgeLabel = "Hindi Writing",
                    title = "Hindi Top Q&A 15 min",
                    durationBadge = "15 min",
                    isMaths = false
                )
            ),
            encouragingLine = "Day 1 kick-off! Timer on karo aur PYQs phod do ⚡"
        ),
        PracticeDaySpec(
            id = "day_2026_11_28",
            isoDate = "2026-11-28",
            dateLabel = "28 Nov",
            dayOfWeekLabel = "Sat",
            kind = PracticeDayKind.NORMAL_DUAL,
            items = listOf(
                PracticeTickItemSpec(
                    id = "practice-2026-11-28-maths",
                    badgeLabel = "Maths Speed",
                    title = "Maths Trigonometry 30 min",
                    durationBadge = "30 min",
                    isMaths = true
                ),
                PracticeTickItemSpec(
                    id = "practice-2026-11-28-hindi",
                    badgeLabel = "Hindi Writing",
                    title = "Hindi Aatmatran paragraph 15 min",
                    durationBadge = "15 min",
                    isMaths = false
                )
            ),
            encouragingLine = "Trigo proofs + Aatmatran — bina dekhe likhne ki aadat daalo 🎯"
        ),
        PracticeDaySpec(
            id = "day_2026_11_29",
            isoDate = "2026-11-29",
            dateLabel = "29 Nov",
            dayOfWeekLabel = "Sun",
            kind = PracticeDayKind.NORMAL_DUAL,
            items = listOf(
                PracticeTickItemSpec(
                    id = "practice-2026-11-29-maths",
                    badgeLabel = "Maths Speed",
                    title = "Maths Quadratic Equations 20 min (light, SST test 5 PM)",
                    durationBadge = "20 min • Light",
                    isMaths = true
                ),
                PracticeTickItemSpec(
                    id = "practice-2026-11-29-hindi",
                    badgeLabel = "Hindi Writing",
                    title = "Hindi Samas 15 min",
                    durationBadge = "15 min",
                    isMaths = false
                )
            ),
            encouragingLine = "Light Sunday sprint before 5 PM SST test — smart pace rakho 🚀"
        ),
        PracticeDaySpec(
            id = "day_2026_11_30",
            isoDate = "2026-11-30",
            dateLabel = "30 Nov",
            dayOfWeekLabel = "Mon",
            kind = PracticeDayKind.NORMAL_DUAL,
            items = listOf(
                PracticeTickItemSpec(
                    id = "practice-2026-11-30-maths",
                    badgeLabel = "Maths Speed",
                    title = "Maths Heights & Distances 30 min",
                    durationBadge = "30 min",
                    isMaths = true
                ),
                PracticeTickItemSpec(
                    id = "practice-2026-11-30-hindi",
                    badgeLabel = "Hindi Writing",
                    title = "Hindi Muhavare 15 min",
                    durationBadge = "15 min",
                    isMaths = false
                )
            ),
            encouragingLine = "Diagram saaf banao, Muhavare bina dekhe likho ✍️"
        ),
        PracticeDaySpec(
            id = "day_2026_12_01",
            isoDate = "2026-12-01",
            dateLabel = "1 Dec",
            dayOfWeekLabel = "Tue",
            kind = PracticeDayKind.NORMAL_DUAL,
            items = listOf(
                PracticeTickItemSpec(
                    id = "practice-2026-12-01-maths",
                    badgeLabel = "Maths Speed",
                    title = "Maths Quadratic Equations 30 min",
                    durationBadge = "30 min",
                    isMaths = true
                ),
                PracticeTickItemSpec(
                    id = "practice-2026-12-01-hindi",
                    badgeLabel = "Hindi Writing",
                    title = "Hindi Aupcharik Patra 15 min",
                    durationBadge = "15 min",
                    isMaths = false
                )
            ),
            encouragingLine = "December shuru! Aupcharik Patra format bilkul neat rakhna 📋"
        ),
        PracticeDaySpec(
            id = "day_2026_12_02",
            isoDate = "2026-12-02",
            dateLabel = "2 Dec",
            dayOfWeekLabel = "Wed",
            kind = PracticeDayKind.NORMAL_DUAL,
            items = listOf(
                PracticeTickItemSpec(
                    id = "practice-2026-12-02-maths",
                    badgeLabel = "Maths Speed",
                    title = "Maths mixed weak topics 30 min",
                    durationBadge = "30 min",
                    isMaths = true
                ),
                PracticeTickItemSpec(
                    id = "practice-2026-12-02-hindi",
                    badgeLabel = "Hindi Writing",
                    title = "Hindi The Necklace Q&A 15 min",
                    durationBadge = "15 min",
                    isMaths = false
                )
            ),
            encouragingLine = "Weak topics aaj strong banenge — Mistake Notebook me galti pakdo 💪"
        ),
        PracticeDaySpec(
            id = "day_2026_12_03",
            isoDate = "2026-12-03",
            dateLabel = "3 Dec",
            dayOfWeekLabel = "Thu",
            kind = PracticeDayKind.NORMAL_DUAL,
            items = listOf(
                PracticeTickItemSpec(
                    id = "practice-2026-12-03-maths",
                    badgeLabel = "Maths Review",
                    title = "REVIEW Maths formula sheet speed-run 20 min",
                    durationBadge = "20 min",
                    isMaths = true
                ),
                PracticeTickItemSpec(
                    id = "practice-2026-12-03-hindi",
                    badgeLabel = "Hindi Writing",
                    title = "Hindi Formal Letter 15 min",
                    durationBadge = "15 min",
                    isMaths = false
                )
            ),
            encouragingLine = "Kal PT-3 hai! Formula speed-run karo aur full confidence rakho 🌟"
        ),
        PracticeDaySpec(
            id = "day_2026_12_04",
            isoDate = "2026-12-04",
            dateLabel = "4 Dec",
            dayOfWeekLabel = "Fri",
            kind = PracticeDayKind.EXAM_STATUS_ONLY,
            items = emptyList(),
            statusTitle = "PT-3 EXAM DAY 1 (Maths, Hindi, IT, SST) — no practice",
            encouragingLine = "Exam Day 1 — calm mind, neat steps, keywords underline karna 🏆"
        ),
        PracticeDaySpec(
            id = "day_2026_12_05",
            isoDate = "2026-12-05",
            dateLabel = "5 Dec",
            dayOfWeekLabel = "Sat",
            kind = PracticeDayKind.EXAM_STATUS_ONLY,
            items = emptyList(),
            statusTitle = "PT-3 EXAM DAY 2 (English, Physics, Chemistry, Biology) — no practice",
            encouragingLine = "Exam Day 2 — diagrams + CBSE bullet points se 95+ pakka 🔥"
        ),
        PracticeDaySpec(
            id = "day_2026_12_06",
            isoDate = "2026-12-06",
            dateLabel = "6 Dec",
            dayOfWeekLabel = "Sun",
            kind = PracticeDayKind.SPEED_RUN_SINGLE,
            items = listOf(
                PracticeTickItemSpec(
                    id = "practice-2026-12-06-paper",
                    badgeLabel = "Speed Run Day",
                    title = "3-HOUR TIMED Maths sample paper (\"Speed Run Day\") | Hindi 15 min light",
                    durationBadge = "3 hr + 15 min",
                    isMaths = true
                )
            ),
            encouragingLine = "MEGA SPEED RUN DAY! 3 ghante real board exam hall feel ⏱️"
        ),
        PracticeDaySpec(
            id = "day_2026_12_07",
            isoDate = "2026-12-07",
            dateLabel = "7 Dec",
            dayOfWeekLabel = "Mon",
            kind = PracticeDayKind.NORMAL_DUAL,
            items = listOf(
                PracticeTickItemSpec(
                    id = "practice-2026-12-07-maths",
                    badgeLabel = "Mistake Review",
                    title = "Mistake Notebook review, re-solve all mistakes 30 min",
                    durationBadge = "30 min",
                    isMaths = true
                ),
                PracticeTickItemSpec(
                    id = "practice-2026-12-07-hindi",
                    badgeLabel = "Hindi Writing",
                    title = "Hindi Bholi Q&A 15 min",
                    durationBadge = "15 min",
                    isMaths = false
                )
            ),
            encouragingLine = "Mistake Notebook kholo — har purani galti aaj dobara solve karo 🛠️"
        ),
        PracticeDaySpec(
            id = "day_2026_12_08",
            isoDate = "2026-12-08",
            dateLabel = "8 Dec",
            dayOfWeekLabel = "Tue",
            kind = PracticeDayKind.NORMAL_DUAL,
            items = listOf(
                PracticeTickItemSpec(
                    id = "practice-2026-12-08-maths",
                    badgeLabel = "Maths Speed",
                    title = "Maths Surface Areas & Volumes 30 min",
                    durationBadge = "30 min",
                    isMaths = true
                ),
                PracticeTickItemSpec(
                    id = "practice-2026-12-08-hindi",
                    badgeLabel = "Hindi Writing",
                    title = "Hindi Narration 15 min",
                    durationBadge = "15 min",
                    isMaths = false
                )
            ),
            encouragingLine = "Formula accuracy + Hindi Narration — double speed boost ⚡"
        ),
        PracticeDaySpec(
            id = "day_2026_12_09",
            isoDate = "2026-12-09",
            dateLabel = "9 Dec",
            dayOfWeekLabel = "Wed",
            kind = PracticeDayKind.NORMAL_DUAL,
            items = listOf(
                PracticeTickItemSpec(
                    id = "practice-2026-12-09-maths",
                    badgeLabel = "Maths Speed",
                    title = "Maths Probability + Statistics 30 min",
                    durationBadge = "30 min",
                    isMaths = true
                ),
                PracticeTickItemSpec(
                    id = "practice-2026-12-09-hindi",
                    badgeLabel = "Hindi Writing",
                    title = "Hindi mixed writing drill 15 min",
                    durationBadge = "15 min",
                    isMaths = false
                )
            ),
            encouragingLine = "Final practice sprint! Ab Pre-Boards ke liye 100% ready 🎖️"
        ),
        PracticeDaySpec(
            id = "day_2026_12_10_15",
            isoDate = "2026-12-10",
            dateLabel = "10–15 Dec",
            dayOfWeekLabel = "Pre-Boards",
            kind = PracticeDayKind.EXAM_STATUS_ONLY,
            items = emptyList(),
            statusTitle = "PRE-BOARDS — exam mode, no practice",
            encouragingLine = "10–15 Dec • Full Pre-Board Exam Mode! Roz ki mehnat ab 95+ layegi 🚀"
        )
    )
}

class PracticeLocalStore(context: Context) {
    private val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    fun loadSnapshot(): PracticeUiSnapshot {
        val ticksSet = prefs.getStringSet(KEY_COMPLETED_TICKS, emptySet())?.toSet() ?: emptySet()
        val mistakesRaw = prefs.getString(KEY_MISTAKES_JSON, "[]").orEmpty()
        val mistakes = mutableListOf<MistakeNoteItem>()
        try {
            val arr = JSONArray(mistakesRaw)
            for (i in 0 until arr.length()) {
                val obj = arr.optJSONObject(i) ?: continue
                mistakes.add(MistakeNoteItem.fromJson(obj))
            }
        } catch (_: Exception) {
        }
        return PracticeUiSnapshot(
            completedTicks = ticksSet,
            mistakes = mistakes
        )
    }

    fun saveCompletedTicks(ticks: Set<String>) {
        prefs.edit().putStringSet(KEY_COMPLETED_TICKS, ticks).apply()
    }

    fun saveMistakes(mistakes: List<MistakeNoteItem>) {
        val arr = JSONArray()
        mistakes.forEach { arr.put(it.toJson()) }
        prefs.edit().putString(KEY_MISTAKES_JSON, arr.toString()).apply()
    }

    companion object {
        private const val PREFS_NAME = "pt3_ui_prefs"
        private const val KEY_COMPLETED_TICKS = "practice_ticks"
        private const val KEY_MISTAKES_JSON = "practice_mistakes"
    }
}
