package com.example.needmoney.data

import androidx.room.Database
import androidx.room.RoomDatabase
import com.example.needmoney.data.entity.Category
import com.example.needmoney.data.entity.Transaction
import com.example.needmoney.data.dao.AppDatabaseDao

@Database(entities = [Category::class, Transaction::class], version = 1, exportSchema = false)
abstract class AppDatabase : RoomDatabase() {
    abstract fun appDatabaseDao(): AppDatabaseDao
}
