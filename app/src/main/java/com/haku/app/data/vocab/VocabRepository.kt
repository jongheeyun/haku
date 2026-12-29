package com.haku.app.data.vocab

import android.content.Context
import com.haku.app.data.KeyValueStorage
import kotlin.random.Random

private class SimpleJsonReader(private val src: String) {
    private var pos = 0

    fun readValue(): Any? {
        skipWhitespace()
        if (pos >= src.length) error("Unexpected end of JSON")
        return when (src[pos]) {
            '{' -> readObject()
            '[' -> readArray()
            '"' -> readString()
            't' -> { expect("true"); true }
            'f' -> { expect("false"); false }
            'n' -> { expect("null"); null }
            else -> readNumber()
        }
    }

    private fun readObject(): Map<String, Any?> {
        pos++ // '{'
        val map = LinkedHashMap<String, Any?>()
        skipWhitespace()
        if (pos < src.length && src[pos] == '}') {
            pos++
            return map
        }
        while (true) {
            skipWhitespace()
            val key = readString()
            skipWhitespace()
            if (pos >= src.length || src[pos] != ':') error("Expected ':' at $pos")
            pos++
            map[key] = readValue()
            skipWhitespace()
            when {
                pos < src.length && src[pos] == ',' -> pos++
                pos < src.length && src[pos] == '}' -> { pos++; return map }
                else -> error("Expected ',' or '}' at $pos")
            }
        }
    }

    private fun readArray(): List<Any?> {
        pos++ // '['
        val list = ArrayList<Any?>()
        skipWhitespace()
        if (pos < src.length && src[pos] == ']') {
            pos++
            return list
        }
        while (true) {
            list.add(readValue())
            skipWhitespace()
            when {
                pos < src.length && src[pos] == ',' -> pos++
                pos < src.length && src[pos] == ']' -> { pos++; return list }
                else -> error("Expected ',' or ']' at $pos")
            }
        }
    }

    private fun readString(): String {
        if (src[pos] != '"') error("Expected '\"' at $pos")
        pos++
        val sb = StringBuilder()
        while (pos < src.length) {
            val c = src[pos++]
            when (c) {
                '"' -> return sb.toString()
                '\\' -> {
                    val esc = src[pos++]
                    when (esc) {
                        '"', '\\', '/' -> sb.append(esc)
                        'b' -> sb.append('\b')
                        'f' -> sb.append('\u000C')
                        'n' -> sb.append('\n')
                        'r' -> sb.append('\r')
                        't' -> sb.append('\t')
                        'u' -> {
                            val hex = src.substring(pos, pos + 4)
                            sb.append(hex.toInt(16).toChar())
                            pos += 4
                        }
                        else -> sb.append(esc)
                    }
                }
                else -> sb.append(c)
            }
        }
        error("Unterminated string")
    }

    private fun readNumber(): Number {
        val start = pos
        if (src[pos] == '-') pos++
        while (pos < src.length && src[pos] in '0'..'9') pos++
        var isDouble = false
        if (pos < src.length && src[pos] == '.') {
            isDouble = true
            pos++
            while (pos < src.length && src[pos] in '0'..'9') pos++
        }
        val text = src.substring(start, pos)
        return if (isDouble) text.toDouble() else text.toLong()
    }

    private fun expect(token: String) {
        if (!src.startsWith(token, pos)) error("Expected $token at $pos")
        pos += token.length
    }

    private fun skipWhitespace() {
        while (pos < src.length && src[pos].isWhitespace()) pos++
    }
}

object VocabJsonParser {

