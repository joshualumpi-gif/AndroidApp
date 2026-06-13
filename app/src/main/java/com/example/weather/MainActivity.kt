package com.example.weather

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import coil.Coil
import coil.ImageLoader
import coil.disk.DiskCache
import coil.memory.MemoryCache
import com.example.weather.ui.custom.getAsyncImageLoader

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val imageLoader = ImageLoader.Builder(this)
            .memoryCache {
                MemoryCache.Builder(this)
                    .maxSizePercent(0.25) // 25% des RAMs für Bilder
                    .build()
            }
            .diskCache {
                DiskCache.Builder()
                    .directory(cacheDir.resolve("image_cache")) // Ordner für Bilder
                    .maxSizePercent(0.05) // 5% des Speicherplatzes
                    .build()
            }
            // Optional: Crossfade für schöneres Laden global aktivieren
            .crossfade(true)
            .build()

        // 2. Global setzen
        Coil.setImageLoader(imageLoader)


        setContent {
            WeatherAppNavHost()
        }
    }
}