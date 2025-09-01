package com.example.paymentsystem.domain.model

sealed class TransferType {
    object Domestic : TransferType()
    object International : TransferType()
}