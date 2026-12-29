package com.haku.app.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.AutoFixHigh
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.DeleteSweep
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.EditNote
import androidx.compose.material.icons.rounded.Lightbulb
import androidx.compose.material.icons.rounded.Quiz
import androidx.compose.material.icons.rounded.SlowMotionVideo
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
import com.haku.app.data.StylusPreferences
import com.haku.app.data.vocab.FuriganaParser
import com.haku.app.data.vocab.VocabPreferences
import com.haku.app.data.vocab.VocabUnit
import com.haku.app.ui.HakuUiState
import com.haku.app.ui.components.FuriganaText

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun VocabStudyScreen(
    unit: VocabUnit,
    uiState: HakuUiState,
    onBack: () -> Unit,
    onSpeak: (String, Boolean) -> Unit,
    onRecordWritePractice: (String) -> Unit,
    onToggleMastered: (String) -> Unit,
    onUpdateVocabPrefs: ((VocabPreferences) -> VocabPreferences) -> Unit,
    onUpdateStylusPrefs: ((StylusPreferences) -> StylusPreferences) -> Unit,
    onOpenUnitQuiz: () -> Unit,
    onOpenInFullNotebook: (String, String, String, String) -> Unit
) {
    if (unit.words.isEmpty()) return

    var currentIndex by remember(unit.id) { mutableIntStateOf(0) }
    val word = unit.words[currentIndex]
    val progress = uiState.vocabProgressFor(word.id)
    val vocabPrefs = uiState.vocabPreferences
    val stylusPrefs = uiState.stylusPreferences

    var eraserActive by remember { mutableStateOf(false) }

    // Two graduated S Pen tracing strips right inside the word study screen
    val rowControllers = remember(word.id, vocabPrefs.traceKanjiDirectly) {
        List(2) { CanvasInkController() }
    }
    var strokeVersion by remember(word.id, vocabPrefs.traceKanjiDirectly) { mutableIntStateOf(0) }

    // Speak word reading on arrival for immediate auditory memory
    LaunchedEffect(word.id) {
        onSpeak(word.reading, false)
    }

    val traceTargetText = if (word.hasKanji && vocabPrefs.traceKanjiDirectly) {
        word.word
    } else {
        word.reading
    }
    val traceCells = remember(traceTargetText) {
        val chars = traceTargetText.map { it.toString() }.take(6)
        if (chars.size < 4) chars + List(4 - chars.size) { "" } else chars
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = "유닛 ${unit.unitNumber} · ${unit.title}",
                            style = MaterialTheme.typography.titleMedium
                        )
                        Text(
                            text = "${currentIndex + 1} / ${unit.words.size} · 쓰기 ${progress.writeCount}회",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "뒤로")
                    }
                },
                actions = {
                    // Instant Furigana Hide/Show button right in the top bar!
                    FilterChip(
                        selected = vocabPrefs.showFurigana,
                        onClick = {
                            onUpdateVocabPrefs { it.copy(showFurigana = !it.showFurigana) }
                        },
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
                .padding(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            LinearProgressIndicator(
                progress = { (currentIndex + 1).toFloat() / unit.words.size },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp)
                    .clip(RoundedCornerShape(999.dp))
            )

            // Main Word Display Card with Ruby Furigana
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.55f))
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                            Surface(
                                shape = RoundedCornerShape(999.dp),
                                color = MaterialTheme.colorScheme.secondaryContainer
                            ) {
                                Text(
                                    text = word.partOfSpeech,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = MaterialTheme.colorScheme.onSecondaryContainer
                                )
                            }
                            if (progress.isMastered) {
                                Surface(
                                    shape = RoundedCornerShape(999.dp),
                                    color = MaterialTheme.colorScheme.tertiaryContainer
                                ) {
                                    Text(
                                        text = "암기 완료",
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onTertiaryContainer
                                    )
                                }
                            }
                        }

                        Row {
                            IconButton(onClick = { onSpeak(word.reading, false) }) {
                                Icon(
                                    Icons.AutoMirrored.Rounded.VolumeUp,
                                    contentDescription = "발음 듣기",
                                    tint = MaterialTheme.colorScheme.primary
                                )
                            }
                            IconButton(onClick = { onSpeak(word.reading, true) }) {
                                Icon(
                                    Icons.Rounded.SlowMotionVideo,
                                    contentDescription = "천천히 듣기",
                                    tint = MaterialTheme.colorScheme.secondary
                                )
                            }
                        }
                    }

                    // Japanese Word with authentic Furigana above Kanji!
                    FuriganaText(
                        markup = word.furigana,
                        showFurigana = vocabPrefs.showFurigana,
                        baseFontSize = 38.sp,
                        rubyFontSize = 14.sp,
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.Center
                    )

                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        Text(
                            text = word.meaning,
                            style = MaterialTheme.typography.titleLarge,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        if (vocabPrefs.showKoreanPronunciation) {
                            Text(
                                text = "[${word.koreanPronunciation}]",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    // Example Sentence with Furigana + TTS
                    if (word.exampleJapanese.isNotBlank()) {
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column(
                                    modifier = Modifier.weight(1f),
                                    verticalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    FuriganaText(
                                        markup = word.exampleJapanese,
                                        showFurigana = vocabPrefs.showFurigana,
                                        baseFontSize = 17.sp,
                                        rubyFontSize = 10.sp
                                    )
                                    Text(
                                        text = word.exampleMeaning,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                IconButton(
                                    onClick = {
                                        onSpeak(FuriganaParser.toPlainText(word.exampleJapanese), false)
                                    }
                                ) {
                                    Icon(
                                        Icons.AutoMirrored.Rounded.VolumeUp,
                                        contentDescription = "예문 듣기",
                                        tint = MaterialTheme.colorScheme.secondary
                                    )
                                }
                            }
                        }
                    }

                    if (word.tip.isNotBlank()) {
                        Row(
                            verticalAlignment = Alignment.Top,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                Icons.Rounded.Lightbulb,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = word.tip,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }

            // Built-in S Pen Word Practice Pad
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "S펜 단어 따라쓰기",
                        style = MaterialTheme.typography.titleMedium
                    )
                    if (word.hasKanji) {
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            FilterChip(
                                selected = !vocabPrefs.traceKanjiDirectly,
                                onClick = { onUpdateVocabPrefs { it.copy(traceKanjiDirectly = false) } },
                                label = { Text("히라가나(${word.reading})") }
                            )
                            FilterChip(
                                selected = vocabPrefs.traceKanjiDirectly,
                                onClick = { onUpdateVocabPrefs { it.copy(traceKanjiDirectly = true) } },
                                label = { Text("한자(${word.word})") }
                            )
                        }
                    }
                }

                // Compact S Pen controls
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    FilterChip(
                        selected = stylusPrefs.palmRejectionEnabled,
                        onClick = {
                            onUpdateStylusPrefs { it.copy(palmRejectionEnabled = !it.palmRejectionEnabled) }
                        },
                        leadingIcon = {
                            Icon(Icons.Rounded.Edit, contentDescription = null, modifier = Modifier.size(15.dp))
                        },
                        label = { Text("S펜 전용") }
                    )
                    FilterChip(
                        selected = eraserActive,
                        onClick = { eraserActive = !eraserActive },
                        leadingIcon = {
                            Icon(Icons.Rounded.AutoFixHigh, contentDescription = null, modifier = Modifier.size(15.dp))
                        },
                        label = { Text("지우개") }
                    )
                    InkPalette.entries.forEach { palette ->
                        val selected = stylusPrefs.inkPalette == palette && !eraserActive
                        Box(
                            modifier = Modifier
                                .size(26.dp)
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
                            rowControllers.forEach { it.clear() }
                            strokeVersion++
                        },
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Icon(Icons.Rounded.DeleteSweep, contentDescription = "지우기", modifier = Modifier.size(16.dp))
                    }
                }

                Text(
                    text = "1줄차 · 밑그림 따라쓰기",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                WordPracticeRowCanvas(
                    cells = traceCells,
                    guideOpacity = 0.25f,
                    preferences = stylusPrefs,
                    controller = rowControllers[0],
                    strokeVersion = strokeVersion,
                    onInkChanged = { strokeVersion++ },
                    eraserActive = eraserActive,
                    rowHeight = 96.dp
                )

                Text(
                    text = "2줄차 · 보지 않고 직접 쓰기",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                WordPracticeRowCanvas(
                    cells = traceCells,
                    guideOpacity = 0.0f,
                    preferences = stylusPrefs,
                    controller = rowControllers[1],
                    strokeVersion = strokeVersion,
                    onInkChanged = { strokeVersion++ },
                    eraserActive = eraserActive,
                    rowHeight = 96.dp
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = {
                            onRecordWritePractice(word.id)
                            rowControllers.forEach { it.clear() }
                            strokeVersion++
                        },
                        modifier = Modifier.weight(1.2f),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Icon(Icons.Rounded.Check, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("쓰기 완료 (+1회)")
                    }
                    FilledTonalButton(
                        onClick = {
                            onOpenInFullNotebook(
                                traceTargetText,
                                word.koreanPronunciation,
                                word.meaning,
                                word.tip
                            )
                        },
                        modifier = Modifier.weight(0.9f),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Icon(Icons.Rounded.EditNote, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("큰 연습장")
                    }
                }
            }

            // Bottom Navigation & Mastery Toggle
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedButton(
                    onClick = { if (currentIndex > 0) currentIndex-- },
                    enabled = currentIndex > 0,
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "이전")
                }

                FilterChip(
                    selected = progress.isMastered,
                    onClick = { onToggleMastered(word.id) },
                    leadingIcon = {
                        Icon(
                            if (progress.isMastered) Icons.Rounded.CheckCircle else Icons.Rounded.Check,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                    },
                    label = { Text(if (progress.isMastered) "외웠어요" else "암기 체크") },
                    modifier = Modifier.weight(1f)
                )

                if (currentIndex < unit.words.lastIndex) {
                    Button(
                        onClick = { currentIndex++ },
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Text("다음")
                        Spacer(Modifier.width(4.dp))
                        Icon(Icons.AutoMirrored.Rounded.ArrowForward, contentDescription = null, modifier = Modifier.size(18.dp))
                    }
                } else {
                    Button(
                        onClick = onOpenUnitQuiz,
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Icon(Icons.Rounded.Quiz, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("유닛 퀴즈")
                    }
                }
            }

            Spacer(Modifier.height(16.dp))
        }
    }
}
