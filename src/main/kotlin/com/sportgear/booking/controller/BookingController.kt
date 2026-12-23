package com.sportgear.booking.controller

import com.sportgear.booking.dto.BookingPageResponse
import com.sportgear.booking.dto.BookingResponse
import com.sportgear.booking.dto.CreateBookingRequest
import com.sportgear.booking.model.BookingStatus
import com.sportgear.booking.service.BookingService
import jakarta.validation.Valid
import jakarta.validation.constraints.Max
import jakarta.validation.constraints.Min
import jakarta.validation.constraints.NotBlank
import jakarta.validation.constraints.Size
import org.springframework.http.HttpHeaders
import org.springframework.http.ResponseEntity
import org.springframework.validation.annotation.Validated
import org.springframework.web.bind.annotation.*
import java.net.URI
import java.util.UUID

@RestController
@RequestMapping("/api/v1/bookings")
@Validated
class BookingController(
    private val bookingService: BookingService
) {

    @PostMapping
    fun createBooking(
        @RequestHeader("Idempotency-Key")
        @NotBlank
        @Size(max = 255)
        idempotencyKey: String,

        @Valid
        @RequestBody
        request: CreateBookingRequest
    ): ResponseEntity<BookingResponse> {

        val result = bookingService.createBooking(
            request,
            idempotencyKey
        )

        val location = URI.create(
            "/api/v1/bookings/${result.booking.id}"
        )

        val response = BookingResponse.from(result.booking)

        return if (result.replayed) {
            ResponseEntity.ok()
                .header(HttpHeaders.LOCATION, location.toString())
                .body(response)
        } else {
            ResponseEntity.created(location).body(response)
        }
    }

    @GetMapping("/{id}")
    fun getBooking(
        @PathVariable id: UUID
    ): BookingResponse {
        return BookingResponse.from(
            bookingService.getBooking(id)
        )
    }

    @GetMapping
    fun getBookings(
        @RequestParam(defaultValue = "0")
        @Min(0)
        page: Int,

        @RequestParam(defaultValue = "10")
        @Min(1)
        @Max(100)
        size: Int,

        @RequestParam(required = false)
        status: BookingStatus?
    ): BookingPageResponse {
        return bookingService.getBookings(
            page = page,
            size = size,
            status = status
        )
    }

    @PostMapping("/{id}/cancellations")
    fun cancelBooking(
        @PathVariable id: UUID
    ): BookingResponse {
        return BookingResponse.from(
            bookingService.cancelBooking(id)
        )
    }
}