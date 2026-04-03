package com.sandev.fincomp.ui.transactions

import com.sandev.fincomp.domain.model.Transaction
import com.sandev.fincomp.domain.model.TransactionType

sealed interface TransactionsUiEvent {
    data class SearchQueryChanged(val query: String) : TransactionsUiEvent
    data class FilterTypeChanged(val type: TransactionType?) : TransactionsUiEvent
    data class DeleteTransaction(val transaction: Transaction) : TransactionsUiEvent
    object ToggleSearchVisibility : TransactionsUiEvent
}
