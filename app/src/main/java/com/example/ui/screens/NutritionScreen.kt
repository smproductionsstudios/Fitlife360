package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AddShoppingCart
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.BookmarkBorder
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.ShoppingCart
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.TabRowDefaults.SecondaryIndicator
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.FitLifeOptions
import com.example.data.Meal
import com.example.data.SavedMeal
import com.example.data.ShoppingItem
import com.example.data.UserProfile
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.FitLifeAsyncBanner
import com.example.ui.components.FitLifeCard
import com.example.ui.components.StatusPill
import com.example.ui.components.formatZar
import com.example.ui.theme.AmberContainer
import com.example.ui.theme.AmberWarning
import com.example.ui.theme.CharcoalElevated
import com.example.ui.theme.CrimsonError
import com.example.ui.theme.ElectricGreen
import com.example.ui.theme.ElectricGreenContainer
import com.example.ui.theme.HairlineBorder
import com.example.ui.theme.MistSecondary
import com.example.ui.theme.MonoFontFamily
import com.example.ui.theme.ObsidianBlack
import com.example.ui.theme.PureWhite
import com.example.ui.theme.SlateMuted

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NutritionScreen(
    profile: UserProfile,
    meals: List<Meal>,
    savedMeals: List<SavedMeal>,
    shoppingList: List<ShoppingItem>,
    onSaveMeal: (Meal) -> Unit,
    onRemoveSavedMeal: (String) -> Unit,
    onAddMealToShopping: (Meal) -> Unit,
    onAddCustomShoppingItem: (String, String, String, Double) -> Unit,
    onToggleShoppingItem: (String, Boolean) -> Unit,
    onDeleteShoppingItem: (String) -> Unit
) {
    var selectedTab by remember { mutableIntStateOf(0) }
    var selectedType by remember { mutableStateOf("All") }
    var hideAllergens by remember { mutableStateOf(false) }
    var activeMeal by remember { mutableStateOf<Meal?>(null) }

    var newItemName by remember { mutableStateOf("") }
    var newItemQty by remember { mutableStateOf("1 pack") }
    var newItemCost by remember { mutableStateOf("") }

    val savedIds = remember(savedMeals) { savedMeals.map { it.mealId }.toSet() }
    val filteredMeals = remember(meals, selectedType, hideAllergens, profile.allergies) {
        meals.filter { m ->
            val typeOk = selectedType == "All" || m.mealType == selectedType
            val allergenConflict = m.allergens.any { a -> profile.allergies.any { it.equals(a, ignoreCase = true) } }
            m.active && typeOk && (!hideAllergens || !allergenConflict)
        }
    }
    val totalZar = remember(shoppingList) { shoppingList.filter { !it.purchased }.sumOf { it.estimatedCostZar } }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianBlack)
    ) {
        Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)) {
            Text("Nutrition Centre", style = MaterialTheme.typography.displayMedium, color = PureWhite)
            Text("Affordable South African meals • Estimated values • ZAR budget list", style = MaterialTheme.typography.bodySmall, color = MistSecondary)
        }

        TabRow(
            selectedTabIndex = selectedTab,
            containerColor = ObsidianBlack,
            contentColor = ElectricGreen,
            indicator = { tabPositions ->
                SecondaryIndicator(
                    modifier = Modifier.tabIndicatorOffset(tabPositions[selectedTab]),
                    color = ElectricGreen
                )
            }
        ) {
            Tab(selected = selectedTab == 0, onClick = { selectedTab = 0 }, text = { Text("Meals") })
            Tab(selected = selectedTab == 1, onClick = { selectedTab = 1 }, text = { Text("Saved (${savedMeals.size})") })
            Tab(selected = selectedTab == 2, onClick = { selectedTab = 2 }, text = { Text("Shop (${shoppingList.size})") })
        }

        when (selectedTab) {
            0 -> {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    item {
                        Row(
                            modifier = Modifier.horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            FitLifeOptions.mealTypes.forEach { t ->
                                FilterChip(
                                    selected = selectedType == t,
                                    onClick = { selectedType = t },
                                    label = { Text(t) },
                                    colors = FilterChipDefaults.filterChipColors(
                                        containerColor = CharcoalElevated,
                                        labelColor = PureWhite,
                                        selectedContainerColor = ElectricGreen,
                                        selectedLabelColor = ObsidianBlack
                                    ),
                                    modifier = Modifier.heightIn(min = 48.dp)
                                )
                            }
                            if (profile.allergies.isNotEmpty()) {
                                FilterChip(
                                    selected = hideAllergens,
                                    onClick = { hideAllergens = !hideAllergens },
                                    label = { Text("Hide my allergens") },
                                    colors = FilterChipDefaults.filterChipColors(
                                        containerColor = AmberContainer,
                                        labelColor = AmberWarning,
                                        selectedContainerColor = ElectricGreen,
                                        selectedLabelColor = ObsidianBlack
                                    ),
                                    modifier = Modifier.heightIn(min = 48.dp)
                                )
                            }
                        }
                    }

                    items(filteredMeals, key = { it.id.ifBlank { it.title } }) { meal ->
                        val isSaved = meal.id in savedIds
                        val conflicts = meal.allergens.filter { a ->
                            profile.allergies.any { it.equals(a, ignoreCase = true) }
                        }
                        FitLifeCard(onClick = { activeMeal = meal }) {
                            Column {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(140.dp)
                                ) {
                                    FitLifeAsyncBanner(
                                        drawableRes = R.drawable.img_nutrition_sa_1798110262482,
                                        contentDescription = meal.title,
                                        modifier = Modifier.fillMaxSize()
                                    )
                                    Box(
                                        modifier = Modifier
                                            .fillMaxSize()
                                            .background(
                                                Brush.verticalGradient(
                                                    listOf(ObsidianBlack.copy(alpha = 0.1f), ObsidianBlack.copy(alpha = 0.86f))
                                                )
                                            )
                                    )
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(12.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                            StatusPill(text = meal.mealType.uppercase())
                                            if (meal.saAffordable) {
                                                StatusPill(
                                                    text = formatZar(meal.estimatedCostZar),
                                                    textColor = ObsidianBlack,
                                                    containerColor = ElectricGreen
                                                )
                                            }
                                        }
                                        IconButton(
                                            onClick = {
                                                if (isSaved) onRemoveSavedMeal(meal.id) else onSaveMeal(meal)
                                            }
                                        ) {
                                            Icon(
                                                if (isSaved) Icons.Rounded.Bookmark else Icons.Rounded.BookmarkBorder,
                                                contentDescription = if (isSaved) "Unsave meal" else "Save meal",
                                                tint = ElectricGreen
                                            )
                                        }
                                    }
                                }
                                Column(modifier = Modifier.padding(14.dp)) {
                                    Text(meal.title, style = MaterialTheme.typography.titleLarge, color = PureWhite)
                                    Spacer(Modifier.height(4.dp))
                                    Text(meal.description, style = MaterialTheme.typography.bodySmall, color = MistSecondary)
                                    Spacer(Modifier.height(10.dp))
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        MacroChip("${meal.calories} kcal")
                                        MacroChip("P ${meal.proteinG}g")
                                        MacroChip("C ${meal.carbsG}g")
                                        MacroChip("F ${meal.fatsG}g")
                                    }
                                    if (conflicts.isNotEmpty()) {
                                        Spacer(Modifier.height(8.dp))
                                        StatusPill(
                                            text = "ALLERGEN ALERT: ${conflicts.joinToString(", ")}",
                                            textColor = AmberWarning,
                                            containerColor = AmberContainer,
                                            icon = Icons.Rounded.WarningAmber
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            1 -> {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    if (savedMeals.isEmpty()) {
                        item {
                            EmptyStateCard(
                                icon = Icons.Rounded.BookmarkBorder,
                                title = "No saved meals yet",
                                message = "Bookmark your favourite South African recipes to build your weekly plan quickly.",
                                actionLabel = "Explore Meals",
                                onAction = { selectedTab = 0 }
                            )
                        }
                    } else {
                        items(savedMeals, key = { it.id }) { sm ->
                            FitLifeCard(containerColor = CharcoalElevated) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(14.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(sm.title, style = MaterialTheme.typography.titleSmall, color = PureWhite)
                                        Text(
                                            "${sm.mealType} • ~${sm.calories} kcal • P${sm.proteinG}g C${sm.carbsG}g F${sm.fatsG}g • ${formatZar(sm.estimatedCostZar)}",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MistSecondary
                                        )
                                    }
                                    IconButton(onClick = { onRemoveSavedMeal(sm.id) }) {
                                        Icon(Icons.Rounded.DeleteOutline, contentDescription = "Remove saved meal", tint = CrimsonError)
                                    }
                                }
                            }
                        }
                    }
                }
            }

            else -> {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    item {
                        FitLifeCard(containerColor = ElectricGreenContainer.copy(alpha = 0.55f), borderColor = ElectricGreen.copy(alpha = 0.35f)) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(16.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column {
                                    Text("Estimated Remaining Basket", style = MaterialTheme.typography.labelSmall, color = ElectricGreen)
                                    Text(
                                        formatZar(totalZar),
                                        style = MaterialTheme.typography.headlineLarge.copy(fontFamily = MonoFontFamily),
                                        color = PureWhite
                                    )
                                }
                                Icon(Icons.Rounded.ShoppingCart, contentDescription = null, tint = ElectricGreen, modifier = Modifier.size(28.dp))
                            }
                        }
                    }

                    item {
                        FitLifeCard(containerColor = CharcoalElevated) {
                            Column(
                                modifier = Modifier.padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text("Add Grocery Item", style = MaterialTheme.typography.titleSmall, color = PureWhite)
                                OutlinedTextField(
                                    value = newItemName,
                                    onValueChange = { newItemName = it },
                                    label = { Text("Item (e.g., Sugar beans 400g)") },
                                    singleLine = true,
                                    colors = OutlinedTextFieldDefaults.colors(
                                        focusedBorderColor = ElectricGreen,
                                        unfocusedBorderColor = HairlineBorder,
                                        focusedTextColor = PureWhite,
                                        unfocusedTextColor = PureWhite
                                    ),
                                    modifier = Modifier.fillMaxWidth()
                                )
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    OutlinedTextField(
                                        value = newItemQty,
                                        onValueChange = { newItemQty = it },
                                        label = { Text("Qty") },
                                        singleLine = true,
                                        colors = OutlinedTextFieldDefaults.colors(
                                            focusedBorderColor = ElectricGreen,
                                            unfocusedBorderColor = HairlineBorder,
                                            focusedTextColor = PureWhite,
                                            unfocusedTextColor = PureWhite
                                        ),
                                        modifier = Modifier.weight(1f)
                                    )
                                    OutlinedTextField(
                                        value = newItemCost,
                                        onValueChange = { newItemCost = it.filter { c -> c.isDigit() || c == '.' } },
                                        label = { Text("Est. ZAR") },
                                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                        singleLine = true,
                                        colors = OutlinedTextFieldDefaults.colors(
                                            focusedBorderColor = ElectricGreen,
                                            unfocusedBorderColor = HairlineBorder,
                                            focusedTextColor = PureWhite,
                                            unfocusedTextColor = PureWhite
                                        ),
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                                Button(
                                    onClick = {
                                        if (newItemName.isNotBlank()) {
                                            onAddCustomShoppingItem(
                                                newItemName,
                                                newItemQty.ifBlank { "1 unit" },
                                                "Groceries",
                                                newItemCost.toDoubleOrNull() ?: 0.0
                                            )
                                            newItemName = ""
                                            newItemCost = ""
                                        }
                                    },
                                    colors = ButtonDefaults.buttonColors(containerColor = ElectricGreen, contentColor = ObsidianBlack),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .heightIn(min = 48.dp)
                                        .testTag("add_shopping_item_button")
                                ) {
                                    Icon(Icons.Rounded.Add, contentDescription = null)
                                    Spacer(Modifier.width(6.dp))
                                    Text("Add to Shopping List")
                                }
                            }
                        }
                    }

                    if (shoppingList.isEmpty()) {
                        item {
                            EmptyStateCard(
                                icon = Icons.Rounded.ShoppingCart,
                                title = "Your basket is empty",
                                message = "Add items above or open any meal and tap Add Ingredients to build your grocery list."
                            )
                        }
                    } else {
                        items(shoppingList, key = { it.id }) { item ->
                            FitLifeCard(containerColor = if (item.purchased) ObsidianBlack else CharcoalElevated) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 8.dp, vertical = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Checkbox(
                                        checked = item.purchased,
                                        onCheckedChange = { onToggleShoppingItem(item.id, it) },
                                        colors = CheckboxDefaults.colors(
                                            checkedColor = ElectricGreen,
                                            checkmarkColor = ObsidianBlack,
                                            uncheckedColor = MistSecondary
                                        )
                                    )
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = item.name,
                                            style = MaterialTheme.typography.bodyLarge.copy(
                                                textDecoration = if (item.purchased) TextDecoration.LineThrough else TextDecoration.None
                                            ),
                                            color = if (item.purchased) SlateMuted else PureWhite
                                        )
                                        Text(
                                            text = "${item.quantity} • ${formatZar(item.estimatedCostZar)}" +
                                                if (item.sourceMealTitle.isNotBlank()) " • ${item.sourceMealTitle}" else "",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MistSecondary
                                        )
                                    }
                                    IconButton(onClick = { onDeleteShoppingItem(item.id) }) {
                                        Icon(Icons.Rounded.DeleteOutline, contentDescription = "Delete item", tint = CrimsonError)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    activeMeal?.let { meal ->
        val isSaved = meal.id in savedIds
        val conflicts = meal.allergens.filter { a -> profile.allergies.any { it.equals(a, ignoreCase = true) } }
        ModalBottomSheet(
            onDismissRequest = { activeMeal = null },
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
            containerColor = CharcoalElevated
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    StatusPill(text = "${meal.mealType} • ${meal.portionSize}")
                    Text(formatZar(meal.estimatedCostZar) + " est.", style = MaterialTheme.typography.labelMedium, color = ElectricGreen)
                }
                Text(meal.title, style = MaterialTheme.typography.headlineLarge, color = PureWhite)
                Text(meal.description, style = MaterialTheme.typography.bodyMedium, color = MistSecondary)

                if (conflicts.isNotEmpty()) {
                    Surface(
                        color = AmberContainer,
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, AmberWarning.copy(alpha = 0.5f))
                    ) {
                        Row(modifier = Modifier.padding(12.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Icon(Icons.Rounded.WarningAmber, contentDescription = null, tint = AmberWarning)
                            Text(
                                "Contains allergen(s) listed in your profile: ${conflicts.joinToString(", ")}. Substitute safely before preparing.",
                                style = MaterialTheme.typography.bodySmall,
                                color = PureWhite
                            )
                        }
                    }
                }

                Text("Estimated Nutrition (per serving)", style = MaterialTheme.typography.titleSmall, color = PureWhite)
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    MacroChip("${meal.calories} kcal", modifier = Modifier.weight(1f))
                    MacroChip("P ${meal.proteinG}g", modifier = Modifier.weight(1f))
                    MacroChip("C ${meal.carbsG}g", modifier = Modifier.weight(1f))
                    MacroChip("F ${meal.fatsG}g", modifier = Modifier.weight(1f))
                }

                Text("Ingredients", style = MaterialTheme.typography.titleMedium, color = PureWhite)
                meal.ingredients.forEach { ing ->
                    Text("•  $ing", style = MaterialTheme.typography.bodyMedium, color = PureWhite.copy(alpha = 0.9f))
                }

                Text("Preparation", style = MaterialTheme.typography.titleMedium, color = PureWhite)
                meal.preparation.forEachIndexed { idx, step ->
                    Text("${idx + 1}.  $step", style = MaterialTheme.typography.bodyMedium, color = MistSecondary)
                }

                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedButton(
                        onClick = {
                            if (isSaved) onRemoveSavedMeal(meal.id) else onSaveMeal(meal)
                        },
                        border = BorderStroke(1.dp, ElectricGreen),
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 52.dp)
                    ) {
                        Icon(if (isSaved) Icons.Rounded.Bookmark else Icons.Rounded.BookmarkBorder, contentDescription = null, tint = ElectricGreen)
                        Spacer(Modifier.width(6.dp))
                        Text(if (isSaved) "Saved" else "Save", color = ElectricGreen)
                    }
                    Button(
                        onClick = {
                            onAddMealToShopping(meal)
                            activeMeal = null
                            selectedTab = 2
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = ElectricGreen, contentColor = ObsidianBlack),
                        modifier = Modifier
                            .weight(1.4f)
                            .heightIn(min = 52.dp)
                    ) {
                        Icon(Icons.Rounded.AddShoppingCart, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Add to List", fontWeight = FontWeight.Bold)
                    }
                }
                Spacer(Modifier.height(20.dp))
            }
        }
    }
}

@Composable
private fun MacroChip(label: String, modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier,
        color = ObsidianBlack,
        shape = RoundedCornerShape(10.dp),
        border = BorderStroke(1.dp, HairlineBorder)
    ) {
        Box(modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp), contentAlignment = Alignment.Center) {
            Text(label, style = MaterialTheme.typography.labelMedium, color = PureWhite)
        }
    }
}
