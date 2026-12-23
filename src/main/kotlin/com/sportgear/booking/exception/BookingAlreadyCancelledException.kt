package com.sportgear.booking.exception

import java.util.UUID

class BookingAlreadyCancelledException(
    val bookingId: UUID
) : RuntimeException("Booking $bookingId is already cancelled")