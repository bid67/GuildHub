package com.guildhub.app

data class Item(val label: String, val price: Double)
data class Game(
    val id: String, val name: String, val currency: String,
    val needsZone: Boolean, val idHint: String, val items: List<Item>,
    val emblem: Int = 0, val currencyIcon: Int = 0
)

/** Store catalog. Prices are sample values – edit freely. */
object Catalog {
    val games = listOf(
        Game("mlbb", "Mobile Legends: Bang Bang", "Diamonds", true, "User ID", listOf(
            Item("86 Diamonds", 72.0), Item("172 Diamonds", 144.0), Item("257 Diamonds", 216.0),
            Item("344 Diamonds", 288.0), Item("706 Diamonds", 576.0), Item("2195 Diamonds", 1728.0),
            Item("Weekly Diamond Pass", 95.0), Item("Twilight Pass", 499.0)), R.drawable.ic_mlbb, R.drawable.ic_diamond),
        Game("valorant", "Valorant", "Valorant Points", false, "Riot ID (Name#TAG)", listOf(
            Item("475 VP", 249.0), Item("1000 VP", 500.0), Item("2050 VP", 1000.0),
            Item("3650 VP", 1700.0), Item("5350 VP", 2500.0), Item("11000 VP", 5000.0)), R.drawable.ic_valorant, R.drawable.ic_vp)
    )
    fun find(id: String?) = games.firstOrNull { it.id == id } ?: games[0]
}
