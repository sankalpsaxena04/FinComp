package com.sandev.fincomp.ui.home

import com.sandev.fincomp.domain.model.Transaction

data class HomeUiState(
    val balance: Double = 0.0,
    val income: Double = 0.0,
    val expenses: Double = 0.0,
    val streak: Int = 0,
    val recentTransactions: List<Transaction> = emptyList(),
    val dailyLimit: Double = 1000.0,
    val shouldShowWalkthrough: Boolean = false,
    val currentWalkthroughStep: Int = 0
)