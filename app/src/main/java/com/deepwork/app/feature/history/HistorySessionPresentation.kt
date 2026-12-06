package com.deepwork.app.feature.history

import com.deepwork.app.core.ui.theme.MutedGray
import com.deepwork.app.core.ui.theme.ProtectionGreen
import com.deepwork.app.core.ui.theme.ProtectionOrange
import com.deepwork.app.core.ui.theme.ProtectionRed
import com.deepwork.app.domain.model.DistractionBucket
import com.deepwork.app.domain.model.GoalOutcome
import com.deepwork.app.domain.model.IntegrityState
import com.deepwork.app.domain.model.Session
import com.deepwork.app.domain.model.SessionStatus
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter

fun Session.historyIntegrityLabel(): HistoryIntegrityLabel =
    when (integrityState) {
        IntegrityState.PROTECTED -> HistoryIntegrityLabel("Protected", ProtectionGreen)
        IntegrityState.PARTIALLY_PROTECTED ->
            HistoryIntegrityLabel("Partially protected", ProtectionOrange)

        IntegrityState.PROTECTION_UNAVAILABLE ->
            if (blockedApps.isEmpty() && !notificationProtectionEnabled) {
                HistoryIntegrityLabel("No protection selected", MutedGray)
            } else {
                HistoryIntegrityLabel("Unprotected", ProtectionRed)
            }
    }

fun Session.historySessionDetails(): String {
    val sessionZoneId = runCatching { ZoneId.of(zoneId) }.getOrDefault(ZoneId.systemDefault())
    val date =
        Instant
            .ofEpochMilli(startedAtEpochMs)
            .atZone(sessionZoneId)
            .format(SESSION_DATE_FORMATTER)
    val duration =
        actualDurationMs?.let(HistoryDurationFormatter::format)
            ?: if (status == SessionStatus.ACTIVE) "In progress" else "No recorded duration"
    return "$date  |  $duration"
}

fun Session.historyStatusLabel(): String =
    when (status) {
        SessionStatus.ACTIVE -> "Active"
        SessionStatus.INTERRUPTED -> "Interrupted"
        SessionStatus.COMPLETED -> "Completed"
        SessionStatus.QUIT -> "Quit"
        SessionStatus.INTERRUPTED_RECOVERED -> "Recovered"
    }

fun GoalOutcome.historyLabel(): String =
    when (this) {
        GoalOutcome.ACCOMPLISHED -> "Accomplished"
        GoalOutcome.PARTIAL -> "Partly accomplished"
        GoalOutcome.NOT_ACCOMPLISHED -> "Not accomplished"
    }

fun DistractionBucket.historyLabel(): String =
    when (this) {
        DistractionBucket.ZERO -> "0"
        DistractionBucket.ONE -> "1"
        DistractionBucket.TWO_THREE -> "2-3"
        DistractionBucket.FOUR_PLUS -> "4+"
    }

private val SESSION_DATE_FORMATTER = DateTimeFormatter.ofPattern("d MMM, h:mm a")
