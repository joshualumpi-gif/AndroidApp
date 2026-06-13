package com.example.weather.ui.fridge

import android.icu.util.Calendar
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.example.weather.data.FlourItem
import com.example.weather.data.FridgeItem
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import com.example.weather.data.SpiceItem


// Enum für den Modus-Wechsel
enum class ItemMode { FRIDGE, FLOUR, SPICE }

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun EditFridgeItemDialog(
    item: FridgeItem,
    onDismiss: () -> Unit,
    onSaveFridge: (FridgeItem) -> Unit,
    onSaveFlour: (FlourItem) -> Unit,
    onSaveSpice: (SpiceItem) -> Unit,
    onDelete: () -> Unit,
    showTabs: Boolean = true,
    existingFridgeNames: List<String> = emptyList(),
    existingSpiceNames: List<String> = emptyList()
) {
    val isNewItem = item.id == 0
    var currentMode by remember { mutableStateOf(ItemMode.FRIDGE) }

    Dialog(onDismissRequest = onDismiss) {
        Card(
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = Color(0xFF2C2C2E)),
            elevation = CardDefaults.cardElevation(8.dp),
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxHeight(0.95f)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp)
            ) {
                // --- HEADER ---
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (isNewItem) "Neues Element" else "Bearbeiten",
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                    IconButton(onClick = onDismiss) {
                        Icon(
                            Icons.Default.Close,
                            contentDescription = "Schließen",
                            tint = Color.Gray
                        )
                    }
                }

                Divider(
                    color = Color.Gray.copy(alpha = 0.3f),
                    modifier = Modifier.padding(vertical = 8.dp)
                )

                // --- TAB SWITCHER (Nur bei neuem Item) ---
                if (isNewItem && showTabs) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 16.dp)
                            .background(Color(0xFF1C1C1E), RoundedCornerShape(12.dp))
                            .padding(4.dp),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        TabButton(
                            text = "Kühlschrank",
                            isSelected = currentMode == ItemMode.FRIDGE,
                            onClick = { currentMode = ItemMode.FRIDGE },
                            modifier = Modifier.weight(1f)
                        )
                        TabButton(
                            text = "Mehl",
                            isSelected = currentMode == ItemMode.FLOUR,
                            onClick = { currentMode = ItemMode.FLOUR },
                            modifier = Modifier.weight(1f)
                        )
                        TabButton(
                            text = "Gewürze",
                            isSelected = currentMode == ItemMode.SPICE,
                            onClick = { currentMode = ItemMode.SPICE },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }

                // --- CONTENT AREA ---
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .verticalScroll(rememberScrollState())
                ) {
                    when (currentMode) {
                        ItemMode.FRIDGE -> FridgeFormContent(
                            initialItem = item,
                            isNewItem = isNewItem,
                            onSave = onSaveFridge,
                            onDelete = onDelete,
                            existingNames = existingFridgeNames
                        )

                        ItemMode.FLOUR -> FlourFormContent(onSaveFlour)
                        ItemMode.SPICE -> SpiceFormContent(
                            onSave = onSaveSpice,
                            existingNames = existingSpiceNames
                        )
                    }
                }
            }
        }
    }
}

