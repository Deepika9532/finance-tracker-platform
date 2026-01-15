package com.example.budgetbuddy.domain.usecases.transactions

import com.example.budgetbuddy.data.repository.TransactionRepository
import com.example.budgetbuddy.domain.model.Transaction
import com.example.budgetbuddy.domain.model.TransactionType
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.math.BigDecimal
import java.time.LocalDate
import javax.inject.Inject

/**
 * Service for searching and filtering transactions
 */
class TransactionSearchService @Inject constructor(
    private val transactionRepository: TransactionRepository
) {
    /**
     * Search transactions with multiple filter criteria
     */
    fun searchTransactions(
        query: String? = null,
        startDate: LocalDate? = null,
        endDate: LocalDate? = null,
        type: TransactionType? = null,
        categoryIds: List<String>? = null,
        accountIds: List<String>? = null,
        minAmount: BigDecimal? = null,
        maxAmount: BigDecimal? = null,
        tags: List<String>? = null,
        excludeTransfers: Boolean = false
    ): Flow<List<Transaction>> {
        return transactionRepository.getAllTransactions().map { transactions ->
            transactions.filter { transaction ->
                // Text search filter
                val matchesQuery = query?.let {
                    val searchQuery = it.lowercase()
                    transaction.description.lowercase().contains(searchQuery) ||
                            transaction.note?.lowercase()?.contains(searchQuery) == true ||
                            transaction.payee?.lowercase()?.contains(searchQuery) == true
                } ?: true

                // Date range filter
                val matchesDateRange = when {
                    startDate != null && endDate != null ->
                        transaction.date >= startDate && transaction.date <= endDate
                    startDate != null -> transaction.date >= startDate
                    endDate != null -> transaction.date <= endDate
                    else -> true
                }

                // Transaction type filter
                val matchesType = type?.let { transaction.type == it } ?: true

                // Category filter
                val matchesCategory = categoryIds?.let {
                    transaction.categoryId in it
                } ?: true

                // Account filter
                val matchesAccount = accountIds?.let {
                    transaction.accountId in it ||
                            transaction.toAccountId in it
                } ?: true

                // Amount range filter
                val matchesAmountRange = when {
                    minAmount != null && maxAmount != null ->
                        transaction.amount >= minAmount && transaction.amount <= maxAmount
                    minAmount != null -> transaction.amount >= minAmount
                    maxAmount != null -> transaction.amount <= maxAmount
                    else -> true
                }

                // Tags filter (transaction must have at least one of the specified tags)
                val matchesTags = tags?.let { searchTags ->
                    transaction.tags.any { tag -> searchTags.contains(tag) }
                } ?: true

                // Transfer filter
                val matchesTransferFilter = if (excludeTransfers) {
                    transaction.type != TransactionType.TRANSFER
                } else {
                    true
                }

                matchesQuery && matchesDateRange && matchesType &&
                        matchesCategory && matchesAccount && matchesAmountRange &&
                        matchesTags && matchesTransferFilter
            }
        }
    }

    /**
     * Quick search by description only
     */
    fun quickSearch(query: String): Flow<List<Transaction>> {
        return transactionRepository.getAllTransactions().map { transactions ->
            val searchQuery = query.lowercase()
            transactions.filter {
                it.description.lowercase().contains(searchQuery) ||
                        it.note?.lowercase()?.contains(searchQuery) == true ||
                        it.payee?.lowercase()?.contains(searchQuery) == true
            }
        }
    }

    /**
     * Search transactions by category
     */
    fun searchByCategory(categoryId: String): Flow<List<Transaction>> {
        return transactionRepository.getTransactionsByCategory(categoryId)
    }

    /**
     * Search transactions by account
     */
    fun searchByAccount(accountId: String): Flow<List<Transaction>> {
        return transactionRepository.getTransactionsByAccount(accountId)
    }

    /**
     * Search transactions by date range
     */
    fun searchByDateRange(
        startDate: LocalDate,
        endDate: LocalDate
    ): Flow<List<Transaction>> {
        return transactionRepository.getTransactionsByDateRange(startDate, endDate)
    }

    /**
     * Search transactions by type
     */
    fun searchByType(type: TransactionType): Flow<List<Transaction>> {
        return transactionRepository.getAllTransactions().map { transactions ->
            transactions.filter { it.type == type }
        }
    }

    /**
     * Search transactions by amount range
     */
    fun searchByAmountRange(
        minAmount: BigDecimal,
        maxAmount: BigDecimal
    ): Flow<List<Transaction>> {
        return transactionRepository.getAllTransactions().map { transactions ->
            transactions.filter {
                it.amount >= minAmount && it.amount <= maxAmount
            }
        }
    }

    /**
     * Search transactions with specific tags
     */
    fun searchByTags(tags: List<String>): Flow<List<Transaction>> {
        return transactionRepository.getAllTransactions().map { transactions ->
            transactions.filter { transaction ->
                transaction.tags.any { tag -> tags.contains(tag) }
            }
        }
    }

    /**
     * Search recurring transactions
     */
    fun searchRecurringTransactions(): Flow<List<Transaction>> {
        return transactionRepository.getAllTransactions().map { transactions ->
            transactions.filter { it.isRecurring }
        }
    }

    /**
     * Search pending transactions
     */
    fun searchPendingTransactions(): Flow<List<Transaction>> {
        return transactionRepository.getAllTransactions().map { transactions ->
            transactions.filter { !it.isCleared }
        }
    }

    /**
     * Search transactions by payee
     */
    fun searchByPayee(payee: String): Flow<List<Transaction>> {
        return transactionRepository.getAllTransactions().map { transactions ->
            val searchPayee = payee.lowercase()
            transactions.filter {
                it.payee?.lowercase()?.contains(searchPayee) == true
            }
        }
    }

    /**
     * Search large transactions above a threshold
     */
    fun searchLargeTransactions(threshold: BigDecimal): Flow<List<Transaction>> {
        return transactionRepository.getAllTransactions().map { transactions ->
            transactions.filter { it.amount >= threshold }
        }
    }

    /**
     * Search transactions with attachments
     */
    fun searchWithAttachments(): Flow<List<Transaction>> {
        return transactionRepository.getAllTransactions().map { transactions ->
            transactions.filter { it.attachments.isNotEmpty() }
        }
    }

    /**
     * Search similar transactions (by description)
     */
    fun searchSimilarTransactions(
        referenceTransaction: Transaction,
        threshold: Double = 0.5
    ): Flow<List<Transaction>> {
        return transactionRepository.getAllTransactions().map { transactions ->
            transactions.filter { transaction ->
                transaction.id != referenceTransaction.id &&
                        calculateSimilarity(
                            transaction.description,
                            referenceTransaction.description
                        ) >= threshold
            }
        }
    }

    /**
     * Get recent search suggestions based on transaction descriptions
     */
    fun getSearchSuggestions(
        query: String,
        limit: Int = 5
    ): Flow<List<String>> {
        return transactionRepository.getAllTransactions().map { transactions ->
            val searchQuery = query.lowercase()
            transactions
                .filter {
                    it.description.lowercase().contains(searchQuery) ||
                            it.payee?.lowercase()?.contains(searchQuery) == true
                }
                .map { it.description }
                .distinct()
                .take(limit)
        }
    }

    /**
     * Calculate similarity between two strings using Levenshtein distance
     */
    private fun calculateSimilarity(str1: String, str2: String): Double {
        val longer = if (str1.length > str2.length) str1 else str2
        val shorter = if (str1.length > str2.length) str2 else str1

        if (longer.isEmpty()) return 1.0

        val longerLength = longer.length
        val editDistance = computeLevenshteinDistance(
            longer.lowercase(),
            shorter.lowercase()
        )

        return (longerLength - editDistance) / longerLength.toDouble()
    }

    /**
     * Compute Levenshtein distance between two strings
     */
    private fun computeLevenshteinDistance(str1: String, str2: String): Int {
        val costs = IntArray(str2.length + 1)

        for (i in 0..str1.length) {
            var lastValue = i
            for (j in 0..str2.length) {
                if (i == 0) {
                    costs[j] = j
                } else if (j > 0) {
                    var newValue = costs[j - 1]
                    if (str1[i - 1] != str2[j - 1]) {
                        newValue = minOf(
                            minOf(newValue, lastValue),
                            costs[j]
                        ) + 1
                    }
                    costs[j - 1] = lastValue
                    lastValue = newValue
                }
            }
            if (i > 0) {
                costs[str2.length] = lastValue
            }
        }

        return costs[str2.length]
    }

    /**
     * Advanced search with sorting and pagination support
     */
    data class SearchResult(
        val transactions: List<Transaction>,
        val totalCount: Int,
        val hasMore: Boolean
    )

    enum class SortBy {
        DATE_DESC,
        DATE_ASC,
        AMOUNT_DESC,
        AMOUNT_ASC,
        DESCRIPTION_ASC,
        DESCRIPTION_DESC
    }

    suspend fun advancedSearch(
        query: String? = null,
        startDate: LocalDate? = null,
        endDate: LocalDate? = null,
        type: TransactionType? = null,
        categoryIds: List<String>? = null,
        accountIds: List<String>? = null,
        minAmount: BigDecimal? = null,
        maxAmount: BigDecimal? = null,
        tags: List<String>? = null,
        excludeTransfers: Boolean = false,
        sortBy: SortBy = SortBy.DATE_DESC,
        page: Int = 0,
        pageSize: Int = 20
    ): Flow<SearchResult> {
        return searchTransactions(
            query = query,
            startDate = startDate,
            endDate = endDate,
            type = type,
            categoryIds = categoryIds,
            accountIds = accountIds,
            minAmount = minAmount,
            maxAmount = maxAmount,
            tags = tags,
            excludeTransfers = excludeTransfers
        ).map { transactions ->
            // Sort transactions
            val sorted = when (sortBy) {
                SortBy.DATE_DESC -> transactions.sortedByDescending { it.date }
                SortBy.DATE_ASC -> transactions.sortedBy { it.date }
                SortBy.AMOUNT_DESC -> transactions.sortedByDescending { it.amount }
                SortBy.AMOUNT_ASC -> transactions.sortedBy { it.amount }
                SortBy.DESCRIPTION_ASC -> transactions.sortedBy { it.description }
                SortBy.DESCRIPTION_DESC -> transactions.sortedByDescending { it.description }
            }

            // Apply pagination
            val startIndex = page * pageSize
            val endIndex = minOf(startIndex + pageSize, sorted.size)
            val paginated = if (startIndex < sorted.size) {
                sorted.subList(startIndex, endIndex)
            } else {
                emptyList()
            }

            SearchResult(
                transactions = paginated,
                totalCount = sorted.size,
                hasMore = endIndex < sorted.size
            )
        }
    }
}