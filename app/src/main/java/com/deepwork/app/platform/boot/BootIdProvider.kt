package com.deepwork.app.platform.boot

interface BootIdProvider {
    fun currentBootId(): Int?
}
