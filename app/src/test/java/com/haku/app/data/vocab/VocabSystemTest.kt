package com.haku.app.data.vocab

import com.haku.app.data.KeyValueStorage
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File
import kotlin.random.Random

private class VocabMemoryStorage : KeyValueStorage {
    private val ints = mutableMapOf<String, Int>()
    private val bools = mutableMapOf<String, Boolean>()
    private val floats = mutableMapOf<String, Float>()
    private val strings = mutableMapOf<String, String>()

    override fun getInt(key: String, default: Int): Int = ints[key] ?: default
    override fun putInt(key: String, value: Int) { ints[key] = value }
    override fun getBoolean(key: String, default: Boolean): Boolean = bools[key] ?: default
    override fun putBoolean(key: String, value: Boolean) { bools[key] = value }
    override fun getFloat(key: String, default: Float): Float = floats[key] ?: default
    override fun putFloat(key: String, value: Float) { floats[key] = value }
    override fun getString(key: String, default: String): String = strings[key] ?: default
    override fun putString(key: String, value: String) { strings[key] = value }
}

class VocabSystemTest {

    private fun readAsset(relativePath: String): String {
        val candidates = listOf(
            File("src/main/assets/$relativePath"),
            File("app/src/main/assets/$relativePath")
        )
        val file = candidates.firstOrNull { it.exists() }
            ?: error("Asset file not found: $relativePath (cwd=${File(".").absolutePath})")
        return file.readText(Charsets.UTF_8)
    }

    @Test
    fun furiganaParserHandlesKanjiPrefixesSuffixesAndJukujikun() {
        assertEquals(
            listOf(RubySegment("食", "た"), RubySegment("べる", null)),
            FuriganaParser.parse("食[た]べる")
        )
        assertEquals(
            listOf(RubySegment("お", null), RubySegment("金", "かね")),
            FuriganaParser.parse("お金[かね]")
        )
        assertEquals(
            listOf(RubySegment("朝", "あさ"), RubySegment("ご", null), RubySegment("飯", "はん")),
            FuriganaParser.parse("朝[あさ]ご飯[はん]")
        )
        assertEquals(
            listOf(RubySegment("今日", "きょう")),
            FuriganaParser.parse("今日[きょう]")
        )
        assertEquals("朝ご飯", FuriganaParser.toPlainText("朝[あさ]ご飯[はん]"))
    }

    @Test
    fun step0AndStep1AssetsContain350ValidWordsWithCleanRubyMarkup() {
        val step0 = VocabJsonParser.parseStep(readAsset("vocab/step0_kana.json"))
        val step1 = VocabJsonParser.parseStep(readAsset("vocab/step1_starter.json"))

        assertEquals(10, step0.units.size)
        assertEquals(100, step0.allWords.size)
        assertEquals(25, step1.units.size)
        assertEquals(250, step1.allWords.size)

        val allWords = step0.allWords + step1.allWords
        assertEquals(350, allWords.map { it.id }.toSet().size)

        // Step 0 must contain zero Kanji
        for (w in step0.allWords) {
            assertFalse("Step 0 word should not have Kanji: ${w.word}", w.hasKanji)
            assertTrue(w.reading.isNotBlank())
            assertTrue(w.meaning.isNotBlank())
        }

        // Every word across Step 0 & Step 1 must parse cleanly back to display text
        for (w in allWords) {
            val plain = FuriganaParser.toPlainText(w.furigana)
            assertEquals("Furigana mismatch for ${w.id}", w.word, plain)
            assertFalse("Unparsed bracket in ${w.id}", plain.contains('[') || plain.contains(']'))

            val exPlain = FuriganaParser.toPlainText(w.exampleJapanese)
            assertFalse("Unparsed bracket in example ${w.id}", exPlain.contains('[') || exPlain.contains(']'))
        }
    }

    @Test
    fun srsSchedulerAndVocabProgressRepositoryPersistStateProperly() {
        val repo = VocabProgressRepository(VocabMemoryStorage())
        val dayMs = 24L * 60L * 60L * 1000L
        val t0 = 1_700_000_000_000L

        // Writing practice 3 times reaches mastered level (srsLevel >= 3)
        repo.recordWritingPractice("v1_01_01", t0)
        repo.recordWritingPractice("v1_01_01", t0)
        val afterThree = repo.recordWritingPractice("v1_01_01", t0)
        assertEquals(3, afterThree.writeCount)
        assertTrue(afterThree.isMastered)

        // Wrong quiz answer resets to level 1 and makes it immediately due
        val afterWrong = repo.recordQuizAnswer("v1_01_01", isCorrect = false, nowMillis = t0)
        assertEquals(1, afterWrong.srsLevel)
        assertFalse(afterWrong.isMastered)
        assertTrue(afterWrong.isDueForReview(t0))

        // Correct quiz answer advances to level 2 (3-day interval)
        val afterRight = repo.recordQuizAnswer("v1_01_01", isCorrect = true, nowMillis = t0)
        assertEquals(2, afterRight.srsLevel)
        assertFalse(afterRight.isDueForReview(t0 + dayMs))
        assertTrue(afterRight.isDueForReview(t0 + 3 * dayMs))

        // Furigana toggle preference persistence
        val customPrefs = VocabPreferences(
            showFurigana = false,
            showKoreanPronunciation = false,
            traceKanjiDirectly = true
        )
        repo.savePreferences(customPrefs)
        assertEquals(customPrefs, repo.loadPreferences())
    }

    @Test
    fun vocabQuizEngineGeneratesDistinctChoicesWithTarget() {
        val step1 = VocabJsonParser.parseStep(readAsset("vocab/step1_starter.json"))
        val questions = VocabQuizEngine.generateQuestions(
            pool = step1.units.first().words,
            distractorSource = step1.allWords,
            count = 10,
            random = Random(7)
        )
        assertEquals(10, questions.size)
        for (q in questions) {
            assertEquals(4, q.choices.size)
            assertTrue(q.choices.any { it.id == q.target.id })
            assertEquals(4, q.choices.map { it.meaning }.toSet().size)
        }
    }
}
