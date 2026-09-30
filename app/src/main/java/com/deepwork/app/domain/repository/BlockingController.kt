package com.deepwork.app.domain.repository

import com.deepwork.app.domain.model.BlockAttempt
import com.deepwork.app.domain.model.HealthSnapshot
import com.deepwork.app.domain.model.ProtectionOwner
import kotlinx.coroutines.flow.Flow

interface BlockingController {
    suspend fun startProtecting(
        owner: ProtectionOwner,
        packages: Set<String>,
        endsAtElapsedMs: Long,
    )

    suspend fun stopProtecting(owner: ProtectionOwner)

    val health: Flow<HealthSnapshot>

    val attempts: Flow<BlockAttempt>
}
