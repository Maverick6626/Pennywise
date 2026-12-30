package com.example.pennywise.di

import android.content.Context
import androidx.room.Room
import com.example.pennywise.data.AppDatabase
import com.example.pennywise.data.AppDatabaseProvider
import com.example.pennywise.data.dao.AppDatabaseDao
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
            "pennywise_db"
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