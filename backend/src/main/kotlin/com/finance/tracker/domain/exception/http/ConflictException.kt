package com.financetracker.exception.http

/**
 * 409 Conflict - The request conflicts with current state
 */
class ConflictException(
    message: String = "Resource conflict",
    code: String = "CONFLICT"
) : HttpException(message, code, 409)