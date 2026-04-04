package com.sandev.fincomp.ui.home

sealed interface HomeUiEvent {
    data class UpdateDailyLimit(val newLimit: Double) : HomeUiEvent
    object NextWalkthroughStep : HomeUiEvent
    object DismissWalkthrough : HomeUiEvent
}
