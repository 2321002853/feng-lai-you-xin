package com.example.emptyviewsactivity

import org.junit.Assert.assertEquals
import org.junit.Test

class SleepActionTest {
    @Test
    fun readsSavedOrderAndDistinguishesMissingFromEmpty() {
        assertEquals(listOf(SleepAction.LOCK_SCREEN), readSleepActions(null))
        assertEquals(emptyList<SleepAction>(), readSleepActions(""))
        assertEquals(
            listOf(SleepAction.PAUSE_MEDIA, SleepAction.LOCK_SCREEN),
            readSleepActions("pause_media,lock_screen"),
        )
        assertEquals(
            listOf(SleepAction.LOCK_SCREEN, SleepAction.PAUSE_MEDIA),
            readSleepActions("lock_screen,pause_media"),
        )
    }
}
