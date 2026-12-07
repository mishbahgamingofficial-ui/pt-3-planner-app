package com.delta.pt3.data

import org.json.JSONArray
import org.json.JSONObject

/**
 * State model — a faithful port of the web planner's state JSON.
 *
 * The whole state lives as ONE JSONObject (exactly like the web app's `S`
 * object). Every mutation edits that object in place, and every save sends
 * the entire object back to planner-api.php. Nothing is ever dropped:
 * chapters carry sortOrder and NO track field (the server never sends one),
 * xpEvents is a map eventId -> true/1, days is a map date -> day record,
 * and pt3Revised (local-only: the API neither returns nor stores it) rides
 * along in the sent JSON exactly like the web app does.
 *
 * PT-3 ONLY is a DISPLAY filter: chapters with id <= 22 (track "pt3" when
 * present). The other 85 pre-board chapters stay in the state untouched.
 */

data class Chapter(
    val id: Int,
    val subject: String,
    val subjectGroup: String,
    val title: String,
    val detail: String,
    val status: String, // "todo" | "doing" | "done"
    val isFocus: Boolean,
    val revisionCount: Int,
    val lecturesTotal: Int,
    val totalUnknown: Boolean,
    val lecturesDone: Int,
    val notes: String,
    val sortOrder: Int,
    val track: String?,
) {
    fun lecturesLabel(): String =
        if (totalUnknown) "$lecturesDone/?" else "$lecturesDone/$lecturesTotal"

    /** Done fraction, mirroring the web app's chapterFrac. */
    fun frac(): Double = when {
        status == "done" -> 1.0
        lecturesTotal > 0 -> lecturesDone.coerceAtMost(lecturesTotal).toDouble() / lecturesTotal
        status == "doing" -> 0.5
        else -> 0.0
    }
}

data class Task(
    val id: Int,
    val title: String,
    val subject: String,
    val plannedDate: String,
    val isDone: Boolean,
    val chapterId: Int?,
) {
    val isNotes: Boolean get() = title.startsWith("Notes")
}

data class Profile(
    val xp: Int,
    val stars: Int,
    val freezes: Int,
    val streak: Int,
    val longestStreak: Int,
    val savedStreak: Int,
    val lastStudyDate: String,
    val repairMonth: String,
    val goalXp: Int,
)

data class DayRecord(
    val date: String,
    val xp: Int,
    val lectures: Int,
    val tasksDone: Int,
    val revisions: Int,
    val chestClaimed: Boolean,
    val freezeUsed: Boolean,
)

class PlannerState(val root: JSONObject) {

    fun chaptersJson(): JSONArray = root.optJSONArray("chapters") ?: JSONArray()

    fun chapters(): List<Chapter> {
        val out = ArrayList<Chapter>()
        val arr = chaptersJson()
        for (i in 0 until arr.length()) {
            val o = arr.optJSONObject(i) ?: continue
            out.add(
                Chapter(
                    id = o.optInt("id"),
                    subject = o.optString("subject", ""),
                    subjectGroup = o.optString("subjectGroup", ""),
                    title = o.optString("title", ""),
                    detail = o.optString("detail", ""),
                    status = o.optString("status", "todo"),
                    isFocus = o.optBoolean("isFocus", false),
                    revisionCount = o.optInt("revisionCount", 0),
                    lecturesTotal = o.optInt("lecturesTotal", 0),
                    totalUnknown = o.optBoolean("totalUnknown", false),
                    lecturesDone = o.optInt("lecturesDone", 0),
                    notes = o.optString("notes", ""),
                    sortOrder = o.optInt("sortOrder", 0),
                    track = if (o.has("track") && !o.isNull("track")) o.optString("track") else null,
                )
            )
        }
        return out
    }

    fun chapterJson(id: Int): JSONObject? {
        val arr = chaptersJson()
        for (i in 0 until arr.length()) {
            val o = arr.optJSONObject(i) ?: continue
            if (o.optInt("id") == id) return o
        }
        return null
    }

    fun chapter(id: Int): Chapter? = chapters().firstOrNull { it.id == id }

    fun tasksJson(): JSONArray = root.optJSONArray("tasks") ?: JSONArray()

    fun tasks(): List<Task> {
        val out = ArrayList<Task>()
        val arr = tasksJson()
        for (i in 0 until arr.length()) {
            val o = arr.optJSONObject(i) ?: continue
            out.add(
                Task(
                    id = o.optInt("id"),
                    title = o.optString("title", ""),
                    subject = o.optString("subject", ""),
                    plannedDate = o.optString("plannedDate", ""),
                    isDone = o.optBoolean("isDone", false),
                    chapterId = if (o.has("chapterId") && !o.isNull("chapterId")) o.optInt("chapterId") else null,
                )
            )
        }
        return out
    }

    fun taskJson(id: Int): JSONObject? {
        val arr = tasksJson()
        for (i in 0 until arr.length()) {
            val o = arr.optJSONObject(i) ?: continue
            if (o.optInt("id") == id) return o
        }
        return null
    }

    fun task(id: Int): Task? = tasks().firstOrNull { it.id == id }

