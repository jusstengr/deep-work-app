package com.deepwork.app.data.repository

import com.deepwork.app.data.local.db.SessionDao
import com.deepwork.app.domain.model.GoalOutcomeCount
import com.deepwork.app.domain.model.Session
import com.deepwork.app.domain.model.SessionStatus
import com.deepwork.app.domain.repository.SessionRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class SessionRepositoryImpl
    @Inject
    constructor(
        private val sessionDao: SessionDao,
    ) : SessionRepository {
        override fun observeSession(id: String): Flow<Session?> =
            sessionDao.observeById(id).map { session -> session?.toDomain() }

        override fun observeLiveSession(): Flow<Session?> =
            sessionDao.observeLiveSession().map { session -> session?.toDomain() }

        override suspend fun getPendingReflectionPrompt(): Session? =
            sessionDao.getPendingReflectionPrompt()?.toDomain()

        override fun observeSessionsWithPriorInterruptionFilter(): Flow<List<Session>> =
            sessionDao.observeWithPriorInterruptionFilter().map { sessions ->
                sessions.map { session -> session.toDomain() }
            }

        override fun observeSessionsInRange(
            startEpochMs: Long,
            endEpochMs: Long,
        ): Flow<List<Session>> =
            sessionDao.observeInRange(startEpochMs, endEpochMs).map { sessions ->
                sessions.map { session -> session.toDomain() }
            }

        override suspend fun getSession(id: String): Session? = sessionDao.getById(id)?.toDomain()

        override suspend fun saveSession(session: Session) {
            sessionDao.upsert(session.toEntity())
        }

        override suspend fun incrementBlockedAttemptCount(id: String) {
            sessionDao.incrementBlockedAttemptCount(id)
        }

        override suspend fun totalActualDurationMs(
            startEpochMs: Long,
            endEpochMs: Long,
            statuses: Set<SessionStatus>,
        ): Long {
            if (statuses.isEmpty()) {
                return 0
            }

            return sessionDao.totalActualDurationMs(
                startEpochMs = startEpochMs,
                endEpochMs = endEpochMs,
                statuses = statuses.map(SessionStatus::name),
            )
        }

        override suspend fun totalProtectedDurationMs(
            startEpochMs: Long,
            endEpochMs: Long,
        ): Long = sessionDao.totalProtectedDurationMs(startEpochMs, endEpochMs)

        override suspend fun totalBlockedAttemptCount(
            startEpochMs: Long,
            endEpochMs: Long,
        ): Long = sessionDao.totalBlockedAttemptCount(startEpochMs, endEpochMs)

        override suspend fun averageActualDurationMs(
            startEpochMs: Long,
            endEpochMs: Long,
        ): Double? = sessionDao.averageActualDurationMs(startEpochMs, endEpochMs)

        override suspend fun goalOutcomeCounts(
            startEpochMs: Long,
            endEpochMs: Long,
        ): List<GoalOutcomeCount> =
            sessionDao.goalOutcomeCounts(startEpochMs, endEpochMs).map { count ->
                GoalOutcomeCount(
                    goalOutcome = count.goalOutcome,
                    count = count.count,
                )
            }

        override suspend fun qualifyingSessionDates(
            startEpochMs: Long,
            endEpochMs: Long,
            statuses: Set<SessionStatus>,
        ): Set<LocalDate> {
            if (statuses.isEmpty()) {
                return emptySet()
            }

            return sessionDao
                .sessionsForQualifyingDates(
                    startEpochMs = startEpochMs,
                    endEpochMs = endEpochMs,
                    statuses = statuses.map(SessionStatus::name),
                ).mapTo(linkedSetOf()) { session ->
                    Instant
                        .ofEpochMilli(session.startedAtEpochMs)
                        .atZone(ZoneId.of(session.zoneId))
                        .toLocalDate()
                }
        }
    }
