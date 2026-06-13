package com.example.weather.ui.custom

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
import com.example.weather.data.CustomPage
import com.example.weather.data.FieldType
import com.example.weather.data.GenericItem
import com.example.weather.ui.fridge.* // Importiere deine Helpers (WeightInputControl etc.)
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun DynamicEditDialog(
    pageConfig: CustomPage,
    item: GenericItem,
    onDismiss: () -> Unit,
    onSave: (GenericItem) -> Unit,
    onDelete: (Long) -> Unit
) {
    val fieldDefs = remember(pageConfig) { pageConfig.getFields() }

    // Live Daten-Map
    val formData = remember(item) {
        val initialMap = item.getDataMap()
        mutableStateMapOf<String, String>().apply { putAll(initialMap) }
    }

    Dialog(onDismissRequest = onDismiss) {
        Card(
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = Color(0xFF2C2C2E)),
            elevation = CardDefaults.cardElevation(8.dp),
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxHeight(0.9f)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                // Header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (item.id == 0L) "Neu" else "Bearbeiten",
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                    IconButton(onClick = onDismiss) {
                        Icon(
                            Icons.Default.Close,
                            null,
                            tint = Color.Gray
                        )
                    }
                }
                Divider(color = Color.Gray.copy(0.3f), modifier = Modifier.padding(vertical = 8.dp))

                // DYNAMISCHE FELDER
                Column(modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState())) {

                    fieldDefs.forEach { field ->
                        Spacer(Modifier.height(16.dp))
                        LabelText(field.label) // Dein Helper

                        val currentVal = formData[field.key] ?: ""

                        when (field.type) {
                            FieldType.TEXT -> {
                                CustomTextField(
                                    value = currentVal,
                                    onValueChange = { formData[field.key] = it },
                                    placeholder = field.label
                                )
                            }

                            // *** SPEZIFISCHE UI ELEMENTE ***

                            FieldType.NUMBER_COUNTER -> {
                                // Dein +/- 1 Zähler (Ganze Zahlen)
                                var qty by remember {
                                    mutableIntStateOf(
                                        currentVal.toIntOrNull() ?: 1
                                    )
                                }
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    CircleButton("-") {
                                        if (qty > 0) qty--; formData[field.key] = qty.toString()
                                    }
                                    Box(
                                        contentAlignment = Alignment.Center,
                                        modifier = Modifier.width(100.dp)
                                    ) {
                                        Text(
                                            qty.toString(),
                                            style = MaterialTheme.typography.headlineSmall,
                                            color = Color.White
                                        )
                                    }
                                    CircleButton("+") {
                                        qty++; formData[field.key] = qty.toString()
                                    }
                                }
                            }

                            FieldType.NUMBER_DECIMAL -> {
                                // Dein Gewichts-Zähler (Reusing WeightInputControl)
                                // Hinweis: WeightInputControl arbeitet mit Strings
                                WeightInputControl(
                                    weightText = currentVal.ifEmpty { "1.0" },
                                    onWeightChange = { formData[field.key] = it }
                                )
                            }

                            FieldType.DATE -> {
                                GridDatePicker(
                                    currentDateString = currentVal.ifEmpty { null },
                                    onDateChanged = { formData[field.key] = it ?: "" }
                                )
                            }

                            FieldType.CHIP_SINGLE -> {
                                // Deine Chips (aus den Optionen)
                                FlowRow(
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    field.options.forEach { option ->
                                        val isSelected = (currentVal == option)
                                        FilterChip(
                                            selected = isSelected,
                                            onClick = { formData[field.key] = option },
                                            label = { Text(option) },
                                            colors = FilterChipDefaults.filterChipColors(
                                                selectedContainerColor = Color(0xFFD4E3E8),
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
                            }

                            FieldType.SWITCH -> {
                                val isChecked = currentVal.toBoolean()

                                // Wir holen die Labels aus der Config.
                                // Konvention: Index 0 = Text für True, Index 1 = Text für False
                                val labelOn = field.options.getOrNull(0)?.ifBlank { "Ja" } ?: "Ja"
                                val labelOff =
                                    field.options.getOrNull(1)?.ifBlank { "Nein" } ?: "Nein"

                                val displayLabel = if (isChecked) labelOn else labelOff
                                val textColor = if (isChecked) Color.White else Color.Gray

                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Switch(
                                        checked = isChecked,
                                        onCheckedChange = { formData[field.key] = it.toString() },
                                        colors = SwitchDefaults.colors(
                                            checkedThumbColor = Color(0xFFD4E3E8),
                                            checkedTrackColor = Color(0xFF48484A)
                                        )
                                    )
                                    Spacer(Modifier.width(12.dp))
                                    Text(
                                        text = displayLabel,
                                        color = textColor,
                                        style = MaterialTheme.typography.bodyLarge,
                                        fontWeight = if (isChecked) FontWeight.Bold else FontWeight.Normal
                                    )
                                }
                            }
                        }
                    }
                }

                Spacer(Modifier.height(16.dp))

                // Buttons
                Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                    if (item.id != 0L) {
                        Button(
                            onClick = { onDelete(item.id) },
                            modifier = Modifier
                                .weight(1f)
                                .height(50.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFE53935)),
                            shape = RoundedCornerShape(12.dp)
                        ) { Text("Löschen", fontWeight = FontWeight.Bold) }
                    }
                    Button(
                        onClick = {
                            val jsonString = Json.encodeToString(formData.toMap())
                            onSave(item.copy(dataJson = jsonString))
                        },
                        modifier = Modifier
                            .weight(1f)
                            .height(50.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF007AFF)),
                        shape = RoundedCornerShape(12.dp)
                    ) { Text("Speichern", fontWeight = FontWeight.Bold) }
                }
            }
        }
    }
}