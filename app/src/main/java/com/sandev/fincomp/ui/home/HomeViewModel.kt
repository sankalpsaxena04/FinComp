package com.sandev.fincomp.ui.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.sandev.fincomp.domain.repository.TransactionRepository
import com.sandev.fincomp.domain.usecase.CalculateStreakUseCase
import com.sandev.fincomp.domain.usecase.GetTransactionsUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.*
import javax.inject.Inject

@HiltViewModel
class HomeViewModel @Inject constructor(
    private val getTransactionsUseCase: GetTransactionsUseCase,
    private val calculateStreakUseCase: CalculateStreakUseCase,
    private val repository: TransactionRepository
) : ViewModel() {

    private val _dailyLimit = MutableStateFlow(50.0)

    @OptIn(ExperimentalCoroutinesApi::class)
    val uiState: StateFlow<HomeUiState> = combine(
        repository.getTotalIncome(),
        repository.getTotalExpense(),
        getTransactionsUseCase(),
        _dailyLimit
    ) { income, expense, transactions, limit ->
        // Create a tuple of the basics
        val basics = Triple(income, expense, transactions)
        basics to limit
    }.flatMapLatest { (basics, limit) ->
        // Use flatMapLatest to switch to a new streak flow whenever basics or limit change
        calculateStreakUseCase(limit).map { streak ->
            val (income, expense, transactions) = basics
            HomeUiState(
                balance = income - expense,
                income = income,
                expenses = expense,
                recentTransactions = transactions.take(5),
                streak = streak,
                dailyLimit = limit
            )
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = HomeUiState()
    )

    fun onEvent(event: HomeUiEvent) {
        when (event) {
            is HomeUiEvent.UpdateDailyLimit -> {
                _dailyLimit.value = event.newLimit
            }
            HomeUiEvent.AddTransactionClicked -> {
                // Handled via navigation in UI
            }
            HomeUiEvent.ViewAllTransactionsClicked -> {
                // Handled via navigation in UI
            }
        }
    }
}
