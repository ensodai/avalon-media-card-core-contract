package org.ensodai.avalonmediacard.contract.model

import kotlinx.serialization.Serializable

@Serializable
enum class AiProviderType {
    GEMINI,
    OPENROUTER,
    VERTEX_AI
}

@Serializable
enum class AiTargetMediaType {
    MOVIE,
    TV,
    MIXED
}

@Serializable
enum class AiRecommendationSessionStatus {
    RUNNING,
    COMPLETED,
    FAILED,
    CANCELLED
}

@Serializable
enum class AiRecommendationSlotCategory {
    EXACT_NERVE_HIT,
    HIDDEN_GEM_CLASSIC,
    LATERAL_GENRE_SHIFT,
    CLEVER_INVERSION
}

@Serializable
data class AiModelRoutingDto(
    val fastModel: String,
    val balancedModel: String,
    val deepModel: String,
    val criticModel: String
)

@Serializable
data class AiSettingsStateDto(
    val effectiveProvider: AiProviderType?,
    val hasEffectiveKey: Boolean,
    val isUsingAdminSharedKey: Boolean,
    val isAdmin: Boolean,
    val personalProvider: AiProviderType,
    val hasPersonalKey: Boolean,
    val personalVertexLocation: String,
    val personalModels: AiModelRoutingDto,
    val adminProvider: AiProviderType,
    val hasAdminKey: Boolean,
    val adminShareWithUsers: Boolean,
    val adminVertexLocation: String,
    val adminModels: AiModelRoutingDto
)

@Serializable
data class UpdatePersonalAiSettingsRequest(
    val provider: AiProviderType,
    val apiKey: String?,
    val vertexLocation: String,
    val models: AiModelRoutingDto
)

@Serializable
data class UpdateAdminAiSettingsRequest(
    val provider: AiProviderType,
    val apiKey: String?,
    val shareWithUsers: Boolean,
    val vertexLocation: String,
    val models: AiModelRoutingDto
)

@Serializable
data class TestAiConnectionRequest(
    val provider: AiProviderType,
    val apiKey: String?,
    val vertexLocation: String,
    val fastModel: String,
    val isAdminScope: Boolean
)

@Serializable
sealed interface AiConnectionTestResultDto {
    @Serializable
    data class Connected(val model: String) : AiConnectionTestResultDto

    @Serializable
    data object MissingCredentials : AiConnectionTestResultDto

    @Serializable
    data class EmptyResponse(val model: String, val finishReason: String) : AiConnectionTestResultDto

    @Serializable
    data class Failed(val errorCode: String, val detail: String) : AiConnectionTestResultDto
}

@Serializable
enum class AiInputSourceKind {
    RECENT_WATCHED,
    HIGH_RATED,
    PLANNED,
    CUSTOM_LIST
}

@Serializable
data class AiInputSourceDto(
    val id: String,
    val title: String,
    val kind: AiInputSourceKind,
    val itemCount: Int,
    val previewPosterPaths: List<String>
)

@Serializable
data class AiRecommendationInputItemDto(
    val mediaId: String,
    val mediaType: EntityType,
    val title: String,
    val posterPath: String?,
    val releaseYear: Int?
)

@Serializable
data class StartAiRecommendationRequest(
    val title: String,
    val targetMediaType: AiTargetMediaType,
    val inputItems: List<AiRecommendationInputItemDto>,
    val userNote: String?,
    val includeRemakeOriginals: Boolean
)

@Serializable
data class AiRecommendationCardDto(
    val tmdbId: Int,
    val mediaType: EntityType,
    val title: String,
    val originalTitle: String,
    val releaseYear: Int,
    val posterPath: String?,
    val backdropPath: String?,
    val voteAverage: Double,
    val voteCount: Int,
    val slotCategory: AiRecommendationSlotCategory,
    val hookBadge: String,
    val whyItFits: String,
    val freshTwist: String,
    val anchorInputTitles: List<String>
)

