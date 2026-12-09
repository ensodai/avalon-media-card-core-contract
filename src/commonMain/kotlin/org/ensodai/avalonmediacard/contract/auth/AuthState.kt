package org.ensodai.avalonmediacard.contract.auth

import kotlinx.serialization.Serializable
import org.ensodai.avalonmediacard.contract.common.UserId
import org.ensodai.avalonmediacard.contract.model.UserRole

@Serializable
sealed class AuthState {
    @Serializable
    data object Guest : AuthState()

    @Serializable
    data class Authorized(
        val userId: UserId,
        val username: String,
        val role: UserRole
    ) : AuthState()
}
