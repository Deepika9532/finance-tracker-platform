// src/main/kotlin/com/finance/tracker/api/utils/FileUtils.kt
package com.finance.tracker.api.utils

import org.springframework.web.multipart.MultipartFile
import java.io.*
import java.nio.file.*
import java.nio.file.attribute.BasicFileAttributes
import java.util.zip.*

/**
 * Utility class for file operations
 */
object FileUtils {

    private const val DEFAULT_BUFFER_SIZE = 8192
    private val ALLOWED_IMAGE_EXTENSIONS = setOf("jpg", "jpeg", "png", "gif", "bmp", "webp")
    private val ALLOWED_DOCUMENT_EXTENSIONS = setOf("pdf", "doc", "docx", "xls", "xlsx", "csv", "txt")
    private val ALLOWED_ARCHIVE_EXTENSIONS = setOf("zip", "rar", "7z", "tar", "gz")
    
    /**
     * Get file extension
     */
    fun getFileExtension(fileName: String): String {
        return fileName.substringAfterLast('.', "").lowercase()
    }
    
    /**
     * Get file name without extension
     */
    fun getFileNameWithoutExtension(fileName: String): String {
        return fileName.substringBeforeLast('.', fileName)
    }
    
    /**
     * Check if file is an image
     */
    fun isImageFile(fileName: String): Boolean {
        val extension = getFileExtension(fileName)
        return ALLOWED_IMAGE_EXTENSIONS.contains(extension)
    }
    
    /**
     * Check if file is a document
     */
    fun isDocumentFile(fileName: String): Boolean {
        val extension = getFileExtension(fileName)
        return ALLOWED_DOCUMENT_EXTENSIONS.contains(extension)
    }
    
    /**
     * Check if file is an archive
     */
    fun isArchiveFile(fileName: String): Boolean {
        val extension = getFileExtension(fileName)
        return ALLOWED_ARCHIVE_EXTENSIONS.contains(extension)
    }
    
    /**
     * Check if file extension is allowed
     */
    fun isAllowedFileExtension(fileName: String, allowedExtensions: Set<String>): Boolean {
        val extension = getFileExtension(fileName)
        return allowedExtensions.contains(extension)
    }
    
    /**
     * Validate file size
     */
    fun isValidFileSize(fileSize: Long, maxSizeBytes: Long): Boolean {
        return fileSize <= maxSizeBytes
    }
    
    /**
     * Get human readable file size
     */
    fun getHumanReadableSize(bytes: Long): String {
        val units = arrayOf("B", "KB", "MB", "GB", "TB", "PB", "EB")
        if (bytes == 0L) return "0 B"
        
        val digitGroups = (Math.log10(bytes.toDouble()) / Math.log10(1024.0)).toInt()
        return String.format(
            "%.2f %s",
            bytes / Math.pow(1024.0, digitGroups.toDouble()),
            units[digitGroups]
        )
    }
    
    /**
     * Read file content as string
     */
    fun readFileContent(file: File, charset: String = "UTF-8"): String {
        return file.readText(charset = Charsets.UTF_8)
    }
    
    /**
     * Write string content to file
     */
    fun writeFileContent(file: File, content: String, charset: String = "UTF-8"): File {
        file.writeText(content, charset = Charsets.UTF_8)
        return file
    }
    
    /**
     * Copy file
     */
    fun copyFile(source: File, destination: File): File {
        source.copyTo(destination, overwrite = true)
        return destination
    }
    
    /**
     * Move file
     */
    fun moveFile(source: File, destination: File): File {
        source.copyTo(destination, overwrite = true)
        source.delete()
        return destination
    }
    
    /**
     * Delete file safely
     */
    fun deleteFile(file: File): Boolean {
        return try {
            file.delete()
        } catch (e: SecurityException) {
            false
        }
    }
    
    /**
     * Delete directory recursively
     */
    fun deleteDirectory(directory: File): Boolean {
        return try {
            directory.deleteRecursively()
        } catch (e: Exception) {
            false
        }
    }
    
    /**
     * Create directory if not exists
     */
    fun createDirectory(directory: File): Boolean {
        return try {
            directory.mkdirs()
        } catch (e: Exception) {
            false
        }
    }
    
    /**
     * List files in directory with filter
     */
    fun listFiles(directory: File, filter: (File) -> Boolean = { true }): List<File> {
        return if (directory.exists() && directory.isDirectory) {
            directory.listFiles()?.filter(filter) ?: emptyList()
        } else {
            emptyList()
        }
    }
    
    /**
     * Get file MIME type
     */
    fun getMimeType(fileName: String): String {
        return try {
            Files.probeContentType(Paths.get(fileName)) ?: "application/octet-stream"
        } catch (e: Exception) {
            "application/octet-stream"
        }
    }
    
