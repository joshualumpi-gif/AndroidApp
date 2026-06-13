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
import com.example.weather.data.SpiceItem

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun EditSpiceItemDialog(
    item: SpiceItem,
    onDismiss: () -> Unit,
    onSave: (SpiceItem) -> Unit,
    onDelete: (Long) -> Unit,
    existingNames: List<String> = emptyList()
) {
    // States
    var name by remember(item) { mutableStateOf(item.name) }
    // Brand State entfernt
    var isOpen by remember(item) { mutableStateOf(item.isOpen) }
    var weightText by remember(item) { mutableStateOf(if (item.weightInGrams == 0) "50" else item.weightInGrams.toString()) }
    var quantity by remember(item) { mutableIntStateOf(item.quantity.coerceAtLeast(1)) }
    var expiryDate by remember(item) { mutableStateOf(item.expiryDate) }

    Dialog(onDismissRequest = onDismiss) {
        Card(
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = Color(0xFF2C2C2E)),
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxHeight(0.9f)
        ) {
            Column(modifier = Modifier
                .fillMaxSize()
                .padding(16.dp)) {

                // HEADER
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        if (item.id == 0L) "Gewürz hinzufügen" else "Bearbeiten",
                        style = MaterialTheme.typography.headlineSmall,
                        color = Color.White,
                        fontWeight = FontWeight.Bold
                    )
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Default.Close, null, tint = Color.Gray)
                    }
                }
                Divider(color = Color.Gray.copy(0.3f), modifier = Modifier.padding(vertical = 8.dp))

                Column(modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState())) {

                    // NAME
                    LabelText("Name")
                    AutoCompleteTextField(
                        value = name,
                        onValueChange = { name = it },
                        placeholder = "z.B. Meersalz",
                        suggestions = existingNames
                    )
                    Spacer(Modifier.height(16.dp))

                    // STATUS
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
                        Text(if (isOpen) "Offen" else "Geschlossen", color = Color.White)
                    }
                    Spacer(Modifier.height(16.dp))

                    // GEWICHT & ANZAHL
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        Column(modifier = Modifier.weight(1f)) {
                            LabelText("Inhalt (g)")
                            CustomTextField(
                                value = weightText,
                                onValueChange = { weightText = it.filter { char -> char.isDigit() } },
                                placeholder = "50"
                            )
                        }

                        Column(modifier = Modifier.weight(1f)) {
                            LabelText("Anzahl")
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                CircleButton("-") { if (quantity > 1) quantity-- }
                                Box(
                                    contentAlignment = Alignment.Center,
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Text(
                                        quantity.toString(),
                                        style = MaterialTheme.typography.titleLarge,
                                        color = Color.White,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                                CircleButton("+") { quantity++ }
                            }
                        }
                    }
                    Spacer(Modifier.height(16.dp))

                    // MHD
                    LabelText("MHD")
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
                            onClick = { onDelete(item.id) },
                            modifier = Modifier.weight(1f).height(50.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFE53935)),
                            shape = RoundedCornerShape(12.dp)
                        ) { Text("Löschen", fontWeight = FontWeight.Bold) }
                    }
                    Button(
                        onClick = {
                            onSave(
                                item.copy(
                                    name = name,
                                    // brand entfernt
                                    isOpen = isOpen,
                                    weightInGrams = weightText.toIntOrNull() ?: 0,
                                    quantity = quantity,
                                    expiryDate = expiryDate
                                )
                            )
                        },
                        modifier = Modifier.weight(1f).height(50.dp),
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