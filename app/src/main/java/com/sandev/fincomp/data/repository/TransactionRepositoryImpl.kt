package com.sandev.fincomp.data.repository

import com.sandev.fincomp.data.local.dao.TransactionDao
import com.sandev.fincomp.data.mapper.toDomain
import com.sandev.fincomp.data.mapper.toEntity
import com.sandev.fincomp.domain.model.Transaction
import com.sandev.fincomp.domain.repository.TransactionRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject

class TransactionRepositoryImpl @Inject constructor(
    private val dao: TransactionDao
) : TransactionRepository {

    override fun getAllTransactions(): Flow<List<Transaction>> {
        return dao.getAllTransactions().map { entities ->
            entities.map { it.toDomain() }
        }
    }

    override suspend fun getTransactionById(id: Long): Transaction? {
        return dao.getTransactionById(id)?.toDomain()
    }

    override suspend fun insertTransaction(transaction: Transaction) {
        dao.insertTransaction(transaction.toEntity())
    }

    override suspend fun deleteTransaction(transaction: Transaction) {
        dao.deleteTransaction(transaction.toEntity())
    }

    override fun getTotalIncome(): Flow<Double> {
        return dao.getTotalIncome().map { it ?: 0.0 }
    }

    override fun getTotalExpense(): Flow<Double> {
        return dao.getTotalExpense().map { it ?: 0.0 }
    }
}
