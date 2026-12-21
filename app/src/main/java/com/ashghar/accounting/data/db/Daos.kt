package com.ashghar.accounting.data.db

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import androidx.room.Delete
import com.ashghar.accounting.data.db.AccountEntity
import com.ashghar.accounting.data.db.CategoryEntity
import com.ashghar.accounting.data.db.TransactionEntity
import com.ashghar.accounting.data.db.BudgetEntity
import com.ashghar.accounting.data.db.DebtEntity
import com.ashghar.accounting.data.db.RecurringTransactionEntity
import com.ashghar.accounting.data.db.SmsLogEntity
import java.util.Date

@Dao
interface AccountDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(account: AccountEntity): Long

    @Update
    suspend fun update(account: AccountEntity): Int

    @Delete
    suspend fun delete(account: AccountEntity): Int

    @Query("SELECT * FROM accounts WHERE isActive = 1 ORDER BY id, name")
    suspend fun getAllActive(): List<AccountEntity>

    @Query("SELECT * FROM accounts ORDER BY id, name")
    suspend fun getAll(): List<AccountEntity>

    @Query("SELECT * FROM accounts WHERE id = :id")
    suspend fun getById(id: Long): AccountEntity?

    @Query("SELECT * FROM accounts WHERE cardNumber LIKE :cardLast4")
    suspend fun findByCardLast4(cardLast4: String): AccountEntity?

    @Query("SELECT SUM(currentBalance) FROM accounts WHERE isActive = 1")
    suspend fun getTotalBalance(): Long?

    @Query("UPDATE accounts SET currentBalance = currentBalance + :amount WHERE id = :id")
    suspend fun adjustBalance(id: Long, amount: Long): Int
}

@Dao
interface CategoryDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(category: CategoryEntity): Long

    @Update
    suspend fun update(category: CategoryEntity): Int

    @Delete
    suspend fun delete(category: CategoryEntity): Int

    @Query("SELECT * FROM categories WHERE type = :type ORDER BY sortOrder, name")
    suspend fun getByType(type: com.ashghar.accounting.data.db.TransactionType): List<CategoryEntity>

    @Query("SELECT * FROM categories WHERE parentId IS NULL ORDER BY sortOrder, name")
    suspend fun getRootCategories(): List<CategoryEntity>

    @Query("SELECT * FROM categories WHERE parentId = :parentId ORDER BY sortOrder, name")
    suspend fun getSubCategories(parentId: Long): List<CategoryEntity>

    @Query("SELECT * FROM categories WHERE id = :id")
    suspend fun getById(id: Long): CategoryEntity?

    @Query("SELECT * FROM categories ORDER BY type, sortOrder, name")
    suspend fun getAll(): List<CategoryEntity>
}

@Dao
interface TransactionDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(transaction: TransactionEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(transactions: List<TransactionEntity>): List<Long>

    @Update
    suspend fun update(transaction: TransactionEntity): Int

    @Delete
    suspend fun delete(transaction: TransactionEntity): Int

    @Query("DELETE FROM transactions WHERE id = :id")
    suspend fun deleteById(id: Long): Int

    @Query("SELECT * FROM transactions WHERE accountId = :accountId ORDER BY transactionDate DESC, transactionTime DESC LIMIT :limit OFFSET :offset")
    suspend fun getByAccount(accountId: Long, limit: Int, offset: Int): List<TransactionEntity>

    @Query("SELECT * FROM transactions WHERE accountId = :accountId AND transactionDate BETWEEN :startDate AND :endDate ORDER BY transactionDate DESC, transactionTime DESC")
    suspend fun getByAccountAndDateRange(accountId: Long, startDate: Date, endDate: Date): List<TransactionEntity>

    @Query("SELECT * FROM transactions WHERE categoryId = :categoryId ORDER BY transactionDate DESC")
    suspend fun getByCategory(categoryId: Long): List<TransactionEntity>

    @Query("SELECT * FROM transactions WHERE type = :type ORDER BY transactionDate DESC LIMIT :limit OFFSET :offset")
    suspend fun getByType(type: com.ashghar.accounting.data.db.TransactionType, limit: Int, offset: Int): List<TransactionEntity>

    @Query("SELECT * FROM transactions WHERE transactionDate BETWEEN :startDate AND :endDate ORDER BY transactionDate DESC, transactionTime DESC")
    suspend fun getByDateRange(startDate: Date, endDate: Date): List<TransactionEntity>

    @Query("SELECT * FROM transactions WHERE smsHash = :hash")
    suspend fun findBySmsHash(hash: String): TransactionEntity?

    @Query("SELECT * FROM transactions WHERE description LIKE :query OR tags LIKE :query ORDER BY transactionDate DESC")
    suspend fun searchByText(query: String): List<TransactionEntity>

    @Query("SELECT * FROM transactions WHERE amount = :amount ORDER BY transactionDate DESC")
    suspend fun searchByAmount(amount: Long): List<TransactionEntity>

    @Query("SELECT * FROM transactions WHERE accountId = :accountId AND transactionDate BETWEEN :startDate AND :endDate ORDER BY transactionDate DESC")
    suspend fun getForReport(accountId: Long, startDate: Date, endDate: Date): List<TransactionEntity>

    @Query("SELECT SUM(CASE WHEN type = 'INCOME' THEN amount ELSE 0 END) as income, SUM(CASE WHEN type = 'EXPENSE' THEN amount ELSE 0 END) as expense FROM transactions WHERE accountId = :accountId AND transactionDate BETWEEN :startDate AND :endDate")
    suspend fun getSumByAccountAndDateRange(accountId: Long, startDate: Date, endDate: Date): SumResult?

    @Query("SELECT SUM(CASE WHEN type = 'INCOME' THEN amount ELSE 0 END) as income, SUM(CASE WHEN type = 'EXPENSE' THEN amount ELSE 0 END) as expense FROM transactions WHERE transactionDate BETWEEN :startDate AND :endDate")
    suspend fun getTotalSumByDateRange(startDate: Date, endDate: Date): SumResult?

    @Query("SELECT categoryId, SUM(amount) as total FROM transactions WHERE type = 'EXPENSE' AND transactionDate BETWEEN :startDate AND :endDate GROUP BY categoryId ORDER BY total DESC")
    suspend fun getExpenseByCategory(startDate: Date, endDate: Date): List<CategorySum>

    @Query("SELECT strftime('%Y-%m', transactionDate) as month, SUM(CASE WHEN type = 'INCOME' THEN amount ELSE 0 END) as income, SUM(CASE WHEN type = 'EXPENSE' THEN amount ELSE 0 END) as expense FROM transactions WHERE transactionDate BETWEEN :startDate AND :endDate GROUP BY month ORDER BY month")
    suspend fun getMonthlyComparison(startDate: Date, endDate: Date): List<MonthlySum>

    @Query("SELECT * FROM transactions WHERE isTransfer = 1 AND transferPairId = :pairId")
    suspend fun getTransferPair(pairId: Long): List<TransactionEntity>

    @Query("SELECT COUNT(*) FROM transactions WHERE accountId = :accountId")
    suspend fun countByAccount(accountId: Long): Int

    @Query("SELECT * FROM transactions ORDER BY transactionDate DESC, transactionTime DESC")
    suspend fun getAll(): List<TransactionEntity>
}

