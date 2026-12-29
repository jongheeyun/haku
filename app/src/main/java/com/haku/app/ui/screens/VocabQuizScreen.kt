package com.haku.app.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.MenuBook
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Draw
import androidx.compose.material.icons.rounded.Hearing
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.haku.app.core.canvas.CanvasInkController
import com.haku.app.core.canvas.WordPracticeRowCanvas
import com.haku.app.data.vocab.VocabPreferences
import com.haku.app.data.vocab.VocabQuizEngine
import com.haku.app.data.vocab.VocabQuizMode
import com.haku.app.data.vocab.VocabQuizQuestion
import com.haku.app.data.vocab.VocabWord
import com.haku.app.ui.HakuUiState
import com.haku.app.ui.components.FuriganaText

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun VocabQuizScreen(
    title: String,
    pool: List<VocabWord>,
    distractorSource: List<VocabWord>,
    uiState: HakuUiState,
    onBack: () -> Unit,
    onSpeak: (String, Boolean) -> Unit,
    onRecordQuizAnswer: (String, Boolean) -> Unit,
    onUpdateVocabPrefs: ((VocabPreferences) -> VocabPreferences) -> Unit
) {
    var activeMode by remember { mutableStateOf<VocabQuizMode?>(null) }
    var questions by remember { mutableStateOf<List<VocabQuizQuestion>>(emptyList()) }
    var currentIndex by remember { mutableIntStateOf(0) }
    var correctCount by remember { mutableIntStateOf(0) }
    val missedWords = remember { mutableStateListOf<VocabWord>() }
    var finished by remember { mutableStateOf(false) }

    var selectedChoiceId by remember { mutableStateOf<String?>(null) }
    var answerRevealed by remember { mutableStateOf(false) }

    val vocabPrefs = uiState.vocabPreferences

    fun startQuiz(mode: VocabQuizMode) {
        questions = VocabQuizEngine.generateQuestions(
            pool = pool,
            distractorSource = if (distractorSource.size >= 4) distractorSource else pool,
            count = minOf(10, pool.size)
        )
        activeMode = mode
        currentIndex = 0
        correctCount = 0
        missedWords.clear()
        selectedChoiceId = null
        answerRevealed = false
        finished = false
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(activeMode?.koreanTitle ?: title) },
                navigationIcon = {
                    IconButton(onClick = {
                        if (activeMode != null) {
                            activeMode = null
                            finished = false
                        } else {
                            onBack()
                        }
                    }) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "뒤로")
                    }
                },
                actions = {
                    FilterChip(
                        selected = vocabPrefs.showFurigana,
                        onClick = { onUpdateVocabPrefs { it.copy(showFurigana = !it.showFurigana) } },
                        leadingIcon = {
                            Icon(
                                if (vocabPrefs.showFurigana) Icons.Rounded.Visibility else Icons.Rounded.VisibilityOff,
                                contentDescription = null,
                                modifier = Modifier.size(15.dp)
                            )
                        },
                        label = { Text(if (vocabPrefs.showFurigana) "후리가나" else "숨김") },
                        modifier = Modifier.padding(end = 8.dp)
                    )
                }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            if (pool.isEmpty()) {
                Text("출제할 단어가 아직 없어요.", style = MaterialTheme.typography.bodyLarge)
            } else if (activeMode == null) {
                Text(
                    text = "대상 단어 ${pool.size}개 · 최대 ${minOf(10, pool.size)}문제",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = "퀴즈 방식을 선택하세요",
                    style = MaterialTheme.typography.titleMedium
                )
                VocabQuizModeCard(
                    mode = VocabQuizMode.MEANING,
                    icon = Icons.AutoMirrored.Rounded.MenuBook,
                    onClick = { startQuiz(VocabQuizMode.MEANING) }
                )
                VocabQuizModeCard(
                    mode = VocabQuizMode.LISTENING,
                    icon = Icons.Rounded.Hearing,
                    onClick = { startQuiz(VocabQuizMode.LISTENING) }
                )
                VocabQuizModeCard(
                    mode = VocabQuizMode.WRITING,
                    icon = Icons.Rounded.Draw,
                    badge = "S펜 추천",
                    onClick = { startQuiz(VocabQuizMode.WRITING) }
                )
            } else if (finished) {
                Card(
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.55f))
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(22.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text("단어 퀴즈 완료!", style = MaterialTheme.typography.headlineMedium)
                        Text(
                            text = "$correctCount / ${questions.size} 정답",
                            fontSize = 32.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = if (missedWords.isEmpty()) "완벽해요! 맞힌 단어들은 망각곡선 복습 일정에 자동 등록됐어요."
                            else "틀린 단어는 '오늘 복습할 단어'에 바로 담아두었어요.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center
                        )
                    }
                }

                if (missedWords.isNotEmpty()) {
                    Text("틀린 단어 다시 보기", style = MaterialTheme.typography.titleMedium)
                    missedWords.distinctBy { it.id }.forEach { w ->
                        Card(
                            shape = RoundedCornerShape(14.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    FuriganaText(
                                        markup = w.furigana,
                                        showFurigana = true,
                                        baseFontSize = 22.sp,
                                        rubyFontSize = 11.sp
                                    )
                                    Text(
                                        text = "${w.meaning} · [${w.koreanPronunciation}]",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                IconButton(onClick = { onSpeak(w.reading, false) }) {
                                    Icon(Icons.AutoMirrored.Rounded.VolumeUp, contentDescription = "듣기")
                                }
                            }
                        }
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedButton(
                        onClick = { activeMode = null; finished = false },
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(14.dp)
                    ) { Text("모드 선택") }
                    Button(
                        onClick = { startQuiz(activeMode!!) },
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(14.dp)
                    ) { Text("다시 풀기") }
                }
            } else {
                val question = questions[currentIndex]
                val mode = activeMode!!

                LinearProgressIndicator(
                    progress = { (currentIndex + 1).toFloat() / questions.size },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(6.dp)
                        .clip(RoundedCornerShape(999.dp))
                )
                Text(
                    text = "문제 ${currentIndex + 1} / ${questions.size}",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                fun advance(isCorrect: Boolean) {
                    onRecordQuizAnswer(question.target.id, isCorrect)
                    if (isCorrect) correctCount++ else missedWords.add(question.target)
                    if (currentIndex < questions.lastIndex) {
                        currentIndex++
                        selectedChoiceId = null
                        answerRevealed = false
                    } else {
                        finished = true
                    }
                }

                when (mode) {
                    VocabQuizMode.MEANING, VocabQuizMode.LISTENING -> {
                        LaunchedEffect(question.target.id, mode) {
                            if (mode == VocabQuizMode.LISTENING) {
                                onSpeak(question.target.reading, false)
                            }
                        }

                        Card(
                            shape = RoundedCornerShape(20.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.55f))
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(24.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                if (mode == VocabQuizMode.MEANING) {
                                    FuriganaText(
                                        markup = question.target.furigana,
                                        showFurigana = vocabPrefs.showFurigana,
                                        baseFontSize = 40.sp,
                                        rubyFontSize = 14.sp,
                                        horizontalArrangement = Arrangement.Center
                                    )
                                    Text(
                                        text = "알맞은 한국어 뜻을 골라보세요",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                } else {
                                    FilledTonalButton(
                                        onClick = { onSpeak(question.target.reading, false) },
                                        shape = RoundedCornerShape(16.dp)
                                    ) {
                                        Icon(Icons.AutoMirrored.Rounded.VolumeUp, contentDescription = null, modifier = Modifier.size(24.dp))
                                        Spacer(Modifier.width(8.dp))
                                        Text("단어 발음 다시 듣기", fontSize = 16.sp)
                                    }
                                    Text(
                                        text = "들리는 일본어 단어의 뜻을 골라보세요",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }

                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            question.choices.forEach { choice ->
                                val picked = selectedChoiceId == choice.id
                                val isTarget = choice.id == question.target.id
                                val bg = when {
                                    selectedChoiceId == null -> MaterialTheme.colorScheme.surface
                                    isTarget -> MaterialTheme.colorScheme.tertiaryContainer
                                    picked -> MaterialTheme.colorScheme.errorContainer
                                    else -> MaterialTheme.colorScheme.surface
                                }
                                Card(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable(enabled = selectedChoiceId == null) {
                                            selectedChoiceId = choice.id
                                            onSpeak(question.target.reading, false)
                                        },
                                    shape = RoundedCornerShape(14.dp),
                                    colors = CardDefaults.cardColors(containerColor = bg),
                                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.55f))
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(horizontal = 16.dp, vertical = 15.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = choice.meaning,
                                            style = MaterialTheme.typography.titleMedium
                                        )
                                        if (selectedChoiceId != null) {
                                            Text(
                                                text = "${choice.word} (${choice.reading})",
                                                style = MaterialTheme.typography.labelMedium,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        if (selectedChoiceId != null) {
                            val ok = selectedChoiceId == question.target.id
                            Button(
                                onClick = { advance(ok) },
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(14.dp)
                            ) {
                                Text(if (ok) "정답이에요! 다음 문제 →" else "정답: ${question.target.word} (${question.target.reading}) · 다음 →")
                            }
                        }
                    }

                    VocabQuizMode.WRITING -> {
                        val inkController = remember(question.target.id, currentIndex) { CanvasInkController() }
                        var strokeVersion by remember(question.target.id, currentIndex) { mutableIntStateOf(0) }
                        val cellCount = maxOf(4, question.target.reading.length.coerceAtMost(6))
                        val blankCells = remember(cellCount) { List(cellCount) { "" } }

                        LaunchedEffect(question.target.id, currentIndex) {
                            onSpeak(question.target.reading, false)
                        }

                        Card(
                            shape = RoundedCornerShape(18.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.55f))
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(16.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "뜻과 발음을 듣고 S펜으로 써보세요",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                    Text(
                                        text = question.target.meaning,
                                        fontSize = 26.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                    if (vocabPrefs.showKoreanPronunciation) {
                                        Text(
                                            text = "힌트: [${question.target.koreanPronunciation}]",
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                                IconButton(onClick = { onSpeak(question.target.reading, false) }) {
                                    Icon(Icons.AutoMirrored.Rounded.VolumeUp, contentDescription = "발음 듣기")
                                }
                            }
                        }

                        WordPracticeRowCanvas(
                            cells = blankCells,
                            guideOpacity = 0f,
                            preferences = uiState.stylusPreferences,
                            controller = inkController,
                            strokeVersion = strokeVersion,
                            onInkChanged = { strokeVersion++ },
                            rowHeight = 128.dp
                        )

                        if (!answerRevealed) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                OutlinedButton(
                                    onClick = { inkController.clear(); strokeVersion++ },
                                    shape = RoundedCornerShape(14.dp)
                                ) {
                                    Icon(Icons.Rounded.DeleteOutline, contentDescription = "지우기")
                                    Spacer(Modifier.width(4.dp))
                                    Text("지우기")
                                }
                                Button(
                                    onClick = { answerRevealed = true },
                                    modifier = Modifier.weight(1f),
                                    shape = RoundedCornerShape(14.dp)
                                ) {
                                    Icon(Icons.Rounded.Visibility, contentDescription = null)
                                    Spacer(Modifier.width(6.dp))
                                    Text("정답 확인하기")
                                }
                            }
                        } else {
                            Card(
                                shape = RoundedCornerShape(16.dp),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f))
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(14.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Text("정답", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
                                    FuriganaText(
                                        markup = question.target.furigana,
                                        showFurigana = true,
                                        baseFontSize = 34.sp,
                                        rubyFontSize = 13.sp,
                                        horizontalArrangement = Arrangement.Center
                                    )
                                    Text(
                                        text = "읽기: ${question.target.reading} [${question.target.koreanPronunciation}]",
                                        style = MaterialTheme.typography.bodyMedium
                                    )
                                }
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                OutlinedButton(
                                    onClick = { advance(false) },
                                    modifier = Modifier.weight(1f),
                                    shape = RoundedCornerShape(14.dp)
                                ) {
                                    Icon(Icons.Rounded.Close, contentDescription = null)
                                    Spacer(Modifier.width(4.dp))
                                    Text("다시 복습")
                                }
                                Button(
                                    onClick = { advance(true) },
                                    modifier = Modifier.weight(1f),
                                    shape = RoundedCornerShape(14.dp)
                                ) {
                                    Icon(Icons.Rounded.CheckCircle, contentDescription = null)
                                    Spacer(Modifier.width(4.dp))
                                    Text("맞았어요!")
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun VocabQuizModeCard(
    mode: VocabQuizMode,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    badge: String? = null,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.55f))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.primaryContainer,
                modifier = Modifier.size(48.dp)
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onPrimaryContainer,
                    modifier = Modifier.padding(12.dp)
                )
            }
            Spacer(Modifier.width(14.dp))
            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(mode.koreanTitle, style = MaterialTheme.typography.titleMedium)
                    if (badge != null) {
                        Surface(
                            shape = RoundedCornerShape(999.dp),
                            color = MaterialTheme.colorScheme.primary
                        ) {
                            Text(
                                text = badge,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                                fontSize = 10.sp,
                                color = MaterialTheme.colorScheme.onPrimary,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
                Spacer(Modifier.height(2.dp))
                Text(
                    text = mode.subtitle,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}
