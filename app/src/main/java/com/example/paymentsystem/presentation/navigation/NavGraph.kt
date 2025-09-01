package com.example.paymentsystem.presentation.navigation

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.paymentsystem.domain.model.TransferType
import com.example.paymentsystem.presentation.payment.PaymentScreen
import com.example.paymentsystem.presentation.payment.PaymentViewModel


private object Routes {
    const val Payment = "payment/{mode}" // mode: domestic | international
}

@Composable
fun PaymentsNavHost(modifier: Modifier) {
    val nav = rememberNavController()
    NavHost(navController = nav, startDestination = "payment/domestic", modifier = modifier) {
        composable(
            route = Routes.Payment,
            arguments = listOf(navArgument("mode") { type = NavType.StringType })
        ) {
            val modeArg = it.arguments?.getString("mode") ?: "domestic"
            val vm: PaymentViewModel = hiltViewModel()
            val type = if (modeArg.equals(
                    "international", true
                )
            ) TransferType.International else TransferType.Domestic
            PaymentScreen(type = type, viewModel = vm)
        }
    }
}
