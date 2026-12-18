package com.ashghar.accounting.util

import android.text.SpannableStringBuilder
import android.text.style.ForegroundColorSpan
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.unit.sp
import java.text.DecimalFormat
import java.text.DecimalFormatSymbols
import java.util.Locale

object CurrencyFormat {
    private val formatter = DecimalFormat("#,###", DecimalFormatSymbols(Locale.US)).apply {
        isGroupingUsed = true
        groupingSize = 3
    }

    fun format(amount: Long): String {
        return "${formatter.format(amount)} تومان"
    }

    fun formatCompact(amount: Long): String {
        return when {
            amount >= 1_000_000_000 -> "${formatter.format(amount / 1_000_000_000)} میلیارد تومان"
            amount >= 1_000_000 -> "${formatter.format(amount / 1_000_000)} میلیون تومان"
            amount >= 1_000 -> "${formatter.format(amount / 1_000)} هزار تومان"
            else -> "${formatter.format(amount)} تومان"
        }
    }

    fun formatRaw(amount: Long): String = formatter.format(amount)

    fun parse(input: String): Long? {
        val cleaned = input.replace(",", "").replace("تومان", "").replace("ریال", "").trim()
        return cleaned.toLongOrNull()
    }

    fun toAnnotatedString(
        amount: Long,
        color: androidx.compose.ui.graphics.Color = androidx.compose.ui.graphics.Color.Unspecified,
        fontSize: Int = 16
    ): AnnotatedString {
        val text = formatRaw(amount)
        val builder = AnnotatedString.Builder(text)
        if (color != androidx.compose.ui.graphics.Color.Unspecified) {
            builder.addStyle(SpanStyle(color = color, fontSize = fontSize.sp), 0, text.length)
        }
        return builder.toAnnotatedString()
    }

    fun toSpannable(amount: Long, color: Int = 0xFF1B5E20.toInt()): SpannableStringBuilder {
        val text = format(amount)
        val spannable = SpannableStringBuilder(text)
        spannable.setSpan(ForegroundColorSpan(color), 0, text.length, 0)
        return spannable
    }

    fun formatSigned(amount: Long, isIncome: Boolean): String {
        val sign = if (isIncome) "+" else "-"
        return "$sign${format(amount)}"
    }
}
