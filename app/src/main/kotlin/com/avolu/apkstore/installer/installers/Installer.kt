package com.avolu.apkstore.installer.installers

import com.avolu.apkstore.data.model.PackageName
import com.avolu.apkstore.installer.model.InstallItem
import com.avolu.apkstore.installer.model.InstallState

interface Installer {

    suspend fun install(installItem: InstallItem): InstallState

    suspend fun uninstall(packageName: PackageName)
}
