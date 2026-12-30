package com.example.pennywise.ui.accounts

import androidx.compose.ui.graphics.toArgb
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.pennywise.data.entity.Account
import com.example.pennywise.data.entity.AccountType
import com.example.pennywise.data.repository.TransactionRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class AccountViewModel @Inject constructor(
    private val repository: TransactionRepository
) : ViewModel() {
    val accounts = repository.getAllAccounts()

    fun addAccount(name: String, startingBalance: Double, color: androidx.compose.ui.graphics.Color, type: AccountType) {
        viewModelScope.launch {
            repository.insertAccount(Account(name = name, startingBalance = startingBalance, color = color.toArgb(), type = type))
        }
    }

    fun getAccountBalance(accountId: Long): Flow<Double?> {
        return repository.getAccountTransactionBalance(accountId)
    }
}