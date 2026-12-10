package com.example.emptyviewsactivity

import android.content.Context
import java.text.DateFormat
import java.util.Date

internal const val SLEEP_LOG = "sleep_log"
internal const val LAST_MATCH_TIME = "last_match_time"
internal const val LAST_LOCK_REQUESTED = "last_lock_requested"

// shortcut: Keep the latest 100 records in preferences, move to a database if longer retention is needed.
internal const val MAX_LOG_ENTRIES = 100

internal fun Context.sleepLogEntries(): List<String> {
    val settings = sleepSettings()
    val entries = settings.getString(SLEEP_LOG, null)
    if (entries != null) return entries.lineSequence().filter { it.isNotBlank() }.toList()

    val lastMatchTime = settings.getLong(LAST_MATCH_TIME, 0L)
    if (lastMatchTime == 0L) return emptyList()
    val result = if (settings.getBoolean(LAST_LOCK_REQUESTED, false)) {
        R.string.lock_requested
    } else {
        R.string.lock_failed
    }
    return listOf(
        getString(
            R.string.last_match,
            DateFormat.getDateTimeInstance().format(Date(lastMatchTime)),
            getString(result),
        ),
    )
}
