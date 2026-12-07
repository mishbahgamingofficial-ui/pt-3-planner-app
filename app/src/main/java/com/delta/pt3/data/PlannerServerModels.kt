package com.delta.pt3.data

import org.json.JSONArray
import org.json.JSONObject

/**
 * Exact PT-3 Planner v1.4 Data Models & Server Contract.
 *
 * Scope Rule:
 * - Only the 22 PT-3 chapters (IDs 1–22) ever appear in the UI.
 * - All 107 chapters from the server (`chapters[]`) are preserved in `rawAllChapters`
 *   and sent back untouched during `action=save`.
 */

enum class PT3Tab(val label: String) {
    HOME("Home"),
    SYLLABUS("Syllabus"),
    PT3_HUB("PT-3"),
    PROFILE("Profile")
}

enum class PT3HubSubTab(val label: String) {
    REVISION("PT-3 Revision"),
    PLAN_TASKS("Plan / Tasks"),
    NOTES("Notes")
}

enum class SubjectGroup(val displayName: String) {
    MATHS("Maths"),
    SCIENCE("Science"),
    SST("SST"),
    LANGUAGES("Languages")
}

enum class ChapterFilterStatus(val label: String) {
    ALL("All"),
    DONE("Done"),
    DOING("Doing"),
    TODO("To Do")
}

data class ProfileState(
    val xp: Int = 0,
    val level: Int = 1,
    val streak: Int = 0,
    val savedStreak: Int = 0,
    val longestStreak: Int = 0,
    val lastStudyDate: String = "",
    val stars: Int = 0,
    val freezes: Int = 0,
    val goalXp: Int = 30
) {
    fun toJson(): JSONObject = JSONObject().apply {
        put("xp", xp)
        put("level", (xp / 100) + 1)
        put("streak", streak)
        put("savedStreak", savedStreak)
        put("longestStreak", longestStreak)
        put("lastStudyDate", lastStudyDate)
        put("stars", stars)
        put("freezes", freezes.coerceIn(0, 2))
        put("goalXp", goalXp)
    }

    companion object {
        fun fromJson(obj: JSONObject?): ProfileState {
            if (obj == null) return ProfileState()
            val xp = obj.optInt("xp", 0)
            return ProfileState(
                xp = xp,
                level = obj.optInt("level", (xp / 100) + 1).coerceAtLeast((xp / 100) + 1),
                streak = obj.optInt("streak", 0),
                savedStreak = obj.optInt("savedStreak", 0),
                longestStreak = obj.optInt("longestStreak", 0),
                lastStudyDate = obj.optString("lastStudyDate", ""),
                stars = obj.optInt("stars", 0),
                freezes = obj.optInt("freezes", 0).coerceIn(0, 2),
                goalXp = obj.optInt("goalXp", 30).let { if (it <= 0) 30 else it }
            )
        }
    }
}

