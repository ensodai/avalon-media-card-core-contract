package org.ensodai.avalonmediacard.contract.parsers

class EpisodeMatcher {
    companion object {
        private val SPECIALS_REGEX = Regex("""(?i)\b(?:specials?|extras?|s00|сезон\s*0)\b""")
        private val S_RANGE_REGEX = Regex("""(?i)\bS(\d{1,2})\s*[-_~]\s*S?(\d{1,2})\b""")
        private val ROOT_SEASON_RANGE_REGEX = Regex("""(?U)\b(?:[Ss]easons?|[Сс]езоны?)\s*(\d{1,2})\s*[-_~]\s*(\d{1,2})\b""", RegexOption.IGNORE_CASE)
        private val CYR_PRE_RANGE_REGEX = Regex("""(?U)\b(\d{1,2})\s*[-_~]\s*(\d{1,2})\s*(?:[Ss]easons?|[Сс]езоны?|[Сс]езона?)\b""", RegexOption.IGNORE_CASE)
        private val SINGLE_S_REGEX = Regex("""(?i)(?<!\w)S(\d{1,2})(?!\d|\w)""")
        private val ROOT_SINGLE_SEASON_REGEX = Regex("""(?U)\b(?:[Ss]eason|[Сс]езон)\s*(\d{1,2})\b""")
        private val PRE_SINGLE_SEASON_REGEX = Regex("""(?U)\b(\d{1,2})\s*(?:[Ss]eason|[Сс]езон)\b""", RegexOption.IGNORE_CASE)
        private val MINISERIES_REGEX = Regex("""(?i)\b(?:miniseries|mini-series)\b""")
        private val COMPLETE_SERIES_REGEX = Regex("""(?i)\b(?:complete\s*series|complete)\b""")
        private val HAS_SEASONS_REGEX = Regex("""(?i)\b(?:seasons?|сезоны?)\b""")
        private val HAS_S_REGEX = Regex("""(?i)\bS\d+\b""")
        private val LONG_RUNNING_ANIME_REGEX = Regex("""(?i)\b(?:naruto|bleach|one\s*piece|dragon\s*ball|gintama|detective\s*conan|attack\s*on\s*titan)\b""")
        private val DISC_OR_PART_REGEX = Regex("""(?i)\b(?:disc|disk|cd|part|часть|диск)\b""")
        private val TRAIL_NUM_REGEX = Regex("""(?<!\d)(\d{1,2})\s*(?:\([12]\d{3}\))?\s*$""")
    }

    private val providers = listOf(
        EnglishProvider(),
        RussianProvider(),
        FallbackProvider()
    )

    private fun extractSeasonsContext(text: String): List<Int> {
        for (provider in providers) {
            val match = provider.match(text)
            if (match is MappingResult.Success) {
                return match.seasons
            }
        }

        if (SPECIALS_REGEX.containsMatchIn(text)) {
            return listOf(0)
        }

        val sRange = S_RANGE_REGEX.find(text)
        if (sRange != null) {
            return ParserUtils.parseRange(sRange.groupValues[1], sRange.groupValues[2])
        }

        ROOT_SEASON_RANGE_REGEX.find(text)?.let { match ->
            return ParserUtils.parseRange(match.groupValues[1], match.groupValues[2])
        }

        CYR_PRE_RANGE_REGEX.find(text)?.let { match ->
            return ParserUtils.parseRange(match.groupValues[1], match.groupValues[2])
        }

        val singleS = SINGLE_S_REGEX.find(text)
        if (singleS != null) {
            return listOf(singleS.groupValues[1].toInt())
        }

        val rootSingleSeason = ROOT_SINGLE_SEASON_REGEX.find(text)
        if (rootSingleSeason != null) {
            return listOf(rootSingleSeason.groupValues[1].toInt())
        }

        PRE_SINGLE_SEASON_REGEX.find(text)?.let { match ->
            return listOf(match.groupValues[1].toInt())
        }

        if (MINISERIES_REGEX.containsMatchIn(text) ||
            (COMPLETE_SERIES_REGEX.containsMatchIn(text) &&
             !HAS_SEASONS_REGEX.containsMatchIn(text) &&
             !HAS_S_REGEX.containsMatchIn(text) &&
             !LONG_RUNNING_ANIME_REGEX.containsMatchIn(text))
        ) {
            return listOf(1)
        }

        val isDiscOrPart = DISC_OR_PART_REGEX.containsMatchIn(text)
        if (!isDiscOrPart) {
            val trailNum = TRAIL_NUM_REGEX.find(text)
            if (trailNum != null) {
                val n = trailNum.groupValues[1].toInt()
                if (n in 1..50) {
                    return listOf(n)
                }
            }
        }

        return emptyList()
    }

