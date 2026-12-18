# اپلیکیشن حسابداری شخصی اندروید — «حسابدار»

## معماری فنی

| لایه | تکنولوژی |
|------|----------|
| زبان | Kotlin 2.0.21 |
| UI | Jetpack Compose + Material 3 (RTL کامل) |
| دیتابیس | Room 2.6.1 + KSP (کاملاً آفلاین) |
| معماری | MVVM + Repository |
| تقویم | پیاده‌سازی دستی Jalali |
| نمودار | Canvas سفارشی (بدون کتابخانه خارجی) |
| امنیت | PIN + BiometricPrompt + EncryptedSharedPreferences |
| حداقل اندروید | 8.0 (API 26) / هدف: 15 (API 35) |

## ساختار پروژه

```
app/src/main/java/com/ashghar/accounting/
├── MainActivity.kt              ← ورودی + Navigation
├── data/
│   ├── db/                      ← Entities, DAOs, Database
│   ├── repository/              ← لایه دسترسی داده
│   └── preferences/             ← تنظیمات رمزگذاری‌شده
├── ui/
│   ├── theme/                   ← رنگ، فونت، تم تاریک/روشن
│   ├── components/              ← کارت، نمودار، دکمه‌های مشترک
│   └── screens/
│       ├── dashboard/           ← داشبورد اصلی
│       ├── transactions/        ← لیست و ثبت تراکنش
│       ├── accounts/            ← مدیریت حساب‌ها
│       ├── categories/          ← دسته‌بندی‌ها
│       ├── search/              ← جستجوی پیشرفته
│       ├── reports/             ← گزارش‌های مالی
│       ├── budgets/             ← بودجه‌بندی
│       ├── debts/               ← بدهی و طلب
│       └── settings/            ← تنظیمات و پشتیبان‌گیری
└── util/
    ├── JalaliCalendar.kt        ← تقویم شمسی
    ├── CurrencyFormat.kt        ← فرمت تومان
    ├── SmsParser.kt             ← تشخیص پیامک بانکی
    └── CsvExporter.kt           ← خروجی CSV/Excel
```

## مراحل ساخت

### مرحله ۱ — زیرساخت
Gradle + Kotlin + Compose + Room + RTL فارسی + تم تاریک/روشن

### مرحله ۲ — لایه داده
Entity های Transaction, Account, Category, Budget, Debt + DAO + Repository

### مرحله ۳ — ابزارها
تقویم شمسی، فرمت تومان، پارسر پیامک بانک‌های ایرانی، خروجی CSV

### مرحله ۴ — UI پایه
Navigation + BottomBar + تم + کامپوننت‌های مشترک

### مرحله ۵ — صفحات اصلی
داشبورد، ثبت/ویرایش تراکنش، لیست تراکنش‌ها، مدیریت حساب‌ها

### مرحله ۶ — صفحات تحلیلی
گزارش‌ها + نمودار، جستجوی پیشرفته، بودجه‌بندی، بدهی/طلب

### مرحله ۷ — امنیت و پشتیبان
PIN + بیومتریک + پشتیبان‌گیری/بازیابی + خروجی CSV

### مرحله ۸ — ساخت APK
Gradle assembleRelease + گزارش نهایی

## محدودیت‌های محیط
- Google Drive backup نیاز به OAuth key دارد → جایگزین: پشتیبان‌گیری محلی (فایل JSON) که قابل انتقال به هر جاست
- SMS receiver فقط روی گوشی واقعی تست می‌شود (ایمولاتور نداریم)
- APK unsigned release → قابل نصب با "نصب از منابع ناشناس"