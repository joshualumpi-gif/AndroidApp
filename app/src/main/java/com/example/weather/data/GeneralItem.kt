package com.example.weather.data

import kotlinx.serialization.Serializable

@Serializable
data class GeneralItem(
    val id: Long = 0,
    val name: String,
    val iconName: String, // Referenz auf das Icon
    val quantity: Int = 1, // NEU: Standard 1
    val category: String? = null, // <--- Fragezeichen macht es "nullable"
    val expiryDate: String? = null,
    val boughtDate: String? = null
)