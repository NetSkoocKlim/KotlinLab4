package com.example.kotlinlab4

import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationDrawerItem
import androidx.compose.material3.PermanentDrawerSheet
import androidx.compose.material3.PermanentNavigationDrawer
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.navigation.NavDestination
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.kotlinlab4.ui.navigation.Routes
import com.example.kotlinlab4.ui.navigation.TopLevelDestination
import com.example.kotlinlab4.ui.navigation.isRouteSelected
import com.example.kotlinlab4.ui.navigation.isTopLevelDestination
import com.example.kotlinlab4.ui.navigation.navigateToTopLevel
import com.example.kotlinlab4.ui.navigation.resolveTitle
import com.example.kotlinlab4.ui.screens.AboutScreen
import com.example.kotlinlab4.ui.screens.CategoryScreen
import com.example.kotlinlab4.ui.screens.PlaceDetailScreen
import com.example.kotlinlab4.ui.screens.PlaceListScreen
import com.example.kotlinlab4.ui.screens.SettingsScreen
import com.example.kotlinlab4.ui.viewmodel.CityViewModel
import com.example.kotlinlab4.ui.viewmodel.SettingsUiState
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun Lab4App(viewModel: CityViewModel) {
    val navController = rememberNavController()
    val drawerState = androidx.compose.material3.rememberDrawerState(initialValue = DrawerValue.Closed)
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = backStackEntry?.destination
    val settingsUiState = viewModel.settingsUiState
    val currentTitle = currentDestination.resolveTitle(viewModel, backStackEntry)
    val isTopLevelDestination = currentDestination.isTopLevelDestination()
    val settingsSavedMessage = stringResource(R.string.settings_saved)

    BoxWithConstraints {
        val isExpanded = maxWidth >= 840.dp

        if (isExpanded) {
            PermanentNavigationDrawer(
                drawerContent = {
                    PermanentDrawerSheet(Modifier.width(280.dp)) {
                        NavigationDrawerContent(
                            currentDestination = currentDestination,
                            onDestinationClick = { route ->
                                navController.navigateToTopLevel(route)
                            }
                        )
                    }
                }
            ) {
                AppContent(
                    navController = navController,
                    currentDestination = currentDestination,
                    currentTitle = currentTitle,
                    isTopLevelDestination = isTopLevelDestination,
                    showBottomBar = false,
                    showNavigationIcon = !isTopLevelDestination,
                    onNavigationIconClick = {
                        if (!isTopLevelDestination) {
                            navController.popBackStack()
                        }
                    },
                    snackbarHostState = snackbarHostState,
                    viewModel = viewModel,
                    settingsUiState = settingsUiState,
                    settingsSavedMessage = settingsSavedMessage
                )
            }
        } else {
            ModalNavigationDrawer(
                drawerState = drawerState,
                drawerContent = {
                    ModalDrawerSheet {
                        NavigationDrawerContent(
                            currentDestination = currentDestination,
                            onDestinationClick = { route ->
                                scope.launch { drawerState.close() }
                                navController.navigateToTopLevel(route)
                            }
                        )
                    }
                },
            ) {
                AppContent(
                    navController = navController,
                    currentDestination = currentDestination,
                    currentTitle = currentTitle,
                    isTopLevelDestination = isTopLevelDestination,
                    showBottomBar = true,
                    showNavigationIcon = true,
                    onNavigationIconClick = {
                        scope.launch {
                            if (isTopLevelDestination) {
                                drawerState.open()
                            } else {
                                navController.popBackStack()
                            }
                        }
                    },
                    snackbarHostState = snackbarHostState,
                    viewModel = viewModel,
                    settingsUiState = settingsUiState,
                    settingsSavedMessage = settingsSavedMessage
                )
            }
        }
    }
}

@Composable
private fun NavigationDrawerContent(
    currentDestination: NavDestination?,
    onDestinationClick: (String) -> Unit
) {
    Text(
        text = stringResource(R.string.app_name),
        style = MaterialTheme.typography.titleLarge,
        modifier = Modifier.padding(horizontal = 24.dp, vertical = 20.dp),
    )
    TopLevelDestination.entries.forEach { destination ->
        NavigationDrawerItem(
            label = { Text(stringResource(destination.titleRes)) },
            icon = { Icon(destination.icon, contentDescription = null) },
            selected = currentDestination.isRouteSelected(destination.route),
            onClick = { onDestinationClick(destination.route) },
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp),
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AppContent(
    navController: NavHostController,
    currentDestination: NavDestination?,
    currentTitle: String,
    isTopLevelDestination: Boolean,
    showBottomBar: Boolean,
    showNavigationIcon: Boolean,
    onNavigationIconClick: () -> Unit,
    snackbarHostState: SnackbarHostState,
    viewModel: CityViewModel,
    settingsUiState: SettingsUiState,
    settingsSavedMessage: String
) {
    val scope = rememberCoroutineScope()

    Scaffold(
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        topBar = {
            TopAppBar(
                title = { Text(currentTitle) },
                navigationIcon = {
                    if (showNavigationIcon) {
                        IconButton(onClick = onNavigationIconClick) {
                            Icon(
                                imageVector = if (isTopLevelDestination) Icons.Default.Menu else Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = null,
                            )
                        }
                    }
                },
            )
        },
        bottomBar = {
            if (showBottomBar) {
                NavigationBar {
                    TopLevelDestination.entries.forEach { destination ->
                        NavigationBarItem(
                            selected = currentDestination.isRouteSelected(destination.route),
                            onClick = { navController.navigateToTopLevel(destination.route) },
                            icon = { Icon(destination.icon, contentDescription = null) },
                            label = { Text(text = stringResource(destination.titleRes)) },
                        )
                    }
                }
            }
        },
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = Routes.Categories,
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
        ) {
            composable(Routes.Categories) {
                CategoryScreen(
                    categories = viewModel.categories,
                    onCategoryClick = { category -> navController.navigate(Routes.places(category.id)) },
                )
            }
            composable(Routes.Places) { navEntry ->
                val categoryId = navEntry.arguments?.getString("categoryId")?.toIntOrNull() ?: 1
                PlaceListScreen(
                    places = viewModel.getPlacesByCategory(categoryId),
                    onPlaceClick = { place -> navController.navigate(Routes.detail(place.id)) },
                )
            }
            composable(Routes.Detail) { navEntry ->
                val placeId = navEntry.arguments?.getString("placeId")?.toIntOrNull() ?: 1
                PlaceDetailScreen(place = viewModel.getPlaceById(placeId))
            }
            composable(Routes.Settings) {
                SettingsScreen(
                    uiState = settingsUiState,
                    onNotificationsChanged = viewModel::setNotificationsEnabled,
                    onDarkThemeChanged = viewModel::setDarkThemeEnabled,
                    onLanguageChanged = viewModel::setAppLanguage,
                    onSaveClick = {
                        scope.launch {
                            snackbarHostState.showSnackbar(message = settingsSavedMessage)
                        }
                    },
                )
            }
            composable(Routes.About) {
                AboutScreen()
            }
        }
    }
}
