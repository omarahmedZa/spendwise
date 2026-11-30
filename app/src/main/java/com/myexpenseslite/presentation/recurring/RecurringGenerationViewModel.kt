package com.myexpenseslite.presentation.recurring

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.myexpenseslite.domain.usecase.GenerateDueRecurringTransactionsUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import java.time.LocalDate
import javax.inject.Inject
import kotlinx.coroutines.launch

@HiltViewModel
class RecurringGenerationViewModel @Inject constructor(
    private val generateDueRecurringTransactionsUseCase: GenerateDueRecurringTransactionsUseCase,
) : ViewModel() {

    fun generateDue(today: LocalDate = LocalDate.now()) {
        viewModelScope.launch {
            generateDueRecurringTransactionsUseCase.execute(today)
        }
    }
}
