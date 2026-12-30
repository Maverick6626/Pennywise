package com.example.needmoney.ui.transaction

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.needmoney.data.entity.Category
import com.example.needmoney.data.entity.Account
import com.example.needmoney.data.entity.Transaction
import com.example.needmoney.data.entity.TransactionType
import com.example.needmoney.data.repository.TransactionRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class AddTransactionViewModel @Inject constructor(
    private val repository: TransactionRepository
) : ViewModel() {
    val categories = repository.getAllCategories()
    val accounts = repository.getAllAccounts()

    fun addTransaction(amount: Double, note: String, categoryId: Long, accountId: Long, type: TransactionType) {
        viewModelScope.launch {
            repository.insertTransaction(
                Transaction(
                    amount = amount,
                    timestamp = System.currentTimeMillis(),
                    note = note,
                    categoryId = categoryId,
                    accountId = accountId,
                    type = type
                )
            )
        }
    }
}