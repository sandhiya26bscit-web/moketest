package com.translia.dictionary.ui.navigation

import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.translia.dictionary.di.AppContainer
import com.translia.dictionary.domain.model.LanguageDirection
import com.translia.dictionary.ui.screens.bookmarks.BookmarksScreen
import com.translia.dictionary.ui.screens.category.CategoryWordsScreen
import com.translia.dictionary.ui.screens.detail.WordDetailScreen
import com.translia.dictionary.ui.screens.home.HomeScreen
import com.translia.dictionary.ui.screens.practice.PracticeScreen
import com.translia.dictionary.ui.screens.search.SearchScreen
import com.translia.dictionary.ui.screens.settings.SettingsScreen
import com.translia.dictionary.ui.screens.splash.SplashScreen

@Composable
fun TransliaNavHost(
    appContainer: AppContainer,
    defaultDirection: LanguageDirection
) {
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route

    val showBottomBar = transliBottomNavItems.any { item ->
        currentRoute == item.baseRoute || (currentRoute?.startsWith("${item.baseRoute}?") == true)
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        bottomBar = {
            if (showBottomBar) {
                NavigationBar(
                    containerColor = MaterialTheme.colorScheme.surface,
                    tonalElevation = 2.dp
                ) {
                    transliBottomNavItems.forEach { item ->
                        val selected = currentRoute == item.baseRoute ||
                            (currentRoute?.startsWith("${item.baseRoute}?") == true)
                        NavigationBarItem(
                            selected = selected,
                            onClick = {
                                navController.navigate(item.route) {
                                    popUpTo(navController.graph.findStartDestination().id) {
                                        saveState = true
                                    }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            },
                            icon = {
                                Icon(
                                    imageVector = if (selected) item.selectedIcon else item.unselectedIcon,
                                    contentDescription = item.label
                                )
                            },
                            label = {
                                Text(
                                    text = item.label,
                                    style = MaterialTheme.typography.labelSmall,
                                    maxLines = 1
                                )
                            },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = MaterialTheme.colorScheme.onPrimaryContainer,
                                selectedTextColor = MaterialTheme.colorScheme.primary,
                                indicatorColor = MaterialTheme.colorScheme.primaryContainer,
                                unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = TransliaDestination.Splash.route,
            modifier = Modifier.padding(innerPadding),
            enterTransition = { fadeIn() },
            exitTransition = { fadeOut() }
        ) {
            composable(TransliaDestination.Splash.route) {
                SplashScreen(
                    onFinished = {
                        navController.navigate(TransliaDestination.Home.route) {
                            popUpTo(TransliaDestination.Splash.route) { inclusive = true }
                            launchSingleTop = true
                        }
                    }
                )
            }

            composable(TransliaDestination.Home.route) {
                HomeScreen(
                    appContainer = appContainer,
                    defaultDirection = defaultDirection,
                    onOpenSearch = { query, direction ->
                        navController.navigate(TransliaDestination.Search.createRoute(query, direction)) {
                            launchSingleTop = true
                        }
                    },
                    onOpenWord = { wordId ->
                        navController.navigate(TransliaDestination.WordDetail.createRoute(wordId))
                    },
                    onOpenCategory = { categoryName ->
                        navController.navigate(TransliaDestination.CategoryWords.createRoute(categoryName))
                    },
                    onOpenFavourites = {
                        navController.navigate(TransliaDestination.Bookmarks.route) {
                            popUpTo(navController.graph.findStartDestination().id) {
                                saveState = true
                            }
                            launchSingleTop = true
                            restoreState = true
                        }
                    },
                    onOpenPractice = {
                        navController.navigate(TransliaDestination.Practice.route) {
                            popUpTo(navController.graph.findStartDestination().id) {
                                saveState = true
                            }
                            launchSingleTop = true
                            restoreState = true
                        }
                    }
                )
            }

            composable(
                route = TransliaDestination.Search.route,
                arguments = listOf(
                    navArgument("query") {
                        type = NavType.StringType
                        defaultValue = ""
                        nullable = true
                    },
                    navArgument("direction") {
                        type = NavType.StringType
                        defaultValue = ""
                        nullable = true
                    }
                )
            ) { entry ->
                val initialQuery = entry.arguments?.getString("query").orEmpty()
                val rawDirection = entry.arguments?.getString("direction").orEmpty()
                val resolvedDirection = LanguageDirection.entries.firstOrNull {
                    it.name == rawDirection
                } ?: defaultDirection
                SearchScreen(
                    appContainer = appContainer,
                    defaultDirection = resolvedDirection,
                    initialQuery = initialQuery,
                    onOpenWord = { wordId ->
                        navController.navigate(TransliaDestination.WordDetail.createRoute(wordId))
                    }
                )
            }

            composable(TransliaDestination.Bookmarks.route) {
                BookmarksScreen(
                    appContainer = appContainer,
                    onOpenWord = { wordId ->
                        navController.navigate(TransliaDestination.WordDetail.createRoute(wordId))
                    },
                    onExploreSearch = {
                        navController.navigate("search") {
                            popUpTo(navController.graph.findStartDestination().id) {
                                saveState = true
                            }
                            launchSingleTop = true
                            restoreState = true
                        }
                    }
                )
            }

            composable(TransliaDestination.Practice.route) {
                PracticeScreen(
                    appContainer = appContainer,
                    onOpenWord = { wordId ->
                        navController.navigate(TransliaDestination.WordDetail.createRoute(wordId))
                    }
                )
            }

            composable(TransliaDestination.Settings.route) {
                SettingsScreen(appContainer = appContainer)
            }

            composable(
                route = TransliaDestination.WordDetail.route,
                arguments = listOf(navArgument("wordId") { type = NavType.IntType }),
                enterTransition = { slideInHorizontally { it / 4 } + fadeIn() },
                exitTransition = { fadeOut() },
                popEnterTransition = { fadeIn() },
                popExitTransition = { slideOutHorizontally { it / 4 } + fadeOut() }
            ) { entry ->
                val wordId = entry.arguments?.getInt("wordId") ?: return@composable
                WordDetailScreen(
                    wordId = wordId,
                    appContainer = appContainer,
                    onBack = { navController.popBackStack() },
                    onNavigateToWord = { targetId ->
                        navController.navigate(TransliaDestination.WordDetail.createRoute(targetId))
                    },
                    onSearchRelated = { query ->
                        navController.navigate(TransliaDestination.Search.createRoute(query))
                    }
                )
            }

            composable(
                route = TransliaDestination.CategoryWords.route,
                arguments = listOf(navArgument("categoryName") { type = NavType.StringType }),
                enterTransition = { slideInHorizontally { it / 4 } + fadeIn() },
                popExitTransition = { slideOutHorizontally { it / 4 } + fadeOut() }
            ) { entry ->
                val categoryName = entry.arguments?.getString("categoryName").orEmpty()
                CategoryWordsScreen(
                    categoryName = categoryName,
                    appContainer = appContainer,
                    onBack = { navController.popBackStack() },
                    onOpenWord = { wordId ->
                        navController.navigate(TransliaDestination.WordDetail.createRoute(wordId))
                    }
                )
            }
        }
    }
}
