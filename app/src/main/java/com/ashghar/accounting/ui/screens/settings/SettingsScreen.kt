package com.ashghar.accounting.ui.screens.settings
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

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.Icon
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ashghar.accounting.data.preferences.AppPreferences
import com.ashghar.accounting.data.preferences.SecurePreferences
import com.ashghar.accounting.ui.theme.HesabdarTheme

@Composable
fun SettingsScreen(
    securePrefs: SecurePreferences,
    appPrefs: AppPreferences,
    pinIsSet: Boolean,
    onBackupClick: () -> Unit,
    onRestoreClick: () -> Unit,
    onExportClick: () -> Unit,
    onChangePinClick: () -> Unit,
    onToggleBiometric: (Boolean) -> Unit,
    onThemeChange: (Int) -> Unit,
    onRecurringClick: () -> Unit,
    onLogout: () -> Unit,
    modifier: androidx.compose.ui.Modifier = androidx.compose.ui.Modifier
) {
    var darkTheme by remember { mutableStateOf(appPrefs.getInt(AppPreferences.KEY_THEME, 0) == 1) }
    var biometricEnabled by remember { mutableStateOf(securePrefs.getBoolean(SecurePreferences.KEY_BIOMETRIC_ENABLED, false)) }
    val hasPin = pinIsSet

    Column(modifier = modifier.fillMaxSize()) {
        TopAppBar(
            title = { Text(text = "تنظیمات", fontWeight = FontWeight.Bold) },
            colors = TopAppBarDefaults.topAppBarColors(containerColor = androidx.compose.material3.MaterialTheme.colorScheme.surface)
        )

        androidx.compose.foundation.layout.Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
                .verticalScroll(androidx.compose.foundation.rememberScrollState())
        ) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(text = "ظاهری", fontSize = 16.sp, fontWeight = FontWeight.Bold, modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp))

                    SettingRow(
                        title = "حالت تاریک",
                        subtitle = "تم تاریک/روشن برنامه",
                        icon = androidx.compose.material.icons.Icons.Default.DarkMode,
                        trailing = {
                            Switch(
                                checked = darkTheme,
                                onCheckedChange = { checked ->
                                    darkTheme = checked
                                    appPrefs.putInt(AppPreferences.KEY_THEME, if (checked) 1 else 0)
                                    onThemeChange(if (checked) 1 else 0)
                                }
                            )
                        }
                    )

                    SettingRow(
                        title = "زبان",
                        subtitle = "فارسی (پیش‌فرض)",
                        icon = androidx.compose.material.icons.Icons.Default.Language,
                        trailing = {
                            Text(text = "فارسی", fontSize = 14.sp, color = androidx.compose.material3.MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    )
                }
            }

            androidx.compose.foundation.layout.Spacer(modifier = Modifier.height(16.dp))

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(text = "امنیت", fontSize = 16.sp, fontWeight = FontWeight.Bold, modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp))

                    SettingRow(
                        title = "رمز عبور برنامه",
                        subtitle = if (hasPin) "تنظیم شده" else "تنظیم نشده",
                        icon = androidx.compose.material.icons.Icons.Default.Lock,
                        trailing = {
                            androidx.compose.material3.TextButton(onClick = onChangePinClick) {
                                Text(text = if (hasPin) "تغییر" else "تنظیم")
                            }
                        }
                    )

                    SettingRow(
                        title = "احراز هویت بیومتریک",
                        subtitle = "اثر انگشت / چهره",
                        icon = androidx.compose.material.icons.Icons.Default.Fingerprint,
                        trailing = {
                            Switch(
                                checked = biometricEnabled && hasPin,
                                onCheckedChange = { checked ->
                                    biometricEnabled = checked
                                    securePrefs.putBoolean(SecurePreferences.KEY_BIOMETRIC_ENABLED, checked)
                                    onToggleBiometric(checked)
                                },
                                enabled = hasPin
                            )
                        }
                    )

                    SettingRow(
                        title = "قفل خودکار",
                        subtitle = "هنگام باز شدن دوباره برنامه (اگر PIN تنظیم شده باشد)",
                        icon = androidx.compose.material.icons.Icons.Default.TimerOff,
                        trailing = {
                            Text(
                                text = if (hasPin) "فعال" else "غیرفعال",
                                fontSize = 14.sp,
                                color = if (hasPin) Color(0xFF2E7D32) else androidx.compose.material3.MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    )
                }
            }

            androidx.compose.foundation.layout.Spacer(modifier = Modifier.height(16.dp))

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(text = "پشتیبان‌گیری و بازیابی", fontSize = 16.sp, fontWeight = FontWeight.Bold, modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp))

                    ActionRow(
                        title = "پشتیبان‌گیری کامل (CSV)",
                        subtitle = "خروجی تمام داده‌ها به فایل CSV",
                        icon = androidx.compose.material.icons.Icons.Default.Backup,
                        onClick = onBackupClick
                    )

                    ActionRow(
                        title = "بازیابی از پشتیبان",
                        subtitle = "وارد کردن داده‌ها از فایل CSV",
                        icon = androidx.compose.material.icons.Icons.Default.Restore,
                        onClick = onRestoreClick
                    )

                    ActionRow(
                        title = "خروجی تراکنش‌ها (CSV)",
                        subtitle = "فایل CSV فقط تراکنش‌ها",
                        icon = androidx.compose.material.icons.Icons.Default.TableChart,
                        onClick = onExportClick
                    )
                }
            }

            androidx.compose.foundation.layout.Spacer(modifier = Modifier.height(16.dp))

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(text = "خودکارسازی", fontSize = 16.sp, fontWeight = FontWeight.Bold, modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp))

                    ActionRow(
                        title = "تراکنش‌های دوره‌ای",
                        subtitle = "ثبت خودکار اجاره، اقساط و اشتراک‌ها",
                        icon = androidx.compose.material.icons.Icons.Default.Repeat,
                        onClick = onRecurringClick
                    )
                }
            }

            androidx.compose.foundation.layout.Spacer(modifier = Modifier.height(16.dp))

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(text = "پیامک‌های بانکی", fontSize = 16.sp, fontWeight = FontWeight.Bold, modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp))

                    SettingRow(
                        title = "دسترسی پیامک",
                        subtitle = "در این نسخه غیرفعال است",
                        icon = androidx.compose.material.icons.Icons.Default.Sms,
                        trailing = {
                            Text(text = "غیرفعال", fontSize = 14.sp, color = androidx.compose.material3.MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    )

                    SettingRow(
                        title = "تشخیص خودکار",
                        subtitle = "ثبت خودکار از پیامک بانکی (نسخه‌های بعدی)",
                        icon = androidx.compose.material.icons.Icons.Default.SmartToy,
                        trailing = {
                            Text(text = "غیرفعال", fontSize = 14.sp, color = androidx.compose.material3.MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    )
                }
            }

            androidx.compose.foundation.layout.Spacer(modifier = Modifier.height(16.dp))

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(text = "حساب کاربری", fontSize = 16.sp, fontWeight = FontWeight.Bold, modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp))

                    ActionRow(
                        title = "خروج از حساب",
                        subtitle = "خروج و قفل برنامه",
                        icon = androidx.compose.material.icons.Icons.Default.Logout,
                        onClick = onLogout,
                        isDestructive = true
                    )

                    ActionRow(
                        title = "حذف تمام داده‌ها",
                        subtitle = "در این نسخه فعال نیست",
                        icon = androidx.compose.material.icons.Icons.Default.DeleteForever,
                        onClick = {},
                        isDestructive = true
                    )
                }
            }

            androidx.compose.foundation.layout.Spacer(modifier = Modifier.height(16.dp))

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(text = "درباره برنامه", fontSize = 16.sp, fontWeight = FontWeight.Bold, modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp))

                    InfoRow(title = "نسخه", value = "1.1.0")
                    InfoRow(title = "سازنده", value = "تیم حسابداری")
                    InfoRow(title = "مجوز", value = "MIT License")
                }
            }

            androidx.compose.foundation.layout.Spacer(modifier = Modifier.height(32.dp))
        }
    }
}

