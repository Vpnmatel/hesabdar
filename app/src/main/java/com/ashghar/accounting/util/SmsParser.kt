package com.ashghar.accounting.util

import com.ashghar.accounting.data.db.TransactionEntity
import com.ashghar.accounting.data.db.TransactionType
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.regex.Pattern

object SmsParser {
    private val banks = mapOf(
        "ملي" to BankPattern(
            name = "بانک ملی",
            patterns = listOf(
                Pattern.compile("(?i)mellat|ملی|melli"),
                Pattern.compile("(?i)به حساب.*?(\\d{4})\\s*(\\d+,?\\d*)\\s*ریال"),
                Pattern.compile("(?i)موجودی.*?(\\d+,?\\d*)\\s*ریال")
            ),
            senderPatterns = listOf("500022", "500020", "2000", "3000")
        ),
        "ملت" to BankPattern(
            name = "بانک ملت",
            patterns = listOf(
                Pattern.compile("(?i)مبلغ\\s*(\\d+,?\\d*)\\s*ریال.*?به\\s*حساب.*?(\\d{4})"),
                Pattern.compile("(?i)واریز.*?(\\d+,?\\d*)\\s*ریال"),
                Pattern.compile("(?i)برداشت.*?(\\d+,?\\d*)\\s*ریال")
            ),
            senderPatterns = listOf("500014", "500015", "2000")
        ),
        "تجارت" to BankPattern(
            name = "بانک تجارت",
            patterns = listOf(
                Pattern.compile("(?i)مبلغ\\s*(\\d+,?\\d*)\\s*ریال.*?کارت\\s*(\\d{4})"),
                Pattern.compile("(?i)تراکنش.*?(\\d+,?\\d*)\\s*ریال")
            ),
            senderPatterns = listOf("500010", "500011")
        ),
        "ملی" to BankPattern(
            name = "بانک ملی",
            patterns = listOf(
                Pattern.compile("(?i)مبلغ\\s*(\\d+,?\\d*)\\s*ریال.*?به\\s*شماره\\s*کارت\\s*(\\d{4})"),
                Pattern.compile("(?i)واریز.*?(\\d+,?\\d*)\\s*ریال"),
                Pattern.compile("(?i)برداشت.*?(\\d+,?\\d*)\\s*ریال")
            ),
            senderPatterns = listOf("500022", "500020")
        ),
        "صادرات" to BankPattern(
            name = "بانک صادرات",
            patterns = listOf(
                Pattern.compile("(?i)مبلغ\\s*(\\d+,?\\d*)\\s*ریال.*?کارت\\s*(\\d{4})"),
                Pattern.compile("(?i)واریز.*?(\\d+,?\\d*)\\s*ریال")
            ),
            senderPatterns = listOf("500018", "500019")
        ),
        "سپه" to BankPattern(
            name = "بانک سپه",
            patterns = listOf(
                Pattern.compile("(?i)مبلغ\\s*(\\d+,?\\d*)\\s*ریال.*?به\\s*حساب.*?(\\d{4})"),
                Pattern.compile("(?i)واریز.*?(\\d+,?\\d*)\\s*ریال")
            ),
            senderPatterns = listOf("500021", "500023")
        ),
        "پارسیان" to BankPattern(
            name = "بانک پارسیان",
            patterns = listOf(
                Pattern.compile("(?i)مبلغ\\s*(\\d+,?\\d*)\\s*ریال.*?کارت\\s*(\\d{4})"),
                Pattern.compile("(?i)تراکنش.*?(\\d+,?\\d*)\\s*ریال")
            ),
            senderPatterns = listOf("500012", "500013")
        ),
        "سامان" to BankPattern(
            name = "بانک سامان",
            patterns = listOf(
                Pattern.compile("(?i)مبلغ\\s*(\\d+,?\\d*)\\s*ریال.*?به\\s*شماره\\s*کارت\\s*(\\d{4})"),
                Pattern.compile("(?i)واریز.*?(\\d+,?\\d*)\\s*ریال")
            ),
            senderPatterns = listOf("500016", "500017")
        ),
        "اقتصاد" to BankPattern(
            name = "بانک اقتصاد نوین",
            patterns = listOf(
                Pattern.compile("(?i)مبلغ\\s*(\\d+,?\\d*)\\s*ریال.*?کارت\\s*(\\d{4})")
            ),
            senderPatterns = listOf("500024")
        ),
        "کارآفرین" to BankPattern(
            name = "بانک کارآفرین",
            patterns = listOf(
                Pattern.compile("(?i)مبلغ\\s*(\\d+,?\\d*)\\s*ریال.*?کارت\\s*(\\d{4})")
            ),
            senderPatterns = listOf("500025")
        ),
        "شهر" to BankPattern(
            name = "بانک شهر",
            patterns = listOf(
                Pattern.compile("(?i)مبلغ\\s*(\\d+,?\\d*)\\s*ریال.*?کارت\\s*(\\d{4})")
            ),
            senderPatterns = listOf("500026")
        ),
        "مسکن" to BankPattern(
            name = "بانک مسکن",
            patterns = listOf(
                Pattern.compile("(?i)مبلغ\\s*(\\d+,?\\d*)\\s*ریال.*?کارت\\s*(\\d{4})")
            ),
            senderPatterns = listOf("500027")
        ),
        "رفاه" to BankPattern(
            name = "بانک رفاه",
            patterns = listOf(
                Pattern.compile("(?i)مبلغ\\s*(\\d+,?\\d*)\\s*ریال.*?کارت\\s*(\\d{4})")
            ),
            senderPatterns = listOf("500028")
        ),
        "ایران زمین" to BankPattern(
            name = "بانک ایران زمین",
            patterns = listOf(
                Pattern.compile("(?i)مبلغ\\s*(\\d+,?\\d*)\\s*ریال.*?کارت\\s*(\\d{4})")
            ),
            senderPatterns = listOf("500029")
        ),
        "قرض‌الحسنه" to BankPattern(
            name = "بانک قرض‌الحسنه",
            patterns = listOf(
                Pattern.compile("(?i)مبلغ\\s*(\\d+,?\\d*)\\s*ریال.*?کارت\\s*(\\d{4})")
            ),
            senderPatterns = listOf("500030")
        ),
        "آینده" to BankPattern(
            name = "بانک آینده",
            patterns = listOf(
                Pattern.compile("(?i)مبلغ\\s*(\\d+,?\\d*)\\s*ریال.*?کارت\\s*(\\d{4})")
            ),
            senderPatterns = listOf("500031")
        ),
        "دی" to BankPattern(
            name = "بانک دی",
            patterns = listOf(
                Pattern.compile("(?i)مبلغ\\s*(\\d+,?\\d*)\\s*ریال.*?کارت\\s*(\\d{4})")
            ),
            senderPatterns = listOf("500032")
        )
    )

