package com.example.mypantry.ui.screens.recipeScreen

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.SizeTransform
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.rememberAsyncImagePainter
import com.example.mypantry.data.MyPantryRepository
import com.example.mypantry.data.model.Ingredient
import com.example.mypantry.data.model.Recipe
import com.example.mypantry.data.model.RecipeIngredient
import com.example.mypantry.data.model.RecipeIngredientWithDetails
import com.example.mypantry.ui.Screen
import com.example.mypantry.viewmodels.RecipeDetails
import com.example.mypantry.viewmodels.RecipeViewModel
import kotlin.math.roundToInt

// the main entry point for the recipe screen, manages navigation between list view and details view
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RecipeScreen(
    viewModel: RecipeViewModel = viewModel(factory = RecipeViewModel.Factory),
    screen: Screen
) {
    // collect the ui state from the view model
    val uiState by viewModel.uiState.collectAsState()

    // track the selected recipe ID
    var selectedRecipeID by remember { mutableIntStateOf(0) }

    // determine if we are in list or detail view
    val isDetailView = selectedRecipeID > 0

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(text = if (isDetailView) "Recipe Details" else screen.title) },
                navigationIcon = {
                    if (isDetailView) {
                        IconButton(onClick = {
                            selectedRecipeID = 0 // Navigate back to list
                        }) {
                            Icon(
                                Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = "Back to List"
                            )
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    titleContentColor = MaterialTheme.colorScheme.onPrimaryContainer
                )
            )
        }
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            if (uiState.isLoading) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator()
                }
            } else {
                AnimatedContent(
                    targetState = isDetailView,
                    transitionSpec = {
                        if (targetState) {
                            slideInHorizontally(initialOffsetX = { it }) + fadeIn() togetherWith
                                    slideOutHorizontally(targetOffsetX = { -it / 4 }) + fadeOut()
                        } else {
                            slideInHorizontally(initialOffsetX = { -it / 4 }) + fadeIn() togetherWith
                                    slideOutHorizontally(targetOffsetX = { it }) + fadeOut()
                        }.using(SizeTransform(clip = false))
                    },
                    label = "RecipeScreenTransition"
                ) { isDetail ->
                    if (isDetail) {
                        // detail view
                        RecipeDetailView(
                            details = uiState.selectedRecipeDetails,
                            onScalingFactorChange = viewModel::updateScalingFactor
                        )
                    } else {
                        // list view
                        RecipeListView(
                            recipes = uiState.allRecipes,
                            onRecipeClick = { recipeID ->
                                selectedRecipeID = recipeID
                                viewModel.selectRecipe(recipeID)
                            }
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun RecipeListView(
    recipes: List<Recipe>,
    onRecipeClick: (Int) -> Unit
) {
    var searchQuery by remember { mutableStateOf("") }
    var isSearching by remember { mutableStateOf(false) }

    Column(modifier = Modifier.fillMaxSize()) {
        // Search Bar Area
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shadowElevation = 4.dp
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                if (isSearching) {
                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = { searchQuery = it },
                        label = { Text("Search Recipes") },
                        leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                        trailingIcon = {
                            IconButton(onClick = {
                                searchQuery = ""
                                isSearching = false
                            }) {
                                Icon(Icons.Default.Close, contentDescription = "Close Search")
                            }
                        },
                        modifier = Modifier.weight(1f),
                        singleLine = true
                    )
                } else {
                    Text(
                        text = "Your Recipes",
                        style = MaterialTheme.typography.titleLarge
                    )
                    IconButton(onClick = { isSearching = true }) {
                        Icon(Icons.Default.Search, contentDescription = "Search Recipes")
                    }
                }
            }
        }

        // filtering logic
        val filteredRecipes = remember(recipes, searchQuery) {
            if (searchQuery.isBlank()) {
                recipes
            } else {
                recipes.filter {
                    it.name.contains(searchQuery, ignoreCase = true) ||
                            // Using notes as proxy for short description
                            it.notes.contains(searchQuery, ignoreCase = true)
                }
            }
        }

        // recipe list
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (filteredRecipes.isEmpty()) {
                item {
                    Box(
                        modifier = Modifier.fillMaxWidth().height(200.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = if (searchQuery.isBlank()) "No recipes saved yet." else "No recipes found matching \"$searchQuery\"",
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            } else {
                items(filteredRecipes) { recipe ->
                    RecipeCard(recipe = recipe, onClick = onRecipeClick)
                }
            }
        }
    }
}

@Composable
fun RecipeCard(
    recipe: Recipe,
    onClick: (Int) -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick(recipe.id) },
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
    ) {
        Row(modifier = Modifier.padding(12.dp)) {
            // placeholder image
            val painter = rememberAsyncImagePainter(model = recipe.imagePath)
            Image(
                painter = painter,
                contentDescription = recipe.name,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .size(96.dp)
                    .clip(RoundedCornerShape(8.dp))
            )

            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                // title
                Text(
                    text = recipe.name,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(4.dp))

                // short description
                Text(
                    text = recipe.recipeDescription,
                    style = MaterialTheme.typography.bodySmall,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f)
                )
                Spacer(modifier = Modifier.height(8.dp))

                // Cooking Time
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        Icons.Default.Timer,
                        contentDescription = "Cook Time",
                        modifier = Modifier.size(16.dp),
                        tint = MaterialTheme.colorScheme.secondary
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "${recipe.timeMinutes} mins",
                        style = MaterialTheme.typography.labelMedium
                    )
                }
                Spacer(modifier = Modifier.height(8.dp))

                // user notes
                Text(
                    text = recipe.notes,
                    style = MaterialTheme.typography.bodySmall,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f)
                )
            }
        }
    }
}

