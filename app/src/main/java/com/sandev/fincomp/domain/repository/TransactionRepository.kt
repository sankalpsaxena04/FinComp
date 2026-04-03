package com.sandev.fincomp.domain.repository

import com.sandev.fincomp.domain.model.Transaction
import kotlinx.coroutines.flow.Flow

interface TransactionRepository {
    fun getAllTransactions(): Flow<List<Transaction>>
    suspend fun getTransactionById(id: Long): Transaction?
    suspend fun insertTransaction(transaction: Transaction)
    suspend fun deleteTransaction(transaction: Transaction)
    fun getTotalIncome(): Flow<Double>
    fun getTotalExpense(): Flow<Double>
}
