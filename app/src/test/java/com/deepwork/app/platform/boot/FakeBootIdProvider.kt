package com.deepwork.app.platform.boot

import com.deepwork.app.domain.repository.BootIdProvider

class FakeBootIdProvider(
    private var bootId: Int? = 1,
) : BootIdProvider {
    override fun currentBootId(): Int? = bootId

    fun setCurrentBootId(value: Int?) {
        bootId = value
    }
}
