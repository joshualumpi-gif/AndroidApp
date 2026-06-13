package com.example.weather.ui.custom

import android.content.Context
import coil.ImageLoader
import coil.disk.DiskCache
import coil.memory.MemoryCache
import coil.request.CachePolicy
import coil.util.DebugLogger

// Diese Funktion rufen wir einmal beim Start auf
fun getAsyncImageLoader(context: Context): ImageLoader {
    return ImageLoader.Builder(context)
        // 1. Arbeitsspeicher-Cache (für sofortiges Anzeigen beim Scrollen)
        .memoryCache {
            MemoryCache.Builder(context)
                .maxSizePercent(0.25) // Nutze 25% des freien RAMs
                .build()
        }
        // 2. Festplatten-Cache (damit Bilder auch nach App-Neustart da sind)
        .diskCache {
            DiskCache.Builder()
                .directory(context.cacheDir.resolve("image_cache"))
                .maxSizePercent(0.05) // Nutze bis zu 5% Speicherplatz für Bilder
                .build()
        }
        // Strategie: Erst Speicher, dann Platte, dann Netzwerk
        .memoryCachePolicy(CachePolicy.ENABLED)
        .diskCachePolicy(CachePolicy.ENABLED)
        .networkCachePolicy(CachePolicy.ENABLED)
        // Optional: Hilft beim Debuggen, warum Bilder neu laden
        .logger(DebugLogger())
        .build()
}