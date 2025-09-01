package com.example.paymentsystem.presentation.payment

import android.widget.Toast
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Divider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.paymentsystem.domain.model.PaymentRequest
import com.example.paymentsystem.domain.model.TransferType
import com.example.paymentsystem.domain.repository.PaymentsRepository
import com.example.paymentsystem.domain.usecase.SendPaymentUseCase


@Composable
fun PaymentScreen(type: TransferType, viewModel: PaymentViewModel, modifier: Modifier = Modifier) {
    LaunchedEffect(type) { viewModel.setType(type) }
    val ui by viewModel.ui.collectAsState()
    val focusManager = LocalFocusManager.current
    val scroll = rememberScrollState()
    val context = LocalContext.current

    //clear focus after success
    LaunchedEffect(ui.message) {
        ui.message?.let { msg ->
            Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
            viewModel.clearMessage() //clear state after showing toast
        }
        if (ui.message?.startsWith("Payment submitted") == true) {
            focusManager.clearFocus()
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp)
            .verticalScroll(scroll),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            "Send Payment",
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.SemiBold
        )

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            AssistChip(
                onClick = {
                    focusManager.clearFocus(force = true)
                    viewModel.setType(TransferType.Domestic)
                },
                label = { Text("Domestic") },
                leadingIcon = if (ui.transferType is TransferType.Domestic) {
                    { Icon(Icons.Filled.Check, null) }
                } else null,
                enabled = ui.transferType !is TransferType.Domestic)
            AssistChip(
                onClick = {
                    focusManager.clearFocus(force = true)
                    viewModel.setType(TransferType.International)
                },
                label = { Text("International") },
                leadingIcon = if (ui.transferType is TransferType.International) {
                    { Icon(Icons.Filled.Check, null) }
                } else null,
                enabled = ui.transferType !is TransferType.International)
        }

        OutlinedTextField(
            value = ui.recipientName,
            onValueChange = viewModel::onRecipient,
            label = { Text("Recipient Name") },
            isError = ui.errors.containsKey("recipient"),
            supportingText = { ui.errors["recipient"]?.let { Text(it) } },
            modifier = Modifier.fillMaxWidth()
        )

        OutlinedTextField(
            value = ui.accountNumber,
            onValueChange = viewModel::onAccount,
            label = { Text("Account Number") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Ascii),
            isError = ui.errors.containsKey("account"),
            supportingText = { ui.errors["account"]?.let { Text(it) } },
            modifier = Modifier.fillMaxWidth()
        )

        OutlinedTextField(
            value = ui.amount,
            onValueChange = viewModel::onAmount,
            label = { Text("Amount") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            isError = ui.errors.containsKey("amount"),
            supportingText = { ui.errors["amount"]?.let { Text(it) } },
            modifier = Modifier.fillMaxWidth()
        )

        if (ui.transferType is TransferType.International) {
            Divider(Modifier.padding(top = 4.dp))
            Text("International details", style = MaterialTheme.typography.titleMedium)

            OutlinedTextField(
                value = ui.iban,
                onValueChange = viewModel::onIban,
                label = { Text("IBAN (max 34)") },
                isError = ui.errors.containsKey("iban"),
                supportingText = { ui.errors["iban"]?.let { Text(it) } },
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = ui.swift,
                onValueChange = viewModel::onSwift,
                label = { Text("SWIFT (e.g., AAAA-BB-CC-12)") },
                isError = ui.errors.containsKey("swift"),
                supportingText = { ui.errors["swift"]?.let { Text(it) } },
                modifier = Modifier.fillMaxWidth()
            )
        }

        Spacer(Modifier.height(8.dp))
        Button(
            onClick = viewModel::send, enabled = !ui.isSending, modifier = Modifier.fillMaxWidth()
        ) {
            if (ui.isSending) {
                CircularProgressIndicator(
                    Modifier.size(18.dp), strokeWidth = 2.dp
                ); Spacer(Modifier.width(8.dp)); Text("Sending…")
            } else Text("Send Payment")
        }

        /*ui.message?.let { msg ->
        AssistChip(onClick = viewModel::clearMessage, label = { Text(msg) })
        }*/

        Spacer(Modifier.height(24.dp))
        Text(
            "Tip: Switch Domestic/International above.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
@Preview(showBackground = true)
private fun PreviewDomestic() {
    MaterialTheme { PaymentScreen(type = TransferType.Domestic, viewModel = previewVm()) }
}

@Composable
@Preview(showBackground = true)
private fun PreviewInternational() {
    MaterialTheme { PaymentScreen(type = TransferType.International, viewModel = previewVm()) }
}

// Simple preview VM
@Composable
private fun previewVm(): PaymentViewModel =
    object : PaymentViewModel(SendPaymentUseCase(object : PaymentsRepository {
        override suspend fun sendPayment(request: PaymentRequest): Result<String> =
            Result.success("TXN-123456")
    })) {}
