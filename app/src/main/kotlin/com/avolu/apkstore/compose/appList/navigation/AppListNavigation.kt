package com.avolu.apkstore.compose.appList.navigation

import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import androidx.navigation.navOptions
import com.avolu.apkstore.compose.appList.AppListScreen
import com.avolu.apkstore.compose.appList.AppListViewModel
import kotlinx.serialization.Serializable

@Serializable
object AppList

fun NavController.navigateToAppList() {
    navigate(
        AppList,
        navOptions {
            launchSingleTop = true
            restoreState = true
        },
    )
}

fun NavGraphBuilder.appList(
    onAppClick: (String) -> Unit = { },
    onNavigateToRepos: () -> Unit,
    onNavigateToSettings: () -> Unit,
    onNavigateToUpdates: () -> Unit = { },
) {
    composable<AppList> {
        val viewModel: AppListViewModel = hiltViewModel()
        AppListScreen(
            onAppClick = onAppClick,
            viewModel = viewModel,
            onNavigateToRepos = onNavigateToRepos,
            onNavigateToSettings = onNavigateToSettings,
            onNavigateToUpdates = onNavigateToUpdates,
        )
    }
}
