package com.ashghar.accounting.ui.viewmodel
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

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ashghar.accounting.data.db.AppDatabase
import com.ashghar.accounting.data.db.*
import com.ashghar.accounting.data.repository.*
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.util.Date
import android.content.Context
import android.net.Uri
import com.ashghar.accounting.util.CsvExporter

class MainViewModel(private val database: AppDatabase) : ViewModel() {
    private val accountRepository = AccountRepository(database)
    private val categoryRepository = CategoryRepository(database)
    private val transactionRepository = TransactionRepository(database)
    private val budgetRepository = BudgetRepository(database)
    private val debtRepository = DebtRepository(database)
    private val recurringRepository = RecurringTransactionRepository(database)

    private val _accounts = MutableStateFlow<List<AccountEntity>>(emptyList())
    val accounts = _accounts.asStateFlow()

    private val _categories = MutableStateFlow<List<CategoryEntity>>(emptyList())
    val categories = _categories.asStateFlow()

    private val _transactions = MutableStateFlow<List<TransactionEntity>>(emptyList())
    val transactions = _transactions.asStateFlow()

    private val _budgets = MutableStateFlow<List<BudgetEntity>>(emptyList())
    val budgets = _budgets.asStateFlow()

    private val _debts = MutableStateFlow<List<DebtEntity>>(emptyList())
    val debts = _debts.asStateFlow()

    private val _totalBalance = MutableStateFlow<Long>(0)
    val totalBalance = _totalBalance.asStateFlow()

    private val _monthlyIncome = MutableStateFlow<Long>(0)
    val monthlyIncome = _monthlyIncome.asStateFlow()

    private val _monthlyExpense = MutableStateFlow<Long>(0)
    val monthlyExpense = _monthlyExpense.asStateFlow()

    private val _yearlyIncome = MutableStateFlow<Long>(0)
    val yearlyIncome = _yearlyIncome.asStateFlow()

    private val _yearlyExpense = MutableStateFlow<Long>(0)
    val yearlyExpense = _yearlyExpense.asStateFlow()

    private val _expenseByCategory = MutableStateFlow<List<Pair<String, Long>>>(emptyList())
    val expenseByCategory = _expenseByCategory.asStateFlow()

    private val _monthlyComparison = MutableStateFlow<List<MonthlyData>>(emptyList())
    val monthlyComparison = _monthlyComparison.asStateFlow()

    private val _dailyTrend = MutableStateFlow<List<DailyTrend>>(emptyList())
    val dailyTrend = _dailyTrend.asStateFlow()

    private val _topExpenses = MutableStateFlow<List<Pair<String, Long>>>(emptyList())
    val topExpenses = _topExpenses.asStateFlow()

    private val _debtTotals = MutableStateFlow<Pair<Long, Long>>(0 to 0)
    val debtTotals = _debtTotals.asStateFlow()

    private val _spentAmounts = MutableStateFlow<Map<Long, Long>>(emptyMap())
    val spentAmounts = _spentAmounts.asStateFlow()

    init {
        loadAllData()
        processDueRecurringTransactions()
    }

    fun loadAllData() {
        viewModelScope.launch {
            loadAccounts()
            loadCategories()
            loadTransactions()
            loadBudgets()
            loadDebts()
            loadDashboardStats()
            loadReportsData()
        }
    }

    private fun loadAccounts() {
        viewModelScope.launch {
            val accounts = accountRepository.getAllAccounts()
            _accounts.value = accounts
            _totalBalance.value = accountRepository.getTotalBalance()
        }
    }

    private fun loadCategories() {
        viewModelScope.launch {
            _categories.value = categoryRepository.getAllCategories()
        }
    }

    private fun loadTransactions() {
        viewModelScope.launch {
            val endDate = Date()
            val startDate = com.ashghar.accounting.util.JalaliCalendar.addMonths(endDate, -12)
            _transactions.value = transactionRepository.getByDateRange(startDate, endDate)
        }
    }

    private fun loadBudgets() {
        viewModelScope.launch {
            _budgets.value = budgetRepository.getActiveBudgets()
        }
    }

