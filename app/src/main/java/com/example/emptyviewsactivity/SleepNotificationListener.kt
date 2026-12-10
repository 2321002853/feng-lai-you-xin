package com.example.emptyviewsactivity

import android.app.Notification
import android.content.ComponentName
import android.content.Context
import android.media.session.MediaSessionManager
import android.os.SystemClock
import android.service.notification.NotificationListenerService
import android.service.notification.StatusBarNotification
import java.text.DateFormat
import java.util.Date

internal const val SOURCE_PACKAGE = "source_package"
internal const val KEYWORD = "keyword"
internal const val DEFAULT_SOURCE_PACKAGE = "com.huawei.smarthome"
internal fun Context.sleepSettings() = getSharedPreferences("sleep_lock", Context.MODE_PRIVATE)

class SleepNotificationListener : NotificationListenerService() {
    private val settings by lazy { sleepSettings() }
    private var lastExecutionElapsed: Long? = null

    override fun onNotificationPosted(sbn: StatusBarNotification) {
        val source = settings.getString(SOURCE_PACKAGE, DEFAULT_SOURCE_PACKAGE).orEmpty()
        if (source.isNotEmpty() && source != sbn.packageName) return

        val extras = sbn.notification.extras
        val matches = matchesSleepNotification(
            settings.getString(KEYWORD, "").orEmpty(),
            extras?.getCharSequence(Notification.EXTRA_TITLE),
            extras?.getCharSequence(Notification.EXTRA_TEXT),
            extras?.getCharSequence(Notification.EXTRA_BIG_TEXT),
        )
        if (!matches) return

        val now = SystemClock.elapsedRealtime()
        val previousExecution = lastExecutionElapsed
        if (previousExecution != null && now - previousExecution < 5_000L) {
            recordTrigger(sbn.packageName, getString(R.string.cooldown_skipped))
            return
        }
        lastExecutionElapsed = now

        val results = readSleepActions(settings.getString(ACTION_ORDER, null)).map { action ->
            val result = when (action) {
                SleepAction.PAUSE_MEDIA -> pauseMedia()
                SleepAction.LOCK_SCREEN -> getString(
                    if (lockScreen()) R.string.lock_requested else R.string.lock_failed,
                )
            }
            getString(R.string.action_result, getString(action.label), result)
        }
        val summary = if (results.isEmpty()) getString(R.string.no_actions) else results.joinToString(" → ")
        recordTrigger(sbn.packageName, summary)
    }

    private fun recordTrigger(packageName: String, summary: String) {
        val date = DateFormat.getDateTimeInstance().format(Date())
        val entry = getString(R.string.trigger_log_entry, date, packageName, summary)
        val log = listOf(entry) + sleepLogEntries().take(MAX_LOG_ENTRIES - 1)
        settings.edit()
            .putString(SLEEP_LOG, log.joinToString("\n"))
            .remove(LAST_MATCH_TIME)
            .remove(LAST_LOCK_REQUESTED)
            .apply()
    }

    private fun pauseMedia(): String {
        val manager = getSystemService(MediaSessionManager::class.java)
            ?: return getString(R.string.media_pause_failed)
        val sessions = try {
            manager.getActiveSessions(ComponentName(this, SleepNotificationListener::class.java))
        } catch (_: RuntimeException) {
            return getString(R.string.media_pause_failed)
        }
        if (sessions.isEmpty()) return getString(R.string.no_media_sessions)

        val sent = sessions.count { session ->
            try {
                session.transportControls.pause()
                true
            } catch (_: RuntimeException) {
                false
            }
        }
        return getString(R.string.media_pause_result, sent, sessions.size)
    }
}
