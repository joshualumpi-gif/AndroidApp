package com.example.weather.ui.custom

import android.util.Log
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.basicMarquee
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.BiasAlignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage
import coil.request.CachePolicy
import coil.request.ImageRequest
import com.example.weather.R
import com.example.weather.data.*
import com.example.weather.network.Config
import com.example.weather.ui.general.EmojiLogic
import com.example.weather.viewmodel.GenericItemViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GenericItemScreen(
    pageId: Long,
    pageTitle: String,
    onBack: () -> Unit,
    onNavigateToEdit: (CustomPage) -> Unit, // Das ist wichtig!
    viewModel: GenericItemViewModel = viewModel()
) {
    LaunchedEffect(pageId) { viewModel.loadData(pageId) }

    val items by viewModel.visibleItems.collectAsState()
    val pageConfig by viewModel.pageConfig.collectAsState()

    val searchQuery by viewModel.searchQuery.collectAsState()
    val sortOption by viewModel.sortOption.collectAsState()
    val sortOrder by viewModel.sortOrder.collectAsState()
    var isFilterExpanded by remember { mutableStateOf(false) }
    var activeDropdown by remember { mutableStateOf<String?>(null) }

    var showEditItemDialog by remember { mutableStateOf(false) }
    var itemToEdit by remember { mutableStateOf<GenericItem?>(null) }

    // HIER WURDE DER STRUKTUR-DIALOG ENTFERNT

    if (pageConfig == null) {
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator(color = Color(0xFFD4E3E8))
        }
        return
    }
    val currentConfig = pageConfig!!
    val headerRes = PAGE_THEMES[currentConfig.themeId ?: "COMIC"] ?: R.drawable.fridge_all

    Scaffold(
        containerColor = Color(0xFF1C1C1E)
    ) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(top = padding.calculateTopPadding())
        ) {

            Column(modifier = Modifier.fillMaxSize()) {

                // --- HEADER ---
                Box(modifier = Modifier.fillMaxWidth()) {
                    val modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 16.dp, end = 16.dp, top = 16.dp)
                        .aspectRatio(30f / 12f)
                        .clip(RoundedCornerShape(16.dp))

                    val imageUrl = Config.getImageUrl(currentConfig.customImageFileName)

                    if (imageUrl != null) {
                        AsyncImage(
                            model = ImageRequest.Builder(LocalContext.current)
                                .data(imageUrl)
                                .diskCachePolicy(CachePolicy.ENABLED)
                                .networkCachePolicy(CachePolicy.ENABLED)
                                .crossfade(true)
                                .build(),
                            contentDescription = "Header Bild",
                            alignment = BiasAlignment(0f, currentConfig.imageOffsetY ?: 0f),
                            contentScale = ContentScale.Crop,
                            modifier = modifier,
                            error = painterResource(headerRes)
                        )
                    } else {
                        Image(
                            painter = painterResource(id = headerRes),
                            contentDescription = "Header Theme",
                            alignment = BiasAlignment(0f, -0.5f),
                            contentScale = ContentScale.Crop,
                            modifier = modifier
                        )
                    }

                    // Zurück
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier
                            .align(Alignment.TopStart)
                            .padding(24.dp)
                            .background(Color.Black.copy(0.4f), CircleShape)
                            .size(36.dp)
                    ) {
                        Icon(
                            Icons.Default.ArrowBack,
                            null,
                            tint = Color.White,
                            modifier = Modifier.size(20.dp)
                        )
                    }

                    // FIX: Einstellungen (Zahnrad) -> Navigiert jetzt zum Builder!
                    IconButton(
                        onClick = { onNavigateToEdit(currentConfig) }, // <-- Hier die Navigation!
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(24.dp)
                            .background(Color.Black.copy(0.4f), CircleShape)
                            .size(36.dp)
                    ) {
                        Icon(
                            Icons.Default.Settings,
                            null,
                            tint = Color.White,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // --- LISTE ---
                if (items.isEmpty()) {
                    Box(Modifier
                        .fillMaxWidth()
                        .weight(1f), contentAlignment = Alignment.Center) {
                        Text("Keine Einträge", color = Color.Gray)
                    }
                } else {
                    LazyColumn(
                        modifier = Modifier.weight(1f),
                        contentPadding = PaddingValues(bottom = 100.dp)
                    ) {
                        item {
                            FilterSection(
                                isExpanded = isFilterExpanded,
                                onToggle = { isFilterExpanded = !isFilterExpanded },
                                searchQuery = searchQuery,
                                onSearchChange = viewModel::updateSearchQuery,
                                sortOption = sortOption,
                                onSortOptionChange = viewModel::setSortOption,
                                sortOrder = sortOrder,
                                onSortOrderChange = viewModel::setSortOrder,
                                activeDropdown = activeDropdown,
                                onDropdownChange = { activeDropdown = it },
                                onReset = viewModel::resetFilters,
                                itemCount = items.size
                            )
                            Spacer(Modifier.height(8.dp))
                        }

                        items(items, key = { it.id }) { item ->
                            key(item.id, currentConfig.layoutConfigJson) {
                                GenericItemRow(
                                    item = item,
                                    page = currentConfig,
                                    onClick = { itemToEdit = item; showEditItemDialog = true }
                                )
                            }
                        }
                    }
                }
            }

            // --- FABs ---
            Box(Modifier
                .align(Alignment.BottomEnd)
                .padding(24.dp)) {
                FloatingActionButton(
                    onClick = { itemToEdit = null; showEditItemDialog = true },
                    containerColor = Color(0xFFD4E3E8), contentColor = Color(0xFF2C2C2E)
                ) { Icon(Icons.Default.Add, "Neu") }
            }
        }
    }

    // --- ITEM EDIT DIALOG ---
    if (showEditItemDialog) {
        DynamicEditDialog(
            pageConfig = currentConfig,
            item = itemToEdit ?: GenericItem(pageId = pageId, name = "", dataJson = "{}"),
            onDismiss = { showEditItemDialog = false },
            onSave = { newItem ->
                if (newItem.id == 0L) viewModel.addItem(newItem)
                else viewModel.updateItem(newItem)
                showEditItemDialog = false
            },
            onDelete = {
                if (itemToEdit != null) viewModel.deleteItem(itemToEdit!!)
                showEditItemDialog = false
            }
        )
    }
}