    /**
     * Save MultipartFile to disk
     */
    fun saveMultipartFile(multipartFile: MultipartFile, destination: File): File {
        multipartFile.transferTo(destination)
        return destination
    }
    
    /**
     * Validate MultipartFile
     */
    fun validateMultipartFile(
        file: MultipartFile,
        allowedExtensions: Set<String>? = null,
        maxSizeBytes: Long? = null
    ): Pair<Boolean, String?> {
        // Check if file is empty
        if (file.isEmpty) {
            return Pair(false, "File is empty")
        }
        
        // Check file name
        val fileName = file.originalFilename ?: ""
        if (fileName.isBlank()) {
            return Pair(false, "File name is empty")
        }
        
        // Check file extension
        if (allowedExtensions != null) {
            val extension = getFileExtension(fileName)
            if (!allowedExtensions.contains(extension)) {
                return Pair(false, "File type not allowed. Allowed types: ${allowedExtensions.joinToString(", ")}")
            }
        }
        
        // Check file size
        if (maxSizeBytes != null && file.size > maxSizeBytes) {
            return Pair(false, "File size exceeds maximum allowed size of ${getHumanReadableSize(maxSizeBytes)}")
        }
        
        return Pair(true, null)
    }
    
    /**
     * Compress file to ZIP
     */
    fun compressToZip(sourceFile: File, destinationZip: File): File {
        ZipOutputStream(BufferedOutputStream(FileOutputStream(destinationZip))).use { zipOut ->
            addFileToZip(sourceFile, sourceFile.name, zipOut)
        }
        return destinationZip
    }
    
    private fun addFileToZip(fileToZip: File, fileName: String, zipOut: ZipOutputStream) {
        if (fileToZip.isHidden) {
            return
        }
        
        if (fileToZip.isDirectory) {
            if (fileName.endsWith("/")) {
                zipOut.putNextEntry(ZipEntry(fileName))
                zipOut.closeEntry()
            } else {
                zipOut.putNextEntry(ZipEntry("$fileName/"))
                zipOut.closeEntry()
            }
            
            val children = fileToZip.listFiles()
            children?.forEach { childFile ->
                addFileToZip(childFile, "$fileName/${childFile.name}", zipOut)
            }
            return
        }
        
        FileInputStream(fileToZip).use { fis ->
            BufferedInputStream(fis).use { origin ->
                val entry = ZipEntry(fileName)
                zipOut.putNextEntry(entry)
                
                val bytes = ByteArray(DEFAULT_BUFFER_SIZE)
                var length: Int
                while (origin.read(bytes).also { length = it } >= 0) {
                    zipOut.write(bytes, 0, length)
                }
            }
        }
    }
    
    /**
     * Extract ZIP file
     */
    fun extractZip(zipFile: File, destinationDir: File): List<File> {
        val extractedFiles = mutableListOf<File>()
        
        ZipInputStream(BufferedInputStream(FileInputStream(zipFile))).use { zipIn ->
            var entry = zipIn.nextEntry
            
            while (entry != null) {
                val filePath = destinationDir.absolutePath + File.separator + entry.name
                
                if (!entry.isDirectory) {
                    extractFile(zipIn, filePath)
                    extractedFiles.add(File(filePath))
                } else {
                    File(filePath).mkdirs()
                }
                
                zipIn.closeEntry()
                entry = zipIn.nextEntry
            }
        }
        
        return extractedFiles
    }
    
    private fun extractFile(zipIn: ZipInputStream, filePath: String) {
        BufferedOutputStream(FileOutputStream(filePath)).use { bos ->
            val bytes = ByteArray(DEFAULT_BUFFER_SIZE)
            var read: Int
            while (zipIn.read(bytes).also { read = it } != -1) {
                bos.write(bytes, 0, read)
            }
        }
    }
    
    /**
     * Calculate file hash (MD5, SHA-1, SHA-256)
     */
    fun calculateFileHash(file: File, algorithm: String = "SHA-256"): String {
        val digest = java.security.MessageDigest.getInstance(algorithm)
        FileInputStream(file).use { fis ->
            BufferedInputStream(fis).use { bis ->
                val byteArray = ByteArray(DEFAULT_BUFFER_SIZE)
                var bytesCount: Int
                
                while (bis.read(byteArray).also { bytesCount = it } != -1) {
                    digest.update(byteArray, 0, bytesCount)
                }
            }
        }
        
        val bytes = digest.digest()
        return bytes.joinToString("") { "%02x".format(it) }
    }
    
    /**
     * Get file line count
     */
    fun getFileLineCount(file: File): Long {
        return BufferedReader(FileReader(file)).use { reader ->
            reader.lines().count()
        }
    }
    
