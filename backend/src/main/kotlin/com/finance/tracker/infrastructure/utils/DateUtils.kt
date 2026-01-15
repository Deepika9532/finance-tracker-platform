package utils

import java.time.*
import java.time.format.DateTimeFormatter

object DateUtils {

    private const val DEFAULT_PATTERN = "yyyy-MM-dd HH:mm:ss"

    fun now(): LocalDateTime = LocalDateTime.now()

    fun today(): LocalDate = LocalDate.now()

    fun format(
        dateTime: LocalDateTime,
        pattern: String = DEFAULT_PATTERN
    ): String {
        val formatter = DateTimeFormatter.ofPattern(pattern)
        return dateTime.format(formatter)
    }

    fun parse(
        dateString: String,
        pattern: String = DEFAULT_PATTERN
    ): LocalDateTime {
        val formatter = DateTimeFormatter.ofPattern(pattern)
        return LocalDateTime.parse(dateString, formatter)
    }

    fun toEpochMillis(dateTime: LocalDateTime): Long =
        dateTime.atZone(ZoneId.systemDefault()).toInstant().toEpochMilli()

    fun fromEpochMillis(epochMillis: Long): LocalDateTime =
        Instant.ofEpochMilli(epochMillis)
            .atZone(ZoneId.systemDefault())
            .toLocalDateTime()

    fun isPast(dateTime: LocalDateTime): Boolean =
        dateTime.isBefore(now())

    fun isFuture(dateTime: LocalDateTime): Boolean =
        dateTime.isAfter(now())
}