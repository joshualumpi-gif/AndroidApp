package com.example.weather.ui.fridge

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.example.weather.data.FlourItem

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun EditFlourItemDialog(
    item: FlourItem,
    onDismiss: () -> Unit,
    onSave: (FlourItem) -> Unit,
    onDelete: (Long) -> Unit
) {
    // --- 1. DATEN DEFINITION ---
    val flourOptions = remember {
        mapOf(
            "Dinkel" to listOf("630", "Vollkorn"),
            "Roggen" to listOf("997", "Vollkorn"),
            "Weizen" to listOf("405", "550", "1050", "Vollkorn"),
            "Pizza" to emptyList()
        )
    }

    // --- 2. STATE INITIALISIERUNG ---
    val initialSplit = item.name.split(" ")
    val initialCategory =
        if (initialSplit.isNotEmpty() && flourOptions.containsKey(initialSplit[0])) {
            initialSplit[0]
        } else {
            "Dinkel"
        }

    val initialType = if (initialSplit.size > 1) {
        item.name.substringAfter(" ")
    } else {
        flourOptions[initialCategory]?.firstOrNull() ?: ""
    }

    var selectedCategory by remember { mutableStateOf(initialCategory) }
    var selectedType by remember { mutableStateOf(initialType) }

    val initialWeight =
        if (item.id == 0L || item.weightInKg == 0.0) "1.0" else item.weightInKg.toString()

    var weightText by remember(item) { mutableStateOf(initialWeight) }

    var quantity by remember(item) { mutableIntStateOf(item.quantity) }
    var expiryDate by remember(item) { mutableStateOf(item.expiryDate) }

    Dialog(onDismissRequest = onDismiss) {
        Card(
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = Color(0xFF2C2C2E)),
            elevation = CardDefaults.cardElevation(8.dp),
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxHeight(0.85f)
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
                        text = if (item.id == 0L) "Mehl hinzufügen" else "Bearbeiten",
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

                // --- SCROLLABLE FORM ---
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .verticalScroll(rememberScrollState())
                ) {

                    // --- KATEGORIE AUSWAHL ---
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
                                    selectedCategory = category
                                    selectedType = flourOptions[category]?.firstOrNull() ?: ""
                                },
                                label = { Text(category) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = Color(0xFFD4E3E8),
                                    selectedLabelColor = Color.Black,
                                    containerColor = Color.Transparent,
                                    labelColor = Color.LightGray
                                ),
                                border = FilterChipDefaults.filterChipBorder(
                                    enabled = true,        // <--- HIER KORRIGIERT
                                    selected = isSelected, // <--- HIER KORRIGIERT
                                    borderColor = Color.Gray,
                                    selectedBorderColor = Color.Transparent
                                )
                            )
                        }
                    }

                    Spacer(Modifier.height(16.dp))

                    // --- TYP AUSWAHL ---
                    val availableTypes = flourOptions[selectedCategory] ?: emptyList()

                    if (availableTypes.isNotEmpty()) {
                        LabelText("Typ / Sorte")

                        FlowRow(
                            // ... (FlowRow Inhalt wie gehabt) ...
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            availableTypes.forEach { type ->
                                // ... (FilterChip Code wie gehabt) ...
                                // Kopiere den FilterChip Code von oben oder lasse ihn stehen
                                val isSelected = (type == selectedType)
                                FilterChip(
                                    selected = isSelected,
                                    onClick = { selectedType = type },
                                    label = { Text(type) },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = Color(0xFF90CAF9),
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

                    Spacer(Modifier.height(24.dp))
                    Divider(color = Color.Gray.copy(alpha = 0.2f))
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

                    // --- STANDARD FELDER ---
                    LabelText("Gewicht")

                    // HIER DIE ÄNDERUNG:
                    WeightInputControl(
                        weightText = weightText,
                        onWeightChange = { weightText = it }
                    )

                    Spacer(Modifier.height(16.dp))

                    LabelText("Mindesthaltbarkeitsdatum")
                    GridDatePicker(
                        currentDateString = expiryDate,
                        onDateChanged = { expiryDate = it }
                    )
                }

                Spacer(Modifier.height(16.dp))

                // --- BUTTONS ---
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    if (item.id != 0L) {
                        Button(
                            onClick = { onDelete(item.id) },
                            modifier = Modifier
                                .weight(1f)
                                .height(50.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFE53935)),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text("Löschen", fontWeight = FontWeight.Bold)
                        }
                    }

                    Button(
                        onClick = {
                            val weight = weightText.toDoubleOrNull() ?: 1.0
                            val fullName = "$selectedCategory $selectedType".trim()

                            onSave(
                                item.copy(
                                    name = fullName,
                                    weightInKg = weight,
                                    quantity = quantity,
                                    expiryDate = expiryDate
                                )
                            )
                        },
                        modifier = Modifier
                            .weight(1f)
                            .height(50.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF007AFF)),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text(
                            if (item.id == 0L) "Hinzufügen" else "Speichern",
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }
}