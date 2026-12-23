package com.sportgear.booking.dto

data class BookingPageResponse(
    val content: List<BookingResponse>,
    val page: Int,
    val size: Int,
    val totalElements: Long,
    val totalPages: Int,
    val hasNext: Boolean,
    val hasPrevious: Boolean
)