    private fun loadDebts() {
        viewModelScope.launch {
            _debts.value = debtRepository.getUnpaid()
            _debtTotals.value = debtRepository.getTotals()?.let { Pair(it.lend ?: 0L, it.borrow ?: 0L) } ?: Pair(0L, 0L)
        }
    }

    private fun loadDashboardStats() {
        viewModelScope.launch {
            val now = Date()
            val startOfMonth = com.ashghar.accounting.util.JalaliCalendar.startOfMonth(now)
            val endOfMonth = com.ashghar.accounting.util.JalaliCalendar.endOfMonth(now)
            val startOfYear = com.ashghar.accounting.util.JalaliCalendar.startOfMonth(
                com.ashghar.accounting.util.JalaliCalendar.addMonths(now, -11)
            )

            val monthlySum = transactionRepository.getTotalSumByDateRange(startOfMonth, endOfMonth)
            val yearlySum = transactionRepository.getTotalSumByDateRange(startOfYear, endOfMonth)

            _monthlyIncome.value = monthlySum?.income ?: 0
            _monthlyExpense.value = monthlySum?.expense ?: 0
            _yearlyIncome.value = yearlySum?.income ?: 0
            _yearlyExpense.value = yearlySum?.expense ?: 0
        }
    }

    private fun loadReportsData() {
        viewModelScope.launch {
            val now = Date()
            val startOfYear = com.ashghar.accounting.util.JalaliCalendar.startOfMonth(
                com.ashghar.accounting.util.JalaliCalendar.addMonths(now, -11)
            )
            val endOfYear = com.ashghar.accounting.util.JalaliCalendar.endOfMonth(now)

            val expenseCats = transactionRepository.getExpenseByCategory(startOfYear, endOfYear)
            val categoryMap = _categories.value.associateBy({ it.id }, { it.name })
            _expenseByCategory.value = expenseCats.map { (catId, total) ->
                Pair(categoryMap[catId] ?: "نامشخص", total)
            }.sortedByDescending { it.second }.take(10)

            val monthly = transactionRepository.getMonthlyComparison(startOfYear, endOfYear)
            _monthlyComparison.value = monthly.map { m ->
                val parts = m.month.split("-")
                val year = parts[0].toInt()
                val month = parts[1].toInt()
                val jalali = com.ashghar.accounting.util.JalaliCalendar.gregorianToJalali(
                    com.ashghar.accounting.util.JalaliCalendar.jalaliToGregorian(
                        com.ashghar.accounting.util.JalaliCalendar.JalaliDate(year, month, 1)
                    )
                )
                MonthlyData(
                    month = "${com.ashghar.accounting.util.JalaliCalendar.getMonthName(jalali.month)} ${jalali.year}",
                    income = m.income?.toFloat() ?: 0f,
                    expense = m.expense?.toFloat() ?: 0f
                )
            }

            val daily = transactionRepository.getByDateRange(
                com.ashghar.accounting.util.JalaliCalendar.addDays(now, -30),
                now
            ).groupBy { com.ashghar.accounting.util.JalaliCalendar.format(it.transactionDate, "yyyy/MM/dd") }
                .map { (date, txs) ->
                    val income = txs.filter { it.type == TransactionType.INCOME }.sumOf { it.amount }
                    val expense = txs.filter { it.type == TransactionType.EXPENSE }.sumOf { it.amount }
                    DailyTrend(date = date, net = (income - expense).toFloat())
                }.sortedBy { it.date }
            _dailyTrend.value = daily

            val topExp = _categories.value.filter { it.type == TransactionType.EXPENSE }.map { cat ->
                val total = transactionRepository.getByCategory(cat.id).sumOf { it.amount }
                cat.name to total
            }.filter { it.second > 0 }.sortedByDescending { it.second }.take(10)
            _topExpenses.value = topExp

            val spent = mutableMapOf<Long, Long>()
            _budgets.value.forEach { budget ->
                val catTxs = transactionRepository.getByCategory(budget.categoryId)
                val now = Date()
                val startOfMonth = com.ashghar.accounting.util.JalaliCalendar.startOfMonth(now)
                val endOfMonth = com.ashghar.accounting.util.JalaliCalendar.endOfMonth(now)
                val monthTxs = catTxs.filter { it.transactionDate >= startOfMonth && it.transactionDate <= endOfMonth }
                spent[budget.categoryId] = monthTxs.sumOf { it.amount }
            }
            _spentAmounts.value = spent
        }
    }

