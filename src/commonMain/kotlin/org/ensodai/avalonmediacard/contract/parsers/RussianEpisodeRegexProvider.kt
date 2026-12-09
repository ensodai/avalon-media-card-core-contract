package org.ensodai.avalonmediacard.contract.parsers

class RussianProvider : EpisodeRegexProvider {
    companion object {
        private const val SEASON_WORDS = """(?:сезон\b|сезона\b|сезоны\b|сезонов\b|сс\b|сезон|сезона|сезоны|сезонов)"""
        private const val EP_WORDS = """(?:серия\b|серии\b|серий\b|сер\b|эпизод\b|эпизоды\b|эп\b|сериал\b|выпуск\b|выпуска\b|часть\b|части\b|фильм\b|фильма\b|\bч\b|\bч\.|серия|серии|сер|эпизод|эпизоды)"""
    }

    private val CYR_MULTI_SEASON = Regex(
        """(?U)(?<!\d)(\d{1,2})\s*-\s*(\d{1,2})\s*$SEASON_WORDS[()\s,._\-/:]*$EP_WORDS[()\s,._\-/:]*(\d{1,3})\s*[-_~]\s*(\d{1,3})(?!\d)""",
        RegexOption.IGNORE_CASE
    )
    private val CYR_MULTI_SEASON_SINGLE_EP = Regex(
        """(?U)(?<!\d)(\d{1,2})\s*-\s*(\d{1,2})\s*$SEASON_WORDS[()\s,._\-/:]*$EP_WORDS[()\s,._\-/:]*(\d{1,3})(?!\d)""",
        RegexOption.IGNORE_CASE
    )
    private val CYR_RANGE_REGEX =
        Regex("""(?<!\w)[Сс](\d{1,2})[._\-\s]*[ЕеЭэ](\d{1,3})(?:\s*[-_~еЕэЭ/\\+&]\s*)[ЕеЭэ]?(\d{1,3})(?!\d)""")
    private val CYR_LIST_REGEX = Regex("""(?<!\w)[Сс](\d{1,2})[._\-\s]*((?:[ЕеЭэ]\d{2,3})+)(?!\d)""")
    private val CYR_SINGLE_REGEX = Regex("""(?<!\w)[Сс](\d{1,2})[._\-\s]*[ЕеЭэ](\d{1,3})(?!\d)""")

    private val TEXT_SEASON_PACK_COLON_RANGE = Regex(
        """(?U)(?<!\d)(\d{1,2})[()\s,._\-/:]*$SEASON_WORDS[()\s,._\-/:]+(\d{1,3})\s*[-_~]\s*(\d{1,3})\s*(?:$EP_WORDS)?[()\s,._\-/:]+(?:из|/)\s*(\d{1,3})(?!\d)""",
        RegexOption.IGNORE_CASE
    )
    private val TEXT_SEASON_OUT_OF_RANGE = Regex(
        """(?U)(?<!\d)(\d{1,2})[()\s,._\-/:]*$SEASON_WORDS[()\s,._\-/:]+(\d{1,3})\s*[-_~]\s*(\d{1,3})\s*(?:из|/)\s*(\d{1,3})(?!\d)""",
        RegexOption.IGNORE_CASE
    )
    private val TEXT_SEASON_OUT_OF_SINGLE = Regex(
        """(?U)(?<!\d)(\d{1,2})[()\s,._\-/:]*$SEASON_WORDS[()\s,._\-/:]+(\d{1,3})\s*(?:из|/)\s*(\d{1,3})\s*(?:$EP_WORDS)?(?!\d)""",
        RegexOption.IGNORE_CASE
    )
    private val CYR_SEASON_OUT_OF_RANGE = Regex(
        """(?U)(?<!\d\s*)(?<!\d)$SEASON_WORDS[()\s,._\-/:]+(\d{1,2})[()\s,._\-/:]+(\d{1,3})\s*[-_~]\s*(\d{1,3})\s*(?:из|/)\s*(\d{1,3})(?!\d)""",
        RegexOption.IGNORE_CASE
    )
    private val CYR_SEASON_OUT_OF_SINGLE = Regex(
        """(?U)(?<!\d\s*)(?<!\d)$SEASON_WORDS[()\s,._\-/:]+(\d{1,2})[()\s,._\-/:]+(\d{1,3})\s*(?:из|/)\s*(\d{1,3})(?!\d)""",
        RegexOption.IGNORE_CASE
    )

