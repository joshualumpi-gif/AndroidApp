//package com.example.weather.ui.fridge
//
//import androidx.compose.foundation.background
//import androidx.compose.foundation.basicMarquee
//import androidx.compose.foundation.horizontalScroll
//import androidx.compose.foundation.layout.*
//import androidx.compose.foundation.rememberScrollState
//import androidx.compose.foundation.shape.CircleShape
//import androidx.compose.foundation.shape.RoundedCornerShape
//import androidx.compose.material.icons.Icons
//import androidx.compose.material.icons.filled.Group
//import androidx.compose.material.icons.filled.Person
//import androidx.compose.material.icons.filled.Warning
//import androidx.compose.material3.*
//import androidx.compose.runtime.*
//import androidx.compose.ui.Alignment
//import androidx.compose.ui.Modifier
//import androidx.compose.ui.graphics.Color
//import androidx.compose.ui.text.font.FontWeight
//import androidx.compose.ui.text.style.TextAlign
//import androidx.compose.ui.unit.dp
//import androidx.compose.ui.window.Dialog
//import com.example.weather.viewmodel.FridgeItemUi
//
//// ---------------------------------------------------------
//// NEU: Kompakte Personen-Anzeige (Icon + Zahl)
//// ---------------------------------------------------------
//@Composable
//fun PersonIndicator(count: Int) {
//    Row(
//        verticalAlignment = Alignment.CenterVertically,
//        modifier = Modifier
//            .background(Color(0xFF3A3A3C), RoundedCornerShape(8.dp)) // Leichter Hintergrund
//            .padding(horizontal = 6.dp, vertical = 2.dp)
//    ) {
//        // Wähle Icon: Einzelperson oder Gruppe
//        val icon = if (count > 1) Icons.Default.Group else Icons.Default.Person
//
//        Icon(
//            imageVector = icon,
//            contentDescription = null,
//            tint = Color.LightGray,
//            modifier = Modifier.size(14.dp)
//        )
//        Spacer(modifier = Modifier.width(4.dp))
//        Text(
//            text = "$count",
//            style = MaterialTheme.typography.labelMedium,
//            color = Color.LightGray,
//            fontWeight = FontWeight.Bold
//        )
//    }
//}
//
//@OptIn(ExperimentalMaterial3Api::class)
//@Composable
//fun FridgeItemRow(
//    item: FridgeItemUi, // WICHTIG: Nimmt jetzt das optimierte UI Objekt!
//    onDeleteClick: () -> Unit,
//    onEditClick: () -> Unit
//) {
//    // Hier keine Berechnungen mehr! (Emoji, Farbe, Datum kommen fix und fertig an)
//
//    // Karte klickbar für Bearbeiten
//    Card(
//        onClick = onEditClick,
//        modifier = Modifier
//            .fillMaxWidth()
//            .padding(horizontal = 16.dp, vertical = 6.dp),
//        shape = RoundedCornerShape(20.dp),
//        colors = CardDefaults.cardColors(containerColor = Color(0xFF2C2C2E)),
//        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
//    ) {
//        Row(
//            modifier = Modifier
//                .fillMaxWidth()
//                .padding(vertical = 12.dp, horizontal = 16.dp),
//            verticalAlignment = Alignment.CenterVertically
//        ) {
//
//            Box(
//                modifier = Modifier
//                    .size(42.dp),
//                contentAlignment = Alignment.Center
//            ) {
//                if (item.emoji != null) {
//                    Box(
//                        modifier = Modifier
//                            .matchParentSize()
//                            .background(
//                                Color(0xFF3A3A3C),
//                                CircleShape
//                            ),
//                        contentAlignment = Alignment.Center
//                    ) {
//                        Text(text = item.emoji, style = MaterialTheme.typography.titleLarge)
//                    }
//                } else {
//                    // Buchstaben-Avatar
//                    val firstLetter =
//                        item.originalItem.name.firstOrNull()?.toString()?.uppercase() ?: "?"
//                    Box(
//                        modifier = Modifier
//                            .matchParentSize()
//                            .background(
//                                item.dynamicColor,
//                                CircleShape
//                            ), // Farbe kommt aus Ui Objekt
//                        contentAlignment = Alignment.Center
//                    ) {
//                        Text(
//                            text = firstLetter,
//                            style = MaterialTheme.typography.titleMedium,
//                            fontWeight = FontWeight.Bold,
//                            color = Color.Black.copy(alpha = 0.7f)
//                        )
//                    }
//                }
//            }
//
//            Spacer(modifier = Modifier.width(12.dp))
//
//            // --- 2. TEXT INFO ---
//            Column(
//                modifier = Modifier.weight(1f)
//            ) {
//                Text(
//                    text = item.originalItem.name,
//                    style = MaterialTheme.typography.titleMedium,
//                    fontWeight = FontWeight.Bold,
//                    color = Color.White,
//                    maxLines = 1, // Damit lange Namen nicht das Layout sprengen,
//                    modifier = Modifier.basicMarquee()
//                )
//                Spacer(modifier = Modifier.height(4.dp))
//                Text(
//                    text = "Eingefroren: ${item.displayDate}", // Datum kommt fertig formatiert
//                    style = MaterialTheme.typography.bodySmall,
//                    color = Color.Gray
//                )
//            }
//
//            Spacer(modifier = Modifier.width(8.dp))
//
//            // --- 3. RECHTER BEREICH (Personen & Menge) ---
//            Row(verticalAlignment = Alignment.CenterVertically) {
//
//                PersonIndicator(count = item.originalItem.forHowMany)
//                Spacer(modifier = Modifier.width(8.dp))
//
//
//                // Menge Badge
//                Box(
//                    modifier = Modifier
//                        .background(Color(0xFF48484A), CircleShape)
//                        .padding(horizontal = 10.dp, vertical = 6.dp)
//                ) {
//                    Text(
//                        text = "${item.originalItem.quantity}x",
//                        color = Color.White,
//                        style = MaterialTheme.typography.labelLarge,
//                        fontWeight = FontWeight.Bold
//                    )
//                }
//            }
//        }
//    }
//}
//
//@Composable
//fun ErrorDisplay(message: String) {
//    Box(
//        modifier = Modifier
//            .fillMaxSize()
//            .padding(16.dp), contentAlignment = Alignment.Center
//    ) {
//        Text(
//            text = "FEHLER: $message",
//            color = MaterialTheme.colorScheme.error,
//            textAlign = TextAlign.Center
//        )
//    }
//}
//
//@OptIn(ExperimentalMaterial3Api::class)
//@Composable
//fun FilterControls(
//    currentFridgeId: Int,
//    currentBoxId: Int,
//    onFilterChange: (Int, Int) -> Unit
//) {
//    val boxOptions = remember { (1..8).toList() }
//
//    Column(modifier = Modifier.fillMaxWidth()) {
//        Row(
//            modifier = Modifier
//                .fillMaxWidth()
//                .horizontalScroll(rememberScrollState())
//                .padding(horizontal = 16.dp, vertical = 8.dp),
//            horizontalArrangement = Arrangement.spacedBy(8.dp)
//        ) {
//            boxOptions.forEach { boxId ->
//                val isSelected = (currentBoxId == boxId)
//                val label = "Fach $boxId"
//
//                Surface(
//                    onClick = { onFilterChange(currentFridgeId, boxId) },
//                    shape = RoundedCornerShape(50),
//                    color = if (isSelected) Color(0xFF48484A) else Color(0xFF2C2C2E),
//                    contentColor = if (isSelected) Color.White else Color.Gray
//                ) {
//                    Text(
//                        text = label,
//                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
//                        style = MaterialTheme.typography.bodyMedium,
//                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
//                    )
//                }
//            }
//        }
//    }
//}
//
//@Composable
//fun DeleteConfirmationDialog(
//    title: String,
//    onConfirm: () -> Unit,
//    onDismiss: () -> Unit,
//    iconContent: @Composable () -> Unit, // Das Bild oben
//    detailsContent: @Composable () -> Unit // NEU: Flexibler Inhalt für die Details
//) {
//    Dialog(onDismissRequest = onDismiss) {
//        Card(
//            shape = RoundedCornerShape(24.dp),
//            colors = CardDefaults.cardColors(containerColor = Color(0xFF2C2C2E)),
//            elevation = CardDefaults.cardElevation(8.dp),
//            modifier = Modifier.fillMaxWidth()
//        ) {
//            Column(
//                modifier = Modifier.padding(24.dp),
//                horizontalAlignment = Alignment.CenterHorizontally
//            ) {
//                // 1. Das Icon oben (Groß)
//                Box(
//                    modifier = Modifier.size(80.dp),
//                    contentAlignment = Alignment.Center
//                ) {
//                    iconContent()
//                }
//
//                Spacer(modifier = Modifier.height(16.dp))
//
//                // 2. Titel (z.B. "Paprika löschen?")
//                Text(
//                    text = title,
//                    style = MaterialTheme.typography.headlineSmall,
//                    fontWeight = FontWeight.Bold,
//                    color = Color.White,
//                    textAlign = TextAlign.Center
//                )
//
//                Spacer(modifier = Modifier.height(16.dp))
//
//                // 3. Die Details (Marke, Status, MHD...)
//                // Hier rendern wir den übergebenen Block
//                detailsContent()
//
//                Spacer(modifier = Modifier.height(24.dp))
//
//                // 4. Buttons
//                Row(
//                    modifier = Modifier.fillMaxWidth(),
//                    horizontalArrangement = Arrangement.spacedBy(16.dp)
//                ) {
//                    Button(
//                        onClick = onDismiss,
//                        modifier = Modifier
//                            .weight(1f)
//                            .height(50.dp),
//                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF48484A)),
//                        shape = RoundedCornerShape(12.dp)
//                    ) {
//                        Text("Abbrechen", fontWeight = FontWeight.Bold, color = Color.White)
//                    }
//
//                    Button(
//                        onClick = onConfirm,
//                        modifier = Modifier
//                            .weight(1f)
//                            .height(50.dp),
//                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFE53935)),
//                        shape = RoundedCornerShape(12.dp)
//                    ) {
//                        Text("Löschen", fontWeight = FontWeight.Bold, color = Color.White)
//                    }
//                }
//            }
//        }
//    }
//}