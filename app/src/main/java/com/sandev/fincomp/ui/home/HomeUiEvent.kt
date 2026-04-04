package com.sandev.fincomp.ui.home

sealed interface HomeUiEvent {
    data class UpdateDailyLimit(val newLimit: Double) : HomeUiEvent
    object AddTransactionClicked : HomeUiEvent
    object ViewAllTransactionsClicked : HomeUiEvent
    object NextWalkthroughStep : HomeUiEvent
    object DismissWalkthrough : HomeUiEvent
}