@Dao
interface BudgetDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(budget: BudgetEntity): Long

    @Update
    suspend fun update(budget: BudgetEntity): Int

    @Delete
    suspend fun delete(budget: BudgetEntity): Int

    @Query("SELECT * FROM budgets WHERE isActive = 1 AND categoryId = :categoryId")
    suspend fun getActiveByCategory(categoryId: Long): BudgetEntity?

    @Query("SELECT * FROM budgets WHERE isActive = 1 AND :date BETWEEN startDate AND COALESCE(endDate, '9999-12-31')")
    suspend fun getActiveBudgets(date: Date): List<BudgetEntity>

    @Query("SELECT * FROM budgets WHERE categoryId = :categoryId")
    suspend fun getByCategory(categoryId: Long): List<BudgetEntity>

    @Query("SELECT * FROM budgets ORDER BY startDate DESC")
    suspend fun getAll(): List<BudgetEntity>
}

@Dao
interface DebtDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(debt: DebtEntity): Long

    @Update
    suspend fun update(debt: DebtEntity): Int

    @Delete
    suspend fun delete(debt: DebtEntity): Int

    @Query("SELECT * FROM debts WHERE isPaid = 0 ORDER BY dueDate ASC")
    suspend fun getUnpaid(): List<DebtEntity>

    @Query("SELECT * FROM debts WHERE type = :type ORDER BY createdAt DESC")
    suspend fun getByType(type: com.ashghar.accounting.data.db.DebtType): List<DebtEntity>

    @Query("SELECT * FROM debts WHERE dueDate IS NOT NULL AND dueDate <= :date AND isPaid = 0")
    suspend fun getOverdue(date: Date): List<DebtEntity>

    @Query("SELECT SUM(CASE WHEN type = 'LEND' THEN amount ELSE 0 END) as lend, SUM(CASE WHEN type = 'BORROW' THEN amount ELSE 0 END) as borrow FROM debts WHERE isPaid = 0")
    suspend fun getTotals(): DebtTotals?

    @Query("SELECT * FROM debts ORDER BY createdAt DESC")
    suspend fun getAll(): List<DebtEntity>
}

@Dao
interface RecurringTransactionDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(rt: RecurringTransactionEntity): Long

    @Update
    suspend fun update(rt: RecurringTransactionEntity): Int

    @Delete
    suspend fun delete(rt: RecurringTransactionEntity): Int

    @Query("SELECT * FROM recurring_transactions WHERE isActive = 1 AND nextRunDate <= :date")
    suspend fun getDueTransactions(date: Date): List<RecurringTransactionEntity>

    @Query("SELECT * FROM recurring_transactions WHERE isActive = 1")
    suspend fun getAllActive(): List<RecurringTransactionEntity>
}

@Dao
interface SmsLogDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(log: SmsLogEntity): Long

    @Query("SELECT * FROM sms_logs WHERE sender = :sender AND body = :body AND receivedAt = :receivedAt")
    suspend fun findDuplicate(sender: String, body: String, receivedAt: Date): SmsLogEntity?

    @Query("SELECT * FROM sms_logs ORDER BY receivedAt DESC LIMIT :limit")
    suspend fun getRecent(limit: Int): List<SmsLogEntity>
}

data class SumResult(val income: Long?, val expense: Long?)
data class CategorySum(val categoryId: Long, val total: Long)
data class MonthlySum(val month: String, val income: Long?, val expense: Long?)
data class DebtTotals(val lend: Long?, val borrow: Long?)