data class ServerChapter(
    val id: Int,
    val title: String,
    val subject: String,
    val lectures: Int,
    val lecturesDone: Int,
    val done: Boolean,
    val revisionCount: Int,
    val track: String,
    val extraFields: Map<String, Any?> = emptyMap()
) {
    val isPt3Chapter: Boolean get() = id in 1..22

    val canonicalTitle: String
        get() = CanonicalPT3Catalog[id]?.title ?: title

    val subjectGroup: SubjectGroup
        get() = CanonicalPT3Catalog[id]?.subjectGroup ?: inferSubjectGroup(subject)

    val subjectLabel: String
        get() = CanonicalPT3Catalog[id]?.subjectLabel ?: subject

    val detailTag: String
        get() = CanonicalPT3Catalog[id]?.detailTag ?: track.ifBlank { "PT-3" }

    val filterStatus: ChapterFilterStatus
        get() = when {
            done -> ChapterFilterStatus.DONE
            lecturesDone > 0 || revisionCount > 0 -> ChapterFilterStatus.DOING
            else -> ChapterFilterStatus.TODO
        }

    val totalBadgeCount: Int
        get() = lecturesDone + revisionCount

    fun toJson(): JSONObject = JSONObject().apply {
        extraFields.forEach { (k, v) -> put(k, v) }
        put("id", id)
        put("title", title)
        put("subject", subject)
        put("lectures", lectures)
        put("lecturesDone", lecturesDone)
        put("done", done)
        put("revisionCount", revisionCount)
        put("track", track)
    }

    companion object {
        fun fromJson(obj: JSONObject): ServerChapter {
            val extras = mutableMapOf<String, Any?>()
            val keys = obj.keys()
            while (keys.hasNext()) {
                val k = keys.next()
                if (k !in setOf("id", "title", "subject", "lectures", "lecturesDone", "done", "revisionCount", "track")) {
                    extras[k] = obj.opt(k)
                }
            }
            val id = obj.optInt("id", 0)
            val meta = CanonicalPT3Catalog[id]
            return ServerChapter(
                id = id,
                title = obj.optString("title", meta?.title ?: "Chapter $id"),
                subject = obj.optString("subject", meta?.subjectLabel ?: "General"),
                lectures = obj.optInt("lectures", 3).coerceAtLeast(1),
                lecturesDone = obj.optInt("lecturesDone", 0).coerceAtLeast(0),
                done = obj.optBoolean("done", false),
                revisionCount = obj.optInt("revisionCount", 0).coerceAtLeast(0),
                track = obj.optString("track", if (id in 1..22) "pt3" else "preboard"),
                extraFields = extras
            )
        }
    }
}

data class PlannerTask(
    val id: String,
    val title: String,
    val date: String,
    val done: Boolean,
    val type: String = "task" // "task" or "notes"
) {
    fun toJson(): JSONObject = JSONObject().apply {
        put("id", id)
        put("title", title)
        put("date", date)
        put("done", done)
        put("type", type)
    }

    companion object {
        fun fromJson(obj: JSONObject): PlannerTask {
            val rawId = obj.opt("id")
            val idStr = when (rawId) {
                is Number -> rawId.toLong().toString()
                is String -> rawId
                else -> System.currentTimeMillis().toString()
            }
            return PlannerTask(
                id = idStr,
                title = obj.optString("title", ""),
                date = obj.optString("date", ""),
                done = obj.optBoolean("done", false),
                type = obj.optString("type", "task").ifBlank { "task" }
            )
        }
    }
}

data class DayActivity(
    val date: String,
    val xp: Int = 0,
    val studied: Boolean = false,
    val rawJson: JSONObject? = null
)

/**
 * Complete Server State representation matching https://glaxfy.in/planner-api.php
 */
