package com.example.weather.data

/**
 * Ein UI-Modell, das eine Auswahlmöglichkeit auf dem [FridgeSelectionScreen] darstellt.
 * Dies ist *kein* DTO von der API.
 */
data class FridgeOption(
    /** Die ID, die beim Navigieren übergeben wird (z.B. die Kühlschrank-ID). */
    val id: Int,
    /** Der Hauptname, der auf der Karte angezeigt wird (z.B. "Alt", "Neu"). */
    val name: String,
    /** Die Beschreibung unter dem Namen. */
    val description: String,
    /** (Optional) Eine Ressourcen-ID für ein zukünftiges Icon. */
    val iconResId: Int? = null
)