package com.avolu.apkstore.di

import android.content.Context
import com.avolu.apkstore.sync.LocalSyncable
import com.avolu.apkstore.sync.Syncable
import com.avolu.apkstore.sync.v2.model.IndexV2
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object SyncableModule {

    @Singleton
    @Provides
    fun provideSyncable(
        @ApplicationContext context: Context,
    ): Syncable<IndexV2> = LocalSyncable(context)
}
