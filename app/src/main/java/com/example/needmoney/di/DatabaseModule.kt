package com.example.needmoney.di

import android.content.Context
import androidx.room.Room
import com.example.needmoney.data.AppDatabase
import com.example.needmoney.data.AppDatabaseProvider
import com.example.needmoney.data.dao.AppDatabaseDao
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    @Provides
    @Singleton
    fun provideAppDatabase(@ApplicationContext context: Context): AppDatabase {
        val database = Room.databaseBuilder(
            context,
            AppDatabase::class.java,
            "needmoney_db"
        )
        .fallbackToDestructiveMigration()
        .addCallback(AppDatabase.getCallback(context))
        .build()
        
        AppDatabaseProvider.setDatabase(database)
        
        return database
    }

    @Provides
    fun provideAppDatabaseDao(appDatabase: AppDatabase): AppDatabaseDao {
        return appDatabase.appDatabaseDao()
    }
}