    /**
     * Create temporary file
     */
    fun createTempFile(prefix: String = "temp_", suffix: String = ".tmp"): File {
        return File.createTempFile(prefix, suffix)
    }
    
    /**
     * Create temporary directory
     */
    fun createTempDirectory(prefix: String = "temp_"): File {
        return Files.createTempDirectory(prefix).toFile()
    }
    
    /**
     * Clean up old temporary files
     */
    fun cleanupOldTempFiles(directory: File, maxAgeHours: Long = 24): Int {
        if (!directory.exists() || !directory.isDirectory) {
            return 0
        }
        
        val cutoffTime = System.currentTimeMillis() - (maxAgeHours * 60 * 60 * 1000)
        var deletedCount = 0
        
        directory.listFiles()?.forEach { file ->
            if (file.lastModified() < cutoffTime) {
                if (file.isDirectory) {
                    deletedCount += cleanupOldTempFiles(file, maxAgeHours)
                    if (file.delete()) {
                        deletedCount++
                    }
                } else if (file.delete()) {
                    deletedCount++
                }
            }
        }
        
        return deletedCount
    }
    
    /**
     * Get disk usage for directory
     */
    fun getDiskUsage(directory: File): Long {
        return if (directory.exists() && directory.isDirectory) {
            Files.walk(directory.toPath())
                .map { it.toFile() }
                .filter { it.isFile }
                .mapToLong { it.length() }
                .sum()
        } else {
            0
        }
    }
    
    /**
     * Search for files by pattern
     */
    fun searchFiles(directory: File, pattern: String): List<File> {
        val foundFiles = mutableListOf<File>()
        val regex = pattern.toRegex(RegexOption.IGNORE_CASE)
        
        if (directory.exists() && directory.isDirectory) {
            directory.walkTopDown().forEach { file ->
                if (file.isFile && regex.containsMatchIn(file.name)) {
                    foundFiles.add(file)
                }
            }
        }
        
        return foundFiles
    }
    
    /**
     * Merge multiple files into one
     */
    fun mergeFiles(files: List<File>, outputFile: File): File {
        BufferedOutputStream(FileOutputStream(outputFile)).use { output ->
            files.forEach { file ->
                BufferedInputStream(FileInputStream(file)).use { input ->
                    val buffer = ByteArray(DEFAULT_BUFFER_SIZE)
                    var bytesRead: Int
                    while (input.read(buffer).also { bytesRead = it } != -1) {
                        output.write(buffer, 0, bytesRead)
                    }
                }
            }
        }
        return outputFile
    }
    
    /**
     * Split file into chunks
     */
    fun splitFile(file: File, chunkSizeBytes: Long): List<File> {
        val chunks = mutableListOf<File>()
        val buffer = ByteArray(DEFAULT_BUFFER_SIZE)
        
        BufferedInputStream(FileInputStream(file)).use { input ->
            var chunkIndex = 0
            var bytesRead: Int
            
            do {
                val chunkFile = File("${file.absolutePath}.part${chunkIndex + 1}")
                BufferedOutputStream(FileOutputStream(chunkFile)).use { output ->
                    var bytesWritten = 0L
                    
                    while (bytesWritten < chunkSizeBytes && 
                           input.read(buffer).also { bytesRead = it } != -1) {
                        output.write(buffer, 0, bytesRead)
                        bytesWritten += bytesRead
                    }
                }
                
                if (chunkFile.exists() && chunkFile.length() > 0) {
                    chunks.add(chunkFile)
                    chunkIndex++
                }
            } while (bytesRead != -1)
        }
        
        return chunks
    }
    
    /**
     * Get file encoding
     */
    fun detectFileEncoding(file: File): String {
        return try {
            val bytes = ByteArray(4)
            FileInputStream(file).use { it.read(bytes) }
            
            when {
                bytes[0] == 0xEF.toByte() && bytes[1] == 0xBB.toByte() && bytes[2] == 0xBF.toByte() -> "UTF-8"
                bytes[0] == 0xFE.toByte() && bytes[1] == 0xFF.toByte() -> "UTF-16BE"
                bytes[0] == 0xFF.toByte() && bytes[1] == 0xFE.toByte() -> "UTF-16LE"
                else -> "UTF-8"
            }
        } catch (e: Exception) {
            "UTF-8"
        }
    }
    
    /**
     * Convert file to Base64
     */
    fun fileToBase64(file: File): String {
        return FileInputStream(file).use { inputStream ->
            Base64.getEncoder().encodeToString(inputStream.readAllBytes())
        }
    }
    
    /**
     * Convert Base64 to file
     */
    fun base64ToFile(base64String: String, outputFile: File): File {
        val bytes = Base64.getDecoder().decode(base64String)
        FileOutputStream(outputFile).use { it.write(bytes) }
        return outputFile
    }
}