package com.guildhub.app

/** Stored at users/{uid}/orders/{id}. Needs a no-arg constructor for Firebase. */
data class Order(
    var id: String = "",
    var gameId: String = "",
    var game: String = "",
    var userId: String = "",
    var zoneId: String = "",
    var item: String = "",
    var price: Double = 0.0,
    var payment: String = "GCash",
    var gcashNumber: String = "",
    var status: String = "Pending",
    var createdAt: Long = 0L
)
