package com.example.weather.ui.custom

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.example.weather.data.CustomPage
import com.example.weather.data.FieldType
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditPageStructureDialog(
    page: CustomPage,
    onDismiss: () -> Unit,
    onSave: (CustomPage) -> Unit
) {
    // 1. Felder laden
    var currentFields by remember { mutableStateOf(page.getFields()) }

    // 2. Layout Konfiguration laden
    var currentLayoutConfig by remember { mutableStateOf(page.getLayout()) }

    var showAddFieldDialog by remember { mutableStateOf(false) }

    Dialog(onDismissRequest = onDismiss) {
        Card(
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = Color(0xFF1C1C1E)),
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxHeight(0.95f)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {

                // HEADER
                Column(modifier = Modifier.padding(bottom = 16.dp)) {
                    Text(
                        "Struktur bearbeiten",
                        style = MaterialTheme.typography.headlineSmall,
                        color = Color.White,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        page.title,
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color.Gray
                    )
                }

                Divider(color = Color.Gray.copy(0.3f))

                // SCROLLBARER INHALT
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .verticalScroll(rememberScrollState())
                ) {

                    Spacer(Modifier.height(16.dp))

                    // A) ANZEIGE KONFIGURIEREN
                    Text(
                        "Anzeige konfigurieren",
                        style = MaterialTheme.typography.titleMedium,
                        color = Color.White,
                        fontWeight = FontWeight.SemiBold
                    )
                    Spacer(Modifier.height(12.dp))

                    // Container für den Editor (Nutzt SimpleLayoutEditor.kt)
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .background(Color(0xFF2C2C2E))
                            .padding(16.dp)
                    ) {
                        SimpleLayoutEditor(
                            availableFields = currentFields,
                            currentLayout = currentLayoutConfig,
                            onLayoutChanged = { newConfig ->
                                currentLayoutConfig = newConfig
                            }
                        )
                    }

                    Spacer(Modifier.height(32.dp))
                    Divider(color = Color.Gray.copy(0.3f))
                    Spacer(Modifier.height(16.dp))

                    // B) FELDER VERWALTEN
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            "Felder verwalten",
                            style = MaterialTheme.typography.titleMedium,
                            color = Color.White,
                            fontWeight = FontWeight.SemiBold
                        )
                        Text(
                            "${currentFields.size} Felder",
                            style = MaterialTheme.typography.labelMedium,
                            color = Color.Gray
                        )
                    }
                    Spacer(Modifier.height(12.dp))

                    // LISTE DER FELDER
                    currentFields.forEach { field ->
                        Card(
                            colors = CardDefaults.cardColors(containerColor = Color(0xFF2C2C2E)),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column {
                                        Text(
                                            field.label,
                                            color = Color.White,
                                            fontWeight = FontWeight.Bold
                                        )
                                        Text(
                                            field.type.name,
                                            color = Color(0xFFD4E3E8),
                                            style = MaterialTheme.typography.labelSmall
                                        )
                                    }

                                    IconButton(onClick = {
                                        currentFields = currentFields - field
                                        // Bereinigung des Layouts, falls gelöschtes Feld genutzt wurde
                                        if (currentLayoutConfig.subtitleKey == field.key)
                                            currentLayoutConfig = currentLayoutConfig.copy(subtitleKey = null)
                                        if (currentLayoutConfig.primaryBadgeKey == field.key)
                                            currentLayoutConfig = currentLayoutConfig.copy(primaryBadgeKey = null)
                                        if (currentLayoutConfig.secondaryBadgeKey == field.key)
                                            currentLayoutConfig = currentLayoutConfig.copy(secondaryBadgeKey = null)
                                    }) {
                                        Icon(Icons.Default.Delete, null, tint = Color(0xFFE53935))
                                    }
                                }
                                // Vorschau des Feldes
                                FieldTypePreview(type = field.type, customOptions = field.options)
                            }
                        }
                    }

                    // Button "Feld hinzufügen"
                    Spacer(Modifier.height(12.dp))
                    OutlinedButton(
                        onClick = { showAddFieldDialog = true },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = Color(0xFFD4E3E8)),
                        border = BorderStroke(1.dp, Color(0xFFD4E3E8))
                    ) {
                        Icon(Icons.Default.Add, null)
                        Spacer(Modifier.width(8.dp))
                        Text("Neue Spalte hinzufügen")
                    }

                    Spacer(Modifier.height(24.dp))
                }

                // SPEICHERN BUTTON
                Button(
                    onClick = {
                        val jsonFields = Json.encodeToString(currentFields)
                        val jsonLayout = Json.encodeToString(currentLayoutConfig)

                        onSave(
                            page.copy(
                                fieldsConfigJson = jsonFields,
                                layoutConfigJson = jsonLayout
                            )
                        )
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF007AFF)),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text("Änderungen speichern", fontWeight = FontWeight.Bold)
                }
            }
        }
    }

    if (showAddFieldDialog) {
        // Hinweis: AddFieldDialog muss in PageBuilderScreen.kt oder hier definiert sein.
        // Da wir im selben Package sind, sollte er gefunden werden.
        AddFieldDialog(
            onDismiss = { showAddFieldDialog = false },
            onAdd = { newField ->
                currentFields = currentFields + newField
                showAddFieldDialog = false
            }
        )
    }
}

// --- HILFSFUNKTION FÜR VORSCHAU ---
@Composable
fun FieldTypePreview(type: FieldType, customOptions: List<String>) {
    Surface(
        color = Color(0xFF3A3A3C),
        shape = RoundedCornerShape(8.dp),
        modifier = Modifier.padding(top = 8.dp)
    ) {
        val previewText = when (type) {
            FieldType.TEXT -> "Abc..."
            FieldType.NUMBER_COUNTER -> "123"
            FieldType.NUMBER_DECIMAL -> "12.5"
            FieldType.DATE -> "31.12.2025"
            FieldType.SWITCH -> "Ja / Nein"
            FieldType.CHIP_SINGLE -> customOptions.joinToString(", ").take(25) + if(customOptions.size > 2) "..." else ""
        }

        Text(
            text = "Beispiel: $previewText",
            color = Color.LightGray,
            style = MaterialTheme.typography.bodySmall,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
        )
    }
}