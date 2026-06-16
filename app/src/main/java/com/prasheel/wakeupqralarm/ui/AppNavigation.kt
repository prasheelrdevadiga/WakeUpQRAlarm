package com.prasheel.wakeupqralarm.ui

import androidx.compose.runtime.Composable
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.prasheel.wakeupqralarm.ui.screens.AddAlarmScreen
import com.prasheel.wakeupqralarm.ui.screens.HomeScreen
import com.prasheel.wakeupqralarm.ui.screens.RegisterQrScreen
import com.prasheel.wakeupqralarm.viewmodel.AlarmViewModel

@Composable
fun AppNavigation(
    viewModel: AlarmViewModel
) {

    val navController = rememberNavController()

    NavHost(
        navController = navController,
        startDestination = "home"
    ) {

        composable("home") {
            HomeScreen(
                navController = navController,
                viewModel = viewModel
            )
        }

        composable("add_alarm") {
            AddAlarmScreen(
                navController = navController,
                viewModel = viewModel
            )
        }

        composable("register_qr") {
            RegisterQrScreen()
        }
    }
}