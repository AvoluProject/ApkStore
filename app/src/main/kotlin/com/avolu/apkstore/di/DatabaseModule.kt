package com.avolu.apkstore.di

import android.content.Context
import com.avolu.apkstore.data.PrivacyRepository
import com.avolu.apkstore.data.local.ApkStoreDatabase
import com.avolu.apkstore.data.local.dao.AppDao
import com.avolu.apkstore.data.local.dao.AuthDao
import com.avolu.apkstore.data.local.dao.IndexDao
import com.avolu.apkstore.data.local.dao.InstalledDao
import com.avolu.apkstore.data.local.dao.RepoDao
import com.avolu.apkstore.data.local.apkstoreDatabase
import com.avolu.apkstore.datastore.SettingsRepository
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    @Singleton
    @Provides
    fun provideDatabase(
        @ApplicationContext
        context: Context,
    ): ApkStoreDatabase = apkstoreDatabase(context)

    @Singleton
    @Provides
    fun provideAppDao(
        db: ApkStoreDatabase,
    ): AppDao = db.appDao()

    @Singleton
    @Provides
    fun provideRepoDao(
        db: ApkStoreDatabase,
    ): RepoDao = db.repoDao()

    @Singleton
    @Provides
    fun provideAuthDao(
        db: ApkStoreDatabase,
    ): AuthDao = db.authDao()

    @Singleton
    @Provides
    fun provideInstallDao(
        db: ApkStoreDatabase,
    ): InstalledDao = db.installedDao()

    @Singleton
    @Provides
    fun provideIndexDao(
        db: ApkStoreDatabase,
    ): IndexDao = db.indexDao()

    @Singleton
    @Provides
    fun providePrivacyRepository(
        settingsRepository: SettingsRepository,
    ): PrivacyRepository = PrivacyRepository(
        settingsRepo = settingsRepository,
    )
}
