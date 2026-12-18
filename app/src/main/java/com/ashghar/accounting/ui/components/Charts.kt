package com.ashghar.accounting.ui.components
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.draw.clip
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material.icons.rounded.*
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.StrokeCap
import kotlin.math.abs
import kotlin.math.absoluteValue

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ashghar.accounting.util.CurrencyFormat
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.max
import kotlin.math.min
import kotlin.math.sin

@Composable
fun PieChart(
    data: List<PieSlice>,
    modifier: Modifier = Modifier,
    showLabels: Boolean = true
) {
    val total = data.sumOf { it.value }
    if (total == 0L) {
        Box(modifier = modifier.fillMaxSize().height(200.dp), contentAlignment = Alignment.Center) {
            Text(text = "داده‌ای برای نمایش وجود ندارد", color = androidx.compose.material3.MaterialTheme.colorScheme.onSurfaceVariant)
        }
        return
    }

    val chartOutlineVariant = androidx.compose.material3.MaterialTheme.colorScheme.outlineVariant
    val chartOnSurface = androidx.compose.material3.MaterialTheme.colorScheme.onSurface
    val chartOnSurfaceVariant = androidx.compose.material3.MaterialTheme.colorScheme.onSurfaceVariant
    Canvas(modifier = modifier.fillMaxSize().aspectRatio(1f)) {
        val centerX = size.width / 2f
        val centerY = size.height / 2f
        val radius = min(centerX, centerY) - 20f
        val innerRadius = radius * 0.55f

        var currentAngle = -90f

        data.forEach { slice ->
            val sweepAngle = (slice.value.toFloat() / total) * 360f
            if (sweepAngle > 0.5f) {
                val path = Path().apply {
                    moveTo(centerX, centerY)
                    arcTo(androidx.compose.ui.geometry.Rect(centerX - radius, centerY - radius, centerX + radius, centerY + radius), currentAngle, sweepAngle, false)
                    arcTo(androidx.compose.ui.geometry.Rect(centerX - innerRadius, centerY - innerRadius, centerX + innerRadius, centerY + innerRadius), currentAngle + sweepAngle, -sweepAngle, false)
                    close()
                }
                drawPath(path, slice.color)
            }
            currentAngle += sweepAngle
        }

        if (showLabels) {
            currentAngle = -90f
            data.forEach { slice ->
                val sweepAngle = (slice.value.toFloat() / total) * 360f
                if (sweepAngle > 5f) {
                    val midAngle = Math.toRadians((currentAngle + sweepAngle / 2).toDouble()).toFloat()
                    val labelRadius = (radius + innerRadius) / 2f
                    val x = centerX + labelRadius * cos(midAngle)
                    val y = centerY + labelRadius * sin(midAngle)
                    val percentage = (slice.value.toFloat() / total) * 100
                    drawText(
                        text = "${slice.label}\n${percentage.toInt()}%",
                        x = x,
                        y = y,
                        color = Color.White,
                        fontSize = 12.sp,
                        textAlign = androidx.compose.ui.text.style.TextAlign.Center
                    )
                }
                currentAngle += sweepAngle
            }
        }
    }
}

data class PieSlice(
    val label: String,
    val value: Long,
    val color: Color
)

@Composable
fun BarChart(
    data: List<BarEntry>,
    modifier: Modifier = Modifier,
    maxValue: Float? = null,
    showValues: Boolean = true,
    barColor: Color = androidx.compose.material3.MaterialTheme.colorScheme.primary
) {
    val max = maxValue ?: data.maxOfOrNull { it.value } ?: 1f
    val barWidth = with(androidx.compose.ui.platform.LocalDensity.current) { 32.dp.toPx() }
    val spacing = with(androidx.compose.ui.platform.LocalDensity.current) { 16.dp.toPx() }

    val chartOutlineVariant = androidx.compose.material3.MaterialTheme.colorScheme.outlineVariant
    val chartOnSurface = androidx.compose.material3.MaterialTheme.colorScheme.onSurface
    val chartOnSurfaceVariant = androidx.compose.material3.MaterialTheme.colorScheme.onSurfaceVariant
    Canvas(modifier = modifier.fillMaxWidth().height(200.dp)) {
        val bottom = size.height - 40f
        val top = 40f
        val chartHeight = bottom - top
        val startX = 40f

        drawLine(
            color = chartOutlineVariant,
            start = androidx.compose.ui.geometry.Offset(startX, bottom),
            end = androidx.compose.ui.geometry.Offset(size.width - 20f, bottom),
            strokeWidth = 1f
        )

        data.forEachIndexed { index, entry ->
            val x = startX + index * (barWidth + spacing) + spacing
            val barHeight = (entry.value / max) * chartHeight
            val y = bottom - barHeight

            drawRect(
                color = barColor,
                topLeft = androidx.compose.ui.geometry.Offset(x, y),
                size = androidx.compose.ui.geometry.Size(barWidth, barHeight)
            )

            if (showValues && entry.value > 0) {
                drawText(
                    text = CurrencyFormat.formatRaw(entry.value.toLong()),
                    x = x + barWidth / 2f,
                    y = y - 4f,
                    color = chartOnSurface,
                    fontSize = 10.sp,
                    textAlign = androidx.compose.ui.text.style.TextAlign.Center
                )
            }

            drawText(
                text = entry.label,
                x = x + barWidth / 2f,
                y = bottom + 20f,
                color = chartOnSurfaceVariant,
                fontSize = 10.sp,
                textAlign = androidx.compose.ui.text.style.TextAlign.Center
            )
        }
    }
}

