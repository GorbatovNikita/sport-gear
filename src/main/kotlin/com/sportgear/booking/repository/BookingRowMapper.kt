package com.sportgear.booking.repository

import com.sportgear.booking.model.Booking
import com.sportgear.booking.model.BookingStatus
import org.springframework.jdbc.core.RowMapper
import org.springframework.stereotype.Component
import java.util.UUID

@Component
class BookingRowMapper : RowMapper<Booking> {

    override fun mapRow(
        rs: java.sql.ResultSet,
        rowNum: Int
    ): Booking {
        return Booking(
            id = rs.getObject("id", UUID::class.java),
            equipmentId = rs.getString("equipment_id"),
            userEmail = rs.getString("user_email"),
            status = BookingStatus.valueOf(rs.getString("status")),
            createdAt = rs.getTimestamp("created_at").toInstant(),
            cancelledAt = rs.getTimestamp("cancelled_at")?.toInstant(),
            idempotencyKey = rs.getString("idempotency_key"),
            requestFingerprint = rs.getString("request_fingerprint")
        )
    }
}