data class PlannerServerState(
    val profile: ProfileState = ProfileState(),
    val allChapters: List<ServerChapter> = buildDefault22Chapters(),
    val tasks: List<PlannerTask> = emptyList(),
    val xpEvents: Map<String, Any> = emptyMap(),
    val days: Map<String, DayActivity> = emptyMap(),
    val pt3Revised: Map<Int, Boolean> = emptyMap(),
    val extraRootFields: Map<String, Any?> = emptyMap()
) {
    /**
     * Strictly exposes ONLY the 22 PT-3 chapters (IDs 1–22) in order 1..22 for all UI screens.
     * Pre-board chapters (IDs 23..107) NEVER appear in the UI.
     */
    val pt3ChaptersOnly: List<ServerChapter>
        get() {
            val byId = allChapters.associateBy { it.id }
            return (1..22).map { id ->
                val meta = CanonicalPT3Catalog.getValue(id)
                val existing = byId[id]
                if (existing != null) {
                    existing.copy(title = meta.title)
                } else {
                    ServerChapter(
                        id = id,
                        title = meta.title,
                        subject = meta.subjectLabel,
                        lectures = meta.defaultLectures,
                        lecturesDone = 0,
                        done = false,
                        revisionCount = 0,
                        track = "pt3"
                    )
                }
            }
        }

    fun toJson(): JSONObject = JSONObject().apply {
        extraRootFields.forEach { (k, v) -> put(k, v) }
        put("profile", profile.toJson())

        // Always serialize ALL chapters (including all 85 pre-board chapters)
        val existingById = allChapters.associateBy { it.id }.toMutableMap()
        for (id in 1..22) {
            if (!existingById.containsKey(id)) {
                val meta = CanonicalPT3Catalog.getValue(id)
                existingById[id] = ServerChapter(
                    id = id,
                    title = meta.title,
                    subject = meta.subjectLabel,
                    lectures = meta.defaultLectures,
                    lecturesDone = 0,
                    done = false,
                    revisionCount = 0,
                    track = "pt3"
                )
            }
        }
        val chaptersArr = JSONArray()
        existingById.keys.sorted().forEach { id ->
            chaptersArr.put(existingById.getValue(id).toJson())
        }
        put("chapters", chaptersArr)

        val tasksArr = JSONArray()
        tasks.forEach { tasksArr.put(it.toJson()) }
        put("tasks", tasksArr)

        val xpEventsObj = JSONObject()
        xpEvents.forEach { (k, v) -> xpEventsObj.put(k, v) }
        put("xpEvents", xpEventsObj)

        val daysObj = JSONObject()
        days.forEach { (dateKey, dayAct) ->
            val base = dayAct.rawJson?.let { JSONObject(it.toString()) } ?: JSONObject()
            base.put("xp", dayAct.xp)
            base.put("studied", dayAct.studied || dayAct.xp > 0)
            daysObj.put(dateKey, base)
        }
        put("days", daysObj)

        val revisedObj = JSONObject()
        pt3Revised.forEach { (chId, isRev) ->
            if (isRev) revisedObj.put(chId.toString(), true)
        }
        put("pt3Revised", revisedObj)
    }

    companion object {
        fun fromJson(root: JSONObject): PlannerServerState {
            // Unwrap if wrapped inside "state" or "data"
            val stateObj = when {
                root.has("profile") || root.has("chapters") -> root
                root.optJSONObject("state") != null -> root.getJSONObject("state")
                root.optJSONObject("data") != null -> root.getJSONObject("data")
                else -> root
            }

            val knownKeys = setOf("profile", "chapters", "tasks", "xpEvents", "days", "pt3Revised", "ok", "status", "success")
            val extraRoot = mutableMapOf<String, Any?>()
            val rootKeys = stateObj.keys()
            while (rootKeys.hasNext()) {
                val k = rootKeys.next()
                if (k !in knownKeys) {
                    extraRoot[k] = stateObj.opt(k)
                }
            }

            val profile = ProfileState.fromJson(stateObj.optJSONObject("profile"))

            val chaptersList = mutableListOf<ServerChapter>()
            val chaptersArr = stateObj.optJSONArray("chapters")
            if (chaptersArr != null) {
                for (i in 0 until chaptersArr.length()) {
                    val item = chaptersArr.optJSONObject(i) ?: continue
                    chaptersList.add(ServerChapter.fromJson(item))
                }
            }
            if (chaptersList.isEmpty()) {
                chaptersList.addAll(buildDefault22Chapters())
            }

            val tasksList = mutableListOf<PlannerTask>()
            val tasksArr = stateObj.optJSONArray("tasks")
            if (tasksArr != null) {
                for (i in 0 until tasksArr.length()) {
                    val item = tasksArr.optJSONObject(i) ?: continue
                    tasksList.add(PlannerTask.fromJson(item))
                }
            }

            val xpEventsMap = mutableMapOf<String, Any>()
            val xpObj = stateObj.optJSONObject("xpEvents")
            if (xpObj != null) {
                val it = xpObj.keys()
                while (it.hasNext()) {
                    val k = it.next()
                    xpEventsMap[k] = xpObj.opt(k) ?: true
                }
            }

            val daysMap = mutableMapOf<String, DayActivity>()
            val daysObj = stateObj.optJSONObject("days")
            if (daysObj != null) {
                val it = daysObj.keys()
                while (it.hasNext()) {
                    val dateKey = it.next()
                    val value = daysObj.opt(dateKey)
                    when (value) {
                        is JSONObject -> {
                            val xpVal = value.optInt("xp", 0)
                            val studiedVal = value.optBoolean("studied", xpVal > 0)
                            daysMap[dateKey] = DayActivity(
                                date = dateKey,
                                xp = xpVal,
                                studied = studiedVal,
                                rawJson = value
                            )
                        }
                        is Number -> {
                            val xpVal = value.toInt()
                            daysMap[dateKey] = DayActivity(
                                date = dateKey,
                                xp = xpVal,
                                studied = xpVal > 0
                            )
                        }
                        is Boolean -> {
                            daysMap[dateKey] = DayActivity(
                                date = dateKey,
                                xp = if (value) 10 else 0,
                                studied = value
                            )
                        }
                    }
                }
            }

            val revisedMap = mutableMapOf<Int, Boolean>()
            val revObj = stateObj.optJSONObject("pt3Revised")
            if (revObj != null) {
                val it = revObj.keys()
                while (it.hasNext()) {
                    val k = it.next()
                    val chId = k.toIntOrNull() ?: continue
                    if (revObj.optBoolean(k, false) || revObj.optInt(k, 0) == 1) {
                        revisedMap[chId] = true
                    }
                }
            }

            return PlannerServerState(
                profile = profile,
                allChapters = chaptersList,
                tasks = tasksList,
                xpEvents = xpEventsMap,
                days = daysMap,
                pt3Revised = revisedMap,
                extraRootFields = extraRoot
            )
        }
    }
}

