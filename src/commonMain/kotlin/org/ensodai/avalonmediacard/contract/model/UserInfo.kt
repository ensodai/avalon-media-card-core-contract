package org.ensodai.avalonmediacard.contract.model

import kotlinx.serialization.Serializable
import org.ensodai.avalonmediacard.contract.common.UserId

@Serializable
data class UserInfo(
    val id: UserId,
    val username: String,
    val role: UserRole,
    val status: UserStatus = UserStatus.ACTIVE
)
