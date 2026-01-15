package com.finance.tracker.event.handlers

import com.finance.tracker.event.*
import com.finance.tracker.port.out.external.EmailServicePort
import com.finance.tracker.port.out.external.MlPredictionPort
import com.finance.tracker.port.out.persistence.BudgetRepositoryPort
import com.finance.tracker.port.out.persistence.CategoryRepositoryPort
import com.finance.tracker.port.out.persistence.UserRepositoryPort
import org.slf4j.LoggerFactory
import org.springframework.stereotype.Component
import java.time.LocalDate

@Component
class TransactionEventHandler(
    private val emailService: EmailServicePort,
    private val budgetRepository: BudgetRepositoryPort,
    private val userRepository: UserRepositoryPort,
    private val categoryRepository: CategoryRepositoryPort,
    private val mlPrediction: MlPredictionPort
) : EventHandler<DomainEvent> {
    
    private val logger = LoggerFactory.getLogger(TransactionEventHandler::class.java)
    
    override fun canHandle(eventType: String): Boolean {
        return eventType.startsWith("Transaction")
    }
    
    override fun handle(event: DomainEvent) {
        when (event) {
            is TransactionCreatedEvent -> handleTransactionCreated(event)
            is TransactionUpdatedEvent -> handleTransactionUpdated(event)
            is TransactionDeletedEvent -> handleTransactionDeleted(event)
            is RecurringTransactionProcessedEvent -> handleRecurringTransactionProcessed(event)
            is LargeTransactionDetectedEvent -> handleLargeTransactionDetected(event)
            else -> logger.warn("Unhandled transaction event type: ${event.eventType}")
        }
    }
    
    override fun getHandledEventTypes(): List<String> {
        return listOf(
            "TransactionCreated",
            "TransactionUpdated",
            "TransactionDeleted",
            "RecurringTransactionProcessed",
            "LargeTransactionDetected"
        )
    }
    
    private fun handleTransactionCreated(event: TransactionCreatedEvent) {
        logger.info("Handling TransactionCreated event: ${event.transactionId}")
        
        try {
            // 1. Update budget spending
            updateBudgetSpending(event.userId, event.categoryId, event.amount, event.date)
            
            // 2. Check for budget warnings/exceedances
            checkBudgetStatus(event.userId, event.categoryId, event.date.monthValue, event.date.year)
            
            // 3. Send notification for large transactions
            if (isLargeTransaction(event.userId, event.categoryId, event.amount)) {
                sendLargeTransactionNotification(event)
            }
            
            // 4. Update ML predictions with new data
            updateMlPredictions(event.userId, event.categoryId, event.amount, event.date)
            
            // 5. Send email notification if enabled
            val user = userRepository.findById(event.userId).orElse(null)
            user?.let {
                if (it.notificationsEnabled && it.emailNotifications) {
                    emailService.sendTransactionAlert(
                        to = it.email,
                        transactionDetails = mapOf(
                            "amount" to event.amount,
                            "description" to event.description,
                            "category" to event.categoryName,
                            "type" to event.transactionType,
                            "date" to event.date.toString()
                        )
                    )
                }
            }
            
            logger.debug("Successfully processed TransactionCreated event: ${event.transactionId}")
        } catch (e: Exception) {
            logger.error("Error handling TransactionCreated event: ${event.transactionId}", e)
            // In production, you might want to retry or send to dead letter queue
        }
    }
    
    private fun handleTransactionUpdated(event: TransactionUpdatedEvent) {
        logger.info("Handling TransactionUpdated event: ${event.transactionId}")
        
        try {
            // If category changed, update both old and new category budgets
            if (event.oldCategoryId != null && event.newCategoryId != null && 
                event.oldCategoryId != event.newCategoryId) {
                // Adjust old category budget (remove amount)
                updateBudgetSpending(
                    event.userId, 
                    event.oldCategoryId, 
                    -event.oldAmount ?: 0.0, 
                    LocalDate.now()
                )
                
                // Adjust new category budget (add amount)
                updateBudgetSpending(
                    event.userId, 
                    event.newCategoryId, 
                    event.newAmount ?: 0.0, 
                    LocalDate.now()
                )
                
                // Check both budgets
                checkBudgetStatus(event.userId, event.oldCategoryId, LocalDate.now().monthValue, LocalDate.now().year)
                checkBudgetStatus(event.userId, event.newCategoryId, LocalDate.now().monthValue, LocalDate.now().year)
            } else if (event.oldAmount != null && event.newAmount != null && 
                      event.oldAmount != event.newAmount) {
                // Amount changed, update budget
                val categoryId = event.oldCategoryId ?: event.newCategoryId
                categoryId?.let {
                    val difference = event.newAmount - event.oldAmount
                    updateBudgetSpending(event.userId, it, difference, LocalDate.now())
                    checkBudgetStatus(event.userId, it, LocalDate.now().monthValue, LocalDate.now().year)
                }
            }
            
            logger.debug("Successfully processed TransactionUpdated event: ${event.transactionId}")
        } catch (e: Exception) {
            logger.error("Error handling TransactionUpdated event: ${event.transactionId}", e)
        }
    }
    
    private fun handleTransactionDeleted(event: TransactionDeletedEvent) {
        logger.info("Handling TransactionDeleted event: ${event.transactionId}")
        
        try {
            // Remove from budget spending
            // Note: Need to know categoryId - would need to store in event or fetch from DB
            // For simplicity, we'll log and skip in this example
            
            logger.debug("Transaction ${event.transactionId} deleted, category adjustment needed")
            
        } catch (e: Exception) {
            logger.error("Error handling TransactionDeleted event: ${event.transactionId}", e)
        }
    }
    
    private fun handleRecurringTransactionProcessed(event: RecurringTransactionProcessedEvent) {
        logger.info("Handling RecurringTransactionProcessed event: ${event.newTransactionId}")
        
        try {
            // Similar to TransactionCreated but with recurring context
            // Could add specific logic for recurring transactions
            
            logger.debug("Recurring transaction processed: ${event.newTransactionId}")
            
        } catch (e: Exception) {
            logger.error("Error handling RecurringTransactionProcessed event: ${event.newTransactionId}", e)
        }
    }
    
    private fun handleLargeTransactionDetected(event: LargeTransactionDetectedEvent) {
        logger.info("Handling LargeTransactionDetected event: ${event.transactionId}")
        
        try {
            val user = userRepository.findById(event.userId).orElse(null)
            val category = categoryRepository.findById(event.categoryId).orElse(null)
            
            user?.let {
                if (it.notificationsEnabled) {
                    emailService.sendTransactionAlert(
                        to = it.email,
                        transactionDetails = mapOf(
                            "amount" to event.amount,
                            "category" to event.categoryName,
                            "averageAmount" to event.averageAmount,
                            "deviation" to event.deviation,
                            "threshold" to event.threshold,
                            "alertType" to "LARGE_TRANSACTION"
                        )
                    )
                }
            }
            
            logger.warn("Large transaction detected: ${event.transactionId}, " +
                       "amount=${event.amount}, category=${event.categoryName}, " +
                       "deviation=${event.deviation}")
            
        } catch (e: Exception) {
            logger.error("Error handling LargeTransactionDetected event: ${event.transactionId}", e)
        }
    }
    
    private fun updateBudgetSpending(userId: Long, categoryId: Long, amount: Double, date: LocalDate) {
        val budget = budgetRepository.findByUserIdAndCategoryIdAndMonthAndYear(
            userId, categoryId, date.monthValue, date.year
        ).orElse(null)
        
        budget?.let {
            val currentSpent = it.spentAmount ?: 0.0
            it.spentAmount = currentSpent + amount
            budgetRepository.save(it)
            logger.debug("Updated budget spending for category $categoryId: $currentSpent -> ${it.spentAmount}")
        }
    }
    
    private fun checkBudgetStatus(userId: Long, categoryId: Long, month: Int, year: Int) {
        val budget = budgetRepository.findByUserIdAndCategoryIdAndMonthAndYear(
            userId, categoryId, month, year
        ).orElse(null)
        
        budget?.let {
            val spent = it.spentAmount ?: 0.0
            val percentage = if (it.amount.value > 0) (spent / it.amount.value) * 100 else 0.0
            
            // Check for exceedance
            if (percentage >= 100) {
                // In real implementation, publish BudgetExceededEvent
                logger.warn("Budget exceeded for category ${it.category.name}: $percentage%")
            } else if (percentage >= 90) {
                logger.warn("Budget warning for category ${it.category.name}: $percentage%")
            }
        }
    }
    
    private fun isLargeTransaction(userId: Long, categoryId: Long, amount: Double): Boolean {
        // Simple implementation - check against category average
        // In production, use ML service
        val category = categoryRepository.findById(categoryId).orElse(null)
        return category != null && amount > 1000.0 // Simple threshold
    }
    
    private fun sendLargeTransactionNotification(event: TransactionCreatedEvent) {
        val user = userRepository.findById(event.userId).orElse(null)
        user?.let {
            if (it.notificationsEnabled) {
                // In production, use proper notification service
                logger.info("Large transaction alert for user ${it.email}: ${event.amount} for ${event.description}")
            }
        }
    }
    
    private fun updateMlPredictions(userId: Long, categoryId: Long, amount: Double, date: LocalDate) {
        // Update ML model with new transaction data
        // This would typically be done asynchronously
        logger.debug("Updating ML predictions with new transaction data")
    }
}