package org.ensodai.avalonmediacard.contract.common

import kotlinx.serialization.Serializable
import kotlin.jvm.JvmInline

/**
 * Канонический двухбуквенный код страны ISO 3166-1 alpha-2 (например, "US", "RU").
 */
@Serializable
@JvmInline
public value class Iso3166CountryCode internal constructor(public val value: String) {
    init {
        require(CODE_REGEX.matches(value)) { "Invalid ISO 3166-1 alpha-2 country code: '$value'" }
    }

    public companion object {
        private val CODE_REGEX = Regex("^[A-Z]{2}$")

        public fun parseOrNull(raw: String): Iso3166CountryCode? {
            val normalized = raw.trim().uppercase()
            return if (CODE_REGEX.matches(normalized)) Iso3166CountryCode(normalized) else null
        }

        public fun of(raw: String): Iso3166CountryCode =
            requireNotNull(parseOrNull(raw)) { "Invalid ISO 3166-1 alpha-2 country code: '$raw'" }
    }
}

/**
 * Канонический двухбуквенный код языка ISO 639-1 (например, "ru", "en").
 */
@Serializable
@JvmInline
public value class Iso639LanguageCode internal constructor(public val value: String) {
    init {
        require(CODE_REGEX.matches(value)) { "Invalid ISO 639-1 language code: '$value'" }
    }

    public companion object {
        private val CODE_REGEX = Regex("^[a-z]{2}$")

        public fun parseOrNull(raw: String): Iso639LanguageCode? {
            val normalized = raw.trim().lowercase()
            return if (CODE_REGEX.matches(normalized)) Iso639LanguageCode(normalized) else null
        }

        public fun of(raw: String): Iso639LanguageCode =
            requireNotNull(parseOrNull(raw)) { "Invalid ISO 639-1 language code: '$raw'" }
    }
}
