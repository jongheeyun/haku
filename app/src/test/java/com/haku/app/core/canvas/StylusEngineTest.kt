package com.haku.app.core.canvas

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class StylusEngineTest {

    @Test
    fun palmRejectionIgnoresTouchButAcceptsStylusAndEraser() {
        assertEquals(
            PointerAction.IGNORE,
            StylusEngine.resolvePointerAction(
                pointerKind = StylusPointerKind.TOUCH,
                palmRejectionEnabled = true,
                eraserToolActive = false
            )
        )
        assertEquals(
            PointerAction.DRAW,
            StylusEngine.resolvePointerAction(
                pointerKind = StylusPointerKind.STYLUS,
                palmRejectionEnabled = true,
                eraserToolActive = false
            )
        )
        assertEquals(
            PointerAction.ERASE,
            StylusEngine.resolvePointerAction(
                pointerKind = StylusPointerKind.STYLUS,
                palmRejectionEnabled = true,
                eraserToolActive = false,
                stylusEraserButtonHeld = true
            )
        )
        assertEquals(
            PointerAction.ERASE,
            StylusEngine.resolvePointerAction(
                pointerKind = StylusPointerKind.ERASER,
                palmRejectionEnabled = true,
                eraserToolActive = false
            )
        )
    }

    @Test
    fun pressureScalesStylusStrokeWidthSmoothly() {
        val light = StylusEngine.computeSegmentWidth(10f, pressure = 0.1f, isStylus = true, isEraser = false)
        val medium = StylusEngine.computeSegmentWidth(10f, pressure = 0.5f, isStylus = true, isEraser = false)
        val firm = StylusEngine.computeSegmentWidth(10f, pressure = 0.95f, isStylus = true, isEraser = false)

        assertTrue("Firm S Pen pressure should yield wider stroke", firm > medium && medium > light)
        assertEquals(10f, StylusEngine.computeSegmentWidth(10f, pressure = 0.1f, isStylus = false, isEraser = false), 0.001f)
    }

    @Test
    fun canvasInkControllerHandlesUndoRedoAndEraser() {
        val controller = CanvasInkController()
        val stroke1 = InkStroke(
            points = listOf(StylusPoint(10f, 10f), StylusPoint(20f, 20f)),
            colorHex = 0xFF1C1B1F,
            baseWidthPx = 8f,
            isStylus = true
        )
        val stroke2 = InkStroke(
            points = listOf(StylusPoint(100f, 100f), StylusPoint(120f, 120f)),
            colorHex = 0xFF1C1B1F,
            baseWidthPx = 8f,
            isStylus = true
        )

        controller.commitStroke(stroke1)
        controller.commitStroke(stroke2)
        assertEquals(2, controller.strokeCount)
        assertTrue(controller.canUndo)

        assertTrue(controller.undo())
        assertEquals(1, controller.strokeCount)
        assertTrue(controller.canRedo)

        assertTrue(controller.redo())
        assertEquals(2, controller.strokeCount)

        // Erase near stroke1 only
        assertTrue(controller.eraseAt(12f, 12f, radiusPx = 10f))
        assertEquals(1, controller.strokeCount)
        assertFalse(controller.eraseAt(500f, 500f, radiusPx = 10f))

        controller.clear()
        assertEquals(0, controller.strokeCount)
    }
}
