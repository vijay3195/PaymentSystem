package com.example.paymentsystem.presentation.payment

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.paymentsystem.core.Validators
import com.example.paymentsystem.domain.model.PaymentRequest
import com.example.paymentsystem.domain.model.TransferType
import com.example.paymentsystem.domain.usecase.SendPaymentUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
open class PaymentViewModel @Inject constructor(
    private val sendPayment: SendPaymentUseCase,
) : ViewModel() {

    data class UiState(
        val transferType: TransferType = TransferType.Domestic,
        val recipientName: String = "",
        val accountNumber: String = "",
        val amount: String = "",
        val iban: String = "",
        val swift: String = "",
        val isSending: Boolean = false,
        val message: String? = null,
        val errors: Map<String, String> = emptyMap(),
    )

    private val _ui = MutableStateFlow(UiState())
    val ui: StateFlow<UiState> = _ui

    fun setType(type: TransferType) = update {
        it.copy(
            transferType = type,
            recipientName = "",
            accountNumber = "",
            amount = "",
            iban = "",
            swift = "",
            errors = emptyMap(),
            message = null
        )
    }

    fun onRecipient(v: String) = update { it.copy(recipientName = v) }
    fun onAccount(v: String) = update { it.copy(accountNumber = v) }
    fun onAmount(v: String) = update { it.copy(amount = v) }
    fun onIban(v: String) = update { it.copy(iban = v.uppercase()) }
    fun onSwift(v: String) = update { it.copy(swift = v.uppercase()) }
    fun clearMessage() = update { it.copy(message = null) }

    fun send() {
        val s = _ui.value
        val errs = validate(s)
        if (errs.isNotEmpty()) {
            update { it.copy(errors = errs) }; return
        }

        viewModelScope.launch {
            update { it.copy(isSending = true, errors = emptyMap(), message = null) }
            val res = sendPayment(
                PaymentRequest(
                    recipientName = s.recipientName.trim(),
                    accountNumber = s.accountNumber.trim(),
                    amount = s.amount.trim(),
                    iban = s.iban.takeIf { s.transferType is TransferType.International }?.trim(),
                    swift = s.swift.takeIf { s.transferType is TransferType.International }?.trim(),
                    type = s.transferType
                )
            )
            res.fold(onSuccess = { ref ->
                update {
                    it.copy(
                        isSending = false,
                        message = "Payment submitted ✓ Ref: $ref",
                        recipientName = "",
                        accountNumber = "",
                        amount = "",
                        iban = "",
                        swift = ""
                    )
                }

            }, onFailure = { e ->
                update {
                    it.copy(
                        isSending = false, message = "Payment failed ✗ ${e.message}"
                    )
                }
            })

        }
    }

    private fun validate(s: UiState): Map<String, String> = buildMap {
        if (!Validators.nonEmpty(s.recipientName)) put("recipient", "Required")
        if (!Validators.minLength(s.accountNumber, 6)) put("account", "Min 6 chars")
        if (!Validators.amountValid(s.amount)) put("amount", "Enter valid amount")
        if (s.transferType is TransferType.International) {
            if (!Validators.ibanValid(s.iban)) put("iban", "Up to 34 letters/numbers")
            if (!Validators.swiftValid(s.swift)) put("swift", "Format AAAA-BB-CC-12")
        }
    }

    private inline fun update(block: (UiState) -> UiState) {
        _ui.value = block(_ui.value)
    }
}
