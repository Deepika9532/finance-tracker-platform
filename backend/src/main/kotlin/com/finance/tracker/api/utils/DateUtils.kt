// src/main/kotlin/com/finance/tracker/api/utils/DateUtils.kt
package com.finance.tracker.api.utils

import java.time.*
import java.time.format.DateTimeFormatter
import java.time.temporal.ChronoUnit
import java.time.temporal.TemporalAdjusters
import java.util.*

/**
 * Utility class for date and time operations
 */
object DateUtils {

    private val UTC: ZoneId = ZoneId.of("UTC")
    private val SYSTEM_DEFAULT: ZoneId = ZoneId.systemDefault()

    // Common date formatters
    val ISO_DATE_FORMATTER: DateTimeFormatter = DateTimeFormatter.ISO_LOCAL_DATE
    val ISO_DATE_TIME_FORMATTER: DateTimeFormatter = DateTimeFormatter.ISO_LOCAL_DATE_TIME
    val DISPLAY_DATE_FORMATTER: DateTimeFormatter = DateTimeFormatter.ofPattern("MMM dd, yyyy")
    val DISPLAY_DATE_TIME_FORMATTER: DateTimeFormatter = DateTimeFormatter.ofPattern("MMM dd, yyyy HH:mm:ss")
    val FILE_DATE_FORMATTER: DateTimeFormatter = DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss")
    val MONTH_YEAR_FORMATTER: DateTimeFormatter = DateTimeFormatter.ofPattern("MMMM yyyy")
    val SHORT_MONTH_FORMATTER: DateTimeFormatter = DateTimeFormatter.ofPattern("MMM yyyy")
    val YEAR_MONTH_FORMATTER: DateTimeFormatter = DateTimeFormatter.ofPattern("yyyy-MM")

    /**
     * Get current date in UTC
     */
    fun currentDate(): LocalDate = LocalDate.now(UTC)

    /**
     * Get current date-time in UTC
     */
    fun currentDateTime(): LocalDateTime = LocalDateTime.now(UTC)

    /**
     * Get current timestamp in milliseconds
     */
    fun currentTimestamp(): Long = System.currentTimeMillis()

    /**
     * Parse date string with default ISO format
     */
    fun parseDate(dateStr: String): LocalDate? = runCatching {
        LocalDate.parse(dateStr, ISO_DATE_FORMATTER)
    }.getOrNull()

    /**
     * Parse date-time string with default ISO format
     */
    fun parseDateTime(dateTimeStr: String): LocalDateTime? = runCatching {
        LocalDateTime.parse(dateTimeStr, ISO_DATE_TIME_FORMATTER)
    }.getOrNull()

    /**
     * Format date for display
     */
    fun formatForDisplay(date: LocalDate): String = date.format(DISPLAY_DATE_FORMATTER)

    /**
     * Format date-time for display
     */
    fun formatForDisplay(dateTime: LocalDateTime): String = dateTime.format(DISPLAY_DATE_TIME_FORMATTER)

    /**
     * Format date for file names
     */
    fun formatForFile(dateTime: LocalDateTime): String = dateTime.format(FILE_DATE_FORMATTER)

    /**
     * Format month-year for display
     */
    fun formatMonthYear(date: LocalDate): String = date.format(MONTH_YEAR_FORMATTER)

    /**
     * Get start of month for a given date
     */
    fun startOfMonth(date: LocalDate = currentDate()): LocalDate = 
        date.with(TemporalAdjusters.firstDayOfMonth())

    /**
     * Get end of month for a given date
     */
    fun endOfMonth(date: LocalDate = currentDate()): LocalDate = 
        date.with(TemporalAdjusters.lastDayOfMonth())

    /**
     * Get start of week (Monday) for a given date
     */
    fun startOfWeek(date: LocalDate = currentDate()): LocalDate = 
        date.with(DayOfWeek.MONDAY)

    /**
     * Get end of week (Sunday) for a given date
     */
    fun endOfWeek(date: LocalDate = currentDate()): LocalDate = 
        date.with(DayOfWeek.SUNDAY)

