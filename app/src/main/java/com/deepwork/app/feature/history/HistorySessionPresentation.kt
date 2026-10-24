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
        IntegrityState.PROTECTED -> HistoryIntegrityLabel("PROTECTED", ProtectionGreen)
        IntegrityState.PARTIALLY_PROTECTED ->
            HistoryIntegrityLabel("PARTIALLY PROTECTED", ProtectionOrange)

        IntegrityState.PROTECTION_UNAVAILABLE ->
            if (blockedApps.isEmpty() && !notificationProtectionEnabled) {
                HistoryIntegrityLabel("NO PROTECTION SELECTED", MutedGray)
            } else {
                HistoryIntegrityLabel("UNPROTECTED", ProtectionRed)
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
            ?: if (status == SessionStatus.ACTIVE) "IN PROGRESS" else "NO RECORDED DURATION"
    return "$date  |  $duration"
}

fun Session.historyStatusLabel(): String =
    when (status) {
        SessionStatus.ACTIVE -> "ACTIVE"
        SessionStatus.INTERRUPTED -> "INTERRUPTED"
        SessionStatus.COMPLETED -> "COMPLETED"
        SessionStatus.QUIT -> "QUIT"
        SessionStatus.INTERRUPTED_RECOVERED -> "RECOVERED"
    }

fun GoalOutcome.historyLabel(): String =
    when (this) {
        GoalOutcome.ACCOMPLISHED -> "ACCOMPLISHED"
        GoalOutcome.PARTIAL -> "PARTLY ACCOMPLISHED"
        GoalOutcome.NOT_ACCOMPLISHED -> "NOT ACCOMPLISHED"
    }

fun DistractionBucket.historyLabel(): String =
    when (this) {
        DistractionBucket.ZERO -> "0"
        DistractionBucket.ONE -> "1"
        DistractionBucket.TWO_THREE -> "2-3"
        DistractionBucket.FOUR_PLUS -> "4+"
    }

private val SESSION_DATE_FORMATTER = DateTimeFormatter.ofPattern("d MMM, h:mm a")
