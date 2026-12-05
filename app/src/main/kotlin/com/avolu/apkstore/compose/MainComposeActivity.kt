package com.avolu.apkstore.compose

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.ui.Modifier
import androidx.lifecycle.lifecycleScope
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.rememberNavController
import com.avolu.apkstore.MainActivity
import com.avolu.apkstore.compose.appDetail.navigation.appDetail
import com.avolu.apkstore.compose.appDetail.navigation.navigateToAppDetail
import com.avolu.apkstore.compose.appList.navigation.AppList
import com.avolu.apkstore.compose.appList.navigation.appList
import com.avolu.apkstore.compose.repoDetail.navigation.navigateToRepoDetail
import com.avolu.apkstore.compose.repoDetail.navigation.repoDetail
import com.avolu.apkstore.compose.repoEdit.navigation.navigateToRepoEdit
import com.avolu.apkstore.compose.repoEdit.navigation.repoEdit
import com.avolu.apkstore.compose.repoList.navigation.navigateToRepoList
import com.avolu.apkstore.compose.repoList.navigation.repoList
import com.avolu.apkstore.compose.settings.navigation.navigateToSettings
import com.avolu.apkstore.compose.settings.navigation.settings
import com.avolu.apkstore.compose.theme.ApkStoreTheme
import com.avolu.apkstore.data.RepoRepository
import com.avolu.apkstore.model.Repository
import com.avolu.apkstore.utility.common.requestNotificationPermission
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import javax.inject.Inject

@AndroidEntryPoint
class MainComposeActivity : ComponentActivity() {

    @Inject
    lateinit var repository: RepoRepository

    private val notificationPermission =
        registerForActivityResult(ActivityResultContracts.RequestPermission()) { }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        lifecycleScope.launch {
            if (repository.repos.first().isEmpty()) {
                Repository.defaultRepositories.forEach {
                    repository.insertRepo(
                        it.address,
                        it.fingerprint,
                        null,
                        null,
                        it.name,
                        it.description,
                    )
                }
            }
        }

        enableEdgeToEdge()
        requestNotificationPermission(request = notificationPermission::launch)

        setContent {
            ApkStoreTheme {
                val navController = rememberNavController()
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    NavHost(
                        modifier = Modifier.padding(innerPadding),
                        navController = navController,
                        startDestination = AppList,
                    ) {
                        appList(
                            onAppClick = { packageName ->
                                navController.navigateToAppDetail(packageName)
                            },
                            onNavigateToRepos = { navController.navigateToRepoList() },
                            onNavigateToSettings = { navController.navigateToSettings() },
                            onNavigateToUpdates = {
                                startActivity(
                                    Intent(this@MainComposeActivity, MainActivity::class.java)
                                        .setAction(MainActivity.ACTION_UPDATES),
                                )
                            },
                        )

                        repoList(
                            onRepoClick = { repoId -> navController.navigateToRepoDetail(repoId) },
                            onBackClick = { navController.popBackStack() },
                        )

                        appDetail(onBackClick = { navController.popBackStack() })

                        repoDetail(
                            onBackClick = { navController.popBackStack() },
                            onEditClick = { repoId ->
                                navController.navigateToRepoEdit(repoId)
                            },
                        )

                        repoEdit(onBackClick = { navController.popBackStack() })
                        settings(onBackClick = { navController.popBackStack() })
                    }
                }
            }
        }
    }
}
