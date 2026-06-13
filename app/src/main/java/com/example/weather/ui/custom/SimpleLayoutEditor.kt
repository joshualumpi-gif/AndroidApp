package com.example.weather.ui.custom

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.Group
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.weather.data.*

@Composable
fun SimpleLayoutEditor(
    availableFields: List<FieldDefinition>,
    currentLayout: PageLayoutConfig,
    onLayoutChanged: (PageLayoutConfig) -> Unit
) {
    val dateFields = availableFields.filter { it.type == FieldType.DATE }
    val badgeFields = availableFields.filter {
        it.type == FieldType.NUMBER_COUNTER ||
                it.type == FieldType.NUMBER_DECIMAL ||
                it.type == FieldType.CHIP_SINGLE
    }

    Column(modifier = Modifier.fillMaxWidth()) {
        Text("Vorschau", style = MaterialTheme.typography.titleMedium, color = Color.White)
        Spacer(modifier = Modifier.height(12.dp))

        // VORSCHAU
        PreviewCard(currentLayout, availableFields)

        Spacer(modifier = Modifier.height(32.dp))
        Divider(color = Color.Gray.copy(0.3f))
        Spacer(modifier = Modifier.height(24.dp))

        Text("Felder zuweisen", style = MaterialTheme.typography.titleMedium, color = Color.White)
        Spacer(modifier = Modifier.height(16.dp))

        // ... (Untertitel, Badge 1, Badge 2 Code bleibt gleich wie in deiner Datei) ...
        // Ich kürze hier ab, dein Code für ConfigRow A, B, C bleibt bestehen!
        // ...

        // --- A: Untertitel Config ---
        ConfigRow(label = "Untertitel (Datum)") {
            SlotSelector(
                label = "Auswählen...",
                currentKey = currentLayout.subtitleKey,
                availableFields = dateFields,
                onSelect = { onLayoutChanged(currentLayout.copy(subtitleKey = it)) }
            )
        }
        if (currentLayout.subtitleKey != null) {
            Spacer(modifier = Modifier.height(8.dp))
            // ... (Prefix Code hier)
            Row(verticalAlignment = Alignment.CenterVertically) {
                Spacer(Modifier.width(16.dp))
                Text("Prefix:", color = Color.Gray, style = MaterialTheme.typography.bodySmall)
                Spacer(Modifier.width(16.dp))
                BasicTextField(
                    value = currentLayout.subtitlePrefix,
                    onValueChange = { onLayoutChanged(currentLayout.copy(subtitlePrefix = it)) },
                    textStyle = MaterialTheme.typography.bodyMedium.copy(color = Color.White),
                    cursorBrush = SolidColor(Color(0xFFD4E3E8)),
                    decorationBox = { inner ->
                        Box(
                            modifier = Modifier
                                .width(150.dp)
                                .border(1.dp, Color.Gray, RoundedCornerShape(4.dp))
                                .padding(horizontal = 8.dp, vertical = 4.dp)
                        ) {
                            if (currentLayout.subtitlePrefix.isEmpty()) Text("z.B. MHD:", color = Color.Gray)
                            inner()
                        }
                    }
                )
            }
        }
        Spacer(modifier = Modifier.height(24.dp))

        // --- B: Badge 1 ---
        ConfigRow(label = "Kreis 1 (Links)") {
            SlotSelector(
                label = "Auswählen...",
                currentKey = currentLayout.secondaryBadgeKey,
                availableFields = badgeFields,
                isBadge = true,
                currentStyle = currentLayout.secondaryBadgeStyle,
                currentSuffix = currentLayout.secondaryBadgeSuffix,
                onSelect = { onLayoutChanged(currentLayout.copy(secondaryBadgeKey = it)) },
                onStyleChange = { style, suffix ->
                    onLayoutChanged(currentLayout.copy(secondaryBadgeStyle = style, secondaryBadgeSuffix = suffix))
                }
            )
        }
        Spacer(modifier = Modifier.height(24.dp))

        // --- C: Badge 2 ---
        ConfigRow(label = "Kreis 2 (Rechts)") {
            SlotSelector(
                label = "Auswählen...",
                currentKey = currentLayout.primaryBadgeKey,
                availableFields = badgeFields,
                isBadge = true,
                isPrimaryBadge = true,
                currentStyle = currentLayout.primaryBadgeStyle,
                currentSuffix = currentLayout.primaryBadgeSuffix,
                onSelect = { onLayoutChanged(currentLayout.copy(primaryBadgeKey = it)) },
                onStyleChange = { style, suffix ->
                    onLayoutChanged(currentLayout.copy(primaryBadgeStyle = style, primaryBadgeSuffix = suffix))
                }
            )
        }

        // --- NEU: D) STANDARD SORTIERUNG ---
        Spacer(modifier = Modifier.height(32.dp))
        Divider(color = Color.Gray.copy(0.3f))
        Spacer(modifier = Modifier.height(24.dp))

        Text("Standard Sortierung", style = MaterialTheme.typography.titleMedium, color = Color.White)
        Spacer(modifier = Modifier.height(16.dp))

        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            // Dropdown: Sortierkriterium
            Box(Modifier.weight(1f)) {
                SortDropdownSimple(
                    label = currentLayout.defaultSortOption.label,
                    options = GenericSortOption.values().toList(),
                    onSelect = { onLayoutChanged(currentLayout.copy(defaultSortOption = it)) }
                )
            }
            // Dropdown: Richtung
            Box(Modifier.weight(1f)) {
                SortDropdownSimple(
                    label = currentLayout.defaultSortOrder.label,
                    options = SortOrder.values().toList(),
                    onSelect = { onLayoutChanged(currentLayout.copy(defaultSortOrder = it)) }
                )
            }
        }
    }
}

