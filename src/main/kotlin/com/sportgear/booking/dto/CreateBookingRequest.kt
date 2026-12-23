package com.sportgear.booking.dto

import jakarta.validation.constraints.Email
import jakarta.validation.constraints.NotBlank
import jakarta.validation.constraints.Size

data class CreateBookingRequest(

    @field:NotBlank
    @field:Size(max = 50)
    val equipmentId: String,

    @field:NotBlank
    @field:Email
    @field:Size(max = 255)
    val userEmail: String
)