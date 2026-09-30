package com.deepwork.app.platform.accessibility

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class EnforcementSnapshotStore
    @Inject
    constructor() {
        @Volatile
        private var currentSnapshot = EnforcementSnapshot.EMPTY

        private val snapshotFlow = MutableStateFlow(currentSnapshot)

        val snapshots: StateFlow<EnforcementSnapshot> = snapshotFlow.asStateFlow()

        fun current(): EnforcementSnapshot = currentSnapshot

        fun replace(snapshot: EnforcementSnapshot) {
            currentSnapshot = snapshot
            snapshotFlow.value = snapshot
        }
    }
