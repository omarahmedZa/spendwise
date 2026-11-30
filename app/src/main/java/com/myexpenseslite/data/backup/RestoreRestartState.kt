package com.myexpenseslite.data.backup

import java.util.concurrent.atomic.AtomicBoolean

object RestoreRestartState {
    private val restartRequired = AtomicBoolean(false)

    fun markRestartRequired() {
        restartRequired.set(true)
    }

    fun isRestartRequired(): Boolean = restartRequired.get()
}
