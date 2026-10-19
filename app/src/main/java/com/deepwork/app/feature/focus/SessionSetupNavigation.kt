package com.deepwork.app.feature.focus

sealed interface SessionSetupNavigation {
    data object ActiveSession : SessionSetupNavigation
}