    @Suppress("UNCHECKED_CAST")
    fun parseStep(jsonText: String): VocabStep {
        val root = SimpleJsonReader(jsonText).readValue() as Map<String, Any?>
        val stepId = root["id"] as String
        val unitsList = root["units"] as List<Map<String, Any?>>
        val units = unitsList.map { uObj ->
            val unitId = uObj["id"] as String
            val wordsList = uObj["words"] as List<Map<String, Any?>>
            val words = wordsList.map { wObj ->
                val wordText = wObj["word"] as String
                VocabWord(
                    id = wObj["id"] as String,
                    stepId = stepId,
                    unitId = unitId,
                    word = wordText,
                    furigana = (wObj["furigana"] as? String) ?: wordText,
                    reading = wObj["reading"] as String,
                    koreanPronunciation = wObj["koreanPronunciation"] as String,
                    meaning = wObj["meaning"] as String,
                    partOfSpeech = (wObj["partOfSpeech"] as? String) ?: "명사",
                    exampleJapanese = (wObj["exampleJapanese"] as? String) ?: "",
                    exampleMeaning = (wObj["exampleMeaning"] as? String) ?: "",
                    tip = (wObj["tip"] as? String) ?: ""
                )
            }
            VocabUnit(
                id = unitId,
                stepId = stepId,
                unitNumber = (uObj["unitNumber"] as Number).toInt(),
                title = uObj["title"] as String,
                subtitle = (uObj["subtitle"] as? String) ?: "",
                words = words
            )
        }

        return VocabStep(
            id = stepId,
            stepNumber = (root["stepNumber"] as Number).toInt(),
            title = root["title"] as String,
            subtitle = root["subtitle"] as String,
            targetLevelBadge = root["targetLevelBadge"] as String,
            available = true,
            plannedWordCount = (root["plannedWordCount"] as? Number)?.toInt()
                ?: units.sumOf { it.words.size },
            units = units
        )
    }
}

class VocabRepository(
    loadedSteps: List<VocabStep>
) {
    val steps: List<VocabStep> = loadedSteps + upcomingSteps

    private val wordsById: Map<String, VocabWord> =
        steps.flatMap { it.allWords }.associateBy { it.id }

    private val unitsById: Map<String, VocabUnit> =
        steps.flatMap { it.units }.associateBy { it.id }

    val allAvailableWords: List<VocabWord> =
        loadedSteps.flatMap { it.allWords }

    fun getStep(stepId: String): VocabStep? = steps.find { it.id == stepId }
    fun getUnit(unitId: String): VocabUnit? = unitsById[unitId]
    fun getWord(wordId: String): VocabWord? = wordsById[wordId]

    companion object {
        private val assetFiles = listOf(
            "vocab/step0_kana.json",
            "vocab/step1_starter.json"
        )

        private val upcomingSteps = listOf(
            VocabStep(
                id = "step2",
                stepNumber = 2,
                title = "Step 2 · 초급 기초 완성",
                subtitle = "여행·교통·감정·핵심 표현으로 JLPT N5 완벽 마무리",
                targetLevelBadge = "JLPT N5 · 누적 800",
                available = false,
                plannedWordCount = 450
            ),
            VocabStep(
                id = "step3",
                stepNumber = 3,
                title = "Step 3 · 일상 회화 도약",
                subtitle = "직장·학교·취미·자동사/타동사로 일상 회화 확장",
                targetLevelBadge = "JLPT N4 · 누적 1,500",
                available = false,
                plannedWordCount = 700
            ),
            VocabStep(
                id = "step4",
                stepNumber = 4,
                title = "Step 4 · 실전 중급 & 초6 한자",
                subtitle = "쉬운 기사·만화 독해와 일본 교육한자 1,026자 정복",
                targetLevelBadge = "JLPT N3~N2 · 3,000+",
                available = false,
                plannedWordCount = 1500
            )
        )

        fun fromAssets(context: Context): VocabRepository {
            val steps = assetFiles.map { path ->
                val text = context.assets.open(path).bufferedReader().use { it.readText() }
                VocabJsonParser.parseStep(text)
            }
            return VocabRepository(steps)
        }
    }
}

object VocabSrsScheduler {
    private const val DAY_MS = 24L * 60L * 60L * 1000L

    private val intervalDays = intArrayOf(0, 1, 3, 7, 14, 30)

    fun nextReviewMillis(srsLevel: Int, nowMillis: Long): Long {
        val clamped = srsLevel.coerceIn(0, intervalDays.lastIndex)
        if (clamped == 0) return 0L
        return nowMillis + intervalDays[clamped] * DAY_MS
    }

    fun applyAnswer(
        current: VocabWordProgress,
        isCorrect: Boolean,
        nowMillis: Long
    ): VocabWordProgress {
        val nextSrs = if (isCorrect) {
            (current.srsLevel + 1).coerceAtMost(intervalDays.lastIndex)
        } else {
            1 // Reset to active review bucket
        }
        val nextReview = if (isCorrect) {
            nextReviewMillis(nextSrs, nowMillis)
        } else {
            nowMillis // Due right away for re-study
        }
        return current.copy(
            srsLevel = nextSrs,
            nextReviewAtMillis = nextReview,
            correctCount = current.correctCount + if (isCorrect) 1 else 0,
            attemptCount = current.attemptCount + 1
        )
    }
}

