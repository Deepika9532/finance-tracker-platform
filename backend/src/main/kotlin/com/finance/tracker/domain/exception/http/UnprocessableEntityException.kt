package com.financetracker.exception.http

/**
 * 422 Unprocessable Entity - The request was well-formed but contains semantic errors
 */
class UnprocessableEntityException(
    message: String = "Unprocessable entity",
    code: String = "UNPROCESSABLE_ENTITY"
) : HttpException(message, code, 422)