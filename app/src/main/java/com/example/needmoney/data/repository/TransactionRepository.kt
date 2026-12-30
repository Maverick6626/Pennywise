package com.example.needmoney.data.repository

import com.example.needmoney.data.dao.AppDatabaseDao
import com.example.needmoney.data.entity.Account
import com.example.needmoney.data.entity.Category
import com.example.needmoney.data.entity.Transaction
import com.example.needmoney.data.entity.TransactionWithDetails
import com.example.needmoney.data.entity.CategoryWithTotal
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class TransactionRepository @Inject constructor(
    private val dao: AppDatabaseDao
) {
    suspend fun insertCategory(category: Category) = dao.insertCategory(category)
    
    suspend fun insertAccount(account: Account) = dao.insertAccount(account)

    suspend fun insertTransaction(transaction: Transaction) = dao.insertTransaction(transaction)

    fun getAllCategories(): Flow<List<Category>> = dao.getAllCategories()
    
    fun getAllAccounts(): Flow<List<Account>> = dao.getAllAccounts()

    fun getAllTransactions(): Flow<List<TransactionWithDetails>> = dao.getAllTransactions()

    fun getCategoryTotalsForMonth(startOfMonth: Long, endOfMonth: Long): Flow<List<CategoryWithTotal>> = 
        dao.getCategoryTotalsForMonth(startOfMonth, endOfMonth)

    fun getTotalSpentForMonth(startOfMonth: Long, endOfMonth: Long): Flow<Double?> = 
        dao.getTotalSpentForMonth(startOfMonth, endOfMonth)
        
    fun getAccountTransactionBalance(accountId: Long): Flow<Double?> =
        dao.getAccountTransactionBalance(accountId)
}