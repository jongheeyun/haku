@file:OptIn(ExperimentalComposeUiApi::class)

package com.haku.app.core.canvas

import android.graphics.Paint
import android.graphics.Typeface
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.PointerType
import androidx.compose.ui.input.pointer.isSecondaryPressed
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.haku.app.data.GridStyle
import com.haku.app.data.GuideStroke
import com.haku.app.data.StylusPreferences
import kotlinx.coroutines.delay

private fun PointerType.toStylusKind(): StylusPointerKind = when (this) {
    PointerType.Stylus -> StylusPointerKind.STYLUS
    PointerType.Eraser -> StylusPointerKind.ERASER
    PointerType.Touch -> StylusPointerKind.TOUCH
    PointerType.Mouse -> StylusPointerKind.MOUSE
    else -> StylusPointerKind.UNKNOWN
}

/**
 * Square Japanese Genkouyoushi (원고지) tracing canvas tailored for Galaxy S26 + S Pen.
 * Features:
 * - High-frequency historical pointer sampling for smooth cursive kana strokes
 * - S Pen palm rejection (ignores palm/finger touches when enabled)
 * - Pressure-sensitive fountain/brush ink thickness
 * - Animated stroke-order playback and numbered stroke-start indicators
 * - Revealable reference glyph overlay (great for S Pen self-graded quizzes)
 */
