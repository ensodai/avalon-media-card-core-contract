package org.ensodai.avalonmediacard.contract.parsers

class FallbackProvider : EpisodeRegexProvider {
    private val ANIME_RANGE_REGEX = Regex("""(?<!\d)(\d{1,4})\s*[-_~]\s*(\d{1,4})(?!\d)""")
    private val ANIME_SINGLE_REGEX = Regex("""\s+-\s+(\d{1,4})(?!\d)""")
    private val NUMERIC_3_4_REGEX = Regex("""(?<!\d)(\d{1,2})(\d{2})(?!\d)""")
    private val LEADING_EP_REGEX = Regex("""^(?:\[[^\]]+\]\s*)?(\d{1,3})\b""")
    private val ALL_NUMBERS_REGEX = Regex("""\b\d{1,4}\b""")

    override fun match(filename: String): MappingResult {
        val heavyCleaned = GarbageCollector.cleanHeavy(filename)

        ANIME_RANGE_REGEX.find(heavyCleaned)?.let { match ->
            val episodes = ParserUtils.parseRange(match.groupValues[1], match.groupValues[2])
            if (episodes.isNotEmpty()) {
                return MappingResult.Partial(
                    episodes = episodes,
                    isAbsolute = true
                )
            }
        }

        ANIME_SINGLE_REGEX.find(heavyCleaned)?.let { match ->
            return MappingResult.Partial(
                episodes = listOf(match.groupValues[1].toInt()),
                isAbsolute = true
            )
        }

        val leadingEp = LEADING_EP_REGEX.find(heavyCleaned)
        if (leadingEp != null) {
            val ep = leadingEp.groupValues[1].toInt()
            if (ep in 1..1500) {
                return MappingResult.Partial(listOf(ep), isAbsolute = true)
            }
        }

        NUMERIC_3_4_REGEX.find(heavyCleaned)?.let { match ->
            val season = match.groupValues[1].toInt()
            val episode = match.groupValues[2].toInt()
            if (season in 1..25 && episode in 1..100) {
                return MappingResult.Success(listOf(season), listOf(episode))
            }
        }

        val allNumbers = ALL_NUMBERS_REGEX.findAll(heavyCleaned).map { it.value.toInt() }.toList()
        if (allNumbers.isNotEmpty()) {
            val lastNum = allNumbers.last()
            if (lastNum < 1500) {
                return MappingResult.Partial(listOf(lastNum), isAbsolute = true)
            }
        }

        return MappingResult.Failed("FallbackProvider found no actionable numbers")
    }
}
