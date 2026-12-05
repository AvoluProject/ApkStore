package com.avolu.apkstore.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import androidx.sqlite.db.SupportSQLiteDatabase
import com.avolu.apkstore.data.local.converters.Converters
import com.avolu.apkstore.data.local.converters.PermissionConverter
import com.avolu.apkstore.data.local.dao.AppDao
import com.avolu.apkstore.data.local.dao.AuthDao
import com.avolu.apkstore.data.local.dao.IndexDao
import com.avolu.apkstore.data.local.dao.InstalledDao
import com.avolu.apkstore.data.local.dao.RepoDao
import com.avolu.apkstore.data.local.model.AntiFeatureAppRelation
import com.avolu.apkstore.data.local.model.AntiFeatureEntity
import com.avolu.apkstore.data.local.model.AntiFeatureRepoRelation
import com.avolu.apkstore.data.local.model.AppEntity
import com.avolu.apkstore.data.local.model.AuthenticationEntity
import com.avolu.apkstore.data.local.model.AuthorEntity
import com.avolu.apkstore.data.local.model.CategoryAppRelation
import com.avolu.apkstore.data.local.model.CategoryEntity
import com.avolu.apkstore.data.local.model.CategoryRepoRelation
import com.avolu.apkstore.data.local.model.DonateEntity
import com.avolu.apkstore.data.local.model.GraphicEntity
import com.avolu.apkstore.data.local.model.InstalledEntity
import com.avolu.apkstore.data.local.model.LinksEntity
import com.avolu.apkstore.data.local.model.LocalizedAppDescriptionEntity
import com.avolu.apkstore.data.local.model.LocalizedAppIconEntity
import com.avolu.apkstore.data.local.model.LocalizedAppNameEntity
import com.avolu.apkstore.data.local.model.LocalizedAppSummaryEntity
import com.avolu.apkstore.data.local.model.LocalizedRepoDescriptionEntity
import com.avolu.apkstore.data.local.model.LocalizedRepoIconEntity
import com.avolu.apkstore.data.local.model.LocalizedRepoNameEntity
import com.avolu.apkstore.data.local.model.MirrorEntity
import com.avolu.apkstore.data.local.model.RepoEntity
import com.avolu.apkstore.data.local.model.ScreenshotEntity
import com.avolu.apkstore.data.local.model.VersionEntity

@Database(
    version = 3,
    exportSchema = true,
    entities = [
        AntiFeatureEntity::class,
        AntiFeatureAppRelation::class,
        AntiFeatureRepoRelation::class,
        AuthenticationEntity::class,
        AuthorEntity::class,
        AppEntity::class,
        CategoryEntity::class,
        CategoryAppRelation::class,
        CategoryRepoRelation::class,
        DonateEntity::class,
        GraphicEntity::class,
        InstalledEntity::class,
        LinksEntity::class,
        MirrorEntity::class,
        RepoEntity::class,
        ScreenshotEntity::class,
        VersionEntity::class,
        // Localized Data
        LocalizedAppNameEntity::class,
        LocalizedAppSummaryEntity::class,
        LocalizedAppDescriptionEntity::class,
        LocalizedAppIconEntity::class,
        LocalizedRepoNameEntity::class,
        LocalizedRepoDescriptionEntity::class,
        LocalizedRepoIconEntity::class,
    ],
)
@TypeConverters(
    PermissionConverter::class,
    Converters::class,
)
abstract class ApkStoreDatabase : RoomDatabase() {
    abstract fun appDao(): AppDao
    abstract fun repoDao(): RepoDao
    abstract fun authDao(): AuthDao
    abstract fun indexDao(): IndexDao
    abstract fun installedDao(): InstalledDao
}

fun apkstoreDatabase(context: Context): ApkStoreDatabase = Room
    .databaseBuilder(
        context = context,
        klass = ApkStoreDatabase::class.java,
        name = "apkstore_room",
    )
    .fallbackToDestructiveMigration(true)
    .addCallback(
        object : RoomDatabase.Callback() {
            override fun onOpen(db: SupportSQLiteDatabase) {
                super.onOpen(db)
                db.query("PRAGMA synchronous = OFF")
                db.query("PRAGMA journal_mode = WAL")
            }
        },
    )
    .build()
