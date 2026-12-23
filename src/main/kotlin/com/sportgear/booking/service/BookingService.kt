package com.sportgear.booking.service

import com.sportgear.booking.dto.BookingPageResponse
import com.sportgear.booking.dto.BookingResponse
import com.sportgear.booking.dto.CreateBookingRequest
import com.sportgear.booking.exception.BookingAlreadyCancelledException
import com.sportgear.booking.exception.BookingNotFoundException
import com.sportgear.booking.exception.EquipmentAlreadyBookedException
import com.sportgear.booking.exception.EquipmentNotFoundException
import com.sportgear.booking.exception.IdempotencyConflictException
import com.sportgear.booking.model.Booking
import com.sportgear.booking.model.BookingCreationResult
import com.sportgear.booking.model.BookingStatus
import com.sportgear.booking.repository.BookingRepository
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.nio.charset.StandardCharsets
import java.security.MessageDigest
import java.time.Instant
import java.util.UUID

@Service
class BookingService(
    private val bookingRepository: BookingRepository
) {

    @Transactional
    fun createBooking(
        request: CreateBookingRequest,
        idempotencyKey: String
    ): BookingCreationResult {

        val fingerprint = calculateFingerprint(request)

        // Проверяем, использовался ли ключ ранее.
        val existing = bookingRepository.findByIdempotencyKey(idempotencyKey)

        if (existing != null) {
            if (existing.requestFingerprint != fingerprint) {
                throw IdempotencyConflictException()
            }

            return BookingCreationResult(
                booking = existing,
                replayed = true
            )
        }

        // Проверяем существование оборудования.
        if (!bookingRepository.equipmentExists(request.equipmentId)) {
            throw EquipmentNotFoundException(request.equipmentId)
        }

        // Формируем бронирование.
        val booking = Booking(
            id = UUID.randomUUID(),
            equipmentId = request.equipmentId,
            userEmail = request.userEmail,
            status = BookingStatus.ACTIVE,
            createdAt = Instant.now(),
            cancelledAt = null,
            idempotencyKey = idempotencyKey,
            requestFingerprint = fingerprint
        )

        // Пытаемся сохранить бронирование.
        val inserted = bookingRepository.insertIfPossible(booking)

        if (inserted != null) {
            return BookingCreationResult(
                booking = inserted,
                replayed = false
            )
        }

        // Проверяем, не создал ли конкурентный запрос запись
        // с тем же ключом идемпотентности.
        val concurrentExisting =
            bookingRepository.findByIdempotencyKey(idempotencyKey)

        if (concurrentExisting != null) {

            if (concurrentExisting.requestFingerprint != fingerprint) {
                throw IdempotencyConflictException()
            }

            return BookingCreationResult(
                booking = concurrentExisting,
                replayed = true
            )
        }

        // Если ключ не занят, оборудование уже забронировано.
        throw EquipmentAlreadyBookedException(request.equipmentId)
    }

    @Transactional(readOnly = true)
    fun getBooking(id: UUID): Booking {
        return bookingRepository.findById(id)
            ?: throw BookingNotFoundException(id)
    }

    @Transactional
    fun cancelBooking(id: UUID): Booking {

        val cancelled = bookingRepository.cancelIfActive(id)

        if (cancelled != null) {
            return cancelled
        }

        val existing = bookingRepository.findById(id)
            ?: throw BookingNotFoundException(id)

        if (existing.status == BookingStatus.CANCELLED) {
            throw BookingAlreadyCancelledException(id)
        }

        throw IllegalStateException("Unable to cancel booking $id")
    }

    @Transactional(readOnly = true)
    fun getBookings(
        page: Int,
        size: Int,
        status: BookingStatus?
    ): BookingPageResponse {

        require(page >= 0) {
            "Page must be greater than or equal to zero"
        }

        require(size in 1..100) {
            "Page size must be between 1 and 100"
        }

        val offset = page.toLong() * size

        val statusValue = status?.name

        val bookings = bookingRepository.findPage(
            status = statusValue,
            limit = size,
            offset = offset
        )

        val totalElements =
            bookingRepository.countBookings(statusValue)

        val totalPages = if (totalElements == 0L) {
            0
        } else {
            ((totalElements + size - 1) / size).toInt()
        }

        return BookingPageResponse(
            content = bookings.map {
                BookingResponse.from(it)
            },
            page = page,
            size = size,
            totalElements = totalElements,
            totalPages = totalPages,
            hasNext = page + 1 < totalPages,
            hasPrevious = page > 0 && totalElements > 0
        )
    }

    private fun calculateFingerprint(
        request: CreateBookingRequest
    ): String {

        val normalized = listOf(
            request.equipmentId.trim(),
            request.userEmail.trim().lowercase()
        ).joinToString("|")

        val digest = MessageDigest.getInstance("SHA-256")
            .digest(normalized.toByteArray(StandardCharsets.UTF_8))

        return digest.joinToString("") {
            "%02x".format(it)
        }
    }
}