    fun addTransaction(transaction: TransactionEntity) {
        viewModelScope.launch {
            transactionRepository.insertTransaction(transaction)
            if (!transaction.isTransfer) {
                accountRepository.adjustBalance(transaction.accountId, if (transaction.type == TransactionType.INCOME) transaction.amount else -transaction.amount)
            }
            loadAllData()
        }
    }

    fun updateTransaction(transaction: TransactionEntity) {
        viewModelScope.launch {
            transactionRepository.updateTransaction(transaction)
            loadAllData()
        }
    }

    fun deleteTransaction(id: Long) {
        viewModelScope.launch {
            transactionRepository.deleteTransaction(id)
            loadAllData()
        }
    }

    fun addAccount(account: AccountEntity) {
        viewModelScope.launch {
            accountRepository.insertAccount(account)
            loadAccounts()
        }
    }

    fun updateAccount(account: AccountEntity) {
        viewModelScope.launch {
            accountRepository.updateAccount(account)
            loadAccounts()
        }
    }

    fun deleteAccount(account: AccountEntity) {
        viewModelScope.launch {
            accountRepository.deleteAccount(account)
            loadAccounts()
        }
    }

    fun addCategory(category: CategoryEntity) {
        viewModelScope.launch {
            categoryRepository.insertCategory(category)
            loadCategories()
        }
    }

    fun updateCategory(category: CategoryEntity) {
        viewModelScope.launch {
            categoryRepository.updateCategory(category)
            loadCategories()
        }
    }

    fun deleteCategory(category: CategoryEntity) {
        viewModelScope.launch {
            categoryRepository.deleteCategory(category)
            loadCategories()
        }
    }

    fun addBudget(budget: BudgetEntity) {
        viewModelScope.launch {
            budgetRepository.insertBudget(budget)
            loadBudgets()
            loadReportsData()
        }
    }

    fun updateBudget(budget: BudgetEntity) {
        viewModelScope.launch {
            budgetRepository.updateBudget(budget)
            loadBudgets()
            loadReportsData()
        }
    }

    fun deleteBudget(budget: BudgetEntity) {
        viewModelScope.launch {
            budgetRepository.deleteBudget(budget)
            loadBudgets()
            loadReportsData()
        }
    }

    fun addDebt(debt: DebtEntity) {
        viewModelScope.launch {
            debtRepository.insertDebt(debt)
            loadDebts()
        }
    }

    fun updateDebt(debt: DebtEntity) {
        viewModelScope.launch {
            debtRepository.updateDebt(debt)
            loadDebts()
        }
    }

    fun deleteDebt(debt: DebtEntity) {
        viewModelScope.launch {
            debtRepository.deleteDebt(debt)
            loadDebts()
        }
    }

    fun markDebtPaid(debt: DebtEntity) {
        viewModelScope.launch {
            val updated = debt.copy(isPaid = true, paidDate = Date())
            debtRepository.updateDebt(updated)
            loadDebts()
        }
    }

    // ---------------- Backup / restore (CSV) ----------------

    fun exportFullBackup(context: Context, onDone: (String) -> Unit, onError: (String) -> Unit) {
        viewModelScope.launch {
            try {
                val result = CsvExporter.exportAllData(
                    context,
                    accountRepository.getAllAccountsAdmin(),
                    transactionRepository.getAllTransactions(),
                    categoryRepository.getAllCategories(),
                    budgetRepository.getAllBudgets(),
                    debtRepository.getAllDebts()
                )
                if (result.success) onDone("پشتیبان کامل ذخیره شد (${result.rowCount} مورد)") else onError(result.error ?: "خطا در ساخت فایل پشتیبان")
            } catch (e: Exception) {
                onError("خطا در پشتیبان‌گیری: ${e.message}")
            }
        }
    }

