package com.ashghar.accounting.ui.screens.settings

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Backspace
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ashghar.accounting.data.preferences.SecurePreferences
import java.security.MessageDigest

fun hashPin(pin: String): String {
    val digest = MessageDigest.getInstance("SHA-256").digest(pin.toByteArray(Charsets.UTF_8))
    return digest.joinToString("") { "%02x".format(it) }
}

enum class PinLockMode { UNLOCK, SET_OR_CHANGE }

/**
 * PIN entry screen.
 *  - UNLOCK: verifies the stored PIN and calls [onSuccess].
 *  - SET_OR_CHANGE: verifies the current PIN if one exists, then asks for a
 *    new 4-digit PIN twice, stores its SHA-256 hash (encrypted prefs) and
 *    calls [onSuccess].
 */
@Composable
fun PinLockScreen(
    securePrefs: SecurePreferences,
    onSuccess: () -> Unit,
    onDismiss: (() -> Unit)? = null,
    mode: PinLockMode = PinLockMode.UNLOCK
) {
    val storedHash = securePrefs.getString(SecurePreferences.KEY_PIN_HASH, "")
    val needsOldPin = mode == PinLockMode.SET_OR_CHANGE && storedHash.isNotEmpty()

    var stage by remember {
        mutableStateOf(
            when {
                needsOldPin -> "old"
                mode == PinLockMode.SET_OR_CHANGE -> "new"
                else -> "verify"
            }
        )
    }
    var entry by remember { mutableStateOf("") }
    var newPin by remember { mutableStateOf("") }
    var error by remember { mutableStateOf<String?>(null) }

    val title = when (stage) {
        "old" -> "برای تغییر، PIN فعلی را وارد کنید"
        "new" -> if (storedHash.isEmpty()) "یک PIN چهار رقمی انتخاب کنید" else "PIN جدید را وارد کنید"
        "confirm" -> "PIN جدید را دوباره وارد کنید"
        else -> "برای ورود، PIN را وارد کنید"
    }

    fun push(digit: Char) {
        if (entry.length >= 4) return
        error = null
        entry += digit
        if (entry.length == 4) {
            when (stage) {
                "verify", "old" -> {
                    if (hashPin(entry) == storedHash) {
                        if (stage == "verify") onSuccess() else { stage = "new"; entry = "" }
                    } else {
                        error = "PIN اشتباه است، دوباره تلاش کنید"
                        entry = ""
                    }
                }
                "new" -> { newPin = entry; entry = ""; stage = "confirm" }
                "confirm" -> {
                    if (entry == newPin) {
                        securePrefs.putString(SecurePreferences.KEY_PIN_HASH, hashPin(newPin))
                        onSuccess()
                    } else {
                        error = "PINها مطابقت ندارند"
                        stage = "new"
                        entry = ""
                    }
                }
            }
        }
    }

    fun backspace() {
        if (entry.isNotEmpty()) entry = entry.dropLast(1)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(
            imageVector = Icons.Default.Lock,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(48.dp)
        )
        Spacer(modifier = Modifier.height(16.dp))
        Text(text = "حسابدار", fontSize = 22.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onBackground)
        Spacer(modifier = Modifier.height(8.dp))
        Text(text = title, fontSize = 14.sp, color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.7f))
        Spacer(modifier = Modifier.height(20.dp))
        Text(
            text = "•".repeat(entry.length),
            fontSize = 30.sp,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onBackground
        )
        Spacer(modifier = Modifier.height(8.dp))
        if (error != null) {
            Text(text = error ?: "", fontSize = 13.sp, color = Color(0xFFC62828))
        }
        Spacer(modifier = Modifier.height(24.dp))

        Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
            KeypadButton("1") { push('1') }
            KeypadButton("2") { push('2') }
            KeypadButton("3") { push('3') }
        }
        Spacer(modifier = Modifier.height(16.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
            KeypadButton("4") { push('4') }
            KeypadButton("5") { push('5') }
            KeypadButton("6") { push('6') }
        }
        Spacer(modifier = Modifier.height(16.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
            KeypadButton("7") { push('7') }
            KeypadButton("8") { push('8') }
            KeypadButton("9") { push('9') }
        }
        Spacer(modifier = Modifier.height(16.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
            Box(modifier = Modifier.size(72.dp))
            KeypadButton("0") { push('0') }
            Box(
                modifier = Modifier
                    .size(72.dp)
                    .clickable { backspace() },
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Backspace,
                    contentDescription = "حذف",
                    tint = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.size(28.dp)
                )
            }
        }

        if (onDismiss != null) {
            Spacer(modifier = Modifier.height(24.dp))
            Text(
                text = "انصراف",
                fontSize = 14.sp,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.clickable { onDismiss() }
            )
        }
    }
}

@Composable
private fun KeypadButton(label: String, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .size(72.dp)
            .background(MaterialTheme.colorScheme.surface, CircleShape)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            fontSize = 24.sp,
            fontWeight = FontWeight.Medium,
            color = MaterialTheme.colorScheme.onSurface
        )
    }
}
