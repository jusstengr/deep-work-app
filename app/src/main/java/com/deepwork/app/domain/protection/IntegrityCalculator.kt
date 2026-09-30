package com.deepwork.app.domain.protection

import com.deepwork.app.domain.model.HealthEvent
import com.deepwork.app.domain.model.IntegrityState
import com.deepwork.app.domain.model.Mechanism
import com.deepwork.app.domain.model.OwnerType
import com.deepwork.app.domain.model.ProtectionHealth
import com.deepwork.app.domain.model.Session

class IntegrityCalculator(
    private val toleranceMs: Long = DEFAULT_TOLERANCE_MS,
) {
    init {
        require(toleranceMs >= 0) { "Integrity tolerance must not be negative." }
    }

    fun calculate(
        session: Session,
        endedAtEpochMs: Long,
        endedAtElapsedRealtimeMs: Long,
        currentBootId: Int?,
        healthEvents: List<HealthEvent>,
    ): IntegrityCalculation {
        val requiredMechanisms = requiredMechanisms(session)
        if (requiredMechanisms.isEmpty()) {
            return IntegrityCalculation(
                integrityState = IntegrityState.PROTECTION_UNAVAILABLE,
                protectedDurationMs = 0,
            )
        }

        val usesElapsedRealtime = session.bootId != null && session.bootId == currentBootId
        val sessionStartMs =
            if (usesElapsedRealtime) {
                session.startedAtElapsedRealtimeMs
            } else {
                session.startedAtEpochMs
            }
        val sessionEndMs =
            if (usesElapsedRealtime) {
                endedAtElapsedRealtimeMs
            } else {
                endedAtEpochMs
            }
        val actualDurationMs = (sessionEndMs - sessionStartMs).coerceAtLeast(0)

        val activeIntervalsByMechanism =
            requiredMechanisms.associateWith { mechanism ->
                activeIntervals(
                    mechanism = mechanism,
                    session = session,
                    sessionStartMs = sessionStartMs,
                    sessionEndMs = sessionEndMs,
                    usesElapsedRealtime = usesElapsedRealtime,
                    healthEvents = healthEvents,
                )
            }

        val protectedDurationMs =
            activeIntervalsByMechanism.values
                .reduce(::intersect)
                .sumOf(ProtectionInterval::durationMs)

        val integrityState =
            when {
                protectedDurationMs == 0L -> IntegrityState.PROTECTION_UNAVAILABLE
                protectedDurationMs >= actualDurationMs - toleranceMs -> IntegrityState.PROTECTED
                else -> IntegrityState.PARTIALLY_PROTECTED
            }

        return IntegrityCalculation(
            integrityState = integrityState,
            protectedDurationMs = protectedDurationMs,
        )
    }

    private fun requiredMechanisms(session: Session): Set<Mechanism> =
        buildSet {
            if (session.blockedApps.isNotEmpty()) {
                add(Mechanism.APP_BLOCKING)
            }
            if (session.notificationProtectionEnabled) {
                add(Mechanism.NOTIFICATION)
            }
        }

    private fun activeIntervals(
        mechanism: Mechanism,
        session: Session,
        sessionStartMs: Long,
        sessionEndMs: Long,
        usesElapsedRealtime: Boolean,
        healthEvents: List<HealthEvent>,
    ): List<ProtectionInterval> {
        if (sessionEndMs <= sessionStartMs) {
            return emptyList()
        }

        val events =
            healthEvents
                .asSequence()
                .filter { event ->
                    event.ownerId == session.id &&
                        event.ownerType == OwnerType.SESSION &&
                        event.mechanism == mechanism
                }.sortedWith(
                    compareBy<HealthEvent> { eventTimestamp(it, usesElapsedRealtime) }
                        .thenBy(HealthEvent::id),
                ).toList()

        var currentHealth = ProtectionHealth.UNAVAILABLE
        var intervalStartMs: Long? = null
        val intervals = mutableListOf<ProtectionInterval>()

        events.forEach { event ->
            val timestampMs = eventTimestamp(event, usesElapsedRealtime)
            if (timestampMs < sessionStartMs) {
                currentHealth = event.health
                intervalStartMs = if (currentHealth == ProtectionHealth.ACTIVE) sessionStartMs else null
                return@forEach
            }
            if (timestampMs > sessionEndMs) {
                return@forEach
            }

            if (currentHealth == ProtectionHealth.ACTIVE && intervalStartMs != null) {
                intervals += ProtectionInterval(intervalStartMs, timestampMs)
            }

            currentHealth = event.health
            intervalStartMs = if (currentHealth == ProtectionHealth.ACTIVE) timestampMs else null
        }

        if (currentHealth == ProtectionHealth.ACTIVE && intervalStartMs != null) {
            intervals += ProtectionInterval(intervalStartMs, sessionEndMs)
        }

        return intervals.filter { interval -> interval.durationMs > 0 }
    }

    private fun eventTimestamp(
        healthEvent: HealthEvent,
        usesElapsedRealtime: Boolean,
    ): Long =
        if (usesElapsedRealtime) {
            healthEvent.elapsedRealtimeMs
        } else {
            healthEvent.timestampEpochMs
        }

    private fun intersect(
        first: List<ProtectionInterval>,
        second: List<ProtectionInterval>,
    ): List<ProtectionInterval> {
        val intersections = mutableListOf<ProtectionInterval>()
        var firstIndex = 0
        var secondIndex = 0

        while (firstIndex < first.size && secondIndex < second.size) {
            val firstInterval = first[firstIndex]
            val secondInterval = second[secondIndex]
            val startMs = maxOf(firstInterval.startMs, secondInterval.startMs)
            val endMs = minOf(firstInterval.endMs, secondInterval.endMs)
            if (endMs > startMs) {
                intersections += ProtectionInterval(startMs, endMs)
            }

            if (firstInterval.endMs <= secondInterval.endMs) {
                firstIndex += 1
            } else {
                secondIndex += 1
            }
        }

        return intersections
    }

    private companion object {
        const val DEFAULT_TOLERANCE_MS = 2_000L
    }
}
