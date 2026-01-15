package com.example.event.handlers

import com.example.event.*
import com.example.port.out.external.EmailServicePort
import com.example.port.out.external.BudgetSummaryItem
import com.example.port.out.persistence.BudgetRepositoryPort
import com.example.port.out.persistence.UserRepositoryPort
import org.slf4j.LoggerFactory
import org.springframework.stereotype.Component
import org.springframework.transaction.annotation.Transactional
import java.time.LocalDateTime

/**
 * Handles budget-related domain events
 */
@Component
class BudgetEventHandler(
    private val emailService: EmailServicePort,
    private val budgetRepository: BudgetRepositoryPort,
    private val userRepository: UserRepositoryPort,
    private val eventPublisher: EventPublisher
) : EventHandler<DomainEvent> {
    
    private val logger = LoggerFactory.getLogger(BudgetEventHandler::class.java)
    
    override fun canHandle(event: DomainEvent): Boolean {
        return event.aggregateType == "Budget"
    }
    
    override fun handle(event: DomainEvent) {
        when (event) {
            is BudgetExceededEvent -> handleBudgetExceeded(event)
            is BudgetThresholdReachedEvent -> handleBudgetThresholdReached(event)
            is BudgetCreatedEvent -> handleBudgetCreated(event)
            is BudgetUpdatedEvent -> handleBudgetUpdated(event)
            is BudgetDeletedEvent -> handleBudgetDeleted(event)
            is BudgetPeriodEndedEvent -> handleBudgetPeriodEnded(event)
            is BudgetRenewalNeededEvent -> handleBudgetRenewalNeeded(event)
            is BudgetOnTrackEvent -> handleBudgetOnTrack(event)
            else -> logger.warn("Unknown budget event type: ${event.eventType}")
        }
    }
    
    @EventListener(eventType = BudgetExceededEvent.EVENT_TYPE, async = true)
    fun handleBudgetExceeded(event: BudgetExceededEvent) {
        logger.info("Handling BudgetExceededEvent: ${event.eventId}")
        
        try {
            // Get user information
            val user = userRepository.findById(event.userId) ?: return
            
            // Send notification email if enabled
            if (user.emailNotifications) {
                emailService.sendBudgetExceededEmail(
                    com.example.port.out.external.BudgetExceededRequest(
                        email = user.email,
                        firstName = user.firstName,
                        budgetName = event.budgetName,
                        budgetId = event.budgetId,
                        spent = event.spentAmount.toString(),
                        budgetAmount = event.budgetAmount.toString(),
                        excessAmount = event.excessAmount.toString()
                    )
                )
            }
            
            logger.info("Successfully handled BudgetExceededEvent: ${event.eventId}")
        } catch (e: Exception) {
            logger.error("Error handling BudgetExceededEvent: ${event.eventId}", e)
        }
    }
    
    @EventListener(eventType = BudgetThresholdReachedEvent.EVENT_TYPE, async = true)
    fun handleBudgetThresholdReached(event: BudgetThresholdReachedEvent) {
        logger.info("Handling BudgetThresholdReachedEvent: ${event.eventId}")
        
        try {
            // Get user information
            val user = userRepository.findById(event.userId) ?: return
            
            // Send alert email if enabled
            if (user.emailNotifications) {
                emailService.sendBudgetAlertEmail(
                    com.example.port.out.external.BudgetAlertRequest(
                        email = user.email,
                        firstName = user.firstName,
                        budgetName = event.budgetName,
                        budgetId = event.budgetId,
                        percentageUsed = event.percentageUsed,
                        spent = event.spentAmount.toString(),
                        budgetAmount = event.budgetAmount.toString(),
                        remaining = event.remainingAmount.toString()
                    )
                )
            }
            
            logger.info("Successfully handled BudgetThresholdReachedEvent: ${event.eventId}")
        } catch (e: Exception) {
            logger.error("Error handling BudgetThresholdReachedEvent: ${event.eventId}", e)
        }
    }
    
    @EventListener(eventType = BudgetCreatedEvent.EVENT_TYPE, async = true)
    @Transactional
    fun handleBudgetCreated(event: BudgetCreatedEvent) {
        logger.info("Handling BudgetCreatedEvent: ${event.eventId}")
        
        try {
            // Check if there are overlapping budgets
            event.categoryId?.let { categoryId ->
                val overlappingBudgets = budgetRepository.findOverlappingBudgets(
                    event.userId,
                    categoryId,
                    event.startDate,
                    event.endDate
                )
                
                if (overlappingBudgets.isNotEmpty()) {
                    logger.warn("Budget ${event.budgetId} overlaps with existing budgets: ${overlappingBudgets.map { it.id }}")
                }
            }
            
            // Set up renewal reminder if budget has a fixed period
            if (event.period != com.example.domain.BudgetPeriod.CUSTOM) {
                scheduleRenewalReminder(event)
            }
            
            logger.info("Successfully handled BudgetCreatedEvent: ${event.eventId}")
        } catch (e: Exception) {
            logger.error("Error handling BudgetCreatedEvent: ${event.eventId}", e)
        }
    }
    
    @EventListener(eventType = BudgetUpdatedEvent.EVENT_TYPE, async = true)
    fun handleBudgetUpdated(event: BudgetUpdatedEvent) {
        logger.info("Handling BudgetUpdatedEvent: ${event.eventId}")
        
        try {
            // If amount was increased significantly, check if user should be notified
            val amountChange = event.newAmount - event.previousAmount
            val percentageChange = (amountChange / event.previousAmount * 100.toBigDecimal()).toDouble()
            
            if (percentageChange > 20) {
                logger.info("Budget ${event.budgetId} amount increased by ${percentageChange}%")
            }
            
            logger.info("Successfully handled BudgetUpdatedEvent: ${event.eventId}")
        } catch (e: Exception) {
            logger.error("Error handling BudgetUpdatedEvent: ${event.eventId}", e)
        }
    }
    
    @EventListener(eventType = BudgetDeletedEvent.EVENT_TYPE, async = true)
    fun handleBudgetDeleted(event: BudgetDeletedEvent) {
        logger.info("Handling BudgetDeletedEvent: ${event.eventId}")
        
        try {
            // Log deletion for audit purposes
            logger.info("Budget ${event.budgetId} deleted. Reason: ${event.deletionReason ?: "Not specified"}")
            
            logger.info("Successfully handled BudgetDeletedEvent: ${event.eventId}")
        } catch (e: Exception) {
            logger.error("Error handling BudgetDeletedEvent: ${event.eventId}", e)
        }
    }
    
    @EventListener(eventType = BudgetPeriodEndedEvent.EVENT_TYPE, async = true)
    @Transactional
    fun handleBudgetPeriodEnded(event: BudgetPeriodEndedEvent) {
        logger.info("Handling BudgetPeriodEndedEvent: ${event.eventId}")
        
        try {
            // Get user and budget
            val user = userRepository.findById(event.userId) ?: return
            val budget = budgetRepository.findById(event.budgetId) ?: return
            
            // Send budget report email
            if (user.emailNotifications) {
                emailService.sendBudgetReportEmail(
                    com.example.port.out.external.BudgetReportRequest(
                        email = user.email,
                        firstName = user.firstName,
                        period = event.period.toString(),
                        budgetsSummary = listOf(
                            BudgetSummaryItem(
                                budgetName = event.budgetName,
                                spent = event.totalSpent.toString(),
                                budgetAmount = event.budgetAmount.toString(),
                                percentageUsed = event.percentageUsed,
                                status = if (event.wasExceeded) "EXCEEDED" else "COMPLETED"
                            )
                        )
                    )
                )
            }
            
            // Handle rollover if enabled
            if (budget.rollover && event.remainingAmount > 0.toBigDecimal()) {
                logger.info("Budget ${event.budgetId} has rollover enabled. Remaining: ${event.remainingAmount}")
                // Trigger budget rollover
                val newBudget = budgetRepository.rolloverBudget(
                    event.budgetId,
                    event.endDate.plusDays(1)
                )
                logger.info("Created new budget ${newBudget.id} with rollover")
            }
            
            logger.info("Successfully handled BudgetPeriodEndedEvent: ${event.eventId}")
        } catch (e: Exception) {
            logger.error("Error handling BudgetPeriodEndedEvent: ${event.eventId}", e)
        }
    }
    
    @EventListener(eventType = BudgetRenewalNeededEvent.EVENT_TYPE, async = true)
    fun handleBudgetRenewalNeeded(event: BudgetRenewalNeededEvent) {
        logger.info("Handling BudgetRenewalNeededEvent: ${event.eventId}")
        
        try {
            // Get user information
            val user = userRepository.findById(event.userId) ?: return
            
            // Send renewal reminder email
            if (user.emailNotifications) {
                emailService.sendBudgetRenewalReminder(
                    com.example.port.out.external.BudgetRenewalRequest(
                        email = user.email,
                        firstName = user.firstName,
                        budgetName = event.budgetName,
                        budgetId = event.budgetId,
                        expiresAt = event.endDate,
                        daysRemaining = event.daysUntilExpiry
                    )
                )
            }
            
            logger.info("Successfully handled BudgetRenewalNeededEvent: ${event.eventId}")
        } catch (e: Exception) {
            logger.error("Error handling BudgetRenewalNeededEvent: ${event.eventId}", e)
        }
    }
    
    @EventListener(eventType = BudgetOnTrackEvent.EVENT_TYPE, async = true)
    fun handleBudgetOnTrack(event: BudgetOnTrackEvent) {
        logger.info("Handling BudgetOnTrackEvent: ${event.eventId}")
        
        try {
            // Optionally send positive feedback to user
            logger.info("Budget ${event.budgetId} is on track at ${event.percentageUsed}% utilization")
            
            logger.info("Successfully handled BudgetOnTrackEvent: ${event.eventId}")
        } catch (e: Exception) {
            logger.error("Error handling BudgetOnTrackEvent: ${event.eventId}", e)
        }
    }
    
    private fun scheduleRenewalReminder(event: BudgetCreatedEvent) {
        // Calculate when to send renewal reminder (7 days before end)
        val reminderDate = event.endDate.minusDays(7)
        
        if (reminderDate.isAfter(LocalDateTime.now())) {
            logger.info("Scheduled renewal reminder for budget ${event.budgetId} on $reminderDate")
            // In a real implementation, this would schedule a job or event
        }
    }
    
    /**
     * Periodic check for budgets needing renewal
     * This would typically be called by a scheduled job
     */
    @Transactional(readOnly = true)
    fun checkBudgetsNeedingRenewal() {
        logger.info("Checking for budgets needing renewal")
        
        try {
            val budgetsNeedingRenewal = budgetRepository.findBudgetsNeedingRenewal(
                userId = 0, // Would need to iterate through users
                withinDays = 7
            )
            
            budgetsNeedingRenewal.forEach { budget ->
                val daysUntilExpiry = java.time.temporal.ChronoUnit.DAYS.between(
                    LocalDateTime.now(),
                    budget.endDate
                ).toInt()
                
                eventPublisher.publish(
                    BudgetRenewalNeededEvent(
                        budgetId = budget.id!!,
                        userId = budget.userId,
                        budgetName = budget.name,
                        categoryId = budget.categoryId,
                        currentAmount = budget.amount,
                        endDate = budget.endDate,
                        daysUntilExpiry = daysUntilExpiry,
                        hasRollover = budget.rollover,
                        rolloverAmount = null
                    )
                )
            }
            
            logger.info("Found ${budgetsNeedingRenewal.size} budgets needing renewal")
        } catch (e: Exception) {
            logger.error("Error checking budgets needing renewal", e)
        }
    }
    
    /**
     * Periodic check for expired budgets
     * This would typically be called by a scheduled job
     */
    @Transactional
    fun processExpiredBudgets() {
        logger.info("Processing expired budgets")
        
        try {
            val expiredBudgets = budgetRepository.findExpiredBudgets(userId = 0)
            
            expiredBudgets.forEach { budget ->
                val utilization = budgetRepository.getBudgetUtilization(budget.id!!)
                
                eventPublisher.publish(
                    BudgetPeriodEndedEvent(
                        budgetId = budget.id!!,
                        userId = budget.userId,
                        budgetName = budget.name,
                        categoryId = budget.categoryId,
                        budgetAmount = budget.amount,
                        totalSpent = utilization.spent,
                        remainingAmount = utilization.remaining,
                        percentageUsed = utilization.percentageUsed,
                        wasExceeded = utilization.spent > budget.amount,
                        period = budget.period,
                        startDate = budget.startDate,
                        endDate = budget.endDate
                    )
                )
                
                // Deactivate the budget
                budget.isActive = false
                budgetRepository.update(budget)
            }
            
            logger.info("Processed ${expiredBudgets.size} expired budgets")
        } catch (e: Exception) {
            logger.error("Error processing expired budgets", e)
        }
    }
}