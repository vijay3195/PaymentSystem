package com.example.paymentsystem.data

import com.example.paymentsystem.domain.model.PaymentRequest
import com.example.paymentsystem.domain.repository.PaymentsRepository
import kotlinx.coroutines.delay

class FakePaymentsRepository : PaymentsRepository {
    override suspend fun sendPayment(request: PaymentRequest): Result<String> {
        delay(800)
        return if (request.amount.trim() == "999") Result.failure(IllegalStateException("Mocked failure"))
        else Result.success("TXN-${'$'}{(100000..999999).random()}")
    }
}