// ----------------------------------------------------------------
// 1. KÜHLSCHRANK FORMULAR
// ----------------------------------------------------------------
@OptIn(ExperimentalLayoutApi::class, ExperimentalMaterial3Api::class)
@Composable
fun FridgeFormContent(
    initialItem: FridgeItem,
    isNewItem: Boolean,
    onSave: (FridgeItem) -> Unit,
    onDelete: () -> Unit,
    existingNames: List<String>
) {
    var name by remember(initialItem) { mutableStateOf(initialItem.name) }
    var quantity by remember(initialItem) { mutableIntStateOf(initialItem.quantity) }
    var fridgeId by remember(initialItem) { mutableIntStateOf(initialItem.fridgeId) }
    var currentBoxIdSelection by remember(initialItem) { mutableIntStateOf(initialItem.box) }
    var deadline by remember(initialItem) { mutableStateOf(initialItem.deadline) }
    var dateBought by remember(initialItem) { mutableStateOf(initialItem.dateBought) }
    var forHowMany by remember(initialItem) { mutableIntStateOf(initialItem.forHowMany) }
    val availableTypes =
        listOf("Fertig-G.", "Gemüse", "Fleisch", "Fisch", "Beilagen", "Kuchen", "Roh")
    var selectedTypes by remember(initialItem) { mutableStateOf(initialItem.type.toSet()) }

    LabelText("Name")
    AutoCompleteTextField(
        value = name,
        onValueChange = { name = it },
        placeholder = "Produktname",
        suggestions = existingNames
    )
    Spacer(Modifier.height(16.dp))

    LabelText("Anzahl")
    Row(verticalAlignment = Alignment.CenterVertically) {
        CircleButton("-") { if (quantity > 1) quantity-- }
        Text(
            text = quantity.toString(),
            style = MaterialTheme.typography.headlineSmall,
            color = Color.White,
            modifier = Modifier.padding(horizontal = 24.dp)
        )
        CircleButton("+") { quantity++ }
    }
    Spacer(Modifier.height(16.dp))

    LabelText("Kühlschrank")
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        SelectionChip(selected = fridgeId == 1, label = "Alt", onClick = { fridgeId = 1 })
        SelectionChip(selected = fridgeId == 2, label = "Neu", onClick = { fridgeId = 2 })
    }
    Spacer(Modifier.height(16.dp))

    LabelText("Fach")
    Column {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            (1..4).forEach { id ->
                CompactChip(
                    selected = currentBoxIdSelection == id,
                    label = "$id",
                    onClick = { currentBoxIdSelection = id })
            }
        }
        Spacer(Modifier.height(8.dp))
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            (5..8).forEach { id ->
                CompactChip(
                    selected = currentBoxIdSelection == id,
                    label = "$id",
                    onClick = { currentBoxIdSelection = id })
            }
        }
    }
    Spacer(Modifier.height(16.dp))

    LabelText("Haltbarkeit (Deadline)")
    GridDatePicker(currentDateString = deadline, onDateChanged = { deadline = it })
    Spacer(Modifier.height(16.dp))

    LabelText("Eingefroren am")
    GridDatePicker(currentDateString = dateBought, onDateChanged = { dateBought = it })
    Spacer(Modifier.height(16.dp))

    LabelText("Für Wieviele?")
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        (0..4).forEach { num ->
            CompactChip(
                selected = forHowMany == num,
                label = "$num",
                onClick = { forHowMany = num })
        }
    }
    Spacer(Modifier.height(16.dp))

    LabelText("Typ")
    FlowRow(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        availableTypes.forEach { typeOption ->
            val isSelected = typeOption in selectedTypes
            FilterChip(
                selected = isSelected,
                onClick = {
                    selectedTypes =
                        if (isSelected) selectedTypes - typeOption else selectedTypes + typeOption
                },
                label = { Text(typeOption) },
                colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = Color(
                        0xFFD4E3E8
                    ),
                    selectedLabelColor = Color.Black,
                    containerColor = Color.Transparent,
                    labelColor = Color.Gray
                ),
                border = FilterChipDefaults.filterChipBorder(
                    enabled = true,
                    selected = isSelected,
                    borderColor = Color.Gray,
                    selectedBorderColor = Color.Transparent
                )
            )
        }
    }

    Spacer(Modifier.height(24.dp))

    ActionButtons(
        isNewItem = isNewItem,
        quantity = quantity,
        onDelete = onDelete,
        onSave = {
            val updatedItem = initialItem.copy(
                name = name,
                fridgeId = fridgeId,
                box = currentBoxIdSelection,
                quantity = quantity,
                forHowMany = forHowMany,
                deadline = deadline,
                dateBought = dateBought,
                type = selectedTypes.toList()
            )
            onSave(updatedItem)
        }
    )
}

