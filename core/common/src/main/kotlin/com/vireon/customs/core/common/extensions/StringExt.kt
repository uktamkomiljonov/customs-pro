package com.vireon.customs.core.common.extensions

import java.text.NumberFormat
import java.util.*

fun String.isValidHsCode(): Boolean {
    return this.matches(Regex("^\\d{4,10}$"))
}

fun String.isValidPassport(): Boolean {
    return this.matches(Regex("^[A-Z]{2}\\d{7}$"))
}

fun String.isValidEmail(): Boolean {
    return android.util.Patterns.EMAIL_ADDRESS.matcher(this).matches()
}

fun String.isValidPhone(): Boolean {
    return this.matches(Regex("^\\+?[1-9]\\d{1,14}$"))
}

fun Double.formatCurrency(currencyCode: String = "UZS"): String {
    val formatter = NumberFormat.getCurrencyInstance(Locale("uz", "UZ"))
    formatter.currency = Currency.getInstance(currencyCode)
    return formatter.format(this)
}

fun String.maskSensitive(visibleChars: Int = 4): String {
    if (this.length <= visibleChars) return this
    return "*".repeat(this.length - visibleChars) + this.takeLast(visibleChars)
}