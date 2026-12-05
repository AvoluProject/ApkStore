package com.avolu.apkstore.compose.appList

import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.input.TextFieldLineLimits
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil3.compose.AsyncImage
import com.avolu.apkstore.R
import com.avolu.apkstore.data.model.AppMinimal
import com.avolu.apkstore.sync.v2.model.DefaultName

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AppListScreen(
    viewModel: AppListViewModel,
    onAppClick: (String) -> Unit,
    onNavigateToRepos: () -> Unit,
    onNavigateToSettings: () -> Unit,
    onNavigateToUpdates: () -> Unit,
) {
    val apps by viewModel.appsState.collectAsStateWithLifecycle()
    val selectedCategories by viewModel.selectedCategories.collectAsState()
    val availableCategories by viewModel.categories.collectAsStateWithLifecycle()
    var selectedTab by rememberSaveable { mutableIntStateOf(0) }

    val titles = listOf("Today", "Apps", "Games", "Arcade", "Search")
    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = if (selectedTab == 0) "ApkStore" else titles[selectedTab],
                            fontWeight = FontWeight.Bold,
                            fontSize = 23.sp,
                        )
                        if (selectedTab == 0) {
                            Text(
                                text = "Discover open-source apps",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                },
                actions = {
                    IconButton(onClick = onNavigateToUpdates) {
                        Icon(painterResource(R.drawable.ic_sync), contentDescription = "Updates")
                    }
                    IconButton(onClick = onNavigateToRepos) {
                        Icon(painterResource(R.drawable.ic_list), contentDescription = "Repositories")
                    }
                    IconButton(onClick = onNavigateToSettings) {
                        Icon(painterResource(R.drawable.ic_tune), contentDescription = "Settings")
                    }
                },
            )
        },
        bottomBar = {
            NavigationBar(containerColor = MaterialTheme.colorScheme.surface) {
                NavigationBarItem(
                    selected = selectedTab == 0,
                    onClick = { selectedTab = 0 },
                    icon = { Icon(painterResource(R.drawable.ic_history), contentDescription = null) },
                    label = { Text("Today") },
                )
                NavigationBarItem(
                    selected = selectedTab == 1,
                    onClick = { selectedTab = 1 },
                    icon = { Icon(painterResource(R.drawable.ic_list), contentDescription = null) },
                    label = { Text("Apps") },
                )
                NavigationBarItem(
                    selected = selectedTab == 2,
                    onClick = { selectedTab = 2 },
                    icon = { Icon(painterResource(R.drawable.ic_new_releases), contentDescription = null) },
                    label = { Text("Games") },
                )
                NavigationBarItem(
                    selected = selectedTab == 3,
                    onClick = { selectedTab = 3 },
                    icon = { Icon(painterResource(R.drawable.ic_history), contentDescription = null) },
                    label = { Text("Arcade") },
                )
                NavigationBarItem(
                    selected = selectedTab == 4,
                    onClick = { selectedTab = 4 },
                    icon = { Icon(painterResource(R.drawable.ic_search), contentDescription = null) },
                    label = { Text("Search") },
                )
            }
        },
    ) { padding ->
        when (selectedTab) {
            0 -> TodayFeed(
                apps = apps,
                onAppClick = onAppClick,
                modifier = Modifier.padding(padding),
            )
            1 -> AppsFeed(
                apps = apps,
                categories = availableCategories,
                selectedCategories = selectedCategories,
                onToggleCategory = viewModel::toggleCategory,
                onAppClick = onAppClick,
                modifier = Modifier.padding(padding),
            )
            2 -> GamesFeed(
                apps = apps,
                categories = availableCategories,
                selectedCategories = selectedCategories,
                onToggleCategory = viewModel::toggleCategory,
                onAppClick = onAppClick,
                modifier = Modifier.padding(padding),
            )
            3 -> ArcadeFeed(
                apps = apps,
                categories = availableCategories,
                onAppClick = onAppClick,
                modifier = Modifier.padding(padding),
            )
            else -> SearchFeed(
                state = viewModel.searchQuery,
                apps = apps,
                onAppClick = onAppClick,
                modifier = Modifier.padding(padding),
            )
        }
    }
}