@Composable
fun CharacterTracingCanvas(
    symbol: String,
    guideStrokes: List<GuideStroke>,
    preferences: StylusPreferences,
    controller: CanvasInkController,
    strokeVersion: Int,
    onInkChanged: () -> Unit,
    modifier: Modifier = Modifier,
    eraserActive: Boolean = false,
    showWatermark: Boolean = true,
    revealOverlaySymbol: String? = null,
    animateTrigger: Int = 0,
    onStylusDetected: () -> Unit = {}
) {
    val density = LocalDensity.current
    val baseStrokeWidthPx = with(density) { (7.5f * preferences.strokeThickness).dp.toPx() }
    val eraserRadiusPx = with(density) { 22.dp.toPx() }

    var activePoints by remember { mutableStateOf<List<StylusPoint>>(emptyList()) }
    var activeIsStylus by remember { mutableStateOf(false) }
    var redrawTick by remember { mutableIntStateOf(0) }
    var stylusSeen by remember { mutableStateOf(false) }

    // Animated stroke-order playback state
    var animatingStrokeIndex by remember(symbol) { mutableIntStateOf(-1) }
    val strokeProgress = remember(symbol) { Animatable(0f) }

    LaunchedEffect(animateTrigger, symbol) {
        if (animateTrigger > 0 && guideStrokes.isNotEmpty()) {
            for (idx in guideStrokes.indices) {
                animatingStrokeIndex = idx
                strokeProgress.snapTo(0f)
                strokeProgress.animateTo(
                    targetValue = 1f,
                    animationSpec = tween(durationMillis = 520, easing = LinearEasing)
                )
                delay(180)
            }
            delay(350)
            animatingStrokeIndex = -1
        }
    }

    val paperBg = Color(0xFFFFFDF8)
    val borderColor = Color(0xFFD9CFC1)
    val guideLineColor = Color(0xFFE0D5C5)
    val accentRed = Color(0xFFC84B31)

    Box(
        modifier = modifier
            .fillMaxWidth()
            .aspectRatio(1f)
            .clip(RoundedCornerShape(20.dp))
            .background(paperBg)
            .border(1.5.dp, borderColor, RoundedCornerShape(20.dp))
    ) {
        Canvas(
            modifier = Modifier
                .fillMaxSize()
                .pointerInput(
                    preferences.palmRejectionEnabled,
                    preferences.inkPalette,
                    preferences.strokeThickness,
                    eraserActive,
                    controller
                ) {
                    awaitPointerEventScope {
                        var activePointerId: Long? = null
                        var currentAction = PointerAction.IGNORE
                        var currentPoints = mutableListOf<StylusPoint>()
                        var currentIsStylus = false

                        while (true) {
                            val event = awaitPointerEvent(PointerEventPass.Initial)
                            val changes = event.changes

                            // Handle new pointer down
                            if (activePointerId == null) {
                                val down = changes.firstOrNull { it.pressed && !it.previousPressed }
                                if (down != null) {
                                    val kind = down.type.toStylusKind()
                                    if (kind == StylusPointerKind.STYLUS && !stylusSeen) {
                                        stylusSeen = true
                                        onStylusDetected()
                                    }
                                    val action = StylusEngine.resolvePointerAction(
                                        pointerKind = kind,
                                        palmRejectionEnabled = preferences.palmRejectionEnabled,
                                        eraserToolActive = eraserActive,
                                        stylusEraserButtonHeld = event.buttons.isSecondaryPressed
                                    )
                                    if (action != PointerAction.IGNORE) {
                                        down.consume()
                                        activePointerId = down.id.value
                                        currentAction = action
                                        currentIsStylus = (kind == StylusPointerKind.STYLUS)
                                        if (action == PointerAction.ERASE) {
                                            if (controller.eraseAt(down.position.x, down.position.y, eraserRadiusPx)) {
                                                redrawTick++
                                                onInkChanged()
                                            }
                                        } else {
                                            currentPoints = mutableListOf(
                                                StylusPoint(
                                                    x = down.position.x,
                                                    y = down.position.y,
                                                    pressure = down.pressure,
                                                    timestampMs = down.uptimeMillis
                                                )
                                            )
                                            activeIsStylus = currentIsStylus
                                            activePoints = currentPoints.toList()
                                        }
                                    }
                                }
                            } else {
                                val tracked = changes.firstOrNull { it.id.value == activePointerId }
                                if (tracked == null) {
                                    activePointerId = null
                                    continue
                                }
                                tracked.consume()

                                if (tracked.pressed) {
                                    if (currentAction == PointerAction.ERASE) {
                                        if (controller.eraseAt(tracked.position.x, tracked.position.y, eraserRadiusPx)) {
                                            redrawTick++
                                            onInkChanged()
                                        }
                                    } else if (currentAction == PointerAction.DRAW) {
                                        // Sample historical high-refresh stylus points (240Hz+ on Galaxy S26)
                                        for (hist in tracked.historical) {
                                            if (StylusEngine.shouldAcceptSample(
                                                    currentPoints.lastOrNull(),
                                                    hist.position.x,
                                                    hist.position.y
                                                )
                                            ) {
                                                currentPoints.add(
                                                    StylusPoint(
                                                        x = hist.position.x,
                                                        y = hist.position.y,
                                                        pressure = tracked.pressure,
                                                        timestampMs = hist.uptimeMillis
                                                    )
                                                )
                                            }
                                        }
                                        if (StylusEngine.shouldAcceptSample(
                                                currentPoints.lastOrNull(),
                                                tracked.position.x,
                                                tracked.position.y
                                            )
                                        ) {
                                            currentPoints.add(
                                                StylusPoint(
                                                    x = tracked.position.x,
                                                    y = tracked.position.y,
                                                    pressure = tracked.pressure,
                                                    timestampMs = tracked.uptimeMillis
                                                )
                                            )
                                        }
                                        activePoints = currentPoints.toList()
                                    }
                                } else {
                                    // Pointer lifted
                                    if (currentAction == PointerAction.DRAW && currentPoints.isNotEmpty()) {
                                        controller.commitStroke(
                                            InkStroke(
                                                points = currentPoints.toList(),
                                                colorHex = preferences.inkPalette.colorHex,
                                                baseWidthPx = baseStrokeWidthPx,
                                                isStylus = currentIsStylus,
                                                isEraser = false
                                            )
                                        )
                                        redrawTick++
                                        onInkChanged()
                                    }
                                    activePoints = emptyList()
                                    activePointerId = null
                                    currentAction = PointerAction.IGNORE
                                }
                            }
                        }
                    }
                }
        ) {
            // Read state ticks so Compose invalidates cleanly on undo/clear
            val unusedTick = strokeVersion + redrawTick
            if (unusedTick < 0) return@Canvas

            // 1. Paper Grid (원고지)
            drawGenkouyoushiGrid(preferences.gridStyle, guideLineColor)

            // 2. Watermark character guide
            if (showWatermark && preferences.guideOpacity > 0.01f) {
                drawCenteredCharacter(
                    symbol = symbol,
                    color = Color(0xFF1C1B1F).copy(alpha = preferences.guideOpacity)
                )
            }

            // 3. Numbered stroke-start indicators (subtle & beginner-friendly)
            if (showWatermark && preferences.showStrokeNumbers && guideStrokes.isNotEmpty()) {
                drawStrokeStartNumbers(guideStrokes, accentRed.copy(alpha = 0.72f))
            }

            // 4. Animated stroke-order guide playback
            if (animatingStrokeIndex >= 0) {
                drawAnimatedStrokeGuides(
                    guideStrokes = guideStrokes,
                    currentIndex = animatingStrokeIndex,
                    currentProgress = strokeProgress.value,
                    accentColor = accentRed
                )
            }

            // 5. Committed user ink strokes
            for (stroke in controller.strokes) {
                drawPressureInkStroke(stroke)
            }

            // 6. Active stroke in progress
            if (activePoints.isNotEmpty()) {
                drawPressureInkStroke(
                    InkStroke(
                        points = activePoints,
                        colorHex = preferences.inkPalette.colorHex,
                        baseWidthPx = baseStrokeWidthPx,
                        isStylus = activeIsStylus
                    )
                )
            }

            // 7. Quiz self-check answer overlay (red hanko ink over user handwriting)
            if (!revealOverlaySymbol.isNullOrEmpty()) {
                drawCenteredCharacter(
                    symbol = revealOverlaySymbol,
                    color = accentRed.copy(alpha = 0.42f)
                )
            }
        }

        // Subtle status pill in top-left corner
        Surface(
            modifier = Modifier
                .align(Alignment.TopStart)
                .padding(10.dp),
            shape = RoundedCornerShape(999.dp),
            color = if (preferences.palmRejectionEnabled) {
                MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.92f)
            } else {
                Color(0xFFF3ECE1).copy(alpha = 0.92f)
            }
        ) {
            Text(
                text = when {
                    eraserActive -> "지우개 모드"
                    preferences.palmRejectionEnabled -> "S펜 전용 · 팜 리젝션 ON"
                    else -> "S펜 · 터치 겸용"
                },
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                fontSize = 11.sp,
                fontWeight = FontWeight.Medium,
                color = if (preferences.palmRejectionEnabled) {
                    MaterialTheme.colorScheme.onPrimaryContainer
                } else {
                    Color(0xFF5D5348)
                }
            )
        }
    }
}

