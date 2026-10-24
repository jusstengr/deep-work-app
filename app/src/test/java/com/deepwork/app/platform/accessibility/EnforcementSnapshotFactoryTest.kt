package com.deepwork.app.platform.accessibility

import com.deepwork.app.domain.model.OwnerType
import com.deepwork.app.domain.model.QuickBlock
import com.deepwork.app.domain.testdouble.testSession
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Test

class EnforcementSnapshotFactoryTest {
    private val factory = EnforcementSnapshotFactory()

    @Test
    fun `session keeps priority when it and a quick block protect the same package`() {
        val session = testSession(blockedApps = listOf(PACKAGE_NAME))
        val quickBlock = quickBlock(blockedApps = listOf(PACKAGE_NAME))

        val snapshot =
            factory.create(
                liveSession = session,
                liveQuickBlocks = listOf(quickBlock),
                excludedPackages = emptySet(),
                nowElapsedRealtimeMs = 600,
                nowEpochMs = 1_100,
                currentBootId = 1,
            )

        assertEquals(OwnerType.SESSION, snapshot.ownersByPackage.getValue(PACKAGE_NAME).type)
    }

    @Test
    fun `quick block with latest expiry owns a package shared by multiple quick blocks`() {
        val earliestQuickBlock =
            quickBlock(
                id = "quick-block-earliest",
                durationMs = 1_000,
                endsAtEpochMs = 2_000,
            )
        val latestQuickBlock =
            quickBlock(
                id = "quick-block-latest",
                durationMs = 3_000,
                endsAtEpochMs = 4_000,
            )

        val snapshot =
            factory.create(
                liveSession = null,
                liveQuickBlocks = listOf(earliestQuickBlock, latestQuickBlock),
                excludedPackages = emptySet(),
                nowElapsedRealtimeMs = 600,
                nowEpochMs = 1_100,
                currentBootId = 1,
            )

        assertEquals("quick-block-latest", snapshot.ownersByPackage.getValue(PACKAGE_NAME).id)
    }

    @Test
    fun `expired quick block is absent from the snapshot`() {
        val snapshot =
            factory.create(
                liveSession = null,
                liveQuickBlocks = listOf(quickBlock()),
                excludedPackages = emptySet(),
                nowElapsedRealtimeMs = 1_600,
                nowEpochMs = 1_100,
                currentBootId = 1,
            )

        assertFalse(snapshot.blockedPackages.contains(PACKAGE_NAME))
    }

    @Test
    fun `post reboot expiry falls back to wall clock`() {
        val snapshot =
            factory.create(
                liveSession = null,
                liveQuickBlocks = listOf(quickBlock()),
                excludedPackages = emptySet(),
                nowElapsedRealtimeMs = 600,
                nowEpochMs = 2_100,
                currentBootId = 2,
            )

        assertFalse(
            snapshot.isPackageBlocked(
                packageName = PACKAGE_NAME,
                nowElapsedRealtimeMs = 600,
                nowEpochMs = 2_100,
            ),
        )
    }

    @Test
    fun `excluded packages are never present in the enforcement snapshot`() {
        val snapshot =
            factory.create(
                liveSession = testSession(blockedApps = listOf(PACKAGE_NAME)),
                liveQuickBlocks = emptyList(),
                excludedPackages = setOf(PACKAGE_NAME),
                nowElapsedRealtimeMs = 600,
                nowEpochMs = 1_100,
                currentBootId = 1,
            )

        assertFalse(snapshot.blockedPackages.contains(PACKAGE_NAME))
    }

    private fun quickBlock(
        id: String = "quick-block-1",
        durationMs: Long = 1_000,
        endsAtEpochMs: Long = 2_000,
        blockedApps: List<String> = listOf(PACKAGE_NAME),
    ): QuickBlock =
        QuickBlock(
            id = id,
            startedAtEpochMs = 1_000,
            startedAtElapsedRealtimeMs = 500,
            bootId = 1,
            durationMs = durationMs,
            endsAtEpochMs = endsAtEpochMs,
            blockedApps = blockedApps,
            finalizedAtEpochMs = null,
        )

    private companion object {
        const val PACKAGE_NAME = "com.example.distraction"
    }
}