// ----------------------------------------------------------------
// 2. MEHL FORMULAR (Mit GridDatePicker)
// ----------------------------------------------------------------
@OptIn(ExperimentalLayoutApi::class, ExperimentalMaterial3Api::class)
@Composable
fun FlourFormContent(
    onSave: (FlourItem) -> Unit
) {
    // --- DATEN DEFINITION ---
    val flourOptions = remember {
        mapOf(
            "Dinkel" to listOf("630", "Vollkorn"),
            "Roggen" to listOf("997", "Vollkorn"),
            "Weizen" to listOf("405", "550", "1050", "Vollkorn"),
            "Pizza" to emptyList()
        )
    }

    var selectedCategory by remember { mutableStateOf("Dinkel") }
    var selectedType by remember { mutableStateOf("630") }
    var weightText by remember { mutableStateOf("1.0") }
    var quantity by remember { mutableIntStateOf(1) }
    var expiryDate by remember { mutableStateOf<String?>(null) }

    LabelText("Mehlart")
    FlowRow(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        flourOptions.keys.forEach { category ->
            val isSelected = (category == selectedCategory)
            FilterChip(
                selected = isSelected,
                onClick = {
                    selectedCategory = category; selectedType =
                    flourOptions[category]?.firstOrNull() ?: ""
                },
                label = { Text(category) },
                colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = Color(
                        0xFFD4E3E8
                    ),
                    selectedLabelColor = Color.Black,
                    containerColor = Color.Transparent,
                    labelColor = Color.LightGray
                ),
                border = FilterChipDefaults.filterChipBorder(
                    enabled = true,
                    selected = isSelected,
                    borderColor = Color.Gray,
                    selectedBorderColor = Color.Transparent
                )
            )
        }
    }

    Spacer(Modifier.height(16.dp))

    val availableTypes = flourOptions[selectedCategory] ?: emptyList()
    if (availableTypes.isNotEmpty()) {
        LabelText("Typ / Sorte")
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            availableTypes.forEach { type ->
                val isSelected = (type == selectedType)
                FilterChip(
                    selected = isSelected,
                    onClick = { selectedType = type },
                    label = { Text(type) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = Color(
                            0xFF90CAF9
                        ),
                        selectedLabelColor = Color.Black,
                        containerColor = Color.Transparent,
                        labelColor = Color.LightGray
                    ),
                    border = FilterChipDefaults.filterChipBorder(
                        enabled = true,
                        selected = isSelected,
                        borderColor = Color.Gray,
                        selectedBorderColor = Color.Transparent
                    )
                )
            }
        }
        Spacer(Modifier.height(16.dp))
    }

    LabelText("Gewicht")
    WeightInputControl(weightText = weightText, onWeightChange = { weightText = it })
    Spacer(Modifier.height(16.dp))

    LabelText("Anzahl Packungen")
    Row(verticalAlignment = Alignment.CenterVertically) {
        CircleButton("-") { if (quantity > 1) quantity-- }
        Text(
            text = quantity.toString(),
            style = MaterialTheme.typography.headlineSmall,
            color = Color.White,
            modifier = Modifier.padding(horizontal = 24.dp)
        )
        CircleButton("+") { quantity++ }
    }
    Spacer(Modifier.height(16.dp))

    LabelText("Mindesthaltbarkeitsdatum")
    GridDatePicker(currentDateString = expiryDate, onDateChanged = { expiryDate = it })

    Spacer(Modifier.height(24.dp))

    Button(
        onClick = {
            val rawWeight = weightText.toDoubleOrNull() ?: 0.0
            val weight = rawWeight.coerceAtLeast(0.1)
            val fullName = "$selectedCategory $selectedType".trim()
            val newItem = FlourItem(
                id = 0,
                name = fullName,
                weightInKg = weight,
                expiryDate = expiryDate,
                quantity = quantity
            )
            onSave(newItem)
        },
        modifier = Modifier
            .fillMaxWidth()
            .height(50.dp),
        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF007AFF)),
        shape = RoundedCornerShape(12.dp)
    ) { Text("Mehl hinzufügen", fontWeight = FontWeight.Bold) }
}

// ----------------------------------------------------------------
// HELPER COMPONENTS
// ----------------------------------------------------------------

@Composable
fun TabButton(
    text: String,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(8.dp))
            .background(if (isSelected) Color(0xFF48484A) else Color.Transparent)
            .clickable(onClick = onClick)
            .padding(vertical = 8.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            color = if (isSelected) Color.White else Color.Gray,
            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
        )
    }
}

