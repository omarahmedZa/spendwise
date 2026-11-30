package com.myexpenseslite.presentation.recurring

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.myexpenseslite.domain.usecase.GenerateDueRecurringTransactionsUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import java.time.LocalDate
import javax.inject.Inject
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch

@HiltViewModel
class RecurringGenerationViewModel @Inject constructor(
    private val generateDueRecurringTransactionsUseCase: GenerateDueRecurringTransactionsUseCase,
) : ViewModel() {

    private var generationJob: Job? = null

    fun generateDue(today: LocalDate = LocalDate.now()) {
        if (generationJob?.isActive == true) return
        generationJob = viewModelScope.launch {
            try {
                generateDueRecurringTransactionsUseCase.execute(today)
            } catch (e: CancellationException) {
                throw e
            } catch (_: Throwable) {
                // Best-effort: generation failures must not crash resume flow.
            }
        }
    }
}
