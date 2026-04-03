package com.sandev.fincomp.data.mapper

import com.sandev.fincomp.data.local.entity.TransactionEntity
import com.sandev.fincomp.domain.model.Transaction
import java.time.Instant
import java.time.ZoneId
import java.time.ZonedDateTime

fun TransactionEntity.toDomain(): Transaction {
    return Transaction(
        id = id,
        amount = amount,
        type = type,
        category = category,
        date = ZonedDateTime.ofInstant(Instant.ofEpochMilli(date), ZoneId.systemDefault()),
        note = note
    )
}

fun Transaction.toEntity(): TransactionEntity {
    return TransactionEntity(
        id = id,
        amount = amount,
        type = type,
        category = category,
        date = date.toInstant().toEpochMilli(),
        note = note
    )
}