@Composable
fun ActionButtons(isNewItem: Boolean, quantity: Int, onDelete: () -> Unit, onSave: () -> Unit) {
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
        if (isNewItem) {
            Button(
                onClick = onSave,
                modifier = Modifier
                    .weight(1f)
                    .height(50.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF007AFF)),
                shape = RoundedCornerShape(12.dp)
            ) { Text("Hinzufügen", fontWeight = FontWeight.Bold) }
        } else {
            Button(
                onClick = onDelete,
                modifier = Modifier
                    .weight(1f)
                    .height(50.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFE53935)),
                shape = RoundedCornerShape(12.dp)
            ) { Text("Löschen", fontWeight = FontWeight.Bold) }
            Button(
                onClick = { if (quantity == 0) onDelete() else onSave() },
                modifier = Modifier
                    .weight(1f)
                    .height(50.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (quantity == 0) Color(0xFFE53935) else Color(0xFF007AFF)
                ),
                shape = RoundedCornerShape(12.dp)
            ) { Text(if (quantity == 0) "Löschen" else "Speichern", fontWeight = FontWeight.Bold) }
        }
    }
}

@Composable
fun LabelText(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.labelLarge,
        color = Color.LightGray,
        modifier = Modifier.padding(bottom = 8.dp)
    )
}

@Composable
fun CustomTextField(value: String, onValueChange: (String) -> Unit, placeholder: String) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        modifier = Modifier.fillMaxWidth(),
        placeholder = { Text(placeholder, color = Color.Gray) },
        shape = RoundedCornerShape(12.dp),
        colors = OutlinedTextFieldDefaults.colors(
            focusedTextColor = Color.White,
            unfocusedTextColor = Color.White,
            focusedBorderColor = Color(0xFFD4E3E8),
            unfocusedBorderColor = Color.Gray,
            cursorColor = Color(0xFFD4E3E8)
        ),
        singleLine = true
    )
}

@Composable
fun SelectionChip(selected: Boolean, label: String, onClick: () -> Unit) {
    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .clip(RoundedCornerShape(50))
            .background(if (selected) Color(0xFFD4E3E8) else Color.Transparent)
            .border(1.dp, if (selected) Color.Transparent else Color.Gray, RoundedCornerShape(50))
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 8.dp)
    ) {
        Text(
            text = label,
            color = if (selected) Color.Black else Color.Gray,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal
        )
    }
}

@Composable
fun CompactChip(selected: Boolean, label: String, onClick: () -> Unit) {
    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .size(40.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(if (selected) Color(0xFFD4E3E8) else Color.Transparent)
            .border(
                1.dp,
                if (selected) Color.Transparent else Color.Gray,
                RoundedCornerShape(12.dp)
            )
            .clickable(onClick = onClick)
    ) {
        Text(
            text = label,
            color = if (selected) Color.Black else Color.Gray,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal
        )
    }
}

@Composable
fun CircleButton(text: String, onClick: () -> Unit) {
    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .size(40.dp)
            .clip(RoundedCornerShape(50))
            .background(Color(0xFF48484A))
            .clickable(onClick = onClick)
    ) {
        Text(text, color = Color.White, style = MaterialTheme.typography.headlineSmall)
    }
}

@Composable
fun DropdownSelector(label: String, options: List<String>, onSelectionChanged: (Int) -> Unit) {
    var expanded by remember { mutableStateOf(false) }
    Box(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
                .border(1.dp, Color.Gray, RoundedCornerShape(12.dp))
                .clickable { expanded = true }
                .padding(horizontal = 16.dp, vertical = 14.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(text = label, color = Color.White, style = MaterialTheme.typography.bodyMedium)
            Icon(
                imageVector = Icons.Default.ArrowDropDown,
                contentDescription = null,
                tint = Color.Gray
            )
        }
        DropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false },
            modifier = Modifier
                .background(Color(0xFF2C2C2E))
                .heightIn(max = 250.dp)
        ) {
            options.forEachIndexed { index, option ->
                DropdownMenuItem(text = {
                    Text(
                        text = option,
                        color = if (option == label) Color(0xFFD4E3E8) else Color.White,
                        fontWeight = if (option == label) FontWeight.Bold else FontWeight.Normal
                    )
                }, onClick = { onSelectionChanged(index); expanded = false })
            }
        }
    }
}

