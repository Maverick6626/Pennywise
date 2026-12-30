package com.example.pennywise.data.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import com.example.pennywise.data.entity.Account
import com.example.pennywise.data.entity.Category
import com.example.pennywise.data.entity.Transaction as MoneyTransaction
import com.example.pennywise.data.entity.TransactionWithDetails
import com.example.pennywise.data.entity.CategoryWithTotal
import kotlinx.coroutines.flow.Flow

@Dao
interface AppDatabaseDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCategory(category: Category): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAccount(account: Account): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTransaction(transaction: MoneyTransaction): Long

    @Query("SELECT * FROM categories")
    fun getAllCategories(): Flow<List<Category>>

    @Query("SELECT * FROM accounts")
    fun getAllAccounts(): Flow<List<Account>>

    @Transaction
    @Query("SELECT * FROM transactions ORDER BY timestamp DESC")
    fun getAllTransactions(): Flow<List<TransactionWithDetails>>

    @Query("""
        SELECT categoryId, c.name as categoryName, c.color as categoryColor, SUM(amount) as totalAmount
        FROM transactions t
        INNER JOIN categories c ON t.categoryId = c.id
        WHERE timestamp >= :startOfMonth AND timestamp <= :endOfMonth AND type = 'EXPENSE'
        GROUP BY categoryId
        ORDER BY totalAmount DESC
    """)
    fun getCategoryTotalsForMonth(startOfMonth: Long, endOfMonth: Long): Flow<List<CategoryWithTotal>>

    @Query("""
        SELECT categoryId, c.name as categoryName, c.color as categoryColor, SUM(amount) as totalAmount
        FROM transactions t
        INNER JOIN categories c ON t.categoryId = c.id
        WHERE timestamp >= :startOfMonth AND timestamp <= :endOfMonth AND type = 'EXPENSE'
        GROUP BY categoryId
        ORDER BY totalAmount DESC
    """)
    suspend fun getCategoryTotalsForMonthSync(startOfMonth: Long, endOfMonth: Long): List<CategoryWithTotal>

    @Query("SELECT SUM(amount) FROM transactions WHERE type = 'EXPENSE' AND timestamp >= :startOfMonth AND timestamp <= :endOfMonth")
    fun getTotalSpentForMonth(startOfMonth: Long, endOfMonth: Long): Flow<Double?>
    
    @Query("SELECT SUM(amount) FROM transactions WHERE type = 'EXPENSE' AND timestamp >= :startOfMonth AND timestamp <= :endOfMonth")
    suspend fun getTotalSpentForMonthSync(startOfMonth: Long, endOfMonth: Long): Double?
    
    @Query("""
        SELECT SUM(
            CASE 
                WHEN type = 'INCOME' THEN amount 
                WHEN type = 'EXPENSE' THEN -amount 
                ELSE 0 
            END
        ) FROM transactions WHERE accountId = :accountId
    """)
    fun getAccountTransactionBalance(accountId: Long): Flow<Double?>
}