@Serializable
data class AiRecommendationSessionDto(
    val id: String,
    val title: String,
    val targetMediaType: AiTargetMediaType,
    val userNote: String?,
    val inputItems: List<AiRecommendationInputItemDto>,
    val redThreadSummary: String?,
    val cards: List<AiRecommendationCardDto>,
    val status: AiRecommendationSessionStatus,
    val errorMessage: String?,
    val isCollapsed: Boolean,
    val createdAtEpochMs: Long
)

@Serializable
enum class AiRecommendationWave(val stepIndex: Int) {
    TMDB_HYDRATION(0),
    NARRATIVE_DNA(1),
    RED_THREAD(2),
    SEARCH_STRATEGY(3),
    RESEARCHERS(4),
    TMDB_GROUNDING(5),
    CRITIC_PORTFOLIO(6),
    CARD_WRITING(7)
}

@Serializable
sealed interface AiRecommendationFailure {
    @Serializable
    sealed interface RequestError : AiRecommendationFailure {
        @Serializable
        data object Unauthorized : RequestError

        @Serializable
        data object KeyNotConfigured : RequestError

        @Serializable
        data object EmptyInput : RequestError

        @Serializable
        data object TmdbHydrationFailed : RequestError
    }

    @Serializable
    sealed interface StageError : AiRecommendationFailure {
        @Serializable
        data object DecompositionEmpty : StageError

        @Serializable
        data object ProfileEmpty : StageError

        @Serializable
        data object StrategyEmpty : StageError

        @Serializable
        data object ResearchersFailed : StageError

        @Serializable
        data object NoGroundedCandidates : StageError

        @Serializable
        data object CriticRejectedAll : StageError

        @Serializable
        data object CardGenerationEmpty : StageError
    }

    @Serializable
    sealed interface RuntimeError : AiRecommendationFailure {
        @Serializable
        data class InvalidModelJson(val stageName: String) : RuntimeError

        @Serializable
        data class OutputTruncated(val stageName: String, val detail: String) : RuntimeError

        @Serializable
        data class ProviderError(val errorCode: String, val stageName: String, val detail: String) : RuntimeError

        @Serializable
        data class UnexpectedPipelineError(val detail: String) : RuntimeError
    }
}

@Serializable
data class AiCandidatePreviewDto(
    val tmdbId: Int,
    val mediaType: EntityType,
    val title: String,
    val releaseYear: Int,
    val posterPath: String?
)

@Serializable
data class AiCandidateVerdictDto(
    val tmdbId: Int,
    val passed: Boolean,
    val reason: String
)

@Serializable
sealed interface AiRecommendationProgressEvent {
    val sessionId: String

    @Serializable
    data class WaveStarted(
        override val sessionId: String,
        val wave: AiRecommendationWave
    ) : AiRecommendationProgressEvent

    @Serializable
    data class RedThreadDiscovered(
        override val sessionId: String,
        val summary: String
    ) : AiRecommendationProgressEvent

    @Serializable
    data class TmdbGroundingStats(
        override val sessionId: String,
        val totalCandidates: Int,
        val verifiedCount: Int,
        val filteredOutCount: Int
    ) : AiRecommendationProgressEvent

    @Serializable
    data class CriticSummary(
        override val sessionId: String,
        val rejectedCount: Int,
        val passedCount: Int
    ) : AiRecommendationProgressEvent

    @Serializable
    data class CandidatePoolDiscovered(
        override val sessionId: String,
        val candidates: List<AiCandidatePreviewDto>
    ) : AiRecommendationProgressEvent

    @Serializable
    data class CriticVerdictsDiscovered(
        override val sessionId: String,
        val verdicts: List<AiCandidateVerdictDto>
    ) : AiRecommendationProgressEvent

    @Serializable
    data class Completed(
        override val sessionId: String,
        val session: AiRecommendationSessionDto
    ) : AiRecommendationProgressEvent

    @Serializable
    data class Failed(
        override val sessionId: String,
        val failure: AiRecommendationFailure
    ) : AiRecommendationProgressEvent
}
