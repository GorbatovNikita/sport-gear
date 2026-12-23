package com.sportgear.booking.exception

import java.util.UUID

class BookingNotFoundException(
    val bookingId: UUID
) : RuntimeException("Booking $bookingId not found")