package com.example.mypantry.ui

import androidx.compose.foundation.layout.fillMaxSize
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
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController


// defines the different screens in the app
sealed class Screen(
    val route: String,
    val title: String,
    val iconUnselected: ImageVector,
    val iconSelected: ImageVector
) {
    data object Planner : Screen("planner_screen", "Planner", Icons.Outlined.DateRange, Icons.Filled.DateRange)
    data object Recipes : Screen("recipe_list_screen", "Recipes", Icons.Outlined.MenuBook, Icons.Filled.MenuBook)
    data object Pantry : Screen("pantry_screen", "Pantry", Icons.Outlined.Inventory, Icons.Filled.Inventory)
    data object Log : Screen("log_screen", "Log", Icons.Outlined.History, Icons.Filled.History)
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
                    _root_ide_package_.com.example.mypantry.ui.screens.PlannerScreen(screen = Screen.Planner)
                }

                // defines the route for the Recipe List Screen
                composable(route = Screen.Recipes.route) {
                    _root_ide_package_.com.example.mypantry.ui.screens.RecipeListScreen(screen = Screen.Recipes)
                }

                // defines the route for the Pantry Screen
                composable(route = Screen.Pantry.route) {
                    _root_ide_package_.com.example.mypantry.ui.screens.PantryScreen(screen = Screen.Pantry)
                }

                // defines the route for the Log Screen
                composable(route = Screen.Log.route) {
                    _root_ide_package_.com.example.mypantry.ui.screens.LogScreen(screen = Screen.Log)
                }
            }
        }
    }
}

@Composable
fun MyPantryBottomAppBar(
    navController: NavController,
    modifier: Modifier = Modifier
){
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = navBackStackEntry?.destination

    NavigationBar(
        containerColor = MaterialTheme.colorScheme.primary,
    ){
        navItems.forEach { screen ->
            // check if the current screen is the selected screen
            val isSelected = currentDestination?.hierarchy?.any { it.route == screen.route} == true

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

@Preview
@Composable
fun MyPantryAppPreview(){
    MyPantryApp()
}