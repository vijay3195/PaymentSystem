package com.example.paymentsystem.domain.usecase

import com.example.paymentsystem.domain.model.PaymentRequest
import com.example.paymentsystem.domain.repository.PaymentsRepository
import jakarta.inject.Inject

class SendPaymentUseCase @Inject constructor(
    private val repo: PaymentsRepository,
) {
    suspend operator fun invoke(req: PaymentRequest): Result<String> = repo.sendPayment(req)
}
