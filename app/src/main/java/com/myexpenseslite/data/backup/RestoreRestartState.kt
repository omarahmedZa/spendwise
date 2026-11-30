package com.myexpenseslite.data.backup

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

object RestoreRestartState {
    private val _restartRequired = MutableStateFlow(false)
    val restartRequired: StateFlow<Boolean> = _restartRequired.asStateFlow()

    fun markRestartRequired() {
        _restartRequired.value = true
    }

    fun isRestartRequired(): Boolean = _restartRequired.value

    internal fun resetForTests() {
        _restartRequired.value = false
    }
}
