package org.ensodai.avalonmediacard.contract.parsers

class EnglishProvider : EpisodeRegexProvider {
    private val MULTI_SEASON_EP_REGEX =
        Regex("""(?<!\w)[Ss](\d{1,2})\s*-\s*?[Ss]?(\d{1,2})[._\-\s]*[Ee](\d{1,3})(?:\s*[-_~eE/\\+&.]\s*)[Ee]?(\d{1,3})(?!\d)""")
    private val SINGLE_SEASON_RANGE_REGEX =
        Regex("""(?<!\w)[Ss](\d{1,2})[._\-\s]*[Ee](\d{1,3})(?:\s*(?:[-_~eE/\\+&]|\.[Ee]|_[Ee]?)\s*)[Ee]?(\d{1,3})(?!\d)""")
    private val LIST_REGEX = Regex("""(?<!\w)[Ss](\d{1,2})[._\-\s]*((?:[Ee]\d{2,3})+)(?!\d)""")
    private val SINGLE_REGEX = Regex("""(?<!\w)[Ss](\d{1,2})[._\-\s]*[Ee](\d{1,3})(?!\d)""")

    private val ENG_SEASON_FIRST_RANGE_REGEX = Regex(
        """(?<!\w)(?:season\b|s(?=\s*\d))[._\-\s]*(\d{1,2})[._\-\s]*(?:episode\b|ep\b|e(?=\s*\d)|[-_~\s])[._\-\s]*(\d{1,3})\s*[-_~]\s*(\d{1,3})(?!\d)""",
        RegexOption.IGNORE_CASE
    )
    private val ENG_SEASON_FIRST_SINGLE_REGEX = Regex(
        """(?<!\w)(?:season\b|s(?=\s*\d))[._\-\s]*(\d{1,2})[._\-\s]*(?:episode\b|ep\b|e(?=\s*\d)|[-_~])[._\-\s]*(\d{1,3})(?!\d)""",
        RegexOption.IGNORE_CASE
    )
    private val ENG_ROMAN_SEASON_SINGLE_REGEX = Regex(
        """(?<!\w)season\s+([IVXLCDM]+)[._\-\s]+(?:episode\b|ep\b|e(?=\s*\d))[._\-\s]*(\d{1,3})(?!\d)""",
        RegexOption.IGNORE_CASE
    )
    private val ENG_EPISODE_FIRST_SINGLE_REGEX = Regex(
        """(?<!\w)(?:episode\b|ep\b|e(?=\s*\d))[._\-\s]*(\d{1,3})[._\-\s]*(?:season\b|s(?=\s*\d))[._\-\s]*(\d{1,2})(?!\d)""",
        RegexOption.IGNORE_CASE
    )
    private val SHORT_RANGE_REGEX = Regex("""(?<!\d)(\d{1,2})[._\-\s]*[xXхХ][._\-\s]*(\d{1,3})\s*[-_~+&/]\s*(\d{1,3})(?!\d)""")
    private val SHORT_SINGLE_REGEX = Regex("""(?<!\d)(\d{1,2})[._\-\s]*[xXхХ][._\-\s]*(\d{1,3})(?!\d)""")
    private val PARTIAL_EP_RANGE_REGEX = Regex(
        """(?<!\w)(?:episode\b|ep\b|e(?=\s*\d)|ep|episode)[._-]?\s*(\d{1,4})\s*(?:[-_~]|_\s*ep?\s*)\s*(?:episode\b|ep\b|e(?=\s*\d)|ep|episode)?[._-]?\s*(\d{1,4})(?!\d)""",
        RegexOption.IGNORE_CASE
    )
    private val PARTIAL_EP_LIST_REGEX = Regex(
        """(?<!\w)(?:episode\b|ep\b|e(?=\s*\d)|ep)\s*(\d{1,3}(?:_\d{1,3})+)(?!\d)""",
        RegexOption.IGNORE_CASE
    )
    private val PARTIAL_EP_SINGLE_REGEX =
        Regex("""(?<!\w)(?:episode\b|ep\b|e(?=\s*\d)|ep|episode)[._-]?\s*(\d{1,4})(?!\d)""", RegexOption.IGNORE_CASE)

    override fun match(filename: String): MappingResult {
        val cleaned = GarbageCollector.cleanBasic(filename)

        MULTI_SEASON_EP_REGEX.find(cleaned)?.let { match ->
            val seasons = ParserUtils.parseRange(match.groupValues[1], match.groupValues[2])
            val episodes = ParserUtils.parseRange(match.groupValues[3], match.groupValues[4])
            return MappingResult.Success(seasons, episodes)
        }

        SINGLE_SEASON_RANGE_REGEX.find(cleaned)?.let { match ->
            val seasons = listOf(match.groupValues[1].toInt())
            val episodes = ParserUtils.parseRange(match.groupValues[2], match.groupValues[3])
            return MappingResult.Success(seasons, episodes)
        }

        LIST_REGEX.find(cleaned)?.let { match ->
            val seasons = listOf(match.groupValues[1].toInt())
            val epString = match.groupValues[2]
            val episodes = Regex("""\d+""").findAll(epString).map { it.value.toInt() }.toList()
            return MappingResult.Success(seasons, episodes)
        }

        SINGLE_REGEX.find(cleaned)?.let { match ->
            return MappingResult.Success(listOf(match.groupValues[1].toInt()), listOf(match.groupValues[2].toInt()))
        }

        ENG_ROMAN_SEASON_SINGLE_REGEX.find(cleaned)?.let { match ->
            val seasonNum = ParserUtils.parseRomanNumeral(match.groupValues[1])
            if (seasonNum != null) {
                return MappingResult.Success(listOf(seasonNum), listOf(match.groupValues[2].toInt()))
            }
        }

        ENG_SEASON_FIRST_RANGE_REGEX.find(cleaned)?.let { match ->
            val seasons = listOf(match.groupValues[1].toInt())
            val episodes = ParserUtils.parseRange(match.groupValues[2], match.groupValues[3])
            return MappingResult.Success(seasons, episodes)
        }

        ENG_SEASON_FIRST_SINGLE_REGEX.find(cleaned)?.let { match ->
            return MappingResult.Success(listOf(match.groupValues[1].toInt()), listOf(match.groupValues[2].toInt()))
        }

        ENG_EPISODE_FIRST_SINGLE_REGEX.find(cleaned)?.let { match ->
            return MappingResult.Success(listOf(match.groupValues[2].toInt()), listOf(match.groupValues[1].toInt()))
        }

        SHORT_RANGE_REGEX.find(cleaned)?.let { match ->
            val seasons = listOf(match.groupValues[1].toInt())
            val episodes = ParserUtils.parseRange(match.groupValues[2], match.groupValues[3])
            return MappingResult.Success(seasons, episodes)
        }

        SHORT_SINGLE_REGEX.find(cleaned)?.let { match ->
            return MappingResult.Success(listOf(match.groupValues[1].toInt()), listOf(match.groupValues[2].toInt()))
        }

        PARTIAL_EP_LIST_REGEX.find(cleaned)?.let { match ->
            val episodes = match.groupValues[1].split('_').map { it.toInt() }
            return MappingResult.Partial(episodes)
        }

        PARTIAL_EP_RANGE_REGEX.find(cleaned)?.let { match ->
            return MappingResult.Partial(ParserUtils.parseRange(match.groupValues[1], match.groupValues[2]))
        }

        PARTIAL_EP_SINGLE_REGEX.find(cleaned)?.let { match ->
            return MappingResult.Partial(listOf(match.groupValues[1].toInt()))
        }

        return MappingResult.Failed("EnglishProvider found no metadata")
    }
}