@Composable
private fun TodayFeed(
    apps: List<AppMinimal>,
    onAppClick: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 18.dp, end = 18.dp, top = 12.dp, bottom = 26.dp),
        verticalArrangement = Arrangement.spacedBy(22.dp),
    ) {
        item {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text("Discover", color = MaterialTheme.colorScheme.primary, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
                Text("A better app day.", style = MaterialTheme.typography.headlineLarge, fontWeight = FontWeight.ExtraBold)
                Text("Hand-picked open-source tools, built by people who care.", color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
        item {
            val featured = apps.firstOrNull()
            if (featured != null) {
                FeatureCard(app = featured, onClick = { onAppClick(featured.packageName.name) })
            } else {
                EmptyCatalogCard()
            }
        }
        item {
            SectionHeading(
                title = "Worth a closer look",
                subtitle = "Fresh finds from your enabled repositories",
            )
        }
        if (apps.size > 1) {
            items(apps.drop(1).take(8), key = { it.appId }) { app ->
                AppStoreRow(app = app, onClick = { onAppClick(app.packageName.name) })
            }
        } else {
            item { EmptyCatalogCard() }
        }
        item {
            SectionHeading(
                title = "Open-source essentials",
                subtitle = "Explore the apps already available in your catalog",
            )
        }
        items(apps.take(6), key = { "essential-" + it.appId }) { app ->
            AppStoreRow(app = app, onClick = { onAppClick(app.packageName.name) })
        }
    }
}

@Composable
private fun AppsFeed(
    apps: List<AppMinimal>,
    categories: List<DefaultName>,
    selectedCategories: Set<DefaultName>,
    onToggleCategory: (DefaultName) -> Unit,
    onAppClick: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 18.dp, end = 18.dp, top = 12.dp, bottom = 26.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item {
            Text("Explore the catalog", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
            Text("Browse apps from your trusted sources.", color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        if (categories.isNotEmpty()) {
            item {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(categories) { category ->
                        FilterChip(
                            selected = category in selectedCategories,
                            onClick = { onToggleCategory(category) },
                            label = { Text(category) },
                        )
                    }
                }
            }
        }
        item { SectionHeading("All apps", apps.size.toString() + " available") }
        items(apps, key = { it.appId }) { app ->
            AppStoreRow(app = app, onClick = { onAppClick(app.packageName.name) })
        }
    }
}

@Composable
private fun GamesFeed(
    apps: List<AppMinimal>,
    categories: List<DefaultName>,
    selectedCategories: Set<DefaultName>,
    onToggleCategory: (DefaultName) -> Unit,
    onAppClick: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val gameCategories = remember(categories) {
        categories.filter {
            it.contains("game", ignoreCase = true) ||
                it.contains("arcade", ignoreCase = true)
        }
    }
    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 18.dp, end = 18.dp, top = 14.dp, bottom = 26.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        item {
            Text("Games", style = MaterialTheme.typography.headlineLarge, fontWeight = FontWeight.ExtraBold)
            Text("Play, explore, and support open-source game makers.", color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        if (gameCategories.isNotEmpty()) {
            item {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(gameCategories) { category ->
                        FilterChip(
                            selected = category in selectedCategories,
                            onClick = { onToggleCategory(category) },
                            label = { Text(category) },
                        )
                    }
                }
            }
        }
        if (apps.isEmpty()) {
            item { EmptyCatalogCard("No games found", "Try another category or sync your repositories.") }
        } else {
            items(apps, key = { "games-" + it.appId }) { app ->
                AppStoreRow(app = app, onClick = { onAppClick(app.packageName.name) })
            }
        }
    }
}

@Composable
private fun SearchFeed(
    state: TextFieldState,
    apps: List<AppMinimal>,
    onAppClick: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 18.dp, end = 18.dp, top = 14.dp, bottom = 26.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        item {
            Text("Find your next favorite", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
            StoreSearchField(state)
        }
        if (state.text.isEmpty()) {
            item {
                Text("Search by app name, developer, or package ID.", color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
        if (apps.isEmpty()) {
            item { EmptyCatalogCard("No matching apps", "Try another name or check your enabled repositories.") }
        } else {
            items(apps, key = { it.appId }) { app ->
                AppStoreRow(app = app, onClick = { onAppClick(app.packageName.name) })
            }
        }
    }
}

@Composable
private fun ArcadeFeed(
    apps: List<AppMinimal>,
    categories: List<DefaultName>,
    onAppClick: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val gameCategories = remember(categories) {
        categories.filter { it.contains("game", ignoreCase = true) || it.contains("arcade", ignoreCase = true) }
    }
    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 18.dp, end = 18.dp, top = 14.dp, bottom = 26.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        item {
            Text("Arcade", style = MaterialTheme.typography.headlineLarge, fontWeight = FontWeight.ExtraBold)
            Text("Games and playful experiments from the open-source world.", color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        if (gameCategories.isNotEmpty()) {
            item {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(gameCategories) { FilterChip(selected = false, onClick = { }, label = { Text(it) }) }
                }
            }
        }
        if (apps.isEmpty()) {
            item { EmptyCatalogCard("Your arcade is quiet", "Sync a repository to discover available games.") }
        } else {
            items(apps.take(40), key = { "arcade-" + it.appId }) { app ->
                AppStoreRow(app = app, onClick = { onAppClick(app.packageName.name) })
            }
        }
    }
}

@Composable
private fun StoreSearchField(state: TextFieldState) {
    Surface(
        color = MaterialTheme.colorScheme.surfaceContainerHigh,
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 13.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(painterResource(R.drawable.ic_search), contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
            Spacer(Modifier.width(10.dp))
            Box(Modifier.weight(1f)) {
                if (state.text.isEmpty()) {
                    Text("Games, apps, utilities...", color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                BasicTextField(
                    state = state,
                    lineLimits = TextFieldLineLimits.SingleLine,
                    textStyle = TextStyle(
                        color = MaterialTheme.colorScheme.onSurface,
                        fontSize = 16.sp,
                    ),
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        }
    }
}

@Composable
private fun FeatureCard(
    app: AppMinimal,
    onClick: () -> Unit,
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(28.dp))
            .background(
                Brush.linearGradient(
                    listOf(Color(0xFF1459D9), Color(0xFF287FEA), Color(0xFF69A8F4)),
                ),
            )
            .clickable(onClick = onClick)
            .padding(22.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Text("EDITOR'S PICK", color = Color.White.copy(alpha = 0.82f), style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                Text(app.name, color = Color.White, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.ExtraBold, maxLines = 2, overflow = TextOverflow.Ellipsis)
                Text(app.summary.orEmpty().ifBlank { "A fresh find from the open-source community." }, color = Color.White.copy(alpha = 0.9f), maxLines = 2, overflow = TextOverflow.Ellipsis, style = MaterialTheme.typography.bodyMedium)
                Text("VIEW APP  ›", color = Color.White, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
            }
            Spacer(Modifier.width(12.dp))
            AppArtwork(app = app, size = 94)
        }
    }
}

@Composable
private fun AppStoreRow(
    app: AppMinimal,
    onClick: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .clickable(onClick = onClick)
            .padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        AppArtwork(app = app, size = 58)
        Spacer(Modifier.width(13.dp))
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
            Text(app.name, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
            Text(app.summary.orEmpty().ifBlank { app.packageName.name }, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 2, overflow = TextOverflow.Ellipsis)
            Text(app.suggestedVersion.ifBlank { "Open source" }, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.outline)
        }
        Spacer(Modifier.width(10.dp))
        Box(
            modifier = Modifier
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.primaryContainer)
                .clickable(onClick = onClick)
                .padding(horizontal = 17.dp, vertical = 7.dp),
        ) {
            Text("GET", color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.labelMedium)
        }
    }
}

@Composable
private fun AppArtwork(app: AppMinimal, size: Int) {
    if (app.icon?.path != null) {
        AsyncImage(
            model = app.icon.path,
            contentDescription = app.name,
            modifier = Modifier
                .size(size.dp)
                .clip(RoundedCornerShape(17.dp)),
        )
    } else {
        Box(
            modifier = Modifier
                .size(size.dp)
                .clip(RoundedCornerShape(17.dp))
                .background(MaterialTheme.colorScheme.primaryContainer),
            contentAlignment = Alignment.Center,
        ) {
            Text(app.name.take(1).uppercase(), color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold, fontSize = (size / 2).sp)
        }
    }
}

@Composable
private fun SectionHeading(
    title: String,
    subtitle: String,
) {
    Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
        Text(title, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
        Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable
private fun EmptyCatalogCard(
    title: String = "Your catalog is getting ready",
    subtitle: String = "Once repositories are synced, apps will appear here.",
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
    ) {
        Column(
            modifier = Modifier.padding(22.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Text(title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            Text(subtitle, color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.bodyMedium)
        }
    }
}
