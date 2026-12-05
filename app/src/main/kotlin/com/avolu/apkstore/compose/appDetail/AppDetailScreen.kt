package com.avolu.apkstore.compose.appDetail

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil3.compose.AsyncImage
import com.avolu.apkstore.MainActivity
import com.avolu.apkstore.R
import com.avolu.apkstore.compose.appDetail.components.CustomButtonsRow
import com.avolu.apkstore.compose.appDetail.components.PackageItem
import com.avolu.apkstore.compose.components.BackButton
import com.avolu.apkstore.data.model.App
import com.avolu.apkstore.data.model.FilePath
import com.avolu.apkstore.data.model.Package
import com.avolu.apkstore.data.model.Repo
import com.avolu.apkstore.datastore.model.CustomButton
import com.avolu.apkstore.utility.text.toAnnotatedString

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AppDetailScreen(
    onBackClick: () -> Unit,
    viewModel: AppDetailViewModel,
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val customButtons by viewModel.customButtons.collectAsStateWithLifecycle()
    val isFavourite by viewModel.isFavourite.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val uriHandler = LocalUriHandler.current

    fun openNativeAppActions() {
        val intent = Intent(context, MainActivity::class.java).apply {
            action = Intent.ACTION_VIEW
            data = Uri.parse("package:" + viewModel.packageName)
        }
        context.startActivity(intent)
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                title = { Text("App details", fontWeight = FontWeight.SemiBold) },
                navigationIcon = { BackButton(onBackClick) },
                actions = {
                    IconButton(onClick = viewModel::toggleFavourite) {
                        Icon(
                            painter = painterResource(
                                if (isFavourite) R.drawable.ic_favourite_checked else R.drawable.ic_favourite,
                            ),
                            contentDescription = "Add to wishlist",
                        )
                    }
                },
            )
        },
        bottomBar = {
            Surface(shadowElevation = 8.dp, color = MaterialTheme.colorScheme.surface) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 18.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Column(Modifier.weight(1f)) {
                        Text("ApkStore", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
                        Text("Open-source distribution", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    Button(
                        onClick = ::openNativeAppActions,
                        shape = CircleShape,
                        contentPadding = PaddingValues(horizontal = 30.dp, vertical = 12.dp),
                    ) {
                        Text("GET", fontWeight = FontWeight.Bold)
                    }
                }
            }
        },
    ) { padding ->
        when (state) {
            AppDetailState.Loading -> Box(
                Modifier.fillMaxSize().padding(padding),
                contentAlignment = Alignment.Center,
            ) { CircularProgressIndicator() }

            is AppDetailState.Error -> Box(
                Modifier.fillMaxSize().padding(padding),
                contentAlignment = Alignment.Center,
            ) { Text((state as AppDetailState.Error).message) }

            is AppDetailState.Success -> {
                val success = state as AppDetailState.Success
                AppStoreDetails(
                    app = success.app,
                    packages = success.packages,
                    customButtons = customButtons,
                    isFavourite = isFavourite,
                    onToggleFavourite = viewModel::toggleFavourite,
                    onInstall = ::openNativeAppActions,
                    onCustomButtonClick = { url ->
                        try { uriHandler.openUri(url) } catch (_: Exception) { }
                    },
                    modifier = Modifier.padding(padding),
                )
            }
        }
    }
}