@Composable
fun RecipeDetailView(
    details: RecipeDetails,
    onScalingFactorChange: (Double) -> Unit
) {
    val recipe = details.recipe
    if (recipe == null) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text("Error: Recipe not found.")
        }
        return
    }

    //
    val currentServings =
        (recipe.baseServings.toDouble() * details.scalingFactor).roundToInt().coerceAtLeast(1)
    var servings by remember(details.scalingFactor) { mutableIntStateOf(currentServings) }

    //
    val maxServings = (recipe.baseServings * 4).coerceAtLeast(10)

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp)
    ) {
        item {
            // recipe image, optional
            val painter = rememberAsyncImagePainter(model = recipe.imagePath)
            Image(
                painter = painter,
                contentDescription = recipe.name,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(200.dp)
                    .clip(RoundedCornerShape(16.dp))
            )
            Spacer(modifier = Modifier.height(16.dp))

            // recipe title and quick info
            Text(
                text = recipe.name,
                style = MaterialTheme.typography.headlineLarge,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "Cook Time: ${recipe.timeMinutes} minutes",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.secondary
            )
            Spacer(modifier = Modifier.height(12.dp))

            // recipe description
            Text(
                text = recipe.recipeDescription,
                style = MaterialTheme.typography.bodyLarge
            )
            Spacer(modifier = Modifier.height(16.dp))

            // ingredient scaling slider
            Text(
                text = "Servings: ${servings.coerceAtLeast(1)}",
                style = MaterialTheme.typography.titleLarge
            )
            Spacer(modifier = Modifier.height(4.dp))

            Slider(
                value = servings.toFloat(),
                onValueChange = { newValue ->
                    servings = newValue.roundToInt().coerceAtLeast(1)
                    val newFactor = servings.toDouble() / recipe.baseServings.toDouble()
                    onScalingFactorChange(newFactor)
                },
                valueRange = 1f..maxServings.toFloat(),
                steps = maxServings - 2,
                modifier = Modifier.fillMaxWidth()
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "Base: ${recipe.baseServings}",
                    style = MaterialTheme.typography.labelSmall
                )
                Text(text = "Max: $maxServings", style = MaterialTheme.typography.labelSmall)
            }
            Spacer(modifier = Modifier.height(16.dp))
        }

        // recipe ingredients
        item {
            Text(
                text = "Ingredients",
                style = MaterialTheme.typography.headlineSmall,
                modifier = Modifier.padding(bottom = 8.dp)
            )
            details.scaledIngredients.forEach { ingredient ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = ingredient.ingredientName,
                        style = MaterialTheme.typography.bodyLarge
                    )
                    Text(
                        text = "${
                            if (ingredient.quantity % 1.0 == 0.0) {
                                ingredient.quantity.roundToInt()
                            } else {
                                String.format("%.2f", ingredient.quantity)
                            }
                        } ${ingredient.unit}",
                        style = MaterialTheme.typography.bodyLarge,
                        fontWeight = FontWeight.SemiBold
                    )
                }
                HorizontalDivider(Modifier.padding(vertical = 4.dp))
            }
            Spacer(modifier = Modifier.height(24.dp))
        }
        // recipe instructions
        item {
            Text(
                text = "Instructions",
                style = MaterialTheme.typography.headlineSmall,
                modifier = Modifier.padding(bottom = 8.dp)
            )
            recipe.steps.forEachIndexed { index, step ->
                Row(modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp)) {
                    Text(
                        text = "${index + 1}.",
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(end = 8.dp)
                    )
                    Text(
                        text = step,
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            }
            Spacer(modifier = Modifier.height(24.dp))
        }
        // recipe notes
        item {
            Text(
                text = "User Notes",
                style = MaterialTheme.typography.headlineSmall,
                modifier = Modifier.padding(bottom = 8.dp)
            )
            Text(
                text = if (recipe.notes.isNotBlank()) recipe.notes else "No specific notes provided.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f)
            )
            Spacer(modifier = Modifier.height(24.dp))
        }
        // quick add to meal plan button
//        item {
//            Button(
//                onClick = onAddToMealPlan,
//                modifier = Modifier.fillMaxWidth().padding(vertical = 16.dp)
//            ) {
//                Icon(Icons.Default.Add, contentDescription = null, Modifier.size(20.dp))
//                Spacer(Modifier.width(8.dp))
//                Text("Quick Add to Meal Planner")
//            }
//            Spacer(modifier = Modifier.height(50.dp)) // Extra space for bottom padding
//        }
    }
}

