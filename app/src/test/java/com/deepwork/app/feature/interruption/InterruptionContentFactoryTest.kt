package com.deepwork.app.feature.interruption

import com.deepwork.app.domain.model.OwnerType
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class InterruptionContentFactoryTest {
    private val factory = InterruptionContentFactory()

    @Test
    fun `session interruption returns the user to Deep Work`() {
        val content = factory.create(OwnerType.SESSION, quickBlockEndsAtLabel = null)

        assertEquals("Your attention is\nprotected.", content.title)
        assertEquals("You chose to give this time to your work.", content.message)
        assertEquals("BACK TO DEEP WORK", content.actionLabel)
        assertTrue(content.opensDeepWork)
    }

    @Test
    fun `quick block interruption states its end time and returns home`() {
        val content = factory.create(OwnerType.QUICK_BLOCK, quickBlockEndsAtLabel = "19:30")

        assertEquals("Quick Block\nis on.", content.title)
        assertEquals("You chose to block this app until 19:30.", content.message)
        assertEquals("BACK TO HOME", content.actionLabel)
        assertFalse(content.opensDeepWork)
    }
}
