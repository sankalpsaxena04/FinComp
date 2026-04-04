package com.sandev.fincomp.ui.insights

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.sandev.fincomp.domain.model.TransactionType
import com.sandev.fincomp.domain.usecase.GetTransactionsUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import java.time.LocalDate
import java.time.temporal.ChronoUnit
import javax.inject.Inject

@HiltViewModel
class InsightsViewModel @Inject constructor(
    private val getTransactionsUseCase: GetTransactionsUseCase
) : ViewModel() {

    val uiState: StateFlow<InsightsUiState> = getTransactionsUseCase()
        .map { transactions ->
            val expenses = transactions.filter { it.type == TransactionType.EXPENSE }
            val income = transactions.filter { it.type == TransactionType.INCOME }

            val categoryTotals = expenses
                .groupBy { it.category }
                .mapValues { entry -> entry.value.sumOf { it.amount } }

            // Calculate daily expenses for the last 7 days
            val dailyExpenses = (0..6).reversed().map { daysAgo ->
                val date = LocalDate.now().minusDays(daysAgo.toLong())
                val amount = expenses
                    .filter { it.date.toLocalDate() == date }
                    .sumOf { it.amount }
                date.dayOfWeek.name.take(3) to amount
            }

            val totalExpense = expenses.sumOf { it.amount }
            val totalIncome = income.sumOf { it.amount }

            // Calculate week-over-week comparison
            val now = LocalDate.now()
            val thisWeekStart = now.minusDays(now.dayOfWeek.value.toLong() - 1)
            val lastWeekStart = thisWeekStart.minusWeeks(1)

            val thisWeekExpense = expenses
                .filter { !it.date.toLocalDate().isBefore(thisWeekStart) }
                .sumOf { it.amount }
            
            val lastWeekExpense = expenses
                .filter { 
                    val date = it.date.toLocalDate()
                    !date.isBefore(lastWeekStart) && date.isBefore(thisWeekStart)
                }
                .sumOf { it.amount }

            val percentageChange = if (lastWeekExpense > 0) {
                ((thisWeekExpense - lastWeekExpense) / lastWeekExpense) * 100
            } else {
                0.0
            }

            InsightsUiState(
                categoryTotals = categoryTotals,
                dailyExpenses = dailyExpenses,
                totalExpense = totalExpense,
                totalIncome = totalIncome,
                weekOverWeekComparison = percentageChange,
                isLoading = false
            )
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = InsightsUiState(isLoading = true)
        )
}
