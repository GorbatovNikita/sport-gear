package com.sportgear.booking.repository

import com.sportgear.booking.model.Booking
import org.springframework.jdbc.core.simple.JdbcClient
import org.springframework.stereotype.Repository
import java.util.UUID

@Repository
class BookingRepository(
    private val jdbcClient: JdbcClient,
    private val rowMapper: BookingRowMapper
) {

    fun equipmentExists(equipmentId: String): Boolean {
        return jdbcClient.sql(
            """
            SELECT EXISTS (
                SELECT 1
                FROM equipment
                WHERE id = :equipmentId
            )
            """.trimIndent()
        )
            .param("equipmentId", equipmentId)
            .query(Boolean::class.javaObjectType)
            .single()
    }

    fun findById(id: UUID): Booking? {
        return jdbcClient.sql(
            """
            SELECT *
            FROM bookings
            WHERE id = :id
            """.trimIndent()
        )
            .param("id", id)
            .query(rowMapper)
            .list()
            .firstOrNull()
    }

    fun findByIdempotencyKey(key: String): Booking? {
        return jdbcClient.sql(
            """
            SELECT *
            FROM bookings
            WHERE idempotency_key = :key
            """.trimIndent()
        )
            .param("key", key)
            .query(rowMapper)
            .list()
            .firstOrNull()
    }

    fun insertIfPossible(booking: Booking): Booking? {
        return jdbcClient.sql(
            """
            INSERT INTO bookings (
                id,
                equipment_id,
                user_email,
                status,
                idempotency_key,
                request_fingerprint
            )
            VALUES (
                :id,
                :equipmentId,
                :userEmail,
                :status,
                :idempotencyKey,
                :requestFingerprint
            )
            ON CONFLICT DO NOTHING
            RETURNING *
            """.trimIndent()
        )
            .param("id", booking.id)
            .param("equipmentId", booking.equipmentId)
            .param("userEmail", booking.userEmail)
            .param("status", booking.status.name)
            .param("idempotencyKey", booking.idempotencyKey)
            .param("requestFingerprint", booking.requestFingerprint)
            .query(rowMapper)
            .list()
            .firstOrNull()
    }

    fun findActiveByEquipmentId(equipmentId: String): Booking? {
        return jdbcClient.sql(
            """
            SELECT *
            FROM bookings
            WHERE equipment_id = :equipmentId
              AND status = 'ACTIVE'
            """.trimIndent()
        )
            .param("equipmentId", equipmentId)
            .query(rowMapper)
            .list()
            .firstOrNull()
    }

    fun cancelIfActive(id: UUID): Booking? {
        return jdbcClient.sql(
            """
            UPDATE bookings
            SET
                status = 'CANCELLED',
                cancelled_at = CURRENT_TIMESTAMP
            WHERE id = :id
              AND status = 'ACTIVE'
            RETURNING *
            """.trimIndent()
        )
            .param("id", id)
            .query(rowMapper)
            .list()
            .firstOrNull()
    }

    fun findPage(
        status: String?,
        limit: Int,
        offset: Long
    ): List<Booking> {

        val sql = if (status == null) {
            """
            SELECT *
            FROM bookings
            ORDER BY created_at DESC, id DESC
            LIMIT :limit OFFSET :offset
            """
        } else {
            """
            SELECT *
            FROM bookings
            WHERE status = :status
            ORDER BY created_at DESC, id DESC
            LIMIT :limit OFFSET :offset
            """
        }

        val query = jdbcClient.sql(sql)
            .param("limit", limit)
            .param("offset", offset)

        if (status != null) {
            query.param("status", status)
        }

        return query.query(rowMapper).list()
    }

    fun countBookings(status: String?): Long {

        val sql = if (status == null) {
            "SELECT COUNT(*) FROM bookings"
        } else {
            "SELECT COUNT(*) FROM bookings WHERE status = :status"
        }

        val query = jdbcClient.sql(sql)

        if (status != null) {
            query.param("status", status)
        }

        return query.query(Long::class.javaObjectType).single()
    }
}