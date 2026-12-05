package com.avolu.apkstore.data

import com.avolu.apkstore.data.local.model.DownloadStats
import com.avolu.apkstore.data.local.model.RBLog
import com.avolu.apkstore.database.Database
import com.avolu.apkstore.datastore.SettingsRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withContext
import java.util.*

class PrivacyRepository(
    private val settingsRepo: SettingsRepository,
) {
    private val cc = Dispatchers.IO

    fun getRBLogs(packageName: String): Flow<List<RBLog>> =
        Database.RBLogAdapter.getStream(packageName)

    fun getLatestDownloadStats(packageName: String): Flow<Long> =
        Database.DownloadStatsAdapter.totalStream(packageName)

    suspend fun upsertRBLogs(lastModified: Date, logs: List<RBLog>) {
        settingsRepo.setRbLogLastModified(lastModified)
        withContext(cc) { Database.RBLogAdapter.upsert(logs) }
    }

    suspend fun save(downloadStats: List<DownloadStats>) {
        withContext(cc) { Database.DownloadStatsAdapter.insert(downloadStats) }
    }

    suspend fun clearDownloadStats() {
        withContext(cc) { Database.DownloadStatsAdapter.deleteAll() }
        settingsRepo.clearDownloadStatsLastModified()
    }

    suspend fun clearRbLogs() {
        withContext(cc) { Database.RBLogAdapter.deleteAll() }
        settingsRepo.clearRbLogLastModified()
    }
}
