package com.example.paymentsystem.core

inline fun <T> Result<T>.onSuccessC(block: (T) -> Unit): Result<T> =
    this.also { it.getOrNull()?.let(block) }

inline fun <T> Result<T>.onFailureC(block: (Throwable) -> Unit): Result<T> =
    this.also { it.exceptionOrNull()?.let(block) }
