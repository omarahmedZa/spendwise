package com.myexpenseslite.presentation.template

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.myexpenseslite.domain.model.Template
import com.myexpenseslite.domain.repository.TemplateRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn

data class TemplatesUiState(
    val templates: List<Template> = emptyList(),
)

@HiltViewModel
class TemplatesViewModel @Inject constructor(
    templateRepository: TemplateRepository,
) : ViewModel() {
    val uiState: StateFlow<TemplatesUiState> = templateRepository.observeTemplates()
        .map { TemplatesUiState(templates = it) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), TemplatesUiState())
}
