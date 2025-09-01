package com.example.paymentsystem.core

object Validators {
    fun nonEmpty(value: String) = value.trim().isNotEmpty()
    fun minLength(value: String, min: Int) = value.trim().length >= min
    fun amountValid(value: String) =
        value.toBigDecimalOrNull()?.let { it > java.math.BigDecimal.ZERO } == true

    fun ibanValid(value: String): Boolean =
        value.isNotBlank() && value.length <= 34 && value.all { it.isLetterOrDigit() }

    fun swiftValid(value: String): Boolean =
        Regex("^[A-Z]{4}-[A-Z]{2}-[A-Z]{2}-\\d{2}$").matches(value.uppercase())
}
