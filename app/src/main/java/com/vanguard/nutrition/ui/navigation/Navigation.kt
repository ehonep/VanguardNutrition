package com.vanguard.nutrition.ui.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.ui.graphics.vector.ImageVector

sealed class Screen(val route: String) {
    // Bottom nav screens
    data object Dashboard : Screen("dashboard")
    data object MealPlan : Screen("meal_plan")
    data object Progress : Screen("progress")
    data object Knowledge : Screen("knowledge")

    // Secondary screens
    data object Settings : Screen("settings")
    data object Onboarding : Screen("onboarding")
    data object FoodSearch : Screen("food_search")
    data object BarcodeScanner : Screen("barcode_scanner")
    data object RecipeDetail : Screen("recipe_detail/{recipeId}") {
        fun createRoute(recipeId: Long) = "recipe_detail/$recipeId"
    }
    data object MealDetail : Screen("meal_detail/{mealType}/{date}") {
        fun createRoute(mealType: String, date: String) = "meal_detail/$mealType/$date"
    }
    data object GroceryList : Screen("grocery_list")
    data object WeeklyReview : Screen("weekly_review")
    data object TopicDetail : Screen("topic_detail/{topicId}") {
        fun createRoute(topicId: String) = "topic_detail/$topicId"
    }
    data object SituationalHelp : Screen("situational_help")
    data object Fridge : Screen("fridge")
}

data class BottomNavItem(
    val screen: Screen,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
)

val bottomNavItems = listOf(
    BottomNavItem(
        screen = Screen.Dashboard,
        label = "Heute",
        selectedIcon = Icons.Filled.Home,
        unselectedIcon = Icons.Outlined.Home
    ),
    BottomNavItem(
        screen = Screen.MealPlan,
        label = "Plan",
        selectedIcon = Icons.Filled.Restaurant,
        unselectedIcon = Icons.Outlined.Restaurant
    ),
    BottomNavItem(
        screen = Screen.Progress,
        label = "Fortschritt",
        selectedIcon = Icons.Filled.TrendingUp,
        unselectedIcon = Icons.Outlined.TrendingUp
    ),
    BottomNavItem(
        screen = Screen.Knowledge,
        label = "Wissen",
        selectedIcon = Icons.Filled.MenuBook,
        unselectedIcon = Icons.Outlined.MenuBook
    )
)
