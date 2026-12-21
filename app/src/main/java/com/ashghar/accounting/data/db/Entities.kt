package com.ashghar.accounting.data.db

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey
import androidx.room.TypeConverters
import com.ashghar.accounting.data.db.converters.DateConverter
import java.util.Date

@Entity(tableName = "accounts", indices = [Index(value = ["cardNumber"])])
data class AccountEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val bankName: String,
    val cardNumber: String,
    val ownerName: String,
    val cardType: CardType = CardType.DEBIT,
    val initialBalance: Long = 0,
    val currentBalance: Long = 0,
    val color: Int = 0xFF1B5E20.toInt(),
    val icon: String = "credit_card",
    val isActive: Boolean = true,
    val createdAt: Date = Date(),
    val updatedAt: Date = Date()
)

enum class CardType {
    DEBIT, CREDIT, PREPAID
}

@Entity(tableName = "categories")
data class CategoryEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val icon: String,
    val color: Int,
    val type: TransactionType = TransactionType.EXPENSE,
    val parentId: Long? = null,
    val isSystem: Boolean = false,
    val sortOrder: Int = 0
)

@Entity(tableName = "transactions", indices = [
        Index(value = ["accountId"]),
        Index(value = ["transactionDate"]),
        Index(value = ["categoryId"]),
        Index(value = ["smsHash"])
    ])
data class TransactionEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val accountId: Long,
    val categoryId: Long?,
    val amount: Long,
    val type: TransactionType,
    val description: String?,
    val transactionDate: Date,
    val transactionTime: String,
    val referenceId: String?,
    val smsHash: String?,
    val isManual: Boolean = true,
    val isTransfer: Boolean = false,
    val transferPairId: Long? = null,
    val tags: String?,
    val createdAt: Date = Date(),
    val updatedAt: Date = Date()
)

enum class TransactionType {
    INCOME, EXPENSE, TRANSFER
}

@Entity(tableName = "budgets")
data class BudgetEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val categoryId: Long,
    val amount: Long,
    val period: BudgetPeriod = BudgetPeriod.MONTHLY,
    val startDate: Date,
    val endDate: Date?,
    val alertThreshold: Int = 80,
    val isActive: Boolean = true,
    val createdAt: Date = Date()
)

enum class BudgetPeriod {
    WEEKLY, MONTHLY, YEARLY
}

@Entity(tableName = "debts")
data class DebtEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val personName: String,
    val personPhone: String?,
    val amount: Long,
    val type: DebtType,
    val description: String?,
    val dueDate: Date?,
    val isPaid: Boolean = false,
    val paidDate: Date?,
    val createdAt: Date = Date(),
    val updatedAt: Date = Date()
)

enum class DebtType {
    LEND, BORROW
}

@Entity(tableName = "recurring_transactions")
data class RecurringTransactionEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val accountId: Long,
    val categoryId: Long?,
    val amount: Long,
    val type: TransactionType,
    val description: String?,
    val frequency: RecurrenceFrequency,
    val dayOfMonth: Int?,
    val dayOfWeek: Int?,
    val startDate: Date,
    val endDate: Date?,
    val nextRunDate: Date,
    val isActive: Boolean = true,
    val createdAt: Date = Date()
)

enum class RecurrenceFrequency {
    DAILY, WEEKLY, MONTHLY, YEARLY
}

@Entity(tableName = "sms_logs")
data class SmsLogEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val sender: String,
    val body: String,
    val receivedAt: Date,
    val parsedAmount: Long?,
    val parsedDate: Date?,
    val parsedType: TransactionType?,
    val parsedCardLast4: String?,
    val matchedAccountId: Long?,
    val isProcessed: Boolean = false,
    val createdTransactionId: Long?
)
