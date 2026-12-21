package com.ashghar.accounting.ui.dialogs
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
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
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
import com.ashghar.accounting.data.db.AccountEntity
import com.ashghar.accounting.data.db.CategoryEntity
import com.ashghar.accounting.data.db.TransactionEntity
import com.ashghar.accounting.data.db.TransactionType
import com.ashghar.accounting.util.CurrencyFormat
import com.ashghar.accounting.util.JalaliCalendar
import java.util.Date

@Composable
fun AddTransactionDialog(
    accounts: List<AccountEntity>,
    categories: List<CategoryEntity>,
    initialTransaction: TransactionEntity? = null,
    onDismiss: () -> Unit,
    onSave: (TransactionEntity) -> Unit,
    modifier: androidx.compose.ui.Modifier = androidx.compose.ui.Modifier
) {
    val isEditing = initialTransaction != null
    var selectedType by remember { mutableStateOf(initialTransaction?.type ?: TransactionType.EXPENSE) }
    var selectedAccount by remember { mutableStateOf<AccountEntity?>(initialTransaction?.let { tx -> accounts.find { it.id == tx.accountId } } ?: accounts.firstOrNull()) }
    var selectedCategory by remember { mutableStateOf<CategoryEntity?>(initialTransaction?.categoryId?.let { catId -> categories.find { it.id == catId } } ?: categories.filter { it.type == selectedType }.firstOrNull()) }
    var amountText by remember { mutableStateOf(initialTransaction?.amount?.toString() ?: "") }
    var description by remember { mutableStateOf(initialTransaction?.description ?: "") }
    var tags by remember { mutableStateOf(initialTransaction?.tags ?: "") }
    var transactionDate by remember { mutableStateOf(initialTransaction?.transactionDate ?: Date()) }
    var transactionTime by remember { mutableStateOf(initialTransaction?.transactionTime ?: JalaliCalendar.format(Date(), "HH:mm")) }
    var isTransfer by remember { mutableStateOf(initialTransaction?.isTransfer ?: false) }
    var transferAccount by remember { mutableStateOf<AccountEntity?>(null) }

    val expenseCategories = categories.filter { it.type == TransactionType.EXPENSE }
    val incomeCategories = categories.filter { it.type == TransactionType.INCOME }
    val filteredCategories = if (selectedType == TransactionType.INCOME) incomeCategories else expenseCategories

    Card(
        modifier = modifier
            .fillMaxWidth()
            .heightIn(max = 600.dp)
            .padding(16.dp),
        shape = RoundedCornerShape(20.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(text = if (isEditing) "ویرایش تراکنش" else "تراکنش جدید", fontSize = 20.sp, fontWeight = FontWeight.Bold)
                Icon(imageVector = androidx.compose.material.icons.Icons.Default.Close, contentDescription = "بستن", modifier = Modifier
                    .fillMaxWidth()
                    .wrapContentWidth(Alignment.End)
                    .padding(16.dp)
                    .clickable { onDismiss() }
                    .size(24.dp))
            }

            androidx.compose.foundation.layout.Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    TypeButton(text = "هزینه", type = TransactionType.EXPENSE, isSelected = selectedType == TransactionType.EXPENSE, onClick = { selectedType = TransactionType.EXPENSE; selectedCategory = expenseCategories.firstOrNull() })
                    TypeButton(text = "درآمد", type = TransactionType.INCOME, isSelected = selectedType == TransactionType.INCOME, onClick = { selectedType = TransactionType.INCOME; selectedCategory = incomeCategories.firstOrNull() })
                    TypeButton(text = "انتقال", type = TransactionType.TRANSFER, isSelected = selectedType == TransactionType.TRANSFER, onClick = { selectedType = TransactionType.TRANSFER; isTransfer = true })
                }

                if (isTransfer) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        AccountDropdown(
                            label = "از حساب",
                            accounts = accounts,
                            selected = selectedAccount,
                            onSelect = { selectedAccount = it }
                        )
                        AccountDropdown(
                            label = "به حساب",
                            accounts = accounts.filter { it != selectedAccount },
                            selected = transferAccount,
                            onSelect = { transferAccount = it }
                        )
                    }
                } else {
                    AccountDropdown(
                        label = "حساب",
                        accounts = accounts,
                        selected = selectedAccount,
                        onSelect = { selectedAccount = it }
                    )
                }

                CategoryDropdown(
                    label = "دسته‌بندی",
                    categories = filteredCategories,
                    selected = selectedCategory,
                    onSelect = { selectedCategory = it }
                )

                TextField(
                    value = amountText,
                    onValueChange = { amountText = it.filter { it.isDigit() } },
                    label = { Text(text = "مبلغ (تومان)") },
                    keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(keyboardType = androidx.compose.ui.text.input.KeyboardType.Number),
                    leadingIcon = { Icon(imageVector = androidx.compose.material.icons.Icons.Default.AttachMoney, contentDescription = null) },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )

                TextField(
                    value = description,
                    onValueChange = { description = it },
                    label = { Text(text = "توضیحات (اختیاری)") },
                    leadingIcon = { Icon(imageVector = androidx.compose.material.icons.Icons.Default.Description, contentDescription = null) },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )

                TextField(
                    value = tags,
                    onValueChange = { tags = it },
                    label = { Text(text = "برچسب‌ها (با کاما جدا کنید)") },
                    leadingIcon = { Icon(imageVector = androidx.compose.material.icons.Icons.Default.Label, contentDescription = null) },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    DateField(
                        label = "تاریخ",
                        date = transactionDate,
                        onDateSelected = { transactionDate = it }
                    )
                    TimeField(
                        label = "ساعت",
                        time = transactionTime,
                        onTimeSelected = { transactionTime = it }
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Button(
                    onClick = onDismiss,
                    modifier = Modifier.weight(1f),
                    colors = androidx.compose.material3.ButtonDefaults.buttonColors(
                        containerColor = androidx.compose.material3.MaterialTheme.colorScheme.surfaceVariant
                    )
                ) {
                    Text(text = "انصراف", fontWeight = FontWeight.Medium)
                }
                Button(
                    onClick = {
                        val amount = amountText.toLongOrNull() ?: 0L
                        if (amount > 0 && selectedAccount != null) {
                            val tx = TransactionEntity(
                                id = initialTransaction?.id ?: 0,
                                accountId = selectedAccount!!.id,
                                categoryId = selectedCategory?.id,
                                amount = amount,
                                type = selectedType,
                                description = description.takeIf { it.isNotBlank() },
                                transactionDate = transactionDate,
                                transactionTime = transactionTime,
                                isManual = true,
                                isTransfer = isTransfer,
                                transferPairId = if (isTransfer) System.currentTimeMillis() else null,
                                referenceId = initialTransaction?.referenceId,
                                smsHash = initialTransaction?.smsHash,
                                tags = tags.takeIf { it.isNotBlank() }
                            )
                            onSave(tx)
                        }
                    },
                    modifier = Modifier.weight(1f),
                    enabled = amountText.toLongOrNull() ?: 0L > 0 && selectedAccount != null
                ) {
                    Text(text = if (isEditing) "ذخیره" else "افزودن", fontWeight = FontWeight.Medium)
                }
            }
        }
    }
}

