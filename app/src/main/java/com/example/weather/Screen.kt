package com.example.weather

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.Cloud
import androidx.compose.material.icons.filled.Kitchen
import androidx.compose.material.icons.filled.List
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Shop
import androidx.compose.ui.graphics.vector.ImageVector
import java.net.URLEncoder

sealed class Screen(val route: String, val title: String, val icon: ImageVector) {
    object Fridge : Screen("fridge_selection", "Kühlschrank", Icons.Default.Kitchen)
    object Flour : Screen("flour_list", "Mehlvorrat", Icons.Default.Shop)
    object Spices : Screen("spice_list", "Gewürze", Icons.AutoMirrored.Filled.List)

    object PageBuilder : Screen("page_builder", "Seite erstellen", Icons.Default.Build)

    // Hilfsfunktion für dynamische Routen
    fun withArgs(vararg args: Any): String {
        return buildString {
            append(route)
            args.forEach { arg -> append("/$arg") }
        }
    }
}