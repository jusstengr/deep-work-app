package com.deepwork.app.data.local.db

import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.deepwork.app.domain.model.DistractionBucket
import com.deepwork.app.domain.model.GoalOutcome
import com.deepwork.app.domain.model.HealthReason
import com.deepwork.app.domain.model.IntegrityState
import com.deepwork.app.domain.model.Mechanism
import com.deepwork.app.domain.model.OwnerType
import com.deepwork.app.domain.model.ProtectionHealth
import com.deepwork.app.domain.model.SessionStatus
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class AppDatabaseTest {
    private lateinit var database: AppDatabase

    @Before
    fun createDatabase() {
        database =
            Room
                .inMemoryDatabaseBuilder(
                    ApplicationProvider.getApplicationContext(),
                    AppDatabase::class.java,
                ).allowMainThreadQueries()
                .build()
    }

    @After
    fun closeDatabase() {
        database.close()
    }

    @Test
    fun sessionDaoPersistsEveryFieldAndReportsAggregates() =
        runBlocking {
            val firstSession = sessionEntity(id = "session-1", startedAtEpochMs = 1_000)
            val secondSession =
                sessionEntity(
                    id = "session-2",
                    startedAtEpochMs = 2_000,
                    status = SessionStatus.QUIT,
                    actualDurationMs = 2_000,
                    goalOutcome = GoalOutcome.PARTIAL,
                    protectedDurationMs = 500,
                    blockedAttemptCount = 1,
                )

            database.sessionDao().upsert(firstSession)
            database.sessionDao().upsert(secondSession)

            assertEquals(firstSession, database.sessionDao().getById(firstSession.id))
            assertEquals(
                listOf(secondSession, firstSession),
                database.sessionDao().observeInRange(0, 3_000).first(),
            )
            assertEquals(
                3_000,
                database.sessionDao().totalActualDurationMs(0, 3_000, listOf("COMPLETED", "QUIT")),
            )
            assertEquals(1_500, database.sessionDao().totalProtectedDurationMs(0, 3_000))
            assertEquals(3, database.sessionDao().totalBlockedAttemptCount(0, 3_000))
            assertEquals(1_500.0, database.sessionDao().averageActualDurationMs(0, 3_000))
            assertEquals(
                setOf(GoalOutcome.ACCOMPLISHED, GoalOutcome.PARTIAL),
                database
                    .sessionDao()
                    .goalOutcomeCounts(0, 3_000)
                    .map { it.goalOutcome }
                    .toSet(),
            )
        }

    @Test
    fun quickBlockDaoPersistsAndFinalizesBlock() =
        runBlocking {
            val quickBlock =
                QuickBlockEntity(
                    id = "quick-block-1",
                    startedAtEpochMs = 1_000,
                    startedAtElapsedRealtimeMs = 2_000,
                    bootId = 3,
                    durationMs = 60_000,
                    endsAtEpochMs = 61_000,
                    blockedApps = listOf("com.example.one", "com.example.two"),
                    finalizedAtEpochMs = null,
                )

            database.quickBlockDao().upsert(quickBlock)
            assertEquals(quickBlock, database.quickBlockDao().getById(quickBlock.id))
            assertEquals(listOf(quickBlock), database.quickBlockDao().observeUnfinalized().first())

            database.quickBlockDao().finalize(quickBlock.id, 61_000)

            assertEquals(61_000L, database.quickBlockDao().getById(quickBlock.id)?.finalizedAtEpochMs)
            assertFalse(
                database
                    .quickBlockDao()
                    .observeUnfinalized()
                    .first()
                    .isNotEmpty(),
            )
        }

    @Test
    fun savedBlockAppDaoPersistsAndRemovesApp() =
        runBlocking {
            val savedApp = SavedBlockAppEntity(packageName = "com.example.app", addedAt = 1_000)

            database.savedBlockAppDao().upsert(savedApp)
            assertEquals(listOf(savedApp), database.savedBlockAppDao().observeAll().first())

            database.savedBlockAppDao().delete(savedApp.packageName)
            assertEquals(emptyList<SavedBlockAppEntity>(), database.savedBlockAppDao().observeAll().first())
        }

    @Test
    fun healthEventDaoPersistsEvent() =
        runBlocking {
            val healthEvent =
                HealthEventEntity(
                    ownerId = "session-1",
                    ownerType = OwnerType.SESSION,
                    mechanism = Mechanism.APP_BLOCKING,
                    health = ProtectionHealth.ACTIVE,
                    reason = HealthReason.OK,
                    timestampEpochMs = 1_000,
                    elapsedRealtimeMs = 500,
                )

            database.healthEventDao().insert(healthEvent)

            val storedEvent =
                database
                    .healthEventDao()
                    .observeForOwner("session-1", OwnerType.SESSION)
                    .first()
                    .single()
            assertEquals(healthEvent.copy(id = storedEvent.id), storedEvent)
        }

    @Test
    fun blockAttemptDaoPersistsAttempt() =
        runBlocking {
            val attempt =
                BlockAttemptEntity(
                    ownerId = "quick-block-1",
                    ownerType = OwnerType.QUICK_BLOCK,
                    packageName = "com.example.app",
                    timestampEpochMs = 1_000,
                    redirectSucceeded = true,
                )

            database.blockAttemptDao().insert(attempt)

            val storedAttempt =
                database
                    .blockAttemptDao()
                    .observeForOwner("quick-block-1", OwnerType.QUICK_BLOCK)
                    .first()
                    .single()
            assertEquals(attempt.copy(id = storedAttempt.id), storedAttempt)
        }

    @Test
    fun diagnosticEventDaoTrimsEventsByAgeAndCount() =
        runBlocking {
            database.diagnosticEventDao().insertAndTrim(
                diagnosticEvent =
                    DiagnosticEventEntity(
                        timestampEpochMs = 100,
                        eventType = "old",
                        detail = null,
                    ),
                oldestRetainedEpochMs = 200,
                maxEventCount = 2,
            )
            database.diagnosticEventDao().insertAndTrim(
                diagnosticEvent =
                    DiagnosticEventEntity(
                        timestampEpochMs = 300,
                        eventType = "first",
                        detail = "detail",
                    ),
                oldestRetainedEpochMs = 200,
                maxEventCount = 2,
            )
            database.diagnosticEventDao().insertAndTrim(
                diagnosticEvent =
                    DiagnosticEventEntity(
                        timestampEpochMs = 400,
                        eventType = "second",
                        detail = null,
                    ),
                oldestRetainedEpochMs = 200,
                maxEventCount = 1,
            )

            val diagnostics = database.diagnosticEventDao().observeAll().first()
            assertEquals(1, diagnostics.size)
            assertEquals("second", diagnostics.single().eventType)
        }

    private fun sessionEntity(
        id: String,
        startedAtEpochMs: Long,
        status: SessionStatus = SessionStatus.COMPLETED,
        actualDurationMs: Long? = 1_000,
        goalOutcome: GoalOutcome? = GoalOutcome.ACCOMPLISHED,
        protectedDurationMs: Long = 1_000,
        blockedAttemptCount: Int = 2,
    ): SessionEntity =
        SessionEntity(
            id = id,
            createdAt = 900,
            startedAtEpochMs = startedAtEpochMs,
            startedAtElapsedRealtimeMs = 500,
            bootId = 1,
            zoneId = "Asia/Kolkata",
            plannedDurationMs = 3_000,
            endedAtEpochMs = startedAtEpochMs + 1_000,
            actualDurationMs = actualDurationMs,
            status = status,
            goal = "Write an outline",
            goalOutcome = goalOutcome,
            distractionBucket = DistractionBucket.ONE,
            distractionCategories = listOf("messages", "news"),
            quitReason = null,
            blockedApps = listOf("com.example.app"),
            notificationProtectionEnabled = true,
            priorInterruptionFilter = 2,
            blockedAttemptCount = blockedAttemptCount,
            integrityState = IntegrityState.PROTECTED,
            protectedDurationMs = protectedDurationMs,
            clockAnomaly = false,
        )
}
