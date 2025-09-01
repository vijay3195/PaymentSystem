package com.example.paymentsystem.domain.model

data class PaymentRequest(
    val recipientName: String,
    val accountNumber: String,
    val amount: String,
    val iban: String? = null,
    val swift: String? = null,
    val type: TransferType,
)
