package com.vanguard.nutrition

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.compose.animation.*
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.lifecycleScope
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.*
import androidx.navigation.navArgument
import com.vanguard.nutrition.data.preferences.UserPreferences
import com.vanguard.nutrition.ui.navigation.*
import com.vanguard.nutrition.ui.screens.barcode.BarcodeScannerScreen
import com.vanguard.nutrition.ui.screens.dashboard.DashboardScreen
import com.vanguard.nutrition.ui.screens.foodsearch.FoodSearchScreen
import com.vanguard.nutrition.ui.screens.fridge.FridgeScreen
import com.vanguard.nutrition.ui.screens.grocerylist.GroceryListScreen
import com.vanguard.nutrition.ui.screens.knowledge.KnowledgeScreen
import com.vanguard.nutrition.ui.screens.mealplan.MealPlanScreen
import com.vanguard.nutrition.ui.screens.onboarding.OnboardingScreen
import com.vanguard.nutrition.ui.screens.progress.ProgressScreen
import com.vanguard.nutrition.ui.screens.recipedetail.RecipeDetailScreen
import com.vanguard.nutrition.ui.screens.settings.SettingsScreen
import com.vanguard.nutrition.ui.screens.situationalhelp.SituationalHelpScreen
import com.vanguard.nutrition.ui.screens.topicdetail.TopicDetailScreen
import com.vanguard.nutrition.ui.screens.weeklyreview.WeeklyReviewScreen
import com.vanguard.nutrition.ui.theme.*
import com.vanguard.nutrition.util.FoodDatabaseSeeder
import com.vanguard.nutrition.util.MealPlanGenerator
import com.vanguard.nutrition.util.RecipeDatabaseSeeder
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch
import javax.inject.Inject

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    @Inject lateinit var userPreferences: UserPreferences
    @Inject lateinit var foodDatabaseSeeder: FoodDatabaseSeeder
    @Inject lateinit var recipeDatabaseSeeder: RecipeDatabaseSeeder
    @Inject lateinit var mealPlanGenerator: MealPlanGenerator

    override fun onCreate(savedInstanceState: Bundle?) {
        installSplashScreen()
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        // Seed databases on first launch
        lifecycleScope.launch {
            foodDatabaseSeeder.seedIfEmpty()
            recipeDatabaseSeeder.seedIfEmpty()
        }

        setContent {
            val accentColorLong by userPreferences.accentColor.collectAsStateWithLifecycle(
                initialValue = 0xFFD4A941
            )
            val darkTheme by userPreferences.darkTheme.collectAsStateWithLifecycle(
                initialValue = true
            )
            val onboardingDone by userPreferences.onboardingCompleted.collectAsStateWithLifecycle(
                initialValue = false
            )

            VanguardNutritionTheme(
                accentColorLong = accentColorLong,
                useDarkTheme = darkTheme
            ) {
                val navController = rememberNavController()
                val currentBackStack by navController.currentBackStackEntryAsState()
                val currentRoute = currentBackStack?.destination?.route

                val showBottomBar = currentRoute in bottomNavItems.map { it.screen.route }
                val startDestination = if (onboardingDone) Screen.Dashboard.route else Screen.Onboarding.route

                Scaffold(
                    containerColor = MaterialTheme.colorScheme.background,
                    bottomBar = {
                        if (showBottomBar) {
                            NavigationBar(
                                containerColor = MaterialTheme.colorScheme.surface,
                                tonalElevation = 0.dp
                            ) {
                                bottomNavItems.forEach { item ->
                                    val isSelected = currentRoute == item.screen.route
                                    NavigationBarItem(
                                        selected = isSelected,
                                        onClick = {
                                            navController.navigate(item.screen.route) {
                                                popUpTo(navController.graph.findStartDestination().id) {
                                                    saveState = true
                                                }
                                                launchSingleTop = true
                                                restoreState = true
                                            }
                                        },
                                        icon = {
                                            Icon(
                                                imageVector = if (isSelected) item.selectedIcon else item.unselectedIcon,
                                                contentDescription = item.label,
                                                modifier = Modifier.size(if (isSelected) 28.dp else 24.dp)
                                            )
                                        },
                                        label = {
                                            Text(
                                                text = item.label,
                                                style = MaterialTheme.typography.labelSmall
                                            )
                                        },
                                        colors = NavigationBarItemDefaults.colors(
                                            selectedIconColor = MaterialTheme.colorScheme.primary,
                                            selectedTextColor = MaterialTheme.colorScheme.primary,
                                            unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                            unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                            indicatorColor = MaterialTheme.colorScheme.primaryContainer
                                        )
                                    )
                                }
                            }
                        }
                    }
                ) { innerPadding ->
                    NavHost(
                        navController = navController,
                        startDestination = startDestination,
                        modifier = Modifier.padding(innerPadding),
                        enterTransition = {
                            fadeIn(tween(280)) + slideInHorizontally(tween(280)) { it / 5 }
                        },
                        exitTransition = {
                            fadeOut(tween(200)) + slideOutHorizontally(tween(200)) { -it / 5 }
                        },
                        popEnterTransition = {
                            fadeIn(tween(280)) + slideInHorizontally(tween(280)) { -it / 5 }
                        },
                        popExitTransition = {
                            fadeOut(tween(200)) + slideOutHorizontally(tween(200)) { it / 5 }
                        }
                    ) {
                        // ═══════════════════════════════════════════════
                        // ONBOARDING
                        // ═══════════════════════════════════════════════
                        composable(Screen.Onboarding.route) {
                            OnboardingScreen(
                                onComplete = {
                                    navController.navigate(Screen.Dashboard.route) {
                                        popUpTo(Screen.Onboarding.route) { inclusive = true }
                                    }
                                }
                            )
                        }

                        // ═══════════════════════════════════════════════
                        // BOTTOM NAV — DASHBOARD
                        // ═══════════════════════════════════════════════
                        composable(Screen.Dashboard.route) {
                            DashboardScreen(
                                onNavigateToSettings = {
                                    navController.navigate(Screen.Settings.route)
                                },
                                onNavigateToFoodSearch = {
                                    navController.navigate(Screen.FoodSearch.route)
                                },
                                onNavigateToBarcode = {
                                    navController.navigate(Screen.BarcodeScanner.route)
                                },
                                onNavigateToSituationalHelp = {
                                    navController.navigate(Screen.SituationalHelp.route)
                                },
                                onNavigateToFridge = {
                                    navController.navigate(Screen.Fridge.route)
                                }
                            )
                        }

                        // ═══════════════════════════════════════════════
                        // BOTTOM NAV — MEAL PLAN
                        // ═══════════════════════════════════════════════
                        composable(Screen.MealPlan.route) {
                            MealPlanScreen(
                                onNavigateToRecipe = { recipeId ->
                                    navController.navigate(Screen.RecipeDetail.createRoute(recipeId))
                                },
                                onNavigateToGroceryList = {
                                    navController.navigate(Screen.GroceryList.route)
                                }
                            )
                        }

                        // ═══════════════════════════════════════════════
                        // BOTTOM NAV — PROGRESS
                        // ═══════════════════════════════════════════════
                        composable(Screen.Progress.route) {
                            ProgressScreen(
                                onNavigateToWeeklyReview = {
                                    navController.navigate(Screen.WeeklyReview.route)
                                }
                            )
                        }

                        // ═══════════════════════════════════════════════
                        // BOTTOM NAV — KNOWLEDGE
                        // ═══════════════════════════════════════════════
                        composable(Screen.Knowledge.route) {
                            KnowledgeScreen(
                                onNavigateToTopic = { topicId ->
                                    navController.navigate(Screen.TopicDetail.createRoute(topicId))
                                }
                            )
                        }

                        // ═══════════════════════════════════════════════
                        // SETTINGS
                        // ═══════════════════════════════════════════════
                        composable(Screen.Settings.route) {
                            SettingsScreen(
                                onNavigateBack = { navController.popBackStack() }
                            )
                        }

                        // ═══════════════════════════════════════════════
                        // FOOD SEARCH
                        // ═══════════════════════════════════════════════
                        composable(Screen.FoodSearch.route) {
                            FoodSearchScreen(
                                onNavigateBack = { navController.popBackStack() },
                                onNavigateToBarcode = {
                                    navController.navigate(Screen.BarcodeScanner.route)
                                }
                            )
                        }

                        // ═══════════════════════════════════════════════
                        // BARCODE SCANNER
                        // ═══════════════════════════════════════════════
                        composable(Screen.BarcodeScanner.route) {
                            BarcodeScannerScreen(
                                onNavigateBack = { navController.popBackStack() },
                                onFoodFound = { foodId ->
                                    navController.popBackStack()
                                    navController.navigate(Screen.FoodSearch.route)
                                }
                            )
                        }

                        // ═══════════════════════════════════════════════
                        // RECIPE DETAIL
                        // ═══════════════════════════════════════════════
                        composable(
                            route = Screen.RecipeDetail.route,
                            arguments = listOf(navArgument("recipeId") { type = NavType.LongType })
                        ) {
                            RecipeDetailScreen(
                                onNavigateBack = { navController.popBackStack() }
                            )
                        }

                        // ═══════════════════════════════════════════════
                        // GROCERY LIST
                        // ═══════════════════════════════════════════════
                        composable(Screen.GroceryList.route) {
                            GroceryListScreen(
                                onNavigateBack = { navController.popBackStack() }
                            )
                        }

                        // ═══════════════════════════════════════════════
                        // WEEKLY REVIEW
                        // ═══════════════════════════════════════════════
                        composable(Screen.WeeklyReview.route) {
                            WeeklyReviewScreen(
                                onNavigateBack = { navController.popBackStack() },
                                onGenerateWeekPlan = {
                                    lifecycleScope.launch {
                                        mealPlanGenerator.generateWeekPlan()
                                    }
                                }
                            )
                        }

                        // ═══════════════════════════════════════════════
                        // TOPIC DETAIL
                        // ═══════════════════════════════════════════════
                        composable(
                            route = Screen.TopicDetail.route,
                            arguments = listOf(navArgument("topicId") { type = NavType.StringType })
                        ) {
                            TopicDetailScreen(
                                onNavigateBack = { navController.popBackStack() }
                            )
                        }

                        // ═══════════════════════════════════════════════
                        // SITUATIONAL HELP (AI-COACHING)
                        // ═══════════════════════════════════════════════
                        composable(Screen.SituationalHelp.route) {
                            SituationalHelpScreen(
                                onNavigateBack = { navController.popBackStack() }
                            )
                        }

                        // ═══════════════════════════════════════════════
                        // FRIDGE MODE (KÜHLSCHRANK)
                        // ═══════════════════════════════════════════════
                        composable(Screen.Fridge.route) {
                            FridgeScreen(
                                onNavigateBack = { navController.popBackStack() },
                                onNavigateToRecipe = { recipeId ->
                                    navController.navigate(Screen.RecipeDetail.createRoute(recipeId))
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}
