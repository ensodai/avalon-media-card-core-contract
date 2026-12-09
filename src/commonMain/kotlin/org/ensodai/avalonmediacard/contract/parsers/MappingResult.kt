package org.ensodai.avalonmediacard.contract.parsers

sealed class MappingResult {
    data class Success(
        val seasons: List<Int>,
        val episodes: List<Int>,
        val isAbsolute: Boolean = false
    ) : MappingResult()

    data class Partial(
        val episodes: List<Int>,
        val isAbsolute: Boolean = false
    ) : MappingResult()

    data class Failed(val reason: String = "No actionable metadata found") : MappingResult()
}

interface EpisodeRegexProvider {
    fun match(filename: String): MappingResult
}
