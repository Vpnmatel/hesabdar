package com.ashghar.accounting.ui.screens.accounts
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ashghar.accounting.data.db.AccountEntity
import com.ashghar.accounting.data.db.CardType
import com.ashghar.accounting.ui.components.AmountText
import com.ashghar.accounting.util.CurrencyFormat

@Composable
fun AccountsScreen(
    accounts: List<AccountEntity>,
    totalBalance: Long,
    onAccountClick: (AccountEntity) -> Unit,
    onAddAccount: () -> Unit,
    onEditAccount: (AccountEntity) -> Unit,
    onDeleteAccount: (AccountEntity) -> Unit,
    modifier: androidx.compose.ui.Modifier = androidx.compose.ui.Modifier
) {
    Column(modifier = modifier.fillMaxSize()) {
        TopAppBar(
            title = { Text(text = "حساب‌ها و کارت‌ها", fontWeight = FontWeight.Bold) },
            colors = TopAppBarDefaults.topAppBarColors(containerColor = androidx.compose.material3.MaterialTheme.colorScheme.surface),
            actions = {
                androidx.compose.material3.IconButton(onClick = onAddAccount) {
                    Icon(imageVector = androidx.compose.material.icons.Icons.Default.Add, contentDescription = "افزودن حساب", modifier = Modifier.size(24.dp))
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
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(text = "موجودی کل", fontSize = 14.sp, color = androidx.compose.material3.MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.8f))
                        androidx.compose.foundation.layout.Spacer(modifier = Modifier.height(4.dp))
                        AmountText(amount = totalBalance, isIncome = totalBalance >= 0, fontSize = 28, color = androidx.compose.material3.MaterialTheme.colorScheme.onPrimaryContainer)
                    }
                    Box(
                        modifier = Modifier.size(60.dp)
                            .background(androidx.compose.material3.MaterialTheme.colorScheme.primary)
                            .clip(RoundedCornerShape(14.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(imageVector = androidx.compose.material.icons.Icons.Default.AccountBalanceWallet, contentDescription = null, tint = androidx.compose.material3.MaterialTheme.colorScheme.onPrimary, modifier = Modifier.size(28.dp))
                    }
                }
            }
        }

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp, vertical = 8.dp),
            contentPadding = androidx.compose.foundation.layout.PaddingValues(bottom = 100.dp)
        ) {
            items(accounts) { account ->
                AccountCard(
                    account = account,
                    onClick = { onAccountClick(account) },
                    onEdit = { onEditAccount(account) },
                    onDelete = { onDeleteAccount(account) }
                )
            }
            if (accounts.isEmpty()) {
                item {
                    androidx.compose.foundation.layout.Box(
                        modifier = Modifier.fillMaxWidth().padding(32.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Icon(
                                imageVector = androidx.compose.material.icons.Icons.Default.CreditCardOff,
                                contentDescription = null,
                                tint = androidx.compose.material3.MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f),
                                modifier = Modifier.size(48.dp)
                            )
                            androidx.compose.foundation.layout.Spacer(modifier = Modifier.height(16.dp))
                            Text(text = "هنوز حسابی اضافه نشده", fontSize = 16.sp, color = androidx.compose.material3.MaterialTheme.colorScheme.onSurfaceVariant)
                            androidx.compose.foundation.layout.Spacer(modifier = Modifier.height(8.dp))
                            Text(text = "حساب بانکی خود را اضافه کنید", fontSize = 14.sp, color = androidx.compose.material3.MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f))
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun AccountCard(
    account: AccountEntity,
    onClick: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
    modifier: androidx.compose.ui.Modifier = androidx.compose.ui.Modifier
) {
    val cardTypeIcon = when (account.cardType) {
        CardType.CREDIT -> androidx.compose.material.icons.Icons.Default.CreditCard
        CardType.PREPAID -> androidx.compose.material.icons.Icons.Default.Payments
        else -> androidx.compose.material.icons.Icons.Default.CreditCard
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
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier.size(48.dp)
                            .background(Color(account.color))
                            .clip(RoundedCornerShape(12.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(imageVector = cardTypeIcon, contentDescription = null, tint = Color.White, modifier = Modifier.size(24.dp))
                    }
                    androidx.compose.foundation.layout.Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text(text = account.name, fontSize = 16.sp, fontWeight = FontWeight.Bold, maxLines = 1)
                        Text(text = "${account.bankName} • ••• ${account.cardNumber.takeLast(4)}", fontSize = 12.sp, color = androidx.compose.material3.MaterialTheme.colorScheme.onSurfaceVariant)
                        Text(text = "${account.ownerName} • ${account.cardType.name}", fontSize = 11.sp, color = androidx.compose.material3.MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f))
                    }
                }
                Column(horizontalAlignment = Alignment.End) {
                    AmountText(amount = account.currentBalance, isIncome = account.currentBalance >= 0, fontSize = 16)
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
        }
    }
}
