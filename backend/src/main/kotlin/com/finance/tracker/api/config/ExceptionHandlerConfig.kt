package com.finance.tracker.api.config

import com.fasterxml.jackson.databind.ObjectMapper
import com.finance.tracker.api.handlers.CustomErrorAttributes
import com.finance.tracker.api.handlers.GlobalExceptionHandler
import org.springframework.boot.web.servlet.error.ErrorAttributes
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import org.springframework.context.annotation.Import

@Configuration
@Import(GlobalExceptionHandler::class)
class ExceptionHandlerConfig {
}