package com.sportgear.booking.model

data class IdempotencyRecord(
    val booking: Booking,
    val requestFingerprint: String
)