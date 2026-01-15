package com.financetracker.exception.http

/**
 * 403 Forbidden - The user doesn't have permission
 */
class ForbiddenException(
    message: String = "Access forbidden",
    code: String = "FORBIDDEN"
) : HttpException(message, code, 403)