package com.ashghar.accounting.util

import android.content.Context
import android.net.Uri
import android.os.Environment
import android.provider.MediaStore
import com.ashghar.accounting.data.db.*
import com.ashghar.accounting.data.repository.TransactionRepository
import java.io.OutputStream
import java.io.OutputStreamWriter
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object CsvExporter {
    data class ExportResult(
        val success: Boolean,
        val uri: Uri? = null,
        val error: String? = null,
        val rowCount: Int = 0
    )

    fun exportTransactions(
        context: Context,
        transactions: List<TransactionEntity>,
        accounts: List<AccountEntity>,
        categories: List<CategoryEntity>,
        fileName: String = "transactions_${SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault()).format(Date())}.csv"
    ): ExportResult {
        return try {
            val resolver = context.contentResolver
            val contentValues = android.content.ContentValues().apply {
                put(MediaStore.MediaColumns.DISPLAY_NAME, fileName)
                put(MediaStore.MediaColumns.MIME_TYPE, "text/csv")
                if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.Q) {
                    put(MediaStore.MediaColumns.RELATIVE_PATH, Environment.DIRECTORY_DOWNLOADS)
                }
            }

            val uri = resolver.insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, contentValues) ?: return ExportResult(false, error = "Failed to create file")
            resolver.openOutputStream(uri)?.use { outputStream ->
                writeTransactionsCsv(outputStream, transactions, accounts, categories)
            } ?: return ExportResult(false, error = "Failed to open output stream")

            ExportResult(true, uri = uri, rowCount = transactions.size)
        } catch (e: Exception) {
            ExportResult(false, error = e.message)
        }
    }

    fun exportAllData(
        context: Context,
        accounts: List<AccountEntity>,
        transactions: List<TransactionEntity>,
        categories: List<CategoryEntity>,
        budgets: List<BudgetEntity>,
        debts: List<DebtEntity>,
        fileName: String = "hesabdar_backup_${SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault()).format(Date())}.csv"
    ): ExportResult {
        return try {
            val resolver = context.contentResolver
            val contentValues = android.content.ContentValues().apply {
                put(MediaStore.MediaColumns.DISPLAY_NAME, fileName)
                put(MediaStore.MediaColumns.MIME_TYPE, "text/csv")
                if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.Q) {
                    put(MediaStore.MediaColumns.RELATIVE_PATH, Environment.DIRECTORY_DOWNLOADS)
                }
            }

            val uri = resolver.insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, contentValues) ?: return ExportResult(false, error = "Failed to create file")
            resolver.openOutputStream(uri)?.use { outputStream ->
                writeFullBackupCsv(outputStream, accounts, transactions, categories, budgets, debts)
            } ?: return ExportResult(false, error = "Failed to open output stream")

            ExportResult(true, uri = uri, rowCount = transactions.size + accounts.size + categories.size + budgets.size + debts.size)
        } catch (e: Exception) {
            ExportResult(false, error = e.message)
        }
    }

    private fun writeTransactionsCsv(
        output: OutputStream,
        transactions: List<TransactionEntity>,
        accounts: List<AccountEntity>,
        categories: List<CategoryEntity>
    ) {
        val writer = OutputStreamWriter(output, "UTF-8")
        val accountMap = accounts.associateBy { it.id }
        val categoryMap = categories.associateBy { it.id }
        val dateFormat = SimpleDateFormat("yyyy/MM/dd", Locale.getDefault())
        val timeFormat = SimpleDateFormat("HH:mm", Locale.getDefault())

        writer.write("شناسه,تاریخ,ساعت,نوع,مبلغ (تومان),حساب,دسته‌بندی,توضیحات,برچسب‌ها,شماره مرجع,تراکنش دستی,انتقال\n")

        for (tx in transactions) {
            val account = accountMap[tx.accountId]
            val category = tx.categoryId?.let { categoryMap[it] }
            val typeStr = when (tx.type) {
                TransactionType.INCOME -> "درآمد"
                TransactionType.EXPENSE -> "هزینه"
                TransactionType.TRANSFER -> "انتقال"
            }
            val row = buildCsvRow(
                tx.id,
                dateFormat.format(tx.transactionDate),
                tx.transactionTime,
                typeStr,
                tx.amount,
                account?.name ?: "نامشخص",
                category?.name ?: "بدون دسته",
                tx.description ?: "",
                tx.tags ?: "",
                tx.referenceId ?: "",
                if (tx.isManual) "بله" else "خیر",
                if (tx.isTransfer) "بله" else "خیر"
            )
            writer.write("$row\n")
        }
        writer.flush()
    }

    private fun writeFullBackupCsv(
        output: OutputStream,
        accounts: List<AccountEntity>,
        transactions: List<TransactionEntity>,
        categories: List<CategoryEntity>,
        budgets: List<BudgetEntity>,
        debts: List<DebtEntity>
    ) {
        val writer = OutputStreamWriter(output, "UTF-8")
        val dateFormat = SimpleDateFormat("yyyy/MM/dd", Locale.getDefault())

        writer.write("# حسابداری شخصی - پشتیبان کامل\n")
        writer.write("# تاریخ خروجی: ${dateFormat.format(Date())}\n\n")

        writer.write("=== حسابداری ===\n")
        writer.write("شناسه,نام,بانک,شماره کارت,صاحب حساب,نوع کارت,موجودی اولیه,موجودی فعلی,رنگ,آیکون,فعال,تاریخ ایجاد\n")
        for (a in accounts) {
            writer.write(buildCsvRow(
                a.id, a.name, a.bankName, a.cardNumber, a.ownerName,
                a.cardType.name, a.initialBalance, a.currentBalance,
                a.color, a.icon, if (a.isActive) "بله" else "خیر",
                dateFormat.format(a.createdAt)
            ) + "\n")
        }

        writer.write("\n=== دسته‌بندی‌ها ===\n")
        writer.write("شناسه,نام,آیکون,رنگ,نوع,دسته والد,سیستمی,ترتیب\n")
        for (c in categories) {
            writer.write(buildCsvRow(
                c.id, c.name, c.icon, c.color, c.type.name,
                c.parentId?.toString() ?: "", if (c.isSystem) "بله" else "خیر", c.sortOrder
            ) + "\n")
        }

        writer.write("\n=== تراکنش‌ها ===\n")
        writer.write("شناسه,حساب,دسته‌بندی,مبلغ,نوع,توضیحات,تاریخ,ساعت,شماره مرجع,هش پیامک,دستی,انتقال,جفت انتقال,برچسب‌ها,تاریخ ایجاد\n")
        for (tx in transactions) {
            writer.write(buildCsvRow(
                tx.id, tx.accountId, tx.categoryId?.toString() ?: "", tx.amount, tx.type.name,
                tx.description ?: "", dateFormat.format(tx.transactionDate), tx.transactionTime,
                tx.referenceId ?: "", tx.smsHash ?: "", if (tx.isManual) "بله" else "خیر",
                if (tx.isTransfer) "بله" else "خیر", tx.transferPairId?.toString() ?: "",
                tx.tags ?: "", dateFormat.format(tx.createdAt)
            ) + "\n")
        }

        writer.write("\n=== بودجه‌ها ===\n")
        writer.write("شناسه,دسته‌بندی,مبلغ,دوره,تاریخ شروع,تاریخ پایان,آستانه هشدار,فعال\n")
        for (b in budgets) {
            writer.write(buildCsvRow(
                b.id, b.categoryId, b.amount, b.period.name,
                dateFormat.format(b.startDate), b.endDate?.let { dateFormat.format(it) } ?: "",
                b.alertThreshold, if (b.isActive) "بله" else "خیر"
            ) + "\n")
        }

        writer.write("\n=== بدهی/طلب ===\n")
        writer.write("شناسه,نام شخص,شماره تلفن,مبلغ,نوع,توضیحات,تاریخ سررسید,پرداخت شده,تاریخ پرداخت\n")
        for (d in debts) {
            writer.write(buildCsvRow(
                d.id, d.personName, d.personPhone ?: "", d.amount, d.type.name,
                d.description ?: "", d.dueDate?.let { dateFormat.format(it) } ?: "",
                if (d.isPaid) "بله" else "خیر", d.paidDate?.let { dateFormat.format(it) } ?: ""
            ) + "\n")
        }

        writer.flush()
    }

    private fun buildCsvRow(vararg values: Any): String {
        return values.map { value ->
            val str = value.toString()
            if (str.contains(",") || str.contains("\"") || str.contains("\n")) {
                "\"${str.replace("\"", "\"\"")}\""
            } else str
        }.joinToString(",")
    }

    fun importFromCsv(context: Context, uri: Uri): ImportResult {
        return try {
            val resolver = context.contentResolver
            resolver.openInputStream(uri)?.use { inputStream ->
                val reader = java.io.BufferedReader(java.io.InputStreamReader(inputStream, "UTF-8"))
                parseCsv(reader)
            } ?: ImportResult(false, error = "Failed to open file")
        } catch (e: Exception) {
            ImportResult(false, error = e.message)
        }
    }

    private fun parseCsv(reader: java.io.BufferedReader): ImportResult {
        var line: String?
        var inTransactions = false
        var inAccounts = false
        var inCategories = false
        var inBudgets = false
        var inDebts = false

        val accounts = mutableListOf<AccountEntity>()
        val transactions = mutableListOf<TransactionEntity>()
        val categories = mutableListOf<CategoryEntity>()
        val budgets = mutableListOf<BudgetEntity>()
        val debts = mutableListOf<DebtEntity>()

        val dateFormat = SimpleDateFormat("yyyy/MM/dd", Locale.getDefault())

        while (reader.readLine().also { line = it } != null) {
            line = line!!.trim()
            if (line.isEmpty() || line.startsWith("#")) continue

            when {
                line == "=== حسابداری ===" -> { inAccounts = true; inTransactions = false; inCategories = false; inBudgets = false; inDebts = false; reader.readLine() }
                line == "=== دسته‌بندی‌ها ===" -> { inCategories = true; inAccounts = false; inTransactions = false; inBudgets = false; inDebts = false; reader.readLine() }
                line == "=== تراکنش‌ها ===" -> { inTransactions = true; inAccounts = false; inCategories = false; inBudgets = false; inDebts = false; reader.readLine() }
                line == "=== بودجه‌ها ===" -> { inBudgets = true; inAccounts = false; inCategories = false; inTransactions = false; inDebts = false; reader.readLine() }
                line == "=== بدهی/طلب ===" -> { inDebts = true; inAccounts = false; inCategories = false; inTransactions = false; inBudgets = false; reader.readLine() }
                else -> {
                    val fields = parseCsvLine(line)
                    if (inAccounts && fields.size >= 11) {
                        accounts.add(parseAccount(fields, dateFormat))
                    } else if (inCategories && fields.size >= 8) {
                        categories.add(parseCategory(fields))
                    } else if (inTransactions && fields.size >= 15) {
                        transactions.add(parseTransaction(fields, dateFormat))
                    } else if (inBudgets && fields.size >= 8) {
                        budgets.add(parseBudget(fields, dateFormat))
                    } else if (inDebts && fields.size >= 9) {
                        debts.add(parseDebt(fields, dateFormat))
                    }
                }
            }
        }

        return ImportResult(true, accounts = accounts, transactions = transactions, categories = categories, budgets = budgets, debts = debts)
    }

    private fun parseCsvLine(line: String): List<String> {
        val result = mutableListOf<String>()
        var current = StringBuilder()
        var inQuotes = false
        var i = 0
        while (i < line.length) {
            val c = line[i]
            when {
                c == '"' && inQuotes && i + 1 < line.length && line[i + 1] == '"' -> {
                    current.append('"')
                    i += 2
                }
                c == '"' -> {
                    inQuotes = !inQuotes
                    i++
                }
                c == ',' && !inQuotes -> {
                    result.add(current.toString())
                    current = StringBuilder()
                    i++
                }
                else -> {
                    current.append(c)
                    i++
                }
            }
        }
        result.add(current.toString())
        return result
    }

    private fun parseAccount(fields: List<String>, dateFormat: SimpleDateFormat): AccountEntity {
        return AccountEntity(
            id = fields[0].toLongOrNull() ?: 0,
            name = fields[1],
            bankName = fields[2],
            cardNumber = fields[3],
            ownerName = fields[4],
            cardType = CardType.valueOf(fields[5]),
            initialBalance = fields[6].toLongOrNull() ?: 0,
            currentBalance = fields[7].toLongOrNull() ?: 0,
            color = fields[8].toIntOrNull() ?: 0xFF1B5E20.toInt(),
            icon = fields[9],
            isActive = fields[10] == "بله",
            createdAt = dateFormat.parse(fields[11]) ?: Date(),
            updatedAt = Date()
        )
    }

    private fun parseCategory(fields: List<String>): CategoryEntity {
        return CategoryEntity(
            id = fields[0].toLongOrNull() ?: 0,
            name = fields[1],
            icon = fields[2],
            color = fields[3].toIntOrNull() ?: 0xFF1B5E20.toInt(),
            type = TransactionType.valueOf(fields[4]),
            parentId = fields[5].toLongOrNull(),
            isSystem = fields[6] == "بله",
            sortOrder = fields[7].toIntOrNull() ?: 0
        )
    }

    private fun parseTransaction(fields: List<String>, dateFormat: SimpleDateFormat): TransactionEntity {
        return TransactionEntity(
            id = fields[0].toLongOrNull() ?: 0,
            accountId = fields[1].toLongOrNull() ?: 0,
            categoryId = fields[2].toLongOrNull(),
            amount = fields[3].toLongOrNull() ?: 0,
            type = TransactionType.valueOf(fields[4]),
            description = fields[5].takeIf { it.isNotBlank() },
            transactionDate = dateFormat.parse(fields[6]) ?: Date(),
            transactionTime = fields[7],
            referenceId = fields[8].takeIf { it.isNotBlank() },
            smsHash = fields[9].takeIf { it.isNotBlank() },
            isManual = fields[10] == "بله",
            isTransfer = fields[11] == "بله",
            transferPairId = fields[12].toLongOrNull(),
            tags = fields[13].takeIf { it.isNotBlank() },
            createdAt = dateFormat.parse(fields[14]) ?: Date(),
            updatedAt = Date()
        )
    }

    private fun parseBudget(fields: List<String>, dateFormat: SimpleDateFormat): BudgetEntity {
        return BudgetEntity(
            id = fields[0].toLongOrNull() ?: 0,
            categoryId = fields[1].toLongOrNull() ?: 0,
            amount = fields[2].toLongOrNull() ?: 0,
            period = BudgetPeriod.valueOf(fields[3]),
            startDate = dateFormat.parse(fields[4]) ?: Date(),
            endDate = fields[5].takeIf { it.isNotBlank() }?.let { dateFormat.parse(it) },
            alertThreshold = fields[6].toIntOrNull() ?: 80,
            isActive = fields[7] == "بله",
            createdAt = Date()
        )
    }

    private fun parseDebt(fields: List<String>, dateFormat: SimpleDateFormat): DebtEntity {
        return DebtEntity(
            id = fields[0].toLongOrNull() ?: 0,
            personName = fields[1],
            personPhone = fields[2].takeIf { it.isNotBlank() },
            amount = fields[3].toLongOrNull() ?: 0,
            type = DebtType.valueOf(fields[4]),
            description = fields[5].takeIf { it.isNotBlank() },
            dueDate = fields[6].takeIf { it.isNotBlank() }?.let { dateFormat.parse(it) },
            isPaid = fields[7] == "بله",
            paidDate = fields[8].takeIf { it.isNotBlank() }?.let { dateFormat.parse(it) },
            createdAt = Date(),
            updatedAt = Date()
        )
    }

    data class ImportResult(
        val success: Boolean,
        val accounts: List<AccountEntity> = emptyList(),
        val transactions: List<TransactionEntity> = emptyList(),
        val categories: List<CategoryEntity> = emptyList(),
        val budgets: List<BudgetEntity> = emptyList(),
        val debts: List<DebtEntity> = emptyList(),
        val error: String? = null
    )
}
