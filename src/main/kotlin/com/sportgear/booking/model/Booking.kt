package com.sportgear.booking.model

import java.time.Instant
import java.util.UUID

data class Booking(
    val id: UUID,
    val equipmentId: String,
    val userEmail: String,
    val status: BookingStatus,
    val createdAt: Instant,
    val cancelledAt: Instant?,
    val idempotencyKey: String,
    val requestFingerprint: String
)