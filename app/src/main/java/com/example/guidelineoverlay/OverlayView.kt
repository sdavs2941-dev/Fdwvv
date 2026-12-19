package com.example.guidelineoverlay

import android.content.Context
import android.graphics.Canvas
import android.view.MotionEvent
import android.view.View
import kotlin.math.hypot

/**
 * View transparente responsável por desenhar as linhas-guia e permitir
 * o ajuste manual dos pontos de origem e direção por gesto de arraste.
 */
class OverlayView(context: Context) : View(context) {

    private val renderer: GuidelineRenderer
    private val touchRadiusPx: Float

    var mode: GuidelineMode = GuidelineMode.STRAIGHT
        set(value) {
            field = value
            invalidate()
        }

    // Coordenadas iniciais em -1 para serem centralizadas no primeiro layout
    private var originX = -1f
    private var originY = -1f
    private var targetX = -1f
    private var targetY = -1f

    // Estado de arraste
    private enum class DragTarget { NONE, ORIGIN, TARGET }
    private var activeDrag = DragTarget.NONE

    init {
        val res = context.resources
        renderer = GuidelineRenderer(
            strokeWidthPx = res.getDimension(R.dimen.guideline_stroke_width),
            originRadiusPx = res.getDimension(R.dimen.origin_marker_radius),
            targetRadiusPx = res.getDimension(R.dimen.target_marker_radius),
            dashLengthPx = res.getDimension(R.dimen.dash_length),
            dashGapPx = res.getDimension(R.dimen.dash_gap)
        )
        touchRadiusPx = res.getDimension(R.dimen.touch_drag_radius)
    }

    override fun onSizeChanged(w: Int, h: Int, oldw: Int, oldh: Int) {
        super.onSizeChanged(w, h, oldw, oldh)
        // Define posições padrão proporcionais à tela na primeira exibição
        if (originX < 0f || originY < 0f) {
            originX = w * 0.5f
            originY = h * 0.7f
        }
        if (targetX < 0f || targetY < 0f) {
            targetX = w * 0.5f
            targetY = h * 0.35f
        }
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        if (width == 0 || height == 0) return

        renderer.draw(
            canvas = canvas,
            width = width,
            height = height,
            originX = originX,
            originY = originY,
            targetX = targetX,
            targetY = targetY,
            mode = mode
        )
    }

    override fun onTouchEvent(event: MotionEvent): Boolean {
        val x = event.x
        val y = event.y

        when (event.actionMasked) {
            MotionEvent.ACTION_DOWN -> {
                val distOrigin = hypot(x - originX, y - originY)
                val distTarget = hypot(x - targetX, y - targetY)

                activeDrag = when {
                    distOrigin <= touchRadiusPx && distOrigin <= distTarget -> DragTarget.ORIGIN
                    distTarget <= touchRadiusPx -> DragTarget.TARGET
                    else -> DragTarget.NONE
                }
                return activeDrag != DragTarget.NONE
            }

            MotionEvent.ACTION_MOVE -> {
                when (activeDrag) {
                    DragTarget.ORIGIN -> {
                        originX = x.coerceIn(0f, width.toFloat())
                        originY = y.coerceIn(0f, height.toFloat())
                        invalidate()
                        return true
                    }
                    DragTarget.TARGET -> {
                        targetX = x.coerceIn(0f, width.toFloat())
                        targetY = y.coerceIn(0f, height.toFloat())
                        invalidate()
                        return true
                    }
                    DragTarget.NONE -> return false
                }
            }

            MotionEvent.ACTION_UP, MotionEvent.ACTION_CANCEL -> {
                val wasDragging = activeDrag != DragTarget.NONE
                activeDrag = DragTarget.NONE
                if (wasDragging) {
                    performClick()
                }
                return wasDragging
            }
        }
        return super.onTouchEvent(event)
    }

    override fun performClick(): Boolean {
        super.performClick()
        return true
    }

    /**
     * Alterna entre o modo reto e o modo com reflexão.
     */
    fun toggleMode(): GuidelineMode {
        mode = if (mode == GuidelineMode.STRAIGHT) {
            GuidelineMode.REFLECTED
        } else {
            GuidelineMode.STRAIGHT
        }
        return mode
    }
}
