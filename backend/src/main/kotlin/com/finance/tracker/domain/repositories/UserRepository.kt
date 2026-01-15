package com.finance.tracker.domain.repositories

import com.finance.tracker.domain.entities.User
import java.util.*
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.stereotype.Repository

@Repository
interface UserRepository : JpaRepository<User, UUID> {
    fun findByEmail(email: String): Optional<User>
    fun findByUsername(username: String): Optional<User>
    fun findByEmailIgnoreCase(email: String): Optional<User>
}