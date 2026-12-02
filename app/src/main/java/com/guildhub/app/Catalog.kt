package com.guildhub.app

data class Item(val label: String, val price: Double)

/** kind: "mlbb" (User ID + Zone ID), "genshin" (UID + server), "riot" (Name#TAG), "steam" (username). */
data class Game(
    val id: String, val name: String, val short: String, val subtitle: String,
    val currency: String, val kind: String, val idHint: String, val items: List<Item>,
    val emblem: Int, val currencyIcon: Int, val bg: Int
)

data class Payment(val name: String, val desc: String, val icon: Int, val isCard: Boolean, val numberHint: String)

/** Store catalog. Prices are sample values – edit freely. */
object Catalog {
    val servers = listOf("Asia", "America", "Europe", "TW, HK, MO")

    val games = listOf(
        Game("mlbb", "Mobile Legends: Bang Bang", "Mobile Legends", "Bang Bang", "Diamonds", "mlbb", "User ID", listOf(
            Item("86 Diamonds", 72.0), Item("172 Diamonds", 144.0), Item("257 Diamonds", 216.0),
            Item("344 Diamonds", 288.0), Item("706 Diamonds", 576.0), Item("2195 Diamonds", 1728.0),
            Item("Weekly Diamond Pass", 95.0), Item("Twilight Pass", 499.0)),
            R.drawable.ic_mlbb, R.drawable.ic_diamond, R.drawable.bg_card_mlbb),
        Game("valorant", "Valorant", "Valorant", "Valorant Points", "Valorant Points", "riot", "Riot ID (Name#TAG)", listOf(
            Item("475 VP", 249.0), Item("1000 VP", 500.0), Item("2050 VP", 1000.0),
            Item("3650 VP", 1700.0), Item("5350 VP", 2500.0), Item("11000 VP", 5000.0)),
            R.drawable.ic_valorant, R.drawable.ic_vp, R.drawable.bg_card_valorant),
        Game("genshin", "Genshin Impact", "Genshin Impact", "Genesis Crystals", "Genesis Crystals", "genshin", "UID (9 digits)", listOf(
            Item("60 Genesis Crystals", 49.0), Item("300 + 30 Crystals", 249.0), Item("980 + 110 Crystals", 799.0),
            Item("1980 + 260 Crystals", 1599.0), Item("3280 + 600 Crystals", 2499.0), Item("6480 + 1600 Crystals", 4999.0),
            Item("Blessing of the Welkin Moon", 249.0)),
            R.drawable.ic_genshin, R.drawable.ic_crystal, R.drawable.bg_card_genshin),
        Game("lol", "League of Legends", "League of Legends", "Riot Points", "Riot Points", "riot", "Riot ID (Name#TAG)", listOf(
            Item("575 RP", 249.0), Item("1380 RP", 599.0), Item("2800 RP", 1199.0),
            Item("4500 RP", 1899.0), Item("6500 RP", 2699.0)),
            R.drawable.ic_lol, R.drawable.ic_rp, R.drawable.bg_card_lol),
        Game("steam", "Steam Wallet", "Steam Wallet", "Wallet codes", "Wallet Amount", "steam", "Steam username", listOf(
            Item("₱100 Wallet Code", 100.0), Item("₱200 Wallet Code", 200.0), Item("₱500 Wallet Code", 500.0),
            Item("₱1,000 Wallet Code", 1000.0), Item("₱2,000 Wallet Code", 2000.0)),
            R.drawable.ic_steam, R.drawable.ic_wallet, R.drawable.bg_card_steam)
    )

    val payments = listOf(
        Payment("GCash", "E-wallet", R.drawable.ic_gcash, false, "GCash number (09XXXXXXXXX)"),
        Payment("Smart / Sun", "Mobile load or Smart Wallet", R.drawable.ic_smart, false, "Smart or Sun number (09XXXXXXXXX)"),
        Payment("DITO", "DITO mobile number", R.drawable.ic_dito, false, "DITO number (09XXXXXXXXX)"),
        Payment("Visa / Mastercard", "Credit or debit card", R.drawable.ic_card, true, "")
    )

    fun find(id: String?) = games.firstOrNull { it.id == id } ?: games[0]
}