    data class ParsedSms(
        val amount: Long,
        val type: TransactionType,
        val date: Date,
        val time: String,
        val cardLast4: String?,
        val bankName: String,
        val description: String,
        val rawHash: String,
        val confidence: Double
    )

    data class BankPattern(
        val name: String,
        val patterns: List<Pattern>,
        val senderPatterns: List<String>
    )

    fun parse(sender: String, body: String, receivedAt: Date): ParsedSms? {
        val normalizedBody = normalizePersianDigits(body)
        val normalizedSender = sender.replace("-", "").replace(" ", "")

        var bestMatch: ParsedSms? = null
        var bestConfidence = 0.0

        for ((key, bank) in banks) {
            val senderMatch = bank.senderPatterns.any { normalizedSender.contains(it) }
            if (!senderMatch) continue

            for (pattern in bank.patterns) {
                val matcher = pattern.matcher(normalizedBody)
                if (matcher.find()) {
                    val amount = extractAmount(matcher)
                    val cardLast4 = extractCardLast4(matcher, normalizedBody)
                    val type = determineType(normalizedBody)
                    val dateTime = extractDateTime(normalizedBody, receivedAt)
                    val confidence = calculateConfidence(senderMatch, amount != null, cardLast4 != null)

                    if (amount != null && confidence > bestConfidence) {
                        bestConfidence = confidence
                        bestMatch = ParsedSms(
                            amount = amount,
                            type = type,
                            date = dateTime.first,
                            time = dateTime.second,
                            cardLast4 = cardLast4,
                            bankName = bank.name,
                            description = generateDescription(normalizedBody, type),
                            rawHash = hashSms(sender, body, receivedAt),
                            confidence = confidence
                        )
                    }
                }
            }
        }

        return if (bestConfidence > 0.5) bestMatch else parseGeneric(sender, body, receivedAt)
    }