@Composable
fun SettingRow(
    title: String,
    subtitle: String,
    icon: ImageVector,
    trailing: @Composable () -> Unit,
    modifier: androidx.compose.ui.Modifier = androidx.compose.ui.Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 12.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier.size(40.dp)
                    .background(androidx.compose.material3.MaterialTheme.colorScheme.primaryContainer)
                    .clip(androidx.compose.foundation.shape.RoundedCornerShape(10.dp)),
                contentAlignment = Alignment.Center
            ) {
                Icon(imageVector = icon, contentDescription = null, tint = androidx.compose.material3.MaterialTheme.colorScheme.primary, modifier = Modifier.size(20.dp))
            }
            androidx.compose.foundation.layout.Spacer(modifier = Modifier.width(12.dp))
            Column {
                Text(text = title, fontSize = 15.sp, fontWeight = FontWeight.Medium)
                Text(text = subtitle, fontSize = 12.sp, color = androidx.compose.material3.MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
        trailing()
    }
}

@Composable
fun ActionRow(
    title: String,
    subtitle: String,
    icon: ImageVector,
    onClick: () -> Unit,
    isDestructive: Boolean = false,
    modifier: androidx.compose.ui.Modifier = androidx.compose.ui.Modifier
) {
    val textColor = if (isDestructive) Color(0xFFC62828) else androidx.compose.material3.MaterialTheme.colorScheme.onSurface

    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 12.dp)
            .clickable { onClick() },
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier.size(40.dp)
                    .background(
                        if (isDestructive) Color(0xFFC62828).copy(alpha = 0.15f)
                        else androidx.compose.material3.MaterialTheme.colorScheme.primaryContainer
                    )
                    .clip(androidx.compose.foundation.shape.RoundedCornerShape(10.dp)),
                contentAlignment = Alignment.Center
            ) {
                Icon(imageVector = icon, contentDescription = null, tint = if (isDestructive) Color(0xFFC62828) else androidx.compose.material3.MaterialTheme.colorScheme.primary, modifier = Modifier.size(20.dp))
            }
            androidx.compose.foundation.layout.Spacer(modifier = Modifier.width(12.dp))
            Column {
                Text(text = title, fontSize = 15.sp, fontWeight = FontWeight.Medium, color = textColor)
                Text(text = subtitle, fontSize = 12.sp, color = androidx.compose.material3.MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
        Icon(imageVector = androidx.compose.material.icons.Icons.Default.ChevronLeft, contentDescription = null, tint = androidx.compose.material3.MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(24.dp))
    }
}

@Composable
fun InfoRow(
    title: String,
    value: String,
    modifier: androidx.compose.ui.Modifier = androidx.compose.ui.Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(text = title, fontSize = 14.sp, color = androidx.compose.material3.MaterialTheme.colorScheme.onSurfaceVariant)
        Text(text = value, fontSize = 14.sp, fontWeight = FontWeight.Medium)
    }
}
