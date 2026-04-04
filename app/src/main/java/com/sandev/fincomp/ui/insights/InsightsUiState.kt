package com.sandev.fincomp.ui.insights

data class InsightsUiState(
    val categoryTotals: Map<String, Double> = emptyMap(),
    val dailyExpenses: List<Pair<String, Double>> = emptyList(),
    val totalExpense: Double = 0.0,
    val totalIncome: Double = 0.0,
    val weekOverWeekComparison: Double = 0.0, // Percentage change
    val isLoading: Boolean = false
)
