package com.deepwork.app.feature.history

import com.deepwork.app.domain.model.Session

data class HistorySessionDetailUiState(
    val isLoading: Boolean = true,
    val session: Session? = null,
)
