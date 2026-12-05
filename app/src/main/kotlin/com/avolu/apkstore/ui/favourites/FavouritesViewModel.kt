package com.avolu.apkstore.ui.favourites

import androidx.lifecycle.ViewModel
import com.avolu.apkstore.database.Database
import com.avolu.apkstore.datastore.SettingsRepository
import com.avolu.apkstore.datastore.get
import com.avolu.apkstore.model.ProductItem
import com.avolu.apkstore.utility.common.extension.asStateFlow
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import javax.inject.Inject

@HiltViewModel
class FavouritesViewModel @Inject constructor(
    settingsRepository: SettingsRepository,
) : ViewModel() {

    val favouriteApps: StateFlow<List<ProductItem>> =
        settingsRepository
            .get { favouriteApps }
            .map { favourites ->
                favourites.mapNotNull { app ->
                    val products = Database.ProductAdapter.get(app, null)
                    val product = products.firstOrNull() ?: return@mapNotNull null
                    val installed = Database.InstalledAdapter.get(app, null)

                    product.item().apply {
                        this.installedVersion = installed?.version.orEmpty()
                        this.canUpdate = product.canUpdate(installed)
                    }
                }
            }.asStateFlow(emptyList())
}
