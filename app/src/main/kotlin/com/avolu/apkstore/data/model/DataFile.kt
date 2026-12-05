package com.avolu.apkstore.data.model

import com.avolu.apkstore.network.DataSize

interface DataFile {
    val name: String
    val hash: String
    val size: DataSize
}
