package com.finance.tracker.infrastructure.utils

import org.slf4j.Logger
import org.slf4j.LoggerFactory

object AppLogger {
    inline fun <reified T> structured(): Logger {
        return LoggerFactory.getLogger(T::class.java)
    }
    
    fun getLogger(className: String): Logger {
        return LoggerFactory.getLogger(className)
    }
}