/**
 * Multi-character horizontal practice row (원고지 노트 한 줄) for the Practice Notebook (연습장).
 * Great for repeating a single character across boxes OR tracing/writing whole Japanese words!
 */
@Composable
fun WordPracticeRowCanvas(
    cells: List<String>,
    guideOpacity: Float,
    preferences: StylusPreferences,
    controller: CanvasInkController,
    strokeVersion: Int,
    onInkChanged: () -> Unit,
    modifier: Modifier = Modifier,
    rowHeight: Dp = 108.dp,
    eraserActive: Boolean = false
) {
    val density = LocalDensity.current
    val baseStrokeWidthPx = with(density) { (4.8f * preferences.strokeThickness).dp.toPx() }
    val eraserRadiusPx = with(density) { 18.dp.toPx() }

    var activePoints by remember { mutableStateOf<List<StylusPoint>>(emptyList()) }
    var activeIsStylus by remember { mutableStateOf(false) }
    var redrawTick by remember { mutableIntStateOf(0) }

    val paperBg = Color(0xFFFFFDF8)
    val borderColor = Color(0xFFD9CFC1)
    val guideColor = Color(0xFFE6DDD0)

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(rowHeight)
            .clip(RoundedCornerShape(14.dp))
            .background(paperBg)
            .border(1.2.dp, borderColor, RoundedCornerShape(14.dp))
    ) {
        Canvas(
            modifier = Modifier
                .fillMaxSize()
                .pointerInput(
                    preferences.palmRejectionEnabled,
                    preferences.inkPalette,
                    preferences.strokeThickness,
                    eraserActive,
                    controller
                ) {
                    awaitPointerEventScope {
                        var activePointerId: Long? = null
                        var currentAction = PointerAction.IGNORE
                        var currentPoints = mutableListOf<StylusPoint>()
                        var currentIsStylus = false

                        while (true) {
                            val event = awaitPointerEvent(PointerEventPass.Initial)
                            val changes = event.changes

                            if (activePointerId == null) {
                                val down = changes.firstOrNull { it.pressed && !it.previousPressed }
                                if (down != null) {
                                    val kind = down.type.toStylusKind()
                                    val action = StylusEngine.resolvePointerAction(
                                        pointerKind = kind,
                                        palmRejectionEnabled = preferences.palmRejectionEnabled,
                                        eraserToolActive = eraserActive,
                                        stylusEraserButtonHeld = event.buttons.isSecondaryPressed
                                    )
                                    if (action != PointerAction.IGNORE) {
                                        down.consume()
                                        activePointerId = down.id.value
                                        currentAction = action
                                        currentIsStylus = (kind == StylusPointerKind.STYLUS)
                                        if (action == PointerAction.ERASE) {
                                            if (controller.eraseAt(down.position.x, down.position.y, eraserRadiusPx)) {
                                                redrawTick++
                                                onInkChanged()
                                            }
                                        } else {
                                            currentPoints = mutableListOf(
                                                StylusPoint(down.position.x, down.position.y, down.pressure, down.uptimeMillis)
                                            )
                                            activeIsStylus = currentIsStylus
                                            activePoints = currentPoints.toList()
                                        }
                                    }
                                }
                            } else {
                                val tracked = changes.firstOrNull { it.id.value == activePointerId }
                                if (tracked == null) {
                                    activePointerId = null
                                    continue
                                }
                                tracked.consume()

                                if (tracked.pressed) {
                                    if (currentAction == PointerAction.ERASE) {
                                        if (controller.eraseAt(tracked.position.x, tracked.position.y, eraserRadiusPx)) {
                                            redrawTick++
                                            onInkChanged()
                                        }
                                    } else if (currentAction == PointerAction.DRAW) {
                                        for (hist in tracked.historical) {
                                            if (StylusEngine.shouldAcceptSample(currentPoints.lastOrNull(), hist.position.x, hist.position.y)) {
                                                currentPoints.add(StylusPoint(hist.position.x, hist.position.y, tracked.pressure, hist.uptimeMillis))
                                            }
                                        }
                                        if (StylusEngine.shouldAcceptSample(currentPoints.lastOrNull(), tracked.position.x, tracked.position.y)) {
                                            currentPoints.add(StylusPoint(tracked.position.x, tracked.position.y, tracked.pressure, tracked.uptimeMillis))
                                        }
                                        activePoints = currentPoints.toList()
                                    }
                                } else {
                                    if (currentAction == PointerAction.DRAW && currentPoints.isNotEmpty()) {
                                        controller.commitStroke(
                                            InkStroke(
                                                points = currentPoints.toList(),
                                                colorHex = preferences.inkPalette.colorHex,
                                                baseWidthPx = baseStrokeWidthPx,
                                                isStylus = currentIsStylus
                                            )
                                        )
                                        redrawTick++
                                        onInkChanged()
                                    }
                                    activePoints = emptyList()
                                    activePointerId = null
                                    currentAction = PointerAction.IGNORE
                                }
                            }
                        }
                    }
                }
        ) {
            val tick = strokeVersion + redrawTick
            if (tick < 0) return@Canvas

            val cellCount = cells.size.coerceAtLeast(1)
            val cellW = size.width / cellCount
            val dash = PathEffect.dashPathEffect(floatArrayOf(8f, 8f), 0f)

            // Draw cells + faint character guides
            for (i in 0 until cellCount) {
                val left = i * cellW
                if (i > 0) {
                    drawLine(
                        color = borderColor,
                        start = Offset(left, 0f),
                        end = Offset(left, size.height),
                        strokeWidth = 1.5f
                    )
                }
                if (preferences.gridStyle != GridStyle.BLANK) {
                    // Horizontal & vertical dotted centerlines per cell
                    drawLine(
                        color = guideColor,
                        start = Offset(left + cellW / 2f, 6f),
                        end = Offset(left + cellW / 2f, size.height - 6f),
                        strokeWidth = 1.2f,
                        pathEffect = dash
                    )
                    drawLine(
                        color = guideColor,
                        start = Offset(left + 6f, size.height / 2f),
                        end = Offset(left + cellW - 6f, size.height / 2f),
                        strokeWidth = 1.2f,
                        pathEffect = dash
                    )
                }

                val glyph = cells[i]
                if (glyph.isNotBlank() && guideOpacity > 0.01f) {
                    drawCellCharacter(
                        symbol = glyph,
                        centerX = left + cellW / 2f,
                        centerY = size.height / 2f,
                        cellSize = minOf(cellW, size.height),
                        color = Color(0xFF1C1B1F).copy(alpha = guideOpacity)
                    )
                }
            }

            // Draw strokes
            for (stroke in controller.strokes) {
                drawPressureInkStroke(stroke)
            }
            if (activePoints.isNotEmpty()) {
                drawPressureInkStroke(
                    InkStroke(
                        points = activePoints,
                        colorHex = preferences.inkPalette.colorHex,
                        baseWidthPx = baseStrokeWidthPx,
                        isStylus = activeIsStylus
                    )
                )
            }
        }
    }
}

