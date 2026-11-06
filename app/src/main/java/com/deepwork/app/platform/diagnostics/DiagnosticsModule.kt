package com.deepwork.app.platform.diagnostics

import com.deepwork.app.domain.repository.DiagnosticsExporter
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

@Module
@InstallIn(SingletonComponent::class)
abstract class DiagnosticsModule {
    @Binds
    abstract fun bindDiagnosticsExporter(implementation: AndroidDiagnosticsExporter): DiagnosticsExporter
}
