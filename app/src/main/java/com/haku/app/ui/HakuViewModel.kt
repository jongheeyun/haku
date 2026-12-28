package com.haku.app.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.haku.app.core.audio.JapaneseTtsManager
import com.haku.app.core.audio.TtsStatus
import com.haku.app.data.CharacterProgress
import com.haku.app.data.KanaCategory
import com.haku.app.data.KanaCharacter
import com.haku.app.data.KanaLesson
import com.haku.app.data.KanaRepository
import com.haku.app.data.KanaScript
import com.haku.app.data.LearningProgressRepository
import com.haku.app.data.PracticeWord
import com.haku.app.data.SharedPreferencesStorage
import com.haku.app.data.StylusPreferences
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class NotebookTarget(
    val japanese: String,
    val koreanReading: String,
    val meaning: String,
    val tip: String = ""
)

data class HakuUiState(
    val selectedScript: KanaScript = KanaScript.HIRAGANA,
    val progressMap: Map<String, CharacterProgress> = emptyMap(),
    val stylusPreferences: StylusPreferences = StylusPreferences(),
    val ttsStatus: TtsStatus = TtsStatus.INITIALIZING,
    val stylusDetectedBanner: Boolean = false,
    val notebookTarget: NotebookTarget = NotebookTarget(
        japanese = "あい",
        koreanReading = "아이",
        meaning = "사랑",
        tip = "あ(아) + い(이) 두 글자만 배워도 바로 쓸 수 있는 단어예요!"
    )
) {
    fun progressFor(id: String): CharacterProgress =
        progressMap[id] ?: CharacterProgress(id)

    fun masteredCount(script: KanaScript, category: KanaCategory? = KanaCategory.SEION): Int =
        KanaRepository.getByScript(script, category).count { progressFor(it.id).mastered }

    fun totalCount(script: KanaScript, category: KanaCategory? = KanaCategory.SEION): Int =
        KanaRepository.getByScript(script, category).size

    fun lessonMasteredCount(lesson: KanaLesson): Int =
        lesson.characterIds.count { progressFor(it).mastered }

    fun nextRecommendedCharacter(script: KanaScript): KanaCharacter {
        val seion = KanaRepository.getByScript(script, KanaCategory.SEION)
        return seion.firstOrNull { !progressFor(it.id).mastered }
            ?: KanaRepository.getByScript(script).firstOrNull { !progressFor(it.id).mastered }
            ?: seion.first()
    }
}

class HakuViewModel(application: Application) : AndroidViewModel(application) {

    private val progressRepo = LearningProgressRepository(SharedPreferencesStorage(application))
    private val ttsManager = JapaneseTtsManager(application)

    private val _uiState = MutableStateFlow(
        HakuUiState(
            progressMap = progressRepo.loadAllProgress(),
            stylusPreferences = progressRepo.loadStylusPreferences()
        )
    )
    val uiState: StateFlow<HakuUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            ttsManager.status.collect { status ->
                _uiState.update { it.copy(ttsStatus = status) }
            }
        }
    }

    fun selectScript(script: KanaScript) {
        _uiState.update { it.copy(selectedScript = script) }
    }

    fun speak(japaneseText: String, slow: Boolean = false) {
        ttsManager.speak(japaneseText, slow = slow)
    }

    fun recordWritingPractice(characterId: String) {
        val updated = progressRepo.recordWritingPractice(characterId)
        _uiState.update { state ->
            state.copy(progressMap = state.progressMap + (characterId to updated))
        }
    }

    fun toggleMastered(characterId: String) {
        val current = _uiState.value.progressFor(characterId)
        val updated = progressRepo.setMastered(characterId, !current.mastered)
        _uiState.update { state ->
            state.copy(progressMap = state.progressMap + (characterId to updated))
        }
    }

    fun recordQuizResult(characterId: String, isCorrect: Boolean) {
        val updated = progressRepo.recordQuizResult(characterId, isCorrect)
        _uiState.update { state ->
            state.copy(progressMap = state.progressMap + (characterId to updated))
        }
    }

    fun updateStylusPreferences(transform: (StylusPreferences) -> StylusPreferences) {
        val next = transform(_uiState.value.stylusPreferences)
        progressRepo.saveStylusPreferences(next)
        _uiState.update { it.copy(stylusPreferences = next) }
    }

    fun onStylusDetected() {
        _uiState.update { it.copy(stylusDetectedBanner = true) }
    }

    fun selectNotebookWord(word: PracticeWord) {
        _uiState.update {
            it.copy(
                notebookTarget = NotebookTarget(
                    japanese = word.japanese,
                    koreanReading = word.koreanReading,
                    meaning = word.meaning,
                    tip = word.tip
                )
            )
        }
    }

    fun setCustomNotebookTarget(japanese: String, koreanReading: String = "", meaning: String = "", tip: String = "") {
        val trimmed = japanese.trim()
        if (trimmed.isEmpty()) return
        _uiState.update {
            it.copy(
                notebookTarget = NotebookTarget(
                    japanese = trimmed,
                    koreanReading = koreanReading,
                    meaning = meaning,
                    tip = tip
                )
            )
        }
    }

    override fun onCleared() {
        super.onCleared()
        ttsManager.shutdown()
    }
}