data class BarEntry(
    val label: String,
    val value: Float
)

@Composable
fun LineChart(
    data: List<LineEntry>,
    modifier: Modifier = Modifier,
    color: Color = androidx.compose.material3.MaterialTheme.colorScheme.primary,
    fillArea: Boolean = true
) {
    val chartOutlineVariant = androidx.compose.material3.MaterialTheme.colorScheme.outlineVariant
    val chartOnSurface = androidx.compose.material3.MaterialTheme.colorScheme.onSurface
    val chartOnSurfaceVariant = androidx.compose.material3.MaterialTheme.colorScheme.onSurfaceVariant
    Canvas(modifier = modifier.fillMaxWidth().height(200.dp)) {
        if (data.size < 2) return@Canvas

        val paddingLeft = 50f
        val paddingRight = 20f
        val paddingTop = 30f
        val paddingBottom = 40f

        val chartWidth = size.width - paddingLeft - paddingRight
        val chartHeight = size.height - paddingTop - paddingBottom

        val maxValue = data.maxOfOrNull { it.value } ?: 1f
        val minValue = data.minOfOrNull { it.value } ?: 0f
        val range = max(maxValue - minValue, 1f)

        val points = data.mapIndexed { index, entry ->
            val x = paddingLeft + (index.toFloat() / (data.size - 1)) * chartWidth
            val y = paddingTop + chartHeight - ((entry.value - minValue) / range) * chartHeight
            androidx.compose.ui.geometry.Offset(x, y)
        }

        if (fillArea) {
            val areaPath = Path().apply {
                moveTo(points.first().x, paddingTop + chartHeight)
                points.forEach { point ->
                    lineTo(point.x, point.y)
                }
                lineTo(points.last().x, paddingTop + chartHeight)
                close()
            }
            drawPath(
                path = areaPath,
                color = color.copy(alpha = 0.15f)
            )
        }

        val linePath = Path().apply {
            moveTo(points.first().x, points.first().y)
            points.forEach { point ->
                lineTo(point.x, point.y)
            }
        }
        drawPath(
            path = linePath,
            color = color,
            style = androidx.compose.ui.graphics.drawscope.Stroke(3f)
        )

        points.forEach { point ->
            drawCircle(
                color = color,
                center = point,
                radius = 5f
            )
            drawCircle(
                color = Color.White,
                center = point,
                radius = 2f
            )
        }

        data.forEachIndexed { index, entry ->
            val x = points[index].x
            drawText(
                text = entry.label,
                x = x,
                y = size.height - paddingBottom + 15f,
                color = chartOnSurfaceVariant,
                fontSize = 10.sp,
                textAlign = androidx.compose.ui.text.style.TextAlign.Center
            )
        }
    }
}

data class LineEntry(val label: String, val value: Float) {
    constructor(label: String, value: Long) : this(label, value.toFloat())
}

