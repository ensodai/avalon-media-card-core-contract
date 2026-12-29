package org.ensodai.avalonmediacard.contract.admin

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
enum class TmdbConnectionFailureReason {
    @SerialName("empty_token")
    EMPTY_TOKEN,

    @SerialName("looks_like_v3_api_key")
    LOOKS_LIKE_V3_API_KEY,

    @SerialName("unauthorized")
    UNAUTHORIZED,

    @SerialName("network_unreachable")
    NETWORK_UNREACHABLE,

    @SerialName("unexpected_error")
    UNEXPECTED_ERROR
}

@Serializable
sealed interface TmdbConnectionOutcome {
    @Serializable
    @SerialName("connected")
    data object Connected : TmdbConnectionOutcome

    @Serializable
    @SerialName("failed")
    class Failed(
        val reason: TmdbConnectionFailureReason
    ) : TmdbConnectionOutcome {
        override fun equals(other: Any?): Boolean =
            other is Failed && reason == other.reason

        override fun hashCode(): Int = reason.hashCode()

        override fun toString(): String = "Failed(reason=$reason)"
    }
}
