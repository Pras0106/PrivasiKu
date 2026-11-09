package com.privasiku.presentation

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.privasiku.core.security.SecurityUtils
import com.privasiku.presentation.breach.DataBreachScreen
import com.privasiku.presentation.breach.DataBreachViewModel
import com.privasiku.presentation.dashboard.DashboardScreen
import com.privasiku.presentation.dashboard.DashboardViewModel
import com.privasiku.presentation.hardening.DeviceHardeningScreen
import com.privasiku.presentation.hardening.DeviceHardeningViewModel
import com.privasiku.presentation.navigation.BottomNavBar
import com.privasiku.presentation.navigation.Screen
import com.privasiku.presentation.permissions.PermissionAuditScreen
import com.privasiku.presentation.permissions.PermissionAuditViewModel
import com.privasiku.presentation.theme.PrivasiKuTheme
import com.privasiku.presentation.theme.Slate900
import org.koin.androidx.compose.koinViewModel

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Enforce FLAG_SECURE on sensitive window to block screenshots,
        // screen recording, and task switcher snapshots
        SecurityUtils.enableWindowSecure(this)

        setContent {
            PrivasiKuTheme {
                MainAppContainer()
            }
        }
    }
}

@Composable
fun MainAppContainer() {
    val navController = rememberNavController()

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = Slate900,
        bottomBar = {
            BottomNavBar(navController = navController)
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = Screen.Dashboard.route,
            modifier = Modifier.padding(innerPadding)
        ) {
            composable(Screen.Dashboard.route) {
                val viewModel: DashboardViewModel = koinViewModel()
                DashboardScreen(viewModel = viewModel, navController = navController)
            }
            composable(Screen.PermissionAudit.route) {
                val viewModel: PermissionAuditViewModel = koinViewModel()
                PermissionAuditScreen(viewModel = viewModel)
            }
            composable(Screen.DataBreach.route) {
                val viewModel: DataBreachViewModel = koinViewModel()
                DataBreachScreen(viewModel = viewModel)
            }
            composable(Screen.DeviceHardening.route) {
                val viewModel: DeviceHardeningViewModel = koinViewModel()
                DeviceHardeningScreen(viewModel = viewModel)
            }
        }
    }
}
