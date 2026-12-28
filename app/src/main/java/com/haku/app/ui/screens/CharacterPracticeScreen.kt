package com.haku.app.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.material.icons.automirrored.rounded.Undo
import androidx.compose.material.icons.rounded.AutoFixHigh
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.EditNote
import androidx.compose.material.icons.rounded.Lightbulb
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.SlowMotionVideo
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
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
import com.haku.app.core.canvas.CharacterTracingCanvas
import com.haku.app.data.GridStyle
import com.haku.app.data.InkPalette
import com.haku.app.data.KanaCharacter
import com.haku.app.data.KanaScript
import com.haku.app.data.StylusPreferences
import com.haku.app.ui.HakuUiState

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun CharacterPracticeScreen(
    characters: List<KanaCharacter>,
    initialIndex: Int,
    headerTitle: String,
    uiState: HakuUiState,
    onBack: () -> Unit,
    onSpeak: (String, Boolean) -> Unit,
    onRecordPractice: (String) -> Unit,
    onToggleMastered: (String) -> Unit,
    onUpdateStylusPrefs: ((StylusPreferences) -> StylusPreferences) -> Unit,
    onStylusDetected: () -> Unit,
    onPracticeWordInNotebook: (String, String, String) -> Unit
) {
    if (characters.isEmpty()) return

    var currentIndex by remember(characters, initialIndex) {
        mutableIntStateOf(initialIndex.coerceIn(0, characters.lastIndex))
    }
    val character = characters[currentIndex]
    val progress = uiState.progressFor(character.id)
    val prefs = uiState.stylusPreferences

    val inkController = remember(character.id) { CanvasInkController() }
    var strokeVersion by remember(character.id) { mutableIntStateOf(0) }
    var eraserActive by remember { mutableStateOf(false) }
    var animateTrigger by remember(character.id) { mutableIntStateOf(0) }
    var showCanvasSettings by remember { mutableStateOf(false) }

    // Automatically speak the character once when switching to it for immediate auditory reinforcement
    LaunchedEffect(character.id) {
        onSpeak(character.symbol, false)
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = headerTitle,
                            style = MaterialTheme.typography.titleMedium
                        )
                        Text(
                            text = "${currentIndex + 1} / ${characters.size} · ${character.rowLabel} · ${character.strokeCount}획",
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
                    FilterChip(
                        selected = progress.mastered,
                        onClick = { onToggleMastered(character.id) },
                        leadingIcon = {
                            Icon(
                                if (progress.mastered) Icons.Rounded.CheckCircle else Icons.Rounded.Check,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                        },
                        label = { Text(if (progress.mastered) "암기 완료" else "완료 표시") },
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
            // Character Identity & Audio Strip
            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.55f))
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f),
                            modifier = Modifier.size(64.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(
                                    text = character.symbol,
                                    fontSize = 38.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                        Spacer(Modifier.width(12.dp))
                        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Row(verticalAlignment = Alignment.Bottom) {
                                Text(
                                    text = character.koreanPronunciation,
                                    fontSize = 22.sp,
                                    fontWeight = FontWeight.Bold
                                )
                                Spacer(Modifier.width(8.dp))
                                Text(
                                    text = "[${character.romaji}]",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Text(
                                text = "${if (character.script == KanaScript.HIRAGANA) "가타가나" else "히라가나"}: ${character.counterpartSymbol}  ·  쓰기 ${progress.practiceCount}회",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        IconButton(onClick = { onSpeak(character.symbol, false) }) {
                            Icon(
                                Icons.AutoMirrored.Rounded.VolumeUp,
                                contentDescription = "발음 듣기",
                                tint = MaterialTheme.colorScheme.primary
                            )
                        }
                        IconButton(onClick = { onSpeak(character.symbol, true) }) {
                            Icon(
                                Icons.Rounded.SlowMotionVideo,
                                contentDescription = "천천히 듣기",
                                tint = MaterialTheme.colorScheme.secondary
                            )
                        }
                    }
                }
            }

            // Main S Pen Tracing Canvas
            CharacterTracingCanvas(
                symbol = character.symbol,
                guideStrokes = character.guideStrokes,
                preferences = prefs,
                controller = inkController,
                strokeVersion = strokeVersion,
                onInkChanged = { strokeVersion++ },
                eraserActive = eraserActive,
                showWatermark = true,
                animateTrigger = animateTrigger,
                onStylusDetected = onStylusDetected
            )

            // S Pen Action Toolbar
            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FilledTonalButton(
                    onClick = { animateTrigger++ },
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Icon(Icons.Rounded.PlayArrow, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("획순 보기")
                }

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

                OutlinedButton(
                    onClick = {
                        if (inkController.undo()) strokeVersion++
                    },
                    enabled = inkController.canUndo,
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Icon(Icons.AutoMirrored.Rounded.Undo, contentDescription = "되돌리기", modifier = Modifier.size(18.dp))
                }

                OutlinedButton(
                    onClick = {
                        inkController.clear()
                        strokeVersion++
                    },
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Icon(Icons.Rounded.DeleteOutline, contentDescription = "지우기", modifier = Modifier.size(18.dp))
                }

                FilterChip(
                    selected = showCanvasSettings,
                    onClick = { showCanvasSettings = !showCanvasSettings },
                    leadingIcon = {
                        Icon(Icons.Rounded.Tune, contentDescription = null, modifier = Modifier.size(16.dp))
                    },
                    label = { Text("펜·가이드") }
                )
            }

            // Collapsible Pen & Guide Settings
            if (showCanvasSettings) {
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f))
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text("잉크 색상", style = MaterialTheme.typography.labelMedium)
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            InkPalette.entries.forEach { palette ->
                                val selected = prefs.inkPalette == palette
                                Box(
                                    modifier = Modifier
                                        .size(34.dp)
                                        .clip(CircleShape)
                                        .background(Color(palette.colorHex))
                                        .border(
                                            width = if (selected) 3.dp else 1.dp,
                                            color = if (selected) MaterialTheme.colorScheme.primary else Color.White,
                                            shape = CircleShape
                                        )
                                        .clickable {
                                            eraserActive = false
                                            onUpdateStylusPrefs { it.copy(inkPalette = palette) }
                                        }
                                )
                            }
                        }

                        Text(
                            text = if (prefs.guideOpacity <= 0.01f) "밑그림 가이드: 숨김 (암기 쓰기 모드)"
                            else "밑그림 가이드 진하기: ${(prefs.guideOpacity * 100 / 0.45f).toInt()}%",
                            style = MaterialTheme.typography.labelMedium
                        )
                        Slider(
                            value = prefs.guideOpacity,
                            onValueChange = { v -> onUpdateStylusPrefs { it.copy(guideOpacity = v) } },
                            valueRange = 0f..0.45f
                        )

                        Text(
                            text = "펜 굵기 (${String.format("%.1f", prefs.strokeThickness)}x)",
                            style = MaterialTheme.typography.labelMedium
                        )
                        Slider(
                            value = prefs.strokeThickness,
                            onValueChange = { v -> onUpdateStylusPrefs { it.copy(strokeThickness = v) } },
                            valueRange = 0.6f..1.8f
                        )

                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            GridStyle.entries.forEach { style ->
                                FilterChip(
                                    selected = prefs.gridStyle == style,
                                    onClick = { onUpdateStylusPrefs { it.copy(gridStyle = style) } },
                                    label = { Text(style.koreanLabel) }
                                )
                            }
                        }

                        FilterChip(
                            selected = prefs.showStrokeNumbers,
                            onClick = {
                                onUpdateStylusPrefs { it.copy(showStrokeNumbers = !it.showStrokeNumbers) }
                            },
                            label = { Text("획순 번호(①②③) 표시") }
                        )
                    }
                }
            }

            // Complete Practice & Previous/Next Navigation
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

                Button(
                    onClick = {
                        onRecordPractice(character.id)
                        inkController.clear()
                        strokeVersion++
                    },
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Icon(Icons.Rounded.Check, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("따라쓰기 완료 (+1회 · 지우고 다시)")
                }

                OutlinedButton(
                    onClick = { if (currentIndex < characters.lastIndex) currentIndex++ },
                    enabled = currentIndex < characters.lastIndex,
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Icon(Icons.AutoMirrored.Rounded.ArrowForward, contentDescription = "다음")
                }
            }

            // Beginner Study Guide Card (Mnemonic, Pronunciation Tip, Stroke Order, Confusable Note)
            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.55f))
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            Icons.Rounded.Lightbulb,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(Modifier.width(6.dp))
                        Text("왕초보 암기 팁", style = MaterialTheme.typography.titleMedium)
                    }
                    Text(text = character.mnemonic, style = MaterialTheme.typography.bodyLarge)

                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(
                            text = "발음 포인트",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.secondary,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = character.pronunciationTip,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(
                            text = "쓰는 순서 (${character.strokeCount}획)",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.secondary,
                            fontWeight = FontWeight.Bold
                        )
                        character.strokeOrderHints.forEach { hint ->
                            Text(
                                text = "• $hint",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    character.confusableNote?.let { note ->
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(10.dp),
                                verticalAlignment = Alignment.Top
                            ) {
                                Icon(
                                    Icons.Rounded.WarningAmber,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(Modifier.width(8.dp))
                                Text(
                                    text = note,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer
                                )
                            }
                        }
                    }
                }
            }

            // Example Word Card with Direct Launch to S Pen Practice Notebook!
            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.55f))
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "이 문자가 들어간 첫 단어",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.secondary
                            )
                            Text(
                                text = "${character.exampleWord.japanese}  (${character.exampleWord.koreanReading})",
                                style = MaterialTheme.typography.titleLarge,
                                color = MaterialTheme.colorScheme.onSecondaryContainer
                            )
                            Text(
                                text = character.exampleWord.meaning,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSecondaryContainer.copy(alpha = 0.85f)
                            )
                        }
                        IconButton(onClick = { onSpeak(character.exampleWord.japanese, false) }) {
                            Icon(
                                Icons.AutoMirrored.Rounded.VolumeUp,
                                contentDescription = "단어 발음 듣기",
                                tint = MaterialTheme.colorScheme.secondary
                            )
                        }
                    }

                    FilledTonalButton(
                        onClick = {
                            onPracticeWordInNotebook(
                                character.exampleWord.japanese.replace(" ", ""),
                                character.exampleWord.koreanReading,
                                character.exampleWord.meaning
                            )
                        },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Icon(Icons.Rounded.EditNote, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("연습장에서 '${character.exampleWord.japanese}' 따라 써보기")
                    }
                }
            }

            Spacer(Modifier.height(16.dp))
        }
    }
}
