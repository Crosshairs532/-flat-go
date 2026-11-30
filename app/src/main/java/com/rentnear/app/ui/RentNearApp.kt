package com.rentnear.app.ui

import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddCircle
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.rentnear.app.R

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

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RentNearApp() {
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val activeTab = RentNearTab.entries.firstOrNull { it.route == backStackEntry?.destination?.route }
        ?: RentNearTab.Discover

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                title = { Text(stringResource(activeTab.title)) },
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
                        onClick = {
                            navController.navigate(tab.route) {
                                popUpTo(navController.graph.findStartDestination().id) {
                                    saveState = true
                                }
                                launchSingleTop = true
                                restoreState = true
                            }
                        },
                        icon = { Icon(imageVector = tab.icon, contentDescription = null) },
                        label = { Text(stringResource(tab.label)) },
                    )
                }
            }
        },
    ) { padding ->
        NavHost(
            navController = navController,
            startDestination = RentNearTab.Discover.route,
            modifier = Modifier.padding(padding),
        ) {
            RentNearTab.entries.forEach { tab ->
                composable(tab.route) {
                    if (tab == RentNearTab.Map) {
                        MapDestination()
                    } else {
                        TabPlaceholder(tab.placeholder)
                    }
                }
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
        Button(
            onClick = {}
        ) {
            Text(text = "Click me")
        }
    }
}
