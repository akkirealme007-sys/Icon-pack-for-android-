package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Apps
import androidx.compose.material.icons.outlined.GridView
import androidx.compose.material.icons.outlined.Layers
import androidx.compose.material.icons.outlined.Smartphone
import androidx.compose.material.icons.rounded.Apps
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.Layers
import androidx.compose.material.icons.rounded.Smartphone
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.AppTab
import com.example.ui.SquircleUiState
import com.example.ui.SquircleViewModel
import com.example.ui.components.CustomIconMakerSheet
import com.example.ui.components.IconDetailBottomSheet
import com.example.ui.screens.ApplyScreen
import com.example.ui.screens.IconCatalogScreen
import com.example.ui.screens.MyAppsScreen
import com.example.ui.screens.ShowcaseScreen
import com.example.ui.theme.SquircleTheme

class MainActivity : ComponentActivity() {

    private val viewModel: SquircleViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val state by viewModel.uiState.collectAsStateWithLifecycle()
            SquircleTheme(darkTheme = state.prefs.darkAppUi) {
                SquircleApp(
                    state = state,
                    viewModel = viewModel
                )
            }
        }
    }
}

private data class NavDestination(
    val tab: AppTab,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
)

private val navDestinations = listOf(
    NavDestination(AppTab.SHOWCASE, "Showcase", Icons.Rounded.Smartphone, Icons.Outlined.Smartphone),
    NavDestination(AppTab.ICONS, "Icons", Icons.Rounded.GridView, Icons.Outlined.GridView),
    NavDestination(AppTab.APPLY, "Apply", Icons.Rounded.Layers, Icons.Outlined.Layers),
    NavDestination(AppTab.APPS, "My Apps", Icons.Rounded.Apps, Icons.Outlined.Apps)
)

@Composable
private fun SquircleApp(
    state: SquircleUiState,
    viewModel: SquircleViewModel
) {
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(Unit) {
        viewModel.messages.collect { message ->
            snackbarHostState.showSnackbar(message)
        }
    }

    // Back navigation returns from secondary tabs to Showcase
    BackHandler(enabled = state.activeTab != AppTab.SHOWCASE) {
        viewModel.setActiveTab(AppTab.SHOWCASE)
    }

    val ambientBackdrop = Brush.verticalGradient(
        colors = listOf(
            MaterialTheme.colorScheme.background,
            MaterialTheme.colorScheme.surfaceContainerLowest
        )
    )

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(ambientBackdrop)
    ) {
        val useRail = maxWidth >= 600.dp

        if (useRail) {
            Row(modifier = Modifier.fillMaxSize()) {
                NavigationRail(
                    containerColor = MaterialTheme.colorScheme.surface,
                    modifier = Modifier
                        .fillMaxHeight()
                        .windowInsetsPadding(WindowInsets.safeDrawing)
                ) {
                    Spacer(modifier = Modifier.height(16.dp))
                    navDestinations.forEach { dest ->
                        val selected = state.activeTab == dest.tab
                        NavigationRailItem(
                            selected = selected,
                            onClick = { viewModel.setActiveTab(dest.tab) },
                            icon = {
                                Icon(
                                    imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                    contentDescription = dest.label
                                )
                            },
                            label = { Text(dest.label) },
                            modifier = Modifier.testTag("nav_${dest.tab.name.lowercase()}")
                        )
                    }
                }
                Scaffold(
                    modifier = Modifier.weight(1f),
                    containerColor = androidx.compose.ui.graphics.Color.Transparent,
                    contentWindowInsets = WindowInsets.safeDrawing,
                    snackbarHost = { SnackbarHost(snackbarHostState) }
                ) { innerPadding ->
                    TabContent(
                        state = state,
                        viewModel = viewModel,
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(innerPadding)
                    )
                }
            }
        } else {
            Scaffold(
                modifier = Modifier.fillMaxSize(),
                containerColor = androidx.compose.ui.graphics.Color.Transparent,
                contentWindowInsets = WindowInsets.safeDrawing,
                snackbarHost = { SnackbarHost(snackbarHostState) },
                bottomBar = {
                    NavigationBar(
                        containerColor = MaterialTheme.colorScheme.surface,
                        tonalElevation = 4.dp
                    ) {
                        navDestinations.forEach { dest ->
                            val selected = state.activeTab == dest.tab
                            NavigationBarItem(
                                selected = selected,
                                onClick = { viewModel.setActiveTab(dest.tab) },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                        contentDescription = dest.label
                                    )
                                },
                                label = { Text(dest.label, maxLines = 1) },
                                modifier = Modifier.testTag("nav_${dest.tab.name.lowercase()}")
                            )
                        }
                    }
                }
            ) { innerPadding ->
                TabContent(
                    state = state,
                    viewModel = viewModel,
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                )
            }
        }
    }

    // Modal Bottom Sheet: Icon Detail & Direct Pin Shortcut
    val selectedIcon = state.selectedIconForSheet
    if (selectedIcon != null) {
        IconDetailBottomSheet(
            spec = selectedIcon,
            initialStyle = state.prefs.style,
            initialShape = state.prefs.shape,
            tintPalette = state.prefs.tintPalette,
            wallpaper = state.activeWallpaper,
            isFavorite = selectedIcon.id in state.prefs.favoriteIconIds,
            installedApps = state.installedApps,
            initialTargetApp = state.preselectedAppForSheet,
            onToggleFavorite = { viewModel.toggleFavorite(selectedIcon.id) },
            onPinToHome = { label, app, style, shape ->
                viewModel.pinIconToHome(
                    spec = selectedIcon,
                    customLabel = label,
                    targetApp = app,
                    overrideStyle = style,
                    overrideShape = shape
                )
            },
            onExportPng = { style, shape ->
                viewModel.exportIconPng(
                    spec = selectedIcon,
                    overrideStyle = style,
                    overrideShape = shape
                )
            },
            onDismiss = { viewModel.closeIconSheet() }
        )
    }

    // Modal Bottom Sheet: Custom Icon Studio (Gallery Photo or Custom Glyph)
    if (state.showCustomMakerSheet) {
        CustomIconMakerSheet(
            style = state.prefs.style,
            shape = state.prefs.shape,
            tintPalette = state.prefs.tintPalette,
            installedApps = state.installedApps,
            initialTargetApp = state.preselectedAppForSheet,
            onCreateShortcut = { label, glyphKey, topColor, bottomColor, photoUri, targetApp ->
                viewModel.pinCustomIconToHome(
                    label = label,
                    glyphKey = glyphKey,
                    topColor = topColor,
                    bottomColor = bottomColor,
                    photoUri = photoUri,
                    targetApp = targetApp
                )
            },
            onDismiss = { viewModel.closeCustomMaker() }
        )
    }
}

