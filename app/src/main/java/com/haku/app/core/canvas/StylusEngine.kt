package com.haku.app.core.canvas

import kotlin.math.hypot

enum class StylusPointerKind {
    STYLUS,
    ERASER,
    TOUCH,
    MOUSE,
    UNKNOWN
}

enum class PointerAction {
    DRAW,
    ERASE,
    IGNORE
}

data class StylusPoint(
    val x: Float,
    val y: Float,
    val pressure: Float = 0.5f,
    val timestampMs: Long = 0L
)

data class InkStroke(
    val points: List<StylusPoint>,
    val colorHex: Long,
    val baseWidthPx: Float,
    val isStylus: Boolean,
    val isEraser: Boolean = false
)

object StylusEngine {

    /**
     * Determines how an incoming pointer should be handled on the canvas.
     * Supports Galaxy S26 S Pen palm rejection (ignoring finger/palm touches when enabled),
     * automatic eraser detection for stylus eraser end, and stylus side-button erasing.
     */
    fun resolvePointerAction(
        pointerKind: StylusPointerKind,
        palmRejectionEnabled: Boolean,
        eraserToolActive: Boolean,
        stylusEraserButtonHeld: Boolean = false
    ): PointerAction {
        if (pointerKind == StylusPointerKind.ERASER) {
            return PointerAction.ERASE
        }
        if (palmRejectionEnabled && pointerKind == StylusPointerKind.TOUCH) {
            return PointerAction.IGNORE
        }
        if (pointerKind == StylusPointerKind.STYLUS && stylusEraserButtonHeld) {
            return PointerAction.ERASE
        }
        return if (eraserToolActive) PointerAction.ERASE else PointerAction.DRAW
    }

    /**
     * Maps normalized stylus pressure (0f..1f) into natural ink stroke width.
     * S Pen produces fine tapered lines on light strokes and richer brush strokes on firm pressure.
     */
    fun computeSegmentWidth(
        baseWidthPx: Float,
        pressure: Float,
        isStylus: Boolean,
        isEraser: Boolean
    ): Float {
        if (isEraser) {
            return (baseWidthPx * 2.6f).coerceAtLeast(18f)
        }
        if (!isStylus) {
            return baseWidthPx
        }
        val clamped = pressure.coerceIn(0.05f, 1.0f)
        // Smooth ease curve so light S Pen contact still feels responsive
        val scale = 0.42f + (clamped * 1.15f)
        return (baseWidthPx * scale).coerceIn(baseWidthPx * 0.4f, baseWidthPx * 1.65f)
    }

    /**
     * Filters sub-pixel noise while preserving crisp high-frequency stylus motion.
     */
    fun shouldAcceptSample(
        previous: StylusPoint?,
        x: Float,
        y: Float,
        minDistancePx: Float = 1.75f
    ): Boolean {
        if (previous == null) return true
        return hypot((x - previous.x).toDouble(), (y - previous.y).toDouble()) >= minDistancePx
    }

    /**
     * Returns true if a stroke passes near an eraser point within the given radius.
     */
    fun strokeHitsPoint(stroke: InkStroke, x: Float, y: Float, radiusPx: Float): Boolean {
        return stroke.points.any { pt ->
            hypot((pt.x - x).toDouble(), (pt.y - y).toDouble()) <= radiusPx
        }
    }
}

class CanvasInkController {
    private val _strokes = mutableListOf<InkStroke>()
    private val _redoStack = mutableListOf<InkStroke>()

    val strokes: List<InkStroke> get() = _strokes.toList()
    val canUndo: Boolean get() = _strokes.isNotEmpty()
    val canRedo: Boolean get() = _redoStack.isNotEmpty()
    val strokeCount: Int get() = _strokes.size

    fun commitStroke(stroke: InkStroke) {
        if (stroke.points.isEmpty()) return
        _strokes.add(stroke)
        _redoStack.clear()
    }

    fun eraseAt(x: Float, y: Float, radiusPx: Float): Boolean {
        val toRemove = _strokes.filter { StylusEngine.strokeHitsPoint(it, x, y, radiusPx) }
        if (toRemove.isEmpty()) return false
        _strokes.removeAll(toRemove)
        return true
    }

    fun undo(): Boolean {
        if (_strokes.isEmpty()) return false
        val removed = _strokes.removeAt(_strokes.lastIndex)
        _redoStack.add(removed)
        return true
    }

    fun redo(): Boolean {
        if (_redoStack.isEmpty()) return false
        val restored = _redoStack.removeAt(_redoStack.lastIndex)
        _strokes.add(restored)
        return true
    }

    fun clear() {
        _strokes.clear()
        _redoStack.clear()
    }
}
