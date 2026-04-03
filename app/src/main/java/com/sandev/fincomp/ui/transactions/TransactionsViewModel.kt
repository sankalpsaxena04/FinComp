package com.sandev.fincomp.ui.transactions

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.sandev.fincomp.domain.usecase.DeleteTransactionUseCase
import com.sandev.fincomp.domain.usecase.GetTransactionsUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class TransactionsViewModel @Inject constructor(
    private val getTransactionsUseCase: GetTransactionsUseCase,
    private val deleteTransactionUseCase: DeleteTransactionUseCase
) : ViewModel() {

    private val _searchQuery = MutableStateFlow("")
    private val _filterType = MutableStateFlow<com.sandev.fincomp.domain.model.TransactionType?>(null)
    private val _isSearchVisible = MutableStateFlow(false)

    val uiState: StateFlow<TransactionsUiState> = combine(
        getTransactionsUseCase(),
        _searchQuery,
        _filterType,
        _isSearchVisible
    ) { transactions, query, filter, isSearchVisible ->
        val filteredTransactions = transactions.filter { transaction ->
            val matchesQuery = transaction.category.contains(query, ignoreCase = true) ||
                    transaction.note.contains(query, ignoreCase = true)
            val matchesFilter = filter == null || transaction.type == filter
            matchesQuery && matchesFilter
        }
        TransactionsUiState(
            transactions = filteredTransactions,
            searchQuery = query,
            filterType = filter,
            isSearchVisible = isSearchVisible
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = TransactionsUiState()
    )

    fun onEvent(event: TransactionsUiEvent) {
        when (event) {
            is TransactionsUiEvent.SearchQueryChanged -> {
                _searchQuery.value = event.query
            }
            is TransactionsUiEvent.FilterTypeChanged -> {
                _filterType.value = event.type
            }
            is TransactionsUiEvent.DeleteTransaction -> {
                viewModelScope.launch {
                    deleteTransactionUseCase(event.transaction)
                }
            }
            TransactionsUiEvent.ToggleSearchVisibility -> {
                _isSearchVisible.value = !_isSearchVisible.value
                if (!_isSearchVisible.value) {
                    _searchQuery.value = ""
                }
            }
        }
    }
}