private fun DrawScope.drawGenkouyoushiGrid(style: GridStyle, color: Color) {
    if (style == GridStyle.BLANK) return
    val dash = PathEffect.dashPathEffect(floatArrayOf(14f, 12f), 0f)
    val midX = size.width / 2f
    val midY = size.height / 2f

    // Inner margin frame
    val pad = size.width * 0.08f
    drawRect(
        color = color.copy(alpha = 0.55f),
        topLeft = Offset(pad, pad),
        size = androidx.compose.ui.geometry.Size(size.width - pad * 2, size.height - pad * 2),
        style = Stroke(width = 1.5f)
    )

    // Crosshairs
    drawLine(color, Offset(midX, pad), Offset(midX, size.height - pad), strokeWidth = 2f, pathEffect = dash)
    drawLine(color, Offset(pad, midY), Offset(size.width - pad, midY), strokeWidth = 2f, pathEffect = dash)

    if (style == GridStyle.DOTTED_QUAD) {
        val faint = color.copy(alpha = 0.45f)
        drawLine(faint, Offset(pad, pad), Offset(size.width - pad, size.height - pad), strokeWidth = 1.5f, pathEffect = dash)
        drawLine(faint, Offset(size.width - pad, pad), Offset(pad, size.height - pad), strokeWidth = 1.5f, pathEffect = dash)
    }
}