    fun exportTransactionsBackup(context: Context, onDone: (String) -> Unit, onError: (String) -> Unit) {
        viewModelScope.launch {
            try {
                val result = CsvExporter.exportTransactions(
                    context,
                    transactionRepository.getAllTransactions(),
                    accountRepository.getAllAccountsAdmin(),
                    categoryRepository.getAllCategories()
                )
                if (result.success) onDone("خروجی تراکنش‌ها ذخیره شد (${result.rowCount} مورد)") else onError(result.error ?: "خطا در ساخت فایل خروجی")
            } catch (e: Exception) {
                onError("خطا در خروجی گرفتن: ${e.message}")
            }
        }
    }

    fun importBackup(context: Context, uri: Uri, onDone: (String) -> Unit, onError: (String) -> Unit) {
        viewModelScope.launch {
            try {
                val result = CsvExporter.importFromCsv(context, uri)
                if (!result.success) {
                    onError(result.error ?: "خطا در خواندن فایل پشتیبان")
                    return@launch
                }
                result.categories.forEach { categoryRepository.insertCategory(it) }
                result.accounts.forEach { accountRepository.insertAccount(it) }
                result.transactions.forEach { transactionRepository.insertTransaction(it) }
                result.budgets.forEach { budgetRepository.insertBudget(it) }
                result.debts.forEach { debtRepository.insertDebt(it) }
                loadAllData()
                onDone("بازیابی انجام شد: ${result.accounts.size} حساب، ${result.transactions.size} تراکنش")
            } catch (e: Exception) {
                onError("خطا در بازیابی: ${e.message}")
            }
        }
    }

    // ---------------- Recurring transactions ----------------

    private val _recurringTransactions = MutableStateFlow<List<RecurringTransactionEntity>>(emptyList())
    val recurringTransactions = _recurringTransactions.asStateFlow()

    private fun loadRecurring() {
        viewModelScope.launch {
            _recurringTransactions.value = recurringRepository.getAllActive()
        }
    }

    fun addRecurring(rt: RecurringTransactionEntity) {
        viewModelScope.launch {
            recurringRepository.insert(rt)
            loadRecurring()
        }
    }

    fun deleteRecurring(rt: RecurringTransactionEntity) {
        viewModelScope.launch {
            recurringRepository.delete(rt)
            loadRecurring()
        }
    }

    /** Registers due recurring transactions, advances nextRunDate and
     *  updates the account balance. Runs at ViewModel creation. */
    fun processDueRecurringTransactions() {
        viewModelScope.launch {
            val due = recurringRepository.getDueTransactions(Date())
            if (due.isEmpty()) return@launch
            for (rt in due) {
                val tx = TransactionEntity(
                    accountId = rt.accountId,
                    categoryId = rt.categoryId,
                    amount = rt.amount,
                    type = rt.type,
                    description = rt.description?.let { "$it (دوره‌ای)" } ?: "تراکنش دوره‌ای",
                    transactionDate = rt.nextRunDate,
                    transactionTime = "09:00",
                    referenceId = null,
                    smsHash = null,
                    isManual = false,
                    tags = "دوره‌ای"
                )
                transactionRepository.insertTransaction(tx)
                when (rt.type) {
                    TransactionType.INCOME -> accountRepository.adjustBalance(rt.accountId, rt.amount)
                    TransactionType.EXPENSE -> accountRepository.adjustBalance(rt.accountId, -rt.amount)
                    TransactionType.TRANSFER -> Unit
                }
                val next = when (rt.frequency) {
                    RecurrenceFrequency.DAILY -> com.ashghar.accounting.util.JalaliCalendar.addDays(rt.nextRunDate, 1)
                    RecurrenceFrequency.WEEKLY -> com.ashghar.accounting.util.JalaliCalendar.addDays(rt.nextRunDate, 7)
                    RecurrenceFrequency.MONTHLY -> com.ashghar.accounting.util.JalaliCalendar.addMonths(rt.nextRunDate, 1)
                    RecurrenceFrequency.YEARLY -> com.ashghar.accounting.util.JalaliCalendar.addMonths(rt.nextRunDate, 12)
                }
                recurringRepository.update(rt.copy(nextRunDate = next))
            }
            loadAllData()
        }
    }

    data class MonthlyData(
        val month: String,
        val income: Float,
        val expense: Float
    )

    data class DailyTrend(
        val date: String,
        val net: Float
    )
}
