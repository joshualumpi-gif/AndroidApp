package com.example.weather.data

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class FridgeItem(
    val id: Int,

    @SerialName("fridge")
    val fridgeId: Int,

    val box: Int,
    val name: String,
    val quantity: Int,

    @SerialName("howMany")
    val forHowMany: Int,

    @SerialName("bought")
    val dateBought: String?,

    val deadline: String?,

    val type: List<String> = emptyList(),

    // NEU: Damit der Server "Alt" oder "Neu" bekommt
    val fridgeStatus: String? = null
)