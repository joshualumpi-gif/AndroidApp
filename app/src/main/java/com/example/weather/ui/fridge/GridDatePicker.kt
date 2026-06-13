package com.example.weather.ui.fridge

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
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
import java.time.LocalDate

@Composable
fun GridDatePicker(
    currentDateString: String?,
    onDateChanged: (String) -> Unit
) {
    // Wenn String leer ist -> null, sonst Parsen
    var selectedDate by remember(currentDateString) {
        mutableStateOf(
            if (currentDateString.isNullOrEmpty()) null
            else try { LocalDate.parse(currentDateString) } catch (e: Exception) { null }
        )
    }

    var showMonthDialog by remember { mutableStateOf(false) }
    var showYearDialog by remember { mutableStateOf(false) }

    // Hilfsfunktion: Wenn Datum null ist, nehmen wir heute als Startpunkt für den Dialog
    val dialogDateBase = selectedDate ?: LocalDate.now()

    // --- ANZEIGE LOGIK ---
    if (selectedDate == null) {
        // 1. LEER-ZUSTAND (Placeholder Box)
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp)
                .border(1.dp, Color.Gray, RoundedCornerShape(8.dp))
                .clip(RoundedCornerShape(8.dp))
                .clickable {
                    // ÄNDERUNG: Klick setzt sofort das aktuelle Datum!
                    val now = LocalDate.now()
                    selectedDate = now
                    onDateChanged(now.toString())
                    // Kein Dialog öffnen, UI wechselt sofort zur Ansicht unten
                }
                .padding(horizontal = 12.dp),
            contentAlignment = Alignment.CenterStart
        ) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text("-------", color = Color.Gray, style = MaterialTheme.typography.bodyLarge)
                Icon(Icons.Default.ArrowDropDown, null, tint = Color.Gray)
            }
        }
    } else {
        // 2. DATUM GESETZT (Zwei Boxen + Löschen Button)
        Row(verticalAlignment = Alignment.CenterVertically) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.weight(1f)
            ) {
                // MONAT BUTTON
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(56.dp)
                        .border(1.dp, Color.Gray, RoundedCornerShape(8.dp))
                        .clip(RoundedCornerShape(8.dp))
                        .clickable { showMonthDialog = true }
                        .padding(horizontal = 12.dp),
                    contentAlignment = Alignment.CenterStart
                ) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = dialogDateBase.monthValue.toString().padStart(2, '0'),
                            color = Color.White,
                            style = MaterialTheme.typography.bodyLarge
                        )
                        Icon(Icons.Default.ArrowDropDown, null, tint = Color.Gray)
                    }
                }

                // JAHR BUTTON
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(56.dp)
                        .border(1.dp, Color.Gray, RoundedCornerShape(8.dp))
                        .clip(RoundedCornerShape(8.dp))
                        .clickable { showYearDialog = true }
                        .padding(horizontal = 12.dp),
                    contentAlignment = Alignment.CenterStart
                ) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Text(dialogDateBase.year.toString(), color = Color.White, style = MaterialTheme.typography.bodyLarge)
                        Icon(Icons.Default.ArrowDropDown, null, tint = Color.Gray)
                    }
                }
            }

            // X-Button zum Zurücksetzen
            IconButton(onClick = {
                selectedDate = null
                onDateChanged("") // Leeren String an Parent schicken
            }) {
                Icon(Icons.Default.Close, null, tint = Color.Gray)
            }
        }
    }

    // --- MONAT DIALOG ---
    if (showMonthDialog) {
        Dialog(onDismissRequest = { showMonthDialog = false }) {
            Card(
                colors = CardDefaults.cardColors(containerColor = Color(0xFF2C2C2E)),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth().padding(16.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("Monat wählen", style = MaterialTheme.typography.titleMedium, color = Color.Gray, modifier = Modifier.padding(bottom = 16.dp))

                    LazyVerticalGrid(
                        columns = GridCells.Fixed(3),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items((1..12).toList()) { monthNum ->
                            val isSelected = monthNum == dialogDateBase.monthValue
                            Box(
                                modifier = Modifier
                                    .aspectRatio(1f)
                                    .clip(CircleShape)
                                    .background(if (isSelected) Color(0xFF007AFF) else Color(0xFF3A3A3C))
                                    .clickable {
                                        val newDate = dialogDateBase.withMonth(monthNum)
                                        selectedDate = newDate
                                        onDateChanged(newDate.toString())
                                        showMonthDialog = false
                                    },
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = monthNum.toString(),
                                    color = if (isSelected) Color.White else Color.LightGray,
                                    fontWeight = FontWeight.Bold,
                                    style = MaterialTheme.typography.titleLarge
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    // --- JAHR DIALOG ---
    if (showYearDialog) {
        Dialog(onDismissRequest = { showYearDialog = false }) {
            Card(
                colors = CardDefaults.cardColors(containerColor = Color(0xFF2C2C2E)),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth().padding(16.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("Jahr wählen", style = MaterialTheme.typography.titleMedium, color = Color.Gray, modifier = Modifier.padding(bottom = 16.dp))

                    val currentYear = LocalDate.now().year
                    val years = (currentYear - 5 .. currentYear + 10).toList()

                    LazyVerticalGrid(
                        columns = GridCells.Fixed(3),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(years) { year ->
                            val isSelected = year == dialogDateBase.year
                            Box(
                                modifier = Modifier
                                    .height(50.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(if (isSelected) Color(0xFF007AFF) else Color(0xFF3A3A3C))
                                    .clickable {
                                        val newDate = dialogDateBase.withYear(year)
                                        selectedDate = newDate
                                        onDateChanged(newDate.toString())
                                        showYearDialog = false
                                    },
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = year.toString(),
                                    color = if (isSelected) Color.White else Color.LightGray,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}