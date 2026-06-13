package com.example.weather.data

import kotlinx.serialization.Serializable

@Serializable
data class SpiceItem(
    val id: Long = 0,
    val name: String,
    // val brand: String wurde entfernt
    val isOpen: Boolean,     // true = offen
    val weightInGrams: Int,  // z.B. 50
    val expiryDate: String?, // "YYYY-MM-DD"
    val quantity: Int
)