data class CanonicalChapterMeta(
    val id: Int,
    val title: String,
    val subjectGroup: SubjectGroup,
    val subjectLabel: String,
    val detailTag: String,
    val defaultLectures: Int = 3
)

/**
 * THE EXACT 22 PT-3 CHAPTERS (IDs 1–22).
 */
val CanonicalPT3Catalog: Map<Int, CanonicalChapterMeta> = listOf(
    CanonicalChapterMeta(1, "Print Culture and the Modern World", SubjectGroup.SST, "Social Science / History", "Chapter 5", 4),
    CanonicalChapterMeta(2, "Agriculture", SubjectGroup.SST, "Social Science / Geography", "Chapter 4", 3),
    CanonicalChapterMeta(3, "Political Parties", SubjectGroup.SST, "Social Science / Political Science", "Chapter 4", 3),
    CanonicalChapterMeta(4, "Globalisation", SubjectGroup.SST, "Social Science / Economics", "Chapter 4", 3),
    CanonicalChapterMeta(5, "Refraction of Light", SubjectGroup.SCIENCE, "Science / Physics", "Light - Reflection & Refraction", 4),
    CanonicalChapterMeta(6, "The Human Eye and the Colourful World", SubjectGroup.SCIENCE, "Science / Physics", "Physics", 3),
    CanonicalChapterMeta(7, "Carbon and its Compounds", SubjectGroup.SCIENCE, "Science / Chemistry", "Chapter 4", 4),
    CanonicalChapterMeta(8, "Heredity", SubjectGroup.SCIENCE, "Science / Biology", "Biology", 3),
    CanonicalChapterMeta(9, "Circles", SubjectGroup.MATHS, "Maths", "Geometry", 3),
    CanonicalChapterMeta(10, "Areas Related to Circles", SubjectGroup.MATHS, "Maths", "Mensuration", 3),
    CanonicalChapterMeta(11, "Top", SubjectGroup.LANGUAGES, "Hindi", "Padya", 2),
    CanonicalChapterMeta(12, "Aatmatran", SubjectGroup.LANGUAGES, "Hindi", "Padya", 2),
    CanonicalChapterMeta(13, "Ab Kahan Dusron Ke Dukh Me Dukhi Hone Wale", SubjectGroup.LANGUAGES, "Hindi", "Gadya", 2),
    CanonicalChapterMeta(14, "Samas", SubjectGroup.LANGUAGES, "Hindi", "Vyakaran", 2),
    CanonicalChapterMeta(15, "Muhavare", SubjectGroup.LANGUAGES, "Hindi", "Vyakaran", 2),
    CanonicalChapterMeta(16, "Aupcharik Patra", SubjectGroup.LANGUAGES, "Hindi", "Vyakaran, Lekhan", 2),
    CanonicalChapterMeta(17, "Madam Rides the Bus", SubjectGroup.LANGUAGES, "English", "First Flight, Chapter 7", 2),
    CanonicalChapterMeta(18, "The Tale of Custard the Dragon", SubjectGroup.LANGUAGES, "English", "First Flight, Poem", 2),
    CanonicalChapterMeta(19, "The Necklace", SubjectGroup.LANGUAGES, "English", "Footprints Without Feet, Ch 7", 2),
    CanonicalChapterMeta(20, "Bholi", SubjectGroup.LANGUAGES, "English", "Footprints Without Feet, Ch 8", 2),
    CanonicalChapterMeta(21, "Narration", SubjectGroup.LANGUAGES, "English", "Grammar", 2),
    CanonicalChapterMeta(22, "Formal Letter", SubjectGroup.LANGUAGES, "English", "Writing", 2)
).associateBy { it.id }

