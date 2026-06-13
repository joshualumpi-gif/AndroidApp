package com.example.weather.ui.pager

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.weather.data.CustomPage
import com.example.weather.ui.custom.CustomPageViewModel
import com.example.weather.ui.custom.GenericItemScreen
import com.example.weather.viewmodel.GenericItemViewModel

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun DetailPagerScreen(
    initialPageIndex: Int,
    onBack: () -> Unit,
    // Callback für Navigation zum Bearbeiten
    onNavigateToEdit: (CustomPage) -> Unit,
    pageViewModel: CustomPageViewModel = viewModel()
) {
    val pages by pageViewModel.visiblePages.collectAsState()

    if (pages.isEmpty()) {
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator(color = Color(0xFFD4E3E8))
        }
        return
    }

    val pagerState = rememberPagerState(
        initialPage = initialPageIndex.coerceIn(0, pages.size - 1),
        pageCount = { pages.size }
    )

    HorizontalPager(
        state = pagerState,
        modifier = Modifier.fillMaxSize()
    ) { index ->
        val page = pages.getOrNull(index)

        if (page != null) {
            // WICHTIG: Eigenes ViewModel pro Seite (über Key identifiziert)
            val itemViewModel: GenericItemViewModel = viewModel(key = "vm_page_${page.id}")

            // Initiales Laden
            LaunchedEffect(page.id) {
                // FIX: Methode heißt 'loadData', nicht 'initById'
                itemViewModel.loadData(page.id)
            }

            GenericItemScreen(
                pageId = page.id,
                pageTitle = page.title, // Titel übergeben (falls der Screen ihn nutzt)
                onBack = onBack,
                viewModel = itemViewModel
            )
        }
    }
}