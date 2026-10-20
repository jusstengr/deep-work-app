package com.deepwork.app.domain.testdouble

import com.deepwork.app.domain.model.GoalOutcomeCount
import com.deepwork.app.domain.model.Session
import com.deepwork.app.domain.model.SessionStatus
import com.deepwork.app.domain.repository.SessionRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId

class FakeSessionRepository : SessionRepository {
    private val sessions = MutableStateFlow<Map<String, Session>>(emptyMap())

    override fun observeSession(id: String): Flow<Session?> = sessions.map { values -> values[id] }

    override fun observeLiveSession(): Flow<Session?> =
        sessions.map { values ->
            values.values
                .filter { session -> session.status in LIVE_STATUSES }
                .maxByOrNull(Session::startedAtEpochMs)
        }

    override suspend fun getPendingReflectionPrompt(): Session? =
        sessions.value.values
            .filter { session ->
                session.status in REFLECTION_ELIGIBLE_STATUSES &&
                    session.goalOutcome == null &&
                    session.reflectionSkipCount == REFLECTION_REPROMPT_SKIP_COUNT
            }.maxByOrNull { session -> session.endedAtEpochMs ?: Long.MIN_VALUE }

    override fun observeSessionsWithPriorInterruptionFilter(): Flow<List<Session>> =
        sessions.map { values ->
            values.values
                .filter { session -> session.priorInterruptionFilter != null }
                .sortedByDescending(Session::startedAtEpochMs)
        }

    override fun observeSessionsInRange(
        startEpochMs: Long,
        endEpochMs: Long,
    ): Flow<List<Session>> =
        sessions.map { values ->
            values.values
                .filter { session ->
                    session.startedAtEpochMs in startEpochMs until endEpochMs
                }.sortedByDescending(Session::startedAtEpochMs)
        }

    override suspend fun getSession(id: String): Session? = sessions.value[id]

    fun storedSession(id: String): Session? = sessions.value[id]

    override suspend fun saveSession(session: Session) {
        sessions.value = sessions.value + (session.id to session)
    }

    override suspend fun incrementBlockedAttemptCount(id: String) {
        val session = sessions.value[id] ?: return
        sessions.value =
            sessions.value +
            (id to session.copy(blockedAttemptCount = session.blockedAttemptCount + 1))
    }

    override suspend fun totalActualDurationMs(
        startEpochMs: Long,
        endEpochMs: Long,
        statuses: Set<SessionStatus>,
    ): Long =
        sessions.value.values
            .filter { session ->
                session.startedAtEpochMs in startEpochMs until endEpochMs && session.status in statuses
            }.sumOf { session -> session.actualDurationMs ?: 0 }

    override suspend fun totalProtectedDurationMs(
        startEpochMs: Long,
        endEpochMs: Long,
    ): Long =
        sessions.value.values
            .filter { session -> session.startedAtEpochMs in startEpochMs until endEpochMs }
            .sumOf(Session::protectedDurationMs)

    override suspend fun totalBlockedAttemptCount(
        startEpochMs: Long,
        endEpochMs: Long,
    ): Long =
        sessions.value.values
            .filter { session -> session.startedAtEpochMs in startEpochMs until endEpochMs }
            .sumOf { session -> session.blockedAttemptCount.toLong() }

    override suspend fun averageActualDurationMs(
        startEpochMs: Long,
        endEpochMs: Long,
    ): Double? {
        val durations =
            sessions.value.values
                .filter { session -> session.startedAtEpochMs in startEpochMs until endEpochMs }
                .mapNotNull(Session::actualDurationMs)
        return durations.takeIf { values -> values.isNotEmpty() }?.average()
    }

    override suspend fun goalOutcomeCounts(
        startEpochMs: Long,
        endEpochMs: Long,
    ): List<GoalOutcomeCount> =
        sessions.value.values
            .filter { session -> session.startedAtEpochMs in startEpochMs until endEpochMs }
            .groupingBy(Session::goalOutcome)
            .eachCount()
            .map { (goalOutcome, count) -> GoalOutcomeCount(goalOutcome, count.toLong()) }

    override suspend fun qualifyingSessionDates(
        startEpochMs: Long,
        endEpochMs: Long,
        statuses: Set<SessionStatus>,
    ): Set<LocalDate> =
        sessions.value.values
            .filter { session ->
                session.startedAtEpochMs in startEpochMs until endEpochMs && session.status in statuses
            }.mapTo(linkedSetOf()) { session ->
                Instant
                    .ofEpochMilli(session.startedAtEpochMs)
                    .atZone(ZoneId.of(session.zoneId))
                    .toLocalDate()
            }

    private companion object {
        val LIVE_STATUSES = setOf(SessionStatus.ACTIVE, SessionStatus.INTERRUPTED)
        val REFLECTION_ELIGIBLE_STATUSES =
            setOf(
                SessionStatus.COMPLETED,
                SessionStatus.QUIT,
                SessionStatus.INTERRUPTED_RECOVERED,
            )
        const val REFLECTION_REPROMPT_SKIP_COUNT = 1
    }
}
