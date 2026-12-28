package com.haku.app.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Draw
import androidx.compose.material.icons.rounded.Quiz
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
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
import com.haku.app.core.audio.TtsStatus
import com.haku.app.data.KanaCategory
import com.haku.app.data.KanaCharacter
import com.haku.app.data.KanaLesson
import com.haku.app.data.KanaRepository
import com.haku.app.data.KanaRuleTip
import com.haku.app.data.KanaScript
import com.haku.app.ui.HakuUiState

@Composable
fun KanaHubScreen(
    uiState: HakuUiState,
    onSelectScript: (KanaScript) -> Unit,
    onOpenLesson: (KanaLesson) -> Unit,
    onOpenCharacter: (KanaCharacter) -> Unit,
    onOpenQuiz: () -> Unit,
    onSpeak: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    var innerTab by remember { mutableIntStateOf(0) } // 0: 단계별 코스, 1: 50음도 표, 2: 기초 규칙
    var showDakutenInChart by remember { mutableStateOf(false) }
    var tapToSpeakMode by remember { mutableStateOf(false) }

    val script = uiState.selectedScript
    val seionMastered = uiState.masteredCount(script, KanaCategory.SEION)
    val seionTotal = uiState.totalCount(script, KanaCategory.SEION)
    val nextChar = uiState.nextRecommendedCharacter(script)
    val lessons = remember(script) { KanaRepository.lessonsForScript(script) }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Header & Script Toggle
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "Haku 문자 공부",
                            style = MaterialTheme.typography.headlineMedium,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                        Text(
                            text = "히라가나·가타가나를 S펜으로 써보며 처음부터 익혀요",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                    KanaScript.entries.forEachIndexed { idx, item ->
                        SegmentedButton(
                            shape = SegmentedButtonDefaults.itemShape(
                                index = idx,
                                count = KanaScript.entries.size
                            ),
                            onClick = { onSelectScript(item) },
                            selected = script == item
                        ) {
                            Text(
                                text = item.koreanName,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }
            }
        }

        // TTS warning if Japanese voice pack isn't installed yet
        if (uiState.ttsStatus == TtsStatus.JAPANESE_MISSING) {
            item {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.secondaryContainer,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "기기에 일본어 음성(TTS) 데이터가 아직 설치되지 않았어요. 설정 > 일반 > 글자 읽어주기에서 일본어 음성을 받으면 발음 듣기가 작동해요.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSecondaryContainer,
                        modifier = Modifier.padding(12.dp)
                    )
                }
            }
        }

        // Progress & Quick Start Card
        item {
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.6f))
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "${script.koreanName} 기본 진도",
                                style = MaterialTheme.typography.titleMedium
                            )
                            Text(
                                text = script.subtitle,
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Surface(
                            shape = RoundedCornerShape(999.dp),
                            color = MaterialTheme.colorScheme.primaryContainer
                        ) {
                            Text(
                                text = "$seionMastered / $seionTotal 자",
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                        }
                    }

                    LinearProgressIndicator(
                        progress = { if (seionTotal == 0) 0f else seionMastered.toFloat() / seionTotal },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(8.dp)
                            .clip(RoundedCornerShape(999.dp)),
                        color = MaterialTheme.colorScheme.primary,
                        trackColor = MaterialTheme.colorScheme.surfaceVariant
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Button(
                            onClick = { onOpenCharacter(nextChar) },
                            modifier = Modifier.weight(1.3f),
                            shape = RoundedCornerShape(14.dp)
                        ) {
                            Icon(Icons.Rounded.Draw, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("다음 문자 '${nextChar.symbol}' 쓰기")
                        }
                        FilledTonalButton(
                            onClick = onOpenQuiz,
                            modifier = Modifier.weight(0.9f),
                            shape = RoundedCornerShape(14.dp)
                        ) {
                            Icon(Icons.Rounded.Quiz, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("복습 퀴즈")
                        }
                    }
                }
            }
        }

        // Sub-navigation Tabs
        item {
            TabRow(
                selectedTabIndex = innerTab,
                containerColor = MaterialTheme.colorScheme.background,
                modifier = Modifier.clip(RoundedCornerShape(12.dp))
            ) {
                Tab(selected = innerTab == 0, onClick = { innerTab = 0 }, text = { Text("단계별 코스") })
                Tab(selected = innerTab == 1, onClick = { innerTab = 1 }, text = { Text("50음도 표") })
                Tab(selected = innerTab == 2, onClick = { innerTab = 2 }, text = { Text("기초 규칙") })
            }
        }

        when (innerTab) {
            0 -> {
                items(lessons, key = { it.id }) { lesson ->
                    LessonCard(
                        lesson = lesson,
                        masteredCount = uiState.lessonMasteredCount(lesson),
                        onClick = { onOpenLesson(lesson) }
                    )
                }
            }

            1 -> {
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        FilterChip(
                            selected = !showDakutenInChart,
                            onClick = { showDakutenInChart = false },
                            label = { Text("청음 (기본 46자)") }
                        )
                        FilterChip(
                            selected = showDakutenInChart,
                            onClick = { showDakutenInChart = true },
                            label = { Text("탁음·반탁음 (25자)") }
                        )
                        Spacer(Modifier.weight(1f))
                        FilterChip(
                            selected = tapToSpeakMode,
                            onClick = { tapToSpeakMode = !tapToSpeakMode },
                            leadingIcon = {
                                Icon(Icons.AutoMirrored.Rounded.VolumeUp, contentDescription = null, modifier = Modifier.size(16.dp))
                            },
                            label = { Text(if (tapToSpeakMode) "발음 모드" else "쓰기 열기") }
                        )
                    }
                }

                // Column header (아 이 우 에 오)
                item {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 4.dp),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        listOf("아단", "이단", "우단", "에단", "오단").forEach { colTitle ->
                            Text(
                                text = colTitle,
                                modifier = Modifier.weight(1f),
                                textAlign = TextAlign.Center,
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }

                val rows = KanaRepository.getRows(script, includeDakuten = showDakutenInChart)
                items(rows, key = { it.first }) { (rowLabel, chars) ->
                    KanaChartRow(
                        rowLabel = rowLabel,
                        characters = chars,
                        uiState = uiState,
                        onTapCharacter = { ch ->
                            if (tapToSpeakMode) {
                                onSpeak(ch.symbol)
                            } else {
                                onOpenCharacter(ch)
                            }
                        }
                    )
                }
            }

            2 -> {
                items(KanaRepository.beginnerRuleTips) { tip ->
                    BeginnerRuleCard(tip = tip, onSpeak = onSpeak)
                }
            }
        }

        item { Spacer(Modifier.height(16.dp)) }
    }
}