// --- HELPER FÜR SIMPLE SORT DROPDOWN ---
@Composable
fun <T : Enum<T>> SortDropdownSimple(label: String, options: List<T>, onSelect: (T) -> Unit) {
    var expanded by remember { mutableStateOf(false) }
    Box(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(Color(0xFF3A3A3C))
                .clickable { expanded = true }
                .padding(horizontal = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            // Reflection Hack für Label oder toString nutzen
            val displayLabel = try {
                // Versuche auf "label" Eigenschaft zuzugreifen, falls vorhanden, sonst name
                label
            } catch (e: Exception) { label }

            Text(text = displayLabel, color = Color.White, style = MaterialTheme.typography.bodySmall)
            Icon(Icons.Default.ArrowDropDown, null, tint = Color.Gray)
        }
        DropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false },
            modifier = Modifier.background(Color(0xFF2C2C2E))
        ) {
            options.forEach { opt ->
                // Hier Annahme: Das Enum hat ein 'label' property oder wir nutzen name
                val text = when(opt) {
                    is GenericSortOption -> opt.label
                    is SortOrder -> opt.label
                    else -> opt.name
                }
                DropdownMenuItem(
                    text = { Text(text, color = Color.White) },
                    onClick = { onSelect(opt); expanded = false }
                )
            }
        }
    }
}

@Composable
fun PreviewCard(layout: PageLayoutConfig, fields: List<FieldDefinition>) {
    val subtitleLabel = fields.find { it.key == layout.subtitleKey }?.label ?: "Datum"
    val badge1Label = fields.find { it.key == layout.secondaryBadgeKey }?.label ?: "Info 1"
    val badge2Label = fields.find { it.key == layout.primaryBadgeKey }?.label ?: "Info 2"

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .height(100.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFF2C2C2E)),
        shape = RoundedCornerShape(20.dp),
        elevation = CardDefaults.cardElevation(4.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(modifier = Modifier
                .size(42.dp)
                .background(Color(0xFF3A3A3C), CircleShape))
            Spacer(modifier = Modifier.width(16.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    "Titel",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
                if (layout.subtitleKey != null) {
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        "${layout.subtitlePrefix} 12.05.2025",
                        style = MaterialTheme.typography.bodySmall,
                        color = Color.Gray
                    )
                }
            }
            Spacer(modifier = Modifier.width(8.dp))

            if (layout.secondaryBadgeKey != null) {
                PreviewBadge(badge1Label, layout.secondaryBadgeStyle, layout.secondaryBadgeSuffix)
                Spacer(Modifier.width(8.dp))
            }
            if (layout.primaryBadgeKey != null) {
                PreviewBadge(badge2Label, layout.primaryBadgeStyle, layout.primaryBadgeSuffix)
            }
        }
    }
}

