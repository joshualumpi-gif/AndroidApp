package com.example.weather.ui.general

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.weather.data.GeneralItem
import com.example.weather.ui.fridge.AutoCompleteTextField // <--- WICHTIG: Import hinzugefügt
import com.example.weather.ui.fridge.CustomTextField
import com.example.weather.ui.fridge.LabelText
import com.example.weather.ui.fridge.GridDatePicker

@OptIn(ExperimentalLayoutApi::class, ExperimentalMaterial3Api::class)
@Composable
fun EditGeneralItemDialog(
    item: GeneralItem,
    existingCategories: List<String> = emptyList(),
    existingNames: List<String> = emptyList(), // <--- NEU: Liste der vorhandenen Namen
    onDismiss: () -> Unit,
    onSave: (GeneralItem) -> Unit,
    onDelete: (GeneralItem) -> Unit,
    onGlobalCategoryDelete: (String) -> Unit
) {
    var name by remember(item) { mutableStateOf(item.name) }
    var selectedCategories by remember(item) {
        mutableStateOf(
            item.category?.split(",")
                ?.map { it.trim() }
                ?.filter { it.isNotEmpty() }
                ?: emptyList()
        )
    }

    var quantity by remember(item) { mutableIntStateOf(if (item.quantity < 1) 1 else item.quantity) }
    var expiryDate by remember(item) { mutableStateOf(item.expiryDate) }
    // boughtDate entfernt (da "Eingefroren am" gelöscht wurde)

    var showCategoryDialog by remember { mutableStateOf(false) }

    Dialog(onDismissRequest = onDismiss) {
        Card(
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = Color(0xFF2C2C2E)),
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxHeight(0.9f)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                // HEADER
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        if (item.id == 0L) "Item hinzufügen" else "Bearbeiten",
                        style = MaterialTheme.typography.headlineSmall,
                        color = Color.White,
                        fontWeight = FontWeight.Bold
                    )
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Default.Close, null, tint = Color.Gray)
                    }
                }
                Divider(
                    color = Color.Gray.copy(0.3f),
                    modifier = Modifier.padding(vertical = 8.dp)
                )

                // SCROLLBARER INHALT
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .verticalScroll(rememberScrollState())
                ) {

                    // 1. NAME (Jetzt mit AutoComplete!)
                    LabelText("Name")
                    AutoCompleteTextField(
                        value = name,
                        onValueChange = { name = it },
                        placeholder = "Item",
                        suggestions = existingNames // <--- Liste übergeben
                    )
                    Spacer(Modifier.height(16.dp))

                    // 2. KATEGORIE
                    LabelText("Kategorien")
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(56.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .border(1.dp, Color.Gray, RoundedCornerShape(12.dp))
                            .clickable { showCategoryDialog = true }
                            .padding(horizontal = 16.dp),
                        contentAlignment = Alignment.CenterStart
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = if (selectedCategories.isNotEmpty())
                                    selectedCategories.joinToString(", ")
                                else "Keine Kategorie",
                                color = if (selectedCategories.isNotEmpty()) Color.White else Color.Gray,
                                style = MaterialTheme.typography.bodyLarge,
                                maxLines = 1
                            )
                            Icon(Icons.Default.ArrowDropDown, null, tint = Color.Gray)
                        }
                    }

                    Spacer(Modifier.height(16.dp))

                    // 3. MENGE
                    LabelText("Anzahl")
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .background(Color(0xFF3A3A3C), CircleShape)
                                .clickable { if (quantity > 1) quantity-- },
                            contentAlignment = Alignment.Center
                        ) {
                            Text("-", color = Color.White, fontSize = 24.sp, fontWeight = FontWeight.Bold)
                        }

                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier.width(80.dp)
                        ) {
                            Text(
                                text = quantity.toString(),
                                style = MaterialTheme.typography.headlineMedium,
                                color = Color.White,
                                fontWeight = FontWeight.Bold
                            )
                        }

                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .background(Color(0xFF3A3A3C), CircleShape)
                                .clickable { quantity++ },
                            contentAlignment = Alignment.Center
                        ) {
                            Text("+", color = Color.White, fontSize = 24.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                    Spacer(Modifier.height(16.dp))

                    // 4. DATUMSFELDER
                    LabelText("Haltbar bis")
                    GridDatePicker(
                        currentDateString = expiryDate,
                        onDateChanged = { expiryDate = it }
                    )
                }

                Spacer(Modifier.height(16.dp))

                // BUTTONS
                Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                    if (item.id != 0L) {
                        Button(
                            onClick = { onDelete(item) },
                            modifier = Modifier.weight(1f).height(50.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFE53935)),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Icon(Icons.Default.Delete, null)
                            Spacer(Modifier.width(8.dp))
                            Text("Löschen")
                        }
                    }

                    Button(
                        onClick = {
                            val autoIcon = EmojiLogic.determineIcon(name)
                            val categoriesString = selectedCategories.joinToString(",")

                            onSave(
                                item.copy(
                                    name = name,
                                    iconName = autoIcon,
                                    category = categoriesString,
                                    quantity = quantity,
                                    expiryDate = expiryDate,
                                    boughtDate = item.boughtDate // Altes Datum behalten
                                )
                            )
                        },
                        modifier = Modifier.weight(1f).height(50.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF007AFF)),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text("Speichern", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }

    if (showCategoryDialog) {
        CategorySelectionDialog(
            selectedCategories = selectedCategories,
            existingCategories = existingCategories,
            onCategoryDelete = { cat ->
                onGlobalCategoryDelete(cat)
                if (selectedCategories.contains(cat)) {
                    selectedCategories = selectedCategories - cat
                }
            },
            onCategoriesChanged = { newList -> selectedCategories = newList },
            onDismiss = { showCategoryDialog = false }
        )
    }
}

