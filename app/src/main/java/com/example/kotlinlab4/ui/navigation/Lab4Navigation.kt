package com.example.kotlinlab4.ui.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Place
import androidx.compose.material.icons.filled.Settings
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.navigation.NavDestination
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import com.example.kotlinlab4.ui.viewmodel.CityViewModel
import com.example.kotlinlab4.R

enum class TopLevelDestination(
    val route: String,
    val titleRes: Int,
    val icon: ImageVector,
) {
    Categories("categories", R.string.nav_categories, Icons.Default.Place),
    Settings("settings", R.string.nav_settings, Icons.Default.Settings),
    About("about", R.string.nav_about, Icons.Default.Info),
}

object Routes {
    const val Categories = "categories"
    const val Places = "places/{categoryId}"
    const val Detail = "detail/{placeId}"
    const val Settings = "settings"
    const val About = "about"

    fun places(categoryId: Int) = "places/$categoryId"
    fun detail(placeId: Int) = "detail/$placeId"
}

fun NavDestination?.isTopLevelDestination(): Boolean =
    this?.route in TopLevelDestination.entries.map { it.route }

fun NavDestination?.isRouteSelected(route: String): Boolean {
    if (this == null) return false
    return hierarchy.any { destination ->
        destination.route == route ||
            (route == Routes.Categories && (destination.route == Routes.Places || destination.route == Routes.Detail))
    }
}

fun NavHostController.navigateToTopLevel(route: String) {
    navigate(route) {
        popUpTo(graph.findStartDestination().id) {
            saveState = true
        }
        launchSingleTop = true
        restoreState = true
    }
}

@Composable
fun NavDestination?.resolveTitle(
    viewModel: CityViewModel,
    backStackEntry: androidx.navigation.NavBackStackEntry?,
): String {
    return when (this?.route) {
        Routes.Categories -> stringResource(R.string.nav_categories)
        Routes.Settings -> stringResource(R.string.nav_settings)
        Routes.About -> stringResource(R.string.nav_about)
        Routes.Places -> {
            val categoryId = backStackEntry?.arguments?.getString("categoryId")?.toIntOrNull() ?: 1
            val category = viewModel.getCategoryById(categoryId)
            if (category != null) stringResource(category.titleRes) else stringResource(R.string.nav_categories)
        }
        Routes.Detail -> {
            val placeId = backStackEntry?.arguments?.getString("placeId")?.toIntOrNull() ?: 1
            val place = viewModel.getPlaceById(placeId)
            if (place != null) stringResource(place.nameRes) else stringResource(R.string.app_name)
        }
        else -> stringResource(R.string.app_name)
    }
}
