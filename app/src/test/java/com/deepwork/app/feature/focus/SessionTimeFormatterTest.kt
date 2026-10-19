package com.deepwork.app.feature.focus

import org.junit.Assert.assertEquals
import org.junit.Test

class SessionTimeFormatterTest {
    @Test
    fun formatsMinutesAndSeconds() {
        assertEquals("34:18", SessionTimeFormatter.formatRemaining(2_058_000L))
    }

    @Test
    fun formatsHoursWhenNeeded() {
        assertEquals("1:05:09", SessionTimeFormatter.formatRemaining(3_909_000L))
    }
}