@Composable
fun WeightInputControl(weightText: String, onWeightChange: (String) -> Unit) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        CircleButton("-") {
            val current = weightText.toDoubleOrNull() ?: 0.0
            val new = (current - 0.5).coerceAtLeast(0.5)
            onWeightChange(new.toString())
        }
        Box(contentAlignment = Alignment.Center, modifier = Modifier.width(100.dp)) {
            BasicTextField(
                value = weightText,
                onValueChange = { newValue -> if (!newValue.contains("-")) onWeightChange(newValue) },
                textStyle = MaterialTheme.typography.headlineSmall.copy(
                    color = Color.White,
                    textAlign = TextAlign.Center,
                    fontWeight = FontWeight.Bold
                ),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                cursorBrush = SolidColor(Color(0xFFD4E3E8)),
                singleLine = true
            )
        }
        CircleButton("+") {
            val current = weightText.toDoubleOrNull() ?: 0.0
            val new = current + 0.5
            onWeightChange(new.toString())
        }
        Spacer(modifier = Modifier.width(12.dp))
        Text(
            text = "kg",
            style = MaterialTheme.typography.titleMedium,
            color = Color.Gray,
            fontWeight = FontWeight.Bold
        )
    }
}

@OptIn(ExperimentalLayoutApi::class, ExperimentalMaterial3Api::class)
@Composable
fun SpiceFormContent(
    onSave: (SpiceItem) -> Unit,
    existingNames: List<String>
) {
    var name by remember { mutableStateOf("") }
    // Marke (brand) State entfernt
    var isOpen by remember { mutableStateOf(false) }
    var weightText by remember { mutableStateOf("50") }
    var quantity by remember { mutableIntStateOf(1) }
    var expiryDate by remember { mutableStateOf<String?>(null) }

    LabelText("Name")
    AutoCompleteTextField(
        value = name,
        onValueChange = { name = it },
        placeholder = "z.B. Paprika edelsüß",
        suggestions = existingNames
    )
    Spacer(Modifier.height(16.dp))

    // MARKEN UI ENTFERNT

    LabelText("Status")
    Row(verticalAlignment = Alignment.CenterVertically) {
        Switch(
            checked = isOpen,
            onCheckedChange = { isOpen = it },
            colors = SwitchDefaults.colors(
                checkedThumbColor = Color(0xFFD4E3E8),
                checkedTrackColor = Color(0xFF48484A)
            )
        )
        Spacer(Modifier.width(12.dp))
        Text(if (isOpen) "Offen" else "Neu / Verschlossen", color = Color.White)
    }
    Spacer(Modifier.height(16.dp))

    LabelText("Inhalt (Gramm)")
    CustomTextField(
        value = weightText,
        onValueChange = { weightText = it.filter { c -> c.isDigit() } },
        placeholder = "50"
    )
    Spacer(Modifier.height(16.dp))

    LabelText("Anzahl")
    Row(verticalAlignment = Alignment.CenterVertically) {
        CircleButton("-") { if (quantity > 1) quantity-- }
        Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 24.dp)) {
            Text(
                quantity.toString(),
                style = MaterialTheme.typography.headlineSmall,
                color = Color.White
            )
        }
        CircleButton("+") { quantity++ }
    }
    Spacer(Modifier.height(16.dp))

    LabelText("MHD")
    GridDatePicker(currentDateString = expiryDate, onDateChanged = { expiryDate = it })

    Spacer(Modifier.height(24.dp))

    Button(
        onClick = {
            val newItem = SpiceItem(
                id = 0,
                name = name,
                // brand entfernt
                isOpen = isOpen,
                weightInGrams = weightText.toIntOrNull() ?: 0,
                quantity = quantity,
                expiryDate = expiryDate
            )
            onSave(newItem)
        },
        modifier = Modifier
            .fillMaxWidth()
            .height(50.dp),
        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF007AFF)),
        shape = RoundedCornerShape(12.dp)
    ) { Text("Gewürz hinzufügen", fontWeight = FontWeight.Bold) }
}