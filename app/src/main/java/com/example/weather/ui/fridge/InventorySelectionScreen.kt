package com.example.weather.ui.fridge

import android.util.Log // WICHTIG für Debugging
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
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
import com.example.weather.network.Config // Deine Config Klasse
import com.example.weather.ui.custom.CustomPageViewModel
import com.example.weather.ui.custom.PAGE_THEMES // Importiere die Map aus PageBuilderScreen oder definiere sie hier lokal

// Falls PAGE_THEMES nicht gefunden wird, hier lokal (oder besser in einer Utils Datei):
private val LOCAL_THEME_MAP = mapOf(
    "COMIC" to R.drawable.fridge_all,
    "BLUE" to R.drawable.fridge_new,
    "ORANGE" to R.drawable.fridge_old,
    "FLOUR" to R.drawable.flour,
    "GENERAL" to R.drawable.general
)

@Composable
fun InventorySelectionScreen(
    viewModel: CustomPageViewModel = viewModel(),
    onNavigateToPager: (Int) -> Unit,
    onNavigateToBuilder: () -> Unit
) {
    val pages by viewModel.visiblePages.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()

    Scaffold(
        containerColor = Color(0xFF1C1C1E),
        floatingActionButton = {
            FloatingActionButton(
                onClick = onNavigateToBuilder,
                containerColor = Color(0xFFD4E3E8),
                contentColor = Color(0xFF2C2C2E)
            ) { Icon(Icons.Default.Add, "Neu") }
        }
    ) { paddingValues ->

        if (isLoading && pages.isEmpty()) {
            Box(Modifier.fillMaxSize().padding(paddingValues), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = Color(0xFFD4E3E8))
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
                    .padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(24.dp),
                contentPadding = PaddingValues(bottom = 80.dp)
            ) {
                itemsIndexed(pages) { index, page ->

                    // 1. URL über Config holen
                    val imageUrl = Config.getImageUrl(page.customImageFileName)

                    // 2. DEBUG LOGGING
                    Log.d("ImageDebug", "Hauptscreen Item [$index]: '${page.title}' -> URL: $imageUrl (File: ${page.customImageFileName})")

                    // 3. Fallback Bild bestimmen
                    // Nutze PAGE_THEMES wenn verfügbar, sonst lokale Map
                    val themeId = page.themeId ?: "COMIC"
                    val fallbackRes = try {
                        com.example.weather.ui.custom.PAGE_THEMES[themeId] ?: R.drawable.fridge_all
                    } catch (e: Exception) {
                        LOCAL_THEME_MAP[themeId] ?: R.drawable.fridge_all
                    }

                    BigInventoryCardDynamic(
                        title = page.title,
                        imageUrl = imageUrl,
                        fallbackRes = fallbackRes,
                        onClick = { onNavigateToPager(index) }
                    )
                }

                item {
                    CreateNewCategoryCard(onClick = onNavigateToBuilder)
                }
            }
        }
    }
}

@Composable
fun BigInventoryCardDynamic(
    title: String,
    imageUrl: String?,
    fallbackRes: Int,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth(0.9f)
            .height(220.dp)
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(16.dp),
        elevation = CardDefaults.cardElevation(8.dp)
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            AsyncImage(
                model = ImageRequest.Builder(LocalContext.current)
                    .data(imageUrl)
                    .diskCachePolicy(CachePolicy.ENABLED)
                    .crossfade(true)
                    .build(),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize(),
                error = painterResource(fallbackRes), // Zeige Fallback bei Fehler
                fallback = painterResource(fallbackRes) // Zeige Fallback bei null URL
            )

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .align(Alignment.BottomCenter)
                    .height(80.dp)
                    .background(Brush.verticalGradient(listOf(Color.Transparent, Color.Black.copy(0.8f))))
            )
            Text(
                text = title,
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
                color = Color.White,
                modifier = Modifier.align(Alignment.BottomStart).padding(16.dp)
            )
        }
    }
}

@Composable
fun CreateNewCategoryCard(onClick: () -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth(0.9f)
            .height(100.dp)
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFF2C2C2E)),
        border = BorderStroke(1.dp, Color.Gray.copy(0.5f))
    ) {
        Row(
            modifier = Modifier.fillMaxSize(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Box(
                modifier = Modifier.size(40.dp).background(Color(0xFFD4E3E8), CircleShape),
                contentAlignment = Alignment.Center
            ) { Icon(Icons.Default.Add, null, tint = Color.Black) }
            Spacer(Modifier.width(16.dp))
            Text(
                "Neue Kategorie erstellen",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = Color.White
            )
        }
    }
}