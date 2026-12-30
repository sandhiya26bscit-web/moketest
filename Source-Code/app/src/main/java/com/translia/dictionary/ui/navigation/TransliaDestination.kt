package com.translia.dictionary.ui.navigation

import android.net.Uri
import com.translia.dictionary.domain.model.LanguageDirection
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.School
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.ui.graphics.vector.ImageVector

sealed class TransliaDestination(val route: String) {
    data object Splash : TransliaDestination("splash")
    data object Home : TransliaDestination("home")
    data object Search : TransliaDestination("search?query={query}&direction={direction}") {
        fun createRoute(
            query: String = "",
            direction: LanguageDirection? = null
        ): String {
            val encodedQuery = Uri.encode(query)
            val directionValue = direction?.name.orEmpty()
            return "search?query=$encodedQuery&direction=$directionValue"
        }
    }
    data object Bookmarks : TransliaDestination("bookmarks")
    data object Practice : TransliaDestination("practice")
    data object Settings : TransliaDestination("settings")
    data object WordDetail : TransliaDestination("word/{wordId}") {
        fun createRoute(wordId: Int): String = "word/$wordId"
    }
    data object CategoryWords : TransliaDestination("category/{categoryName}") {
        fun createRoute(categoryName: String): String =
            "category/${Uri.encode(categoryName)}"
    }
}

data class BottomNavItem(
    val route: String,
    val baseRoute: String,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
)

val transliBottomNavItems = listOf(
    BottomNavItem(
        route = TransliaDestination.Home.route,
        baseRoute = "home",
        label = "Home",
        selectedIcon = Icons.Rounded.Home,
        unselectedIcon = Icons.Outlined.Home
    ),
    BottomNavItem(
        route = "search",
        baseRoute = "search",
        label = "Search",
        selectedIcon = Icons.Rounded.Search,
        unselectedIcon = Icons.Outlined.Search
    ),
    BottomNavItem(
        route = TransliaDestination.Bookmarks.route,
        baseRoute = "bookmarks",
        label = "Saved",
        selectedIcon = Icons.Rounded.Bookmark,
        unselectedIcon = Icons.Outlined.BookmarkBorder
    ),
    BottomNavItem(
        route = TransliaDestination.Practice.route,
        baseRoute = "practice",
        label = "Practice",
        selectedIcon = Icons.Rounded.School,
        unselectedIcon = Icons.Outlined.School
    ),
    BottomNavItem(
        route = TransliaDestination.Settings.route,
        baseRoute = "settings",
        label = "Settings",
        selectedIcon = Icons.Rounded.Settings,
        unselectedIcon = Icons.Outlined.Settings
    )
)