class VocabProgressRepository(
    private val storage: KeyValueStorage
) {
    fun loadAllProgress(words: List<VocabWord>): Map<String, VocabWordProgress> =
        words.associate { it.id to loadWordProgress(it.id) }

    fun loadWordProgress(wordId: String): VocabWordProgress {
        val writeCount = storage.getInt("vw_${wordId}_write", 0)
        val srsLevel = storage.getInt("vw_${wordId}_srs", 0)
        val nextReview = storage.getString("vw_${wordId}_due", "0").toLongOrNull() ?: 0L
        val correct = storage.getInt("vw_${wordId}_ok", 0)
        val attempts = storage.getInt("vw_${wordId}_all", 0)
        return VocabWordProgress(
            wordId = wordId,
            writeCount = writeCount,
            srsLevel = srsLevel,
            nextReviewAtMillis = nextReview,
            correctCount = correct,
            attemptCount = attempts
        )
    }

    private fun saveWordProgress(progress: VocabWordProgress) {
        val id = progress.wordId
        storage.putInt("vw_${id}_write", progress.writeCount)
        storage.putInt("vw_${id}_srs", progress.srsLevel)
        storage.putString("vw_${id}_due", progress.nextReviewAtMillis.toString())
        storage.putInt("vw_${id}_ok", progress.correctCount)
        storage.putInt("vw_${id}_all", progress.attemptCount)
    }

    fun recordWritingPractice(wordId: String, nowMillis: Long): VocabWordProgress {
        val current = loadWordProgress(wordId)
        val nextWrite = current.writeCount + 1
        val nextSrs = when {
            current.srsLevel >= 3 -> current.srsLevel
            nextWrite >= 3 -> maxOf(current.srsLevel, 3)
            else -> maxOf(current.srsLevel, 1)
        }
        val nextDue = if (current.nextReviewAtMillis == 0L || nextSrs > current.srsLevel) {
            VocabSrsScheduler.nextReviewMillis(nextSrs, nowMillis)
        } else {
            current.nextReviewAtMillis
        }
        val updated = current.copy(
            writeCount = nextWrite,
            srsLevel = nextSrs,
            nextReviewAtMillis = nextDue
        )
        saveWordProgress(updated)
        return updated
    }

    fun toggleMastered(wordId: String, nowMillis: Long): VocabWordProgress {
        val current = loadWordProgress(wordId)
        val nextSrs = if (current.isMastered) 1 else 3
        val updated = current.copy(
            srsLevel = nextSrs,
            nextReviewAtMillis = VocabSrsScheduler.nextReviewMillis(nextSrs, nowMillis)
        )
        saveWordProgress(updated)
        return updated
    }

    fun recordQuizAnswer(wordId: String, isCorrect: Boolean, nowMillis: Long): VocabWordProgress {
        val current = loadWordProgress(wordId)
        val updated = VocabSrsScheduler.applyAnswer(current, isCorrect, nowMillis)
        saveWordProgress(updated)
        return updated
    }

    fun loadPreferences(): VocabPreferences = VocabPreferences(
        showFurigana = storage.getBoolean("vocab_show_furigana", true),
        showKoreanPronunciation = storage.getBoolean("vocab_show_korean", true),
        traceKanjiDirectly = storage.getBoolean("vocab_trace_kanji", false)
    )

    fun savePreferences(prefs: VocabPreferences) {
        storage.putBoolean("vocab_show_furigana", prefs.showFurigana)
        storage.putBoolean("vocab_show_korean", prefs.showKoreanPronunciation)
        storage.putBoolean("vocab_trace_kanji", prefs.traceKanjiDirectly)
    }
}

object VocabQuizEngine {
    fun generateQuestions(
        pool: List<VocabWord>,
        distractorSource: List<VocabWord> = pool,
        count: Int = 10,
        random: Random = Random.Default
    ): List<VocabQuizQuestion> {
        if (pool.isEmpty()) return emptyList()
        val effectiveCount = minOf(count, pool.size)
        val targets = pool.shuffled(random).take(effectiveCount)
        return targets.map { target ->
            val distractors = distractorSource
                .filter { it.id != target.id && it.meaning != target.meaning }
                .shuffled(random)
                .distinctBy { it.meaning }
                .take(3)
            VocabQuizQuestion(
                target = target,
                choices = (distractors + target).shuffled(random)
            )
        }
    }
}
