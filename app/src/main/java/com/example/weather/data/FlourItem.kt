package com.example.weather.data

import kotlinx.serialization.Serializable

@Serializable
data class FlourItem(
    val id: Long = 0,
    val name: String,         // z.B. "Dinkel 630" (Dient als Gruppen-Header)
    val expiryDate: String?,  // Format "YYYY-MM-DD"
    val weightInKg: Double,   // z.B. 1.0 oder 2.5
    val quantity: Int         // Anzahl der Packungen
)