@Composable
fun MonthlyComparisonChart(
    monthlyData: List<MonthlyData>,
    modifier: Modifier = Modifier
) {
    val maxIncome = monthlyData.maxOfOrNull { it.income } ?: 1f
    val maxExpense = monthlyData.maxOfOrNull { it.expense } ?: 1f
    val maxValue = max(maxIncome, maxExpense)

    val chartOutlineVariant = androidx.compose.material3.MaterialTheme.colorScheme.outlineVariant
    val chartOnSurface = androidx.compose.material3.MaterialTheme.colorScheme.onSurface
    val chartOnSurfaceVariant = androidx.compose.material3.MaterialTheme.colorScheme.onSurfaceVariant
    Column(modifier = modifier.fillMaxWidth()) {
    Canvas(modifier = modifier.fillMaxWidth().height(220.dp)) {
        val paddingLeft = 50f
        val paddingRight = 20f
        val paddingTop = 30f
        val paddingBottom = 40f

        val chartWidth = size.width - paddingLeft - paddingRight
        val chartHeight = size.height - paddingTop - paddingBottom
        val barWidth = chartWidth / (monthlyData.size * 2.5f)
        val groupWidth = barWidth * 2 + 8f
        val groupSpacing = (chartWidth - monthlyData.size * groupWidth) / (monthlyData.size + 1)

        drawLine(
            color = chartOutlineVariant,
            start = androidx.compose.ui.geometry.Offset(paddingLeft, size.height - paddingBottom),
            end = androidx.compose.ui.geometry.Offset(size.width - paddingRight, size.height - paddingBottom),
            strokeWidth = 1f
        )

        monthlyData.forEachIndexed { index, entry ->
            val groupX = paddingLeft + groupSpacing + index * (groupWidth + groupSpacing)
            val incomeX = groupX
            val expenseX = groupX + barWidth + 8f
            val baseY = size.height - paddingBottom

            val incomeHeight = if (maxValue > 0) (entry.income / maxValue) * chartHeight else 0f
            val expenseHeight = if (maxValue > 0) (entry.expense / maxValue) * chartHeight else 0f

            drawRect(
                color = Color(0xFF2E7D32),
                topLeft = androidx.compose.ui.geometry.Offset(incomeX, baseY - incomeHeight),
                size = androidx.compose.ui.geometry.Size(barWidth, incomeHeight)
            )

            drawRect(
                color = Color(0xFFC62828),
                topLeft = androidx.compose.ui.geometry.Offset(expenseX, baseY - expenseHeight),
                size = androidx.compose.ui.geometry.Size(barWidth, expenseHeight)
            )

            drawText(
                text = entry.month,
                x = groupX + groupWidth / 2f,
                y = baseY + 20f,
                color = chartOnSurfaceVariant,
                fontSize = 10.sp,
                textAlign = androidx.compose.ui.text.style.TextAlign.Center
            )
        }

            }
    
        Row(modifier = Modifier.padding(start = 16.dp, top = 8.dp)) {
            Box(modifier = Modifier.size(12.dp).background(Color(0xFF2E7D32)).clip(androidx.compose.foundation.shape.RoundedCornerShape(2.dp)))
            androidx.compose.foundation.layout.Spacer(modifier = Modifier.width(6.dp))
            Text(text = "درآمد", fontSize = 11.sp)
            androidx.compose.foundation.layout.Spacer(modifier = Modifier.width(16.dp))
            Box(modifier = Modifier.size(12.dp).background(Color(0xFFC62828)).clip(androidx.compose.foundation.shape.RoundedCornerShape(2.dp)))
            androidx.compose.foundation.layout.Spacer(modifier = Modifier.width(6.dp))
            Text(text = "هزینه", fontSize = 11.sp)
        }
    }
}

data class MonthlyData(val month: String, val income: Float, val expense: Float) {
    constructor(month: String, income: Long, expense: Long) : this(month, income.toFloat(), expense.toFloat())
}


private fun DrawScope.drawText(
    text: String,
    x: Float,
    y: Float,
    color: Color = Color.Gray,
    fontSize: androidx.compose.ui.unit.TextUnit = 10.sp,
    textAlign: androidx.compose.ui.text.style.TextAlign = androidx.compose.ui.text.style.TextAlign.Center
) {
    val paint = android.graphics.Paint().apply {
        this.color = color.toArgb()
        textSize = fontSize.toPx()
        isAntiAlias = true
        this.textAlign = when (textAlign) {
            androidx.compose.ui.text.style.TextAlign.Left,
            androidx.compose.ui.text.style.TextAlign.Start -> android.graphics.Paint.Align.LEFT
            androidx.compose.ui.text.style.TextAlign.Right,
            androidx.compose.ui.text.style.TextAlign.End -> android.graphics.Paint.Align.RIGHT
            else -> android.graphics.Paint.Align.CENTER
        }
    }
    text.split("\n").forEachIndexed { i, line ->
        drawContext.canvas.nativeCanvas.drawText(line, x, y + i * paint.textSize * 1.2f, paint)
    }
}