// --- HELPER: EINZELNER BADGE VORSCHAU (FIXED ENUMS) ---
@Composable
fun PreviewBadge(text: String, style: BadgeStyle, suffix: BadgeSuffix) {
    // FIX: Hier nutzen wir jetzt PERSON_TAG und QUANTITY_CIRCLE statt PILL_DARK
    val bgColor = when (style) {
        BadgeStyle.PERSON_TAG -> Color(0xFF3A3A3C)
        BadgeStyle.QUANTITY_CIRCLE -> Color(0xFF48484A)
        else -> Color.Transparent
    }
    val contentColor = when (style) {
        BadgeStyle.PERSON_TAG -> Color.LightGray
        else -> Color.White
    }
    val shape = if (style == BadgeStyle.QUANTITY_CIRCLE) CircleShape else RoundedCornerShape(8.dp)

    Box(
        modifier = Modifier
            .background(bgColor, shape)
            .padding(horizontal = 8.dp, vertical = 4.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            if (suffix == BadgeSuffix.PERSON_ICON) {
                Icon(
                    Icons.Default.Person,
                    null,
                    tint = contentColor,
                    modifier = Modifier.size(12.dp)
                )
                Spacer(Modifier.width(4.dp))
            }

            Text(
                text.take(3),
                color = contentColor,
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Bold
            )

            if (suffix == BadgeSuffix.X_MULTIPLIER) {
                Text(
                    "x",
                    color = contentColor,
                    style = MaterialTheme.typography.labelSmall,
                    modifier = Modifier.padding(start = 1.dp)
                )
            }
        }
    }
}

@Composable
fun ConfigRow(label: String, content: @Composable () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(label, color = Color.LightGray, style = MaterialTheme.typography.bodyMedium)
        Box(modifier = Modifier.width(180.dp)) { content() }
    }
}

