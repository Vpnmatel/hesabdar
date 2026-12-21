package com.ashghar.accounting

import androidx.compose.ui.draw.clip
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.lifecycle.compose.collectAsStateWithLifecycle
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

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.ashghar.accounting.data.db.AppDatabase
import com.ashghar.accounting.data.preferences.AppPreferences
import com.ashghar.accounting.data.preferences.SecurePreferences
import com.ashghar.accounting.ui.dialogs.AddTransactionDialog
import com.ashghar.accounting.ui.screens.accounts.AccountsScreen
import com.ashghar.accounting.ui.screens.budgets.BudgetsScreen
import com.ashghar.accounting.ui.screens.categories.CategoriesScreen
import com.ashghar.accounting.ui.screens.dashboard.DashboardScreen
import com.ashghar.accounting.ui.screens.debts.DebtsScreen
import com.ashghar.accounting.ui.screens.reports.ReportsScreen
import com.ashghar.accounting.ui.screens.recurring.RecurringScreen
import com.ashghar.accounting.ui.screens.search.SearchScreen
import com.ashghar.accounting.ui.screens.settings.PinLockScreen
import com.ashghar.accounting.ui.screens.settings.PinLockMode
import com.ashghar.accounting.ui.screens.settings.SettingsScreen
import com.ashghar.accounting.ui.screens.transactions.TransactionsScreen
import com.ashghar.accounting.ui.theme.HesabdarTheme
import com.ashghar.accounting.ui.viewmodel.MainViewModel
import kotlinx.coroutines.launch
import java.io.File