    /**
     * Get start of quarter for a given date
     */
    fun startOfQuarter(date: LocalDate = currentDate()): LocalDate {
        val month = date.monthValue
        val quarterStartMonth = ((month - 1) / 3) * 3 + 1
        return LocalDate.of(date.year, quarterStartMonth, 1)
    }

    /**
     * Get end of quarter for a given date
     */
    fun endOfQuarter(date: LocalDate = currentDate()): LocalDate {
        val month = date.monthValue
        val quarterEndMonth = ((month - 1) / 3) * 3 + 3
        return LocalDate.of(date.year, quarterEndMonth, 1)
            .with(TemporalAdjusters.lastDayOfMonth())
    }

    /**
     * Get start of year for a given date
     */
    fun startOfYear(date: LocalDate = currentDate()): LocalDate = 
        LocalDate.of(date.year, 1, 1)

    /**
     * Get end of year for a given date
     */
    fun endOfYear(date: LocalDate = currentDate()): LocalDate = 
        LocalDate.of(date.year, 12, 31)

    /**
     * Get list of dates between start and end (inclusive)
     */
    fun getDateRange(startDate: LocalDate, endDate: LocalDate): List<LocalDate> {
        val days = ChronoUnit.DAYS.between(startDate, endDate).toInt()
        return (0..days).map { startDate.plusDays(it.toLong()) }
    }

    /**
     * Get list of months between start and end (inclusive)
     */
    fun getMonthRange(startDate: LocalDate, endDate: LocalDate): List<YearMonth> {
        val start = YearMonth.from(startDate)
        val end = YearMonth.from(endDate)
        val months = ChronoUnit.MONTHS.between(start, end).toInt()
        return (0..months).map { start.plusMonths(it.toLong()) }
    }

    /**
     * Check if date is within range (inclusive)
     */
    fun isDateInRange(date: LocalDate, startDate: LocalDate, endDate: LocalDate): Boolean = 
        !date.isBefore(startDate) && !date.isAfter(endDate)

    /**
     * Get age in years from birth date
     */
    fun calculateAge(birthDate: LocalDate): Int = 
        Period.between(birthDate, currentDate()).years

    /**
     * Get number of days between two dates
     */
    fun daysBetween(startDate: LocalDate, endDate: LocalDate): Long = 
        ChronoUnit.DAYS.between(startDate, endDate)

    /**
     * Get number of months between two dates
     */
    fun monthsBetween(startDate: LocalDate, endDate: LocalDate): Long = 
        ChronoUnit.MONTHS.between(startDate, endDate)

    /**
     * Get number of years between two dates
     */
    fun yearsBetween(startDate: LocalDate, endDate: LocalDate): Long = 
        ChronoUnit.YEARS.between(startDate, endDate)

    /**
     * Check if year is leap year
     */
    fun isLeapYear(year: Int): Boolean = Year.of(year).isLeap

    /**
     * Get business days between two dates (excludes weekends)
     */
    fun getBusinessDays(startDate: LocalDate, endDate: LocalDate): Long {
        var businessDays = 0L
        var currentDate = startDate
        
        while (!currentDate.isAfter(endDate)) {
            if (currentDate.dayOfWeek != DayOfWeek.SATURDAY && 
                currentDate.dayOfWeek != DayOfWeek.SUNDAY) {
                businessDays++
            }
            currentDate = currentDate.plusDays(1)
        }
        
        return businessDays
    }

    /**
     * Add business days to a date
     */
    fun addBusinessDays(date: LocalDate, businessDays: Long): LocalDate {
        var result = date
        var daysAdded = 0L
        
        while (daysAdded < businessDays) {
            result = result.plusDays(1)
            if (result.dayOfWeek != DayOfWeek.SATURDAY && 
                result.dayOfWeek != DayOfWeek.SUNDAY) {
                daysAdded++
            }
        }
        
        return result
    }

    /**
     * Convert LocalDate to epoch milliseconds
     */
    fun toEpochMillis(date: LocalDate): Long = 
        date.atStartOfDay(UTC).toInstant().toEpochMilli()

    /**
     * Convert epoch milliseconds to LocalDate
     */
    fun fromEpochMillis(epochMillis: Long): LocalDate = 
        Instant.ofEpochMilli(epochMillis).atZone(UTC).toLocalDate()

