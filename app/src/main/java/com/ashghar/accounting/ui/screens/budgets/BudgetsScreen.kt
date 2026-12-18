package com.ashghar.accounting.ui.screens.budgets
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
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
import com.ashghar.accounting.data.db.BudgetEntity
import com.ashghar.accounting.data.db.CategoryEntity
import com.ashghar.accounting.data.db.TransactionType
import com.ashghar.accounting.ui.components.AmountText
import com.ashghar.accounting.util.CurrencyFormat

@Composable
fun BudgetsScreen(
    budgets: List<BudgetEntity>,
    categories: List<CategoryEntity>,
    spentAmounts: Map<Long, Long>,
    onBudgetClick: (BudgetEntity) -> Unit,
    onAddBudget: () -> Unit,
    onEditBudget: (BudgetEntity) -> Unit,
    onDeleteBudget: (BudgetEntity) -> Unit,
    modifier: androidx.compose.ui.Modifier = androidx.compose.ui.Modifier
) {
    Column(modifier = modifier.fillMaxSize()) {
        TopAppBar(
            title = { Text(text = "بودجه‌بندی", fontWeight = FontWeight.Bold) },
            colors = TopAppBarDefaults.topAppBarColors(containerColor = androidx.compose.material3.MaterialTheme.colorScheme.surface),
            actions = {
                androidx.compose.material3.IconButton(onClick = onAddBudget) {
                    Icon(imageVector = androidx.compose.material.icons.Icons.Default.Add, contentDescription = "افزودن بودجه", modifier = Modifier.size(24.dp))
                }
            }
        )

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp, vertical = 8.dp),
            contentPadding = androidx.compose.foundation.layout.PaddingValues(bottom = 100.dp)
        ) {
            items(budgets) { budget ->
                val category = categories.find { it.id == budget.categoryId }
                val spent = spentAmounts[budget.categoryId] ?: 0L
                val percentage = if (budget.amount > 0) (spent.toFloat() / budget.amount * 100).coerceAtMost(100f) else 0f
                val isOverBudget = spent > budget.amount
                val isWarning = percentage >= budget.alertThreshold && !isOverBudget

                BudgetCard(
                    budget = budget,
                    category = category,
                    spent = spent,
                    percentage = percentage,
                    isOverBudget = isOverBudget,
                    isWarning = isWarning,
                    onClick = { onBudgetClick(budget) },
                    onEdit = { onEditBudget(budget) },
                    onDelete = { onDeleteBudget(budget) }
                )
            }
            if (budgets.isEmpty()) {
                item {
                    androidx.compose.foundation.layout.Box(
                        modifier = Modifier.fillMaxWidth().padding(32.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Icon(
                                imageVector = androidx.compose.material.icons.Icons.Default.AccountBalanceWallet,
                                contentDescription = null,
                                tint = androidx.compose.material3.MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f),
                                modifier = Modifier.size(48.dp)
                            )
                            androidx.compose.foundation.layout.Spacer(modifier = Modifier.height(16.dp))
                            Text(text = "بودجه‌ای تعریف نشده", fontSize = 16.sp, color = androidx.compose.material3.MaterialTheme.colorScheme.onSurfaceVariant)
                            androidx.compose.foundation.layout.Spacer(modifier = Modifier.height(8.dp))
                            Text(text = "برای کنترل هزینه‌ها بودجه تعیین کنید", fontSize = 14.sp, color = androidx.compose.material3.MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f))
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun BudgetCard(
    budget: BudgetEntity,
    category: CategoryEntity?,
    spent: Long,
    percentage: Float,
    isOverBudget: Boolean,
    isWarning: Boolean,
    onClick: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
    modifier: androidx.compose.ui.Modifier = androidx.compose.ui.Modifier
) {
    val progressColor = when {
        isOverBudget -> Color(0xFFC62828)
        isWarning -> Color(0xFFEF6C00)
        else -> Color(0xFF2E7D32)
    }

    Card(
        modifier = modifier.fillMaxWidth().padding(vertical = 4.dp),
        onClick = onClick,
        shape = RoundedCornerShape(12.dp),
        elevation = androidx.compose.material3.CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        androidx.compose.foundation.layout.Box(
            modifier = Modifier.padding(16.dp),
            contentAlignment = Alignment.CenterStart
        ) {
            Column {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        category?.let { cat ->
                            Box(
                                modifier = Modifier.size(40.dp)
                                    .background(Color(cat.color).copy(alpha = 0.15f))
                                    .clip(RoundedCornerShape(10.dp)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(imageVector = getCategoryIcon(cat.icon), contentDescription = null, tint = Color(cat.color), modifier = Modifier.size(20.dp))
                            }
                            androidx.compose.foundation.layout.Spacer(modifier = Modifier.width(12.dp))
                        }
                        Column {
                            Text(text = category?.name ?: "دسته‌بندی", fontSize = 15.sp, fontWeight = FontWeight.Bold)
                            Text(text = "بودجه: ${CurrencyFormat.format(budget.amount)}", fontSize = 11.sp, color = androidx.compose.material3.MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                    Column(horizontalAlignment = Alignment.End) {
                        Text(text = "${percentage.toInt()}%", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = progressColor)
                        Row(
                            modifier = Modifier.padding(top = 4.dp),
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            androidx.compose.material3.IconButton(onClick = onEdit) {
                                Icon(imageVector = androidx.compose.material.icons.Icons.Default.Edit, contentDescription = "ویرایش", modifier = Modifier.size(18.dp))
                            }
                            androidx.compose.material3.IconButton(onClick = onDelete) {
                                Icon(imageVector = androidx.compose.material.icons.Icons.Default.Delete, contentDescription = "حذف", tint = Color(0xFFC62828), modifier = Modifier.size(18.dp))
                            }
                        }
                    }
                }

                androidx.compose.foundation.layout.Spacer(modifier = Modifier.height(8.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    LinearProgressIndicator(
                        progress = percentage / 100f,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(8.dp),
                        color = progressColor,
                        trackColor = progressColor.copy(alpha = 0.2f)
                    )
                    Text(text = "${CurrencyFormat.format(spent)} / ${CurrencyFormat.format(budget.amount)}", fontSize = 11.sp, color = androidx.compose.material3.MaterialTheme.colorScheme.onSurfaceVariant)
                }

                if (isOverBudget) {
                    androidx.compose.foundation.layout.Spacer(modifier = Modifier.height(4.dp))
                    Text(text = "⚠ از بودجه فراتر رفته‌اید", fontSize = 11.sp, color = Color(0xFFC62828))
                } else if (isWarning) {
                    androidx.compose.foundation.layout.Spacer(modifier = Modifier.height(4.dp))
                    Text(text = "⚠ نزدیک به حد بودجه", fontSize = 11.sp, color = Color(0xFFEF6C00))
                }
            }
        }
    }
}

private fun getCategoryIcon(iconName: String): ImageVector {
    return when (iconName) {
        "restaurant" -> androidx.compose.material.icons.Icons.Default.Restaurant
        "shopping_cart" -> androidx.compose.material.icons.Icons.Default.ShoppingCart
        "local_gas_station" -> androidx.compose.material.icons.Icons.Default.LocalGasStation
        "receipt" -> androidx.compose.material.icons.Icons.Default.Receipt
        "checkroom" -> androidx.compose.material.icons.Icons.Default.Checkroom
        "sports_esports" -> androidx.compose.material.icons.Icons.Default.SportsEsports
        "build" -> androidx.compose.material.icons.Icons.Default.Build
        "attach_money" -> androidx.compose.material.icons.Icons.Default.AttachMoney
        "category" -> androidx.compose.material.icons.Icons.Default.Category
        else -> androidx.compose.material.icons.Icons.Default.Category
    }
}
