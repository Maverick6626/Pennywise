package com.example.needmoney.data.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "accounts")
data class Account(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val name: String,
    val startingBalance: Double,
    val color: Int,
    val type: AccountType
)

enum class AccountType {
    BANK, CASH
}