package com.example.weather.ui.general

import kotlin.math.abs

object EmojiLogic {

    // Unser erweitertes "Wissen" für ALLE Bereiche
    private val knowledgeBase = mapOf(
        // --- SPEZIAL-GEWÜRZE (Optimiert) ---
        "magic dust" to "✨",
        "mama mia" to "🍝", // Azafran Mama Mia -> Pasta statt Flagge
        "azafran" to "🥘", // Azafran allgemein -> Paella/Kochen
        "chili con carne" to "🥘",
        "bolognese" to "🍝",
        "geräuchert" to "🔥",
        "rub" to "🔥", // Rub -> Feuer/Grill statt Fleisch!
        "steak" to "🔥", // Steak Gewürz -> Feuer
        "hähnchengewürz" to "🍗", "chicken" to "🍗",
        "pommes salz" to "🍟",
        "rührei" to "🍳",
        "gyros" to "🇬🇷",

        // --- GEWÜRZE & BACKZUTATEN ---
        "salz" to "🧂", "meersalz" to "🧂", "fleur de sel" to "🧂",
        "pfeffer" to "⚫", "buntpfeffer" to "⚫",

        // PAPRIKA & CHILI (Jetzt einheitlich scharfes Icon)
        "chili" to "🌶️", "cayenne" to "🌶️", "scharf" to "🌶️", "jalapeno" to "🌶️",
        "paprika" to "🌶️", "edelsüß" to "🌶️", "rosenscharf" to "🌶️", // Alles Chili-Icon

        "curry" to "🍛", "kurkuma" to "🍛", "safran" to "🍛", "cumin" to "🍛", "kreuzkümmel" to "🍛",
        "zimt" to "🪵", "cinnamon" to "🪵",
        "zucker" to "🍬", "puderzucker" to "🍬", "rohrzucker" to "🍬", "candis" to "🍬",
        "vanille" to "🍦", "vanillin" to "🍦", "tonka" to "🫘",
        "muskat" to "🌰",
        "ingwer" to "🫚",
        "nelke" to "🌸",
        "anis" to "⭐", "sternanis" to "⭐",
        "kümmel" to "🌾",
        "lorbeer" to "🍃",
        "basilikum" to "🌿", "oregano" to "🌿", "thymian" to "🌿", "rosmarin" to "🌿",
        "kräuter" to "🌿", "petersilie" to "🌿", "schnittlauch" to "🌿", "dill" to "🌿",
        "majoran" to "🌿", "salbei" to "🌿", "minze" to "🌿", "koriander" to "🌿",
        "backpulver" to "🧁", "natron" to "🧁", "hefe" to "🍞", "gelatine" to "🍮",
        "brühe" to "🥣", "fond" to "🥣", "stock" to "🥣",
        "essig" to "🏺", "balsamico" to "🏺",
        "öl" to "🫗", "olivenöl" to "🫗", "rapsöl" to "🫗", "sonnenblumenöl" to "🫗",

        // --- GETREIDE & BEILAGEN ---
        "reis" to "🍚", "basmati" to "🍚", "jasmin" to "🍚", "risotto" to "🍚",
        "weizen" to "🌾", "roggen" to "🌾", "dinkel" to "🌾", "hafer" to "🌾", "gerste" to "🌾",
        "hirse" to "🌾", "buchweizen" to "🌾", "quinoa" to "🌾", "amaranth" to "🌾",
        "couscous" to "🌾", "bulgur" to "🌾", "grieß" to "🌾", "graupen" to "🌾",
        "mehl" to "🌾", "stärke" to "🌾", "paniermehl" to "🌾",
        "mais" to "🌽", "polenta" to "🌽",
        "müsli" to "🥣", "haferflocken" to "🥣", "cornflakes" to "🥣", "porridge" to "🥣",
        "kartoffel" to "🥔", "kroketten" to "🥔", "püree" to "🥔", "knödel" to "🥔", "klöße" to "🥔",

        // --- NUDELN & PASTA ---
        "nudel" to "🍝", "pasta" to "🍝", "spaghetti" to "🍝",
        "penne" to "🍝", "fusilli" to "🍝", "farfalle" to "🍝", "makkaroni" to "🍝",
        "tortellini" to "🍝", "ravioli" to "🍝", "lasagne" to "🍝", "cannelloni" to "🍝",
        "gnocchi" to "🍝", "spätzle" to "🍝", "schupfnudel" to "🍝", "maultasche" to "🥟",
        "tagliatelle" to "🍝", "linguine" to "🍝", "rigatoni" to "🍝", "pesto" to "🍝",
        "mie" to "🍜", "ramen" to "🍜", "udon" to "🍜", "glasnudel" to "🍜", "reisnudel" to "🍜", "soba" to "🍜",

        // ESSEN - BASICS
        "pizza" to "🍕", "burger" to "🍔", "pommes" to "🍟", "hotdog" to "🌭",
        "sandwich" to "🥪", "taco" to "🌮", "burrito" to "🌯", "döner" to "🥙",
        "ei" to "🥚", "eier" to "🥚", "kochen" to "🍳",
        "suppe" to "🍲", "eintopf" to "🍲",
        "salat" to "🥗",
        "brot" to "🍞", "toast" to "🍞", "brötchen" to "🍞", "semmel" to "🍞", "baguette" to "🥖", "croissant" to "🥐", "brezel" to "🥨", "bagel" to "🥯", "pancake" to "🥞", "waffel" to "🧇",

        // FLEISCH & FISCH
        "fleisch" to "🥩", "schnitzel" to "🥩", "hack" to "🥩", "speck" to "🥓", "bacon" to "🥓",
        "wurst" to "🌭", "würstchen" to "🌭", "bratwurst" to "🌭",
        "salami" to "🍖", "schinken" to "🍖", "leberkäse" to "🍖",
        "hähnchen" to "🍗", "huhn" to "🍗", "pute" to "🍗", "flügel" to "🍗",
        "fisch" to "🐟", "lachs" to "🐟", "thunfisch" to "🐟", "forelle" to "🐟",
        "garnele" to "🍤", "shrimp" to "🍤", "muschel" to "🦪",

        // SÜSSES & SNACKS
        "keks" to "🍪", "cookie" to "🍪",
        "schoko" to "🍫", "praline" to "🍫", "nutella" to "🍫",
        "honig" to "🍯", "marmelade" to "🍓", "konfitüre" to "🍓",
        "torte" to "🎂", "kuchen" to "🍰", "muffin" to "🧁", "brownie" to "🧁",
        "eis" to "🍦", "sorbet" to "🍧",
        "donut" to "🍩", "berliner" to "🍩",
        "chips" to "🥔", "nuss" to "🥜", "erdnuss" to "🥜", "cashew" to "🥜",
        "popcorn" to "🍿", "bonbon" to "🍬", "gummibärchen" to "🧸",

        // MILCHPRODUKTE
        "milch" to "🥛", "kakao" to "🥛", "drink" to "🧃",
        "käse" to "🧀", "mozarella" to "🧀", "parmesan" to "🧀", "gouda" to "🧀", "feta" to "🧀", "frischkäse" to "🧀",
        "butter" to "🧈", "margarine" to "🧈",
        "joghurt" to "🥣", "quark" to "🥣", "skyr" to "🥣", "pudding" to "🍮",
        "sahne" to "🥛", "schmand" to "🥛", "creme fraiche" to "🥛",

        // OBST & GEMÜSE
        "apfel" to "🍎", "birne" to "🍐",
        "orange" to "🍊", "mandarine" to "🍊", "clementine" to "🍊",
        "zitrone" to "🍋", "limette" to "🍋",
        "banane" to "🍌",
        "melone" to "🍉",
        "traube" to "🍇", "rosinen" to "🍇",
        "erdbeer" to "🍓", "himbeer" to "🫐", "blaubeer" to "🫐", "beere" to "🫐",
        "kirsche" to "🍒",
        "pfirsich" to "🍑", "aprikose" to "🍑", "nektarine" to "🍑",
        "mango" to "🥭",
        "ananas" to "🍍",
        "kokos" to "🥥",
        "kiwi" to "🥝",
        "tomat" to "🍅",
        "avocado" to "🥑",
        "brokkoli" to "🥦", "blumenkohl" to "🥦",
        "gurke" to "🥒", "zucchini" to "🥒",
        "peperoni" to "🌶️",
        "karotte" to "🥕", "möhre" to "🥕",
        "zwiebel" to "🧅", "schalotte" to "🧅",
        "knoblauch" to "🧄",
        "pilz" to "🍄", "champignon" to "🍄",
        "bohne" to "🫘", "erbse" to "🫛", "linse" to "🫘",
        "spinat" to "🥬", "kohl" to "🥬",
        "aubergine" to "🍆",
        "kürbis" to "🎃",

        // GETRÄNKE
        "wasser" to "💧", "sprudel" to "💧",
        "cola" to "🥤", "pepsi" to "🥤",
        "limo" to "🥤", "fanta" to "🥤", "sprite" to "🥤",
        "saft" to "🧃", "smoothie" to "🧃",
        "kaffee" to "☕", "espresso" to "☕", "cappuccino" to "☕",
        "tee" to "🍵", "chai" to "🍵",
        "bier" to "🍺", "pils" to "🍺",
        "wein" to "🍷", "rotwein" to "🍷", "weißwein" to "🥂",
        "sekt" to "🥂", "prosecco" to "🥂", "champagner" to "🥂",
        "cocktail" to "🍹", "longdrink" to "🍹",
        "schnaps" to "🥃", "whisky" to "🥃", "rum" to "🥃", "vodka" to "🍸", "gin" to "🍸",
        "alkohol" to "🍾", "spirituose" to "🍾",
        "energy" to "⚡",

        // DROGERIE & HAUSHALT
        "seife" to "🧼", "dusch" to "🚿", "shampoo" to "🧴", "spülung" to "🧴", "lotion" to "🧴", "creme" to "🧴",
        "zahnpasta" to "🪥", "bürste" to "🪥",
        "papier" to "🧻", "wc" to "🧻", "rolle" to "🧻", "taschentuch" to "🤧", "küchenrolle" to "🧻",
        "schwamm" to "🧽", "lappen" to "🧽",
        "reiniger" to "🪣", "putz" to "🪣", "spülmittel" to "🫧", "tab" to "🫧",
        "wasch" to "🧺", "weichspüler" to "🧺",
        "besen" to "🧹", "müll" to "🗑️", "beutel" to "🗑️",
        "deo" to "💨", "parfum" to "💨",
        "rasier" to "🪒", "klinge" to "🪒",
        "medizin" to "💊", "tablette" to "💊", "vitamin" to "💊",
        "pflaster" to "🩹", "verband" to "🩹",
        "batterie" to "🔋", "akku" to "🔋",
        "kerze" to "🕯️", "feuerzeug" to "🔥", "streichholz" to "🔥",
        "blume" to "💐", "pflanze" to "🪴", "erde" to "🪴",
        "futter" to "🥣", "tier" to "🐾", "katze" to "🐱", "hund" to "🐶"
    )

