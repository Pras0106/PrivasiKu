package com.privasiku.presentation.dashboard

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BugReport
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Password
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.privasiku.presentation.common.AnimatedCircularScoreGauge
import com.privasiku.presentation.common.PulseActionButton
import com.privasiku.presentation.common.SummaryMetricCard
import com.privasiku.presentation.navigation.Screen
import com.privasiku.presentation.theme.Amber500
import com.privasiku.presentation.theme.Crimson500
import com.privasiku.presentation.theme.Cyan500
import com.privasiku.presentation.theme.Emerald500
import com.privasiku.presentation.theme.Indigo500
import com.privasiku.presentation.theme.PureWhite
import com.privasiku.presentation.theme.Slate300
import com.privasiku.presentation.theme.Slate400
import com.privasiku.presentation.theme.Slate700
import com.privasiku.presentation.theme.Slate800
import com.privasiku.presentation.theme.Slate900
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun DashboardScreen(
    viewModel: DashboardViewModel,
    navController: NavController
) {
    val uiState by viewModel.uiState.collectAsState()
    val scrollState = rememberScrollState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Slate900)
            .verticalScroll(scrollState)
            .padding(horizontal = 20.dp, vertical = 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // App Header
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(end = 12.dp)
            ) {
                Text(
                    text = "PrivasiKu",
                    fontSize = 24.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = PureWhite
                )
                Text(
                    text = "Sistem Audit Privasi & UU PDP No. 27/2022",
                    fontSize = 12.sp,
                    color = Slate400,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Box(
                modifier = Modifier
                    .wrapContentWidth()
                    .clip(RoundedCornerShape(10.dp))
                    .background(Slate800)
                    .border(1.dp, Slate700, RoundedCornerShape(10.dp))
                    .padding(horizontal = 10.dp, vertical = 6.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Box(
                        modifier = Modifier
                            .size(8.dp)
                            .clip(RoundedCornerShape(4.dp))
                            .background(if (uiState.isScanning) Amber500 else Emerald500)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = if (uiState.isScanning) "Memindai..." else "Terproteksi",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = PureWhite,
                        maxLines = 1,
                        softWrap = false
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(28.dp))

        // Center Gauge: Animated Overall Digital Security Score (0-100)
        AnimatedCircularScoreGauge(
            score = uiState.overallSecurityScore,
            isScanning = uiState.isScanning
        )

        Spacer(modifier = Modifier.height(14.dp))

        // Last scan timestamp indicator
        if (uiState.lastScanTime != null) {
            val formattedDate = SimpleDateFormat("HH:mm:ss - dd MMM yyyy", Locale("id", "ID"))
                .format(Date(uiState.lastScanTime!!))
            Text(
                text = "Pemindaian Terakhir: $formattedDate",
                fontSize = 11.sp,
                color = Slate400
            )
        }

        Spacer(modifier = Modifier.height(24.dp))

        // Pulse CTA Button: "Mulai Pemindaian Lengkap"
        PulseActionButton(
            text = "Mulai Pemindaian Lengkap",
            isLoading = uiState.isScanning,
            icon = Icons.Default.Security,
            onClick = { viewModel.runFullAudit() }
        )

        Spacer(modifier = Modifier.height(24.dp))

        // Section Title: Ringkasan Status Keamanan
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.Start
        ) {
            Text(
                text = "Ringkasan Parameter Keamanan",
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                color = PureWhite
            )
        }

        Spacer(modifier = Modifier.height(14.dp))

        // 2x2 Metric Cards Grid
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Card 1: Active Permission Risks
            SummaryMetricCard(
                title = "Risiko Izin Aktif",
                value = "${uiState.activeRisksCount} Aplikasi",
                subtitle = "${uiState.highRiskCount} Risiko Tinggi",
                icon = Icons.Default.BugReport,
                accentColor = if (uiState.highRiskCount > 0) Crimson500 else Emerald500,
                modifier = Modifier.weight(1f),
                onClick = { navController.navigate(Screen.PermissionAudit.route) }
            )

            // Card 2: Data Breach Status
            SummaryMetricCard(
                title = "Kebocoran Kredensial",
                value = "k-Anonymity",
                subtitle = "Uji Bebas Risiko",
                icon = Icons.Default.Password,
                accentColor = Cyan500,
                modifier = Modifier.weight(1f),
                onClick = { navController.navigate(Screen.DataBreach.route) }
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Card 3: Device Hardening Score
            val hardeningColor = when {
                uiState.deviceHardeningScore >= 80 -> Emerald500
                uiState.deviceHardeningScore >= 50 -> Amber500
                else -> Crimson500
            }
            SummaryMetricCard(
                title = "Hardening Firmware",
                value = "${uiState.deviceHardeningScore}/100",
                subtitle = if (uiState.isRooted) "Root Terdeteksi!" else "Sandbox Utuh",
                icon = Icons.Default.Security,
                accentColor = hardeningColor,
                modifier = Modifier.weight(1f),
                onClick = { navController.navigate(Screen.DeviceHardening.route) }
            )

            // Card 4: Pre/Post Literacy Quiz Progress
            val quizText = when {
                uiState.postTestScore != null -> "Post: ${uiState.postTestScore}%"
                uiState.preTestScore != null -> "Pre: ${uiState.preTestScore}%"
                else -> "Mulai Kuis"
            }
            val quizSubtitle = when {
                uiState.postTestScore != null && uiState.preTestScore != null -> {
                    val delta = uiState.postTestScore!! - uiState.preTestScore!!
                    if (delta >= 0) "+$delta% Peningkatan" else "$delta%"
                }
                uiState.preTestScore != null -> "Siap Post-Test"
                else -> "5 Soal UU PDP"
            }
            SummaryMetricCard(
                title = "Literasi UU PDP",
                value = quizText,
                subtitle = quizSubtitle,
                icon = Icons.Default.Psychology,
                accentColor = Indigo500,
                modifier = Modifier.weight(1f),
                onClick = { navController.navigate(Screen.DeviceHardening.route) }
            )
        }

        Spacer(modifier = Modifier.height(20.dp))

        // Educational Alert Banner
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(14.dp))
                .background(Slate800)
                .border(1.dp, Slate700, RoundedCornerShape(14.dp))
                .padding(16.dp)
        ) {
            Row(verticalAlignment = Alignment.Top) {
                Icon(
                    imageVector = Icons.Default.Info,
                    contentDescription = null,
                    tint = Cyan500,
                    modifier = Modifier.size(22.dp)
                )
                Spacer(modifier = Modifier.width(12.dp))
                Column {
                    Text(
                        text = "Kepatuhan UU PDP No. 27/2022",
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp,
                        color = PureWhite
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "PrivasiKu mengevaluasi privasi secara lokal di perangkat tanpa mengirimkan data telemetri keluar. " +
                                "Hak Anda atas keamanan data dilindungi oleh Pasal 4 & Pasal 35 UU PDP.",
                        fontSize = 12.sp,
                        color = Slate300,
                        lineHeight = 17.sp
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))
    }
}
