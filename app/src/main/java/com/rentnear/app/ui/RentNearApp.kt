package com.rentnear.app.ui

import androidx.annotation.StringRes
import androidx.compose.animation.AnimatedContentTransitionScope.SlideDirection
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddCircle
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.rentnear.app.R

private const val PROFILE_ROUTE = "profile"
private const val PROFILE_TRANSITION_MS = 260

private enum class RentNearTab(
    val route: String,
    @field:StringRes val label: Int,
    @field:StringRes val title: Int,
    @field:StringRes val placeholder: Int,
    val icon: ImageVector,
) {
    Discover("discover", R.string.discover, R.string.discovery_title, R.string.discovery_placeholder, Icons.Filled.Search),
    Map("map", R.string.map, R.string.map_title, R.string.map_placeholder, Icons.Filled.LocationOn),
    Add("add", R.string.add, R.string.editor_title, R.string.editor_placeholder, Icons.Filled.AddCircle),
    Library("library", R.string.library, R.string.library_title, R.string.library_placeholder, Icons.Filled.FavoriteBorder),
}

@Composable
fun RentNearApp() {
    val navController = rememberNavController()

    NavHost(
        navController = navController,
        startDestination = RentNearTab.Discover.route,
        enterTransition = { EnterTransition.None },
        exitTransition = { ExitTransition.None },
    ) {
        RentNearTab.entries.forEach { tab ->
            composable(tab.route) {
                RentNearTabScreen(
                    activeTab = tab,
                    onProfile = { navController.navigate(PROFILE_ROUTE) { launchSingleTop = true } },
                    onTabSelected = { selectedTab ->
                        navController.navigate(selectedTab.route) {
                            popUpTo(navController.graph.findStartDestination().id) {
                                saveState = true
                            }
                            launchSingleTop = true
                            restoreState = true
                        }
                    },
                )
            }
        }
        composable(
            route = PROFILE_ROUTE,
            enterTransition = {
                slideIntoContainer(SlideDirection.Start, tween(PROFILE_TRANSITION_MS))
            },
            popExitTransition = {
                slideOutOfContainer(SlideDirection.End, tween(PROFILE_TRANSITION_MS))
            },
        ) {
            ProfileScreen(onBack = { navController.popBackStack() })
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun RentNearTabScreen(
    activeTab: RentNearTab,
    onProfile: () -> Unit,
    onTabSelected: (RentNearTab) -> Unit,
) {
    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                title = { Text(stringResource(activeTab.title)) },
                actions = {
                    IconButton(onClick = onProfile) {
                        Box(
                            modifier = Modifier.size(32.dp)
                                .background(MaterialTheme.colorScheme.primary, CircleShape),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Person,
                                contentDescription = stringResource(R.string.open_profile),
                                modifier = Modifier.size(18.dp),
                                tint = MaterialTheme.colorScheme.onPrimary,
                            )
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background,
                ),
            )
        },
        bottomBar = {
            NavigationBar(containerColor = MaterialTheme.colorScheme.surface) {
                RentNearTab.entries.forEach { tab ->
                    NavigationBarItem(
                        selected = tab == activeTab,
                        onClick = { onTabSelected(tab) },
                        icon = { Icon(imageVector = tab.icon, contentDescription = null) },
                        label = { Text(stringResource(tab.label)) },
                    )
                }
            }
        },
    ) { padding ->
        Box(Modifier.fillMaxSize().padding(padding)) {
            if (activeTab == RentNearTab.Map) {
                MapDestination()
            } else {
                TabPlaceholder(activeTab.placeholder)
            }
        }
    }
}

@Composable
internal fun TabPlaceholder(@StringRes message: Int) {
    Box(
        modifier = Modifier.fillMaxSize().padding(24.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = stringResource(message),
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
        )
    }
}