    private fun parseGeneric(sender: String, body: String, receivedAt: Date): ParsedSms? {
        val normalizedBody = normalizePersianDigits(body)
        val amount = extractAmountGeneric(normalizedBody)
        val cardLast4 = extractCardLast4Generic(normalizedBody)
        val type = determineType(normalizedBody)
        val dateTime = extractDateTime(normalizedBody, receivedAt)

        return if (amount != null) {
            ParsedSms(
                amount = amount,
                type = type,
                date = dateTime.first,
                time = dateTime.second,
                cardLast4 = cardLast4,
                bankName = "نامشخص",
                description = generateDescription(normalizedBody, type),
                rawHash = hashSms(sender, body, receivedAt),
                confidence = 0.6
            )
        } else null
    }

    private fun normalizePersianDigits(text: String): String {
        return text
            .replace('۰', '0').replace('۱', '1').replace('۲', '2').replace('۳', '3').replace('۴', '4')
            .replace('۵', '5').replace('۶', '6').replace('۷', '7').replace('۸', '8').replace('۹', '9')
            .replace('،', ',').replace('۔', '.')
    }

    private fun extractAmount(matcher: java.util.regex.Matcher): Long? {
        for (i in 1..matcher.groupCount()) {
            val group = matcher.group(i)
            if (group != null) {
                val cleaned = group.replace(",", "").trim()
                val amount = cleaned.toLongOrNull()
                if (amount != null && amount > 0) return amount * 10 // ریال به تومان
            }
        }
        return null
    }

    private fun extractAmountGeneric(text: String): Long? {
        val patterns = listOf(
            Pattern.compile("(\\d{1,3}(?:,\\d{3})*(?:\\.\\d+)?)\\s*ریال"),
            Pattern.compile("(\\d{1,3}(?:,\\d{3})*(?:\\.\\d+)?)\\s*تومان"),
            Pattern.compile("مبلغ\\s*(\\d{1,3}(?:,\\d{3})*)"),
            Pattern.compile("(\\d+,?\\d*)\\s*ریال")
        )
        for (p in patterns) {
            val m = p.matcher(text)
            if (m.find()) {
                val cleaned = m.group(1)?.replace(",", "")?.trim()
                val amount = cleaned?.toLongOrNull()
                if (amount != null && amount > 0) {
                    return if (text.contains("ریال")) amount * 10 else amount
                }
            }
        }
        return null
    }

    private fun extractCardLast4(matcher: java.util.regex.Matcher, text: String): String? {
        for (i in 1..matcher.groupCount()) {
            val group = matcher.group(i)
            if (group != null && group.length == 4 && group.all { it.isDigit() }) {
                return group
            }
        }
        val cardPattern = Pattern.compile("کارت\\s*(\\d{4})|شمارۀ\\s*کارت\\s*(\\d{4})|به\\s*(\\d{4})")
        val m = cardPattern.matcher(text)
        if (m.find()) {
            for (i in 1..m.groupCount()) {
                val g = m.group(i)
                if (g != null && g.length == 4) return g
            }
        }
        return null
    }

    private fun extractCardLast4Generic(text: String): String? {
        val cardPattern = Pattern.compile("کارت\\s*(\\d{4})|شمارۀ\\s*کارت\\s*(\\d{4})|به\\s*(\\d{4})|(\\d{4})\\s*ریال")
        val m = cardPattern.matcher(text)
        if (m.find()) {
            for (i in 1..m.groupCount()) {
                val g = m.group(i)
                if (g != null && g.length == 4) return g
            }
        }
        return null
    }

