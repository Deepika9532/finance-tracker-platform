package com.example.event

import java.time.LocalDateTime
import java.util.UUID

/**
 * Base interface for all domain events
 * Domain events represent something that has happened in the domain
 */
interface DomainEvent {
    val eventId: String
    val occurredAt: LocalDateTime
    val aggregateId: Long
    val aggregateType: String
    val eventType: String
    val userId: Long
    val metadata: Map<String, Any>
}

/**
 * Abstract base class for domain events
 * Provides default implementations for common event properties
 */
abstract class BaseDomainEvent(
    override val eventId: String = UUID.randomUUID().toString(),
    override val occurredAt: LocalDateTime = LocalDateTime.now(),
    override val aggregateId: Long,
    override val aggregateType: String,
    override val eventType: String,
    override val userId: Long,
    override val metadata: Map<String, Any> = emptyMap()
) : DomainEvent {
    
    override fun toString(): String {
        return "${this::class.simpleName}(eventId=$eventId, aggregateId=$aggregateId, userId=$userId, occurredAt=$occurredAt)"
    }
    
    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (other !is DomainEvent) return false
        return eventId == other.eventId
    }
    
    override fun hashCode(): Int {
        return eventId.hashCode()
    }
}

/**
 * Event publisher interface
 * Used to publish domain events to the event bus
 */
interface EventPublisher {
    fun publish(event: DomainEvent)
    fun publishAll(events: List<DomainEvent>)
}

/**
 * Event handler interface
 * Implementations handle specific types of domain events
 */
interface EventHandler<T : DomainEvent> {
    fun handle(event: T)
    fun canHandle(event: DomainEvent): Boolean
}

/**
 * Event listener annotation
 * Used to mark methods that should listen to specific event types
 */
@Target(AnnotationTarget.FUNCTION)
@Retention(AnnotationRetention.RUNTIME)
annotation class EventListener(
    val eventType: String,
    val async: Boolean = true,
    val priority: Int = 0
)

/**
 * Event store interface
 * Used to persist domain events for event sourcing
 */
interface EventStore {
    fun save(event: DomainEvent)
    fun saveAll(events: List<DomainEvent>)
    fun findByAggregateId(aggregateId: Long, aggregateType: String): List<DomainEvent>
    fun findByUserId(userId: Long): List<DomainEvent>
    fun findByEventType(eventType: String): List<DomainEvent>
    fun findByTimeRange(startTime: LocalDateTime, endTime: LocalDateTime): List<DomainEvent>
}

/**
 * Event metadata builder
 * Helper class to build event metadata
 */
class EventMetadataBuilder {
    private val metadata = mutableMapOf<String, Any>()
    
    fun add(key: String, value: Any): EventMetadataBuilder {
        metadata[key] = value
        return this
    }
    
    fun addAll(data: Map<String, Any>): EventMetadataBuilder {
        metadata.putAll(data)
        return this
    }
    
    fun build(): Map<String, Any> = metadata.toMap()
    
    companion object {
        fun builder() = EventMetadataBuilder()
    }
}