package com.financetracker.exception.http

/**
 * 404 Not Found - Specific resource not found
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