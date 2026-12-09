package org.ensodai.avalonmediacard.contract.common

import kotlinx.serialization.Serializable
import kotlin.jvm.JvmInline
import kotlin.uuid.Uuid

/**
 * Внутренний идентификатор медиа-сущности (UUID).
 */
@Serializable
@JvmInline
public value class MediaId(public val value: Uuid) {
    public companion object {
        public fun generate(): MediaId = MediaId(Uuid.generateV7())
        public fun parseOrNull(raw: String): MediaId? = Uuid.parseOrNull(raw.trim())?.let(::MediaId)
    }
}

/**
 * Внутренний идентификатор пользователя (UUID).
 */
@Serializable
@JvmInline
public value class UserId(public val value: Uuid) {
    public companion object {
        public fun generate(): UserId = UserId(Uuid.generateV7())
        public fun parseOrNull(raw: String): UserId? = Uuid.parseOrNull(raw.trim())?.let(::UserId)
    }
}

/**
 * Внутренний идентификатор комнаты Watch Party (UUID).
 */
@Serializable
@JvmInline
public value class WatchRoomId(public val value: Uuid) {
    public companion object {
        public fun generate(): WatchRoomId = WatchRoomId(Uuid.generateV7())
        public fun parseOrNull(raw: String): WatchRoomId? = Uuid.parseOrNull(raw.trim())?.let(::WatchRoomId)
    }
}

/**
 * Идентификатор плагина (например, "org.ensodai.medialist").
 */
@Serializable
@JvmInline
public value class PluginId private constructor(public val value: String) {
    init {
        require(value.isNotBlank()) { "PluginId must not be blank" }
    }

    public companion object {
        public fun parseOrNull(raw: String): PluginId? {
            val normalized = raw.trim()
            return if (normalized.isNotEmpty()) PluginId(normalized) else null
        }

        public fun of(raw: String): PluginId =
            requireNotNull(parseOrNull(raw)) { "PluginId must not be blank: '$raw'" }
    }
}

/**
 * Идентификатор жанра TMDB.
 */
@Serializable
@JvmInline
public value class GenreId(public val value: Int) {
    init {
        require(value > 0) { "GenreId must be positive: $value" }
    }
}

/**
 * Идентификатор персоны (режиссёр / актёр).
 */
@Serializable
@JvmInline
public value class PersonId private constructor(public val value: String) {
    init {
        require(value.isNotBlank()) { "PersonId must not be blank" }
    }

    public companion object {
        public fun parseOrNull(raw: String): PersonId? {
            val normalized = raw.trim()
            return if (normalized.isNotEmpty()) PersonId(normalized) else null
        }

        public fun of(raw: String): PersonId =
            requireNotNull(parseOrNull(raw)) { "PersonId must not be blank: '$raw'" }
    }
}

/**
 * Идентификатор узла SDUI-макета.
 */
@Serializable
@JvmInline
public value class SlotNodeId private constructor(public val value: String) {
    init {
        require(value.isNotBlank()) { "SlotNodeId must not be blank" }
    }

    public companion object {
        public fun parseOrNull(raw: String): SlotNodeId? {
            val normalized = raw.trim()
            return if (normalized.isNotEmpty()) SlotNodeId(normalized) else null
        }

        public fun of(raw: String): SlotNodeId =
            requireNotNull(parseOrNull(raw)) { "SlotNodeId must not be blank: '$raw'" }
    }
}
