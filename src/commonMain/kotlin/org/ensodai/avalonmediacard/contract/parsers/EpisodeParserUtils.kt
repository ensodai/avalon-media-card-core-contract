package org.ensodai.avalonmediacard.contract.parsers

object GarbageCollector {
    private val EXTENSION_REGEX = Regex("""\.[a-zA-Z0-9]{2,4}$""")
    private val SQUARE_BRACKETS_TECH_REGEX = Regex(
        """\[(?:(?:19|20)\d{2}|\d+p|\d+k|uhd|bluray|hevc|h264|x265|dvdrip|web-dl|webdl|webrip|bdrip|remux|hdtv|hdtvrip|lossless|rus|eng|multi|sub|dub|itunes)[^\]]*\]""",
        RegexOption.IGNORE_CASE
    )

    private val PARENTHESIZED_TECH_REGEX = Regex(
        """\((?:(?:19|20)\d{2}|\d+p|\d+k|uhd|bluray|hevc|h264|x265|\d+\s*(?:аудио|дорож|голос|звук|sub|subs|voice|track|tracks)[^)]*|дубляж|мво|дво|itunes|звук|перевод)[^)]*\)""",
        RegexOption.IGNORE_CASE
    )

    private val RESOLUTIONS_REGEX = Regex(
        """\b(?:2160p|1080p|1080i|720p|480p|576p|360p|4k|8k|uhd|fhd|sd|hd|hdtv|web-dl|webdl|bluray|bdrip|brrip|dvdrip|web|webrip|remux|hdtvrip)\b""",
        RegexOption.IGNORE_CASE
    )
    private val DIMENSIONS_REGEX = Regex("""\b\d{3,4}x\d{3,4}\b""", RegexOption.IGNORE_CASE)
    private val CODECS_REGEX = Regex(
        """\b(?:x264|x265|h264|h265|hevc|avc|mpeg4|divx|xvid|10bit|12bit|h\.264|h\.265)\b""",
        RegexOption.IGNORE_CASE
    )
    private val AUDIO_REGEX = Regex(
        """\b(?:ddp5\.1|dd5\.1|ddp2\.0|aac2\.0|aac|dts-hd|dts|ac3|flac|truehd|mp3|ogg|dual|multi|dub|dubbed|sub|subs|subbed|eng|rus|multi-audio|multi-sub)\b""",
        RegexOption.IGNORE_CASE
    )

    private val YEAR_RANGE_REGEX = Regex("""\b(?:19|20)\d{2}\s*-\s*(?:19|20)\d{2}\b""")
    private val YEARS_REGEX = Regex("""\b(?:19|20)\d{2}\b""")

    private val CLEAN_SPACES_REGEX = Regex("""[\._\s]+""")
    private val CLEAN_HYPHENS_REGEX = Regex("""\s*-\s*""")

    private val MULTI_SPACE_REGEX = Regex("""\s+""")

    fun cleanBasic(filename: String): String {
        var name = EXTENSION_REGEX.replace(filename, "")
        name = YEAR_RANGE_REGEX.replace(name, " ")
        name = SQUARE_BRACKETS_TECH_REGEX.replace(name, " ")
        name = PARENTHESIZED_TECH_REGEX.replace(name, " ")
        // Unwrap brackets/quotes into spaces to preserve inner numbers
        name = name.replace('[', ' ').replace(']', ' ')
            .replace('{', ' ').replace('}', ' ')
            .replace('«', ' ').replace('»', ' ')
        return MULTI_SPACE_REGEX.replace(name, " ").trim()
    }

    fun cleanHeavy(filename: String): String {
        var name = cleanBasic(filename)
        name = RESOLUTIONS_REGEX.replace(name, " ")
        name = DIMENSIONS_REGEX.replace(name, " ")
        name = CODECS_REGEX.replace(name, " ")
        name = AUDIO_REGEX.replace(name, " ")
        name = YEARS_REGEX.replace(name, " ")

        name = CLEAN_SPACES_REGEX.replace(name, " ")
        name = CLEAN_HYPHENS_REGEX.replace(name, " - ")
        return name.trim()
    }
}

object ParserUtils {
    fun parseRange(startStr: String, endStr: String): List<Int> {
        return try {
            val start = startStr.toInt()
            val end = endStr.toInt()
            if (start <= end && (end - start) < 150) {
                (start..end).toList()
            } else {
                listOf(start, end)
            }
        } catch (e: NumberFormatException) {
            emptyList()
        }
    }

    fun parseRomanNumeral(str: String): Int? {
        return when (str.uppercase()) {
            "I" -> 1
            "II" -> 2
            "III" -> 3
            "IV" -> 4
            "V" -> 5
            "VI" -> 6
            "VII" -> 7
            "VIII" -> 8
            "IX" -> 9
            "X" -> 10
            else -> null
        }
    }
}
