package com.example.guidelineoverlay

import android.graphics.Canvas
import android.graphics.Color
import android.graphics.DashPathEffect
import android.graphics.Paint
import kotlin.math.abs

/**
 * Modos de renderização suportados pelo overlay.
 */
enum class GuidelineMode {
    STRAIGHT,   // Linha reta estendida da origem na direção de mira
    REFLECTED   // Linha com cálculo de colisão na borda da tela e segunda linha refletida
}

/**
 * Responsável pelo cálculo geométrico e desenho das linhas-guia no Canvas.
 */
class GuidelineRenderer(
    strokeWidthPx: Float,
    private val originRadiusPx: Float,
    private val targetRadiusPx: Float,
    dashLengthPx: Float,
    dashGapPx: Float
) {
    // Pintura da linha principal (reta ou incidente)
    private val primaryLinePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.argb(220, 0, 229, 255) // Ciano translúcido
        strokeWidth = strokeWidthPx
        style = Paint.Style.STROKE
        strokeCap = Paint.Cap.ROUND
    }

    // Pintura da linha refletida (tracejada para fácil distinção visual)
    private val reflectedLinePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.argb(220, 255, 193, 7) // Âmbar translúcido
        strokeWidth = strokeWidthPx
        style = Paint.Style.STROKE
        strokeCap = Paint.Cap.ROUND
        pathEffect = DashPathEffect(floatArrayOf(dashLengthPx, dashGapPx), 0f)
    }

    // Pintura do marcador de origem
    private val originPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.argb(230, 0, 229, 255)
        style = Paint.Style.FILL
    }

    // Pintura do marcador de direção (ponto de mira)
    private val targetPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.argb(230, 255, 255, 255)
        style = Paint.Style.STROKE
        strokeWidth = strokeWidthPx
    }

    /**
     * Desenha a linha-guia de acordo com o modo selecionado.
     */
    fun draw(
        canvas: Canvas,
        width: Int,
        height: Int,
        originX: Float,
        originY: Float,
        targetX: Float,
        targetY: Float,
        mode: GuidelineMode
    ) {
        val dx = targetX - originX
        val dy = targetY - originY

        // Evita divisão por zero caso os pontos estejam sobrepostos
        if (abs(dx) < 0.001f && abs(dy) < 0.001f) {
            drawMarkers(canvas, originX, originY, targetX, targetY)
            return
        }

        val w = width.toFloat()
        val h = height.toFloat()

        // Calcula o primeiro ponto de interseção com as bordas da tela
        val hit = findBoundaryIntersection(originX, originY, dx, dy, w, h)

        if (hit != null) {
            // Desenha a primeira linha (da origem até a borda)
            canvas.drawLine(originX, originY, hit.x, hit.y, primaryLinePaint)

            // Se estiver no modo reflexão, calcula o vetor refletido e desenha a segunda linha
            if (mode == GuidelineMode.REFLECTED) {
                val reflectedDx = if (hit.hitVerticalEdge) -dx else dx
                val reflectedDy = if (hit.hitVerticalEdge) dy else -dy

                // Pequeno deslocamento interno para não colidir com a mesma borda em t = 0
                val startX = hit.x + reflectedDx * 0.001f
                val startY = hit.y + reflectedDy * 0.001f

                val secondHit = findBoundaryIntersection(startX, startY, reflectedDx, reflectedDy, w, h)
                if (secondHit != null) {
                    canvas.drawLine(hit.x, hit.y, secondHit.x, secondHit.y, reflectedLinePaint)
                }
            }
        }

        drawMarkers(canvas, originX, originY, targetX, targetY)
    }

    private fun drawMarkers(
        canvas: Canvas,
        originX: Float,
        originY: Float,
        targetX: Float,
        targetY: Float
    ) {
        canvas.drawCircle(originX, originY, originRadiusPx, originPaint)
        canvas.drawCircle(targetX, targetY, targetRadiusPx, targetPaint)
    }

    /**
     * Calcula a interseção do raio P(t) = (x, y) + t * (dx, dy) com as 4 bordas da tela.
     */
    private fun findBoundaryIntersection(
        x: Float,
        y: Float,
        dx: Float,
        dy: Float,
        width: Float,
        height: Float
    ): HitResult? {
        var minT = Float.MAX_VALUE
        var hitX = x
        var hitY = y
        var hitVertical = false

        // Borda esquerda (x = 0)
        if (dx < -0.0001f) {
            val t = (0f - x) / dx
            val yAtT = y + t * dy
            if (t > 0f && t < minT && yAtT in 0f..height) {
                minT = t
                hitX = 0f
                hitY = yAtT
                hitVertical = true
            }
        }

        // Borda direita (x = width)
        if (dx > 0.0001f) {
            val t = (width - x) / dx
            val yAtT = y + t * dy
            if (t > 0f && t < minT && yAtT in 0f..height) {
                minT = t
                hitX = width
                hitY = yAtT
                hitVertical = true
            }
        }

        // Borda superior (y = 0)
        if (dy < -0.0001f) {
            val t = (0f - y) / dy
            val xAtT = x + t * dx
            if (t > 0f && t < minT && xAtT in 0f..width) {
                minT = t
                hitX = xAtT
                hitY = 0f
                hitVertical = false
            }
        }

        // Borda inferior (y = height)
        if (dy > 0.0001f) {
            val t = (height - y) / dy
            val xAtT = x + t * dx
            if (t > 0f && t < minT && xAtT in 0f..width) {
                minT = t
                hitX = xAtT
                hitY = height
                hitVertical = false
            }
        }

        return if (minT < Float.MAX_VALUE) {
            HitResult(hitX, hitY, hitVertical)
        } else {
            null
        }
    }

    private data class HitResult(
        val x: Float,
        val y: Float,
        val hitVerticalEdge: Boolean
    )
}
