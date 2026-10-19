package com.deepwork.app.domain.repository

interface BootIdProvider {
    fun currentBootId(): Int?
}
