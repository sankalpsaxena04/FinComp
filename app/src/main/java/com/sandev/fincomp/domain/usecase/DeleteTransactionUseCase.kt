package com.sandev.fincomp.domain.usecase

import com.sandev.fincomp.domain.model.Transaction
import com.sandev.fincomp.domain.repository.TransactionRepository
import javax.inject.Inject

class DeleteTransactionUseCase @Inject constructor(
    private val repository: TransactionRepository
) {
    suspend operator fun invoke(transaction: Transaction) {
        repository.deleteTransaction(transaction)
    }
}
