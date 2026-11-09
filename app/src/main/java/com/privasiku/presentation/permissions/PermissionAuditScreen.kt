package com.privasiku.presentation.permissions

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.drawable.BitmapDrawable
import android.graphics.drawable.Drawable
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Apps
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Launch
import androidx.compose.material.icons.filled.Policy
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.painter.BitmapPainter
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.privasiku.core.model.AppRiskInfo
import com.privasiku.core.model.RiskFilter
import com.privasiku.core.model.SensitivePermission
import com.privasiku.presentation.common.RiskBadge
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

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun PermissionAuditScreen(
    viewModel: PermissionAuditViewModel
) {
    val uiState by viewModel.uiState.collectAsState()
    val context = LocalContext.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Slate900)
            .padding(top = 20.dp)
    ) {
        // Screen Title & Subtitle
        Column(modifier = Modifier.padding(horizontal = 20.dp)) {
            Text(
                text = "Audit Izin Aplikasi",
                fontSize = 24.sp,
                fontWeight = FontWeight.ExtraBold,
                color = PureWhite
            )
            Text(
                text = "Inspeksi izin sensitif & matriks kombinasi risiko privasi",
                fontSize = 12.sp,
                color = Slate400
            )

            Spacer(modifier = Modifier.height(14.dp))

            // System App Filter Toggle Row
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(Slate800)
                    .border(1.dp, Slate700, RoundedCornerShape(12.dp))
                    .padding(horizontal = 14.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "Sertakan Aplikasi Sistem OS",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = PureWhite
                    )
                    Text(
                        text = if (uiState.includeSystemApps) "Menampilkan seluruh paket OS" else "Hanya aplikasi yang dipasang pengguna",
                        fontSize = 11.sp,
                        color = Slate400
                    )
                }
                Switch(
                    checked = uiState.includeSystemApps,
                    onCheckedChange = { viewModel.toggleIncludeSystemApps(it) },
                    colors = SwitchDefaults.colors(
                        checkedThumbColor = PureWhite,
                        checkedTrackColor = Cyan500,
                        uncheckedThumbColor = Slate400,
                        uncheckedTrackColor = Slate700
                    )
                )
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        // Filter Chips Row: [Semua] [Risiko Tinggi] [Risiko Sedang] [Risiko Rendah]
        LazyRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 20.dp)
        ) {
            item {
                AuditFilterChip(
                    label = "Semua (${uiState.allApps.size})",
                    selected = uiState.selectedFilter == RiskFilter.ALL,
                    onClick = { viewModel.applyFilter(RiskFilter.ALL) }
                )
            }
            item {
                AuditFilterChip(
                    label = "Risiko Tinggi (${uiState.totalHighRisk})",
                    selected = uiState.selectedFilter == RiskFilter.HIGH,
                    accentColor = Crimson500,
                    onClick = { viewModel.applyFilter(RiskFilter.HIGH) }
                )
            }
            item {
                AuditFilterChip(
                    label = "Risiko Sedang (${uiState.totalMediumRisk})",
                    selected = uiState.selectedFilter == RiskFilter.MEDIUM,
                    accentColor = Amber500,
                    onClick = { viewModel.applyFilter(RiskFilter.MEDIUM) }
                )
            }
            item {
                AuditFilterChip(
                    label = "Risiko Rendah (${uiState.totalLowRisk})",
                    selected = uiState.selectedFilter == RiskFilter.LOW,
                    accentColor = Emerald500,
                    onClick = { viewModel.applyFilter(RiskFilter.LOW) }
                )
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        // List of Inspected Applications
        if (uiState.isLoading) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    CircularProgressIndicator(color = Cyan500)
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = "Mengekstrak metadata izin aplikasi...",
                        fontSize = 13.sp,
                        color = Slate400
                    )
                }
            }
        } else if (uiState.filteredApps.isEmpty()) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "Tidak ada aplikasi pada kategori ini.",
                    fontSize = 14.sp,
                    color = Slate400
                )
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 20.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                contentPadding = androidx.compose.foundation.layout.PaddingValues(bottom = 24.dp)
            ) {
                items(uiState.filteredApps, key = { it.packageName }) { appInfo ->
                    AppAuditItemCard(
                        appInfo = appInfo,
                        onClick = { viewModel.selectAppForDetail(appInfo) }
                    )
                }
            }
        }
    }

    // Detail BottomSheet
    if (uiState.selectedAppForDetail != null) {
        val app = uiState.selectedAppForDetail!!
        val bottomSheetScrollState = rememberScrollState()

        ModalBottomSheet(
            onDismissRequest = { viewModel.selectAppForDetail(null) },
            sheetState = sheetState,
            containerColor = Slate800,
            contentColor = PureWhite
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(bottomSheetScrollState)
                    .padding(horizontal = 24.dp, vertical = 12.dp)
                    .navigationBarsPadding()
            ) {
                // Header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    AppIconImage(drawable = app.icon, size = 48)
                    Spacer(modifier = Modifier.width(14.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = app.appName,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = PureWhite
                        )
                        Text(
                            text = app.packageName,
                            fontSize = 11.sp,
                            color = Slate400,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    RiskBadge(riskLevel = app.riskLevel)
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Score Display
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(Slate900)
                        .padding(14.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Skor Risiko Aplikasi (W)",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Medium,
                        color = Slate300
                    )
                    Text(
                        text = "${app.calculatedScore} / 100",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = PureWhite
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Contextual Hazard Explanations
                Text(
                    text = "Mengapa Kombinasi Ini Berisiko?",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = PureWhite
                )
                Spacer(modifier = Modifier.height(8.dp))

                if (app.contextualHazardReasons.isNotEmpty()) {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        for (hazard in app.contextualHazardReasons) {
                            Row(verticalAlignment = Alignment.Top) {
                                Icon(
                                    imageVector = Icons.Default.Warning,
                                    contentDescription = null,
                                    tint = Crimson500,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = hazard,
                                    fontSize = 12.sp,
                                    color = Slate300,
                                    lineHeight = 17.sp
                                )
                            }
                        }
                    }
                } else {
                    Text(
                        text = "Aplikasi ini tidak memiliki kombinasi izin berbahaya yang terdeteksi.",
                        fontSize = 12.sp,
                        color = Slate400
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Granted Sensitive Permissions List
                Text(
                    text = "Daftar Izin Sensitif Terdeteksi (${app.grantedPermissions.size})",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = PureWhite
                )
                Spacer(modifier = Modifier.height(8.dp))

                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    for (perm in app.grantedPermissions) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .background(Slate700)
                                .padding(horizontal = 8.dp, vertical = 4.dp)
                        ) {
                            Text(
                                text = perm.displayName,
                                fontSize = 11.sp,
                                color = PureWhite
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(20.dp))

                // UU PDP Legal Context Banner
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .background(Slate900)
                        .border(1.dp, Slate700, RoundedCornerShape(10.dp))
                        .padding(12.dp)
                ) {
                    Row(verticalAlignment = Alignment.Top) {
                        Icon(
                            imageVector = Icons.Default.Policy,
                            contentDescription = null,
                            tint = Cyan500,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Pasal 9 UU PDP: Anda memiliki hak hukum untuk menarik kembali persetujuan izin pemrosesan data kapan saja.",
                            fontSize = 11.sp,
                            color = Slate300,
                            lineHeight = 16.sp
                        )
                    }
                }

                Spacer(modifier = Modifier.height(20.dp))

                // Direct Action Routing Button
                Button(
                    onClick = {
                        viewModel.openAppSettings(context, app.packageName)
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Cyan500)
                ) {
                    Icon(
                        imageVector = Icons.Default.Launch,
                        contentDescription = null,
                        tint = Slate900,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Kelola Izin di Pengaturan Sistem",
                        color = Slate900,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp
                    )
                }

                Spacer(modifier = Modifier.height(36.dp))
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AppAuditItemCard(
    appInfo: AppRiskInfo,
    onClick: () -> Unit
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onClick),
        color = Slate800,
        shape = RoundedCornerShape(14.dp),
        border = androidx.compose.foundation.BorderStroke(1.dp, Slate700)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            AppIconImage(drawable = appInfo.icon, size = 42)
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = appInfo.appName,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        color = PureWhite,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f, fill = false)
                    )
                    RiskBadge(riskLevel = appInfo.riskLevel)
                }

                Text(
                    text = appInfo.packageName,
                    fontSize = 11.sp,
                    color = Slate400,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                Spacer(modifier = Modifier.height(6.dp))

                // Sensitive Permission Chips preview (flows horizontally then vertically if needed, never broken per character)
                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    val previewPerms = appInfo.grantedPermissions.take(3)
                    for (perm in previewPerms) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(4.dp))
                                .background(Slate700)
                                .padding(horizontal = 6.dp, vertical = 2.dp)
                        ) {
                            Text(
                                text = perm.displayName,
                                fontSize = 9.sp,
                                color = Slate300,
                                maxLines = 1,
                                softWrap = false
                            )
                        }
                    }
                    if (appInfo.grantedPermissions.size > 3) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(4.dp))
                                .background(Slate800)
                                .padding(horizontal = 6.dp, vertical = 2.dp)
                        ) {
                            Text(
                                text = "+${appInfo.grantedPermissions.size - 3}",
                                fontSize = 9.sp,
                                color = Slate400,
                                maxLines = 1,
                                softWrap = false
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.width(8.dp))
            Icon(
                imageVector = Icons.Default.ChevronRight,
                contentDescription = null,
                tint = Slate400
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AuditFilterChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    accentColor: androidx.compose.ui.graphics.Color = Cyan500
) {
    FilterChip(
        selected = selected,
        onClick = onClick,
        label = {
            Text(
                text = label,
                fontSize = 12.sp,
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal
            )
        },
        colors = FilterChipDefaults.filterChipColors(
            selectedContainerColor = accentColor.copy(alpha = 0.2f),
            selectedLabelColor = PureWhite,
            containerColor = Slate800,
            labelColor = Slate400
        ),
        border = androidx.compose.foundation.BorderStroke(
            width = 1.dp,
            color = if (selected) accentColor else Slate700
        ),
        shape = RoundedCornerShape(10.dp)
    )
}

@Composable
fun AppIconImage(drawable: Drawable?, size: Int) {
    val bitmap = remember(drawable) {
        if (drawable == null) null
        else if (drawable is BitmapDrawable) drawable.bitmap
        else {
            try {
                val b = Bitmap.createBitmap(
                    drawable.intrinsicWidth.coerceAtLeast(1),
                    drawable.intrinsicHeight.coerceAtLeast(1),
                    Bitmap.Config.ARGB_8888
                )
                val canvas = Canvas(b)
                drawable.setBounds(0, 0, canvas.width, canvas.height)
                drawable.draw(canvas)
                b
            } catch (e: Exception) {
                null
            }
        }
    }

    if (bitmap != null) {
        Image(
            painter = BitmapPainter(bitmap.asImageBitmap()),
            contentDescription = null,
            modifier = Modifier
                .size(size.dp)
                .clip(RoundedCornerShape(10.dp))
        )
    } else {
        Box(
            modifier = Modifier
                .size(size.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(Slate700),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Default.Apps,
                contentDescription = null,
                tint = PureWhite,
                modifier = Modifier.size((size * 0.6).dp)
            )
        }
    }
}
