package com.avolu.apkstore.compose.appDetail

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.avolu.apkstore.data.AppRepository
import com.avolu.apkstore.data.RepoRepository
import com.avolu.apkstore.data.model.App
import com.avolu.apkstore.data.model.Package
import com.avolu.apkstore.data.model.PackageName
import com.avolu.apkstore.data.model.Repo
import com.avolu.apkstore.datastore.CustomButtonRepository
import com.avolu.apkstore.datastore.SettingsRepository
import com.avolu.apkstore.datastore.get
import com.avolu.apkstore.datastore.model.CustomButton
import com.avolu.apkstore.utility.common.extension.asStateFlow
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class AppDetailViewModel @Inject constructor(
    private val appRepository: AppRepository,
    private val repoRepository: RepoRepository,
    private val customButtonRepository: CustomButtonRepository,
    settingsRepository: SettingsRepository,
    savedStateHandle: SavedStateHandle,
) : ViewModel() {

    val packageName: String = requireNotNull(savedStateHandle["packageName"]) {
        "Required argument 'packageName' was not found in SavedStateHandle"
    }

    val customButtons: StateFlow<List<CustomButton>> = customButtonRepository.buttons
        .asStateFlow(emptyList())

    val isFavourite: StateFlow<Boolean> = settingsRepository
        .get { favouriteApps }
        .map { packageName in it }
        .asStateFlow(false)

    fun toggleFavourite() {
        viewModelScope.launch {
            appRepository.addToFavourite(PackageName(packageName))
        }
    }

    val state: StateFlow<AppDetailState> = appRepository
        .getApp(PackageName(packageName))
        .map { apps ->
            when {
                apps.isEmpty() -> AppDetailState.Error("No app found for " + packageName)
                else -> AppDetailState.Success(
                    app = apps.first(),
                    packages = apps.flatMap {
                        val repo = repoRepository.getRepo(it.repoId.toInt())
                        if (repo != null && it.packages != null) {
                            it.packages.map { pkg -> pkg to repo }
                        } else {
                            emptyList()
                        }
                    }.sortedByDescending { (pkg, _) -> pkg.manifest.versionCode },
                )
            }
        }
        .onStart { emit(AppDetailState.Loading) }
        .asStateFlow(AppDetailState.Loading)
}

sealed interface AppDetailState {
    object Loading : AppDetailState
    data class Error(val message: String) : AppDetailState
    data class Success(
        val app: App,
        val packages: List<Pair<Package, Repo>>,
    ) : AppDetailState
}