private fun DrawScope.drawCenteredCharacter(symbol: String, color: Color) {
    drawCellCharacter(
        symbol = symbol,
        centerX = size.width / 2f,
        centerY = size.height / 2f,
        cellSize = minOf(size.width, size.height),
        color = color
    )
}

private fun DrawScope.drawCellCharacter(
    symbol: String,
    centerX: Float,
    centerY: Float,
    cellSize: Float,
    color: Color
) {
    drawIntoCanvas { canvas ->
        val paint = Paint().apply {
            isAntiAlias = true
            this.color = color.toArgb()
            textSize = cellSize * 0.68f
            textAlign = Paint.Align.CENTER
            typeface = Typeface.create(Typeface.SERIF, Typeface.NORMAL)
        }
        val fm = paint.fontMetrics
        val baseline = centerY - (fm.ascent + fm.descent) / 2f
        canvas.nativeCanvas.drawText(symbol, centerX, baseline, paint)
    }
}

private fun DrawScope.drawStrokeStartNumbers(
    guideStrokes: List<GuideStroke>,
    badgeColor: Color
) {
    val radius = (size.width * 0.032f).coerceIn(10f, 18f)
    guideStrokes.forEachIndexed { index, stroke ->
        val start = stroke.points.firstOrNull() ?: return@forEachIndexed
        val cx = start.x * size.width
        val cy = start.y * size.height

        // Subtle dashed path hint for beginners
        if (stroke.points.size >= 2) {
            val path = Path().apply {
                moveTo(cx, cy)
                for (i in 1 until stroke.points.size) {
                    lineTo(stroke.points[i].x * size.width, stroke.points[i].y * size.height)
                }
            }
            drawPath(
                path = path,
                color = badgeColor.copy(alpha = 0.22f),
                style = Stroke(
                    width = 3.5f,
                    cap = StrokeCap.Round,
                    join = StrokeJoin.Round,
                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 10f), 0f)
                )
            )
        }

        // Numbered start circle
        drawCircle(
            color = badgeColor,
            radius = radius,
            center = Offset(cx, cy)
        )
        drawIntoCanvas { canvas ->
            val paint = Paint().apply {
                isAntiAlias = true
                color = android.graphics.Color.WHITE
                textSize = radius * 1.25f
                textAlign = Paint.Align.CENTER
                typeface = Typeface.DEFAULT_BOLD
            }
            val fm = paint.fontMetrics
            val baseline = cy - (fm.ascent + fm.descent) / 2f
            canvas.nativeCanvas.drawText("${index + 1}", cx, baseline, paint)
        }
    }
}

