package com.haku.app.data.vocab

/**
 * A single segment of Japanese text with optional ruby (furigana) reading above Kanji.
 * Example: "食[た]べる" -> [RubySegment("食", "た"), RubySegment("べる", null)]
 */
data class RubySegment(
    val base: String,
    val ruby: String? = null
)

object FuriganaParser {
    // Matches Kanji (and iteration mark 々/ヶ) followed immediately by [reading]
    private val segmentRegex = Regex("""([\u4E00-\u9FFF々ヶ〆〇]+)\[([^\[\]]+)]""")

    /**
     * Parses inline bracket furigana markup like "日[に]本[ほん]語[ご]" or "食[た]べる"
     * into ordered RubySegments for accurate ruby rendering above Kanji.
     */
    fun parse(markup: String): List<RubySegment> {
        if (markup.isEmpty()) return emptyList()
        if (!markup.contains('[')) return listOf(RubySegment(base = markup, ruby = null))

        val result = mutableListOf<RubySegment>()
        var cursor = 0
        for (match in segmentRegex.findAll(markup)) {
            if (match.range.first > cursor) {
                val plain = markup.substring(cursor, match.range.first)
                if (plain.isNotEmpty()) {
                    result.add(RubySegment(base = plain, ruby = null))
                }
            }
            val base = match.groupValues[1]
            val ruby = match.groupValues[2]
            result.add(RubySegment(base = base, ruby = ruby.ifBlank { null }))
            cursor = match.range.last + 1
        }
        if (cursor < markup.length) {
            val tail = markup.substring(cursor)
            if (tail.isNotEmpty()) {
                result.add(RubySegment(base = tail, ruby = null))
            }
        }
        return result
    }

    /**
     * Strips furigana brackets to produce plain Japanese text (e.g. "食[た]べる" -> "食べる").
     */
    fun toPlainText(markup: String): String =
        parse(markup).joinToString("") { it.base }
}

data class VocabWord(
    val id: String,
    val stepId: String,
    val unitId: String,
    val word: String,
    val furigana: String,
    val reading: String,
    val koreanPronunciation: String,
    val meaning: String,
    val partOfSpeech: String,
    val exampleJapanese: String,
    val exampleMeaning: String,
    val tip: String = ""
) {
    val hasKanji: Boolean
        get() = word != reading
}

data class VocabUnit(
    val id: String,
    val stepId: String,
    val unitNumber: Int,
    val title: String,
    val subtitle: String,
    val words: List<VocabWord>
)

data class VocabStep(
    val id: String,
    val stepNumber: Int,
    val title: String,
    val subtitle: String,
    val targetLevelBadge: String,
    val available: Boolean,
    val plannedWordCount: Int,
    val units: List<VocabUnit> = emptyList()
) {
    val allWords: List<VocabWord>
        get() = units.flatMap { it.words }
}

data class VocabWordProgress(
    val wordId: String,
    val writeCount: Int = 0,
    val srsLevel: Int = 0, // 0=미학습, 1=학습중(1일), 2=복습(3일), 3=익숙함(7일), 4+=암기완료(14일+)
    val nextReviewAtMillis: Long = 0L,
    val correctCount: Int = 0,
    val attemptCount: Int = 0
) {
    val isMastered: Boolean get() = srsLevel >= 3
    val isStarted: Boolean get() = srsLevel > 0 || writeCount > 0 || attemptCount > 0

    fun isDueForReview(nowMillis: Long): Boolean =
        srsLevel in 1..4 && nextReviewAtMillis > 0L && nowMillis >= nextReviewAtMillis
}

data class VocabPreferences(
    val showFurigana: Boolean = true,
    val showKoreanPronunciation: Boolean = true,
    val traceKanjiDirectly: Boolean = false
)

enum class VocabQuizMode(val koreanTitle: String, val subtitle: String) {
    MEANING("단어 보고 뜻 고르기", "한자·후리가나를 보며 올바른 한국어 뜻을 찾아요"),
    LISTENING("소리 듣고 뜻 고르기", "원어민 발음을 듣고 알맞은 뜻을 골라요"),
    WRITING("뜻·발음 보고 S펜 받아쓰기", "일본어를 가린 채 S펜으로 직접 써보고 정답을 확인해요")
}

data class VocabQuizQuestion(
    val target: VocabWord,
    val choices: List<VocabWord>
)
