package com.financetracker.exception.system

import com.financetracker.exception.DomainException
import java.nio.file.Path

/**
 * Thrown when file processing operations fail
 */
class FileProcessingException(
    fileName: String,
    operation: String,
    cause: Throwable? = null
) : SystemException(
    message = "File processing error for '$fileName' during $operation",
    code = "FILE_PROCESSING_ERROR",
    details = buildDetails(fileName, operation),
    cause = cause
) {
    companion object {
        private fun buildDetails(fileName: String, operation: String): Map<String, Any> {
            return mapOf(
                "fileName" to fileName,
                "operation" to operation,
                "timestamp" to System.currentTimeMillis(),
                "suggestion" to "Check file permissions, format, and disk space"
            )
        }
        
        fun readError(fileName: String, path: Path, cause: Throwable): FileProcessingException {
            return FileProcessingException(
                fileName = fileName,
                operation = "READ",
                cause = cause
            ).apply {
                this.message = "Failed to read file '$fileName' from $path"
                this.details?.plus(
                    mapOf(
                        "path" to path.toString(),
                        "errorType" to "READ_ERROR",
                        "suggestion" to "Check file existence and read permissions"
                    )
                )
            }
        }
        
        fun writeError(fileName: String, path: Path, cause: Throwable): FileProcessingException {
            return FileProcessingException(
                fileName = fileName,
                operation = "WRITE",
                cause = cause
            ).apply {
                this.message = "Failed to write file '$fileName' to $path"
                this.details?.plus(
                    mapOf(
                        "path" to path.toString(),
                        "errorType" to "WRITE_ERROR",
                        "suggestion" to "Check disk space and write permissions"
                    )
                )
            }
        }
        
        fun deleteError(fileName: String, path: Path, cause: Throwable): FileProcessingException {
            return FileProcessingException(
                fileName = fileName,
                operation = "DELETE",
                cause = cause
            ).apply {
                this.message = "Failed to delete file '$fileName' from $path"
                this.details?.plus(
                    mapOf(
                        "path" to path.toString(),
                        "errorType" to "DELETE_ERROR",
                        "suggestion" to "Check file permissions and lock status"
                    )
                )
            }
        }
        
        fun parseError(fileName: String, fileType: String, lineNumber: Int? = null): FileProcessingException {
            return FileProcessingException(
                fileName = fileName,
                operation = "PARSE"
            ).apply {
                this.message = lineNumber?.let { 
                    "Failed to parse $fileType file '$fileName' at line $lineNumber" 
                } ?: "Failed to parse $fileType file '$fileName'"
                
                this.details?.plus(
                    mapOf(
                        "fileType" to fileType,
                        "lineNumber" to lineNumber,
                        "errorType" to "PARSE_ERROR",
                        "suggestion" to "Check file format and encoding"
                    )
                )
            }
        }
        
        fun sizeExceeded(fileName: String, maxSize: Long, actualSize: Long): FileProcessingException {
            return FileProcessingException(
                fileName = fileName,
                operation = "VALIDATE_SIZE"
            ).apply {
                this.message = "File '$fileName' size ($actualSize bytes) exceeds maximum allowed ($maxSize bytes)"
                this.details?.plus(
                    mapOf(
                        "maxSizeBytes" to maxSize,
                        "actualSizeBytes" to actualSize,
                        "errorType" to "SIZE_EXCEEDED",
                        "suggestion" to "Compress file or split into smaller parts"
                    )
                )
            }
        }
        
        fun invalidFormat(fileName: String, expectedFormat: String, actualFormat: String): FileProcessingException {
            return FileProcessingException(
                fileName = fileName,
                operation = "VALIDATE_FORMAT"
            ).apply {
                this.message = "File '$fileName' has invalid format. Expected: $expectedFormat, Actual: $actualFormat"
                this.details?.plus(
                    mapOf(
                        "expectedFormat" to expectedFormat,
                        "actualFormat" to actualFormat,
                        "errorType" to "INVALID_FORMAT",
                        "suggestion" to "Convert file to supported format"
                    )
                )
            }
        }
        
        fun virusScanFailed(fileName: String, reason: String): FileProcessingException {
            return FileProcessingException(
                fileName = fileName,
                operation = "VIRUS_SCAN"
            ).apply {
                this.message = "Virus scan failed for file '$fileName'. Reason: $reason"
                this.details?.plus(
                    mapOf(
                        "errorType" to "VIRUS_SCAN_FAILED",
                        "reason" to reason,
                        "suggestion" to "Scan file with updated antivirus software"
                    )
                )
            }
        }
        
        fun encryptionError(fileName: String, operation: String, cause: Throwable): FileProcessingException {
            return FileProcessingException(
                fileName = fileName,
                operation = operation,
                cause = cause
            ).apply {
                this.message = "Encryption error for file '$fileName' during $operation"
                this.details?.plus(
                    mapOf(
                        "errorType" to "ENCRYPTION_ERROR",
                        "suggestion" to "Check encryption keys and algorithm compatibility"
                    )
                )
            }
        }
    }
}