fun buildDefault22Chapters(): List<ServerChapter> =
    CanonicalPT3Catalog.values.map { meta ->
        ServerChapter(
            id = meta.id,
            title = meta.title,
            subject = meta.subjectLabel,
            lectures = meta.defaultLectures,
            lecturesDone = 0,
            done = false,
            revisionCount = 0,
            track = "pt3"
        )
    }

private fun inferSubjectGroup(rawSubject: String): SubjectGroup {
    val lower = rawSubject.lowercase()
    return when {
        "math" in lower -> SubjectGroup.MATHS
        "sci" in lower || "phys" in lower || "chem" in lower || "bio" in lower -> SubjectGroup.SCIENCE
        "sst" in lower || "social" in lower || "hist" in lower || "geog" in lower || "pol" in lower || "econ" in lower -> SubjectGroup.SST
        else -> SubjectGroup.LANGUAGES
    }
}

/**
 * 11-Day PT-3 Revision Schedule (23 Nov – 3 Dec 2026), ordered by the
 * REAL exam date sheet (school notice, 25 Nov 2026): Fri 4 Dec = Maths,
 * Hindi, IT, SST; Sat 5 Dec = English, Physics, Chemistry, Biology.
 * So the 4 Dec papers are revised LAST. Days 8 and 10 carry 3 chapters;
 * Day 11 (3 Dec) is a REVIEW day — no new chapters, full revision of
 * the 4 Dec papers (Maths, Hindi, SST). Ticks stay keyed by chapterId
 * and give NO XP (same as before).
 */
data class RevisionDaySchedule(
    val dayIndex: Int,
    val dateIso: String,
    val dateLabel: String,
    val focusTitle: String,
    val chapterIds: List<Int>
)

val PT3RevisionSchedule11Days: List<RevisionDaySchedule> = listOf(
    RevisionDaySchedule(1, "2026-11-23", "23 Nov", "Hindi: Top & Ab Kahan", listOf(11, 13)),
    RevisionDaySchedule(2, "2026-11-24", "24 Nov", "English: Custard & Madam Rides the Bus", listOf(18, 17)),
    RevisionDaySchedule(3, "2026-11-25", "25 Nov", "Maths: Circles & Areas", listOf(9, 10)),
    RevisionDaySchedule(4, "2026-11-26", "26 Nov", "Biology & Chemistry: Heredity & Carbon", listOf(8, 7)),
    RevisionDaySchedule(5, "2026-11-27", "27 Nov", "Physics: Refraction & Human Eye", listOf(5, 6)),
    RevisionDaySchedule(6, "2026-11-28", "28 Nov", "SST: History & Geography", listOf(1, 2)),
    RevisionDaySchedule(7, "2026-11-29", "29 Nov", "SST: Civics & Economics", listOf(3, 4)),
    RevisionDaySchedule(8, "2026-11-30", "30 Nov", "Hindi: Aatmatran, Samas & Muhavare", listOf(12, 14, 15)),
    RevisionDaySchedule(9, "2026-12-01", "1 Dec", "Hindi & English: Aupcharik Patra & The Necklace", listOf(16, 19)),
    RevisionDaySchedule(10, "2026-12-02", "2 Dec", "English: Bholi, Narration & Formal Letter", listOf(20, 21, 22)),
    RevisionDaySchedule(11, "2026-12-03", "3 Dec", "REVIEW: Maths, Hindi & SST — 4 Dec papers", emptyList())
)

