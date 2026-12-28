package com.haku.app.data

import kotlin.random.Random

enum class QuizMode(val koreanTitle: String, val subtitle: String) {
    READING("문자 보고 발음 고르기", "히라가나·가타가나를 보고 올바른 한글 발음을 찾아요"),
    LISTENING("소리 듣고 문자 고르기", "원어민 발음을 듣고 알맞은 문자를 선택해요"),
    WRITING("발음 보고 S펜으로 쓰기", "글자를 보지 않고 S펜으로 직접 써본 뒤 정답과 비교해요")
}

data class QuizQuestion(
    val target: KanaCharacter,
    val choices: List<KanaCharacter>
)

object QuizEngine {

    fun generateQuestions(
        pool: List<KanaCharacter>,
        count: Int = 10,
        random: Random = Random.Default
    ): List<QuizQuestion> {
        if (pool.isEmpty()) return emptyList()
        val effectiveCount = minOf(count, pool.size)
        val targets = pool.shuffled(random).take(effectiveCount)
        return targets.map { target ->
            val distractors = pool
                .filter { it.id != target.id && it.koreanPronunciation != target.koreanPronunciation }
                .shuffled(random)
                .distinctBy { it.koreanPronunciation }
                .take(3)
            val choices = (distractors + target).shuffled(random)
            QuizQuestion(target = target, choices = choices)
        }
    }
}
