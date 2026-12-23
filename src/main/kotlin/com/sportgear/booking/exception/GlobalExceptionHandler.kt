package com.sportgear.booking.exception

import jakarta.servlet.http.HttpServletRequest
import jakarta.validation.ConstraintViolationException
import org.springframework.http.HttpStatus
import org.springframework.http.MediaType
import org.springframework.http.ProblemDetail
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.MethodArgumentNotValidException
import org.springframework.web.bind.annotation.ExceptionHandler
import org.springframework.web.bind.annotation.RestControllerAdvice
import java.net.URI

@RestControllerAdvice
class GlobalExceptionHandler {

    @ExceptionHandler(EquipmentNotFoundException::class)
    fun handleEquipmentNotFound(
        ex: EquipmentNotFoundException,
        request: HttpServletRequest
    ) = problem(
        status = HttpStatus.NOT_FOUND,
        type = "equipment-not-found",
        detail = ex.message ?: "Equipment not found",
        instance = request.requestURI
    )

    @ExceptionHandler(BookingNotFoundException::class)
    fun handleBookingNotFound(
        ex: BookingNotFoundException,
        request: HttpServletRequest
    ) = problem(
        HttpStatus.NOT_FOUND,
        "booking-not-found",
        ex.message ?: "Booking not found",
        request.requestURI
    )

    @ExceptionHandler(EquipmentAlreadyBookedException::class)
    fun handleEquipmentAlreadyBooked(
        ex: EquipmentAlreadyBookedException,
        request: HttpServletRequest
    ) = problem(
        HttpStatus.CONFLICT,
        "equipment-already-booked",
        ex.message ?: "Equipment already booked",
        request.requestURI
    )

    @ExceptionHandler(BookingAlreadyCancelledException::class)
    fun handleBookingAlreadyCancelled(
        ex: BookingAlreadyCancelledException,
        request: HttpServletRequest
    ) = problem(
        HttpStatus.CONFLICT,
        "booking-already-cancelled",
        ex.message ?: "Booking already cancelled",
        request.requestURI
    )

    @ExceptionHandler(IdempotencyConflictException::class)
    fun handleIdempotencyConflict(
        ex: IdempotencyConflictException,
        request: HttpServletRequest
    ) = problem(
        HttpStatus.CONFLICT,
        "idempotency-conflict",
        ex.message ?: "Idempotency conflict",
        request.requestURI
    )

    @ExceptionHandler(MethodArgumentNotValidException::class)
    fun handleValidation(
        ex: MethodArgumentNotValidException,
        request: HttpServletRequest
    ) = problem(
        HttpStatus.BAD_REQUEST,
        "validation-error",
        "Request validation failed",
        request.requestURI
    )

    @ExceptionHandler(ConstraintViolationException::class)
    fun handleConstraintViolation(
        ex: ConstraintViolationException,
        request: HttpServletRequest
    ) = problem(
        HttpStatus.BAD_REQUEST,
        "invalid-parameter",
        "Request parameter is invalid",
        request.requestURI
    )

    private fun problem(
        status: HttpStatus,
        type: String,
        detail: String,
        instance: String
    ): ResponseEntity<ProblemDetail> {

        val body = ProblemDetail.forStatusAndDetail(status, detail).apply {
            this.type = URI.create("https://sportgear.example/problems/$type")
            this.title = type
            this.instance = URI.create(instance)
        }

        return ResponseEntity
            .status(status)
            .contentType(MediaType.APPLICATION_PROBLEM_JSON)
            .body(body)
    }
}