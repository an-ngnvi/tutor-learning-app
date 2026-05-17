package com.example.myapplication.view

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RectF
import android.util.AttributeSet
import android.view.View
import kotlin.math.min

class PieChartView @JvmOverloads constructor(
    context: Context, attrs: AttributeSet? = null, defStyleAttr: Int = 0
) : View(context, attrs, defStyleAttr) {

    private val paint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val rectF = RectF()
    private var data: List<PieData> = emptyList()
    // Modern colors for chart slices
    private val colors = listOf(
        Color.parseColor("#66BB6A"), // Green
        Color.parseColor("#42A5F5"), // Blue
        Color.parseColor("#FFA726"), // Orange
        Color.parseColor("#EF5350"), // Red
        Color.parseColor("#AB47BC")  // Purple
    )

    data class PieData(val label: String, val value: Float)

    fun setData(items: List<PieData>) {
        val total = items.sumOf { it.value.toDouble() }.toFloat()
        data = if (total > 0) items else emptyList()
        requestLayout()
        invalidate()
    }

    override fun onMeasure(widthMeasureSpec: Int, heightMeasureSpec: Int) {
        super.onMeasure(widthMeasureSpec, heightMeasureSpec)
        // Ensure some height for the chart
        val desiredHeight = 600 // px
        val widthMode = MeasureSpec.getMode(widthMeasureSpec)
        val widthSize = MeasureSpec.getSize(widthMeasureSpec)
        val heightMode = MeasureSpec.getMode(heightMeasureSpec)
        val heightSize = MeasureSpec.getSize(heightMeasureSpec)

        val width = widthSize
        val height = if (heightMode == MeasureSpec.EXACTLY) heightSize else desiredHeight

        setMeasuredDimension(width, height)
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)

        if (data.isEmpty()) return

        val width = width.toFloat()
        val height = height.toFloat()
        
        // Reserve space for legend at bottom (approx 20% of height)
        val chartHeight = height * 0.8f
        val legendHeight = height * 0.2f

        val radius = min(width, chartHeight) / 2 * 0.8f
        val cx = width / 2
        val cy = chartHeight / 2

        rectF.set(cx - radius, cy - radius, cx + radius, cy + radius)

        var startAngle = -90f
        val total = data.sumOf { it.value.toDouble() }.toFloat()

        // Draw Slices
        data.forEachIndexed { index, item ->
            val sweepAngle = (item.value / total) * 360f
            paint.color = colors[index % colors.size]
            paint.style = Paint.Style.FILL
            canvas.drawArc(rectF, startAngle, sweepAngle, true, paint)
            
            // Draw divider lines
            paint.color = Color.WHITE
            paint.style = Paint.Style.STROKE
            paint.strokeWidth = 3f
            canvas.drawArc(rectF, startAngle, sweepAngle, true, paint)

            startAngle += sweepAngle
        }
        
        // Draw Legend
        drawLegend(canvas, width, chartHeight + 20)
    }
    
    private fun drawLegend(canvas: Canvas, width: Float, startY: Float) {
        var y = startY
        var x = 50f
        paint.textSize = 35f
        paint.style = Paint.Style.FILL
        paint.textAlign = Paint.Align.LEFT
        
        val boxSize = 30f
        
        data.forEachIndexed { index, item ->
             val color = colors[index % colors.size]
             
             // Draw Color Box
             paint.color = color
             canvas.drawRect(x, y, x + boxSize, y + boxSize, paint)
             
             // Draw Text
             paint.color = Color.BLACK
             val text = "${item.label} (${item.value.toInt()})"
             canvas.drawText(text, x + boxSize + 20, y + boxSize - 5, paint)
             
             val textWidth = paint.measureText(text)
             x += boxSize + 20 + textWidth + 50
             
             // Wrap to next line if needed
             if (x > width - 100) {
                 x = 50f
                 y += 60f
             }
        }
    }
}
