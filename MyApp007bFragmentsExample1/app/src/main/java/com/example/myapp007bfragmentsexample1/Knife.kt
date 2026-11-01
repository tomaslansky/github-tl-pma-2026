package com.example.myapp007bfragmentsexample1

import androidx.annotation.DrawableRes

// Jeden nůž v katalogu (cena v Kč, orientační cena ze Steam Marketu jako v #4 a #5)
data class Knife(
    val name: String,
    @DrawableRes val image: Int,
    val price: Int,
    val description: String
)

// Seznam nožů – sdílí ho seznam i detail, detailu se předává jen pozice v seznamu
val knives = listOf(
    Knife(
        "Butterfly | Fade",
        R.drawable.img_knife_butterfly,
        65_000,
        "Motýlkový nůž (balisong) se dvěma otočnými rukojeťmi, které se při zavření schovají kolem čepele. " +
            "V CS2 je oblíbený hlavně kvůli animaci při prohlížení."
    ),
    Knife(
        "Karambit | Fade",
        R.drawable.img_knife_karambit,
        53_000,
        "Zahnutý nůž ve tvaru drápu, pochází z jihovýchodní Asie. " +
            "Drží se s ukazováčkem v kroužku na konci rukojeti."
    ),
    Knife(
        "Skeleton | Fade",
        R.drawable.img_knife_skeleton,
        21_000,
        "Nůž s odlehčenou rukojetí, ze které zbyla jen kovová kostra – odtud název. " +
            "Z těchto tří je nejlevnější."
    )
)
