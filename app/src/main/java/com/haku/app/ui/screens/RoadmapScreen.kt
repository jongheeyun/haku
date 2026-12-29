package com.haku.app.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.haku.app.data.KanaCategory
import com.haku.app.data.KanaRepository
import com.haku.app.data.KanaScript
import com.haku.app.data.LearningStageStatus
import com.haku.app.data.RoadmapStage
import com.haku.app.data.StylusPreferences
import com.haku.app.ui.HakuUiState

@Composable
fun RoadmapScreen(
    uiState: HakuUiState,
    onGoToKanaStudy: () -> Unit,
    onGoToVocabStudy: () -> Unit,
    onUpdateStylusPrefs: ((StylusPreferences) -> StylusPreferences) -> Unit,
    modifier: Modifier = Modifier
) {
    val hiraganaMastered = uiState.masteredCount(KanaScript.HIRAGANA, KanaCategory.SEION)
    val hiraganaTotal = uiState.totalCount(KanaScript.HIRAGANA, KanaCategory.SEION)
    val katakanaMastered = uiState.masteredCount(KanaScript.KATAKANA, KanaCategory.SEION)
    val katakanaTotal = uiState.totalCount(KanaScript.KATAKANA, KanaCategory.SEION)
    val availableVocabSteps = uiState.vocabSteps.filter { it.available }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = "Haku 일본어 로드맵",
                    style = MaterialTheme.typography.headlineMedium
                )
                Text(
                    text = "문자 → 문법 → 단어 → 회화(읽기·듣기·쓰기·말하기) 순서로 차근차근 정복해요",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        // Overall Kana + Vocab Progress Summary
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
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text("현재 학습 현황", style = MaterialTheme.typography.titleMedium)

                    ProgressRow(
                        label = "히라가나 기본 46자",
                        done = hiraganaMastered,
                        total = hiraganaTotal
                    )
                    ProgressRow(
                        label = "가타가나 기본 46자",
                        done = katakanaMastered,
                        total = katakanaTotal
                    )
                    availableVocabSteps.forEach { step ->
                        ProgressRow(
                            label = "단어 ${step.title}",
                            done = uiState.stepMasteredCount(step),
                            total = step.allWords.size
                        )
                    }
                }
            }
        }

        // 4-Stage Learning Roadmap Cards
        items(KanaRepository.learningRoadmap, key = { it.id }) { stage ->
            RoadmapStageCard(
                stage = stage,
                onStartActive = {
                    when (stage.id) {
                        "stage_vocab" -> onGoToVocabStudy()
                        else -> onGoToKanaStudy()
                    }
                }
            )
        }

        // Galaxy S26 S Pen Settings & Tips Card
        item {
            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.5f))
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            Icons.Rounded.Edit,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.secondary
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = "갤럭시 S26 · S펜 쓰기 설정",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSecondaryContainer
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "S펜 전용 모드 (팜 리젝션)",
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.onSecondaryContainer
                            )
                            Text(
                                text = "켜두면 화면에 손바닥을 편하게 대고 S펜으로만 깔끔하게 쓸 수 있어요.",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSecondaryContainer.copy(alpha = 0.85f)
                            )
                        }
                        Spacer(Modifier.width(12.dp))
                        Switch(
                            checked = uiState.stylusPreferences.palmRejectionEnabled,
                            onCheckedChange = { enabled ->
                                onUpdateStylusPrefs { it.copy(palmRejectionEnabled = enabled) }
                            }
                        )
                    }

                    Text(
                        text = "• 필압 지원: S펜을 누르는 힘에 따라 붓글씨처럼 획 굵기가 자연스럽게 변해요.\n• 빠른 지우개: S펜 측면 버튼을 누른 채 그으면 바로 지워져요.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSecondaryContainer.copy(alpha = 0.9f)
                    )
                }
            }
        }

        item { Spacer(Modifier.height(16.dp)) }
    }
}

@Composable
private fun ProgressRow(label: String, done: Int, total: Int) {
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(label, style = MaterialTheme.typography.bodyMedium)
            Text(
                text = "$done / $total 완료",
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )
        }
        LinearProgressIndicator(
            progress = { if (total == 0) 0f else done.toFloat() / total },
            modifier = Modifier
                .fillMaxWidth()
                .height(7.dp)
                .clip(RoundedCornerShape(999.dp))
        )
    }
}

@Composable
private fun RoadmapStageCard(
    stage: RoadmapStage,
    onStartActive: () -> Unit
) {
    val isActive = stage.status == LearningStageStatus.ACTIVE

    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (isActive) MaterialTheme.colorScheme.surface
            else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
        ),
        border = BorderStroke(
            width = if (isActive) 1.5.dp else 1.dp,
            color = if (isActive) MaterialTheme.colorScheme.primary.copy(alpha = 0.7f)
            else MaterialTheme.colorScheme.outline.copy(alpha = 0.4f)
        )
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
                Text(
                    text = stage.title,
                    style = MaterialTheme.typography.titleMedium,
                    modifier = Modifier.weight(1f)
                )
                Surface(
                    shape = RoundedCornerShape(999.dp),
                    color = if (isActive) MaterialTheme.colorScheme.tertiaryContainer
                    else MaterialTheme.colorScheme.surfaceVariant
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = if (isActive) Icons.Rounded.CheckCircle else Icons.Rounded.Schedule,
                            contentDescription = null,
                            modifier = Modifier.size(14.dp),
                            tint = if (isActive) MaterialTheme.colorScheme.tertiary
                            else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(Modifier.width(4.dp))
                        Text(
                            text = stage.status.koreanLabel,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (isActive) MaterialTheme.colorScheme.onTertiaryContainer
                            else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            Text(
                text = stage.subtitle,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            stage.details.forEach { detail ->
                Text(
                    text = "• $detail",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            if (isActive) {
                Spacer(Modifier.height(4.dp))
                Button(
                    onClick = onStartActive,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text(if (stage.id == "stage_vocab") "단어 공부 시작하기" else "문자 공부 시작하기")
                }
            }
        }
    }
}
