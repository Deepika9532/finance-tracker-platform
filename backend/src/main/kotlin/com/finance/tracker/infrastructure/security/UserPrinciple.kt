package com.finance.tracker.infrastructure.security

import com.finance.tracker.domain.user.User
import org.springframework.security.core.GrantedAuthority
import org.springframework.security.core.authority.SimpleGrantedAuthority
import org.springframework.security.core.userdetails.UserDetails

data class UserPrincipal(
    val id: Long,
    private val email: String,
    private val password: String,
    private val authorities: Collection<GrantedAuthority>,
    private val enabled: Boolean
) : UserDetails {

    override fun getAuthorities() = authorities
    override fun getPassword() = password
    override fun getUsername() = email

    override fun isAccountNonExpired() = true
    override fun isAccountNonLocked() = true
    override fun isCredentialsNonExpired() = true
    override fun isEnabled() = enabled

    companion object {
        fun from(user: User): UserPrincipal {
            val authorities = user.roles.map {
                SimpleGrantedAuthority(it.name)
            }

            return UserPrincipal(
                id = user.id,
                email = user.email,
                password = user.password,
                authorities = authorities,
                enabled = user.isActive
            )
        }
    }
}