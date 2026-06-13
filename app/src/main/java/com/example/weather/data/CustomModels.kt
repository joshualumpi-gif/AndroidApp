package com.example.weather.data

import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonElement

// Robuster JSON Parser
private val lenientJson = Json {
    ignoreUnknownKeys = true
    coerceInputValues = true
    encodeDefaults = true
}

// --- ENUMS HIERHER VERSCHOBEN & SERIALIZABLE GEMACHT ---
@Serializable
enum class GenericSortOption(val label: String) {
    NAME("Name"), QUANTITY("Menge"), DATE("Datum"), VALUE("Wert")
}

@Serializable
enum class SortOrder(val label: String) {
    ASC("Aufsteigend"), DESC("Absteigend")
}

// 1. Feld Typen
enum class FieldType {
    TEXT, NUMBER_COUNTER, NUMBER_DECIMAL, DATE, CHIP_SINGLE, SWITCH
}

// 2. Badge Styles
@Serializable
enum class BadgeStyle {
    QUANTITY_CIRCLE, PERSON_TAG, STANDARD_CHIP
}

// 3. Badge Suffix
@Serializable
enum class BadgeSuffix {
    NONE, X_MULTIPLIER, PERSON_ICON
}

// 4. Feld Definition
@Serializable
data class FieldDefinition(
    val key: String,
    val label: String,
    val type: FieldType,
    val options: List<String> = emptyList()
)

// 5. Layout Konfiguration (ERWEITERT UM SORTIERUNG)
@Serializable
data class PageLayoutConfig(
    // Layout
    val subtitleKey: String? = null,
    val subtitlePrefix: String = "",
    val primaryBadgeKey: String? = null,
    val primaryBadgeStyle: BadgeStyle = BadgeStyle.QUANTITY_CIRCLE,
    val primaryBadgeSuffix: BadgeSuffix = BadgeSuffix.X_MULTIPLIER,
    val secondaryBadgeKey: String? = null,
    val secondaryBadgeStyle: BadgeStyle = BadgeStyle.PERSON_TAG,
    val secondaryBadgeSuffix: BadgeSuffix = BadgeSuffix.PERSON_ICON,

    // NEU: Standard-Filter pro Liste
    val defaultSortOption: GenericSortOption = GenericSortOption.NAME,
    val defaultSortOrder: SortOrder = SortOrder.ASC
)

// 6. Custom Page
@Serializable
data class CustomPage(
    val id: Long = 0,
    val title: String,
    val themeId: String? = "COMIC",
    val customImageFileName: String? = null,
    val imageOffsetY: Float? = 0.0f,
    @kotlinx.serialization.Transient
    val localImageUploadPath: String? = null,
    val fieldsConfigJson: String = "[]",
    val layoutConfigJson: String? = null
) {
    fun getFields(): List<FieldDefinition> {
        return try {
            if (fieldsConfigJson.isEmpty()) emptyList()
            else lenientJson.decodeFromString(fieldsConfigJson)
        } catch (e: Exception) { emptyList() }
    }

    fun getLayout(): PageLayoutConfig {
        return try {
            if (layoutConfigJson.isNullOrEmpty()) PageLayoutConfig()
            else lenientJson.decodeFromString(layoutConfigJson)
        } catch (e: Exception) { PageLayoutConfig() }
    }
}

// 7. Generic Item
@Serializable
data class GenericItem(
    val id: Long = 0,
    val pageId: Long? = null,
    val name: String,
    val quantity: Int = 1,
    val dataJson: String = "{}",
    val owner: JsonElement? = null,
    val createdAt: String? = null,
    val updatedAt: String? = null
) {
    fun getValues(): Map<String, String> {
        return try {
            if (dataJson.isBlank()) emptyMap()
            else lenientJson.decodeFromString(dataJson)
        } catch (e: Exception) {
            emptyMap()
        }
    }
    fun getDataMap() = getValues()
}