// --- SLOT SELECTOR MIT DIALOG (FIXED ENUMS) ---
@Composable
fun SlotSelector(
    label: String,
    currentKey: String?,
    availableFields: List<FieldDefinition>,
    isBadge: Boolean = false,
    isPrimaryBadge: Boolean = false,
    currentStyle: BadgeStyle = BadgeStyle.PERSON_TAG, // Default korrigiert
    currentSuffix: BadgeSuffix = BadgeSuffix.NONE,
    onSelect: (String?) -> Unit,
    onStyleChange: (BadgeStyle, BadgeSuffix) -> Unit = { _, _ -> }
) {
    var expanded by remember { mutableStateOf(false) }
    var showSettingsDialog by remember { mutableStateOf(false) }

    val selectedFieldName = availableFields.find { it.key == currentKey }?.label

    // FIX: Mapping der Styles auf Farben/Formen
    val shape =
        if (isBadge && currentStyle == BadgeStyle.QUANTITY_CIRCLE) CircleShape else RoundedCornerShape(
            8.dp
        )

    val bgColor = when (currentStyle) {
        BadgeStyle.PERSON_TAG -> Color(0xFF3A3A3C)
        BadgeStyle.QUANTITY_CIRCLE -> Color(0xFF48484A)
        else -> Color.Transparent
    }

    val textColor = when (currentStyle) {
        BadgeStyle.PERSON_TAG -> Color.LightGray
        BadgeStyle.QUANTITY_CIRCLE -> Color.White
        else -> Color.Black
    }

    val displayBg = if (isBadge && selectedFieldName != null) bgColor else Color.Transparent
    val borderColor = if (selectedFieldName != null) Color(0xFFD4E3E8) else Color.Gray
    val borderStroke = androidx.compose.foundation.BorderStroke(
        1.dp,
        if (isBadge && selectedFieldName != null) Color.Transparent else borderColor
    )

    Box {
        // BUTTON
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .clip(shape)
                .background(displayBg)
                .border(borderStroke, shape)
                .clickable { expanded = true }
                .padding(horizontal = 8.dp, vertical = 6.dp)
                .heightIn(min = 24.dp)
        ) {
            // Icon Vorschau
            if (isBadge && selectedFieldName != null && currentSuffix == BadgeSuffix.PERSON_ICON) {
                Icon(
                    Icons.Default.Person,
                    null,
                    tint = Color.LightGray,
                    modifier = Modifier.size(14.dp)
                )
                Spacer(Modifier.width(4.dp))
            }

            Text(
                text = selectedFieldName ?: label,
                style = MaterialTheme.typography.bodySmall,
                color = if (selectedFieldName != null) textColor else Color.Gray,
                fontWeight = if (selectedFieldName != null) FontWeight.Bold else FontWeight.Normal
            )

            // X Vorschau
            if (isBadge && selectedFieldName != null && currentSuffix == BadgeSuffix.X_MULTIPLIER) {
                Text(
                    "x",
                    style = MaterialTheme.typography.bodySmall,
                    color = textColor,
                    modifier = Modifier.padding(start = 2.dp)
                )
            }

            // Pfeil wenn leer
            if (selectedFieldName == null) {
                Spacer(Modifier.width(4.dp))
                Icon(
                    Icons.Default.ArrowDropDown,
                    null,
                    tint = Color.Gray,
                    modifier = Modifier.size(16.dp)
                )
            }
        }

        // DROPDOWN
        DropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false },
            modifier = Modifier.background(Color(0xFF3A3A3C))
        ) {
            DropdownMenuItem(
                text = { Text("Leer / Ausblenden", color = Color.Gray) },
                onClick = { onSelect(null); expanded = false }
            )
            Divider(color = Color.Gray.copy(0.3f))

            availableFields.forEach { field ->
                DropdownMenuItem(
                    text = { Text(field.label, color = Color.White) },
                    onClick = {
                        onSelect(field.key)
                        expanded = false
                        if (isBadge) {
                            showSettingsDialog = true
                        }
                    }
                )
            }

            if (selectedFieldName != null && isBadge) {
                Divider(color = Color.Gray.copy(0.3f))
                DropdownMenuItem(
                    text = {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                Icons.Default.Settings,
                                null,
                                tint = Color(0xFFD4E3E8),
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(Modifier.width(8.dp))
                            Text("Stil anpassen", color = Color(0xFFD4E3E8))
                        }
                    },
                    onClick = {
                        expanded = false
                        showSettingsDialog = true
                    }
                )
            }
        }
    }

    // SETTINGS DIALOG (Vereinfacht: Nur 2 Optionen)
    if (showSettingsDialog) {
        AlertDialog(
            onDismissRequest = { showSettingsDialog = false },
            containerColor = Color(0xFF2C2C2E),
            title = { Text("Design wählen", color = Color.White, fontWeight = FontWeight.Bold) },
            text = {
                Column {
                    Text(
                        "Wie soll der Wert angezeigt werden?",
                        color = Color.Gray,
                        style = MaterialTheme.typography.labelMedium
                    )
                    Spacer(Modifier.height(16.dp))

                    // OPTION 1: PERSONEN
                    val isPersonStyle = (currentStyle == BadgeStyle.PERSON_TAG)
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                onStyleChange(
                                    BadgeStyle.PERSON_TAG,
                                    BadgeSuffix.PERSON_ICON
                                ); showSettingsDialog = false
                            }
                            .padding(vertical = 8.dp)
                    ) {
                        RadioButton(
                            selected = isPersonStyle,
                            onClick = {
                                onStyleChange(
                                    BadgeStyle.PERSON_TAG,
                                    BadgeSuffix.PERSON_ICON
                                ); showSettingsDialog = false
                            },
                            colors = RadioButtonDefaults.colors(
                                selectedColor = Color(0xFFD4E3E8),
                                unselectedColor = Color.Gray
                            )
                        )
                        Spacer(Modifier.width(8.dp))
                        Row(
                            modifier = Modifier
                                .background(
                                    Color(0xFF3A3A3C),
                                    RoundedCornerShape(8.dp)
                                )
                                .padding(horizontal = 6.dp, vertical = 2.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                Icons.Default.Person,
                                null,
                                tint = Color.LightGray,
                                modifier = Modifier.size(14.dp)
                            )
                            Spacer(Modifier.width(4.dp))
                            Text(
                                "2",
                                color = Color.LightGray,
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Spacer(Modifier.width(12.dp))
                        Text("Personen", color = Color.White)
                    }

                    // OPTION 2: MENGE
                    val isQuantityStyle = (currentStyle == BadgeStyle.QUANTITY_CIRCLE)
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                onStyleChange(
                                    BadgeStyle.QUANTITY_CIRCLE,
                                    BadgeSuffix.X_MULTIPLIER
                                ); showSettingsDialog = false
                            }
                            .padding(vertical = 8.dp)
                    ) {
                        RadioButton(
                            selected = isQuantityStyle,
                            onClick = {
                                onStyleChange(
                                    BadgeStyle.QUANTITY_CIRCLE,
                                    BadgeSuffix.X_MULTIPLIER
                                ); showSettingsDialog = false
                            },
                            colors = RadioButtonDefaults.colors(
                                selectedColor = Color(0xFFD4E3E8),
                                unselectedColor = Color.Gray
                            )
                        )
                        Spacer(Modifier.width(8.dp))
                        Box(
                            modifier = Modifier
                                .background(Color(0xFF48484A), CircleShape)
                                .padding(horizontal = 10.dp, vertical = 6.dp)
                        ) {
                            Text(
                                "1x",
                                color = Color.White,
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Spacer(Modifier.width(12.dp))
                        Text("Menge / Anzahl", color = Color.White)
                    }
                }
            },
            confirmButton = {}
        )
    }
}