    fun parseBatch(season: String, episodes: List<String>): Map<String, MappingResult> {
        val rootSeasons = extractSeasonsContext(season)
        val batchResults = mutableMapOf<String, MappingResult>()

        for (filePath in episodes) {
            var fileResult: MappingResult = MappingResult.Failed("Initial state")

            val fileName = filePath.substringAfterLast('/').substringAfterLast('\\')
            val parentPath = when {
                filePath.contains('/') -> filePath.substringBeforeLast('/')
                filePath.contains('\\') -> filePath.substringBeforeLast('\\')
                else -> ""
            }

            // 1. If single-level string with fraction or full title, try matching whole filePath
            if (!filePath.contains('\\') && !filePath.contains(".mkv") && !filePath.contains(".mp4") && !filePath.contains(".avi")) {
                for (provider in listOf(providers[0], providers[1])) {
                    val wholeMatch = provider.match(filePath)
                    if (wholeMatch is MappingResult.Success) {
                        fileResult = wholeMatch
                        break
                    }
                }
            }

            if (fileResult is MappingResult.Success) {
                batchResults[filePath] = fileResult
                continue
            }

            // 2. Otherwise evaluate filename and parent hierarchy
            var pathSeasons = emptyList<Int>()
            if (parentPath.isNotEmpty()) {
                val segments = parentPath.split('/', '\\')
                for (seg in segments.reversed()) {
                    val s = extractSeasonsContext(seg)
                    if (s.isNotEmpty() && !s.contains(0)) {
                        pathSeasons = s
                        break
                    }
                }
                if (pathSeasons.isEmpty()) {
                    for (seg in segments.reversed()) {
                        val s = extractSeasonsContext(seg)
                        if (s.isNotEmpty()) {
                            pathSeasons = s
                            break
                        }
                    }
                }
            }

            fileResult = MappingResult.Failed("Initial state")
            var matchedByExplicitProvider = false
            for (provider in listOf(providers[0], providers[1])) {
                val match = provider.match(fileName)
                if (match !is MappingResult.Failed) {
                    fileResult = match
                    matchedByExplicitProvider = true
                    break
                }
            }

            if (!matchedByExplicitProvider) {
                fileResult = providers[2].match(fileName)
            }

            if (!matchedByExplicitProvider && pathSeasons.isNotEmpty() && fileResult is MappingResult.Success && fileResult.seasons != pathSeasons) {
                val rawEp = (fileResult.seasons.first() * 100) + fileResult.episodes.first()
                fileResult = MappingResult.Success(pathSeasons, listOf(rawEp), isAbsolute = true)
            }

            if (fileResult !is MappingResult.Success && filePath != fileName) {
                for (provider in providers) {
                    val fullMatch = provider.match(filePath)
                    if (fullMatch is MappingResult.Success) {
                        fileResult = fullMatch
                        break
                    }
                }
            }

            batchResults[filePath] = resolveConflict(fileResult, pathSeasons, rootSeasons)
        }

        return batchResults
    }

    fun parse(rootTitle: String, filePath: String): MappingResult {
        return parseBatch(rootTitle, listOf(filePath))[filePath] ?: MappingResult.Failed("Not found")
    }

    private fun resolveConflict(
        fileResult: MappingResult,
        pathSeasons: List<Int>,
        rootSeasons: List<Int>
    ): MappingResult {
        return when (fileResult) {
            is MappingResult.Success -> {
                fileResult
            }

            is MappingResult.Partial -> {
                if (pathSeasons.isNotEmpty()) {
                    if (pathSeasons.size == 1 && fileResult.episodes.size == 1) {
                        val parentS = pathSeasons.first()
                        val num = fileResult.episodes.first()
                        if (num in 100..999 && (num / 100) == parentS && parentS > 0) {
                            MappingResult.Success(pathSeasons, listOf(num % 100), isAbsolute = false)
                        } else {
                            MappingResult.Success(pathSeasons, fileResult.episodes, fileResult.isAbsolute)
                        }
                    } else {
                        MappingResult.Success(pathSeasons, fileResult.episodes, fileResult.isAbsolute)
                    }
                } else if (rootSeasons.size == 1) {
                    MappingResult.Success(rootSeasons, fileResult.episodes, fileResult.isAbsolute)
                } else {
                    fileResult
                }
            }

            is MappingResult.Failed -> fileResult
        }
    }
}
