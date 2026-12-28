package com.haku.app.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoFixHigh
import androidx.compose.material.icons.rounded.DeleteSweep
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.SlowMotionVideo
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.haku.app.core.canvas.CanvasInkController
import com.haku.app.core.canvas.WordPracticeRowCanvas
import com.haku.app.data.InkPalette
import com.haku.app.data.KanaRepository
import com.haku.app.data.KanaScript
import com.haku.app.data.PracticeWord
import com.haku.app.data.StylusPreferences
import com.haku.app.ui.HakuUiState

@Composable
fun PracticeNotebookScreen(
    uiState: HakuUiState,
    onSelectWord: (PracticeWord) -> Unit,
    onSetCustomWord: (String) -> Unit,
    onSpeak: (String, Boolean) -> Unit,
    onUpdateStylusPrefs: ((StylusPreferences) -> StylusPreferences) -> Unit,
    modifier: Modifier = Modifier
) {
    var notebookMode by remember { mutableIntStateOf(0) } // 0: 단어 따라쓰기, 1: 행별 문자 반복
    var eraserActive by remember { mutableStateOf(false) }
    var customInput by remember { mutableStateOf("") }
    var selectedDrillLessonIndex by remember { mutableIntStateOf(0) }
    var drillScript by remember { mutableStateOf(uiState.selectedScript) }

    val prefs = uiState.stylusPreferences
    val target = uiState.notebookTarget

    // Controllers for 3 graduated rows in Word Mode
    val wordRowControllers = remember(target.japanese) {
        List(3) { CanvasInkController() }
    }
    var wordStrokeVersion by remember(target.japanese) { mutableIntStateOf(0) }

    // Lessons for Row Drill Mode
    val drillLessons = remember(drillScript) {
        KanaRepository.lessonsForScript(drillScript).take(10)
    }
    val activeLesson = drillLessons.getOrElse(selectedDrillLessonIndex) { drillLessons.first() }
    val lessonChars = remember(activeLesson.id) {
        activeLesson.characterIds.mapNotNull { KanaRepository.getById(it) }
    }
    val drillControllers = remember(activeLesson.id) {
        List(lessonChars.size) { CanvasInkController() }
    }
    var drillStrokeVersion by remember(activeLesson.id) { mutableIntStateOf(0) }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Header
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "S펜 연습장",
                    style = MaterialTheme.typography.headlineMedium
                )
                Text(
                    text = "공책에 쓰듯 단어나 행별 문자를 여러 번 따라 써보며 손에 익혀요",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                    listOf("단어 따라쓰기", "문자 반복 연습").forEachIndexed { idx, label ->
                        SegmentedButton(
                            shape = SegmentedButtonDefaults.itemShape(index = idx, count = 2),
                            onClick = { notebookMode = idx },
                            selected = notebookMode == idx
                        ) {
                            Text(label, fontWeight = FontWeight.SemiBold)
                        }
                    }
                }
            }
        }

        // Shared S Pen Controls Bar
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                FilterChip(
                    selected = prefs.palmRejectionEnabled,
                    onClick = {
                        onUpdateStylusPrefs { it.copy(palmRejectionEnabled = !it.palmRejectionEnabled) }
                    },
                    leadingIcon = {
                        Icon(Icons.Rounded.Edit, contentDescription = null, modifier = Modifier.size(16.dp))
                    },
                    label = { Text("S펜 전용") }
                )

                FilterChip(
                    selected = eraserActive,
                    onClick = { eraserActive = !eraserActive },
                    leadingIcon = {
                        Icon(Icons.Rounded.AutoFixHigh, contentDescription = null, modifier = Modifier.size(16.dp))
                    },
                    label = { Text("지우개") }
                )

                // Ink palette dots
                InkPalette.entries.forEach { palette ->
                    val selected = prefs.inkPalette == palette && !eraserActive
                    Box(
                        modifier = Modifier
                            .size(28.dp)
                            .clip(CircleShape)
                            .background(Color(palette.colorHex))
                            .border(
                                width = if (selected) 2.5.dp else 1.dp,
                                color = if (selected) MaterialTheme.colorScheme.primary else Color.White,
                                shape = CircleShape
                            )
                            .clickable {
                                eraserActive = false
                                onUpdateStylusPrefs { it.copy(inkPalette = palette) }
                            }
                    )
                }

                OutlinedButton(
                    onClick = {
                        if (notebookMode == 0) {
                            wordRowControllers.forEach { it.clear() }
                            wordStrokeVersion++
                        } else {
                            drillControllers.forEach { it.clear() }
                            drillStrokeVersion++
                        }
                    },
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Icon(Icons.Rounded.DeleteSweep, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("새 종이")
                }
            }
        }

        if (notebookMode == 0) {
            // === WORD PRACTICE NOTEBOOK ===
            item {
                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.55f))
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = target.japanese,
                                    fontSize = 30.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                if (target.koreanReading.isNotBlank() || target.meaning.isNotBlank()) {
                                    Text(
                                        text = listOf(target.koreanReading, target.meaning)
                                            .filter { it.isNotBlank() }
                                            .joinToString(" · "),
                                        style = MaterialTheme.typography.titleMedium,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                }
                            }
                            Row {
                                IconButton(onClick = { onSpeak(target.japanese, false) }) {
                                    Icon(Icons.AutoMirrored.Rounded.VolumeUp, contentDescription = "듣기", tint = MaterialTheme.colorScheme.primary)
                                }
                                IconButton(onClick = { onSpeak(target.japanese, true) }) {
                                    Icon(Icons.Rounded.SlowMotionVideo, contentDescription = "천천히 듣기", tint = MaterialTheme.colorScheme.secondary)
                                }
                            }
                        }
                        if (target.tip.isNotBlank()) {
                            Text(
                                text = target.tip,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }

            // 3 Graduated Notebook Practice Lines (Trace -> Faint -> Memory)
            val glyphs = target.japanese.map { it.toString() }.take(6).let { list ->
                if (list.size < 4) list + List(4 - list.size) { "" } else list
            }
            val rowConfigs = listOf(
                Triple("1줄차 · 진한 밑그림 따라쓰기", 0.28f, 0),
                Triple("2줄차 · 흐린 밑그림 따라쓰기", 0.12f, 1),
                Triple("3줄차 · 보지 않고 직접 써보기", 0.0f, 2)
            )

            items(rowConfigs) { (label, opacity, idx) ->
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = label,
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(start = 4.dp)
                    )
                    WordPracticeRowCanvas(
                        cells = glyphs,
                        guideOpacity = opacity,
                        preferences = prefs,
                        controller = wordRowControllers[idx],
                        strokeVersion = wordStrokeVersion,
                        onInkChanged = { wordStrokeVersion++ },
                        eraserActive = eraserActive,
                        rowHeight = 104.dp
                    )
                }
            }

            // Curated Starter Word Picker
            item {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "초보자 추천 연습 단어",
                        style = MaterialTheme.typography.titleMedium
                    )
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(KanaRepository.starterPracticeWords, key = { it.id }) { word ->
                            val selected = word.japanese == target.japanese
                            Surface(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(14.dp))
                                    .clickable {
                                        onSelectWord(word)
                                        onSpeak(word.japanese, false)
                                    },
                                shape = RoundedCornerShape(14.dp),
                                color = if (selected) MaterialTheme.colorScheme.primaryContainer
                                else MaterialTheme.colorScheme.surface,
                                border = BorderStroke(
                                    1.dp,
                                    if (selected) MaterialTheme.colorScheme.primary
                                    else MaterialTheme.colorScheme.outline.copy(alpha = 0.55f)
                                )
                            ) {
                                Column(
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                                    verticalArrangement = Arrangement.spacedBy(2.dp)
                                ) {
                                    Text(
                                        text = word.levelLabel,
                                        fontSize = 10.sp,
                                        color = MaterialTheme.colorScheme.primary,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                    Text(
                                        text = word.japanese,
                                        fontSize = 18.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = "${word.koreanReading} · ${word.meaning}",
                                        fontSize = 11.sp,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Custom Word Input so user can practice any word!
            item {
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f))
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text("직접 일본어 단어 입력해서 연습하기", style = MaterialTheme.typography.labelMedium)
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            OutlinedTextField(
                                value = customInput,
                                onValueChange = { if (it.length <= 6) customInput = it },
                                placeholder = { Text("예: ありがとう, カメラ") },
                                singleLine = true,
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(12.dp)
                            )
                            FilledTonalButton(
                                onClick = {
                                    if (customInput.isNotBlank()) {
                                        onSetCustomWord(customInput)
                                        onSpeak(customInput, false)
                                    }
                                },
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Text("적용")
                            }
                        }
                    }
                }
            }
        } else {
            // === KANA ROW REPETITION SHEET ===
            item {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    KanaScript.entries.forEach { script ->
                        FilterChip(
                            selected = drillScript == script,
                            onClick = {
                                drillScript = script
                                selectedDrillLessonIndex = 0
                            },
                            label = { Text(script.koreanName) }
                        )
                    }
                }
            }

            item {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(drillLessons.indices.toList()) { idx ->
                        val lesson = drillLessons[idx]
                        FilterChip(
                            selected = idx == selectedDrillLessonIndex,
                            onClick = { selectedDrillLessonIndex = idx },
                            label = { Text(lesson.title.substringBefore(" ·")) }
                        )
                    }
                }
            }

            // 1 workbook row per character in the selected Kana row (5 boxes across: 3 guided + 2 blank)
            items(lessonChars.indices.toList(), key = { lessonChars[it].id }) { idx ->
                val ch = lessonChars[idx]
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "${ch.symbol}  (${ch.koreanPronunciation} · ${ch.romaji}) — 앞 3칸 따라쓰기, 뒤 2칸 스스로 쓰기",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        IconButton(
                            onClick = { onSpeak(ch.symbol, false) },
                            modifier = Modifier.size(28.dp)
                        ) {
                            Icon(Icons.AutoMirrored.Rounded.VolumeUp, contentDescription = "발음 듣기", modifier = Modifier.size(18.dp))
                        }
                    }
                    WordPracticeRowCanvas(
                        cells = listOf(ch.symbol, ch.symbol, ch.symbol, "", ""),
                        guideOpacity = 0.24f,
                        preferences = prefs,
                        controller = drillControllers[idx],
                        strokeVersion = drillStrokeVersion,
                        onInkChanged = { drillStrokeVersion++ },
                        eraserActive = eraserActive,
                        rowHeight = 92.dp
                    )
                }
            }
        }

        item { Spacer(Modifier.height(16.dp)) }
    }
}