    // Fallback-Pool für unbekannte Wörter
    private val fallbackEmojis = listOf(
        "🔴", "🟠", "🟡", "🟢", "🔵", "🟣", "🟤", "⚫", "⚪",
        "🟥", "🟧", "🟨", "🟩", "🟦", "🟪", "🟫", "⬛", "⬜",
        "🔹", "🔸", "✨", "🎈", "🧨", "🔮", "🧿", "🧬", "🧸",
        "🎵", "🎷", "🎸", "🎹", "🎺", "🎻", "🪕", "🥁",
        "⭐", "🌟", "⚡", "☄️", "💥", "🔥", "🌪️", "🌈"
    )

    fun determineIcon(rawName: String?): String {
        if (rawName.isNullOrBlank()) return "📦"

        val input = rawName.trim().lowercase()

        // 1. Intelligente Suche (Teilwort-Treffer)
        var bestMatchEmoji: String? = null
        var longestMatchLength = 0

        for ((keyword, emoji) in knowledgeBase) {
            if (input.contains(keyword)) {
                if (keyword.length > longestMatchLength) {
                    longestMatchLength = keyword.length
                    bestMatchEmoji = emoji
                }
            }
        }

        if (bestMatchEmoji != null) {
            return bestMatchEmoji
        }

        // 2. Deterministischer Fallback (Hashing)
        val hash = abs(input.hashCode())
        val index = hash % fallbackEmojis.size
        return fallbackEmojis[index]
    }
}