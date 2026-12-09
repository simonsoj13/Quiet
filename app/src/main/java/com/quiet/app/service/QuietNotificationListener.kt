package com.quiet.app.service

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Intent
import android.os.Build
import android.service.notification.NotificationListenerService
import android.service.notification.StatusBarNotification
import android.util.Log
import androidx.core.app.NotificationCompat
import com.quiet.app.MainActivity
import com.quiet.app.data.DefaultRules
import com.quiet.app.data.QuietLevel
import com.quiet.app.data.QuietPreferences
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.first
import java.util.Calendar

/**
 * Core of Quiet.
 *
 * Design decisions that fix previous failures:
 * - Strong defaults from day one
 * - One-tap learning that persists
 * - Focus mode actually suppresses
 * - Quiet Hours work automatically
 * - Quieted items collected in a summary
 */
class QuietNotificationListener : NotificationListenerService() {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private lateinit var prefs: QuietPreferences
    private val TAG = "QuietListener"

    private val SUMMARY_CHANNEL_ID = "quiet_summary"
    private val SUMMARY_NOTIFICATION_ID = 1001

    // Simple in-memory list of recently quieted packages for the summary text
    private val recentQuieted = mutableListOf<String>()

    override fun onCreate() {
        super.onCreate()
        prefs = QuietPreferences(applicationContext)
        createSummaryChannel()
    }

    override fun onListenerConnected() {
        super.onListenerConnected()
        Log.i(TAG, "Quiet connected – defaults + learned rules active")
    }

    override fun onNotificationPosted(sbn: StatusBarNotification?) {
        if (sbn == null) return
        val packageName = sbn.packageName
        if (packageName == applicationContext.packageName) return

        val notification = sbn.notification
        if (isCritical(notification)) return

        scope.launch {
            val level = resolveLevel(packageName)
            val focusActive = prefs.isFocusActive.first()
            val inQuietHours = isCurrentlyInQuietHours()

            val shouldSuppress = when {
                level == QuietLevel.SILENT -> true
                level == QuietLevel.QUIET -> true
                focusActive && level != QuietLevel.URGENT -> true
                inQuietHours && level == QuietLevel.NORMAL -> true
                else -> false
            }

            if (shouldSuppress) {
                cancelNotification(sbn.key)
                prefs.incrementQuieted()
                updateQuietSummary(packageName)
                Log.d(TAG, "Quieted ($level / focus=$focusActive / hours=$inQuietHours): $packageName")
            }
        }
    }

    private suspend fun resolveLevel(packageName: String): QuietLevel {
        val learned = prefs.learnedRules.first()
        return learned[packageName] ?: DefaultRules.getDefaultLevel(packageName)
    }

    private suspend fun isCurrentlyInQuietHours(): Boolean {
        val enabled = prefs.quietHoursEnabled.first()
        if (!enabled) return false

        val start = prefs.quietHoursStart.first()
        val end = prefs.quietHoursEnd.first()
        val now = Calendar.getInstance()
        val minutes = now.get(Calendar.HOUR_OF_DAY) * 60 + now.get(Calendar.MINUTE)

        return if (start < end) {
            minutes in start until end
        } else {
            // Overnight range
            minutes >= start || minutes < end
        }
    }

    private fun isCritical(notification: Notification): Boolean {
        val category = notification.category
        return category == Notification.CATEGORY_CALL ||
                category == Notification.CATEGORY_ALARM ||
                category == Notification.CATEGORY_EMERGENCY ||
                (notification.flags and Notification.FLAG_ONGOING_EVENT) != 0 ||
                (notification.flags and Notification.FLAG_FOREGROUND_SERVICE) != 0
    }

    private fun createSummaryChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                SUMMARY_CHANNEL_ID,
                "Quiet Summary",
                NotificationManager.IMPORTANCE_LOW
            ).apply {
                description = "Shows notifications that Quiet gently held for you"
                setShowBadge(false)
            }
            val nm = getSystemService(NotificationManager::class.java)
            nm.createNotificationChannel(channel)
        }
    }

    private fun updateQuietSummary(packageName: String) {
        // Keep only the last few for a clean summary
        recentQuieted.add(0, packageName.substringAfterLast('.'))
        if (recentQuieted.size > 5) recentQuieted.removeAt(recentQuieted.lastIndex)

        val intent = Intent(this, MainActivity::class.java)
        val pending = PendingIntent.getActivity(
            this, 0, intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val countText = when (recentQuieted.size) {
            1 -> "1 notification held"
            else -> "${recentQuieted.size} notifications held"
        }

        val detail = recentQuieted.take(3).joinToString(", ")

        val notification = NotificationCompat.Builder(this, SUMMARY_CHANNEL_ID)
            .setSmallIcon(android.R.drawable.ic_lock_silent_mode)
            .setContentTitle("Quiet")
            .setContentText(countText)
            .setStyle(NotificationCompat.BigTextStyle().bigText("$countText\n$detail"))
            .setContentIntent(pending)
            .setOngoing(false)
            .setAutoCancel(true)
            .setOnlyAlertOnce(true)
            .setPriority(NotificationCompat.PRIORITY_LOW)
            .setSilent(true)
            .build()

        val nm = getSystemService(NotificationManager::class.java)
        nm.notify(SUMMARY_NOTIFICATION_ID, notification)
    }

    fun learnQuieter(packageName: String) {
        scope.launch {
            val current = resolveLevel(packageName)
            val next = when (current) {
                QuietLevel.URGENT -> QuietLevel.NORMAL
                QuietLevel.NORMAL -> QuietLevel.QUIET
                QuietLevel.QUIET -> QuietLevel.SILENT
                QuietLevel.SILENT -> QuietLevel.SILENT
            }
            prefs.saveLearnedRule(packageName, next)
            Log.i(TAG, "Learned quieter: $packageName → $next")
        }
    }
}
