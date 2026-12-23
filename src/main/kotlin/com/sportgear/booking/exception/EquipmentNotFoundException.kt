package com.sportgear.booking.exception

class EquipmentNotFoundException(
    val equipmentId: String
) : RuntimeException("Equipment $equipmentId not found")