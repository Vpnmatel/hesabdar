package com.ashghar.accounting.ui.screens.transactions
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
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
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
import com.ashghar.accounting.util.CurrencyFormat
import com.ashghar.accounting.util.JalaliCalendar
import java.util.Date

@Composable
fun TransactionsScreen(
    transactions: List<TransactionEntity>,
    accounts: List<AccountEntity>,
    onTransactionClick: (TransactionEntity) -> Unit,
    onAddTransaction: () -> Unit,
    onFilterClick: () -> Unit,
    modifier: androidx.compose.ui.Modifier = androidx.compose.ui.Modifier
) {
    var filterType by remember { mutableStateOf<TransactionType?>(null) }
    var selectedAccount by remember { mutableStateOf<Long?>(null) }
    var searchQuery by remember { mutableStateOf("") }

    val filteredTransactions = transactions.filter { tx ->
        (filterType == null || tx.type == filterType) &&
        (selectedAccount == null || tx.accountId == selectedAccount) &&
        (searchQuery.isBlank() || tx.description?.contains(searchQuery, ignoreCase = true) == true)
    }

    Column(modifier = modifier.fillMaxSize()) {
        TopAppBar(
            title = { Text(text = "تراکنش‌ها", fontWeight = FontWeight.Bold) },
            colors = TopAppBarDefaults.topAppBarColors(containerColor = androidx.compose.material3.MaterialTheme.colorScheme.surface),
            actions = {
                androidx.compose.material3.IconButton(onClick = onFilterClick) {
                    Icon(imageVector = androidx.compose.material.icons.Icons.Default.FilterList, contentDescription = "فیلتر", modifier = Modifier.size(24.dp))
                }
            }
        )

        Card(
            modifier = Modifier.fillMaxWidth().padding(16.dp),
            shape = RoundedCornerShape(12.dp),
            elevation = androidx.compose.material3.CardDefaults.cardElevation(defaultElevation = 0.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                androidx.compose.material3.TextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    label = { Text(text = "جستجو در تراکنش‌ها") },
                    leadingIcon = { Icon(imageVector = androidx.compose.material.icons.Icons.Default.Search, contentDescription = null) },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )
                androidx.compose.foundation.layout.Spacer(modifier = Modifier.height(12.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    FilterChip(
                        label = "همه",
                        isSelected = filterType == null,
                        onClick = { filterType = null }
                    )
                    FilterChip(
                        label = "درآمد",
                        isSelected = filterType == TransactionType.INCOME,
                        onClick = { filterType = TransactionType.INCOME }
                    )
                    FilterChip(
                        label = "هزینه",
                        isSelected = filterType == TransactionType.EXPENSE,
                        onClick = { filterType = TransactionType.EXPENSE }
                    )
                    FilterChip(
                        label = "انتقال",
                        isSelected = filterType == TransactionType.TRANSFER,
                        onClick = { filterType = TransactionType.TRANSFER }
                    )
                }
            }
        }

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp, vertical = 8.dp),
            contentPadding = androidx.compose.foundation.layout.PaddingValues(bottom = 100.dp)
        ) {
            items(filteredTransactions) { tx ->
                TransactionRow(
                    transaction = tx,
                    onClick = { onTransactionClick(tx) }
                )
            }
            if (filteredTransactions.isEmpty()) {
                item {
                    androidx.compose.foundation.layout.Box(
                        modifier = Modifier.fillMaxWidth().padding(32.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Icon(
                                imageVector = androidx.compose.material.icons.Icons.Default.ReceiptLong,
                                contentDescription = null,
                                tint = androidx.compose.material3.MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f),
                                modifier = Modifier.size(48.dp)
                            )
                            androidx.compose.foundation.layout.Spacer(modifier = Modifier.height(16.dp))
                            Text(text = "تراکنشی یافت نشد", fontSize = 16.sp, color = androidx.compose.material3.MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }
            }
        }

        androidx.compose.material3.FloatingActionButton(
            onClick = onAddTransaction,
            modifier = Modifier.align(Alignment.BottomEnd).padding(16.dp)
        ) {
            Icon(imageVector = androidx.compose.material.icons.Icons.Default.Add, contentDescription = "افزودن تراکنش", modifier = Modifier.size(24.dp))
        }
    }
}

@Composable
fun FilterChip(
    label: String,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: androidx.compose.ui.Modifier = androidx.compose.ui.Modifier
) {
    val color = if (isSelected) androidx.compose.material3.MaterialTheme.colorScheme.primary else androidx.compose.material3.MaterialTheme.colorScheme.surfaceVariant
    val textColor = if (isSelected) androidx.compose.material3.MaterialTheme.colorScheme.onPrimary else androidx.compose.material3.MaterialTheme.colorScheme.onSurfaceVariant

    androidx.compose.material3.FilterChip(
        selected = isSelected,
        onClick = onClick,
        label = { Text(text = label, color = textColor, fontSize = 12.sp) },
        modifier = modifier,
        colors = androidx.compose.material3.ChipDefaults.filterChipColors(
            containerColor = color,
            selectedContainerColor = color
        ),
        shape = RoundedCornerShape(20.dp)
    )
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
