package com.financetracker.exception.business

import com.financetracker.exception.DomainException

/**
 * Base class for all business rule violation exceptions
 *
 * These exceptions represent violations of business logic rules
 * and domain constraints, as opposed to technical or HTTP-level errors.
 */
abstract class BusinessException(
    message: String,
    code: String,
    httpStatus: Int = 400
) : DomainException.Business(message, code, httpStatus)