package com.ashghar.accounting.data.repository
import com.ashghar.accounting.data.db.*

import com.ashghar.accounting.data.db.AppDatabase
import com.ashghar.accounting.data.db.*
import com.ashghar.accounting.util.JalaliCalendar
import java.util.Date

class AccountRepository(private val db: AppDatabase) {
    suspend fun getAllAccounts(): List<AccountEntity> = db.accountDao().getAllActive()
    suspend fun getAllAccountsAdmin(): List<AccountEntity> = db.accountDao().getAll()
    suspend fun getAccount(id: Long): AccountEntity? = db.accountDao().getById(id)
    suspend fun insertAccount(account: AccountEntity): Long = db.accountDao().insert(account)
    suspend fun updateAccount(account: AccountEntity): Int = db.accountDao().update(account)
    suspend fun deleteAccount(account: AccountEntity): Int = db.accountDao().delete(account)
    suspend fun adjustBalance(id: Long, amount: Long): Int = db.accountDao().adjustBalance(id, amount)
    suspend fun getTotalBalance(): Long = db.accountDao().getTotalBalance() ?: 0
    suspend fun findByCardLast4(last4: String): AccountEntity? = db.accountDao().findByCardLast4("%$last4")
}

class CategoryRepository(private val db: AppDatabase) {
    suspend fun getExpenseCategories(): List<CategoryEntity> =
        db.categoryDao().getByType(TransactionType.EXPENSE)
    suspend fun getIncomeCategories(): List<CategoryEntity> =
        db.categoryDao().getByType(TransactionType.INCOME)
    suspend fun getRootCategories(): List<CategoryEntity> = db.categoryDao().getRootCategories()
    suspend fun getSubCategories(parentId: Long): List<CategoryEntity> = db.categoryDao().getSubCategories(parentId)
    suspend fun getAllCategories(): List<CategoryEntity> = db.categoryDao().getAll()
    suspend fun getCategory(id: Long): CategoryEntity? = db.categoryDao().getById(id)
    suspend fun insertCategory(category: CategoryEntity): Long = db.categoryDao().insert(category)
    suspend fun updateCategory(category: CategoryEntity): Int = db.categoryDao().update(category)
    suspend fun deleteCategory(category: CategoryEntity): Int = db.categoryDao().delete(category)
}

class TransactionRepository(private val db: AppDatabase) {
    suspend fun insertTransaction(tx: TransactionEntity): Long = db.transactionDao().insert(tx)
    suspend fun insertTransactions(txs: List<TransactionEntity>): List<Long> = db.transactionDao().insertAll(txs)
    suspend fun updateTransaction(tx: TransactionEntity): Int = db.transactionDao().update(tx)
    suspend fun deleteTransaction(id: Long): Int = db.transactionDao().deleteById(id)
    suspend fun getByAccount(accountId: Long, limit: Int = 50, offset: Int = 0): List<TransactionEntity> =
        db.transactionDao().getByAccount(accountId, limit, offset)
    suspend fun getByAccountAndDateRange(accountId: Long, start: Date, end: Date): List<TransactionEntity> =
        db.transactionDao().getByAccountAndDateRange(accountId, start, end)
    suspend fun getByCategory(categoryId: Long): List<TransactionEntity> = db.transactionDao().getByCategory(categoryId)
    suspend fun getByDateRange(start: Date, end: Date): List<TransactionEntity> = db.transactionDao().getByDateRange(start, end)
    suspend fun getByType(type: TransactionType, limit: Int = 50, offset: Int = 0): List<TransactionEntity> =
        db.transactionDao().getByType(type, limit, offset)
    suspend fun findBySmsHash(hash: String): TransactionEntity? = db.transactionDao().findBySmsHash(hash)
    suspend fun searchByText(query: String): List<TransactionEntity> = db.transactionDao().searchByText("%$query%")
    suspend fun searchByAmount(amount: Long): List<TransactionEntity> = db.transactionDao().searchByAmount(amount)
    suspend fun getForReport(accountId: Long, start: Date, end: Date): List<TransactionEntity> =
        db.transactionDao().getForReport(accountId, start, end)
    suspend fun getSumByAccountAndDateRange(accountId: Long, start: Date, end: Date): SumResult? =
        db.transactionDao().getSumByAccountAndDateRange(accountId, start, end)
    suspend fun getTotalSumByDateRange(start: Date, end: Date): SumResult? =
        db.transactionDao().getTotalSumByDateRange(start, end)
    suspend fun getExpenseByCategory(start: Date, end: Date): List<CategorySum> =
        db.transactionDao().getExpenseByCategory(start, end)
    suspend fun getMonthlyComparison(start: Date, end: Date): List<MonthlySum> =
        db.transactionDao().getMonthlyComparison(start, end)
    suspend fun getTransferPair(pairId: Long): List<TransactionEntity> = db.transactionDao().getTransferPair(pairId)
    suspend fun countByAccount(accountId: Long): Int = db.transactionDao().countByAccount(accountId)
    suspend fun getAllTransactions(): List<TransactionEntity> = db.transactionDao().getAll()
}

