package com.example.weather.data

import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

// --- HELPER EXTENSIONS ---

fun GenericItem.toSpiceItem(): SpiceItem {
    val map = this.getDataMap()
    return SpiceItem(
        id = this.id, // Wir nutzen die Generic ID
        name = this.name,
        quantity = this.quantity,
        // JSON Felder auslesen (mit Standardwerten falls leer)
        weightInGrams = map["weight"]?.toIntOrNull() ?: 0,
        isOpen = map["isOpen"]?.toBooleanStrictOrNull() ?: false,
        expiryDate = map["expiry"]
    )
}

fun GenericItem.toFlourItem(): FlourItem {
    val map = this.getDataMap()
    return FlourItem(
        id = this.id,
        name = this.name,
        quantity = this.quantity,
        weightInKg = map["weight"]?.toDoubleOrNull() ?: 0.0,
        expiryDate = map["expiry"]
    )
}

fun GenericItem.toGeneralItem(): GeneralItem {
    val map = this.getDataMap()
    return GeneralItem(
        id = this.id,
        name = this.name,
        quantity = this.quantity,
        iconName = map["icon"] ?: "📦",
        category = map["category"],
        expiryDate = map["expiry"],
        boughtDate = map["bought"]
    )
}

fun GenericItem.toFridgeItem(): FridgeItem {
    val map = this.getDataMap()

    // Mapping von Text ("Alt"/"Neu") zurück zu ID (1/2) für die alte Logik
    val locString = map["location"] ?: "Neu"
    val fId = if (locString == "Alt") 1 else 2

    return FridgeItem(
        id = this.id.toInt(), // Achtung: FridgeItem nutzte Int, Generic nutzt Long
        fridgeId = fId,
        box = map["box"]?.toIntOrNull() ?: 1,
        name = this.name,
        quantity = this.quantity,
        forHowMany = 0, // Haben wir im Generic evtl. nicht, oder map["forHowMany"]
        dateBought = map["bought"],
        deadline = map["expiry"],
        type = emptyList(), // Ignorieren wir vorerst
        fridgeStatus = locString
    )
}