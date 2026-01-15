package com.yourapp.infrastructure.external.storage

import java.io.InputStream

/**
 * File Storage Service Interface
 * Defines operations for file storage across different providers
 */
interface FileStorageService {

    /**
     * Upload a file to storage
     * 
     * @param file The file input stream
     * @param fileName Original file name
     * @param contentType MIME type of the file
     * @param metadata Additional metadata to store with the file
     * @return The unique file key/identifier in storage
     */
    fun upload(
        file: InputStream,
        fileName: String,
        contentType: String,
        metadata: Map<String, String> = emptyMap()
    ): String

    /**
     * Download a file from storage
     * 
     * @param fileKey The unique file identifier
     * @return InputStream of the file content
     */
    fun download(fileKey: String): InputStream

    /**
     * Delete a file from storage
     * 
     * @param fileKey The unique file identifier
     * @return True if deletion was successful
     */
    fun delete(fileKey: String): Boolean

    /**
     * Check if a file exists in storage
     * 
     * @param fileKey The unique file identifier
     * @return True if file exists
     */
    fun exists(fileKey: String): Boolean

    /**
     * Get the URL to access a file
     * 
     * @param fileKey The unique file identifier
     * @return URL string to access the file
     */
    fun getFileUrl(fileKey: String): String

    /**
     * Get metadata associated with a file
     * 
     * @param fileKey The unique file identifier
     * @return Map of metadata key-value pairs
     */
    fun getMetadata(fileKey: String): Map<String, String>
}

/**
 * Extended file storage operations
 */
interface ExtendedFileStorageService : FileStorageService {

    /**
     * Upload a file with validation
     */
    fun uploadWithValidation(
        file: InputStream,
        fileName: String,
        contentType: String,
        fileSize: Long,
        metadata: Map<String, String> = emptyMap()
    ): FileUploadResult

    /**
     * Generate a temporary download link
     */
    fun generateTemporaryDownloadUrl(fileKey: String, expirationMinutes: Int = 60): String

    /**
     * Move a file to a different location/folder
     */
    fun moveFile(sourceKey: String, destinationKey: String): Boolean

    /**
     * Get file size in bytes
     */
    fun getFileSize(fileKey: String): Long
}

/**
 * Result of file upload operation
 */
data class FileUploadResult(
    val success: Boolean,
    val fileKey: String? = null,
    val fileUrl: String? = null,
    val errorMessage: String? = null,
    val fileSize: Long = 0,
    val contentType: String = ""
)

/**
 * File informationDTO
 */
data class FileInfo(
    val fileKey: String,
    val fileName: String,
    val contentType: String,
    val size: Long,
    val uploadedAt: Long,
    val metadata: Map<String, String> = emptyMap()
)