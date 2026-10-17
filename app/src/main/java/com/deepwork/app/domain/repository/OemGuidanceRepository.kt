package com.deepwork.app.domain.repository

import com.deepwork.app.domain.model.OemGuidance

interface OemGuidanceRepository {
    fun currentGuidance(): OemGuidance

    suspend fun acknowledgeGuidance()
}
