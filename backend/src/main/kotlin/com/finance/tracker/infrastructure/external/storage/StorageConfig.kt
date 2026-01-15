package com.yourapp.infrastructure.external.storage

import org.springframework.boot.context.properties.ConfigurationProperties
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import software.amazon.awssdk.auth.credentials.AwsBasicCredentials
import software.amazon.awssdk.auth.credentials.StaticCredentialsProvider
import software.amazon.awssdk.regions.Region
import software.amazon.awssdk.services.s3.S3Client
import software.amazon.awssdk.services.s3.presigner.S3Presigner

@Configuration
@ConfigurationProperties(prefix = "storage")
data class StorageConfig(
    var provider: StorageProvider = StorageProvider.S3,
    var bucketName: String = "",
    var region: String = "us-east-1",
    var accessKeyId: String = "",
    var secretAccessKey: String = "",
    var enablePublicAccess: Boolean = false,
    var folderStructure: String = "",
    var maxFileSize: Long = 10485760, // 10MB default
    var allowedFileTypes: List<String> = listOf("jpg", "jpeg", "png", "pdf", "doc", "docx"),
    var endpoint: String? = null, // For S3-compatible services like MinIO
    var enableEncryption: Boolean = true,
    var storageClass: String = "STANDARD"
) {

    @Bean
    fun s3Client(): S3Client {
        val credentialsProvider = StaticCredentialsProvider.create(
            AwsBasicCredentials.create(accessKeyId, secretAccessKey)
        )

        val builder = S3Client.builder()
            .region(Region.of(region))
            .credentialsProvider(credentialsProvider)

        // For S3-compatible services like MinIO or LocalStack
        endpoint?.let { builder.endpointOverride(java.net.URI.create(it)) }

        return builder.build()
    }

    @Bean
    fun s3Presigner(): S3Presigner {
        val credentialsProvider = StaticCredentialsProvider.create(
            AwsBasicCredentials.create(accessKeyId, secretAccessKey)
        )

        val builder = S3Presigner.builder()
            .region(Region.of(region))
            .credentialsProvider(credentialsProvider)

        endpoint?.let { builder.endpointOverride(java.net.URI.create(it)) }

        return builder.build()
    }

    fun isFileSizeAllowed(size: Long): Boolean {
        return size <= maxFileSize
    }

    fun isFileTypeAllowed(fileName: String): Boolean {
        val extension = fileName.substringAfterLast('.', "").lowercase()
        return allowedFileTypes.map { it.lowercase() }.contains(extension)
    }
}

enum class StorageProvider {
    S3,
    LOCAL,
    AZURE,
    GCS
}

/**
 * Storage properties for application.yml
 * 
 * Example configuration:
 * 
 * storage:
 *   provider: S3
 *   bucket-name: my-app-bucket
 *   region: us-east-1
 *   access-key-id: ${AWS_ACCESS_KEY_ID}
 *   secret-access-key: ${AWS_SECRET_ACCESS_KEY}
 *   enable-public-access: false
 *   folder-structure: uploads
 *   max-file-size: 10485760
 *   allowed-file-types:
 *     - jpg
 *     - jpeg
 *     - png
 *     - pdf
 *   enable-encryption: true
 *   storage-class: STANDARD
 */