/**
 * Exact 4 XP-based Daily Goal Tiers:
 * Chill 10 XP/day, Steady 20, Serious 30, Pre-Board Mode 50.
 */
data class GoalTierConfig(
    val tierNumber: Int,
    val name: String,
    val xpPerDay: Int,
    val description: String,
    val badgeTag: String
)

val PT3GoalTiers: List<GoalTierConfig> = listOf(
    GoalTierConfig(1, "Chill", 10, "1 lecture", "10 XP/day"),
    GoalTierConfig(2, "Steady", 20, "2 lectures", "20 XP/day"),
    GoalTierConfig(3, "Serious", 30, "3 lectures + notes", "30 XP/day"),
    GoalTierConfig(4, "Pre-Board Mode", 50, "4 lectures + revision", "50 XP/day")
)

/**
 * Structured Section-Wise Notes Checklist Catalog (Chemistry, Physics, Maths).
 * Each section maps to a deterministic ID (e.g., "notes-chem-1") stored in `tasks[]` (type="notes")
 * and awards +15 XP via `xpEvents["task-notes-chem-1"]` when completed.
 */
data class NotesSectionSpec(
    val id: String,
    val subjectCategory: String, // "Chemistry", "Physics", "Maths"
    val chapterTitle: String,
    val sectionTitle: String
)

val PT3NotesCatalog: List<NotesSectionSpec> = listOf(
    // Chemistry Sections
    NotesSectionSpec("notes-chem-1", "Chemistry", "Ch-3 & Ch-4 Chemistry Notes", "Chemical Bonding & Covalent Nature of Carbon"),
    NotesSectionSpec("notes-chem-2", "Chemistry", "Ch-3 & Ch-4 Chemistry Notes", "Versatile Nature of Carbon & Allotropes"),
    NotesSectionSpec("notes-chem-3", "Chemistry", "Ch-3 & Ch-4 Chemistry Notes", "Saturated vs Unsaturated Hydrocarbons & Chains"),
    NotesSectionSpec("notes-chem-4", "Chemistry", "Ch-3 & Ch-4 Chemistry Notes", "Functional Groups, Homologous Series & IUPAC Naming"),
    NotesSectionSpec("notes-chem-5", "Chemistry", "Ch-3 & Ch-4 Chemistry Notes", "Chemical Properties: Combustion, Oxidation, Addition & Substitution"),
    NotesSectionSpec("notes-chem-6", "Chemistry", "Ch-3 & Ch-4 Chemistry Notes", "Ethanol, Ethanoic Acid, Esterification & Soaps/Micelles"),

    // Physics Topics
    NotesSectionSpec("notes-phys-1", "Physics", "Refraction of Light", "Laws of Refraction, Refractive Index & Snell's Law"),
    NotesSectionSpec("notes-phys-2", "Physics", "Refraction of Light", "Refraction through Glass Slab & Lateral Displacement"),
    NotesSectionSpec("notes-phys-3", "Physics", "Refraction of Light", "Spherical Lenses: Ray Diagrams, Lens Formula & Power"),
    NotesSectionSpec("notes-phys-4", "Physics", "The Human Eye & Colourful World", "Human Eye Structure, Power of Accommodation & Defects (Myopia/Hypermetropia)"),
    NotesSectionSpec("notes-phys-5", "Physics", "The Human Eye & Colourful World", "Prism Dispersion, Atmospheric Refraction & Tyndall Scattering"),

    // Maths Chapters
    NotesSectionSpec("notes-math-1", "Maths", "Circles (Ch 9)", "Tangent to a Circle & Theorem 10.1 (Radius perpendicular to Tangent)"),
    NotesSectionSpec("notes-math-2", "Maths", "Circles (Ch 9)", "Theorem 10.2 (Equal Tangents from External Point) & Rider Proofs"),
    NotesSectionSpec("notes-math-3", "Maths", "Areas Related to Circles (Ch 10)", "Area of Sector & Length of Arc of a Sector Formulas"),
    NotesSectionSpec("notes-math-4", "Maths", "Areas Related to Circles (Ch 10)", "Area of Minor/Major Segments & Combined Figure Numericals")
)
