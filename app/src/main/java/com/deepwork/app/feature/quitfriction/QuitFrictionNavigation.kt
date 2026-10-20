package com.deepwork.app.feature.quitfriction

sealed interface QuitFrictionNavigation {
    data object SessionQuit : QuitFrictionNavigation
}
