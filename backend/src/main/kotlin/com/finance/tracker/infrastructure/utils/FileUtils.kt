package utils

import java.io.File
import java.nio.file.Files
import java.nio.file.Paths

object FileUtils {

    fun readText(path: String): String =
        File(path).readText()

    fun writeText(path: String, content: String, append: Boolean = false) {
        val file = File(path)
        file.parentFile?.mkdirs()
        if (append) {
            file.appendText(content)
        } else {
            file.writeText(content)
        }
    }

    fun exists(path: String): Boolean =
        Files.exists(Paths.get(path))

    fun delete(path: String): Boolean =
        File(path).delete()

    fun sizeInBytes(path: String): Long =
        File(path).length()

    fun extension(path: String): String =
        File(path).extension
}