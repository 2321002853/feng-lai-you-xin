package com.example.emptyviewsactivity

internal const val ACTION_ORDER = "action_order"

internal enum class SleepAction(val key: String, val label: Int) {
    PAUSE_MEDIA("pause_media", R.string.action_pause_media),
    LOCK_SCREEN("lock_screen", R.string.action_lock_screen),
}

internal fun readSleepActions(order: String?): List<SleepAction> {
    if (order == null) return listOf(SleepAction.LOCK_SCREEN)
    return order.split(',')
        .mapNotNull { key -> SleepAction.entries.find { it.key == key } }
        .distinct()
}
