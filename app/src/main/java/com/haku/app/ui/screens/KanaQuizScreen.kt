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
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Draw
import androidx.compose.material.icons.rounded.Hearing
import androidx.compose.material.icons.automirrored.rounded.MenuBook
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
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
import com.haku.app.core.canvas.CharacterTracingCanvas
import com.haku.app.data.KanaCategory
import com.haku.app.data.KanaCharacter
import com.haku.app.data.KanaRepository
import com.haku.app.data.KanaScript
import com.haku.app.data.QuizEngine
import com.haku.app.data.QuizMode
import com.haku.app.data.QuizQuestion
import com.haku.app.ui.HakuUiState

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun KanaQuizScreen(
    uiState: HakuUiState,
    onBack: () -> Unit,
    onSpeak: (String, Boolean) -> Unit,
    onRecordQuizResult: (String, Boolean) -> Unit,
    onOpenCharacterPractice: (KanaCharacter) -> Unit
) {
    var selectedScript by remember { mutableStateOf(uiState.selectedScript) }
    var includeDakuten by remember { mutableStateOf(false) }
    var activeMode by remember { mutableStateOf<QuizMode?>(null) }
    var questions by remember { mutableStateOf<List<QuizQuestion>>(emptyList()) }
    var currentIndex by remember { mutableIntStateOf(0) }
    var correctCount by remember { mutableIntStateOf(0) }
    val missedCharacters = remember { mutableStateListOf<KanaCharacter>() }
    var finished by remember { mutableStateOf(false) }

    // Per-question state
    var selectedChoiceId by remember { mutableStateOf<String?>(null) }
    var answerRevealed by remember { mutableStateOf(false) }

    fun startQuiz(mode: QuizMode) {
        val pool = KanaRepository.getByScript(
            script = selectedScript,
            category = if (includeDakuten) null else KanaCategory.SEION
        )
        questions = QuizEngine.generateQuestions(pool, count = 8)
        activeMode = mode
        currentIndex = 0
        correctCount = 0
        missedCharacters.clear()
        selectedChoiceId = null
        answerRevealed = false
        finished = false
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(activeMode?.koreanTitle ?: "문자 복습 퀴즈") },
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
            if (activeMode == null) {
                // Setup Screen
                Text(
                    text = "퀴즈 범위 선택",
                    style = MaterialTheme.typography.titleMedium
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    KanaScript.entries.forEach { script ->
                        FilterChip(
                            selected = selectedScript == script,
                            onClick = { selectedScript = script },
                            label = { Text(script.koreanName) }
                        )
                    }
                    FilterChip(
                        selected = includeDakuten,
                        onClick = { includeDakuten = !includeDakuten },
                        label = { Text("탁음·반탁음 포함") }
                    )
                }

                Spacer(Modifier.height(4.dp))
                Text(
                    text = "연습 방식을 골라보세요 (8문제)",
                    style = MaterialTheme.typography.titleMedium
                )

                QuizModeCard(
                    mode = QuizMode.READING,
                    icon = Icons.AutoMirrored.Rounded.MenuBook,
                    onClick = { startQuiz(QuizMode.READING) }
                )
                QuizModeCard(
                    mode = QuizMode.LISTENING,
                    icon = Icons.Rounded.Hearing,
                    onClick = { startQuiz(QuizMode.LISTENING) }
                )
                QuizModeCard(
                    mode = QuizMode.WRITING,
                    icon = Icons.Rounded.Draw,
                    badge = "S펜 추천",
                    onClick = { startQuiz(QuizMode.WRITING) }
                )
            } else if (finished) {
                // Results Summary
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
                        Text("퀴즈 완료!", style = MaterialTheme.typography.headlineMedium)
                        Text(
                            text = "$correctCount / ${questions.size} 정답",
                            fontSize = 32.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = if (missedCharacters.isEmpty()) "완벽해요! 모든 문자를 정확히 기억하고 있어요."
                            else "헷갈린 문자를 눌러 S펜으로 한 번 더 써보세요.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center
                        )
                    }
                }

                if (missedCharacters.isNotEmpty()) {
                    Text("다시 연습할 문자", style = MaterialTheme.typography.titleMedium)
                    missedCharacters.distinctBy { it.id }.forEach { ch ->
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onOpenCharacterPractice(ch) },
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
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(ch.symbol, fontSize = 28.sp, fontWeight = FontWeight.Bold)
                                    Spacer(Modifier.width(12.dp))
                                    Column {
                                        Text("${ch.koreanPronunciation} [${ch.romaji}]", fontWeight = FontWeight.SemiBold)
                                        Text(ch.mnemonic, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1)
                                    }
                                }
                                Text("쓰기 연습 →", color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.SemiBold)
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
                    ) {
                        Text("모드 선택")
                    }
                    Button(
                        onClick = { startQuiz(activeMode!!) },
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Text("한 번 더 풀기")
                    }
                }
            } else {
                // Active Question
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

                fun advanceAfterResult(isCorrect: Boolean) {
                    onRecordQuizResult(question.target.id, isCorrect)
                    if (isCorrect) correctCount++ else missedCharacters.add(question.target)
                    if (currentIndex < questions.lastIndex) {
                        currentIndex++
                        selectedChoiceId = null
                        answerRevealed = false
                    } else {
                        finished = true
                    }
                }

                when (mode) {
                    QuizMode.READING, QuizMode.LISTENING -> {
                        LaunchedEffect(question.target.id, mode) {
                            if (mode == QuizMode.LISTENING) {
                                onSpeak(question.target.symbol, false)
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
                                    .padding(28.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                if (mode == QuizMode.READING) {
                                    Text(
                                        text = question.target.symbol,
                                        fontSize = 84.sp,
                                        fontWeight = FontWeight.Medium
                                    )
                                    Text(
                                        text = "이 문자의 발음은 무엇일까요?",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                } else {
                                    FilledTonalButton(
                                        onClick = { onSpeak(question.target.symbol, false) },
                                        shape = RoundedCornerShape(16.dp)
                                    ) {
                                        Icon(Icons.AutoMirrored.Rounded.VolumeUp, contentDescription = null, modifier = Modifier.size(26.dp))
                                        Spacer(Modifier.width(8.dp))
                                        Text("발음 다시 듣기", fontSize = 16.sp)
                                    }
                                    Text(
                                        text = "들리는 소리에 맞는 문자를 고르세요",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }

                        // 4 Choices (2x2 Grid)
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            question.choices.chunked(2).forEach { pair ->
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    pair.forEach { choice ->
                                        val isPicked = selectedChoiceId == choice.id
                                        val isTarget = choice.id == question.target.id
                                        val bgColor = when {
                                            selectedChoiceId == null -> MaterialTheme.colorScheme.surface
                                            isTarget -> MaterialTheme.colorScheme.tertiaryContainer
                                            isPicked -> MaterialTheme.colorScheme.errorContainer
                                            else -> MaterialTheme.colorScheme.surface
                                        }
                                        Card(
                                            modifier = Modifier
                                                .weight(1f)
                                                .clickable(enabled = selectedChoiceId == null) {
                                                    selectedChoiceId = choice.id
                                                    onSpeak(question.target.symbol, false)
                                                },
                                            shape = RoundedCornerShape(16.dp),
                                            colors = CardDefaults.cardColors(containerColor = bgColor),
                                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.6f))
                                        ) {
                                            Column(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .padding(vertical = 20.dp),
                                                horizontalAlignment = Alignment.CenterHorizontally
                                            ) {
                                                if (mode == QuizMode.READING) {
                                                    Text(
                                                        text = choice.koreanPronunciation.substringBefore(" "),
                                                        fontSize = 24.sp,
                                                        fontWeight = FontWeight.Bold
                                                    )
                                                    Text(
                                                        text = "[${choice.romaji}]",
                                                        style = MaterialTheme.typography.labelMedium,
                                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                                    )
                                                } else {
                                                    Text(
                                                        text = choice.symbol,
                                                        fontSize = 36.sp,
                                                        fontWeight = FontWeight.Medium
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        if (selectedChoiceId != null) {
                            val correct = selectedChoiceId == question.target.id
                            Button(
                                onClick = { advanceAfterResult(correct) },
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(14.dp)
                            ) {
                                Text(if (correct) "정답이에요! 다음 문제 →" else "정답은 '${question.target.symbol} (${question.target.koreanPronunciation})' · 다음 →")
                            }
                        }
                    }

                    QuizMode.WRITING -> {
                        val inkController = remember(question.target.id, currentIndex) { CanvasInkController() }
                        var strokeVersion by remember(question.target.id, currentIndex) { mutableIntStateOf(0) }

                        LaunchedEffect(question.target.id, currentIndex) {
                            onSpeak(question.target.symbol, false)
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
                                Column {
                                    Text(
                                        text = "${question.target.script.koreanName}로 직접 써보세요!",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                    Text(
                                        text = "${question.target.koreanPronunciation}  [${question.target.romaji}]",
                                        fontSize = 28.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                                IconButton(onClick = { onSpeak(question.target.symbol, false) }) {
                                    Icon(Icons.AutoMirrored.Rounded.VolumeUp, contentDescription = "발음 듣기")
                                }
                            }
                        }

                        // Blank S Pen Canvas — overlays red answer glyph when user taps "정답 겹쳐보기"!
                        CharacterTracingCanvas(
                            symbol = question.target.symbol,
                            guideStrokes = emptyList(),
                            preferences = uiState.stylusPreferences.copy(
                                guideOpacity = 0f,
                                showStrokeNumbers = false
                            ),
                            controller = inkController,
                            strokeVersion = strokeVersion,
                            onInkChanged = { strokeVersion++ },
                            showWatermark = false,
                            revealOverlaySymbol = if (answerRevealed) question.target.symbol else null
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
                                    Text("정답 겹쳐보기")
                                }
                            }
                        } else {
                            Text(
                                text = "빨간 정답 '${question.target.symbol}'과 내가 쓴 글자를 비교해보세요!",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.primary,
                                fontWeight = FontWeight.SemiBold
                            )
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                OutlinedButton(
                                    onClick = { advanceAfterResult(false) },
                                    modifier = Modifier.weight(1f),
                                    shape = RoundedCornerShape(14.dp)
                                ) {
                                    Icon(Icons.Rounded.Close, contentDescription = null)
                                    Spacer(Modifier.width(4.dp))
                                    Text("다시 연습할래요")
                                }
                                Button(
                                    onClick = { advanceAfterResult(true) },
                                    modifier = Modifier.weight(1f),
                                    shape = RoundedCornerShape(14.dp)
                                ) {
                                    Icon(Icons.Rounded.CheckCircle, contentDescription = null)
                                    Spacer(Modifier.width(4.dp))
                                    Text("정확히 썼어요!")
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
private fun QuizModeCard(
    mode: QuizMode,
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