    private val CYR_EP_FIRST_NUM_FIRST = Regex(
        """(?U)(?<!\d)(\d{1,3})[()\s,._\-/:]*$EP_WORDS[()\s,._\-/:]*(?:из\s+)?(\d{1,2})(?:-?(?:го|ого|й|ой|ый|ий|я))?[()\s,._\-/:]*$SEASON_WORDS(?!\d)""",
        RegexOption.IGNORE_CASE
    )
    private val CYR_EP_FIRST_WORD_FIRST = Regex(
        """(?U)(?<!\d)$EP_WORDS[()\s,._\-/:]*(\d{1,3})[()\s,._\-/:]*(?:из\s+)?(\d{1,2})(?:-?(?:го|ого|й|ой|ый|ий|я))?[()\s,._\-/:]*$SEASON_WORDS(?!\d)""",
        RegexOption.IGNORE_CASE
    )
    private val CYR_EP_FIRST_WORD_FIRST_SEASON_FIRST = Regex(
        """(?U)(?<!\d)$EP_WORDS[()\s,._\-/:]*(\d{1,3})[()\s,._\-/:]*(?:из\s+)?$SEASON_WORDS[()\s,._\-/:]*(\d{1,2})(?!\d)""",
        RegexOption.IGNORE_CASE
    )
    private val CYR_EP_FIRST_NUM_FIRST_SEASON_FIRST = Regex(
        """(?U)(?<!\d)(\d{1,3})[()\s,._\-/:]*$EP_WORDS[()\s,._\-/:]*(?:из\s+)?$SEASON_WORDS[()\s,._\-/:]*(\d{1,2})(?!\d)""",
        RegexOption.IGNORE_CASE
    )

    private val CYR_SEASON_FIRST_RANGE = Regex(
        """(?U)(?<!\d\s*)(?<!\d)$SEASON_WORDS[()\s,._\-/:]*(\d{1,2})[()\s,._\-/:]*(?:$EP_WORDS)?[()\s,._\-/:]*(\d{1,3})\s*[-_~]\s*(\d{1,3})\s*(?:$EP_WORDS|\))?(?!\d)""",
        RegexOption.IGNORE_CASE
    )
    private val CYR_SEASON_FIRST_SINGLE = Regex(
        """(?U)(?<!\d\s*)(?<!\d)$SEASON_WORDS[()\s,._\-/:]*(\d{1,2})[()\s,._\-/:]*$EP_WORDS[()\s,._\-/:]*(\d{1,3})(?!\d)""",
        RegexOption.IGNORE_CASE
    )
    private val CYR_ORDINAL = Regex(
        """(?U)(?<!\d)(\d{1,2})-(?:й|ый|ой|ий|я)\s*сезон[()\s,._\-/:]+(\d{1,3})-(?:я|ья|ая|ей|й)\s*серия(?!\d)""",
        RegexOption.IGNORE_CASE
    )
    private val TEXT_RANGE = Regex(
        """(?U)(?<!\d)(\d{1,2})[()\s,._\-/:]*$SEASON_WORDS[()\s,._\-/:]*(?:$EP_WORDS)?[()\s,._\-/:]*(\d{1,3})\s*[-_~]\s*(\d{1,3})[()\s,._\-/:]*(?:$EP_WORDS)?(?!\d)""",
        RegexOption.IGNORE_CASE
    )
    private val TEXT_SINGLE_1 = Regex(
        """(?U)(?<!\d)(\d{1,2})[()\s,._\-/:]*$SEASON_WORDS[()\s,._\-/:]*$EP_WORDS[()\s,._\-/:]*(\d{1,3})(?!\d)""",
        RegexOption.IGNORE_CASE
    )
    private val TEXT_SINGLE_NUM_BEFORE_EP = Regex(
        """(?U)(?<!\d)(\d{1,2})[()\s,._\-/:]*$SEASON_WORDS[()\s,._\-/:]*(\d{1,3})[()\s,._\-/:]*$EP_WORDS(?!\d)""",
        RegexOption.IGNORE_CASE
    )

