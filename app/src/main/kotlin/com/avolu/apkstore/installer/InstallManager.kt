package com.avolu.apkstore.installer

import android.content.Context
import android.util.Log
import com.avolu.apkstore.data.model.PackageName
import com.avolu.apkstore.database.Database
import com.avolu.apkstore.datastore.Settings
import com.avolu.apkstore.datastore.SettingsRepository
import com.avolu.apkstore.datastore.model.InstallerType
import com.avolu.apkstore.installer.installers.Installer
import com.avolu.apkstore.installer.installers.LegacyInstaller
import com.avolu.apkstore.installer.installers.root.RootInstaller
import com.avolu.apkstore.installer.installers.session.SessionInstaller
import com.avolu.apkstore.installer.installers.shizuku.ShizukuInstaller
import com.avolu.apkstore.installer.model.InstallItem
import com.avolu.apkstore.installer.model.InstallState
import com.avolu.apkstore.service.SyncService
import com.avolu.apkstore.utility.common.Constants
import com.avolu.apkstore.utility.common.cache.Cache
import com.avolu.apkstore.utility.common.extension.addAndCompute
import com.avolu.apkstore.utility.common.extension.filter
import com.avolu.apkstore.utility.common.extension.notificationManager
import com.avolu.apkstore.utility.common.extension.updateAsMutable
import com.avolu.apkstore.utility.notifications.createInstallNotification
import com.avolu.apkstore.utility.notifications.installNotification
import com.avolu.apkstore.utility.notifications.removeInstallNotification
import com.avolu.apkstore.utility.notifications.updatesAvailableNotification
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.channels.consumeEach
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class InstallManager(
    private val context: Context,
    private val settingsRepository: SettingsRepository,
) {

    private val installItems = Channel<InstallItem>()
    private val uninstallItems = Channel<PackageName>()

    val state = MutableStateFlow<Map<PackageName, InstallState>>(emptyMap())

    private val notificationManager by lazy { context.notificationManager }

    suspend operator fun invoke() = coroutineScope {
        installer()
        uninstaller()
    }

    fun close() {
        uninstallItems.close()
        installItems.close()
    }

    suspend infix fun install(installItem: InstallItem) {
        installItems.send(installItem)
    }

    suspend infix fun uninstall(packageName: PackageName) {
        uninstallItems.send(packageName)
    }

    infix fun remove(packageName: PackageName) {
        updateState { remove(packageName) }
    }

    infix fun setFailed(packageName: PackageName) {
        updateState { put(packageName, InstallState.Failed) }
    }

    private fun CoroutineScope.installer() = launch {
        val currentQueue = mutableSetOf<String>()
        installItems.filter { item ->
            currentQueue.addAndCompute(item.packageName.name) { isAdded ->
                if (isAdded) {
                    updateState { put(item.packageName, InstallState.Pending) }
                }
            }
        }.consumeEach { item ->
            if (state.value.containsKey(item.packageName)) {
                updateState { put(item.packageName, InstallState.Installing) }
                notificationManager?.installNotification(
                    packageName = item.packageName.name,
                    notification = context.createInstallNotification(
                        appName = item.packageName.name,
                        state = InstallState.Installing,
                    ),
                )
                val settings = settingsRepository.getInitial()
                val installer = currentInstaller(settings)

                val result = try {
                    withContext(Dispatchers.IO) { installer.install(item) }
                } catch (e: CancellationException) {
                    throw e
                } catch (e: Exception) {
                    Log.e(
                        "InstallManager",
                        "Install failed for ${item.packageName.name}",
                        e,
                    )
                    InstallState.Failed
                }
                if (result == InstallState.Installed && installer !is LegacyInstaller) {
                    if (settings.deleteApkOnInstall) {
                        val apkFile = Cache.getReleaseFile(context, item.installFileName)
                        apkFile.delete()
                    }
                }
                if (result == InstallState.Installed && SyncService.autoUpdating) {
                    val updates = Database.ProductAdapter.getUpdates(settings.ignoreSignature)
                    when {
                        updates.isEmpty() -> {
                            SyncService.autoUpdating = false
                            notificationManager?.cancel(Constants.NOTIFICATION_ID_UPDATES)
                        }
                        updates.map { it.packageName } != SyncService.autoUpdateStartedFor -> {
                            notificationManager?.notify(
                                Constants.NOTIFICATION_ID_UPDATES,
                                updatesAvailableNotification(context, updates),
                            )
                        }
                    }
                }
                notificationManager?.removeInstallNotification(item.packageName.name)
                updateState { put(item.packageName, result) }
                currentQueue.remove(item.packageName.name)
            }
        }
    }

    private fun CoroutineScope.uninstaller() = launch {
        uninstallItems.consumeEach {
            try {
                val settings = settingsRepository.getInitial()
                withContext(Dispatchers.IO) { currentInstaller(settings).uninstall(it) }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(
                    "InstallManager",
                    "Uninstall failed for ${it.name}",
                    e,
                )
            }
        }
    }

    private fun currentInstaller(settings: Settings): Installer =
        when (settings.installerType) {
            InstallerType.LEGACY -> LegacyInstaller(context, settings.legacyInstallerComponent)
            InstallerType.SESSION -> SessionInstaller(context)
            InstallerType.SHIZUKU -> ShizukuInstaller(context)
            InstallerType.ROOT -> RootInstaller(context)
        }

    private inline fun updateState(block: MutableMap<PackageName, InstallState>.() -> Unit) {
        state.update { it.updateAsMutable(block) }
    }
}