@Composable
private fun LessonCard(
    lesson: KanaLesson,
    masteredCount: Int,
    onClick: () -> Unit
) {
    val total = lesson.characterIds.size
    val isCompleted = masteredCount == total && total > 0
    val previewChars = remember(lesson.id) {
        lesson.characterIds.mapNotNull { KanaRepository.getById(it) }.take(5)
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(
            width = 1.dp,
            color = if (isCompleted) MaterialTheme.colorScheme.tertiary.copy(alpha = 0.6f)
            else MaterialTheme.colorScheme.outline.copy(alpha = 0.55f)
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(15.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    Surface(
                        shape = CircleShape,
                        color = if (isCompleted) MaterialTheme.colorScheme.tertiaryContainer
                        else MaterialTheme.colorScheme.primaryContainer,
                        modifier = Modifier.size(34.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            if (isCompleted) {
                                Icon(
                                    Icons.Rounded.CheckCircle,
                                    contentDescription = "완료",
                                    tint = MaterialTheme.colorScheme.tertiary,
                                    modifier = Modifier.size(20.dp)
                                )
                            } else {
                                Text(
                                    text = "${lesson.stepNumber}",
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer
                                )
                            }
                        }
                    }
                    Spacer(Modifier.width(10.dp))
                    Column {
                        Text(
                            text = lesson.title,
                            style = MaterialTheme.typography.titleMedium
                        )
                        Text(
                            text = lesson.subtitle,
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                Text(
                    text = "$masteredCount/$total",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    color = if (isCompleted) MaterialTheme.colorScheme.tertiary
                    else MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                previewChars.forEach { ch ->
                    Surface(
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(10.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f)
                    ) {
                        Column(
                            modifier = Modifier.padding(vertical = 6.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = ch.symbol,
                                fontSize = 20.sp,
                                fontWeight = FontWeight.Medium
                            )
                            Text(
                                text = ch.koreanPronunciation.substringBefore(" "),
                                fontSize = 11.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
                if (lesson.characterIds.size > 5) {
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.7f)
                    ) {
                        Box(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 14.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "+${lesson.characterIds.size - 5}",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSecondaryContainer
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun KanaChartRow(
    rowLabel: String,
    characters: List<KanaCharacter>,
    uiState: HakuUiState,
    onTapCharacter: (KanaCharacter) -> Unit
) {
    val byColumn = remember(characters) { characters.associateBy { it.columnIndex } }

    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(
            text = rowLabel,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(start = 4.dp)
        )
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            for (col in 0..4) {
                val ch = byColumn[col]
                if (ch == null) {
                    Spacer(modifier = Modifier.weight(1f))
                } else {
                    val progress = uiState.progressFor(ch.id)
                    Surface(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(12.dp))
                            .clickable { onTapCharacter(ch) },
                        shape = RoundedCornerShape(12.dp),
                        color = when {
                            progress.mastered -> MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.65f)
                            progress.practiceCount > 0 -> MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.4f)
                            else -> MaterialTheme.colorScheme.surface
                        },
                        border = BorderStroke(
                            1.dp,
                            if (progress.mastered) MaterialTheme.colorScheme.tertiary.copy(alpha = 0.5f)
                            else MaterialTheme.colorScheme.outline.copy(alpha = 0.5f)
                        )
                    ) {
                        Column(
                            modifier = Modifier.padding(vertical = 8.dp, horizontal = 2.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = ch.symbol,
                                fontSize = 24.sp,
                                fontWeight = FontWeight.Medium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = ch.koreanPronunciation.substringBefore(" "),
                                fontSize = 11.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun BeginnerRuleCard(
    tip: KanaRuleTip,
    onSpeak: (String) -> Unit
) {
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.5f))
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                    Icon(
                        Icons.Rounded.AutoAwesome,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(text = tip.title, style = MaterialTheme.typography.titleMedium)
                }
                IconButton(onClick = { onSpeak(tip.example.substringBefore("(").trim()) }) {
                    Icon(Icons.AutoMirrored.Rounded.VolumeUp, contentDescription = "예시 듣기")
                }
            }
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.7f)
            ) {
                Text(
                    text = tip.example,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.secondary
                )
            }
            Text(
                text = tip.description,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
