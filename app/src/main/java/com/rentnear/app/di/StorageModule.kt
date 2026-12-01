package com.rentnear.app.di

import android.content.Context
import androidx.room.Room
import com.rentnear.app.data.local.RentNearDatabase
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object StorageModule {
    @Provides
    @Singleton
    fun database(@ApplicationContext context: Context): RentNearDatabase =
        Room.databaseBuilder(context, RentNearDatabase::class.java, "rentnear.db").build()

    @Provides
    fun accounts(database: RentNearDatabase) = database.accountDao()
}
