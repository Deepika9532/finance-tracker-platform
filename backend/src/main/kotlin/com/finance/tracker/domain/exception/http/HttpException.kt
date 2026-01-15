package com.financetracker.exception.http

import com.financetracker.exception.DomainException

/**
 * Base class for all HTTP-related exceptions
 *
 * These exceptions map directly to HTTP status codes and represent
 * protocol-level errors rather than business logic violations.
 */
abstract class HttpException(
    message: String,
    code: String,
    httpStatus: Int
) : DomainException.Http(message, code, httpStatus)