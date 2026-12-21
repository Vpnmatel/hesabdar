package com.ashghar.accounting.ui.screens.recurring

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.ashghar.accounting.data.db.AccountEntity
import com.ashghar.accounting.data.db.CategoryEntity
import com.ashghar.accounting.data.db.RecurringTransactionEntity
import com.ashghar.accounting.data.db.RecurrenceFrequency
import com.ashghar.accounting.data.db.TransactionType
import com.ashghar.accounting.ui.dialogs.AccountDropdown
import com.ashghar.accounting.ui.dialogs.CategoryDropdown
import com.ashghar.accounting.util.CurrencyFormat
import com.ashghar.accounting.util.JalaliCalendar
import java.util.Date

@Composable
fun RecurringScreen(
    recurring: List<RecurringTransactionEntity>,
    accounts: List<AccountEntity>,
    categories: List<CategoryEntity>,
    onAddRecurring: (RecurringTransactionEntity) -> Unit,
    onDeleteRecurring: (RecurringTransactionEntity) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    var showAddDialog by remember { mutableStateOf(false) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(16.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                contentDescription = "بازگشت",
                tint = MaterialTheme.colorScheme.onBackground,
                modifier = Modifier
                    .clickable { onBack() }
                    .size(24.dp)
            )
            Spacer(modifier = Modifier.width(12.dp))
            Text(
                text = "تراکنش‌های دوره‌ای",
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onBackground
            )
        }
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = "در سررسید، تراکنش خودکار ثبت و موجودی حساب به‌روز می‌شود (با باز شدن برنامه).",
            fontSize = 12.sp,
            color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f)
        )
        Spacer(modifier = Modifier.height(12.dp))

        if (recurring.isEmpty()) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "هنوز تراکنش دوره‌ای ندارید؛ مثلاً اجاره یا قسط ماهانه را اضافه کنید.",
                    fontSize = 14.sp,
                    color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f)
                )
            }
        } else {
            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                recurring.forEach { rt ->
                    val accountName = accounts.find { it.id == rt.accountId }?.name ?: "—"
                    val categoryName = categories.find { it.id == rt.categoryId }?.name
                    val freqText = when (rt.frequency) {
                        RecurrenceFrequency.DAILY -> "هر روز"
                        RecurrenceFrequency.WEEKLY -> "هر هفته"
                        RecurrenceFrequency.MONTHLY -> "هر ماه"
                        RecurrenceFrequency.YEARLY -> "هر سال"
                    }
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = (if (rt.type == TransactionType.EXPENSE) "- " else "+ ") + CurrencyFormat.format(rt.amount),
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 15.sp,
                                    color = if (rt.type == TransactionType.EXPENSE) Color(0xFFC62828) else Color(0xFF2E7D32)
                                )
                                Text(
                                    text = "$accountName • $freqText • سررسید: ${JalaliCalendar.format(rt.nextRunDate)}",
                                    fontSize = 12.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                if (categoryName != null) {
                                    Text(
                                        text = categoryName,
                                        fontSize = 12.sp,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                            Icon(
                                imageVector = Icons.Default.Delete,
                                contentDescription = "حذف",
                                tint = Color(0xFFC62828),
                                modifier = Modifier
                                    .clickable { onDeleteRecurring(rt) }
                                    .size(24.dp)
                            )
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))
        Button(
            onClick = { showAddDialog = true },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(text = "تراکنش دوره‌ای جدید")
        }
    }

    if (showAddDialog) {
        AddRecurringDialog(
            accounts = accounts,
            categories = categories,
            onDismiss = { showAddDialog = false },
            onSave = { rt ->
                onAddRecurring(rt)
                showAddDialog = false
            }
        )
    }
}

@Composable
private fun AddRecurringDialog(
    accounts: List<AccountEntity>,
    categories: List<CategoryEntity>,
    onDismiss: () -> Unit,
    onSave: (RecurringTransactionEntity) -> Unit
) {
    var selectedAccount by remember { mutableStateOf(accounts.firstOrNull()) }
    var selectedCategory by remember { mutableStateOf<CategoryEntity?>(null) }
    var amountText by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var isExpense by remember { mutableStateOf(true) }
    var frequency by remember { mutableStateOf(RecurrenceFrequency.MONTHLY) }

    val filteredCategories = categories.filter {
        it.type == if (isExpense) TransactionType.EXPENSE else TransactionType.INCOME
    }
    val effectiveCategory = selectedCategory?.takeIf { c -> filteredCategories.any { it.id == c.id } }
    val amount = amountText.toLongOrNull() ?: 0L
    val canSave = amount > 0 && selectedAccount != null

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            shape = RoundedCornerShape(20.dp)
        ) {
            Column(
                modifier = Modifier
                    .padding(16.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(text = "تراکنش دوره‌ای جدید", fontSize = 18.sp, fontWeight = FontWeight.Bold)

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(selected = isExpense, onClick = { isExpense = true }, label = { Text("هزینه") })
                    FilterChip(selected = !isExpense, onClick = { isExpense = false }, label = { Text("درآمد") })
                }

                TextField(
                    value = amountText,
                    onValueChange = { amountText = it.filter { c -> c.isDigit() } },
                    label = { Text("مبلغ (تومان)") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )

                TextField(
                    value = description,
                    onValueChange = { description = it },
                    label = { Text("توضیحات (اختیاری)") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )

                Text(text = "تکرار", fontWeight = FontWeight.Medium, fontSize = 14.sp)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FrequencyChip("هر روز", RecurrenceFrequency.DAILY, frequency) { frequency = it }
                    FrequencyChip("هر هفته", RecurrenceFrequency.WEEKLY, frequency) { frequency = it }
                    FrequencyChip("هر ماه", RecurrenceFrequency.MONTHLY, frequency) { frequency = it }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FrequencyChip("هر سال", RecurrenceFrequency.YEARLY, frequency) { frequency = it }
                }

                AccountDropdown(
                    label = "حساب",
                    accounts = accounts,
                    selected = selectedAccount,
                    onSelect = { selectedAccount = it }
                )

                CategoryDropdown(
                    label = "دسته (اختیاری)",
                    categories = filteredCategories,
                    selected = effectiveCategory,
                    onSelect = { selectedCategory = it }
                )

                Button(
                    onClick = {
                        val account = selectedAccount ?: return@Button
                        onSave(
                            RecurringTransactionEntity(
                                accountId = account.id,
                                categoryId = effectiveCategory?.id,
                                amount = amount,
                                type = if (isExpense) TransactionType.EXPENSE else TransactionType.INCOME,
                                description = description.takeIf { it.isNotBlank() },
                                frequency = frequency,
                                dayOfMonth = null,
                                dayOfWeek = null,
                                startDate = Date(),
                                endDate = null,
                                nextRunDate = Date()
                            )
                        )
                    },
                    enabled = canSave,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(text = "ذخیره")
                }
            }
        }
    }
}

@Composable
private fun FrequencyChip(
    label: String,
    value: RecurrenceFrequency,
    selected: RecurrenceFrequency,
    onSelect: (RecurrenceFrequency) -> Unit
) {
    FilterChip(
        selected = selected == value,
        onClick = { onSelect(value) },
        label = { Text(label) }
    )
}
