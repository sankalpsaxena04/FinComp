package com.sandev.fincomp.domain.model

import java.time.ZonedDateTime

data class Transaction(
    val id: Long? = null,
    val amount: Double,
    val type: TransactionType,
    val category: String,
    val date: ZonedDateTime,
    val note: String
)
