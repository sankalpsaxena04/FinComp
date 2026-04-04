package com.sandev.fincomp.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import com.sandev.fincomp.data.local.dao.TransactionDao
import com.sandev.fincomp.data.local.entity.TransactionEntity
import com.sandev.fincomp.domain.model.TransactionType
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.ZoneOffset

@Database(
    entities = [TransactionEntity::class],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract val transactionDao: TransactionDao

    companion object {
        const val DATABASE_NAME = "fincomp_db"

        fun getCallback(): Callback {
            return object : Callback() {
                override fun onCreate(db: SupportSQLiteDatabase) {
                    super.onCreate(db)
                    val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
                    scope.launch {
                        val now = LocalDate.now().atStartOfDay().toInstant(ZoneOffset.UTC).toEpochMilli()
                        val yesterday = LocalDate.now().minusDays(1).atStartOfDay().toInstant(ZoneOffset.UTC).toEpochMilli()
                        val twoDaysAgo = LocalDate.now().minusDays(2).atStartOfDay().toInstant(ZoneOffset.UTC).toEpochMilli()

                        db.execSQL("INSERT INTO transactions (amount, type, category, date, note) VALUES (5000.0, 'INCOME', 'Salary', $now, 'Monthly salary')")
                        db.execSQL("INSERT INTO transactions (amount, type, category, date, note) VALUES (1200.0, 'EXPENSE', 'Groceries', $now, 'Weekly groceries')")
                        db.execSQL("INSERT INTO transactions (amount, type, category, date, note) VALUES (450.0, 'EXPENSE', 'Transport', $yesterday, 'Uber')")
                        db.execSQL("INSERT INTO transactions (amount, type, category, date, note) VALUES (2000.0, 'EXPENSE', 'Rent', $twoDaysAgo, 'Room rent')")
                        db.execSQL("INSERT INTO transactions (amount, type, category, date, note) VALUES (150.0, 'EXPENSE', 'Coffee', $twoDaysAgo, 'Starbucks')")
                    }
                }
            }
        }
    }
}