@Composable
fun TypeButton(
    text: String,
    type: TransactionType,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: androidx.compose.ui.Modifier = androidx.compose.ui.Modifier
) {
    val color = when (type) {
        TransactionType.INCOME -> Color(0xFF2E7D32)
        TransactionType.EXPENSE -> Color(0xFFC62828)
        TransactionType.TRANSFER -> Color(0xFF1565C0)
    }

    androidx.compose.material3.Button(
        onClick = onClick,
        modifier = modifier,
        colors = androidx.compose.material3.ButtonDefaults.buttonColors(
            containerColor = if (isSelected) color else androidx.compose.material3.MaterialTheme.colorScheme.surfaceVariant,
            contentColor = if (isSelected) Color.White else androidx.compose.material3.MaterialTheme.colorScheme.onSurfaceVariant
        ),
        shape = RoundedCornerShape(12.dp)
    ) {
        Text(text = text, fontSize = 14.sp, fontWeight = FontWeight.Medium)
    }
}

@Composable
fun AccountDropdown(
    label: String,
    accounts: List<AccountEntity>,
    selected: AccountEntity?,
    onSelect: (AccountEntity) -> Unit,
    modifier: androidx.compose.ui.Modifier = androidx.compose.ui.Modifier
) {
    var expanded by androidx.compose.runtime.remember { androidx.compose.runtime.mutableStateOf(false) }

    Box(modifier = modifier) {
        Column {
            androidx.compose.material3.TextField(
                value = selected?.name ?: "",
                onValueChange = {},
                label = { Text(text = label) },
                readOnly = true,
                trailingIcon = { Icon(imageVector = if (expanded) androidx.compose.material.icons.Icons.Default.ExpandLess else androidx.compose.material.icons.Icons.Default.ExpandMore, contentDescription = null) },
                modifier = Modifier.fillMaxWidth()
            )
            if (expanded) {
                Card(
                    modifier = Modifier.fillMaxWidth().padding(top = 4.dp),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Column {
                        accounts.forEach { account ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(16.dp)
                                    .clickable { onSelect(account); expanded = false },
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(text = account.name, fontSize = 14.sp)
                                Text(text = "•••• ${account.cardNumber.takeLast(4)}", fontSize = 12.sp, color = androidx.compose.material3.MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun CategoryDropdown(
    label: String,
    categories: List<CategoryEntity>,
    selected: CategoryEntity?,
    onSelect: (CategoryEntity) -> Unit,
    modifier: androidx.compose.ui.Modifier = androidx.compose.ui.Modifier
) {
    var expanded by androidx.compose.runtime.remember { androidx.compose.runtime.mutableStateOf(false) }

    Box(modifier = modifier.fillMaxWidth()) {
        Column {
            androidx.compose.material3.TextField(
                value = selected?.name ?: "",
                onValueChange = {},
                label = { Text(text = label) },
                readOnly = true,
                trailingIcon = { Icon(imageVector = if (expanded) androidx.compose.material.icons.Icons.Default.ExpandLess else androidx.compose.material.icons.Icons.Default.ExpandMore, contentDescription = null) },
                modifier = Modifier.fillMaxWidth()
            )
            if (expanded) {
                Card(
                    modifier = Modifier.fillMaxWidth().padding(top = 4.dp),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Column {
                        categories.forEach { cat ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(16.dp)
                                    .clickable { onSelect(cat); expanded = false },
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Box(
                                        modifier = Modifier.size(32.dp)
                                            .background(Color(cat.color).copy(alpha = 0.15f))
                                            .clip(RoundedCornerShape(8.dp)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(imageVector = getCategoryIcon(cat.icon), contentDescription = null, tint = Color(cat.color), modifier = Modifier.size(16.dp))
                                    }
                                    androidx.compose.foundation.layout.Spacer(modifier = Modifier.width(12.dp))
                                    Text(text = cat.name, fontSize = 14.sp)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun DateField(
    label: String,
    date: Date,
    onDateSelected: (Date) -> Unit,
    modifier: androidx.compose.ui.Modifier = androidx.compose.ui.Modifier
) {
    val text = JalaliCalendar.format(date)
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
fun TimeField(
    label: String,
    time: String,
    onTimeSelected: (String) -> Unit,
    modifier: androidx.compose.ui.Modifier = androidx.compose.ui.Modifier
) {
    androidx.compose.material3.TextField(
        value = time,
        onValueChange = {},
        label = { Text(text = label) },
        readOnly = true,
        trailingIcon = { Icon(imageVector = androidx.compose.material.icons.Icons.Default.AccessTime, contentDescription = null) },
        modifier = modifier,
        singleLine = true
    )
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
