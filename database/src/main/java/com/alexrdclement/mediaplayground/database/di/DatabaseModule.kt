package com.alexrdclement.mediaplayground.database.di

import android.app.Application
import androidx.room.Room
import com.alexrdclement.mediaplayground.database.MediaPlaygroundDatabase
import com.alexrdclement.mediaplayground.database.transaction.DatabaseTransactionRunner
import com.alexrdclement.mediaplayground.database.transaction.DatabaseTransactionRunnerImpl
import com.alexrdclement.mediaplayground.database.transaction.DatabaseTransactionScope
import com.alexrdclement.mediaplayground.database.transaction.DatabaseTransactionScopeImpl
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.BindingContainer
import dev.zacsweers.metro.Binds
import dev.zacsweers.metro.Provides
import dev.zacsweers.metro.SingleIn

@BindingContainer
interface DatabaseModule {
    @Binds
    val DatabaseTransactionScopeImpl.bind: DatabaseTransactionScope

    companion object {
        @Provides
        @SingleIn(AppScope::class)
        fun provideMediaPlaygroundDatabase(application: Application): MediaPlaygroundDatabase = Room.databaseBuilder(
            context = application,
            klass = MediaPlaygroundDatabase::class.java,
            name = "mediaplayground-database",
        ).fallbackToDestructiveMigration(dropAllTables = true).build()

        @Provides
        fun provideDatabaseTransactionRunner(
            database: MediaPlaygroundDatabase,
            scope: DatabaseTransactionScope,
        ): DatabaseTransactionRunner = DatabaseTransactionRunnerImpl(database = database, scope = scope)
    }
}
