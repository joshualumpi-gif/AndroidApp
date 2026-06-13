package com.example.weather.ui.pager

import com.example.weather.data.CustomPage

sealed class PagerPage {
    object AllItems : PagerPage()
    object FridgeOld : PagerPage()
    object FridgeNew : PagerPage()
    object Flour : PagerPage()
    object Spices : PagerPage()
    object General : PagerPage() // <-- NEU

    // Custom Pages sind vorerst deaktiviert, aber wir lassen die Klasse hier, damit nix abstürzt
    data class Custom(val config: CustomPage) : PagerPage()
}