package com.sportgear.booking.exception

class EquipmentAlreadyBookedException(
    val equipmentId: String
) : RuntimeException("Equipment $equipmentId is already booked")