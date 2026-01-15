package utils

object Logger {

    enum class Level { DEBUG, INFO, WARN, ERROR }

    var minLevel: Level = Level.DEBUG

    private fun shouldLog(level: Level): Boolean =
        level.ordinal >= minLevel.ordinal

    fun debug(tag: String, message: String) {
        if (shouldLog(Level.DEBUG)) {
            println("[DEBUG][$tag] $message")
        }
    }

    fun info(tag: String, message: String) {
        if (shouldLog(Level.INFO)) {
            println("[INFO][$tag] $message")
        }
    }

    fun warn(tag: String, message: String) {
        if (shouldLog(Level.WARN)) {
            println("[WARN][$tag] $message")
        }
    }

    fun error(tag: String, message: String, throwable: Throwable? = null) {
        if (shouldLog(Level.ERROR)) {
            println("[ERROR][$tag] $message")
            throwable?.printStackTrace()
        }
    }
}