package com.indpro.calendarapp.di

import android.content.Context
import androidx.room.Room
import com.indpro.calendarapp.data.local.BackgroundPreferences
import com.indpro.calendarapp.data.local.CalendarDatabase
import com.indpro.calendarapp.data.local.EventDao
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
    fun provideCalendarDatabase(@ApplicationContext context: Context): CalendarDatabase {
        return Room.databaseBuilder(
            context,
            CalendarDatabase::class.java,
            "calendar_database"
        )
            .fallbackToDestructiveMigration()
            .build()
    }

    @Provides
    @Singleton
    fun provideEventDao(database: CalendarDatabase): EventDao = database.eventDao()

    @Provides
    @Singleton
    fun provideBackgroundPreferences(@ApplicationContext context: Context): BackgroundPreferences {
        return BackgroundPreferences(context)
    }
}