    fun profileJson(): JSONObject = root.optJSONObject("profile") ?: JSONObject()

    fun profile(): Profile {
        val p = profileJson()
        return Profile(
            xp = p.optInt("xp", 0),
            stars = p.optInt("stars", 0),
            freezes = p.optInt("freezes", 0),
            streak = p.optInt("streak", 0),
            longestStreak = p.optInt("longestStreak", 0),
            savedStreak = p.optInt("savedStreak", 0),
            lastStudyDate = p.optString("lastStudyDate", ""),
            repairMonth = p.optString("repairMonth", ""),
            goalXp = p.optInt("goalXp", 20),
        )
    }

    fun putProfile(p: Profile) {
        val o = profileJson()
        o.put("xp", p.xp)
        o.put("stars", p.stars)
        o.put("freezes", p.freezes)
        o.put("streak", p.streak)
        o.put("longestStreak", p.longestStreak)
        o.put("savedStreak", p.savedStreak)
        o.put("lastStudyDate", p.lastStudyDate)
        o.put("repairMonth", p.repairMonth)
        o.put("goalXp", p.goalXp)
        root.put("profile", o)
    }

    fun daysJson(): JSONObject = root.optJSONObject("days") ?: JSONObject().also { root.put("days", it) }

    fun day(date: String): DayRecord? {
        val o = daysJson().optJSONObject(date) ?: return null
        return DayRecord(
            date = o.optString("date", date),
            xp = o.optInt("xp", 0),
            lectures = o.optInt("lectures", 0),
            tasksDone = o.optInt("tasksDone", 0),
            revisions = o.optInt("revisions", 0),
            chestClaimed = o.optBoolean("chestClaimed", false),
            freezeUsed = o.optBoolean("freezeUsed", false),
        )
    }

    fun dayJson(date: String): JSONObject? = daysJson().optJSONObject(date)

    fun xpEventsJson(): JSONObject = root.optJSONObject("xpEvents") ?: JSONObject().also { root.put("xpEvents", it) }

    fun hasXpEvent(eventId: String): Boolean = xpEventsJson().has(eventId)

    fun nextChapterId(): Int = root.optInt("nextChapterId", 23)
    fun nextTaskId(): Int = root.optInt("nextTaskId", 19)

    /** pt3Revised is LOCAL-ONLY (the API neither returns nor stores it). */
    fun pt3RevisedIds(): Set<Int> {
        val out = HashSet<Int>()
        val o = root.optJSONObject("pt3Revised") ?: return out
        val keys = o.keys()
        while (keys.hasNext()) {
            keys.next().toIntOrNull()?.let { out.add(it) }
        }
        return out
    }

    fun setPt3Revised(id: Int, revised: Boolean) {
        var o = root.optJSONObject("pt3Revised")
        if (o == null) {
            o = JSONObject()
            root.put("pt3Revised", o)
        }
        if (revised) o.put(id.toString(), true) else o.remove(id.toString())
    }

    fun toJsonString(): String = root.toString()

    fun deepCopy(): PlannerState = PlannerState(JSONObject(root.toString()))

    companion object {
        fun parse(json: String): PlannerState? {
            return try {
                val root = JSONObject(json)
                if (!root.has("chapters") || !root.has("profile")) return null
                PlannerState(root)
            } catch (e: Exception) {
                null
            }
        }

        /**
         * Normalize a server state exactly like the web app's
         * normalizeServerState(): fill pt3Revised, chapter/task defaults.
         */
        fun normalize(serverRoot: JSONObject): PlannerState {
            if (!serverRoot.has("pt3Revised") || serverRoot.opt("pt3Revised") !is JSONObject) {
                serverRoot.put("pt3Revised", JSONObject())
            }
            val chapters = serverRoot.optJSONArray("chapters") ?: JSONArray()
            for (i in 0 until chapters.length()) {
                val c = chapters.optJSONObject(i) ?: continue
                if (!c.has("detail") || c.isNull("detail")) c.put("detail", "")
                if (!c.has("notes") || c.isNull("notes")) c.put("notes", "")
                c.put("totalUnknown", c.optBoolean("totalUnknown", false))
            }
            val tasks = serverRoot.optJSONArray("tasks") ?: JSONArray()
            for (i in 0 until tasks.length()) {
                val t = tasks.optJSONObject(i) ?: continue
                if (!t.has("chapterId")) t.put("chapterId", JSONObject.NULL)
            }
            if (!serverRoot.has("days") || serverRoot.opt("days") !is JSONObject) {
                serverRoot.put("days", JSONObject())
            }
            if (!serverRoot.has("xpEvents") || serverRoot.opt("xpEvents") !is JSONObject) {
                serverRoot.put("xpEvents", JSONObject())
            }
            val profile = serverRoot.optJSONObject("profile") ?: JSONObject()
            if (!profile.has("lastStudyDate") || profile.isNull("lastStudyDate")) {
                profile.put("lastStudyDate", "")
            }
            serverRoot.put("profile", profile)
            return PlannerState(serverRoot)
        }
    }
}
