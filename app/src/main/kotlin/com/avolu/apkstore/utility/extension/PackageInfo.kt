package com.avolu.apkstore.utility.extension

import android.content.pm.PackageInfo
import com.avolu.apkstore.model.InstalledItem
import com.avolu.apkstore.utility.common.extension.calculateHash
import com.avolu.apkstore.utility.common.extension.singleSignature
import com.avolu.apkstore.utility.common.extension.versionCodeCompat

fun PackageInfo.toInstalledItem(): InstalledItem {
    val signatureString = singleSignature?.calculateHash().orEmpty()
    return InstalledItem(
        packageName,
        versionName.orEmpty(),
        versionCodeCompat,
        signatureString,
    )
}
