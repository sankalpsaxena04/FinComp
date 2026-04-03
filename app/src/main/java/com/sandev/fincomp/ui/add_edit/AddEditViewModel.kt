package com.sandev.fincomp.ui.add_edit

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.sandev.fincomp.domain.model.Transaction
import com.sandev.fincomp.domain.model.TransactionType
import com.sandev.fincomp.domain.repository.TransactionRepository
import com.sandev.fincomp.domain.usecase.UpsertTransactionUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class AddEditViewModel @Inject constructor(
    private val upsertTransactionUseCase: UpsertTransactionUseCase,
    private val repository: TransactionRepository,
    private val savedStateHandle: SavedStateHandle
) : ViewModel() {

    private val _uiState = MutableStateFlow(AddEditUiState())
    val uiState: StateFlow<AddEditUiState> = _uiState.asStateFlow()

    private val _eventFlow = MutableSharedFlow<UiEvent>()
    val eventFlow = _eventFlow.asSharedFlow()

    private var currentTransactionId: Long? = null

    init {
        savedStateHandle.get<Long>("id")?.let { id ->
            if (id != -1L) {
                currentTransactionId = id
                viewModelScope.launch {
                    repository.getTransactionById(id)?.let { transaction ->
                        _uiState.update { it.copy(
                            amount = transaction.amount.toString(),
                            type = transaction.type,
                            category = transaction.category,
                            note = transaction.note,
                            date = transaction.date,
                            isEditing = true
                        ) }
                    }
                }
            }
        }
    }

    fun onEvent(event: AddEditUiEvent) {
        when (event) {
            is AddEditUiEvent.AmountChanged -> {
                _uiState.update { it.copy(amount = event.amount) }
            }
            is AddEditUiEvent.TypeChanged -> {
                _uiState.update { it.copy(type = event.type) }
            }
            is AddEditUiEvent.CategoryChanged -> {
                _uiState.update { it.copy(category = event.category) }
            }
            is AddEditUiEvent.DateChanged -> {
                _uiState.update { it.copy(date = event.date) }
            }
            is AddEditUiEvent.NoteChanged -> {
                _uiState.update { it.copy(note = event.note) }
            }
            AddEditUiEvent.SaveTransaction -> {
                saveTransaction()
            }
        }
    }

    private fun saveTransaction() {
        val state = _uiState.value
        val amount = state.amount.toDoubleOrNull()
        
        if (amount == null || amount <= 0) {
            _uiState.update { it.copy(errorMessage = "Please enter a valid amount") }
            return
        }
        
        if (state.category.isBlank()) {
            _uiState.update { it.copy(errorMessage = "Please select a category") }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isSaving = true) }
            try {
                upsertTransactionUseCase(
                    Transaction(
                        id = currentTransactionId,
                        amount = amount,
                        type = state.type,
                        category = state.category,
                        date = state.date,
                        note = state.note
                    )
                )
                _eventFlow.emit(UiEvent.SaveSuccess)
            } catch (e: Exception) {
                _uiState.update { it.copy(isSaving = false, errorMessage = "Failed to save transaction") }
            }
        }
    }

    sealed interface UiEvent {
        object SaveSuccess : UiEvent
    }
}
