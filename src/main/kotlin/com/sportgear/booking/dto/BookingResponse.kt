package com.sportgear.booking.dto

import com.sportgear.booking.model.Booking
import com.sportgear.booking.model.BookingStatus
import java.time.Instant
import java.util.UUID

data class BookingResponse(
    val id: UUID,
    val equipmentId: String,
    val userEmail: String,
    val status: BookingStatus,
    val createdAt: Instant,
    val cancelledAt: Instant?
) {
    companion object {
        fun from(booking: Booking): BookingResponse {
            return BookingResponse(
                id = booking.id,
                equipmentId = booking.equipmentId,
                userEmail = booking.userEmail,
                status = booking.status,
                createdAt = booking.createdAt,
                cancelledAt = booking.cancelledAt
            )
        }
    }
}