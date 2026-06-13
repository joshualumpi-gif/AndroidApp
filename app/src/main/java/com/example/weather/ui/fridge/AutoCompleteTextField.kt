package com.example.weather.ui.fridge

import android.util.Log
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AutoCompleteTextField(
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    suggestions: List<String>
) {
    var expanded by remember { mutableStateOf(false) }

    LaunchedEffect(suggestions) {
        Log.d("DEBUG_AUTO", "Empfangene Liste Größe: ${suggestions.size}")
        if (suggestions.isNotEmpty()) {
            Log.d("DEBUG_AUTO", "Beispiel: ${suggestions.first()}")
        }
    }

    // Filterlogik: Berechnet die Vorschläge basierend auf der Eingabe
    val filteredSuggestions = remember(value, suggestions) {
        if (value.isBlank()) emptyList()
        else suggestions.filter {
            it.contains(value, ignoreCase = true) && !it.equals(value, ignoreCase = true)
        }.take(3)
    }

    ExposedDropdownMenuBox(
        expanded = expanded,
        onExpandedChange = {
            // Manuelles Öffnen/Schließen durch Klick auf das Feld erlauben
            // Aber nur, wenn auch Text drin steht (optional)
            if (value.isNotEmpty()) {
                expanded = !expanded
            }
        }
    ) {
        OutlinedTextField(
            value = value,
            onValueChange = { newValue ->
                onValueChange(newValue)
                // BUGFIX: Menü nur öffnen, wenn Text vorhanden ist.
                // Beim Löschen (wenn newValue leer wird) schließt es sich so automatisch.
                expanded = newValue.isNotEmpty()
            },
            modifier = Modifier
                .fillMaxWidth()
                .menuAnchor(), // Verbindet Feld mit Menü
            placeholder = { Text(placeholder, color = Color.Gray) },
            shape = RoundedCornerShape(12.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedTextColor = Color.White,
                unfocusedTextColor = Color.White,
                focusedBorderColor = Color(0xFFD4E3E8),
                unfocusedBorderColor = Color.Gray,
                cursorColor = Color(0xFFD4E3E8),
                focusedContainerColor = Color.Transparent,
                unfocusedContainerColor = Color.Transparent
            ),
            singleLine = true
        )

        // Das Menü wird nur gerendert, wenn "expanded" true ist UND wir Treffer haben.
        // Das verhindert leere, flackernde Boxen beim Löschen.
        if (expanded && filteredSuggestions.isNotEmpty()) {
            ExposedDropdownMenu(
                expanded = expanded,
                onDismissRequest = { expanded = false },
                modifier = Modifier.background(Color(0xFF3A3A3C))
            ) {
                filteredSuggestions.forEach { label ->
                    DropdownMenuItem(
                        text = {
                            Text(text = label, color = Color.LightGray)
                        },
                        onClick = {
                            onValueChange(label) // Text übernehmen
                            expanded = false     // Menü schließen
                        },
                        contentPadding = ExposedDropdownMenuDefaults.ItemContentPadding
                    )
                }
            }
        }
    }
}