package com.sandev.fincomp.ui.add_edit

import com.sandev.fincomp.domain.model.TransactionType
import java.time.ZonedDateTime

sealed interface AddEditUiEvent {
    data class AmountChanged(val amount: String) : AddEditUiEvent
    data class TypeChanged(val type: TransactionType) : AddEditUiEvent
    data class CategoryChanged(val category: String) : AddEditUiEvent
    data class NoteChanged(val note: String) : AddEditUiEvent
    data class DateChanged(val date: ZonedDateTime) : AddEditUiEvent
    object SaveTransaction : AddEditUiEvent
}
