package com.finance.tracker.application.service.transactions

import com.finance.tracker.api.dto.response.transaction.ImportResultResponse
import com.finance.tracker.domain.entities.Transaction
import com.finance.tracker.domain.repositories.TransactionRepository
import com.finance.tracker.domain.repositories.AccountRepository
import com.finance.tracker.domain.repositories.CategoryRepository
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import org.springframework.web.multipart.MultipartFile
import java.io.BufferedReader
import java.io.InputStreamReader
import java.math.BigDecimal
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter

@Service
class ImportTransactionService(
    private val transactionRepository: TransactionRepository,
    private val accountRepository: AccountRepository,
    private val categoryRepository: CategoryRepository
) {
    
    @Transactional
    fun importFromCsv(
        userId: Long,
        accountId: Long,
        file: MultipartFile
    ): ImportResultResponse {
        // Verify account belongs to user
        val account = accountRepository.findByIdAndUserId(accountId, userId)
            ?: throw IllegalArgumentException("Account not found or doesn't belong to user")
        
        val transactions = mutableListOf<Transaction>()
        val errors = mutableListOf<String>()
        var successCount = 0
        var errorCount = 0
        
        BufferedReader(InputStreamReader(file.inputStream)).use { reader ->
            val header = reader.readLine() // Skip header
            
            reader.lineSequence().forEachIndexed { index, line ->
                try {
                    val parts = line.split(",").map { it.trim().removeSurrounding("\"") }
                    
                    if (parts.size < 4) {
                        errors.add("Line ${index + 2}: Invalid format - not enough columns")
                        errorCount++
                        return@forEachIndexed
                    }
                    
                    val date = parseDate(parts[0])
                    val description = parts[1]
                    val amount = parts[2].toBigDecimal()
                    val type = parts[3].uppercase()
                    val categoryName = parts.getOrNull(4)
                    val notes = parts.getOrNull(5)
                    val tags = parts.getOrNull(6)?.split(";")?.map { it.trim() } ?: emptyList()
                    
                    // Find or create category
                    val categoryId = categoryName?.let { name ->
                        categoryRepository.findByUserIdAndName(userId, name)?.id
                    }
                    
                    val transaction = Transaction(
                        userId = userId,
                        accountId = accountId,
                        categoryId = categoryId,
                        type = type,
                        amount = amount,
                        description = description,
                        notes = notes,
                        date = date,
                        tags = tags,
                        createdAt = LocalDateTime.now(),
                        updatedAt = LocalDateTime.now()
                    )
                    
                    transactions.add(transaction)
                    
                    // Update account balance
                    when (type) {
                        "INCOME" -> account.balance += amount
                        "EXPENSE" -> account.balance -= amount
                    }
                    
                    successCount++
                } catch (e: Exception) {
                    errors.add("Line ${index + 2}: ${e.message}")
                    errorCount++
                }
            }
        }
        
        // Save all transactions
        if (transactions.isNotEmpty()) {
            transactionRepository.saveAll(transactions)
            accountRepository.save(account)
        }
        
        return ImportResultResponse(
            totalRows = successCount + errorCount,
            successCount = successCount,
            errorCount = errorCount,
            errors = errors
        )
    }
    
    @Transactional
    fun importFromOfx(userId: Long, accountId: Long, file: MultipartFile): ImportResultResponse {
        // OFX parsing implementation
        throw NotImplementedError("OFX import not yet implemented")
    }
    
    private fun parseDate(dateString: String): LocalDate {
        val formats = listOf(
            DateTimeFormatter.ISO_LOCAL_DATE,
            DateTimeFormatter.ofPattern("MM/dd/yyyy"),
            DateTimeFormatter.ofPattern("dd/MM/yyyy"),
            DateTimeFormatter.ofPattern("yyyy-MM-dd")
        )
        
        for (format in formats) {
            try {
                return LocalDate.parse(dateString, format)
            } catch (e: Exception) {
                continue
            }
        }
        
        throw IllegalArgumentException("Unable to parse date: $dateString")
    }
}