// ... Hier deine Rows und Helper (unverändert) ...
@Composable
fun GenericItemRow(item: GenericItem, page: CustomPage, onClick: () -> Unit) {
    val data = remember(item.dataJson) { item.getValues() };
    val layoutConfig = remember(page.layoutConfigJson) { page.getLayout() };
    val subtitleValue =
        if (layoutConfig.subtitleKey != null) data[layoutConfig.subtitleKey] else null;
    val badge1Value =
        if (layoutConfig.secondaryBadgeKey != null) data[layoutConfig.secondaryBadgeKey] else null;
    val badge2Value =
        if (layoutConfig.primaryBadgeKey != null) data[layoutConfig.primaryBadgeKey] else null;
    val emoji = remember(item.name) { EmojiLogic.determineIcon(item.name) }; Card(
        onClick = onClick,
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 6.dp),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFF2C2C2E)),
        elevation = CardDefaults.cardElevation(0.dp)
    ) {
        Row(
            modifier = Modifier
                .padding(12.dp, 16.dp)
                .fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                Modifier
                    .size(42.dp)
                    .background(Color(0xFF3A3A3C), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    emoji,
                    style = MaterialTheme.typography.titleLarge
                )
            }; Spacer(Modifier.width(12.dp)); Column(Modifier.weight(1f)) {
            Text(
                item.name,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = Color.White,
                maxLines = 1,
                modifier = Modifier.basicMarquee()
            ); if (!subtitleValue.isNullOrEmpty()) {
            val prefix =
                if (layoutConfig.subtitlePrefix.isNotBlank()) "${layoutConfig.subtitlePrefix} " else "";
            val display = if (subtitleValue.contains("-") && subtitleValue.length == 10) formatMhd(
                subtitleValue
            ) else subtitleValue; Spacer(Modifier.height(4.dp)); Text(
                "$prefix$display",
                style = MaterialTheme.typography.bodySmall,
                color = Color(0xFF8E8E93)
            )
        }
        }; Spacer(Modifier.width(8.dp)); Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            if (!badge1Value.isNullOrEmpty()) PreviewBadge(
                badge1Value,
                layoutConfig.secondaryBadgeStyle,
                layoutConfig.secondaryBadgeSuffix,
                Color(0xFF3A3A3C)
            ); if (!badge2Value.isNullOrEmpty()) PreviewBadge(
            badge2Value,
            layoutConfig.primaryBadgeStyle,
            layoutConfig.primaryBadgeSuffix,
            Color(0xFF48484A)
        ); Box(
            Modifier
                .background(Color(0xFF3A3A3C), RoundedCornerShape(8.dp))
                .padding(horizontal = 10.dp, vertical = 6.dp)
        ) {
            Text(
                "${item.quantity}x",
                color = Color.White,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Bold
            )
        }
        }
        }
    }
}

