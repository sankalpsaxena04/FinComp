package com.sandev.fincomp.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import com.sandev.fincomp.data.local.dao.TransactionDao
import com.sandev.fincomp.data.local.entity.TransactionEntity

@Database(
    entities = [TransactionEntity::class],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract val transactionDao: TransactionDao

    companion object {
        const val DATABASE_NAME = "fincomp_db"
    }
}
