package com.financetracker.exception.http

/**
 * 400 Bad Request - The request was malformed or invalid
 */
class BadRequestException(
    message: String = "Bad request",
    code: String = "BAD_REQUEST"
) : HttpException(message, code, 400)