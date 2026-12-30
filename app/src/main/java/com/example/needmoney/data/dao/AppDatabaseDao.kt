package com.example.needmoney.data.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import com.example.needmoney.data.entity.Category
import com.example.needmoney.data.entity.Transaction as MoneyTransaction
import com.example.needmoney.data.entity.TransactionWithCategory
import com.example.needmoney.data.entity.CategoryWithTotal
import kotlinx.coroutines.flow.Flow

@Dao
interface AppDatabaseDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCategory(category: Category): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTransaction(transaction: MoneyTransaction): Long

    @Query("SELECT * FROM categories")
    fun getAllCategories(): Flow<List<Category>>

    @Transaction
    @Query("SELECT * FROM transactions ORDER BY timestamp DESC")
    fun getAllTransactions(): Flow<List<TransactionWithCategory>>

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
}
