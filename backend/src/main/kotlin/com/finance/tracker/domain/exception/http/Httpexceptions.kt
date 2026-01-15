package com.financetracker.exception.http

/**
 * 400 Bad Request - The request was malformed or invalid
 */
class BadRequestException(
    message: String = "Bad request",
    code: String = "BAD_REQUEST"
) : HttpException(message, code, 400)

/**
 * 401 Unauthorized - Authentication is required
 */
class UnauthorizedException(
    message: String = "Unauthorized access",
    code: String = "UNAUTHORIZED"
) : HttpException(message, code, 401)

/**
 * 403 Forbidden - The user doesn't have permission
 */
class ForbiddenException(
    message: String = "Access forbidden",
    code: String = "FORBIDDEN"
) : HttpException(message, code, 403)

/**
 * 404 Not Found - Generic resource not found
 */
class NotFoundException(
    message: String = "Resource not found",
    code: String = "NOT_FOUND"
) : HttpException(message, code, 404)

/**
 * 404 Not Found - Specific resource not found (legacy support)
 */
class ResourceNotFoundException(
    resourceName: String,
    resourceId: Any,
    code: String = "RESOURCE_NOT_FOUND"
) : HttpException(
    message = "$resourceName with ID $resourceId not found",
    code = code,
    httpStatus = 404
)

/**
 * 409 Conflict - The request conflicts with current state
 */
class ConflictException(
    message: String = "Resource conflict",
    code: String = "CONFLICT"
) : HttpException(message, code, 409)

/**
 * 422 Unprocessable Entity - The request was well-formed but contains semantic errors
 */
class UnprocessableEntityException(
    message: String = "Unprocessable entity",
    code: String = "UNPROCESSABLE_ENTITY"
) : HttpException(message, code, 422)