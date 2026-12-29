package org.ensodai.avalonmediacard.contract.auth

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
enum class CatalogSetupState {
    @SerialName("configured")
    CONFIGURED,

    @SerialName("missing_tmdb_token")
    MISSING_TMDB_TOKEN
}

@Serializable
sealed interface ServerSetupStatus {
    @Serializable
    @SerialName("needs_initial_admin")
    data object NeedsInitialAdmin : ServerSetupStatus

    @Serializable
    @SerialName("ready")
    class Ready(
        val catalogState: CatalogSetupState
    ) : ServerSetupStatus {
        override fun equals(other: Any?): Boolean =
            other is Ready && catalogState == other.catalogState

        override fun hashCode(): Int = catalogState.hashCode()

        override fun toString(): String = "Ready(catalogState=$catalogState)"
    }
}
