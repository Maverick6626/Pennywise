package com.example.pennywise.data

import android.content.Context
import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import com.example.pennywise.data.entity.Account
import com.example.pennywise.data.entity.AccountType
import com.example.pennywise.data.entity.Category
import com.example.pennywise.data.entity.Transaction
import com.example.pennywise.data.dao.AppDatabaseDao
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

@Database(entities = [Category::class, Transaction::class, Account::class], version = 2, exportSchema = false)
abstract class AppDatabase : RoomDatabase() {
    abstract fun appDatabaseDao(): AppDatabaseDao

    companion object {
        fun getCallback(context: Context): Callback {
            return object : Callback() {
                override fun onCreate(db: SupportSQLiteDatabase) {
                    super.onCreate(db)
                    // Auto-populate Misc category and Cash account on first run
                    CoroutineScope(Dispatchers.IO).launch {
                        val database = AppDatabaseProvider.getDatabase(context)
                        val dao = database.appDatabaseDao()
                        dao.insertCategory(Category(name = "Misc", color = 0xFF9E9E9E.toInt()))
                        dao.insertAccount(Account(name = "Cash", startingBalance = 0.0, color = 0xFF4CAF50.toInt(), type = AccountType.CASH))
                    }
                }
            }
        }
    }
}

// Helper to provide the database instance to the callback without circular dependency issues in Hilt
object AppDatabaseProvider {
    @Volatile
    private var INSTANCE: AppDatabase? = null

    fun setDatabase(database: AppDatabase) {
        INSTANCE = database
    }

    fun getDatabase(context: Context): AppDatabase {
        return INSTANCE ?: throw IllegalStateException("Database not initialized")
    }
}
