package com.avolu.apkstore.installer.model

import com.avolu.apkstore.data.model.PackageName

class InstallItem(
    val packageName: PackageName,
    val installFileName: String,
    val unarchiveId: Int? = null,
)