private fun DrawScope.drawAnimatedStrokeGuides(
    guideStrokes: List<GuideStroke>,
    currentIndex: Int,
    currentProgress: Float,
    accentColor: Color
) {
    val strokeW = (size.width * 0.036f).coerceIn(10f, 22f)
    for (i in 0..currentIndex.coerceAtMost(guideStrokes.lastIndex)) {
        val pts = guideStrokes[i].points
        if (pts.size < 2) continue
        val progress = if (i < currentIndex) 1f else currentProgress.coerceIn(0f, 1f)
        val totalSegs = pts.size - 1
        val scaled = progress * totalSegs
        val fullSegs = scaled.toInt().coerceAtMost(totalSegs)
        val remainder = scaled - fullSegs

        val path = Path().apply {
            moveTo(pts[0].x * size.width, pts[0].y * size.height)
            for (seg in 1..fullSegs) {
                lineTo(pts[seg].x * size.width, pts[seg].y * size.height)
            }
            if (fullSegs < totalSegs && remainder > 0f) {
                val p0 = pts[fullSegs]
                val p1 = pts[fullSegs + 1]
                val nx = p0.x + (p1.x - p0.x) * remainder
                val ny = p0.y + (p1.y - p0.y) * remainder
                lineTo(nx * size.width, ny * size.height)
            }
        }
        drawPath(
            path = path,
            color = if (i == currentIndex) accentColor.copy(alpha = 0.85f) else accentColor.copy(alpha = 0.40f),
            style = Stroke(width = strokeW, cap = StrokeCap.Round, join = StrokeJoin.Round)
        )
    }
}

private fun DrawScope.drawPressureInkStroke(stroke: InkStroke) {
    val pts = stroke.points
    if (pts.isEmpty()) return
    val inkColor = Color(stroke.colorHex)

    if (pts.size == 1) {
        val w = StylusEngine.computeSegmentWidth(stroke.baseWidthPx, pts[0].pressure, stroke.isStylus, stroke.isEraser)
        drawCircle(color = inkColor, radius = w / 2f, center = Offset(pts[0].x, pts[0].y))
        return
    }

    // Smooth variable-width curve segments using midpoint interpolation
    for (i in 0 until pts.lastIndex) {
        val p0 = pts[i]
        val p1 = pts[i + 1]
        val avgPressure = (p0.pressure + p1.pressure) / 2f
        val segWidth = StylusEngine.computeSegmentWidth(
            baseWidthPx = stroke.baseWidthPx,
            pressure = avgPressure,
            isStylus = stroke.isStylus,
            isEraser = stroke.isEraser
        )
        drawLine(
            color = inkColor,
            start = Offset(p0.x, p0.y),
            end = Offset(p1.x, p1.y),
            strokeWidth = segWidth,
            cap = StrokeCap.Round
        )
    }
}