@Composable
private fun AppStoreDetails(
    app: App,
    packages: List<Pair<Package, Repo>>,
    customButtons: List<CustomButton>,
    isFavourite: Boolean,
    onToggleFavourite: () -> Unit,
    onInstall: () -> Unit,
    onCustomButtonClick: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val screenshots: List<FilePath> = buildList {
        app.screenshots?.phone?.let(::addAll)
        app.screenshots?.sevenInch?.let(::addAll)
        app.screenshots?.tenInch?.let(::addAll)
        app.screenshots?.tv?.let(::addAll)
        app.screenshots?.wear?.let(::addAll)
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp),
    ) {
        item {
            Column(
                modifier = Modifier.padding(horizontal = 20.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    AsyncImage(
                        model = app.metadata.icon?.path,
                        contentDescription = app.metadata.name,
                        modifier = Modifier
                            .size(92.dp)
                            .clip(RoundedCornerShape(22.dp)),
                    )
                    Spacer(Modifier.width(16.dp))
                    Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(app.metadata.name, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.ExtraBold, maxLines = 2, overflow = TextOverflow.Ellipsis)
                        Text(app.author?.name.orEmpty().ifBlank { "Independent developer" }, color = MaterialTheme.colorScheme.primary, style = MaterialTheme.typography.bodyMedium)
                        Text(app.metadata.packageName.name, color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.labelSmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                }
                Text(
                    app.metadata.summary,
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
                    Button(onClick = onInstall, shape = CircleShape, contentPadding = PaddingValues(horizontal = 28.dp, vertical = 9.dp)) {
                        Text("GET", fontWeight = FontWeight.Bold)
                    }
                    TextButton(onClick = onToggleFavourite) {
                        Text(if (isFavourite) "Saved to wishlist" else "Add to wishlist")
                    }
                }
            }
        }

        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
                    .clip(RoundedCornerShape(22.dp))
                    .background(MaterialTheme.colorScheme.surfaceContainer)
                    .padding(vertical = 16.dp),
                horizontalArrangement = Arrangement.SpaceEvenly,
            ) {
                DetailMetric("VERSION", app.metadata.suggestedVersionName.ifBlank { "—" })
                DetailMetric("LICENSE", app.metadata.license.ifBlank { "Unknown" })
                DetailMetric("SOURCE", if (app.links?.sourceCode.isNullOrBlank()) "Repository" else "Open")
            }
        }

        if (screenshots.isNotEmpty()) {
            item { SectionTitle("Preview", "A closer look at the app") }
            item {
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 20.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    items(screenshots, key = { it.path }) { shot ->
                        AsyncImage(
                            model = shot.path,
                            contentDescription = "App screenshot",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .height(260.dp)
                                .clip(RoundedCornerShape(20.dp)),
                        )
                    }
                }
            }
        }

        if (app.categories.isNotEmpty()) {
            item {
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 20.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    items(app.categories) { category ->
                        FilterChip(selected = false, onClick = { }, label = { Text(category) })
                    }
                }
            }
        }

        item {
            Column(
                modifier = Modifier.padding(horizontal = 20.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                SectionTitle("About this app", "What it does and why it matters")
                Text(
                    text = app.metadata.description.toAnnotatedString(onUrlClick = onCustomButtonClick),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }

        val whatsNew = packages.firstOrNull()?.first?.whatsNew.orEmpty()
        if (whatsNew.isNotBlank()) {
            item {
                Column(
                    modifier = Modifier.padding(horizontal = 20.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    SectionTitle("What's new", "Latest release notes")
                    Text(whatsNew, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }

        if (customButtons.isNotEmpty()) {
            item {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    SectionTitle("Developer links", "More from the people behind this app")
                    CustomButtonsRow(
                        buttons = customButtons,
                        app = app,
                        onButtonClick = onCustomButtonClick,
                    )
                }
            }
        }

        item {
            Column(
                modifier = Modifier.padding(horizontal = 20.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                SectionTitle("Information", "App details")
                InfoLine("Package", app.metadata.packageName.name)
                InfoLine("Developer", app.author?.name.orEmpty().ifBlank { "Not provided" })
                InfoLine("Version", app.metadata.suggestedVersionName.ifBlank { "Unknown" })
                InfoLine("License", app.metadata.license.ifBlank { "Unknown" })
                app.links?.sourceCode?.takeIf { it.isNotBlank() }?.let {
                    TextButton(onClick = { onCustomButtonClick(it) }) { Text("View source code") }
                }
                app.links?.webSite?.takeIf { it.isNotBlank() }?.let {
                    TextButton(onClick = { onCustomButtonClick(it) }) { Text("Developer website") }
                }
            }
        }

        item { SectionTitle("Available versions", "Choose a release from a trusted repository") }
        items(packages, key = { it.first.id }) { (pkg, repo) ->
            PackageItem(
                item = pkg,
                repo = repo,
                onClick = onInstall,
                onLongClick = onInstall,
                backgroundColor = MaterialTheme.colorScheme.surfaceContainer,
            ) {
                if (pkg.manifest.versionCode == app.metadata.suggestedVersionCode) {
                    Text(
                        "RECOMMENDED",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary,
                    )
                }
            }
        }
    }
}

@Composable
private fun DetailMetric(label: String, value: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.padding(horizontal = 4.dp)) {
        Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(value, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
    }
}

@Composable
private fun SectionTitle(title: String, subtitle: String) {
    Column(
        modifier = Modifier.padding(horizontal = 20.dp),
        verticalArrangement = Arrangement.spacedBy(3.dp),
    ) {
        Text(title, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
        Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable
private fun InfoLine(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(label, color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.bodyMedium)
        Spacer(Modifier.width(16.dp))
        Text(value, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Medium, maxLines = 1, overflow = TextOverflow.Ellipsis)
    }
}
