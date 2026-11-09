package com.privasiku.presentation.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.GppMaybe
import androidx.compose.material.icons.filled.Policy
import androidx.compose.material.icons.filled.Shield
import androidx.compose.ui.graphics.vector.ImageVector

sealed class Screen(val route: String, val title: String, val icon: ImageVector) {
    data object Dashboard : Screen("dashboard", "Dashboard", Icons.Default.Shield)
    data object PermissionAudit : Screen("permission_audit", "Audit Izin", Icons.Default.GppMaybe)
    data object DataBreach : Screen("data_breach", "Kebocoran Data", Icons.Default.AdminPanelSettings)
    data object DeviceHardening : Screen("device_hardening", "Hardening & UU PDP", Icons.Default.Policy)

    companion object {
        val bottomNavItems = listOf(Dashboard, PermissionAudit, DataBreach, DeviceHardening)
    }
}
