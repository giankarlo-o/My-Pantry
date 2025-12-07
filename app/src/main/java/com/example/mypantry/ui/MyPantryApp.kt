package com.example.mypantry.ui

import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons


import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Inventory
import androidx.compose.material.icons.filled.MenuBook

import androidx.compose.material.icons.outlined.DateRange
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.MenuBook
import androidx.compose.material.icons.outlined.Inventory
import androidx.compose.material3.Button

import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.mypantry.ui.screens.LogScreen
import com.example.mypantry.ui.screens.PantryScreen
import com.example.mypantry.ui.screens.PlannerScreen
import com.example.mypantry.ui.screens.RecipeScreen


// defines the different screens in the app
sealed class Screen(
    val route: String,
    val title: String,
    val iconUnselected: ImageVector,
    val iconSelected: ImageVector
) {
    data object Planner :
        Screen("planner_screen", "Planner", Icons.Outlined.DateRange, Icons.Filled.DateRange)

    data object Recipes :
        Screen("recipe_screen", "Recipes", Icons.Outlined.MenuBook, Icons.Filled.MenuBook)

    data object Pantry :
        Screen("pantry_screen", "Pantry", Icons.Outlined.Inventory, Icons.Filled.Inventory)

    data object Log : Screen("log_screen", "Log", Icons.Outlined.History, Icons.Filled.History)
    data object RecipeDetail : Screen(
        "recipe_detail_view/{recipeId}",
        "Recipe Detail",
        Icons.Outlined.MenuBook,
        Icons.Filled.MenuBook
    ) {
        // Helper function to create the actual path
        fun createRoute(recipeId: Int) = "recipe_detail_view/$recipeId"
    }
}

// list of all the screens in the bottom app bar
val navItems = listOf(
    Screen.Planner,
    Screen.Recipes,
    Screen.Pantry,
    Screen.Log
)

// theme for the app
@Composable
fun MyPantryAppTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = lightColorScheme(
            primary = Color(0xFF1E88E5),
            onPrimary = Color.White,
            surface = Color(0xFFF0F0F0)
        ),
        content = content
    )
}

// main app composable function
@Composable
fun MyPantryApp() {
    // initializes the NavController that manages the navigation between the screens
    val navController = rememberNavController()

    MyPantryAppTheme {
        // provides structure for the main screens
        Scaffold(
            modifier = Modifier.fillMaxSize(),
            bottomBar = {
                // pass the navController to the MyPantryBottomAppBar composable
                MyPantryBottomAppBar(navController = navController)
            }
        ) { innerPadding ->
            // manages the navigation between the screens
            NavHost(
                navController = navController,
                startDestination = Screen.Planner.route,
                modifier = Modifier.padding(innerPadding)
            ) {
                // defines the route for the Planner Screen
                composable(route = Screen.Planner.route) {
                    PlannerScreen(screen = Screen.Planner)
                }

                // defines the route for the Recipe List Screen
                composable(route = Screen.Recipes.route) {
                    RecipeScreen(screen = Screen.Recipes)
                }

                // defines the route for the Pantry Screen
                composable(route = Screen.Pantry.route) {
                    PantryScreen(screen = Screen.Pantry)
                }

                // defines the route for the Log Screen
                composable(route = Screen.Log.route) {
                    LogScreen(screen = Screen.Log)
                }

                //
                composable(
                    route = Screen.RecipeDetail.route,
                    arguments = listOf(navArgument("recipeID") { type = NavType.IntType }),
                    enterTransition = {
                        slideIntoContainer(
                            towards = AnimatedContentTransitionScope.SlideDirection.Start,
                            animationSpec = tween(500)
                        )
                    },
                    exitTransition = {
                        slideOutOfContainer(
                            towards = AnimatedContentTransitionScope.SlideDirection.Start,
                            animationSpec = tween(500)
                        )
                    },
                    popEnterTransition = {
                        slideIntoContainer(
                            towards = AnimatedContentTransitionScope.SlideDirection.End,
                            animationSpec = tween(500)
                        )
                    },
                    popExitTransition = {
                        slideOutOfContainer(
                            towards = AnimatedContentTransitionScope.SlideDirection.End,
                            animationSpec = tween(500)
                        )
                    },
                ) { backStackEntry ->
                    val recipeId = backStackEntry.arguments?.getInt("recipeId")
                    RecipeDetailView(recipeId = recipeId ?: 0)
                }
            }
        }
    }
}

