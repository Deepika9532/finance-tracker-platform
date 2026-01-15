package com.financetracker.exception.http

/**
 * 401 Unauthorized - Authentication is required
 */
class UnauthorizedException(
    message: String = "Unauthorized access",
    code: String = "UNAUTHORIZED"
) : HttpException(message, code, 401)