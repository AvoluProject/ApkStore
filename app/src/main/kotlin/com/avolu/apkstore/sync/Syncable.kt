package com.avolu.apkstore.sync

import com.avolu.apkstore.data.model.Repo

interface Syncable<T> {
    suspend fun sync(repo: Repo, block: (SyncState) -> Unit)
}
