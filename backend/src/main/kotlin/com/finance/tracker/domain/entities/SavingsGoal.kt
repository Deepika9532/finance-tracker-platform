package com.finance.tracker.domain.entities

import jakarta.persistence.*
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.temporal.ChronoUnit

/**
 * SavingsGoal entity representing a user's savings goal.
 */
@Entity
@Table(
    name = "savings_goals",
    indexes = [
        Index(name = "idx_savings_goal_user", columnList = "user_id"),
        Index(name = "idx_savings_goal_status", columnList = "status"),
        Index(name = "idx_savings_goal_target_date", columnList = "target_date")
    ]
)
data class SavingsGoal(
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    val id: Long = 0,
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    var user: User,
    
    @Column(nullable = false, length = 200)
    var name: String,
    
    @Column(length = 1000)
    var description: String? = null,
    
    @Column(nullable = false)
    var targetAmount: Double,
    
    @Column(nullable = false)
    var currentAmount: Double = 0.0,
    
    @Column(nullable = false, length = 10)
    var currency: String = "USD",
    
    @Column
    var targetDate: LocalDate? = null,
    
    @Column(nullable = false)
    var startDate: LocalDate = LocalDate.now(),
    
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    var status: GoalStatus = GoalStatus.ACTIVE,
    
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    var priority: GoalPriority = GoalPriority.MEDIUM,
    
    // Visual Settings
    @Column(length = 50)
    var icon: String? = null,
    
    @Column(length = 20)
    var color: String? = null,
    
    @Column(length = 500)
    var imageUrl: String? = null,
    
    // Contribution Settings
    @Column
    var monthlyContributionTarget: Double? = null,
    
    @Column
    var autoContributeEnabled: Boolean = false,
    
    @Column
    var autoContributeAmount: Double? = null,
    
    @Enumerated(EnumType.STRING)
    @Column(length = 20)
    var autoContributeFrequency: ContributionFrequency? = null,
    
    // Linked Account
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "linked_account_id")
    var linkedAccount: Account? = null,
    
    // Progress Tracking
    @Column
    var lastContributionDate: LocalDate? = null,
    
    @Column
    var lastContributionAmount: Double? = null,
    
    @Column
    var totalContributions: Long = 0,
    
    @Column
    var averageContribution: Double? = null,
    
    // Milestones
    @ElementCollection
    @CollectionTable(
        name = "goal_milestones",
        joinColumns = [JoinColumn(name = "goal_id")]
    )
    @OrderColumn(name = "milestone_order")
    var milestones: MutableList<Milestone> = mutableListOf(),
    
    // Notifications
    @Column(nullable = false)
    var notificationsEnabled: Boolean = true,
    
    @Column(nullable = false)
    var milestoneAlertsEnabled: Boolean = true,
    
    @Column(nullable = false)
    var reminderEnabled: Boolean = false,
    
    @Enumerated(EnumType.STRING)
    @Column(length = 20)
    var reminderFrequency: ReminderFrequency? = null,
    
    @Column
    var lastReminderSent: LocalDate? = null,
    
    // Completion
    @Column
    var completedAt: LocalDateTime? = null,
    
    @Column(length = 500)
    var completionNotes: String? = null,
    
    // Audit Fields
    @Column(nullable = false, updatable = false)
    val createdAt: LocalDateTime = LocalDateTime.now(),
    
    @Column(nullable = false)
    var updatedAt: LocalDateTime = LocalDateTime.now(),
    
    @Column
    var deletedAt: LocalDateTime? = null
) {
    val remainingAmount: Double
        get() = (targetAmount - currentAmount).coerceAtLeast(0.0)
    
    val progressPercentage: Double
        get() {
            if (targetAmount <= 0) return 0.0
            return ((currentAmount / targetAmount) * 100).coerceIn(0.0, 100.0)
        }
    
    val isCompleted: Boolean
        get() = status == GoalStatus.COMPLETED || currentAmount >= targetAmount
    
    val daysRemaining: Long?
        get() {
            targetDate?.let {
                val today = LocalDate.now()
                return if (it.isAfter(today)) {
                    ChronoUnit.DAYS.between(today, it)
                } else {
                    0
                }
            }
            return null
        }
    
    val isOverdue: Boolean
        get() {
            targetDate?.let {
                return it.isBefore(LocalDate.now()) && !isCompleted
            }
            return false
        }
    
    val requiredDailyContribution: Double?
        get() {
            daysRemaining?.let { days ->
                if (days > 0 && remainingAmount > 0) {
                    return remainingAmount / days
                }
            }
            return null
        }
    
    val requiredMonthlyContribution: Double?
        get() {
            targetDate?.let {
                val today = LocalDate.now()
                val monthsRemaining = ChronoUnit.MONTHS.between(today, it)
                if (monthsRemaining > 0 && remainingAmount > 0) {
                    return remainingAmount / monthsRemaining
                }
            }
            return null
        }
    
    fun addContribution(amount: Double) {
        require(amount > 0) { "Contribution amount must be positive" }
        
        currentAmount += amount
        lastContributionDate = LocalDate.now()
        lastContributionAmount = amount
        totalContributions++
        
        // Update average
        averageContribution = currentAmount / totalContributions
        
        // Check for completion
        if (currentAmount >= targetAmount && status != GoalStatus.COMPLETED) {
            complete()
        }
        
        // Check milestones
        checkMilestones()
    }
    
    fun removeContribution(amount: Double) {
        require(amount > 0) { "Contribution amount must be positive" }
        
        currentAmount = (currentAmount - amount).coerceAtLeast(0.0)
        if (totalContributions > 0) {
            totalContributions--
        }
        
        // Recalculate average
        if (totalContributions > 0) {
            averageContribution = currentAmount / totalContributions
        } else {
            averageContribution = null
        }
        
        // If was completed, revert to active
        if (status == GoalStatus.COMPLETED && currentAmount < targetAmount) {
            status = GoalStatus.ACTIVE
            completedAt = null
        }
    }
    
    fun complete(notes: String? = null) {
        status = GoalStatus.COMPLETED
        completedAt = LocalDateTime.now()
        completionNotes = notes
    }
    
    fun pause() {
        if (status == GoalStatus.ACTIVE) {
            status = GoalStatus.PAUSED
        }
    }
    
    fun resume() {
        if (status == GoalStatus.PAUSED) {
            status = GoalStatus.ACTIVE
        }
    }
    
    fun cancel() {
        status = GoalStatus.CANCELLED
    }
    
    fun addMilestone(percentage: Double, description: String) {
        require(percentage in 0.0..100.0) { "Percentage must be between 0 and 100" }
        milestones.add(Milestone(percentage, description))
        milestones.sortBy { it.percentage }
    }
    
    private fun checkMilestones() {
        val currentProgress = progressPercentage
        milestones.forEach { milestone ->
            if (!milestone.achieved && currentProgress >= milestone.percentage) {
                milestone.achieved = true
                milestone.achievedAt = LocalDateTime.now()
            }
        }
    }
    
    fun getHealthStatus(): GoalHealth {
        return when {
            isCompleted -> GoalHealth.COMPLETED
            isOverdue -> GoalHealth.OVERDUE
            status == GoalStatus.PAUSED -> GoalHealth.PAUSED
            status == GoalStatus.CANCELLED -> GoalHealth.CANCELLED
            progressPercentage >= 75 -> GoalHealth.ON_TRACK
            progressPercentage >= 50 -> GoalHealth.MODERATE
            progressPercentage >= 25 -> GoalHealth.BEHIND
            else -> GoalHealth.CRITICAL
        }
    }
    
    fun getFormattedProgress(): String {
        return String.format("%.2f / %.2f %s (%.1f%%)", 
            currentAmount, targetAmount, currency, progressPercentage)
    }
    
    fun estimatedCompletionDate(): LocalDate? {
        averageContribution?.let { avg ->
            if (avg > 0 && remainingAmount > 0) {
                val contributionsNeeded = (remainingAmount / avg).toInt()
                return LocalDate.now().plusMonths(contributionsNeeded.toLong())
            }
        }
        return null
    }
    
    fun softDelete() {
        deletedAt = LocalDateTime.now()
        status = GoalStatus.CANCELLED
    }
    
    fun restore() {
        deletedAt = null
        if (status == GoalStatus.CANCELLED) {
            status = GoalStatus.ACTIVE
        }
    }
    
    fun isDeleted(): Boolean {
        return deletedAt != null
    }
    
    @PreUpdate
    fun onUpdate() {
        updatedAt = LocalDateTime.now()
    }
    
    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (other !is SavingsGoal) return false
        return id == other.id
    }
    
    override fun hashCode(): Int {
        return id.hashCode()
    }
    
    override fun toString(): String {
        return "SavingsGoal(id=$id, name='$name', target=$targetAmount, " +
               "current=$currentAmount, progress=${"%.1f".format(progressPercentage)}%, status=$status)"
    }
}

/**
 * Embeddable class representing a goal milestone.
 */
@Embeddable
data class Milestone(
    @Column(nullable = false)
    val percentage: Double,
    
    @Column(nullable = false, length = 200)
    val description: String,
    
    @Column(nullable = false)
    var achieved: Boolean = false,
    
    @Column
    var achievedAt: LocalDateTime? = null
)

/**
 * Enum representing goal status.
 */
enum class GoalStatus {
    ACTIVE,
    PAUSED,
    COMPLETED,
    CANCELLED
}

/**
 * Enum representing goal priority.
 */
enum class GoalPriority {
    LOW,
    MEDIUM,
    HIGH,
    URGENT
}

/**
 * Enum representing contribution frequency.
 */
enum class ContributionFrequency {
    WEEKLY,
    BI_WEEKLY,
    MONTHLY,
    QUARTERLY
}

/**
 * Enum representing reminder frequency.
 */
enum class ReminderFrequency {
    DAILY,
    WEEKLY,
    MONTHLY
}

/**
 * Enum representing goal health status.
 */
enum class GoalHealth {
    ON_TRACK,
    MODERATE,
    BEHIND,
    CRITICAL,
    OVERDUE,
    COMPLETED,
    PAUSED,
    CANCELLED
}