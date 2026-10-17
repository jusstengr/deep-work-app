package com.deepwork.app.platform.permission

import com.deepwork.app.domain.testdouble.FakeClock
import com.deepwork.app.domain.testdouble.FakeSettingsRepository
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ConsentStoreTest {
    @Test
    fun `records current disclosure consent with the current time`() =
        runBlocking {
            val settingsRepository = FakeSettingsRepository()
            val consentStore = ConsentStore(settingsRepository, FakeClock(epochMs = 42_000))

            consentStore.recordAccessibilityConsent()

            val consent = consentStore.accessibilityConsent.first()
            assertEquals(42_000L, consent.grantedAtEpochMs)
            assertTrue(consent.isCurrentDisclosureAccepted)
        }
}