@Composable
fun CreateRecipeView(
    viewModel: RecipeViewModel = viewModel(factory = RecipeViewModel.Factory)
){

    // attributes for the new recipe
    var newRecipeName by remember {mutableStateOf("")}
    var newRecipeDescription by remember {mutableStateOf("")}
    var newRecipeSteps by remember {mutableStateOf(listOf<String>())}
    var newRecipeNotes by remember {mutableStateOf("")}
    var newRecipeImagePath by remember {mutableStateOf("")}
    var newRecipeBaseServings by remember { mutableIntStateOf(1) }
    var newRecipeTimeMinutes by remember { mutableIntStateOf(0) }

    // ingredients for the new recipe
    var newIngredients by remember { mutableStateOf(listOf<Ingredient>()) }
    var showPopup by remember { mutableStateOf(false) }

    // create a new recipe object
    val newRecipe: Recipe

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp)
    ) {
        item {
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = "Create a New Recipe",
                style = MaterialTheme.typography.headlineLarge
            )

            Spacer(modifier = Modifier.height(24.dp))


            Text(
                text = "Name",
                style = MaterialTheme.typography.titleMedium
            )

            TextField(
                value = newRecipeName,
                onValueChange = { newRecipeName = it },
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = "Description",
                style = MaterialTheme.typography.titleMedium
            )
            TextField(
                value = newRecipeDescription,
                onValueChange = { newRecipeDescription = it },
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(8.dp))

            // add ingredients
            Text(
                text = "Ingredients",
                style = MaterialTheme.typography.titleMedium
            )

            //
            Button(
                onClick = {
                    showPopup = true
                }
            ) {
                Text("Add Ingredient")
            }

            // display current ingredients
            newIngredients.forEach { i ->
                Text("- ${i.name}, ${i.quantity} ${i.unit}")
            }

            Spacer(modifier = Modifier.height(24.dp))

            //
            Button(
                modifier = Modifier.fillMaxWidth(),
                onClick = {
                    val recipe = Recipe(
                        name = newRecipeName,
                        recipeDescription = newRecipeDescription,
                        baseServings = newRecipeBaseServings,
                        timeMinutes = newRecipeTimeMinutes,
                        steps = newRecipeSteps,
                        notes = newRecipeNotes,
                        imagePath = newRecipeImagePath
                    )
                    viewModel.insertRecipe(recipe, newIngredients)
                }
            ) {
                Text("Save Recipe")
            }

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = "Steps",
                style = MaterialTheme.typography.titleMedium
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = "Notes",
                style = MaterialTheme.typography.titleMedium
            )
            TextField(
                value = newRecipeNotes,
                onValueChange = { newRecipeNotes = it },
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

@Preview(name = "1. Recipe List View", showBackground = true)
@Composable
fun RecipeScreenListPreview() {
    MaterialTheme {
        val recipes = listOf(
            Recipe(
                id = 1,
                name = "Fluffy Breakfast Pancakes",
                baseServings = 4,
                timeMinutes = 15,
                steps = emptyList<String>(), // Explicit type
                notes = "Quick and easy weekend treat.",
                imagePath = "https://placehold.co/100x100/F4A261/000000?text=Pancakes",
                recipeDescription = "A simple, light, and airy classic."
            ),
            Recipe(
                id = 2,
                name = "Spicy Chicken Chili",
                baseServings = 6,
                timeMinutes = 90,
                steps = emptyList<String>(), // Explicit type
                notes = "Great for cold nights, makes plenty of leftovers.",
                imagePath = "https://placehold.co/100x100/E76F51/FFFFFF?text=Chili",
                recipeDescription = "Hearty chili with chicken and beans."
            ),
            Recipe(
                id = 3,
                name = "Garlic Butter Shrimp Pasta",
                baseServings = 2,
                timeMinutes = 20,
                steps = emptyList<String>(), // Explicit type
                notes = "Dinner is ready in 20 minutes!",
                imagePath = "https://placehold.co/100x100/2A9D8F/FFFFFF?text=Shrimp",
                recipeDescription = "Fast, fresh, and flavorful pasta dish."
            )
        )
        // Directly call the list view component
        RecipeListView(
            recipes = recipes,
            onRecipeClick = { /* Click action disabled for preview */ }
        )
    }
}

@Preview(name = "2. Recipe Detail View", showBackground = true)
@Composable
fun RecipeScreenDetailPreview() {
    MaterialTheme {
        val recipePreview = Recipe(
            id = 1,
            name = "Fluffy Breakfast Pancakes",
            baseServings = 4,
            timeMinutes = 15,
            steps = listOf(
                "Mix dry ingredients (flour, sugar, baking powder).",
                "Whisk wet ingredients (egg, milk, melted butter).",
                "Combine wet and dry gently until just mixed.",
                "Cook 1/4 cup portions on a hot griddle until golden brown."
            ),
            notes = "Serve with fresh berries and maple syrup. The batter should be slightly lumpy!",
            imagePath = "https://placehold.co/400x200/F4A261/000000?text=Pancakes+Detail",
            recipeDescription = "A timeless recipe for light, airy, and fluffy pancakes. Perfect served with maple syrup and fresh berries."
        )

        // Define the scaling factor within the preview scope
        val scaledFactor = 1.5

        // Construct the list of ingredients using the Mock class and the scaledFactor
        val ingredients = listOf(
            RecipeIngredientWithDetails(ingredientName = "All-Purpose Flour", quantity = 250.0 * scaledFactor, unit = "g", recipeID = recipePreview.id, ingredientID = 1),
            RecipeIngredientWithDetails(ingredientName = "Granulated Sugar", quantity = 30.0 * scaledFactor, unit = "g", recipeID = recipePreview.id, ingredientID = 2),
            RecipeIngredientWithDetails(ingredientName = "Eggs", quantity = 2.0 * scaledFactor, unit = "unit", recipeID = recipePreview.id, ingredientID = 3),
            RecipeIngredientWithDetails(ingredientName = "Milk", quantity = 300.0 * scaledFactor, unit = "ml", recipeID = recipePreview.id, ingredientID = 4),
        )

        // Mock Recipe Details object
        val mockDetails = RecipeDetails(
            recipe = recipePreview,
            scaledIngredients = ingredients,
            scalingFactor = scaledFactor
        )

        // Directly call the detail view component
        RecipeDetailView(
            details = mockDetails,
            onScalingFactorChange = { /* Slider change disabled for preview */ }
        )
    }
}

@Preview
@Composable
fun RecipeCreationPreview(){
    MaterialTheme {
        CreateRecipeView()
    }
}