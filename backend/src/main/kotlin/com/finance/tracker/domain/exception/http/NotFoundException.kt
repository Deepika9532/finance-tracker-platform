package com.financetracker.exception.http

/**
 * 404 Not Found - Generic resource not found
 */
class NotFoundException(
    message: String = "Resource not found",
    code: String = "NOT_FOUND"
) : HttpException(message, code, 404)