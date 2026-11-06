package com.deepwork.app.domain.repository

interface DiagnosticsExporter {
    suspend fun exportAndShare()
}