    /**
     * Get fiscal year for a date (assuming fiscal year starts in April)
     */
    fun getFiscalYear(date: LocalDate = currentDate()): Int {
        return if (date.monthValue >= 4) date.year else date.year - 1
    }

    /**
     * Get fiscal quarter for a date
     */
    fun getFiscalQuarter(date: LocalDate = currentDate()): Int {
        val month = date.monthValue
        return when (month) {
            in 4..6 -> 1
            in 7..9 -> 2
            in 10..12 -> 3
            else -> 4 // January-March
        }
    }

    /**
     * Get time zone offset in hours
     */
    fun getTimezoneOffset(timezone: String = SYSTEM_DEFAULT.id): Int {
        return ZoneId.of(timezone).rules.getOffset(Instant.now()).totalSeconds / 3600
    }

    /**
     * Convert date to different timezone
     */
    fun convertTimezone(
        dateTime: LocalDateTime,
        fromZone: ZoneId = SYSTEM_DEFAULT,
        toZone: ZoneId = UTC
    ): LocalDateTime {
        return dateTime.atZone(fromZone).withZoneSameInstant(toZone).toLocalDateTime()
    }

    /**
     * Get current financial quarter dates
     */
    fun getCurrentFinancialQuarter(): Pair<LocalDate, LocalDate> {
        val today = currentDate()
        val quarter = getFiscalQuarter(today)
        val fiscalYear = getFiscalYear(today)
        
        val startMonth = when (quarter) {
            1 -> 4  // April
            2 -> 7  // July
            3 -> 10 // October
            else -> 1 // January
        }
        
        val startDate = LocalDate.of(
            if (quarter == 4) fiscalYear + 1 else fiscalYear,
            startMonth,
            1
        )
        
        val endDate = startDate.plusMonths(3).minusDays(1)
        
        return Pair(startDate, endDate)
    }

    /**
     * Format duration in human readable format
     */
    fun formatDuration(millis: Long): String {
        val seconds = millis / 1000
        val minutes = seconds / 60
        val hours = minutes / 60
        val days = hours / 24
        
        return when {
            days > 0 -> "$days days, ${hours % 24} hours"
            hours > 0 -> "$hours hours, ${minutes % 60} minutes"
            minutes > 0 -> "$minutes minutes, ${seconds % 60} seconds"
            else -> "$seconds seconds"
        }
    }

    /**
     * Check if time is within business hours (9 AM - 5 PM)
     */
    fun isBusinessHours(dateTime: LocalDateTime = currentDateTime()): Boolean {
        val hour = dateTime.hour
        return hour in 9..16 // 9 AM to 5 PM
    }

    /**
     * Get next business day
     */
    fun nextBusinessDay(date: LocalDate = currentDate()): LocalDate {
        var nextDay = date.plusDays(1)
        while (nextDay.dayOfWeek == DayOfWeek.SATURDAY || 
               nextDay.dayOfWeek == DayOfWeek.SUNDAY) {
            nextDay = nextDay.plusDays(1)
        }
        return nextDay
    }

    /**
     * Calculate due date based on terms (net 30, net 60, etc.)
     */
    fun calculateDueDate(invoiceDate: LocalDate, terms: String): LocalDate? {
        return when (terms.uppercase()) {
            "NET30" -> invoiceDate.plusDays(30)
            "NET60" -> invoiceDate.plusDays(60)
            "NET90" -> invoiceDate.plusDays(90)
            "DUEONRECEIPT" -> invoiceDate
            else -> null
        }?.let { addBusinessDays(it, 0) } // Convert to business day if needed
    }

    /**
     * Get season for a date
     */
    fun getSeason(date: LocalDate = currentDate()): String {
        val month = date.monthValue
        return when (month) {
            in 12..2 -> "WINTER"
            in 3..5 -> "SPRING"
            in 6..8 -> "SUMMER"
            else -> "FALL"
        }
    }

    /**
     * Create a date from year, month, and day with validation
     */
    fun createDate(year: Int, month: Int, day: Int): LocalDate? = runCatching {
        LocalDate.of(year, month, day)
    }.getOrNull()
}