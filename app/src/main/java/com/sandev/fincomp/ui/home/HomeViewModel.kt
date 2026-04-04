package com.sandev.fincomp.ui.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.sandev.fincomp.data.local.PreferencesManager
import com.sandev.fincomp.domain.model.Transaction
import com.sandev.fincomp.domain.repository.TransactionRepository
import com.sandev.fincomp.domain.usecase.CalculateStreakUseCase
import com.sandev.fincomp.domain.usecase.GetTransactionsUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class HomeViewModel @Inject constructor(
    private val getTransactionsUseCase: GetTransactionsUseCase,
    private val calculateStreakUseCase: CalculateStreakUseCase,
    private val repository: TransactionRepository,
    private val preferencesManager: PreferencesManager
) : ViewModel() {

    private val _dailyLimit = MutableStateFlow(50.0)
    private val _walkthroughStep = MutableStateFlow(0)
    private val _showWalkthrough = MutableStateFlow(false)

    init {
        viewModelScope.launch {
            preferencesManager.hasCompletedWalkthrough.take(1).collect { completed ->
                _showWalkthrough.value = !completed
            }
        }
    }

    @OptIn(ExperimentalCoroutinesApi::class)
    val uiState: StateFlow<HomeUiState> = combine(
        repository.getTotalIncome(),
        repository.getTotalExpense(),
        getTransactionsUseCase(),
        _dailyLimit,
        _showWalkthrough,
        _walkthroughStep
    ) { params ->
        val income = params[0] as Double
        val expense = params[1] as Double
        val transactions = params[2] as List<Transaction>
        val limit = params[3] as Double
        val showWalk = params[4] as Boolean
        val step = params[5] as Int

        HomeUiState(
            balance = income - expense,
            income = income,
            expenses = expense,
            recentTransactions = transactions.take(5),
            dailyLimit = limit,
            shouldShowWalkthrough = showWalk,
            currentWalkthroughStep = step
        )
    }.flatMapLatest { state ->
        calculateStreakUseCase(state.dailyLimit).map { streak ->
            state.copy(streak = streak)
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
            HomeUiEvent.NextWalkthroughStep -> {
                if (_walkthroughStep.value < 2) {
                    _walkthroughStep.value += 1
                } else {
                    _showWalkthrough.value = false
                    viewModelScope.launch {
                        preferencesManager.updateWalkthroughCompleted(true)
                    }
                }
            }
            HomeUiEvent.DismissWalkthrough -> {
                _showWalkthrough.value = false
                viewModelScope.launch {
                    preferencesManager.updateWalkthroughCompleted(true)
                }
            }
        }
    }
}
