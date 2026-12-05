package com.avolu.apkstore.installer.installers.root

import android.content.Context
import com.avolu.apkstore.data.model.PackageName
import com.avolu.apkstore.installer.installers.Installer
import com.avolu.apkstore.installer.installers.uninstallPackage
import com.avolu.apkstore.installer.model.InstallItem
import com.avolu.apkstore.installer.model.InstallState
import com.avolu.apkstore.utility.common.SdkCheck
import com.avolu.apkstore.utility.common.cache.Cache
import com.topjohnwu.superuser.Shell

class RootInstaller(private val context: Context) : Installer {

    override suspend fun install(
        installItem: InstallItem,
    ): InstallState {
        val releaseFile = Cache.getReleaseFile(context, installItem.installFileName)
        val installCommand = INSTALL_COMMAND.format(
            releaseFile.absolutePath,
            currentUser(),
            context.packageName,
            releaseFile.length(),
        )
        val result = Shell.cmd(installCommand).exec()
        return if (result.isSuccess) InstallState.Installed else InstallState.Failed
    }

    override suspend fun uninstall(packageName: PackageName) =
        context.uninstallPackage(packageName)
}

private const val INSTALL_COMMAND = "cat %s | pm install --user %s -i %s -t -r -S %s"

private fun currentUser() = if (SdkCheck.isOreo) {
    Shell.cmd("am get-current-user")
        .exec()
        .out[0]
} else {
    Shell.cmd("dumpsys activity | grep -E \"mUserLru\"")
        .exec()
        .out[0]
        .trim()
        .removePrefix("mUserLru: [")
        .removeSuffix("]")
}
