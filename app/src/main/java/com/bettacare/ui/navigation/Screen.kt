package com.bettacare.ui.navigation

sealed class Screen(val route: String) {
    object Home : Screen("home")
    object Explore : Screen("explore")
    object FishDetail : Screen("fish_detail/{fishId}") {
        fun createRoute(fishId: String) = "fish_detail/$fishId"
    }
    object Education : Screen("education")
    object Collection : Screen("collection")
    object Profile : Screen("profile")
}

sealed class BottomNavItem(val route: String, val title: String, val icon: String) {
    object Home : BottomNavItem(Screen.Home.route, "Beranda", "🏠")
    object Explore : BottomNavItem(Screen.Explore.route, "Eksplor", "⊞")
    object Education : BottomNavItem(Screen.Education.route, "Edukasi", "📖")
    object Collection : BottomNavItem(Screen.Collection.route, "Koleksi", "♡")
}

