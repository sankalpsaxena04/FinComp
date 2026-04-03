package com.sandev.fincomp.ui.add_edit

import com.sandev.fincomp.domain.model.TransactionType
import java.time.ZonedDateTime

data class AddEditUiState(
    val amount: String = "",
    val type: TransactionType = TransactionType.EXPENSE,
    val category: String = "",
    val note: String = "",
    val date: ZonedDateTime = ZonedDateTime.now(),
    val isSaving: Boolean = false,
    val isEditing: Boolean = false,
    val errorMessage: String? = null
)
