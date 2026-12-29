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
import com.haku.app.data.vocab.VocabPreferences
import com.haku.app.data.vocab.VocabProgressRepository
import com.haku.app.data.vocab.VocabRepository
import com.haku.app.data.vocab.VocabStep
import com.haku.app.data.vocab.VocabUnit
import com.haku.app.data.vocab.VocabWord
import com.haku.app.data.vocab.VocabWordProgress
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
    ),
    // Vocabulary state
    val vocabSteps: List<VocabStep> = emptyList(),
    val selectedVocabStepId: String = "step0",
    val vocabProgressMap: Map<String, VocabWordProgress> = emptyMap(),
    val vocabPreferences: VocabPreferences = VocabPreferences()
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

    // Vocabulary helpers
    fun vocabProgressFor(wordId: String): VocabWordProgress =
        vocabProgressMap[wordId] ?: VocabWordProgress(wordId)

    fun unitMasteredCount(unit: VocabUnit): Int =
        unit.words.count { vocabProgressFor(it.id).isMastered }

    fun stepMasteredCount(step: VocabStep): Int =
        step.allWords.count { vocabProgressFor(it.id).isMastered }

    fun stepStartedCount(step: VocabStep): Int =
        step.allWords.count { vocabProgressFor(it.id).isStarted }

    fun dueReviewWords(nowMillis: Long = System.currentTimeMillis()): List<VocabWord> =
        vocabSteps.filter { it.available }
            .flatMap { it.allWords }
            .filter { vocabProgressFor(it.id).isDueForReview(nowMillis) }
}

class HakuViewModel(application: Application) : AndroidViewModel(application) {

    private val storage = SharedPreferencesStorage(application)
    private val progressRepo = LearningProgressRepository(storage)
    private val vocabRepo = VocabRepository.fromAssets(application)
    private val vocabProgressRepo = VocabProgressRepository(storage)
    private val ttsManager = JapaneseTtsManager(application)

    private val _uiState = MutableStateFlow(
        HakuUiState(
            progressMap = progressRepo.loadAllProgress(),
            stylusPreferences = progressRepo.loadStylusPreferences(),
            vocabSteps = vocabRepo.steps,
            vocabProgressMap = vocabProgressRepo.loadAllProgress(vocabRepo.allAvailableWords),
            vocabPreferences = vocabProgressRepo.loadPreferences()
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

    // === Vocabulary actions ===
    fun selectVocabStep(stepId: String) {
        _uiState.update { it.copy(selectedVocabStepId = stepId) }
    }

    fun getVocabStep(stepId: String): VocabStep? = vocabRepo.getStep(stepId)

    fun getVocabUnit(unitId: String): VocabUnit? = vocabRepo.getUnit(unitId)

    fun allAvailableVocabWords(): List<VocabWord> = vocabRepo.allAvailableWords

    fun recordVocabWritePractice(wordId: String) {
        val updated = vocabProgressRepo.recordWritingPractice(wordId, System.currentTimeMillis())
        _uiState.update { state ->
            state.copy(vocabProgressMap = state.vocabProgressMap + (wordId to updated))
        }
    }

    fun toggleVocabMastered(wordId: String) {
        val updated = vocabProgressRepo.toggleMastered(wordId, System.currentTimeMillis())
        _uiState.update { state ->
            state.copy(vocabProgressMap = state.vocabProgressMap + (wordId to updated))
        }
    }

    fun recordVocabQuizAnswer(wordId: String, isCorrect: Boolean) {
        val updated = vocabProgressRepo.recordQuizAnswer(wordId, isCorrect, System.currentTimeMillis())
        _uiState.update { state ->
            state.copy(vocabProgressMap = state.vocabProgressMap + (wordId to updated))
        }
    }

    fun updateVocabPreferences(transform: (VocabPreferences) -> VocabPreferences) {
        val next = transform(_uiState.value.vocabPreferences)
        vocabProgressRepo.savePreferences(next)
        _uiState.update { it.copy(vocabPreferences = next) }
    }

    override fun onCleared() {
        super.onCleared()
        ttsManager.shutdown()
    }
}
