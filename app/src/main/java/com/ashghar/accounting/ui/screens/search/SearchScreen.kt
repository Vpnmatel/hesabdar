package com.ashghar.accounting.ui.screens.search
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
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ashghar.accounting.data.db.TransactionEntity
import com.ashghar.accounting.data.db.TransactionType
import com.ashghar.accounting.ui.components.AmountText
import com.ashghar.accounting.util.CurrencyFormat
import com.ashghar.accounting.util.JalaliCalendar
import java.util.Date

@Composable
fun SearchScreen(
    transactions: List<TransactionEntity>,
    accounts: List<com.ashghar.accounting.data.db.AccountEntity>,
    categories: List<com.ashghar.accounting.data.db.CategoryEntity>,
    onTransactionClick: (TransactionEntity) -> Unit,
    modifier: androidx.compose.ui.Modifier = androidx.compose.ui.Modifier
) {
    var searchQuery by remember { mutableStateOf("") }
    var selectedAccount by remember { mutableStateOf<Long?>(null) }
    var selectedCategory by remember { mutableStateOf<Long?>(null) }
    var startDate by remember { mutableStateOf<Date?>(null) }
    var endDate by remember { mutableStateOf<Date?>(null) }
    var minAmount by remember { mutableStateOf<String>("") }
    var maxAmount by remember { mutableStateOf<String>("") }
    var selectedType by remember { mutableStateOf<TransactionType?>(null) }

    val filteredTransactions = transactions.filter { tx ->
        (searchQuery.isBlank() || tx.description?.contains(searchQuery, ignoreCase = true) == true || tx.tags?.contains(searchQuery, ignoreCase = true) == true) &&
        (selectedAccount == null || tx.accountId == selectedAccount) &&
        (selectedCategory == null || tx.categoryId == selectedCategory) &&
        (selectedType == null || tx.type == selectedType) &&
        (startDate == null || !tx.transactionDate.before(startDate)) &&
        (endDate == null || !tx.transactionDate.after(endDate)) &&
        (minAmount.isBlank() || tx.amount >= minAmount.toLongOrNull()!!) &&
        (maxAmount.isBlank() || tx.amount <= maxAmount.toLongOrNull()!!)
    }

    val totalAmount = filteredTransactions.sumOf { it.amount }
    val incomeAmount = filteredTransactions.filter { it.type == TransactionType.INCOME }.sumOf { it.amount }
    val expenseAmount = filteredTransactions.filter { it.type == TransactionType.EXPENSE }.sumOf { it.amount }

    Column(modifier = modifier.fillMaxSize()) {
        TopAppBar(
            title = { Text(text = "جستجوی پیشرفته", fontWeight = FontWeight.Bold) },
            colors = TopAppBarDefaults.topAppBarColors(containerColor = androidx.compose.material3.MaterialTheme.colorScheme.surface)
        )

        androidx.compose.foundation.layout.Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
                .verticalScroll(androidx.compose.foundation.rememberScrollState())
        ) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                elevation = androidx.compose.material3.CardDefaults.cardElevation(defaultElevation = 0.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(text = "فیلترها", fontSize = 16.sp, fontWeight = FontWeight.Bold)
                    androidx.compose.foundation.layout.Spacer(modifier = Modifier.height(16.dp))

                    TextField(
                        value = searchQuery,
                        onValueChange = { searchQuery = it },
                        label = { Text(text = "جستجوی متن (توضیحات، برچسب‌ها)") },
                        leadingIcon = { Icon(imageVector = androidx.compose.material.icons.Icons.Default.Search, contentDescription = null) },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )

                    androidx.compose.foundation.layout.Spacer(modifier = Modifier.height(12.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        androidx.compose.material3.ExposedDropdownMenuBox(
                            expanded = false,
                            onExpandedChange = {},
                            modifier = Modifier.weight(1f)
                        ) {
                            val accountNames = accounts.associateBy({ it.id }, { it.name })
                            androidx.compose.material3.TextField(
                                value = selectedAccount?.let { accountNames[it] } ?: "",
                                onValueChange = {},
                                label = { Text(text = "حساب بانکی") },
                                readOnly = true,
                                trailingIcon = { Icon(imageVector = androidx.compose.material.icons.Icons.Default.ArrowDropDown, contentDescription = null) },
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                        androidx.compose.material3.ExposedDropdownMenuBox(
                            expanded = false,
                            onExpandedChange = {},
                            modifier = Modifier.weight(1f)
                        ) {
                            val categoryNames = categories.associateBy({ it.id }, { it.name })
                            androidx.compose.material3.TextField(
                                value = selectedCategory?.let { categoryNames[it] } ?: "",
                                onValueChange = {},
                                label = { Text(text = "دسته‌بندی") },
                                readOnly = true,
                                trailingIcon = { Icon(imageVector = androidx.compose.material.icons.Icons.Default.ArrowDropDown, contentDescription = null) },
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }

                    androidx.compose.foundation.layout.Spacer(modifier = Modifier.height(12.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        FilterChip(
                            label = "همه",
                            isSelected = selectedType == null,
                            onClick = { selectedType = null }
                        )
                        FilterChip(
                            label = "درآمد",
                            isSelected = selectedType == TransactionType.INCOME,
                            onClick = { selectedType = TransactionType.INCOME }
                        )
                        FilterChip(
                            label = "هزینه",
                            isSelected = selectedType == TransactionType.EXPENSE,
                            onClick = { selectedType = TransactionType.EXPENSE }
                        )
                    }

                    androidx.compose.foundation.layout.Spacer(modifier = Modifier.height(12.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        androidx.compose.material3.TextField(
                            value = minAmount,
                            onValueChange = { minAmount = it },
                            label = { Text(text = "مبلغ از") },
                            keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(keyboardType = androidx.compose.ui.text.input.KeyboardType.Number),
                            modifier = Modifier.weight(1f),
                            singleLine = true
                        )
                        androidx.compose.material3.TextField(
                            value = maxAmount,
                            onValueChange = { maxAmount = it },
                            label = { Text(text = "مبلغ تا") },
                            keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(keyboardType = androidx.compose.ui.text.input.KeyboardType.Number),
                            modifier = Modifier.weight(1f),
                            singleLine = true
                        )
                    }

                    androidx.compose.foundation.layout.Spacer(modifier = Modifier.height(12.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        DateField(label = "از تاریخ", date = startDate, onDateSelected = { startDate = it }, modifier = Modifier.weight(1f))
                        DateField(label = "تا تاریخ", date = endDate, onDateSelected = { endDate = it }, modifier = Modifier.weight(1f))
                    }
                }
            }

            androidx.compose.foundation.layout.Spacer(modifier = Modifier.height(16.dp))

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                colors = androidx.compose.material3.CardDefaults.cardColors(
                    containerColor = androidx.compose.material3.MaterialTheme.colorScheme.primaryContainer
                )
            ) {
                androidx.compose.foundation.layout.Box(
                    modifier = Modifier.padding(16.dp),
                    contentAlignment = Alignment.CenterStart
                ) {
                    Column {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(text = "نتایج جستجو", fontSize = 14.sp, color = androidx.compose.material3.MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.8f))
                            Text(text = "${filteredTransactions.size} تراکنش", fontSize = 14.sp, color = androidx.compose.material3.MaterialTheme.colorScheme.onPrimaryContainer)
                        }
                        androidx.compose.foundation.layout.Spacer(modifier = Modifier.height(8.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(text = "مجموع", fontSize = 12.sp, color = androidx.compose.material3.MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.7f))
                                AmountText(amount = totalAmount, fontSize = 16, color = androidx.compose.material3.MaterialTheme.colorScheme.onPrimaryContainer)
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text(text = "درآمد", fontSize = 12.sp, color = androidx.compose.material3.MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.7f))
                                AmountText(amount = incomeAmount, isIncome = true, fontSize = 16, color = androidx.compose.material3.MaterialTheme.colorScheme.onPrimaryContainer)
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text(text = "هزینه", fontSize = 12.sp, color = androidx.compose.material3.MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.7f))
                                AmountText(amount = expenseAmount, isIncome = false, fontSize = 16, color = androidx.compose.material3.MaterialTheme.colorScheme.onPrimaryContainer)
                            }
                        }
                    }
                }
            }

            androidx.compose.foundation.layout.Spacer(modifier = Modifier.height(16.dp))

            Text(text = "نتایج (${filteredTransactions.size})", fontSize = 16.sp, fontWeight = FontWeight.Bold, modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp))

            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                contentPadding = androidx.compose.foundation.layout.PaddingValues(bottom = 32.dp)
            ) {
                items(filteredTransactions) { tx ->
                    SearchResultRow(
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
                                    imageVector = androidx.compose.material.icons.Icons.Default.SearchOff,
                                    contentDescription = null,
                                    tint = androidx.compose.material3.MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f),
                                    modifier = Modifier.size(48.dp)
                                )
                                androidx.compose.foundation.layout.Spacer(modifier = Modifier.height(16.dp))
                                Text(text = "تراکنشی با این فیلترها یافت نشد", fontSize = 16.sp, color = androidx.compose.material3.MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                    }
                }
            }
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
        colors = androidx.compose.material3.FilterChipDefaults.filterChipColors(
            containerColor = color,
            selectedContainerColor = color
        ),
        shape = RoundedCornerShape(20.dp)
    )
}

@Composable
fun DateField(
    label: String,
    date: Date?,
    onDateSelected: (Date) -> Unit,
    modifier: androidx.compose.ui.Modifier = androidx.compose.ui.Modifier
) {
    val text = date?.let { JalaliCalendar.format(it) } ?: ""
    androidx.compose.material3.TextField(
        value = text,
        onValueChange = {},
        label = { Text(text = label) },
        readOnly = true,
        trailingIcon = { Icon(imageVector = androidx.compose.material.icons.Icons.Default.CalendarMonth, contentDescription = null) },
        modifier = modifier,
        singleLine = true
    )
}

@Composable
fun SearchResultRow(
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
