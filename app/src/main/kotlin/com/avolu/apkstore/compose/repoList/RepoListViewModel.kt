package com.avolu.apkstore.compose.repoList

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.avolu.apkstore.data.RepoRepository
import com.avolu.apkstore.data.model.Repo
import com.avolu.apkstore.utility.common.extension.asStateFlow
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class RepoListViewModel @Inject constructor(
    private val repository: RepoRepository,
) : ViewModel() {

    val stream = repository.repos
        .asStateFlow(emptyList())

    fun toggleRepo(repo: Repo) {
        viewModelScope.launch {
            repository.enableRepository(repo, !repo.enabled)
        }
    }

    fun deleteRepo(repoId: Int) {
        viewModelScope.launch {
            repository.deleteRepo(repoId)
        }
    }
}
