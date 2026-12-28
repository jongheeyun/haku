package com.haku.app.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class KanaRepositoryTest {

    @Test
    fun repositoryContainsAll142HiraganaAndKatakanaCharacters() {
        val hiraganaSeion = KanaRepository.getByScript(KanaScript.HIRAGANA, KanaCategory.SEION)
        val katakanaSeion = KanaRepository.getByScript(KanaScript.KATAKANA, KanaCategory.SEION)
        val hiraganaAll = KanaRepository.getByScript(KanaScript.HIRAGANA)
        val katakanaAll = KanaRepository.getByScript(KanaScript.KATAKANA)

        assertEquals(46, hiraganaSeion.size)
        assertEquals(46, katakanaSeion.size)
        assertEquals(71, hiraganaAll.size) // 46 seion + 20 dakuon + 5 handakuon
        assertEquals(71, katakanaAll.size)
        assertEquals(142, KanaRepository.allCharacters.size)

        // All character IDs must be unique
        val uniqueIds = KanaRepository.allCharacters.map { it.id }.toSet()
        assertEquals(142, uniqueIds.size)
    }

    @Test
    fun everyCharacterHasValidStrokeGuidesAndBeginnerStudyMetadata() {
        for (ch in KanaRepository.allCharacters) {
            assertTrue("${ch.symbol} should have Korean pronunciation", ch.koreanPronunciation.isNotBlank())
            assertTrue("${ch.symbol} should have romaji", ch.romaji.isNotBlank())
            assertTrue("${ch.symbol} should have mnemonic", ch.mnemonic.isNotBlank())
            assertTrue("${ch.symbol} should have stroke hints", ch.strokeOrderHints.isNotEmpty())
            assertTrue("${ch.symbol} should have example word", ch.exampleWord.japanese.isNotBlank())
            assertTrue("${ch.symbol} should have guide strokes", ch.guideStrokes.isNotEmpty())
            assertTrue("${ch.symbol} column index should be 0..4", ch.columnIndex in 0..4)

            for (stroke in ch.guideStrokes) {
                assertTrue("${ch.symbol} stroke must have >= 2 points", stroke.points.size >= 2)
                for (pt in stroke.points) {
                    assertTrue("${ch.symbol} x out of bounds: ${pt.x}", pt.x in 0f..1f)
                    assertTrue("${ch.symbol} y out of bounds: ${pt.y}", pt.y in 0f..1f)
                }
            }
        }
    }

    @Test
    fun lessonsCoverEveryCharacterWithoutInvalidReferences() {
        val coveredIds = mutableSetOf<String>()
        for (lesson in KanaRepository.lessons) {
            assertTrue("Lesson ${lesson.id} must have characters", lesson.characterIds.isNotEmpty())
            for (charId in lesson.characterIds) {
                val found = KanaRepository.getById(charId)
                assertNotNull("Missing character $charId in lesson ${lesson.id}", found)
                assertEquals(lesson.script, found?.script)
                coveredIds.add(charId)
            }
        }
        assertEquals(KanaRepository.allCharacters.size, coveredIds.size)
    }

    @Test
    fun roadmapFollowsPlannedFourStageOrder() {
        assertEquals(4, KanaRepository.learningRoadmap.size)
        assertEquals(LearningStageStatus.ACTIVE, KanaRepository.learningRoadmap[0].status)
        assertTrue(KanaRepository.starterPracticeWords.size >= 20)
    }
}