fun formatMhd(dateString: String): String {
    return try {
        val parts =
            dateString.split("-"); if (parts.size == 3) "${parts[1]}/${parts[0]}" else dateString
    } catch (e: Exception) {
        dateString
    }
}

@Composable
fun FilterSection(
    isExpanded: Boolean,
    onToggle: () -> Unit,
    searchQuery: String,
    onSearchChange: (String) -> Unit,
    sortOption: GenericSortOption,
    onSortOptionChange: (GenericSortOption) -> Unit,
    sortOrder: SortOrder,
    onSortOrderChange: (SortOrder) -> Unit,
    activeDropdown: String?,
    onDropdownChange: (String?) -> Unit,
    onReset: () -> Unit,
    itemCount: Int
) {
    Column {
        Row(
            Modifier
                .fillMaxWidth()
                .clickable(onClick = onToggle)
                .padding(24.dp, 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column {
                Text(
                    "Filter & Sortierung",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                ); if (!isExpanded) Text(
                "$itemCount Einträge",
                style = MaterialTheme.typography.bodySmall,
                color = Color.Gray
            )
            }; Icon(
            if (isExpanded) Icons.Default.KeyboardArrowUp else Icons.Default.KeyboardArrowDown,
            null,
            tint = Color.Gray
        )
        }; AnimatedVisibility(visible = isExpanded) {
        Card(
            Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = Color(0xFF2C2C2E))
        ) {
            Column(Modifier.padding(16.dp)) {
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    Box(Modifier.weight(1f)) {
                        SortDropdown(
                            sortOption.label,
                            activeDropdown == "opt",
                            { onDropdownChange(if (activeDropdown == "opt") null else "opt") },
                            { onDropdownChange(null) }) {
                            GenericSortOption.values().forEach { opt ->
                                DropdownMenuItem(text = {
                                    Text(
                                        opt.label,
                                        color = Color.White
                                    )
                                }, onClick = { onSortOptionChange(opt); onDropdownChange(null) })
                            }
                        }
                    }; Box(Modifier.weight(1f)) {
                    SortDropdown(
                        sortOrder.label,
                        activeDropdown == "ord",
                        { onDropdownChange(if (activeDropdown == "ord") null else "ord") },
                        { onDropdownChange(null) }) {
                        SortOrder.values().forEach { order ->
                            DropdownMenuItem(text = {
                                Text(
                                    order.label,
                                    color = Color.White
                                )
                            }, onClick = { onSortOrderChange(order); onDropdownChange(null) })
                        }
                    }
                }
                }; Spacer(Modifier.height(16.dp)); Divider(color = Color.Gray.copy(0.2f)); Spacer(
                Modifier.height(16.dp)
            ); FilterLabel("Name"); FilterTextField(
                searchQuery,
                onSearchChange,
                "Suchen..."
            ); Spacer(Modifier.height(24.dp)); Button(
                onReset,
                Modifier
                    .fillMaxWidth()
                    .height(40.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF48484A)),
                shape = RoundedCornerShape(12.dp)
            ) { Text("Filter zurücksetzen", color = Color.White) }
            }
        }
    }
    }
}