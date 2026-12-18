package com.ashghar.accounting.ui.screens.dashboard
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
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ashghar.accounting.data.db.AccountEntity
import com.ashghar.accounting.data.db.TransactionEntity
import com.ashghar.accounting.data.db.TransactionType
import com.ashghar.accounting.ui.components.AmountText
import com.ashghar.accounting.ui.components.StatCard
import com.ashghar.accounting.util.CurrencyFormat
import com.ashghar.accounting.util.JalaliCalendar
import java.util.Date


@Composable
fun DashboardScreen(
    totalBalance: Long,
    monthlyIncome: Long,
    monthlyExpense: Long,
    accounts: List<AccountEntity>,
    recentTransactions: List<TransactionEntity>,
    expenseByCategory: List<Pair<String, Long>>,
    onAccountClick: (AccountEntity) -> Unit,
    onTransactionClick: (TransactionEntity) -> Unit,
    onAddTransaction: () -> Unit,
    onViewAllAccounts: () -> Unit,
    onViewAllTransactions: () -> Unit,
    modifier: androidx.compose.ui.Modifier = androidx.compose.ui.Modifier
) {
    val netFlow = monthlyIncome - monthlyExpense
    val isPositive = netFlow >= 0

    androidx.compose.foundation.layout.Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        androidx.compose.foundation.layout.Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
                .verticalScroll(androidx.compose.foundation.layout.rememberScrollState())
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(text = "داشبورد", fontSize = 24.sp, fontWeight = FontWeight.Bold)
                    Text(
                        text = JalaliCalendar.format(Date(), "dd MMMM yyyy"),
                        fontSize = 12.sp,
                        color = androidx.compose.material3.MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                androidx.compose.material3.IconButton(onClick = onAddTransaction) {
                    Icon(
                        imageVector = androidx.compose.material.icons.Icons.Default.Add,
                        contentDescription = "افزودن تراکنش",
                        modifier = Modifier.size(24.dp)
                    )
                }
            }

            androidx.compose.foundation.layout.Spacer(modifier = Modifier.height(16.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                StatCard(
                    title = "موجودی کل",
                    value = CurrencyFormat.format(totalBalance),
                    icon = androidx.compose.material.icons.Icons.Default.AccountBalanceWallet,
                    color = 0xFF1B5E20,
                    modifier = Modifier.weight(1f)
                )
                StatCard(
                    title = "درآمد ماه",
                    value = CurrencyFormat.format(monthlyIncome),
                    icon = androidx.compose.material.icons.Icons.Default.TrendingUp,
                    color = 0xFF2E7D32,
                    modifier = Modifier.weight(1f)
                )
                StatCard(
                    title = "هزینه ماه",
                    value = CurrencyFormat.format(monthlyExpense),
                    icon = androidx.compose.material.icons.Icons.Default.TrendingDown,
                    color = 0xFFC62828,
                    modifier = Modifier.weight(1f)
                )
            }

            androidx.compose.foundation.layout.Spacer(modifier = Modifier.height(16.dp))

            StatCard(
                title = "تفاوت درآمد و هزینه",
                value = CurrencyFormat.format(abs(netFlow)),
                icon = if (isPositive) androidx.compose.material.icons.Icons.Default.ArrowUpward else androidx.compose.material.icons.Icons.Default.ArrowDownward,
                color = if (isPositive) 0xFF2E7D32 else 0xFFC62828,
                trend = if (isPositive) "مثبت" else "منفی",
                trendPositive = isPositive,
                modifier = Modifier.fillMaxWidth()
            )

            androidx.compose.foundation.layout.Spacer(modifier = Modifier.height(24.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(text = "حساب‌ها", fontSize = 18.sp, fontWeight = FontWeight.Bold)
                Text(text = "مشاهده همه", fontSize = 14.sp, color = androidx.compose.material3.MaterialTheme.colorScheme.primary)
                    .let { androidx.compose.material3.Text(text = it.text, fontSize = 14.sp, color = androidx.compose.material3.MaterialTheme.colorScheme.primary, modifier = Modifier
                        .fillMaxWidth()
                        .wrapContentWidth(Alignment.End)
                        .then(androidx.compose.foundation.layout.padding(end = 0.dp))
                        .then(androidx.compose.foundation.gestures.clickable { onViewAllAccounts() })) }
            }

            androidx.compose.foundation.layout.Spacer(modifier = Modifier.height(8.dp))

            LazyColumn(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                items(accounts.take(4)) { account ->
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 8.dp),
                        onClick = { onAccountClick(account) },
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        androidx.compose.foundation.layout.Box(
                            modifier = Modifier.padding(16.dp),
                            contentAlignment = Alignment.CenterStart
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Box(
                                        modifier = Modifier.size(44.dp)
                                            .background(Color(account.color))
                                            .clip(RoundedCornerShape(10.dp)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = getAccountIcon(account.icon),
                                            contentDescription = null,
                                            tint = Color.White,
                                            modifier = Modifier.size(22.dp)
                                        )
                                    }
                                    androidx.compose.foundation.layout.Spacer(modifier = Modifier.width(12.dp))
                                    Column {
                                        Text(text = account.name, fontSize = 15.sp, fontWeight = FontWeight.Bold, maxLines = 1)
                                        Text(text = "${account.bankName} • ••• ${account.cardNumber.takeLast(4)}", fontSize = 11.sp, color = androidx.compose.material3.MaterialTheme.colorScheme.onSurfaceVariant)
                                    }
                                }
                                AmountText(amount = account.currentBalance, isIncome = account.currentBalance >= 0, fontSize = 15)
                            }
                        }
                    }
                }
            }

            androidx.compose.foundation.layout.Spacer(modifier = Modifier.height(24.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(text = "تراکنش‌های اخیر", fontSize = 18.sp, fontWeight = FontWeight.Bold)
                Text(text = "مشاهده همه", fontSize = 14.sp, color = androidx.compose.material3.MaterialTheme.colorScheme.primary)
                    .let { androidx.compose.material3.Text(text = it.text, fontSize = 14.sp, color = androidx.compose.material3.MaterialTheme.colorScheme.primary, modifier = Modifier
                        .fillMaxWidth()
                        .wrapContentWidth(Alignment.End)
                        .then(androidx.compose.foundation.gestures.clickable { onViewAllTransactions() })) }
            }

            androidx.compose.foundation.layout.Spacer(modifier = Modifier.height(8.dp))

            LazyColumn(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                items(recentTransactions.take(5)) { tx ->
                    TransactionRow(
                        transaction = tx,
                        onClick = { onTransactionClick(tx) }
                    )
                }
                if (recentTransactions.isEmpty()) {
                    item {
                        androidx.compose.foundation.layout.Box(
                            modifier = Modifier.fillMaxWidth().padding(32.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "هنوز تراکنشی ثبت نشده",
                                fontSize = 14.sp,
                                color = androidx.compose.material3.MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }

            androidx.compose.foundation.layout.Spacer(modifier = Modifier.height(24.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(text = "پربیننده‌ترین دسته‌بندی‌ها", fontSize = 18.sp, fontWeight = FontWeight.Bold)
            }

            androidx.compose.foundation.layout.Spacer(modifier = Modifier.height(8.dp))

            Card(
                modifier = Modifier.fillMaxWidth().height(200.dp),
                shape = RoundedCornerShape(16.dp)
            ) {
                androidx.compose.foundation.layout.Box(
                    modifier = Modifier.padding(16.dp),
                    contentAlignment = Alignment.Center
                ) {
                    if (expenseByCategory.isNotEmpty()) {
                        val total = expenseByCategory.sumOf { it.second }
                        val slices = expenseByCategory.take(6).map { (label, value) ->
                            com.ashghar.accounting.ui.components.PieSlice(
                                label = label,
                                value = value,
                                color = getCategoryColor(label)
                            )
                        }
                        com.ashghar.accounting.ui.components.PieChart(data = slices)
                    } else {
                        Text(text = "داده‌ای برای نمایش وجود ندارد", color = androidx.compose.material3.MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }

            androidx.compose.foundation.layout.Spacer(modifier = Modifier.height(32.dp))
        }
    }
}

@Composable
fun TransactionRow(
    transaction: TransactionEntity,
    onClick: () -> Unit,
    modifier: androidx.compose.ui.Modifier = androidx.compose.ui.Modifier
) {
    val isIncome = transaction.type == TransactionType.INCOME
    val isTransfer = transaction.type == TransactionType.TRANSFER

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
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier.size(40.dp)
                            .background(
                                if (isIncome) Color(0xFF2E7D32).copy(alpha = 0.15f)
                                else if (isTransfer) Color(0xFF1565C0).copy(alpha = 0.15f)
                                else Color(0xFFC62828).copy(alpha = 0.15f)
                            )
                            .clip(RoundedCornerShape(10.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = when {
                                isIncome -> androidx.compose.material.icons.Icons.Default.ArrowDownward
                                isTransfer -> androidx.compose.material.icons.Icons.Default.SwapHoriz
                                else -> androidx.compose.material.icons.Icons.Default.ArrowUpward
                            },
                            contentDescription = null,
                            tint = when {
                                isIncome -> Color(0xFF2E7D32)
                                isTransfer -> Color(0xFF1565C0)
                                else -> Color(0xFFC62828)
                            },
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    androidx.compose.foundation.layout.Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text(text = transaction.description ?: (if (isIncome) "درآمد" else if (isTransfer) "انتقال" else "هزینه"), fontSize = 14.sp, fontWeight = FontWeight.Medium, maxLines = 1)
                        Text(text = "${JalaliCalendar.format(transaction.transactionDate)} ${transaction.transactionTime}", fontSize = 11.sp, color = androidx.compose.material3.MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
                Column(horizontalAlignment = Alignment.End) {
                    AmountText(
                        amount = transaction.amount,
                        isIncome = isIncome,
                        fontSize = 14
                    )
                    if (isTransfer) {
                        Text(text = "انتقال", fontSize = 10.sp, color = androidx.compose.material3.MaterialTheme.colorScheme.primary)
                    }
                }
            }
        }
    }
}

private fun getAccountIcon(iconName: String): ImageVector {
    return when (iconName) {
        "credit_card" -> androidx.compose.material.icons.Icons.Default.CreditCard
        "account_balance" -> androidx.compose.material.icons.Icons.Default.AccountBalance
        "savings" -> androidx.compose.material.icons.Icons.Default.Savings
        "wallet" -> androidx.compose.material.icons.Icons.Default.Wallet
        else -> androidx.compose.material.icons.Icons.Default.CreditCard
    }
}

private fun getCategoryColor(label: String): Color {
    val colors = listOf(
        Color(0xFFC62828), Color(0xFF1565C0), Color(0xFF2E7D32),
        Color(0xFF6A1B9A), Color(0xFFEF6C00), Color(0xFF00838F)
    )
    return colors[label.hashCode().absoluteValue % colors.size]
}