    private val CYR_PARTIAL_SINGLE_BEFORE_EP = Regex(
        """(?U)(?<!\d)(\d{1,3})[()\s,._\-/:]*$EP_WORDS(?!\d)""",
        RegexOption.IGNORE_CASE
    )
    private val CYR_PARTIAL_RANGE = Regex(
        """(?U)(?<!\d)$EP_WORDS[()\s,._\-/:]*(\d{1,3})\s*[-_~]\s*(\d{1,3})(?!\d)""",
        RegexOption.IGNORE_CASE
    )
    private val CYR_PARTIAL_RANGE_NUM_FIRST = Regex(
        """(?U)(?<!\d)(\d{1,3})\s*[-_~]\s*(\d{1,3})[()\s,._\-/:]*(?:серии\b|серий\b|сер\b|выпуски\b|эпизоды\b|части\b)(?!\d)""",
        RegexOption.IGNORE_CASE
    )
    private val CYR_TITLE_SEASON_EP_SINGLE = Regex(
        """(?U)^.*?\b(\d{1,2})\s*[()\s,._\-/:]*\((\d{1,3})\s*(?:серия|эпизод|выпуск)\)""",
        RegexOption.IGNORE_CASE
    )
    private val CYR_PARTIAL_SINGLE = Regex(
        """(?U)(?<!\d)$EP_WORDS[()\s,._\-/:]*(\d{1,3})(?!\d)""",
        RegexOption.IGNORE_CASE
    )