// ... CategorySelectionDialog bleibt gleich ...
// Der Rest der Datei (CategorySelectionDialog) ändert sich nicht.
// Achte darauf, dass er unten in der Datei stehen bleibt.
@OptIn(ExperimentalLayoutApi::class, ExperimentalMaterial3Api::class,
    androidx.compose.foundation.ExperimentalFoundationApi::class)
@Composable
fun CategorySelectionDialog(
    selectedCategories: List<String>,
    existingCategories: List<String>,
    onCategoryDelete: (String) -> Unit,
    onCategoriesChanged: (List<String>) -> Unit,
    onDismiss: () -> Unit
) {
    var newCategoryText by remember { mutableStateOf("") }
    var categoryToDelete by remember { mutableStateOf<String?>(null) }

    val defaultCategories = listOf(
        "Obst & Gemüse", "Kühlregal", "Fleisch & Fisch", "Vorrat",
        "Getränke", "Süßes & Snacks", "Drogerie", "Fertiggerichte"
    )

    val allCategoriesToShow = remember(existingCategories, selectedCategories) {
        (existingCategories + selectedCategories + defaultCategories)
            .map { it.trim() }
            .filter { it.isNotEmpty() }
            .distinct()
            .sorted()
    }

    Dialog(onDismissRequest = onDismiss) {
        Card(
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = Color(0xFF2C2C2E)),
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 300.dp, max = 500.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                // Header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        "Kategorien wählen",
                        style = MaterialTheme.typography.titleMedium,
                        color = Color.White,
                        fontWeight = FontWeight.Bold
                    )
                    TextButton(onClick = onDismiss) {
                        Text("Fertig", color = Color(0xFF007AFF), fontWeight = FontWeight.Bold)
                    }
                }

                Text(
                    "Tippen zum Wählen, lange drücken zum Löschen",
                    style = MaterialTheme.typography.labelSmall,
                    color = Color.Gray,
                    modifier = Modifier.padding(bottom = 8.dp)
                )

                Spacer(Modifier.height(8.dp))

                // Liste
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .verticalScroll(rememberScrollState())
                ) {
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        allCategoriesToShow.forEach { cat ->
                            val isSelected = selectedCategories.contains(cat)

                            Surface(
                                color = if (isSelected) Color(0xFF007AFF) else Color(0xFF3A3A3C),
                                contentColor = if (isSelected) Color.White else Color.LightGray,
                                shape = RoundedCornerShape(8.dp),
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .combinedClickable(
                                        onClick = {
                                            val newList = if (isSelected) {
                                                selectedCategories - cat
                                            } else {
                                                selectedCategories + cat
                                            }
                                            onCategoriesChanged(newList)
                                        },
                                        onLongClick = {
                                            categoryToDelete = cat
                                        }
                                    )
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    if (isSelected) {
                                        Icon(
                                            imageVector = Icons.Default.Check,
                                            contentDescription = null,
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Spacer(modifier = Modifier.width(6.dp))
                                    }
                                    Text(
                                        text = cat,
                                        style = MaterialTheme.typography.labelLarge
                                    )
                                }
                            }
                        }
                    }
                }

                Spacer(Modifier.height(16.dp))
                Divider(color = Color.Gray.copy(0.3f))
                Spacer(Modifier.height(16.dp))

                // Neue Kategorie
                Text("Neue erstellen:", style = MaterialTheme.typography.labelMedium, color = Color.Gray)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(modifier = Modifier.weight(1f)) {
                        CustomTextField(
                            value = newCategoryText,
                            onValueChange = { newCategoryText = it },
                            placeholder = "Name..."
                        )
                    }
                    Spacer(Modifier.width(8.dp))
                    IconButton(
                        onClick = {
                            if (newCategoryText.isNotBlank()) {
                                val newCat = newCategoryText.trim()
                                if (!selectedCategories.contains(newCat)) {
                                    onCategoriesChanged(selectedCategories + newCat)
                                }
                                newCategoryText = ""
                            }
                        },
                        modifier = Modifier
                            .background(Color(0xFF007AFF), CircleShape)
                            .size(48.dp)
                    ) {
                        Icon(Icons.Default.Add, contentDescription = "Add", tint = Color.White)
                    }
                }
            }
        }
    }

    // SICHERHEITSABFRAGE
    if (categoryToDelete != null) {
        AlertDialog(
            onDismissRequest = { categoryToDelete = null },
            title = { Text("Kategorie löschen?") },
            text = { Text("WARNUNG: \"$categoryToDelete\" wird aus ALLEN Items entfernt, die diese Kategorie nutzen.") },
            containerColor = Color(0xFF2C2C2E),
            titleContentColor = Color.White,
            textContentColor = Color.LightGray,
            confirmButton = {
                TextButton(
                    onClick = {
                        categoryToDelete?.let { cat ->
                            onCategoryDelete(cat)
                        }
                        categoryToDelete = null
                    }
                ) {
                    Text("Löschen", color = Color(0xFFE53935), fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { categoryToDelete = null }) {
                    Text("Abbrechen", color = Color.Gray)
                }
            }
        )
    }
}