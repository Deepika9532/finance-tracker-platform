package com.yourapp.infrastructure.external.storage

import com.yourapp.domain.exceptions.StorageException
import org.springframework.stereotype.Component
import software.amazon.awssdk.core.sync.RequestBody
import software.amazon.awssdk.services.s3.S3Client
import software.amazon.awssdk.services.s3.model.*
import software.amazon.awssdk.services.s3.presigner.S3Presigner
import software.amazon.awssdk.services.s3.presigner.model.GetObjectPresignRequest
import software.amazon.awssdk.services.s3.presigner.model.PutObjectPresignRequest
import java.io.InputStream
import java.net.URL
import java.time.Duration
import java.util.*

/**
 * AWS S3 Storage Adapter
 * Implements file storage operations using Amazon S3
 */
@Component
class S3StorageAdapter(
    private val s3Client: S3Client,
    private val s3Presigner: S3Presigner,
    private val storageConfig: StorageConfig
) : FileStorageService {

    override fun upload(
        file: InputStream,
        fileName: String,
        contentType: String,
        metadata: Map<String, String>
    ): String {
        try {
            val key = generateFileKey(fileName)
            val bucket = storageConfig.bucketName

            val metadataBuilder = mutableMapOf<String, String>()
            metadataBuilder.putAll(metadata)
            metadataBuilder["original-filename"] = fileName
            metadataBuilder["upload-timestamp"] = System.currentTimeMillis().toString()

            val putObjectRequest = PutObjectRequest.builder()
                .bucket(bucket)
                .key(key)
                .contentType(contentType)
                .metadata(metadataBuilder)
                .build()

            s3Client.putObject(putObjectRequest, RequestBody.fromInputStream(file, file.available().toLong()))

            return key
        } catch (e: Exception) {
            throw StorageException("Failed to upload file to S3: ${e.message}", e)
        }
    }

    override fun download(fileKey: String): InputStream {
        try {
            val bucket = storageConfig.bucketName

            val getObjectRequest = GetObjectRequest.builder()
                .bucket(bucket)
                .key(fileKey)
                .build()

            return s3Client.getObject(getObjectRequest)
        } catch (e: NoSuchKeyException) {
            throw StorageException("File not found: $fileKey", e)
        } catch (e: Exception) {
            throw StorageException("Failed to download file from S3: ${e.message}", e)
        }
    }

    override fun delete(fileKey: String): Boolean {
        return try {
            val bucket = storageConfig.bucketName

            val deleteObjectRequest = DeleteObjectRequest.builder()
                .bucket(bucket)
                .key(fileKey)
                .build()

            s3Client.deleteObject(deleteObjectRequest)
            true
        } catch (e: Exception) {
            throw StorageException("Failed to delete file from S3: ${e.message}", e)
        }
    }

    override fun exists(fileKey: String): Boolean {
        return try {
            val bucket = storageConfig.bucketName

            val headObjectRequest = HeadObjectRequest.builder()
                .bucket(bucket)
                .key(fileKey)
                .build()

            s3Client.headObject(headObjectRequest)
            true
        } catch (e: NoSuchKeyException) {
            false
        } catch (e: Exception) {
            throw StorageException("Failed to check file existence in S3: ${e.message}", e)
        }
    }

    override fun getFileUrl(fileKey: String): String {
        return if (storageConfig.enablePublicAccess) {
            "https://${storageConfig.bucketName}.s3.${storageConfig.region}.amazonaws.com/$fileKey"
        } else {
            generatePresignedUrl(fileKey, Duration.ofHours(1))
        }
    }

    override fun getMetadata(fileKey: String): Map<String, String> {
        try {
            val bucket = storageConfig.bucketName

            val headObjectRequest = HeadObjectRequest.builder()
                .bucket(bucket)
                .key(fileKey)
                .build()

            val response = s3Client.headObject(headObjectRequest)
            return response.metadata()
        } catch (e: NoSuchKeyException) {
            throw StorageException("File not found: $fileKey", e)
        } catch (e: Exception) {
            throw StorageException("Failed to get file metadata from S3: ${e.message}", e)
        }
    }

    /**
     * Generate a presigned URL for secure temporary access to a file
     */
    fun generatePresignedUrl(fileKey: String, duration: Duration): String {
        try {
            val bucket = storageConfig.bucketName

            val getObjectRequest = GetObjectRequest.builder()
                .bucket(bucket)
                .key(fileKey)
                .build()

            val presignRequest = GetObjectPresignRequest.builder()
                .signatureDuration(duration)
                .getObjectRequest(getObjectRequest)
                .build()

            val presignedUrl = s3Presigner.presignGetObject(presignRequest)
            return presignedUrl.url().toString()
        } catch (e: Exception) {
            throw StorageException("Failed to generate presigned URL: ${e.message}", e)
        }
    }

    /**
     * Generate a presigned URL for uploading a file directly to S3
     */
    fun generatePresignedUploadUrl(
        fileName: String,
        contentType: String,
        duration: Duration = Duration.ofMinutes(15)
    ): PresignedUploadUrl {
        try {
            val key = generateFileKey(fileName)
            val bucket = storageConfig.bucketName

            val putObjectRequest = PutObjectRequest.builder()
                .bucket(bucket)
                .key(key)
                .contentType(contentType)
                .build()

            val presignRequest = PutObjectPresignRequest.builder()
                .signatureDuration(duration)
                .putObjectRequest(putObjectRequest)
                .build()

            val presignedUrl = s3Presigner.presignPutObject(presignRequest)

            return PresignedUploadUrl(
                url = presignedUrl.url().toString(),
                fileKey = key,
                expiresIn = duration.seconds
            )
        } catch (e: Exception) {
            throw StorageException("Failed to generate presigned upload URL: ${e.message}", e)
        }
    }

    /**
     * Copy a file within S3
     */
    fun copyFile(sourceKey: String, destinationKey: String): String {
        try {
            val bucket = storageConfig.bucketName

            val copyObjectRequest = CopyObjectRequest.builder()
                .sourceBucket(bucket)
                .sourceKey(sourceKey)
                .destinationBucket(bucket)
                .destinationKey(destinationKey)
                .build()

            s3Client.copyObject(copyObjectRequest)
            return destinationKey
        } catch (e: Exception) {
            throw StorageException("Failed to copy file in S3: ${e.message}", e)
        }
    }

    /**
     * List files with a specific prefix
     */
    fun listFiles(prefix: String = "", maxKeys: Int = 1000): List<S3FileInfo> {
        try {
            val bucket = storageConfig.bucketName

            val listObjectsRequest = ListObjectsV2Request.builder()
                .bucket(bucket)
                .prefix(prefix)
                .maxKeys(maxKeys)
                .build()

            val response = s3Client.listObjectsV2(listObjectsRequest)

            return response.contents().map { s3Object ->
                S3FileInfo(
                    key = s3Object.key(),
                    size = s3Object.size(),
                    lastModified = s3Object.lastModified(),
                    etag = s3Object.eTag()
                )
            }
        } catch (e: Exception) {
            throw StorageException("Failed to list files in S3: ${e.message}", e)
        }
    }

    /**
     * Delete multiple files at once
     */
    fun batchDelete(fileKeys: List<String>): BatchDeleteResult {
        try {
            val bucket = storageConfig.bucketName

            val objectIdentifiers = fileKeys.map { key ->
                ObjectIdentifier.builder().key(key).build()
            }

            val deleteRequest = Delete.builder()
                .objects(objectIdentifiers)
                .build()

            val deleteObjectsRequest = DeleteObjectsRequest.builder()
                .bucket(bucket)
                .delete(deleteRequest)
                .build()

            val response = s3Client.deleteObjects(deleteObjectsRequest)

            return BatchDeleteResult(
                deletedCount = response.deleted().size,
                errorCount = response.errors().size,
                errors = response.errors().map { it.key() to it.message() }
            )
        } catch (e: Exception) {
            throw StorageException("Failed to batch delete files from S3: ${e.message}", e)
        }
    }

    /**
     * Generate a unique file key with optional folder structure
     */
    private fun generateFileKey(fileName: String): String {
        val uuid = UUID.randomUUID().toString()
        val extension = fileName.substringAfterLast('.', "")
        val sanitizedName = fileName.replace(Regex("[^a-zA-Z0-9._-]"), "_")
        
        return if (storageConfig.folderStructure.isNotEmpty()) {
            "${storageConfig.folderStructure}/$uuid-$sanitizedName"
        } else {
            "$uuid-$sanitizedName"
        }
    }

    /**
     * Get file size without downloading the entire file
     */
    fun getFileSize(fileKey: String): Long {
        try {
            val bucket = storageConfig.bucketName

            val headObjectRequest = HeadObjectRequest.builder()
                .bucket(bucket)
                .key(fileKey)
                .build()

            val response = s3Client.headObject(headObjectRequest)
            return response.contentLength()
        } catch (e: Exception) {
            throw StorageException("Failed to get file size from S3: ${e.message}", e)
        }
    }

    /**
     * Check if bucket exists and is accessible
     */
    fun healthCheck(): Boolean {
        return try {
            val bucket = storageConfig.bucketName
            val headBucketRequest = HeadBucketRequest.builder()
                .bucket(bucket)
                .build()
            
            s3Client.headBucket(headBucketRequest)
            true
        } catch (e: Exception) {
            false
        }
    }
}

/**
 * Data class for presigned upload URL information
 */
data class PresignedUploadUrl(
    val url: String,
    val fileKey: String,
    val expiresIn: Long
)

/**
 * Data class for S3 file information
 */
data class S3FileInfo(
    val key: String,
    val size: Long,
    val lastModified: java.time.Instant,
    val etag: String
)

/**
 * Data class for batch delete results
 */
data class BatchDeleteResult(
    val deletedCount: Int,
    val errorCount: Int,
    val errors: List<Pair<String, String>>
)