package org.ensodai.avalonmediacard.contract.auth

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import org.ensodai.avalonmediacard.contract.common.UserId
import org.ensodai.avalonmediacard.contract.model.UserRole

@Serializable
class InitialAdminSetupRequest(
    val username: String,
    val password: String
) {
    override fun equals(other: Any?): Boolean =
        other is InitialAdminSetupRequest &&
            username == other.username &&
            password == other.password

    override fun hashCode(): Int = 31 * username.hashCode() + password.hashCode()

    override fun toString(): String = "InitialAdminSetupRequest(username=$username)"
}

@Serializable
enum class InitialAdminRejectionReason {
    @SerialName("already_initialized")
    ALREADY_INITIALIZED,

    @SerialName("username_too_short")
    USERNAME_TOO_SHORT,

    @SerialName("password_too_short")
    PASSWORD_TOO_SHORT,

    @SerialName("username_taken")
    USERNAME_TAKEN
}

@Serializable
sealed interface InitialAdminSetupOutcome {
    @Serializable
    @SerialName("created")
    class Created(
        val token: String,
        val userId: UserId,
        val username: String,
        val role: UserRole
    ) : InitialAdminSetupOutcome {
        override fun equals(other: Any?): Boolean =
            other is Created &&
                token == other.token &&
                userId == other.userId &&
                username == other.username &&
                role == other.role

        override fun hashCode(): Int {
            var result = token.hashCode()
            result = 31 * result + userId.hashCode()
            result = 31 * result + username.hashCode()
            result = 31 * result + role.hashCode()
            return result
        }

        override fun toString(): String = "Created(userId=$userId, username=$username, role=$role)"
    }

    @Serializable
    @SerialName("rejected")
    class Rejected(
        val reason: InitialAdminRejectionReason
    ) : InitialAdminSetupOutcome {
        override fun equals(other: Any?): Boolean =
            other is Rejected && reason == other.reason

        override fun hashCode(): Int = reason.hashCode()

        override fun toString(): String = "Rejected(reason=$reason)"
    }
}
