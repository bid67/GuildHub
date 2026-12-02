package com.guildhub.app

/**
 * Stored at users/{uid}/orders/{id}. Needs a no-arg constructor for Firebase.
 * paymentRef is the mobile number for GCash/Smart/Sun/DITO, or "Visa •••• 1234" for cards.
 * Full card numbers, expiry dates and CVV are never stored.
 */
data class Order(
    var id: String = "",
    var gameId: String = "",
    var game: String = "",
    var userId: String = "",
    var zoneId: String = "",
    var item: String = "",
    var price: Double = 0.0,
    var payment: String = "",
    var paymentRef: String = "",
    var status: String = "Pending",
    var createdAt: Long = 0L
)
