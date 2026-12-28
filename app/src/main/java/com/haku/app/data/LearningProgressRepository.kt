package com.haku.app.data

import android.content.Context
import android.content.SharedPreferences

enum class GridStyle(val koreanLabel: String) {
    CROSSHAIR("십자 원고지"),
    DOTTED_QUAD("점선 4분할"),
    BLANK("백지")
}

enum class InkPalette(val koreanLabel: String, val colorHex: Long) {
    SUMI("먹색", 0xFF1C1B1F),
    INDIGO("남색", 0xFF23395B),
    VERMILION("주홍", 0xFFC84B31),
    FOREST("청록", 0xFF1F5E5B)
}

data class CharacterProgress(
    val characterId: String,
    val practiceCount: Int = 0,
    val mastered: Boolean = false,
    val quizCorrect: Int = 0,
    val quizAttempts: Int = 0
)

data class StylusPreferences(
    val palmRejectionEnabled: Boolean = false,
    val inkPalette: InkPalette = InkPalette.SUMI,
    val strokeThickness: Float = 1.0f, // 0.6f..1.8f multiplier
    val guideOpacity: Float = 0.22f, // 0f (hidden) .. 0.45f
    val gridStyle: GridStyle = GridStyle.CROSSHAIR,
    val showStrokeNumbers: Boolean = true
)

interface KeyValueStorage {
    fun getInt(key: String, default: Int): Int
    fun putInt(key: String, value: Int)
    fun getBoolean(key: String, default: Boolean): Boolean
    fun putBoolean(key: String, value: Boolean)
    fun getFloat(key: String, default: Float): Float
    fun putFloat(key: String, value: Float)
    fun getString(key: String, default: String): String
    fun putString(key: String, value: String)
}

class SharedPreferencesStorage(context: Context) : KeyValueStorage {
    private val prefs: SharedPreferences =
        context.getSharedPreferences("haku_learning_progress", Context.MODE_PRIVATE)

    override fun getInt(key: String, default: Int): Int = prefs.getInt(key, default)
    override fun putInt(key: String, value: Int) {
        prefs.edit().putInt(key, value).apply()
    }

    override fun getBoolean(key: String, default: Boolean): Boolean = prefs.getBoolean(key, default)
    override fun putBoolean(key: String, value: Boolean) {
        prefs.edit().putBoolean(key, value).apply()
    }

    override fun getFloat(key: String, default: Float): Float = prefs.getFloat(key, default)
    override fun putFloat(key: String, value: Float) {
        prefs.edit().putFloat(key, value).apply()
    }

    override fun getString(key: String, default: String): String =
        prefs.getString(key, default) ?: default

    override fun putString(key: String, value: String) {
        prefs.edit().putString(key, value).apply()
    }
}

class LearningProgressRepository(
    private val storage: KeyValueStorage
) {
    fun loadAllProgress(): Map<String, CharacterProgress> {
        return KanaRepository.allCharacters.associate { ch ->
            ch.id to loadCharacterProgress(ch.id)
        }
    }

    fun loadCharacterProgress(characterId: String): CharacterProgress {
        val practice = storage.getInt("p_${characterId}_count", 0)
        val mastered = storage.getBoolean("p_${characterId}_mastered", false)
        val correct = storage.getInt("p_${characterId}_q_ok", 0)
        val attempts = storage.getInt("p_${characterId}_q_all", 0)
        return CharacterProgress(
            characterId = characterId,
            practiceCount = practice,
            mastered = mastered,
            quizCorrect = correct,
            quizAttempts = attempts
        )
    }

    fun recordWritingPractice(characterId: String): CharacterProgress {
        val current = loadCharacterProgress(characterId)
        val nextCount = current.practiceCount + 1
        // Automatically mark mastered after 3 guided tracing practices (user can also toggle manually)
        val nextMastered = current.mastered || nextCount >= 3
        storage.putInt("p_${characterId}_count", nextCount)
        storage.putBoolean("p_${characterId}_mastered", nextMastered)
        return current.copy(practiceCount = nextCount, mastered = nextMastered)
    }

    fun setMastered(characterId: String, mastered: Boolean): CharacterProgress {
        val current = loadCharacterProgress(characterId)
        storage.putBoolean("p_${characterId}_mastered", mastered)
        return current.copy(mastered = mastered)
    }

    fun recordQuizResult(characterId: String, isCorrect: Boolean): CharacterProgress {
        val current = loadCharacterProgress(characterId)
        val nextCorrect = current.quizCorrect + if (isCorrect) 1 else 0
        val nextAttempts = current.quizAttempts + 1
        val nextMastered = current.mastered || (isCorrect && current.practiceCount >= 1)
        storage.putInt("p_${characterId}_q_ok", nextCorrect)
        storage.putInt("p_${characterId}_q_all", nextAttempts)
        storage.putBoolean("p_${characterId}_mastered", nextMastered)
        return current.copy(
            quizCorrect = nextCorrect,
            quizAttempts = nextAttempts,
            mastered = nextMastered
        )
    }

    fun loadStylusPreferences(): StylusPreferences {
        val palmRejection = storage.getBoolean("stylus_palm_rejection", false)
        val paletteName = storage.getString("stylus_ink_palette", InkPalette.SUMI.name)
        val thickness = storage.getFloat("stylus_thickness", 1.0f).coerceIn(0.6f, 1.8f)
        val opacity = storage.getFloat("stylus_guide_opacity", 0.22f).coerceIn(0f, 0.45f)
        val gridName = storage.getString("stylus_grid_style", GridStyle.CROSSHAIR.name)
        val showNumbers = storage.getBoolean("stylus_show_numbers", true)
        return StylusPreferences(
            palmRejectionEnabled = palmRejection,
            inkPalette = InkPalette.entries.find { it.name == paletteName } ?: InkPalette.SUMI,
            strokeThickness = thickness,
            guideOpacity = opacity,
            gridStyle = GridStyle.entries.find { it.name == gridName } ?: GridStyle.CROSSHAIR,
            showStrokeNumbers = showNumbers
        )
    }

    fun saveStylusPreferences(prefs: StylusPreferences) {
        storage.putBoolean("stylus_palm_rejection", prefs.palmRejectionEnabled)
        storage.putString("stylus_ink_palette", prefs.inkPalette.name)
        storage.putFloat("stylus_thickness", prefs.strokeThickness)
        storage.putFloat("stylus_guide_opacity", prefs.guideOpacity)
        storage.putString("stylus_grid_style", prefs.gridStyle.name)
        storage.putBoolean("stylus_show_numbers", prefs.showStrokeNumbers)
    }
}