class BudgetRepository(private val db: AppDatabase) {
    suspend fun getActiveByCategory(categoryId: Long): BudgetEntity? = db.budgetDao().getActiveByCategory(categoryId)
    suspend fun getActiveBudgets(date: Date = Date()): List<BudgetEntity> = db.budgetDao().getActiveBudgets(date)
    suspend fun getByCategory(categoryId: Long): List<BudgetEntity> = db.budgetDao().getByCategory(categoryId)
    suspend fun insertBudget(budget: BudgetEntity): Long = db.budgetDao().insert(budget)
    suspend fun updateBudget(budget: BudgetEntity): Int = db.budgetDao().update(budget)
    suspend fun deleteBudget(budget: BudgetEntity): Int = db.budgetDao().delete(budget)
    suspend fun getAllBudgets(): List<BudgetEntity> = db.budgetDao().getAll()
}

class DebtRepository(private val db: AppDatabase) {
    suspend fun getUnpaid(): List<DebtEntity> = db.debtDao().getUnpaid()
    suspend fun getByType(type: DebtType): List<DebtEntity> = db.debtDao().getByType(type)
    suspend fun getOverdue(date: Date = Date()): List<DebtEntity> = db.debtDao().getOverdue(date)
    suspend fun getTotals(): DebtTotals? = db.debtDao().getTotals()
    suspend fun insertDebt(debt: DebtEntity): Long = db.debtDao().insert(debt)
    suspend fun updateDebt(debt: DebtEntity): Int = db.debtDao().update(debt)
    suspend fun deleteDebt(debt: DebtEntity): Int = db.debtDao().delete(debt)
    suspend fun getAllDebts(): List<DebtEntity> = db.debtDao().getAll()
}

class RecurringTransactionRepository(private val db: AppDatabase) {
    suspend fun getDueTransactions(date: Date = Date()): List<RecurringTransactionEntity> =
        db.recurringTransactionDao().getDueTransactions(date)
    suspend fun getAllActive(): List<RecurringTransactionEntity> = db.recurringTransactionDao().getAllActive()
    suspend fun insert(rt: RecurringTransactionEntity): Long = db.recurringTransactionDao().insert(rt)
    suspend fun update(rt: RecurringTransactionEntity): Int = db.recurringTransactionDao().update(rt)
    suspend fun delete(rt: RecurringTransactionEntity): Int = db.recurringTransactionDao().delete(rt)
}

class SmsLogRepository(private val db: AppDatabase) {
    suspend fun insert(log: SmsLogEntity): Long = db.smsLogDao().insert(log)
    suspend fun findDuplicate(sender: String, body: String, receivedAt: Date): SmsLogEntity? =
        db.smsLogDao().findDuplicate(sender, body, receivedAt)
    suspend fun getRecent(limit: Int = 100): List<SmsLogEntity> = db.smsLogDao().getRecent(limit)
}
