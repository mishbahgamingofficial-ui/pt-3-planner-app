package com.delta.pt3

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.delta.pt3.notifications.PT3NotificationScheduler
import com.delta.pt3.ui.PT3PlannerApp

/**
 * PT-3 Planner v1.5 — full native Android app (Kotlin + Jetpack Compose).
 * NO WebView anywhere. Same database as the web planner (glaxfy.in).
 *
 * v1.5: celebrations (confetti + floating +XP on task/lecture/chapter
 * completion), real local notifications (AlarmManager, HH:mm pickers on
 * Profile), daily Hinglish quote, achievements, weekly report — all wired
 * through the proven data/ layer via ui/PlannerViewModel (adapter).
 *
 * Notification deep-link: tapping a notification opens MainActivity with
 * extra "extra_target_destination" (HOME / PT3_REVISION / NOTES /
 * PLAN_TASKS). It is passed into PT3PlannerApp, which routes once the
 * session is authenticated; onNewIntent covers taps while the app is
 * already alive (singleTop).
 */
class MainActivity : ComponentActivity() {

    private var notificationDestination by mutableStateOf<String?>(null)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        notificationDestination = intent?.getStringExtra(
            PT3NotificationScheduler.EXTRA_TARGET_DESTINATION
        )
        enableEdgeToEdge()
        setContent {
            PT3PlannerApp(
                notificationDestination = notificationDestination,
                onConsumeNotificationDestination = { notificationDestination = null }
            )
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        intent.getStringExtra(
            PT3NotificationScheduler.EXTRA_TARGET_DESTINATION
        )?.let { notificationDestination = it }
    }
}
