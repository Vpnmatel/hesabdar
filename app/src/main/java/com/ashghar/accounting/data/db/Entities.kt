package com.ashghar.accounting.data.db

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey
import java.util.Date

@Entity(tableName = "accounts", indices = [Index(value = ["cardNumber"])])
data class AccountEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val bankName: String,
    val cardNumber: String,
    val ownerName: String,
    val cardType: CardType,
    val initialBalance: Long = 0,
    val currentBalance: Long = 0,
    val color: Int = 0xFF1B5E20.toInt(),
    val icon: String = "bank",
    val isActive: Boolean = true,
    val createdAt: Date = Date(),
    val updatedAt: Date = Date()
)

@Entity(
    tableName = "transactions",
    indices = [
        Index(value = ["accountId"]),
        Index(value = ["transactionDate"]),
        Index(value = ["categoryId"]),
        Index(value = ["smsHash"])
    ]
)
data class TransactionEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val accountId: Long,
    val categoryId: Long? = null,
    val amount: Long,
    val type: TransactionType,
    val description: String? = null,
    val transactionDate: Date,
    val transactionTime: String,
    val referenceId: String? = null,
    val smsHash: String? = null,
    val isManual: Boolean = true,
    val isTransfer: Boolean = false,
    val transferPairId: Long? = null,
    val tags: String? = null,
    val createdAt: Date = Date(),
    val updatedAt: Date = Date()
)

@Entity(tableName = "categories")
data class CategoryEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val icon: String,
    val color: Int = 0xFF1B5E20.toInt(),
    val type: TransactionType,
    val parentId: Long? = null,
    val isSystem: Boolean = false,
    val sortOrder: Int = 0
)

@Entity(tableName = "budgets")
data class BudgetEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val categoryId: Long,
    val amount: Long,
    val period: BudgetPeriod,
    val startDate: Date,
    val endDate: Date? = null,
    val alertThreshold: Int = 80,
    val isActive: Boolean = true,
    val createdAt: Date = Date()
)

@Entity(tableName = "debts")
data class DebtEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val personName: String,
    val personPhone: String? = null,
    val amount: Long,
    val type: DebtType,
    val description: String? = null,
    val dueDate: Date? = null,
    val isPaid: Boolean = false,
    val paidDate: Date? = null,
    val createdAt: Date = Date(),
    val updatedAt: Date = Date()
)

@Entity(tableName = "sms_logs")
data class SmsLogEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val smsHash: String,
    val receivedAt: Date = Date(),
    val isProcessed: Boolean = false
)

@Entity(tableName = "recurring_transactions")
data class RecurringTransactionEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val accountId: Long,
    val categoryId: Long? = null,
    val amount: Long,
    val type: TransactionType,
    val description: String? = null,
    val frequency: RecurrenceFrequency,
    val dayOfMonth: Int? = null,
    val dayOfWeek: Int? = null,
    val startDate: Date = Date(),
    val nextRunDate: Date = Date(),
    val isActive: Boolean = true,
    val createdAt: Date = Date()
)
