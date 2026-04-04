package com.sandev.fincomp.ui.transactions

import com.sandev.fincomp.domain.model.Transaction
import com.sandev.fincomp.domain.model.TransactionType

data class TransactionsUiState(
    val transactions: List<Transaction> = emptyList(),
    val searchQuery: String = "",
    val filterType: TransactionType? = null,
    val isSearchVisible: Boolean = false,
    val transactionToDelete: Transaction? = null
)