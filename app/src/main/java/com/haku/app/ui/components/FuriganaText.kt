package com.haku.app.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.sp
import com.haku.app.data.vocab.FuriganaParser

/**
 * Renders Japanese text with optional ruby (furigana) annotations directly centered above Kanji.
 * Keeps baseline alignment steady and avoids layout jumps when toggling [showFurigana] on/off.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun FuriganaText(
    markup: String,
    showFurigana: Boolean,
    modifier: Modifier = Modifier,
    baseFontSize: TextUnit = 32.sp,
    rubyFontSize: TextUnit = 12.sp,
    baseColor: Color = MaterialTheme.colorScheme.onSurface,
    rubyColor: Color = MaterialTheme.colorScheme.primary,
    baseFontWeight: FontWeight = FontWeight.Medium,
    horizontalArrangement: Arrangement.Horizontal = Arrangement.Start
) {
    val segments = remember(markup) { FuriganaParser.parse(markup) }
    val hasAnyRuby = remember(segments) { segments.any { !it.ruby.isNullOrEmpty() } }

    FlowRow(
        modifier = modifier,
        horizontalArrangement = horizontalArrangement
    ) {
        segments.forEach { seg ->
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                if (hasAnyRuby) {
                    val visible = showFurigana && !seg.ruby.isNullOrEmpty()
                    Text(
                        text = if (!seg.ruby.isNullOrEmpty()) seg.ruby else " ",
                        fontSize = rubyFontSize,
                        lineHeight = rubyFontSize * 1.15f,
                        color = rubyColor,
                        fontWeight = FontWeight.Medium,
                        modifier = Modifier.alpha(if (visible) 1f else 0f)
                    )
                }
                Text(
                    text = seg.base,
                    fontSize = baseFontSize,
                    lineHeight = baseFontSize * 1.2f,
                    color = baseColor,
                    fontWeight = baseFontWeight
                )
            }
        }
    }
}
