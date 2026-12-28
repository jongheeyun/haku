package com.haku.app.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.random.Random

private class InMemoryStorage : KeyValueStorage {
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

class ProgressAndQuizTest {

    @Test
    fun writingPracticeAutoMasteryAndPreferencesPersist() {
        val repo = LearningProgressRepository(InMemoryStorage())
        val p1 = repo.recordWritingPractice("h_a")
        assertEquals(1, p1.practiceCount)
        assertFalse(p1.mastered)

        repo.recordWritingPractice("h_a")
        val p3 = repo.recordWritingPractice("h_a")
        assertEquals(3, p3.practiceCount)
        assertTrue(p3.mastered)

        val toggled = repo.setMastered("h_a", false)
        assertFalse(toggled.mastered)

        val customPrefs = StylusPreferences(
            palmRejectionEnabled = true,
            inkPalette = InkPalette.INDIGO,
            strokeThickness = 1.4f,
            guideOpacity = 0.1f,
            gridStyle = GridStyle.DOTTED_QUAD,
            showStrokeNumbers = false
        )
        repo.saveStylusPreferences(customPrefs)
        assertEquals(customPrefs, repo.loadStylusPreferences())
    }

    @Test
    fun quizEngineGeneratesUniqueChoicesContainingTarget() {
        val pool = KanaRepository.getByScript(KanaScript.HIRAGANA, KanaCategory.SEION)
        val questions = QuizEngine.generateQuestions(pool, count = 8, random = Random(42))

        assertEquals(8, questions.size)
        for (q in questions) {
            assertEquals(4, q.choices.size)
            assertTrue(q.choices.any { it.id == q.target.id })
            assertEquals(4, q.choices.map { it.koreanPronunciation }.toSet().size)
        }
    }
}
