package com.proyek.besar.ui

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Path
import android.util.AttributeSet
import android.view.View
import com.proyek.besar.data.local.PerformanceSnapshot

class PerformanceChartView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null
) : View(context, attrs) {

    private var points: List<PerformanceSnapshot> = emptyList()
    private val density = resources.displayMetrics.density

    private val gridPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.argb(45, 148, 163, 184)
        strokeWidth = 1f * density
    }
    private val labelPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.argb(180, 148, 163, 184)
        textSize = 11f * density
    }
    private val ramPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#38BDF8")
        strokeWidth = 2.5f * density
        style = Paint.Style.STROKE
        strokeCap = Paint.Cap.ROUND
        strokeJoin = Paint.Join.ROUND
    }
    private val ramFillPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.argb(45, 56, 189, 248)
        style = Paint.Style.FILL
    }
    private val tempPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#F59E0B")
        strokeWidth = 2.2f * density
        style = Paint.Style.STROKE
        strokeCap = Paint.Cap.ROUND
        strokeJoin = Paint.Join.ROUND
    }
    private val dotPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.FILL
    }

    fun submitData(snapshots: List<PerformanceSnapshot>) {
        points = snapshots.reversed()
        invalidate()
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        val padLeft = 34f * density
        val padRight = 12f * density
        val padTop = 22f * density
        val padBottom = 14f * density
        val w = (width - padLeft - padRight).coerceAtLeast(1f)
        val h = (height - padTop - padBottom).coerceAtLeast(1f)

        // Legend
        dotPaint.color = ramPaint.color
        canvas.drawCircle(padLeft + 4f * density, 10f * density, 4f * density, dotPaint)
        canvas.drawText("RAM %", padLeft + 12f * density, 14f * density, labelPaint)
        dotPaint.color = tempPaint.color
        canvas.drawCircle(padLeft + 66f * density, 10f * density, 4f * density, dotPaint)
        canvas.drawText("Suhu °C", padLeft + 74f * density, 14f * density, labelPaint)

        // Grid 0%, 50%, 100%
        for (pct in intArrayOf(0, 50, 100)) {
            val y = padTop + h - (pct / 100f) * h
            canvas.drawLine(padLeft, y, padLeft + w, y, gridPaint)
            canvas.drawText("$pct%", 2f * density, y + 4f * density, labelPaint)
        }

        if (points.size < 2) {
            canvas.drawText("Simpan min. 2 log untuk grafik", padLeft + 12f * density, padTop + h / 2f, labelPaint)
            return
        }

        val stepX = w / (points.size - 1)
        val ramPath = Path()
        val fillPath = Path()
        val tempPath = Path()

        points.forEachIndexed { i, p ->
            val x = padLeft + i * stepX
            val ramY = padTop + h - (p.ramUsagePercent.coerceIn(0, 100) / 100f) * h
            val tempNorm = ((p.batteryTempC - 20f) / 40f).coerceIn(0f, 1f)
            val tempY = padTop + h - tempNorm * h

            if (i == 0) {
                ramPath.moveTo(x, ramY)
                fillPath.moveTo(x, padTop + h)
                fillPath.lineTo(x, ramY)
                tempPath.moveTo(x, tempY)
            } else {
                ramPath.lineTo(x, ramY)
                fillPath.lineTo(x, ramY)
                tempPath.lineTo(x, tempY)
            }
        }
        fillPath.lineTo(padLeft + (points.size - 1) * stepX, padTop + h)
        fillPath.close()

        canvas.drawPath(fillPath, ramFillPaint)
        canvas.drawPath(ramPath, ramPaint)
        canvas.drawPath(tempPath, tempPaint)

        points.forEachIndexed { i, p ->
            val x = padLeft + i * stepX
            val ramY = padTop + h - (p.ramUsagePercent.coerceIn(0, 100) / 100f) * h
            dotPaint.color = ramPaint.color
            canvas.drawCircle(x, ramY, 3.2f * density, dotPaint)
        }
    }
}