    private fun determineType(text: String): TransactionType {
        val incomeKeywords = listOf("واریز", "برداشت وجه", "پرداخت", "تسویه", "عودت", "بازگشت", "کمک", "حقوق", "ماشات", "پاداش")
        val expenseKeywords = listOf("برداشت", "خرید", "پرداخت", "تراکنش", "کارت‌به‌کارت", "پوز", "POS", "شاپرک")

        val lowerText = text.lowercase()
        val hasIncome = incomeKeywords.any { lowerText.contains(it) }
        val hasExpense = expenseKeywords.any { lowerText.contains(it) }

        return when {
            hasIncome && !hasExpense -> TransactionType.INCOME
            hasExpense && !hasIncome -> TransactionType.EXPENSE
            lowerText.contains("واریز") || lowerText.contains("دریافت") -> TransactionType.INCOME
            lowerText.contains("برداشت") || lowerText.contains("خرید") || lowerText.contains("پرداخت") -> TransactionType.EXPENSE
            else -> TransactionType.EXPENSE
        }
    }

    private fun extractDateTime(text: String, fallback: Date): Pair<Date, String> {
        val datePatterns = listOf(
            Pattern.compile("(\\d{4})/(\\d{2})/(\\d{2})"),
            Pattern.compile("(\\d{2})/(\\d{2})/(\\d{4})"),
            Pattern.compile("(\\d{2})-(\\d{2})-(\\d{4})")
        )
        val timePattern = Pattern.compile("(\\d{2}):(\\d{2})")

        var date = fallback
        var time = SimpleDateFormat("HH:mm", Locale.getDefault()).format(fallback)

        for (p in datePatterns) {
            val m = p.matcher(text)
            if (m.find()) {
                try {
                    val year = if (m.group(1)?.length == 4) m.group(1)?.toInt() else m.group(3)?.toInt()
                    val month = m.group(2)?.toInt()
                    val day = if (m.group(1)?.length == 4) m.group(3)?.toInt() else m.group(1)?.toInt()
                    if (year != null && month != null && day != null) {
                        val j = com.ashghar.accounting.util.JalaliCalendar.JalaliDate(year, month, day)
                        date = com.ashghar.accounting.util.JalaliCalendar.jalaliToGregorian(j)
                    }
                } catch (e: Exception) {}
            }
        }

        val tm = timePattern.matcher(text)
        if (tm.find()) {
            time = "${tm.group(1)}:${tm.group(2)}"
        }

        return Pair(date, time)
    }

    private fun calculateConfidence(senderMatch: Boolean, hasAmount: Boolean, hasCard: Boolean): Double {
        var conf = 0.0
        if (senderMatch) conf += 0.4
        if (hasAmount) conf += 0.4
        if (hasCard) conf += 0.2
        return conf
    }

    private fun generateDescription(text: String, type: TransactionType): String {
        val keywords = when (type) {
            TransactionType.INCOME -> listOf("واریز", "دریافت", "حقوق", "ماشات", "پاداش", "بازگشت", "عودت")
            TransactionType.EXPENSE -> listOf("خرید", "برداشت", "پرداخت", "تراکنش", "کارت‌به‌کارت", "POS", "شاپرک")
            TransactionType.TRANSFER -> listOf("انتقال", "کارت‌به‌کارت", "پایا", "ساتنا")
        }
        for (kw in keywords) {
            if (text.contains(kw)) return kw
        }
        return if (type == TransactionType.INCOME) "واریز" else "خرید"
    }

    private fun hashSms(sender: String, body: String, receivedAt: Date): String {
        val input = "$sender|$body|${receivedAt.time}"
        return input.hashCode().toString()
    }

    fun generateSmsHash(sender: String, body: String, receivedAt: Date): String {
        return hashSms(sender, body, receivedAt)
    }
}
