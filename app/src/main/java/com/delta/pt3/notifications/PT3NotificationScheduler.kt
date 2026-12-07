package com.delta.pt3.notifications

import android.Manifest
import android.app.AlarmManager
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.delta.pt3.MainActivity
import com.delta.pt3.R
import com.delta.pt3.data.PT3NotesCatalog
import org.json.JSONObject
import java.time.LocalDate
import java.time.ZoneId
import java.time.temporal.ChronoUnit
import java.util.Calendar

enum class PT3NotificationType(
    val id: Int,
    val prefPrefix: String,
    val title: String,
    val description: String,
    val defaultHour: Int,
    val defaultMinute: Int,
    val targetDestination: String
) {
    MORNING_STUDY(
        id = 1001,
        prefPrefix = "notif_morning",
        title = "Morning PT-3 Kickoff",
        description = "Subah ka kickoff — STEP 0 checklist se din shuru karo",
        defaultHour = 7,
        defaultMinute = 30,
        targetDestination = "HOME"
    ),
    EVENING_NUDGE(
        id = 1002,
        prefPrefix = "notif_evening",
        title = "Evening Daily Goal Check",
        description = "Shaam ko daily goal check — baaki XP yaad dilaye",
        defaultHour = 19,
        defaultMinute = 30,
        targetDestination = "HOME"
    ),
    STREAK_RISK(
        id = 1003,
        prefPrefix = "notif_streak",
        title = "Streak-at-Risk Alert",
        description = "Raat ko alert agar aaj padhai nahi hui to streak toot jayega",
        defaultHour = 21,
        defaultMinute = 0,
        targetDestination = "HOME"
    ),
    EXAM_COUNTDOWN(
        id = 1004,
        prefPrefix = "notif_countdown",
        title = "PT-3 Exam Countdown",
        description = "Roz subah PT-3 countdown — exams 4–5 Dec",
        defaultHour = 8,
        defaultMinute = 30,
        targetDestination = "PT3_REVISION"
    ),
    NOTES_DEADLINE(
        id = 1005,
        prefPrefix = "notif_notes",
        title = "Notes Checklist Reminder",
        description = "Notes checklist yaad dilaye — +15 XP per section",
        defaultHour = 17,
        defaultMinute = 0,
        targetDestination = "NOTES"
    );

    // Stable key used in test tags (ProfileScreen notification rows).
    val key: String get() = prefPrefix
}

data class NotificationScheduleItem(
    val type: PT3NotificationType,
    val enabled: Boolean,
    val hour: Int,
    val minute: Int
) {
    val formattedTime: String
        get() = "%02d:%02d".format(hour, minute)

    // Alias used by ProfileScreen ("HH:mm (24h)").
    val formatted24h: String
        get() = formattedTime
}

object PT3NotificationScheduler {
    const val CHANNEL_ID = "pt3_planner_reminders_v15"
    const val EXTRA_NOTIFICATION_TYPE = "extra_notification_type"
    const val EXTRA_TARGET_DESTINATION = "extra_target_destination"
    const val EXTRA_FORCE_TEST = "extra_force_test"

