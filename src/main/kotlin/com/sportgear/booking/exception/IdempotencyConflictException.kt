package com.sportgear.booking.exception

class IdempotencyConflictException :
    RuntimeException("Idempotency key was already used with another request")