package com.example.budilnikapp.di

import android.content.Context
import androidx.room.Room
import com.example.budilnikapp.data.AlarmDao
import com.example.budilnikapp.data.AlarmDatabase
import com.example.budilnikapp.data.AlarmRepository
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
    fun provideDatabase(@ApplicationContext context: Context): AlarmDatabase =
        Room.databaseBuilder(
            context,
            AlarmDatabase::class.java,
            "alarm_db"
        ).build()


    @Provides
    fun provideDao(db: AlarmDatabase): AlarmDao = db.alarmDao()

    @Provides
    @Singleton
    fun provideRepository(dao: AlarmDao): AlarmRepository = AlarmRepository(dao)
}
