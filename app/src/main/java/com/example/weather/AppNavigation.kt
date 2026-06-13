package com.example.weather

import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.weather.ui.custom.CustomPageViewModel
import com.example.weather.ui.custom.PageBuilderScreen
import com.example.weather.ui.fridge.InventorySelectionScreen
import com.example.weather.ui.pager.DetailPagerScreen

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WeatherAppNavHost() {
    val navController = rememberNavController()

    Scaffold(
        containerColor = Color(0xFF1C1C1E),
        contentWindowInsets = WindowInsets(0.dp)
    ) { padding ->

        NavHost(
            navController = navController,
            startDestination = "fridge_selection", // Oder Screen.Fridge.route, wenn du ein Enum hast
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {

            // 1. HAUPTMENÜ
            composable("fridge_selection") {
                InventorySelectionScreen(
                    onNavigateToPager = { index ->
                        navController.navigate("detail_pager/$index")
                    },
                    onNavigateToBuilder = {
                        // Ohne ID = Neue Seite erstellen
                        navController.navigate("page_builder")
                    }
                )
            }

            // 2. DETAIL PAGER
            composable(
                route = "detail_pager/{startIndex}",
                arguments = listOf(navArgument("startIndex") { type = NavType.IntType })
            ) { backStackEntry ->
                val index = backStackEntry.arguments?.getInt("startIndex") ?: 0

                DetailPagerScreen(
                    initialPageIndex = index,
                    onBack = { navController.popBackStack() },
                    // FIX: Hier übergeben wir die Navigation zum Bearbeiten
                    onNavigateToEdit = { page ->
                        navController.navigate("page_builder?pageId=${page.id}")
                    }
                )
            }

            // 3. PAGE BUILDER (Neu oder Bearbeiten)
            composable(
                route = "page_builder?pageId={pageId}",
                arguments = listOf(
                    navArgument("pageId") {
                        type = NavType.LongType
                        defaultValue = -1L // -1 Signalisiert "Neue Seite"
                    }
                )
            ) { backStackEntry ->
                val pageId = backStackEntry.arguments?.getLong("pageId") ?: -1L
                val vm: CustomPageViewModel = viewModel() // Eigenes VM Instanz oder Shared, je nach Bedarf

                PageBuilderScreen(
                    pageIdToEdit = pageId, // ID an den Screen übergeben
                    viewModel = vm,
                    onFinished = { navController.popBackStack() }
                )
            }
        }
    }
}