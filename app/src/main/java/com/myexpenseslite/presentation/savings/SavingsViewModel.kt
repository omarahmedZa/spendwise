package com.myexpenseslite.presentation.savings

import android.util.Log

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.myexpenseslite.data.preferences.UserPreferencesRepository
import com.myexpenseslite.domain.model.CurrencyCatalog
import com.myexpenseslite.domain.model.MoneyFormatter
import com.myexpenseslite.domain.model.MoneyMinor
import com.myexpenseslite.domain.model.SavingsGoal
import com.myexpenseslite.domain.repository.SavingsGoalRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import java.time.LocalDate
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

@HiltViewModel
class SavingsViewModel @Inject constructor(
    private val repository: SavingsGoalRepository,
    userPreferencesRepository: UserPreferencesRepository,
) : ViewModel() {

    private val currencyCode: String = userPreferencesRepository.getCurrencyCode()
    private val fractionDigits: Int = CurrencyCatalog.get(currencyCode).fractionDigits

    private val _uiState = MutableStateFlow(SavingsUiState(currencyCode = currencyCode))
    val uiState: StateFlow<SavingsUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            repository.observeGoals().collectLatest { goals ->
                _uiState.update { it.copy(goals = goals).validated() }
            }
        }
    }

    fun startCreate() {
        _uiState.update {
            it.copy(
                isEditorOpen = true,
                editingGoalId = null,
                nameInput = "",
                targetInput = "",
                savedInput = "",
                deadlineInput = "",
                noteInput = "",
                nameError = null, targetError = null, savedError = null, deadlineError = null,
            ).validated()
        }
    }

    fun startEdit(goal: SavingsGoal) {
        _uiState.update {
            it.copy(
                isEditorOpen = true,
                editingGoalId = goal.id,
                nameInput = goal.name,
                targetInput = MoneyFormatter.formatPlain(goal.targetAmountMinor, CurrencyCatalog.get(currencyCode)),
                savedInput = MoneyFormatter.formatPlain(goal.savedAmountMinor, CurrencyCatalog.get(currencyCode)),
                deadlineInput = goal.deadline?.toString().orEmpty(),
                noteInput = goal.note.orEmpty(),
                nameError = null, targetError = null, savedError = null, deadlineError = null,
            ).validated()
        }
    }

    fun onCancel() {
        _uiState.update {
            it.copy(
                isEditorOpen = false, editingGoalId = null,
                nameInput = "", targetInput = "", savedInput = "", deadlineInput = "", noteInput = "",
                nameError = null, targetError = null, savedError = null, deadlineError = null,
            ).validated()
        }
    }

    fun onNameChange(v: String) = _uiState.update { it.copy(nameInput = v, nameError = null).validated() }
    fun onTargetChange(v: String) = _uiState.update { it.copy(targetInput = v, targetError = null).validated() }
    fun onSavedChange(v: String) = _uiState.update { it.copy(savedInput = v, savedError = null).validated() }
    fun onDeadlineChange(v: String) = _uiState.update { it.copy(deadlineInput = v, deadlineError = null).validated() }
    fun onNoteChange(v: String) = _uiState.update { it.copy(noteInput = v) }

    fun onSave() {
        val validated = _uiState.value.withValidationErrors()
        _uiState.value = validated
        if (!validated.canSave || validated.isSaving) return
        val target = parseAmount(validated.targetInput) ?: return
        val saved = parseAmount(validated.savedInput.ifBlank { "0" }) ?: MoneyMinor.ZERO
        val deadline = validated.deadlineInput.trim().takeIf { it.isNotEmpty() }?.let { runCatching { LocalDate.parse(it) }.getOrNull() }
        viewModelScope.launch {
            _uiState.update { it.copy(isSaving = true) }
            try {
                repository.upsert(
                    SavingsGoal(
                        id = validated.editingGoalId ?: 0L,
                        name = validated.nameInput.trim(),
                        targetAmountMinor = target,
                        savedAmountMinor = saved,
                        deadline = deadline,
                        note = validated.noteInput.trim().ifEmpty { null },
                    ),
                )
                _uiState.update {
                    it.copy(
                        isSaving = false, isEditorOpen = false, editingGoalId = null,
                        nameInput = "", targetInput = "", savedInput = "", deadlineInput = "", noteInput = "",
                        nameError = null, targetError = null, savedError = null, deadlineError = null,
                    ).validated()
                }
            } catch (t: kotlinx.coroutines.CancellationException) {
                throw t
            } catch (t: Throwable) {
                _uiState.update {
                    it.copy(
                        isSaving = false,
                        nameError = "Could not save savings goal: ${t.message ?: "unexpected error"}",
                    )
                }
            }
        }
    }

    fun onDelete(goal: SavingsGoal) {
        viewModelScope.launch {
            try {
                repository.delete(goal)
                _uiState.update { it.copy(actionError = null) }
            } catch (t: kotlinx.coroutines.CancellationException) {
                throw t
            } catch (t: Throwable) {
                Log.e("Spendwise", "Could not delete savings goal", t)
                _uiState.update {
                    it.copy(actionError = "Could not delete savings goal: ${t.message ?: "unexpected error"}")
                }
            }
        }
    }

    private fun SavingsUiState.validated(): SavingsUiState {
        val nameOk = nameInput.trim().isNotEmpty()
        val target = parseAmount(targetInput)
        val saved = parseAmount(savedInput.ifBlank { "0" })
        val deadlineOk = deadlineInput.trim().isEmpty() || runCatching { LocalDate.parse(deadlineInput.trim()) }.isSuccess
        return copy(canSave = nameOk && target != null && target.cents > 0 && saved != null && saved.cents >= 0 && deadlineOk)
    }

    private fun SavingsUiState.withValidationErrors(): SavingsUiState {
        val nameError = if (nameInput.trim().isEmpty()) "Name is required" else null
        val target = parseAmount(targetInput)
        val targetError = when {
            target == null -> "Invalid amount"
            target.cents <= 0 -> "Target must be greater than 0"
            else -> null
        }
        val saved = parseAmount(savedInput.ifBlank { "0" })
        val savedError = when {
            saved == null -> "Invalid amount"
            saved.cents < 0 -> "Saved cannot be negative"
            else -> null
        }
        val deadlineError = if (deadlineInput.trim().isNotEmpty() && runCatching { LocalDate.parse(deadlineInput.trim()) }.isFailure) {
            "Use YYYY-MM-DD"
        } else null
        return copy(
            nameError = nameError,
            targetError = targetError,
            savedError = savedError,
            deadlineError = deadlineError,
            canSave = nameError == null && targetError == null && savedError == null && deadlineError == null,
        )
    }

    private fun parseAmount(input: String): MoneyMinor? = MoneyFormatter.parseToMinor(input, fractionDigits)
}