    override fun match(filename: String): MappingResult {
        val cleaned = GarbageCollector.cleanBasic(filename)

        CYR_TITLE_SEASON_EP_SINGLE.find(cleaned)?.let { match ->
            return MappingResult.Success(listOf(match.groupValues[1].toInt()), listOf(match.groupValues[2].toInt()))
        }

        TEXT_SEASON_PACK_COLON_RANGE.find(cleaned)?.let { match ->
            val seasons = listOf(match.groupValues[1].toInt())
            val episodes = ParserUtils.parseRange(match.groupValues[2], match.groupValues[3])
            return MappingResult.Success(seasons, episodes)
        }

        TEXT_SEASON_OUT_OF_RANGE.find(cleaned)?.let { match ->
            val seasons = listOf(match.groupValues[1].toInt())
            val episodes = ParserUtils.parseRange(match.groupValues[2], match.groupValues[3])
            return MappingResult.Success(seasons, episodes)
        }

        TEXT_SEASON_OUT_OF_SINGLE.find(cleaned)?.let { match ->
            return MappingResult.Success(listOf(match.groupValues[1].toInt()), listOf(match.groupValues[2].toInt()))
        }

        CYR_SEASON_OUT_OF_RANGE.find(cleaned)?.let { match ->
            val seasons = listOf(match.groupValues[1].toInt())
            val episodes = ParserUtils.parseRange(match.groupValues[2], match.groupValues[3])
            return MappingResult.Success(seasons, episodes)
        }

        CYR_SEASON_OUT_OF_SINGLE.find(cleaned)?.let { match ->
            return MappingResult.Success(listOf(match.groupValues[1].toInt()), listOf(match.groupValues[2].toInt()))
        }

        CYR_RANGE_REGEX.find(cleaned)?.let { match ->
            val seasons = listOf(match.groupValues[1].toInt())
            val episodes = ParserUtils.parseRange(match.groupValues[2], match.groupValues[3])
            return MappingResult.Success(seasons, episodes)
        }

        CYR_LIST_REGEX.find(cleaned)?.let { match ->
            val seasons = listOf(match.groupValues[1].toInt())
            val epString = match.groupValues[2]
            val episodes = Regex("""\d+""").findAll(epString).map { it.value.toInt() }.toList()
            return MappingResult.Success(seasons, episodes)
        }

        CYR_SINGLE_REGEX.find(cleaned)?.let { match ->
            return MappingResult.Success(listOf(match.groupValues[1].toInt()), listOf(match.groupValues[2].toInt()))
        }

        CYR_MULTI_SEASON.find(cleaned)?.let { match ->
            val seasons = ParserUtils.parseRange(match.groupValues[1], match.groupValues[2])
            val episodes = ParserUtils.parseRange(match.groupValues[3], match.groupValues[4])
            return MappingResult.Success(seasons, episodes)
        }

        CYR_MULTI_SEASON_SINGLE_EP.find(cleaned)?.let { match ->
            val seasons = ParserUtils.parseRange(match.groupValues[1], match.groupValues[2])
            val episodes = listOf(match.groupValues[3].toInt())
            return MappingResult.Success(seasons, episodes)
        }

        CYR_EP_FIRST_WORD_FIRST_SEASON_FIRST.find(cleaned)?.let { match ->
            return MappingResult.Success(listOf(match.groupValues[2].toInt()), listOf(match.groupValues[1].toInt()))
        }

        CYR_EP_FIRST_NUM_FIRST_SEASON_FIRST.find(cleaned)?.let { match ->
            return MappingResult.Success(listOf(match.groupValues[2].toInt()), listOf(match.groupValues[1].toInt()))
        }

        CYR_EP_FIRST_NUM_FIRST.find(cleaned)?.let { match ->
            return MappingResult.Success(listOf(match.groupValues[2].toInt()), listOf(match.groupValues[1].toInt()))
        }

        CYR_EP_FIRST_WORD_FIRST.find(cleaned)?.let { match ->
            return MappingResult.Success(listOf(match.groupValues[2].toInt()), listOf(match.groupValues[1].toInt()))
        }

        CYR_SEASON_FIRST_RANGE.find(cleaned)?.let { match ->
            val seasons = listOf(match.groupValues[1].toInt())
            val episodes = ParserUtils.parseRange(match.groupValues[2], match.groupValues[3])
            return MappingResult.Success(seasons, episodes)
        }

        CYR_SEASON_FIRST_SINGLE.find(cleaned)?.let { match ->
            return MappingResult.Success(listOf(match.groupValues[1].toInt()), listOf(match.groupValues[2].toInt()))
        }

        CYR_ORDINAL.find(cleaned)?.let { match ->
            return MappingResult.Success(listOf(match.groupValues[1].toInt()), listOf(match.groupValues[2].toInt()))
        }

        TEXT_RANGE.find(cleaned)?.let { match ->
            val seasons = listOf(match.groupValues[1].toInt())
            val episodes = ParserUtils.parseRange(match.groupValues[2], match.groupValues[3])
            return MappingResult.Success(seasons, episodes)
        }

        TEXT_SINGLE_1.find(cleaned)?.let { match ->
            return MappingResult.Success(listOf(match.groupValues[1].toInt()), listOf(match.groupValues[2].toInt()))
        }

        TEXT_SINGLE_NUM_BEFORE_EP.find(cleaned)?.let { match ->
            return MappingResult.Success(listOf(match.groupValues[1].toInt()), listOf(match.groupValues[2].toInt()))
        }

        CYR_PARTIAL_RANGE_NUM_FIRST.find(cleaned)?.let { match ->
            return MappingResult.Partial(ParserUtils.parseRange(match.groupValues[1], match.groupValues[2]))
        }

        CYR_PARTIAL_SINGLE_BEFORE_EP.find(cleaned)?.let { match ->
            return MappingResult.Partial(listOf(match.groupValues[1].toInt()))
        }

        CYR_PARTIAL_RANGE.find(cleaned)?.let { match ->
            return MappingResult.Partial(ParserUtils.parseRange(match.groupValues[1], match.groupValues[2]))
        }

        CYR_PARTIAL_SINGLE.find(cleaned)?.let { match ->
            return MappingResult.Partial(listOf(match.groupValues[1].toInt()))
        }

        return MappingResult.Failed("RussianProvider found no metadata")
    }
}
