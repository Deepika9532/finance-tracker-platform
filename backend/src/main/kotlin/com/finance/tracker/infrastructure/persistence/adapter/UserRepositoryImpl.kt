package com.finance.tracker.infrastructure.persistence.adapter

import com.finance.tracker.domain.entities.User
import com.finance.tracker.domain.repository.UserRepository
import com.finance.tracker.infrastructure.persistence.entity.UserEntity
import com.finance.tracker.infrastructure.persistence.repository.UserJpaRepository
import org.springframework.stereotype.Component
import java.time.LocalDateTime
import java.util.UUID
import com.finance.tracker.domain.valueobjects.Email
import com.finance.tracker.domain.valueobjects.Password
import com.finance.tracker.domain.valueobjects.Money
import org.springframework.stereotype.Component
import java.time.LocalDateTime

@Component
class UserRepositoryImpl(
    private val userJpaRepository: UserJpaRepository
) : UserRepository {

    override fun save(user: User): User {
        val entity = user.toEntity()
        val savedEntity = userJpaRepository.save(entity)
        return savedEntity.toDomain()
    }

    override fun findById(id: Long): User? {
        return userJpaRepository.findById(id)
            .map { it.toDomain() }
            .orElse(null)
    }

    override fun findByEmail(email: String): User? {
        return userJpaRepository.findByEmail(email)
            .map { it.toDomain() }
            .orElse(null)
    }

    override fun findActiveUserByEmail(email: String): User? {
        return userJpaRepository.findActiveUserByEmail(email)
            .map { it.toDomain() }
            .orElse(null)
    }

    override fun existsByEmail(email: String): Boolean {
        return userJpaRepository.existsByEmail(email)
    }

    override fun findAll(): List<User> {
        return userJpaRepository.findAll().map { it.toDomain() }
    }

    override fun findByIsActive(isActive: Boolean): List<User> {
        return userJpaRepository.findByIsActive(isActive).map { it.toDomain() }
    }

    override fun findByRole(role: DomainUserRole): List<User> {
        return userJpaRepository.findByRole(role.toEntity()).map { it.toDomain() }
    }

    override fun searchUsers(searchTerm: String): List<User> {
        return userJpaRepository.searchUsers(searchTerm).map { it.toDomain() }
    }

    override fun countByRole(role: DomainUserRole): Long {
        return userJpaRepository.countByRole(role.toEntity())
    }

    override fun deleteById(id: Long) {
        userJpaRepository.deleteById(id)
    }

    override fun delete(user: User) {
        userJpaRepository.delete(user.toEntity())
    }

    // Mapping functions
    private fun UserEntity.toDomain(): User {
        return User(
            id = this.id,
            email = this.email,
            password = this.password,
            firstName = this.firstName,
            lastName = this.lastName,
            phoneNumber = this.phoneNumber,
            isActive = this.isActive,
            role = this.role.toDomain(),
            createdAt = this.createdAt,
            updatedAt = this.updatedAt
        )
    }

    private fun User.toEntity(): UserEntity {
        return UserEntity(
            id = this.id,
            email = this.email,
            password = this.password,
            firstName = this.firstName,
            lastName = this.lastName,
            phoneNumber = this.phoneNumber,
            isActive = this.isActive,
            role = this.role.toEntity(),
            createdAt = this.createdAt,
            updatedAt = this.updatedAt
        )
    }

    private fun EntityUserRole.toDomain(): DomainUserRole {
        return when (this) {
            EntityUserRole.USER -> DomainUserRole.USER
            EntityUserRole.ADMIN -> DomainUserRole.ADMIN
        }
    }

    private fun DomainUserRole.toEntity(): EntityUserRole {
        return when (this) {
            DomainUserRole.USER -> EntityUserRole.USER
            DomainUserRole.ADMIN -> EntityUserRole.ADMIN
        }
    }
}