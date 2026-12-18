package com.ashghar.accounting.ui.screens.reports
import com.ashghar.accounting.ui.components.MonthlyData
import com.ashghar.accounting.ui.components.LineEntry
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

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ashghar.accounting.ui.components.BarChart
import com.ashghar.accounting.ui.components.LineChart
import com.ashghar.accounting.ui.components.MonthlyComparisonChart
import com.ashghar.accounting.ui.components.PieChart
import com.ashghar.accounting.ui.components.PieSlice
import com.ashghar.accounting.ui.components.StatCard
import com.ashghar.accounting.util.CurrencyFormat
import com.ashghar.accounting.util.JalaliCalendar
import java.util.Date

@Composable
fun ReportsScreen(
    monthlyIncome: Long,
    monthlyExpense: Long,
    yearlyIncome: Long,
    yearlyExpense: Long,
    expenseByCategory: List<Pair<String, Long>>,
    monthlyComparison: List<MonthlyData>,
    dailyTrend: List<LineEntry>,
    topExpenses: List<Pair<String, Long>>,
    modifier: androidx.compose.ui.Modifier = androidx.compose.ui.Modifier
) {
    val monthlyNet = monthlyIncome - monthlyExpense
    val yearlyNet = yearlyIncome - yearlyExpense

    Column(modifier = modifier.fillMaxSize()) {
        TopAppBar(
            title = { Text(text = "گزارش‌های مالی", fontWeight = FontWeight.Bold) },
            colors = TopAppBarDefaults.topAppBarColors(containerColor = androidx.compose.material3.MaterialTheme.colorScheme.surface)
        )

        androidx.compose.foundation.layout.Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
                .verticalScroll(androidx.compose.foundation.rememberScrollState())
        ) {
            Text(text = "نمای کلی", fontSize = 18.sp, fontWeight = FontWeight.Bold, modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                StatCard(
                    title = "درآمد ماه",
                    value = CurrencyFormat.format(monthlyIncome),
                    icon = androidx.compose.material.icons.Icons.Default.TrendingUp,
                    color = 0xFF2E7D32.toInt(),
                    modifier = Modifier.weight(1f)
                )
                StatCard(
                    title = "هزینه ماه",
                    value = CurrencyFormat.format(monthlyExpense),
                    icon = androidx.compose.material.icons.Icons.Default.TrendingDown,
                    color = 0xFFC62828.toInt(),
                    modifier = Modifier.weight(1f)
                )
            }

            androidx.compose.foundation.layout.Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                StatCard(
                    title = "درآمد سال",
                    value = CurrencyFormat.format(yearlyIncome),
                    icon = androidx.compose.material.icons.Icons.Default.CalendarMonth,
                    color = 0xFF1565C0.toInt(),
                    modifier = Modifier.weight(1f)
                )
                StatCard(
                    title = "هزینه سال",
                    value = CurrencyFormat.format(yearlyExpense),
                    icon = androidx.compose.material.icons.Icons.Default.CalendarMonth,
                    color = 0xFF6A1B9A.toInt(),
                    modifier = Modifier.weight(1f)
                )
            }

            androidx.compose.foundation.layout.Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                StatCard(
                    title = "تفاوت ماهانه",
                    value = CurrencyFormat.format(abs(monthlyNet)),
                    icon = if (monthlyNet >= 0) androidx.compose.material.icons.Icons.Default.ArrowUpward else androidx.compose.material.icons.Icons.Default.ArrowDownward,
                    color = if (monthlyNet >= 0) 0xFF2E7D32.toInt() else 0xFFC62828.toInt(),
                    trend = if (monthlyNet >= 0) "مثبت" else "منفی",
                    trendPositive = monthlyNet >= 0,
                    modifier = Modifier.weight(1f)
                )
                StatCard(
                    title = "تفاوت سالانه",
                    value = CurrencyFormat.format(abs(yearlyNet)),
                    icon = if (yearlyNet >= 0) androidx.compose.material.icons.Icons.Default.ArrowUpward else androidx.compose.material.icons.Icons.Default.ArrowDownward,
                    color = if (yearlyNet >= 0) 0xFF2E7D32.toInt() else 0xFFC62828.toInt(),
                    trend = if (yearlyNet >= 0) "مثبت" else "منفی",
                    trendPositive = yearlyNet >= 0,
                    modifier = Modifier.weight(1f)
                )
            }

            androidx.compose.foundation.layout.Spacer(modifier = Modifier.height(24.dp))

            Text(text = "تحلیل دسته‌بندی هزینه‌ها", fontSize = 18.sp, fontWeight = FontWeight.Bold, modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp))

            Card(
                modifier = Modifier.fillMaxWidth().height(250.dp),
                shape = RoundedCornerShape(16.dp)
            ) {
                androidx.compose.foundation.layout.Box(
                    modifier = Modifier.padding(16.dp),
                    contentAlignment = Alignment.Center
                ) {
                    if (expenseByCategory.isNotEmpty()) {
                        val total = expenseByCategory.sumOf { it.second }
                        val slices = expenseByCategory.take(8).map { (label, value) ->
                            PieSlice(
                                label = label,
                                value = value,
                                color = getCategoryColor(label)
                            )
                        }
                        PieChart(data = slices)
                    } else {
                        Text(text = "داده‌ای برای نمایش وجود ندارد", color = androidx.compose.material3.MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }

            androidx.compose.foundation.layout.Spacer(modifier = Modifier.height(24.dp))

            Text(text = "مقایسه ماهانه", fontSize = 18.sp, fontWeight = FontWeight.Bold, modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp))

            Card(
                modifier = Modifier.fillMaxWidth().height(250.dp),
                shape = RoundedCornerShape(16.dp)
            ) {
                androidx.compose.foundation.layout.Box(
                    modifier = Modifier.padding(16.dp),
                    contentAlignment = Alignment.Center
                ) {
                    if (monthlyComparison.isNotEmpty()) {
                        MonthlyComparisonChart(monthlyData = monthlyComparison)
                    } else {
                        Text(text = "داده‌ای برای نمایش وجود ندارد", color = androidx.compose.material3.MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }

            androidx.compose.foundation.layout.Spacer(modifier = Modifier.height(24.dp))

            Text(text = "روند روزانه", fontSize = 18.sp, fontWeight = FontWeight.Bold, modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp))

            Card(
                modifier = Modifier.fillMaxWidth().height(220.dp),
                shape = RoundedCornerShape(16.dp)
            ) {
                androidx.compose.foundation.layout.Box(
                    modifier = Modifier.padding(16.dp),
                    contentAlignment = Alignment.Center
                ) {
                    if (dailyTrend.isNotEmpty()) {
                        LineChart(data = dailyTrend, color = androidx.compose.material3.MaterialTheme.colorScheme.primary)
                    } else {
                        Text(text = "داده‌ای برای نمایش وجود ندارد", color = androidx.compose.material3.MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }

            androidx.compose.foundation.layout.Spacer(modifier = Modifier.height(24.dp))

            Text(text = "پربیننده‌ترین هزینه‌ها", fontSize = 18.sp, fontWeight = FontWeight.Bold, modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp))

            Card(
                modifier = Modifier.fillMaxWidth().height(250.dp),
                shape = RoundedCornerShape(16.dp)
            ) {
                androidx.compose.foundation.layout.Box(
                    modifier = Modifier.padding(16.dp),
                    contentAlignment = Alignment.Center
                ) {
                    if (topExpenses.isNotEmpty()) {
                        BarChart(
                            data = topExpenses.map { (label, value) ->
                                com.ashghar.accounting.ui.components.BarEntry(label = label, value = value.toFloat())
                            },
                            barColor = Color(0xFFC62828)
                        )
                    } else {
                        Text(text = "داده‌ای برای نمایش وجود ندارد", color = androidx.compose.material3.MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }

            androidx.compose.foundation.layout.Spacer(modifier = Modifier.height(32.dp))
        }
    }
}

data class MonthlyData(
    val month: String,
    val income: Float,
    val expense: Float
)

data class LineEntry(
    val label: String,
    val value: Float
)

private fun getCategoryColor(label: String): Color {
    val colors = listOf(
        Color(0xFFC62828), Color(0xFF1565C0), Color(0xFF2E7D32),
        Color(0xFF6A1B9A), Color(0xFFEF6C00), Color(0xFF00838F),
        Color(0xFFD84315), Color(0xFF455A64)
    )
    return colors[label.hashCode().absoluteValue % colors.size]
}
