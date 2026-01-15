package com.finance.tracker.application.service.transactions

import com.finance.tracker.domain.repositories.TransactionRepository
import com.finance.tracker.domain.repositories.CategoryRepository
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.io.ByteArrayOutputStream
import java.time.LocalDate
import java.time.format.DateTimeFormatter

@Service
class ExportTransactionService(
    private val transactionRepository: TransactionRepository,
    private val categoryRepository: CategoryRepository
) {
    
    @Transactional(readOnly = true)
    fun exportToCsv(
        userId: Long,
        startDate: LocalDate? = null,
        endDate: LocalDate? = null,
        accountId: Long? = null
    ): ByteArray {
        val transactions = when {
            accountId != null -> {
                transactionRepository.findByUserIdAndAccountIdAndDateBetween(
                    userId, accountId, startDate, endDate, null
                ).content
            }
            else -> {
                transactionRepository.findByUserIdAndDateBetween(
                    userId, startDate, endDate, null
                ).content
            }
        }
        
        val output = ByteArrayOutputStream()
        output.bufferedWriter().use { writer ->
            // Write header
            writer.write("Date,Description,Amount,Type,Category,Notes,Tags\n")
            
            // Write transactions
            transactions.forEach { transaction ->
                val category = transaction.categoryId?.let { categoryId ->
                    categoryRepository.findById(categoryId).orElse(null)?.name ?: ""
                } ?: ""
                
                val tags = transaction.tags.joinToString(";")
                val notes = transaction.notes?.replace(",", ";") ?: ""
                val description = transaction.description.replace(",", ";")
                
                writer.write(
                    "${transaction.date.format(DateTimeFormatter.ISO_LOCAL_DATE)}," +
                    "\"$description\"," +
                    "${transaction.amount}," +
                    "${transaction.type}," +
                    "\"$category\"," +
                    "\"$notes\"," +
                    "\"$tags\"\n"
                )
            }
        }
        
        return output.toByteArray()
    }
    
    @Transactional(readOnly = true)
    fun exportToPdf(
        userId: Long,
        startDate: LocalDate? = null,
        endDate: LocalDate? = null,
        accountId: Long? = null
    ): ByteArray {
        // PDF generation implementation
        // This would typically use a library like iText or Apache PDFBox
        throw NotImplementedError("PDF export not yet implemented")
    }
    
    @Transactional(readOnly = true)
    fun exportToExcel(
        userId: Long,
        startDate: LocalDate? = null,
        endDate: LocalDate? = null,
        accountId: Long? = null
    ): ByteArray {
        // Excel generation implementation
        // This would typically use Apache POI
        throw NotImplementedError("Excel export not yet implemented")
    }
    
    @Transactional(readOnly = true)
    fun exportToJson(
        userId: Long,
        startDate: LocalDate? = null,
        endDate: LocalDate? = null,
        accountId: Long? = null
    ): String {
        val transactions = when {
            accountId != null -> {
                transactionRepository.findByUserIdAndAccountIdAndDateBetween(
                    userId, accountId, startDate, endDate, null
                ).content
            }
            else -> {
                transactionRepository.findByUserIdAndDateBetween(
                    userId, startDate, endDate, null
                ).content
            }
        }
        
        // Simple JSON serialization
        // In production, use Jackson or Gson
        val jsonArray = transactions.joinToString(",\n  ") { transaction ->
            val category = transaction.categoryId?.let { categoryId ->
                categoryRepository.findById(categoryId).orElse(null)?.name ?: ""
            } ?: ""
            
            """
            {
                "id": ${transaction.id},
                "date": "${transaction.date}",
                "description": "${transaction.description}",
                "amount": ${transaction.amount},
                "type": "${transaction.type}",
                "category": "$category",
                "notes": "${transaction.notes ?: ""}",
                "tags": ${transaction.tags.joinToString(",", "[", "]") { "\"$it\"" }}
            }
            """.trimIndent()
        }
        
        return "[\n  $jsonArray\n]"
    }
}