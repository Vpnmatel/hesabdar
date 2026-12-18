package com.ashghar.accounting.ui.screens.debts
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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ashghar.accounting.data.db.DebtEntity
import com.ashghar.accounting.data.db.DebtType
import com.ashghar.accounting.ui.components.AmountText
import com.ashghar.accounting.util.CurrencyFormat
import com.ashghar.accounting.util.JalaliCalendar
import java.util.Date

@Composable
fun DebtsScreen(
    debts: List<DebtEntity>,
    totals: Pair<Long, Long>,
    onDebtClick: (DebtEntity) -> Unit,
    onAddDebt: () -> Unit,
    onEditDebt: (DebtEntity) -> Unit,
    onDeleteDebt: (DebtEntity) -> Unit,
    onMarkPaid: (DebtEntity) -> Unit,
    modifier: androidx.compose.ui.Modifier = androidx.compose.ui.Modifier
) {
    var selectedType by androidx.compose.runtime.remember { androidx.compose.runtime.mutableStateOf(DebtType.LEND) }

    val filteredDebts = debts.filter { it.type == selectedType }
    val lendTotal = totals.first
    val borrowTotal = totals.second

    Column(modifier = modifier.fillMaxSize()) {
        TopAppBar(
            title = { Text(text = "بدهی و طلب", fontWeight = FontWeight.Bold) },
            colors = TopAppBarDefaults.topAppBarColors(containerColor = androidx.compose.material3.MaterialTheme.colorScheme.surface),
            actions = {
                androidx.compose.material3.IconButton(onClick = onAddDebt) {
                    Icon(imageVector = androidx.compose.material.icons.Icons.Default.Add, contentDescription = "افزودن بدهی/طلب", modifier = Modifier.size(24.dp))
                }
            }
        )

        Card(
            modifier = Modifier.fillMaxWidth().padding(16.dp),
            shape = RoundedCornerShape(16.dp),
            colors = androidx.compose.material3.CardDefaults.cardColors(
                containerColor = androidx.compose.material3.MaterialTheme.colorScheme.primaryContainer
            )
        ) {
            androidx.compose.foundation.layout.Box(
                modifier = Modifier.padding(24.dp),
                contentAlignment = Alignment.CenterStart
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(text = "مجموع طلب", fontSize = 12.sp, color = androidx.compose.material3.MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.8f))
                        AmountText(amount = lendTotal, isIncome = true, fontSize = 20, color = androidx.compose.material3.MaterialTheme.colorScheme.onPrimaryContainer)
                    }
                    androidx.compose.foundation.layout.Box(
                        modifier = Modifier.width(1.dp).fillMaxHeight(),
                        contentAlignment = Alignment.Center
                    ) {
                        androidx.compose.foundation.layout.Box(modifier = Modifier.width(1.dp).height(40.dp).background(androidx.compose.material3.MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.3f)))
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(text = "مجموع بدهی", fontSize = 12.sp, color = androidx.compose.material3.MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.8f))
                        AmountText(amount = borrowTotal, isIncome = false, fontSize = 20, color = androidx.compose.material3.MaterialTheme.colorScheme.onPrimaryContainer)
                    }
                }
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            TypeTab(
                text = "طلب‌ها",
                type = DebtType.LEND,
                isSelected = selectedType == DebtType.LEND,
                onClick = { selectedType = DebtType.LEND }
            )
            TypeTab(
                text = "بدهی‌ها",
                type = DebtType.BORROW,
                isSelected = selectedType == DebtType.BORROW,
                onClick = { selectedType = DebtType.BORROW }
            )
        }

        androidx.compose.foundation.layout.Spacer(modifier = Modifier.height(8.dp))

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp, vertical = 8.dp),
            contentPadding = androidx.compose.foundation.layout.PaddingValues(bottom = 100.dp)
        ) {
            items(filteredDebts) { debt ->
                DebtCard(
                    debt = debt,
                    onClick = { onDebtClick(debt) },
                    onEdit = { onEditDebt(debt) },
                    onDelete = { onDeleteDebt(debt) },
                    onMarkPaid = { onMarkPaid(debt) }
                )
            }
            if (filteredDebts.isEmpty()) {
                item {
                    androidx.compose.foundation.layout.Box(
                        modifier = Modifier.fillMaxWidth().padding(32.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Icon(
                                imageVector = androidx.compose.material.icons.Icons.Default.Handshake,
                                contentDescription = null,
                                tint = androidx.compose.material3.MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f),
                                modifier = Modifier.size(48.dp)
                            )
                            androidx.compose.foundation.layout.Spacer(modifier = Modifier.height(16.dp))
                            Text(text = "${if (selectedType == DebtType.LEND) "طلب" else "بدهی"}ی وجود ندارد", fontSize = 16.sp, color = androidx.compose.material3.MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun TypeTab(
    text: String,
    type: DebtType,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: androidx.compose.ui.Modifier = androidx.compose.ui.Modifier
) {
    val color = if (type == DebtType.LEND) Color(0xFF2E7D32) else Color(0xFFC62828)

    androidx.compose.material3.SegmentedButton(
        selected = isSelected,
        onClick = onClick,
        modifier = modifier.weight(1f),
        colors = androidx.compose.material3.SegmentedButtonDefaults.segmentedButtonColors(
            containerColor = if (isSelected) color else androidx.compose.material3.MaterialTheme.colorScheme.surfaceVariant,
            contentColor = if (isSelected) Color.White else androidx.compose.material3.MaterialTheme.colorScheme.onSurfaceVariant
        ),
        shape = RoundedCornerShape(20.dp)
    ) {
        Text(text = text, fontSize = 14.sp, fontWeight = FontWeight.Medium)
    }
}

@Composable
fun DebtCard(
    debt: DebtEntity,
    onClick: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
    onMarkPaid: () -> Unit,
    modifier: androidx.compose.ui.Modifier = androidx.compose.ui.Modifier
) {
    val isLend = debt.type == DebtType.LEND
    val isOverdue = debt.dueDate != null && debt.dueDate!! < Date() && !debt.isPaid

    Card(
        modifier = modifier.fillMaxWidth().padding(vertical = 4.dp),
        onClick = onClick,
        shape = RoundedCornerShape(12.dp),
        elevation = androidx.compose.material3.CardDefaults.cardElevation(defaultElevation = 0.dp),
        colors = androidx.compose.material3.CardDefaults.cardColors(
            containerColor = if (debt.isPaid) androidx.compose.material3.MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f) else androidx.compose.material3.MaterialTheme.colorScheme.surface
        )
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
                        Box(
                            modifier = Modifier.size(40.dp)
                                .background(
                                    if (isLend) Color(0xFF2E7D32).copy(alpha = 0.15f)
                                    else Color(0xFFC62828).copy(alpha = 0.15f)
                                )
                                .clip(RoundedCornerShape(10.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = if (isLend) androidx.compose.material.icons.Icons.Default.ArrowUpward else androidx.compose.material.icons.Icons.Default.ArrowDownward,
                                contentDescription = null,
                                tint = if (isLend) Color(0xFF2E7D32) else Color(0xFFC62828),
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        androidx.compose.foundation.layout.Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text(text = debt.personName, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                            debt.personPhone?.let {
                                Text(text = it, fontSize = 11.sp, color = androidx.compose.material3.MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                    }
                    Column(horizontalAlignment = Alignment.End) {
                        AmountText(amount = debt.amount, isIncome = isLend, fontSize = 16)
                        if (debt.isPaid) {
                            Text(text = "پرداخت شده", fontSize = 10.sp, color = Color(0xFF2E7D32))
                        } else if (isOverdue) {
                            Text(text = "معوق", fontSize = 10.sp, color = Color(0xFFC62828))
                        }
                    }
                }

                if (!debt.isPaid) {
                    androidx.compose.foundation.layout.Spacer(modifier = Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        debt.dueDate?.let { dueDate ->
                            Text(text = "سررسید: ${JalaliCalendar.format(dueDate)}", fontSize = 12.sp, color = if (isOverdue) Color(0xFFC62828) else androidx.compose.material3.MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            if (!debt.isPaid) {
                                androidx.compose.material3.Button(onClick = onMarkPaid) {
                                    Text(text = "پرداخت", fontSize = 12.sp)
                                }
                            }
                            androidx.compose.material3.IconButton(onClick = onEdit) {
                                Icon(imageVector = androidx.compose.material.icons.Icons.Default.Edit, contentDescription = "ویرایش", modifier = Modifier.size(18.dp))
                            }
                            androidx.compose.material3.IconButton(onClick = onDelete) {
                                Icon(imageVector = androidx.compose.material.icons.Icons.Default.Delete, contentDescription = "حذف", tint = Color(0xFFC62828), modifier = Modifier.size(18.dp))
                            }
                        }
                    }
                }

                debt.description?.let { desc ->
                    androidx.compose.foundation.layout.Spacer(modifier = Modifier.height(4.dp))
                    Text(text = desc, fontSize = 12.sp, color = androidx.compose.material3.MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1)
                }
            }
        }
    }
}