    fun ensureNotificationChannel(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                "PT-3 Study & Streak Reminders",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "Daily study kickoffs, Hinglish XP nudges, streak alerts, and PT-3 exam countdowns"
                enableVibration(true)
            }
            val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            manager.createNotificationChannel(channel)
        }
    }

    fun hasNotificationPermission(context: Context): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
        } else {
            true
        }
    }

    fun loadAllSchedules(context: Context): List<NotificationScheduleItem> {
        val prefs = context.getSharedPreferences("pt3_ui_prefs", Context.MODE_PRIVATE)
        return PT3NotificationType.entries.map { type ->
            val enabled = prefs.getBoolean("${type.prefPrefix}_enabled", true)
            val hour = prefs.getInt("${type.prefPrefix}_hour", type.defaultHour).coerceIn(0, 23)
            val minute = prefs.getInt("${type.prefPrefix}_minute", type.defaultMinute).coerceIn(0, 59)
            NotificationScheduleItem(type = type, enabled = enabled, hour = hour, minute = minute)
        }
    }

    fun saveAndSchedule(
        context: Context,
        type: PT3NotificationType,
        enabled: Boolean,
        hour: Int,
        minute: Int
    ): List<NotificationScheduleItem> {
        val cleanHour = hour.coerceIn(0, 23)
        val cleanMinute = minute.coerceIn(0, 59)
        val prefs = context.getSharedPreferences("pt3_ui_prefs", Context.MODE_PRIVATE)
        prefs.edit()
            .putBoolean("${type.prefPrefix}_enabled", enabled)
            .putInt("${type.prefPrefix}_hour", cleanHour)
            .putInt("${type.prefPrefix}_minute", cleanMinute)
            .apply()

        if (enabled) {
            scheduleSingleAlarm(context, type, cleanHour, cleanMinute)
        } else {
            cancelSingleAlarm(context, type)
        }
        return loadAllSchedules(context)
    }

    fun scheduleAllEnabled(context: Context) {
        ensureNotificationChannel(context)
        loadAllSchedules(context).forEach { item ->
            if (item.enabled) {
                scheduleSingleAlarm(context, item.type, item.hour, item.minute)
            } else {
                cancelSingleAlarm(context, item.type)
            }
        }
    }

    fun scheduleSingleAlarm(
        context: Context,
        type: PT3NotificationType,
        hour: Int,
        minute: Int
    ) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return
        val intent = Intent(context, PT3NotificationReceiver::class.java).apply {
            putExtra(EXTRA_NOTIFICATION_TYPE, type.name)
            putExtra(EXTRA_TARGET_DESTINATION, type.targetDestination)
        }
        val pendingIntent = PendingIntent.getBroadcast(
            context,
            type.id,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val now = Calendar.getInstance()
        val target = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, hour)
            set(Calendar.MINUTE, minute)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
            if (before(now)) {
                add(Calendar.DAY_OF_YEAR, 1)
            }
        }

        // Use setWindow / setAndAllowWhileIdle (no SCHEDULE_EXACT_ALARM permission required)
        runCatching {
            alarmManager.setWindow(
                AlarmManager.RTC_WAKEUP,
                target.timeInMillis,
                10 * 60 * 1000L, // 10-minute window
                pendingIntent
            )
        }
    }

    fun cancelSingleAlarm(context: Context, type: PT3NotificationType) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return
        val intent = Intent(context, PT3NotificationReceiver::class.java)
        val pendingIntent = PendingIntent.getBroadcast(
            context,
            type.id,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        runCatching {
            alarmManager.cancel(pendingIntent)
        }
    }

    fun triggerImmediateNotification(
        context: Context,
        type: PT3NotificationType,
        isManualTest: Boolean = false
    ): Boolean {
        ensureNotificationChannel(context)
        if (!hasNotificationPermission(context)) return false

        // v1.5 integration: read the PROVEN data layer's local cache directly
        // (SharedPreferences "pt3_native", key "state_cache" — the full
        // server state JSON saved by data/PlannerRepository). The AI Studio
        // PlannerRepository is NOT adopted (wrong login/save/task contract),
        // so the scheduler must not depend on it. Safe defaults when no
        // cache exists yet (fresh install / never logged in).
        val kolkata = ZoneId.of("Asia/Kolkata")
        val todayIso = LocalDate.now(kolkata).toString()
        val cachedJson = runCatching {
            val raw = context.getSharedPreferences("pt3_native", Context.MODE_PRIVATE)
                .getString("state_cache", null) ?: return@runCatching null
            JSONObject(raw)
        }.getOrNull()
        val profileJson = cachedJson?.optJSONObject("profile")
        val todayXp = cachedJson?.optJSONObject("days")?.optJSONObject(todayIso)?.optInt("xp", 0) ?: 0
        val goalXp = (profileJson?.optInt("goalXp", 30) ?: 30).coerceAtLeast(10)
        val remainingXp = (goalXp - todayXp).coerceAtLeast(0)
        val streak = profileJson?.optInt("streak", 0) ?: 0
        val daysToExam = ChronoUnit.DAYS.between(LocalDate.now(kolkata), LocalDate.of(2026, 12, 4))
            .toInt()
            .coerceAtLeast(0)

        // Notes done = real server task titled "Notes · <section>" is done,
        // or its standard task-<id> XP event exists (v1.4 title mapping —
        // the AI string-id lookup "task-<sectionId>" never matches a real
        // task, so it always reported 0 done).
        val tasksJson = cachedJson?.optJSONArray("tasks")
        val xpEventsJson = cachedJson?.optJSONObject("xpEvents")
        val notesDoneCount = PT3NotesCatalog.count { spec ->
            val title = "Notes · ${spec.sectionTitle}"
            var taskId: Int? = null
            var taskDone = false
            if (tasksJson != null) {
                for (i in 0 until tasksJson.length()) {
                    val t = tasksJson.optJSONObject(i) ?: continue
                    if (t.optString("title") == title) {
                        taskId = t.optInt("id")
                        taskDone = t.optBoolean("isDone", false)
                        break
                    }
                }
            }
            taskDone || (taskId != null && xpEventsJson?.has("task-$taskId") == true)
        }
        val notesRemaining = (PT3NotesCatalog.size - notesDoneCount).coerceAtLeast(0)

        // When triggered by background alarm (not manual test), skip Evening Nudge / Streak Risk if already completed
        if (!isManualTest) {
            if (type == PT3NotificationType.EVENING_NUDGE && remainingXp == 0) return false
            if (type == PT3NotificationType.STREAK_RISK && todayXp > 0) return false
        }

        val (notifTitle, notifBody) = when (type) {
            PT3NotificationType.MORNING_STUDY -> {
                "Subah ho gayi, Topper! ☀️" to
                    "Aaj ka STEP 0 Aaj Ka Checklist shuru kar — daily target ${goalXp} XP hai!"
            }
            PT3NotificationType.EVENING_NUDGE -> {
                val rem = if (remainingXp > 0) remainingXp else 20
                "Daily Goal Incomplete ⚡" to
                    "Abhi bhi $rem XP baaki hai — ek lecture kar le (+10 XP)!"
            }
            PT3NotificationType.STREAK_RISK -> {
                "🔥 ${streak}-Day Streak Khatre Me!" to
                    "Aaj padha nahi to streak toot jayega — abhi 1 task ya lecture tick kar!"
            }
            PT3NotificationType.EXAM_COUNTDOWN -> {
                "⏳ PT-3 Exam: $daysToExam Days Left (4–5 Dec)" to
                    "Aaj ke 2 PT-3 Revision chapters tick kiye? Tap karke Revision Plan dekh!"
            }
            PT3NotificationType.NOTES_DEADLINE -> {
                "📝 Notes Checklist: $notesRemaining Sections Baaki" to
                    "Chemistry, Physics & Maths notes section tick kar aur +15 XP kama!"
            }
        }

        val openIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
            putExtra(EXTRA_TARGET_DESTINATION, type.targetDestination)
        }
        val contentPendingIntent = PendingIntent.getActivity(
            context,
            type.id + 500,
            openIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_logo_plane_mark)
            .setContentTitle(notifTitle)
            .setContentText(notifBody)
            .setStyle(NotificationCompat.BigTextStyle().bigText(notifBody))
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .setContentIntent(contentPendingIntent)
            .build()

        runCatching {
            NotificationManagerCompat.from(context).notify(type.id, notification)
        }
        return true
    }
}

class PT3NotificationReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent?) {
        val rawType = intent?.getStringExtra(PT3NotificationScheduler.EXTRA_NOTIFICATION_TYPE) ?: return
        val type = runCatching { PT3NotificationType.valueOf(rawType) }.getOrNull() ?: return
        val isTest = intent.getBooleanExtra(PT3NotificationScheduler.EXTRA_FORCE_TEST, false)

        PT3NotificationScheduler.triggerImmediateNotification(
            context = context,
            type = type,
            isManualTest = isTest
        )

        // Reschedule for tomorrow at the user's configured HH:mm
        val schedules = PT3NotificationScheduler.loadAllSchedules(context)
        val item = schedules.find { it.type == type }
        if (item != null && item.enabled) {
            PT3NotificationScheduler.scheduleSingleAlarm(
                context = context,
                type = type,
                hour = item.hour,
                minute = item.minute
            )
        }
    }
}
