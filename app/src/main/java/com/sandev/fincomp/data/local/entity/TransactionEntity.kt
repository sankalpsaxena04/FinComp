package com.sandev.fincomp.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.sandev.fincomp.domain.model.TransactionType

@Entity(tableName = "transactions")
data class TransactionEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long? = null,
    val amount: Double,
    val type: TransactionType,
    val category: String,
    val date: Long, // Storing as timestamp
    val note: String
)
