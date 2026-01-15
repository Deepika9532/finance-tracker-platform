package com.example.financeapp.infrastructure.config

import org.mapstruct.InjectionStrategy
import org.mapstruct.MapperConfig
import org.mapstruct.ReportingPolicy
import org.springframework.context.annotation.Configuration

/**
 * MapStruct Configuration
 * Configures MapStruct mapper settings for entity-DTO conversions
 */
@Configuration
@MapperConfig(
    componentModel = "spring",
    injectionStrategy = InjectionStrategy.CONSTRUCTOR,
    unmappedTargetPolicy = ReportingPolicy.IGNORE,
    unmappedSourcePolicy = ReportingPolicy.IGNORE
)
interface MapStructConfig

/**
 * Base Mapper Interface
 * Common interface for all mappers to ensure consistent configuration
 */
interface BaseMapper<E, D> {
    fun toDto(entity: E): D
    fun toEntity(dto: D): E
    fun toDtoList(entities: List<E>): List<D>
    fun toEntityList(dtos: List<D>): List<E>
}

/**
 * Example Mapper Implementation
 * This demonstrates how to use MapStruct with the configuration
 */
/*
@Mapper(config = MapStructConfig::class)
interface UserMapper : BaseMapper<User, UserDto> {
    
    @Mapping(source = "id", target = "id")
    @Mapping(source = "email", target = "email")
    @Mapping(source = "firstName", target = "firstName")
    @Mapping(source = "lastName", target = "lastName")
    @Mapping(source = "createdAt", target = "createdAt")
    override fun toDto(entity: User): UserDto
    
    @Mapping(target = "password", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    override fun toEntity(dto: UserDto): User
}

@Mapper(config = MapStructConfig::class)
interface TransactionMapper : BaseMapper<Transaction, TransactionDto> {
    
    @Mapping(source = "id", target = "id")
    @Mapping(source = "amount", target = "amount")
    @Mapping(source = "description", target = "description")
    @Mapping(source = "date", target = "date")
    @Mapping(source = "type", target = "type")
    @Mapping(source = "category.id", target = "categoryId")
    @Mapping(source = "category.name", target = "categoryName")
    override fun toDto(entity: Transaction): TransactionDto
    
    @Mapping(target = "user", ignore = true)
    @Mapping(target = "category", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    override fun toEntity(dto: TransactionDto): Transaction
}

@Mapper(config = MapStructConfig::class)
interface CategoryMapper : BaseMapper<Category, CategoryDto> {
    
    @Mapping(source = "id", target = "id")
    @Mapping(source = "name", target = "name")
    @Mapping(source = "icon", target = "icon")
    @Mapping(source = "color", target = "color")
    @Mapping(source = "type", target = "type")
    override fun toDto(entity: Category): CategoryDto
    
    @Mapping(target = "user", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    override fun toEntity(dto: CategoryDto): Category
}

@Mapper(config = MapStructConfig::class)
interface BudgetMapper : BaseMapper<Budget, BudgetDto> {
    
    @Mapping(source = "id", target = "id")
    @Mapping(source = "amount", target = "amount")
    @Mapping(source = "startDate", target = "startDate")
    @Mapping(source = "endDate", target = "endDate")
    @Mapping(source = "category.id", target = "categoryId")
    @Mapping(source = "category.name", target = "categoryName")
    override fun toDto(entity: Budget): BudgetDto
    
    @Mapping(target = "user", ignore = true)
    @Mapping(target = "category", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    override fun toEntity(dto: BudgetDto): Budget
}
*/

/**
 * Custom Mapping Utilities
 * Helper methods for complex mappings
 */
object MapperUtils {
    
    /**
     * Convert LocalDateTime to timestamp
     */
    fun toTimestamp(dateTime: java.time.LocalDateTime?): Long? {
        return dateTime?.atZone(java.time.ZoneId.systemDefault())?.toInstant()?.toEpochMilli()
    }
    
    /**
     * Convert timestamp to LocalDateTime
     */
    fun toLocalDateTime(timestamp: Long?): java.time.LocalDateTime? {
        return timestamp?.let {
            java.time.LocalDateTime.ofInstant(
                java.time.Instant.ofEpochMilli(it),
                java.time.ZoneId.systemDefault()
            )
        }
    }
    
    /**
     * Format BigDecimal to string with 2 decimal places
     */
    fun formatAmount(amount: java.math.BigDecimal?): String? {
        return amount?.setScale(2, java.math.RoundingMode.HALF_UP)?.toString()
    }
    
    /**
     * Parse string to BigDecimal
     */
    fun parseAmount(amount: String?): java.math.BigDecimal? {
        return amount?.let { java.math.BigDecimal(it) }
    }
}