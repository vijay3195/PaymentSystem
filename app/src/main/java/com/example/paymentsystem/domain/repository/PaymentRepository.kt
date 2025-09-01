package com.example.paymentsystem.domain.repository

import com.example.paymentsystem.domain.model.PaymentRequest

interface PaymentsRepository {
    suspend fun sendPayment(request: PaymentRequest): Result<String>
}