class MainActivity : ComponentActivity() {
    private val viewModel: MainViewModel by viewModels {
        object : androidx.lifecycle.ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : androidx.lifecycle.ViewModel> create(modelClass: Class<T>): T {
                return MainViewModel(AppDatabase.getInstance(this@MainActivity)) as T
            }
        }
    }
    private val securePrefs: SecurePreferences by lazy { SecurePreferences.create(this) }
    private val appPrefs: AppPreferences by lazy { AppPreferences.create(this) }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // Save any startup crash to a file so the next launch can show it on screen.
        val defaultHandler = Thread.getDefaultUncaughtExceptionHandler()
        Thread.setDefaultUncaughtExceptionHandler { thread, throwable ->
            try {
                // Compact report: exception first, then a short stack, so one
                // screen of the report is enough to diagnose.
                val sb = StringBuilder()
                sb.append(throwable.javaClass.name)
                throwable.message?.let { sb.append(": ").append(it) }
                sb.append('\n')
                throwable.stackTrace.take(20).forEach { sb.append("  at ").append(it.toString()).append('\n') }
                var cause = throwable.cause
                var causeDepth = 0
                while (cause != null && causeDepth < 3) {
                    sb.append("\nCaused by: ").append(cause.javaClass.name)
                    cause.message?.let { sb.append(": ").append(it) }
                    sb.append('\n')
                    cause.stackTrace.take(10).forEach { sb.append("  at ").append(it.toString()).append('\n') }
                    cause = cause.cause
                    causeDepth++
                }
                File(filesDir, "last_crash.txt").writeText(sb.toString())
            } catch (_: Exception) {
            }
            defaultHandler?.uncaughtException(thread, throwable)
        }
        setContent {
            val crashFile = remember { File(filesDir, "last_crash.txt") }
            var crashText by remember {
                mutableStateOf<String?>(
                    try {
                        if (crashFile.exists()) crashFile.readText() else null
                    } catch (e: Exception) {
                        null
                    }
                )
            }
            if (crashText != null) {
                CrashReportScreen(
                    text = crashText!!,
                    onClear = {
                        try { crashFile.delete() } catch (_: Exception) {
                        }
                        crashText = null
                    },
                    onExit = { finishAffinity() }
                )
            } else {
                HesabdarTheme(darkTheme = appPrefs.getInt(AppPreferences.KEY_THEME, 0) == 1) {
                    Surface(
                        modifier = Modifier.fillMaxSize(),
                        color = MaterialTheme.colorScheme.background
                    ) {
                        val pinIsSet = remember {
                            securePrefs.getString(SecurePreferences.KEY_PIN_HASH, "").isNotBlank()
                        }
                        var unlocked by remember { mutableStateOf(!pinIsSet) }
                        if (unlocked) {
                            AppNavHost(
                                viewModel = viewModel,
                                securePrefs = securePrefs,
                                appPrefs = appPrefs
                            )
                        } else {
                            PinLockScreen(
                                securePrefs = securePrefs,
                                mode = PinLockMode.UNLOCK,
                                onSuccess = { unlocked = true }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun CrashReportScreen(
    text: String,
    onClear: () -> Unit,
    onExit: () -> Unit
) {
    Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp)
        ) {
            Text(
                text = "خطا در اجرای برنامه",
                fontWeight = FontWeight.Bold,
                fontSize = 18.sp,
                color = MaterialTheme.colorScheme.error
            )
            Text(
                text = "از این متن اسکرین‌شات بگیر و برای رفع مشکل بفرست:",
                fontSize = 12.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(vertical = 8.dp)
            ) {
                Text(
                    text = text,
                    fontSize = 10.sp,
                    fontFamily = androidx.compose.ui.text.font.FontFamily.Monospace
                )
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(onClick = onClear) {
                    Text(text = "پاک کردن و اجرای دوباره")
                }
                TextButton(onClick = onExit) {
                    Text(text = "بستن برنامه")
                }
            }
        }
    }
}

@Composable
fun AppNavHost(
    viewModel: MainViewModel,
    securePrefs: SecurePreferences,
    appPrefs: AppPreferences
) {
    val activityForTheme = androidx.compose.ui.platform.LocalContext.current as? android.app.Activity

    val navController = rememberNavController()
    val context = androidx.compose.ui.platform.LocalContext.current
    var showAddDialog by remember { mutableStateOf(false) }
    var editingTransaction by remember { mutableStateOf<com.ashghar.accounting.data.db.TransactionEntity?>(null) }
    var showPinChange by remember { mutableStateOf(false) }
    var pinIsSet by remember {
        mutableStateOf(securePrefs.getString(SecurePreferences.KEY_PIN_HASH, "").isNotBlank())
    }
    val restoreLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            try {
                context.contentResolver.takePersistableUriPermission(
                    uri,
                    android.content.Intent.FLAG_GRANT_READ_URI_PERMISSION
                )
            } catch (_: Exception) {
            }
            viewModel.importBackup(
                context,
                uri,
                onDone = { android.widget.Toast.makeText(context, it, android.widget.Toast.LENGTH_LONG).show() },
                onError = { android.widget.Toast.makeText(context, it, android.widget.Toast.LENGTH_LONG).show() }
            )
        }
    }

    val accounts by viewModel.accounts.collectAsStateWithLifecycle()
    val categories by viewModel.categories.collectAsStateWithLifecycle()
    val transactions by viewModel.transactions.collectAsStateWithLifecycle()
    val budgets by viewModel.budgets.collectAsStateWithLifecycle()
    val debts by viewModel.debts.collectAsStateWithLifecycle()
    val totalBalance by viewModel.totalBalance.collectAsStateWithLifecycle()
    val monthlyIncome by viewModel.monthlyIncome.collectAsStateWithLifecycle()
    val monthlyExpense by viewModel.monthlyExpense.collectAsStateWithLifecycle()
    val yearlyIncome by viewModel.yearlyIncome.collectAsStateWithLifecycle()
    val yearlyExpense by viewModel.yearlyExpense.collectAsStateWithLifecycle()
    val expenseByCategory by viewModel.expenseByCategory.collectAsStateWithLifecycle()
    val monthlyComparison by viewModel.monthlyComparison.collectAsStateWithLifecycle()
    val dailyTrend by viewModel.dailyTrend.collectAsStateWithLifecycle()
    val topExpenses by viewModel.topExpenses.collectAsStateWithLifecycle()
    val debtTotals by viewModel.debtTotals.collectAsStateWithLifecycle()
    val spentAmounts by viewModel.spentAmounts.collectAsStateWithLifecycle()
    val recurringTransactions by viewModel.recurringTransactions.collectAsStateWithLifecycle()

    Scaffold(
        bottomBar = {
            val currentRoute = navController.currentBackStackEntryAsState().value?.destination?.route ?: "dashboard"
            BottomNavBar(navController = navController, selectedRoute = currentRoute)
        }
    ) { innerPadding ->
    androidx.navigation.compose.NavHost(navController, "dashboard", modifier = Modifier.padding(innerPadding)) {
        composable("dashboard") {
            DashboardScreen(
                totalBalance = totalBalance,
                monthlyIncome = monthlyIncome,
                monthlyExpense = monthlyExpense,
                accounts = accounts,
                recentTransactions = transactions.take(10),
                expenseByCategory = expenseByCategory,
                onAccountClick = { navController.navigate("accounts") },
                onTransactionClick = { editingTransaction = it; showAddDialog = true },
                onAddTransaction = { showAddDialog = true },
                onViewAllAccounts = { navController.navigate("accounts") },
                onViewAllTransactions = { navController.navigate("transactions") }
            )
        }
        composable("transactions") {
            TransactionsScreen(
                transactions = transactions,
                accounts = accounts,
                onTransactionClick = { editingTransaction = it; showAddDialog = true },
                onAddTransaction = { showAddDialog = true },
                onFilterClick = {}
            )
        }
        composable("accounts") {
            AccountsScreen(
                accounts = accounts,
                totalBalance = totalBalance,
                onAccountClick = { navController.navigate("accounts") },
                onAddAccount = { /* TODO */ },
                onEditAccount = { /* TODO */ },
                onDeleteAccount = { viewModel.deleteAccount(it) }
            )
        }
        composable("categories") {
            CategoriesScreen(
                categories = categories,
                onCategoryClick = { /* TODO */ },
                onAddCategory = { /* TODO */ },
                onEditCategory = { viewModel.updateCategory(it) },
                onDeleteCategory = { viewModel.deleteCategory(it) }
            )
        }
        composable("search") {
            SearchScreen(
                transactions = transactions,
                accounts = accounts,
                categories = categories,
                onTransactionClick = { editingTransaction = it; showAddDialog = true }
            )
        }
        composable("reports") {
            ReportsScreen(
                monthlyIncome = monthlyIncome,
                monthlyExpense = monthlyExpense,
                yearlyIncome = yearlyIncome,
                yearlyExpense = yearlyExpense,
                expenseByCategory = expenseByCategory,
                monthlyComparison = monthlyComparison.map { com.ashghar.accounting.ui.components.MonthlyData(it.month, it.income, it.expense) },
                dailyTrend = dailyTrend.map { com.ashghar.accounting.ui.components.LineEntry(it.date, it.net) },
                topExpenses = topExpenses
            )
        }
        composable("budgets") {
            BudgetsScreen(
                budgets = budgets,
                categories = categories,
                spentAmounts = spentAmounts,
                onBudgetClick = { /* TODO */ },
                onAddBudget = { /* TODO */ },
                onEditBudget = { viewModel.updateBudget(it) },
                onDeleteBudget = { viewModel.deleteBudget(it) }
            )
        }
        composable("debts") {
            DebtsScreen(
                debts = debts,
                totals = debtTotals,
                onDebtClick = { /* TODO */ },
                onAddDebt = { /* TODO */ },
                onEditDebt = { viewModel.updateDebt(it) },
                onDeleteDebt = { viewModel.deleteDebt(it) },
                onMarkPaid = { viewModel.markDebtPaid(it) }
            )
        }
        composable("recurring") {
            RecurringScreen(
                recurring = recurringTransactions,
                accounts = accounts,
                categories = categories,
                onAddRecurring = { viewModel.addRecurring(it) },
                onDeleteRecurring = { viewModel.deleteRecurring(it) },
                onBack = { navController.popBackStack() }
            )
        }
        composable("settings") {
            SettingsScreen(
                securePrefs = securePrefs,
                appPrefs = appPrefs,
                pinIsSet = pinIsSet,
                onBackupClick = {
                    viewModel.exportFullBackup(
                        context,
                        onDone = { android.widget.Toast.makeText(context, it, android.widget.Toast.LENGTH_LONG).show() },
                        onError = { android.widget.Toast.makeText(context, it, android.widget.Toast.LENGTH_LONG).show() }
                    )
                },
                onRestoreClick = {
                    restoreLauncher.launch(arrayOf("text/csv", "text/comma-separated-values", "text/plain", "application/csv", "application/octet-stream"))
                },
                onExportClick = {
                    viewModel.exportTransactionsBackup(
                        context,
                        onDone = { android.widget.Toast.makeText(context, it, android.widget.Toast.LENGTH_LONG).show() },
                        onError = { android.widget.Toast.makeText(context, it, android.widget.Toast.LENGTH_LONG).show() }
                    )
                },
                onChangePinClick = { showPinChange = true },
                onToggleBiometric = { enabled ->
                    securePrefs.putBoolean(SecurePreferences.KEY_BIOMETRIC_ENABLED, enabled)
                },
                onThemeChange = { theme ->
                    appPrefs.putInt(AppPreferences.KEY_THEME, theme)
                    activityForTheme?.recreate()
                },
                onRecurringClick = { navController.navigate("recurring") },
                onLogout = { /* no account system yet; kept as placeholder */ }
            )
        }
        }
    }

    if (showAddDialog) {
        androidx.compose.ui.window.Dialog(
            onDismissRequest = { showAddDialog = false; editingTransaction = null },
            properties = androidx.compose.ui.window.DialogProperties(usePlatformDefaultWidth = false)
        ) {
            AddTransactionDialog(
            accounts = accounts,
            categories = categories,
            initialTransaction = editingTransaction,
            onDismiss = { showAddDialog = false; editingTransaction = null },
            onSave = { tx ->
                if (editingTransaction != null) {
                    viewModel.updateTransaction(tx.copy(id = editingTransaction!!.id))
                } else {
                    viewModel.addTransaction(tx)
                }
                showAddDialog = false
                editingTransaction = null
            }
        )
        }
    }

    if (showPinChange) {
        androidx.compose.ui.window.Dialog(
            onDismissRequest = { showPinChange = false },
            properties = androidx.compose.ui.window.DialogProperties(usePlatformDefaultWidth = false)
        ) {
            PinLockScreen(
                securePrefs = securePrefs,
                mode = PinLockMode.SET_OR_CHANGE,
                onSuccess = {
                    pinIsSet = true
                    android.widget.Toast.makeText(context, "PIN ذخیره شد", android.widget.Toast.LENGTH_SHORT).show()
                    showPinChange = false
                },
                onDismiss = { showPinChange = false }
            )
        }
    }
}

@Composable
fun BottomNavBar(
    navController: NavController,
    selectedRoute: String
) {
    val items = listOf(
        BottomNavItem("dashboard", "داشبورد", androidx.compose.material.icons.Icons.Default.Dashboard),
        BottomNavItem("transactions", "تراکنش‌ها", androidx.compose.material.icons.Icons.Default.ReceiptLong),
        BottomNavItem("accounts", "حساب‌ها", androidx.compose.material.icons.Icons.Default.AccountBalanceWallet),
        BottomNavItem("reports", "گزارش‌ها", androidx.compose.material.icons.Icons.Default.BarChart),
        BottomNavItem("settings", "تنظیمات", androidx.compose.material.icons.Icons.Default.Settings)
    )

    NavigationBar(
        modifier = Modifier.fillMaxWidth(),
        containerColor = MaterialTheme.colorScheme.surface
    ) {
        items.forEach { item ->
            val selected = selectedRoute == item.route
            NavigationBarItem(
                icon = { Icon(imageVector = item.icon, contentDescription = item.label, tint = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant) },
                label = { Text(text = item.label, fontSize = 10.sp) },
                selected = selected,
                onClick = { navController.navigate(item.route) { popUpTo(navController.graph.findStartDestination().id) { inclusive = true }; launchSingleTop = true } },
                colors = androidx.compose.material3.NavigationBarItemDefaults.colors(
                    selectedIconColor = MaterialTheme.colorScheme.primary,
                    unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                    selectedTextColor = MaterialTheme.colorScheme.primary,
                    unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant,
                    indicatorColor = MaterialTheme.colorScheme.primaryContainer
                )
            )
        }
    }
}

data class BottomNavItem(
    val route: String,
    val label: String,
    val icon: ImageVector
)