@Composable
fun MyPantryBottomAppBar(
    navController: NavController,
    modifier: Modifier = Modifier
) {
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = navBackStackEntry?.destination

    NavigationBar(
        containerColor = MaterialTheme.colorScheme.primary,
    ) {
        navItems.forEach { screen ->
            // check if the current screen is the selected screen
            val isSelected = currentDestination?.hierarchy?.any {
                it.route?.substringBefore('/') == screen.route.substringBefore('/')
            } == true

            val iconToDisplay = if (isSelected) screen.iconSelected else screen.iconUnselected

            NavigationBarItem(
                icon = {
                    Icon(
                        imageVector = iconToDisplay,
                        contentDescription = screen.title,
                        modifier = Modifier.size(24.dp)
                    )
                },
                label = { Text(screen.title, fontSize = 10.sp) },
                selected = isSelected,
                onClick = {
                    // navigate to the selected screen
                    navController.navigate(screen.route) {
                        // pop up to the start destination of the graph to avoid building up a large stack of destinations on the back stack
                        popUpTo(navController.graph.findStartDestination().id) {
                            saveState = true
                        }
                        // avoid multiple copies of the same destination when reselecting the same item
                        launchSingleTop = true
                        // restore state when reselecting a previously selected item
                        restoreState = true
                    }
                },
                colors = NavigationBarItemDefaults.colors(
                    // color of the icon when it is not selected
                    unselectedIconColor = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.7f),
                    unselectedTextColor = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.7f),

                    // color of the icon when it is selected
                    selectedIconColor = MaterialTheme.colorScheme.onPrimary,
                    selectedTextColor = MaterialTheme.colorScheme.onPrimary,

                    // color of the indicator when the item is selected
                    indicatorColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.2f),
                )
            )
        }
    }
}


@Composable
fun PlannerScreen(screen: Screen) {
    ScreenStub(screen.title, MaterialTheme.colorScheme.primary.copy(alpha = 0.1f))
}

@Composable
fun PantryScreen(screen: Screen) {
    ScreenStub(screen.title, MaterialTheme.colorScheme.primary.copy(alpha = 0.2f))
}

@Composable
fun LogScreen(screen: Screen) {
    ScreenStub(screen.title, MaterialTheme.colorScheme.primary.copy(alpha = 0.3f))
}

@Composable
fun RecipeScreen(navController: NavController, screen: Screen) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.15f))
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = screen.title,
            style = MaterialTheme.typography.headlineMedium,
            color = MaterialTheme.colorScheme.onSurface
        )
        Text(
            text = "Click a recipe card to view details",
            style = MaterialTheme.typography.bodyMedium,
            modifier = Modifier.padding(top = 8.dp, bottom = 16.dp)
        )
        Button(
            onClick = {
                // Navigate to the detail screen, passing a sample recipeId (e.g., 101)
                navController.navigate(Screen.RecipeDetail.createRoute(101))
            },
            modifier = Modifier.fillMaxWidth(0.6f)
        ) {
            Text("View Sample Recipe 101")
        }
    }
}

@Composable
fun RecipeDetailView(recipeId: Int) {
    ScreenStub("Recipe Detail", MaterialTheme.colorScheme.surface) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = "Recipe ID: $recipeId",
                style = MaterialTheme.typography.headlineSmall,
                color = MaterialTheme.colorScheme.primary
            )
            Text(
                text = "This screen uses a slide-in/out transition.",
                style = MaterialTheme.typography.bodyMedium,
                modifier = Modifier.padding(top = 8.dp)
            )
        }
    }
}

@Composable
fun ScreenStub(title: String, color: Color, content: @Composable () -> Unit = {}) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(color),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.headlineLarge,
                color = MaterialTheme.colorScheme.onBackground
            )
            content()
        }
    }
}