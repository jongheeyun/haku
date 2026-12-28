package com.haku.app.data

enum class KanaScript(val koreanName: String, val subtitle: String) {
    HIRAGANA("히라가나", "일본어 고유어와 문법에 쓰이는 둥근 문자"),
    KATAKANA("가타가나", "외래어와 의성어에 쓰이는 직선적인 문자")
}

enum class KanaCategory(val koreanName: String) {
    SEION("청음 (기본 46자)"),
    DAKUON("탁음 (゛)"),
    HANDAKUON("반탁음 (゜)")
}

data class StrokePoint(val x: Float, val y: Float)

data class GuideStroke(val points: List<StrokePoint>)

data class ExampleWord(
    val japanese: String,
    val koreanReading: String,
    val meaning: String
)

data class KanaCharacter(
    val id: String,
    val symbol: String,
    val script: KanaScript,
    val category: KanaCategory,
    val rowId: String,
    val rowLabel: String,
    val columnIndex: Int, // 0=a, 1=i, 2=u, 3=e, 4=o
    val romaji: String,
    val koreanPronunciation: String,
    val pronunciationTip: String,
    val mnemonic: String,
    val strokeOrderHints: List<String>,
    val guideStrokes: List<GuideStroke>,
    val counterpartSymbol: String,
    val exampleWord: ExampleWord,
    val confusableNote: String? = null
) {
    val strokeCount: Int get() = guideStrokes.size
}

data class KanaLesson(
    val id: String,
    val stepNumber: Int,
    val title: String,
    val subtitle: String,
    val script: KanaScript,
    val category: KanaCategory,
    val characterIds: List<String>
)

data class PracticeWord(
    val id: String,
    val japanese: String,
    val koreanReading: String,
    val meaning: String,
    val script: KanaScript,
    val levelLabel: String,
    val tip: String
)

data class KanaRuleTip(
    val title: String,
    val example: String,
    val description: String
)

enum class LearningStageStatus(val koreanLabel: String) {
    ACTIVE("학습 가능"),
    UPCOMING("준비 중")
}

data class RoadmapStage(
    val id: String,
    val stepNumber: Int,
    val title: String,
    val subtitle: String,
    val details: List<String>,
    val status: LearningStageStatus
)
