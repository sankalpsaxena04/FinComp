package com.sandev.fincomp.domain.usecase

import com.sandev.fincomp.domain.model.Transaction
import com.sandev.fincomp.domain.model.TransactionType
import com.sandev.fincomp.domain.repository.TransactionRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.time.LocalDate
import java.time.ZonedDateTime
import javax.inject.Inject

/**
 * Calculates the "Mindful Spending Streak" based on a daily discretionary spending limit.
 * The streak increments for every consecutive day the user stays under the limit.
 */
class CalculateStreakUseCase @Inject constructor(
    private val repository: TransactionRepository
) {
    operator fun invoke(dailyLimit: Double): Flow<Int> {
        return repository.getAllTransactions().map { transactions ->
            calculateStreak(transactions, dailyLimit)
        }
    }

    private fun calculateStreak(transactions: List<Transaction>, dailyLimit: Double): Int {
        if (transactions.isEmpty()) return 0

        // Group transactions by date (ignoring time)
        val dailyExpenses = transactions
            .filter { it.type == TransactionType.EXPENSE }
            .groupBy { it.date.toLocalDate() }
            .mapValues { entry -> entry.value.sumOf { it.amount } }

        var streak = 0
        var currentDate = LocalDate.now()

        // Check back from today
        while (true) {
            val totalExpense = dailyExpenses[currentDate] ?: 0.0
            
            if (totalExpense <= dailyLimit) {
                // If it's today and they haven't spent anything, it counts.
                // If they've spent under limit, it counts.
                streak++
                currentDate = currentDate.minusDays(1)
            } else {
                // Limit exceeded, streak ends here.
                break
            }
            
            // Safety break to prevent infinite loop (e.g. if we want to limit history)
            if (streak > 365) break 
        }

        return streak
    }
}