@Composable
private fun TabContent(
    state: SquircleUiState,
    viewModel: SquircleViewModel,
    modifier: Modifier = Modifier
) {
    Box(modifier = modifier) {
        Crossfade(
            targetState = state.activeTab,
            animationSpec = tween(durationMillis = 180),
            label = "tabCrossfade"
        ) { tab ->
            when (tab) {
                AppTab.SHOWCASE -> ShowcaseScreen(
                    state = state,
                    onSelectStyle = viewModel::setStyle,
                    onSelectShape = viewModel::setShape,
                    onSelectTint = viewModel::setTintPalette,
                    onSelectWallpaper = viewModel::setWallpaper,
                    onToggleLabels = viewModel::toggleShowLabels,
                    onToggleDarkUi = viewModel::toggleDarkAppUi,
                    onApplyWallpaper = viewModel::applyActiveWallpaper,
                    onIconClick = { viewModel.openIconSheet(it) },
                    onOpenApplyTab = { viewModel.setActiveTab(AppTab.APPLY) },
                    onOpenIconsTab = { viewModel.setActiveTab(AppTab.ICONS) },
                    onOpenCustomMaker = { viewModel.openCustomMaker() }
                )

                AppTab.ICONS -> IconCatalogScreen(
                    state = state,
                    onSearchChange = viewModel::setIconSearchQuery,
                    onCategorySelect = viewModel::setSelectedCategory,
                    onToggleFavoritesOnly = viewModel::toggleFavoritesOnly,
                    onIconClick = { viewModel.openIconSheet(it) },
                    onOpenCustomMaker = { viewModel.openCustomMaker() }
                )

                AppTab.APPLY -> ApplyScreen(
                    state = state,
                    onApplyLauncher = viewModel::applyPackToLauncher,
                    onRefreshLaunchers = viewModel::refreshDeviceAppsAndLaunchers,
                    onGoToMyApps = { viewModel.setActiveTab(AppTab.APPS) }
                )

                AppTab.APPS -> MyAppsScreen(
                    state = state,
                    onSearchChange = viewModel::setAppSearchQuery,
                    onFilterChange = viewModel::setAppsFilter,
                    onRefreshApps = viewModel::refreshDeviceAppsAndLaunchers,
                    onPinMatchedApp = { app ->
                        app.matchedIcon?.let { spec ->
                            viewModel.openIconSheet(spec, preselectedApp = app)
                        }
                    },
                    onOpenCustomForApp = { app ->
                        viewModel.openCustomMaker(preselectedApp = app)
                    },
                    onToggleRequest = viewModel::toggleRequestPackage,
                    onExportRequests = viewModel::exportIconRequests,
                    onClearRequests = viewModel::clearRequests
                )
            }
        }
    }
}
