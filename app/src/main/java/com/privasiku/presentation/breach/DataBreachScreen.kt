package com.privasiku.presentation.breach

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.EnhancedEncryption
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Policy
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.TabRowDefaults
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.privasiku.core.model.QueryType
import com.privasiku.presentation.theme.Amber500
import com.privasiku.presentation.theme.Crimson400
import com.privasiku.presentation.theme.Crimson500
import com.privasiku.presentation.theme.Crimson900
import com.privasiku.presentation.theme.Cyan500
import com.privasiku.presentation.theme.Emerald400
import com.privasiku.presentation.theme.Emerald500
import com.privasiku.presentation.theme.Emerald900
import com.privasiku.presentation.theme.Indigo500
import com.privasiku.presentation.theme.PureWhite
import com.privasiku.presentation.theme.Slate300
import com.privasiku.presentation.theme.Slate400
import com.privasiku.presentation.theme.Slate700
import com.privasiku.presentation.theme.Slate800
import com.privasiku.presentation.theme.Slate900

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun DataBreachScreen(
    viewModel: DataBreachViewModel
) {
    val uiState by viewModel.uiState.collectAsState()
    val scrollState = rememberScrollState()
    val focusManager = LocalFocusManager.current
    var isPasswordHidden by remember { mutableStateOf(true) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Slate900)
            .verticalScroll(scrollState)
            .padding(horizontal = 20.dp, vertical = 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Title
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.Start
        ) {
            Column {
                Text(
                    text = "Audit Kebocoran Data",
                    fontSize = 24.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = PureWhite
                )
                Text(
                    text = "Inspeksi kredensial bocor via Kriptografi k-Anonymity",
                    fontSize = 12.sp,
                    color = Slate400
                )
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        // Explanatory Banner: Visualizing k-Anonymity Cryptography Flow
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .background(Slate800)
                .border(1.dp, Cyan500.copy(alpha = 0.4f), RoundedCornerShape(16.dp))
                .padding(16.dp)
        ) {
            Column {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(32.dp)
                            .clip(CircleShape)
                            .background(Cyan500.copy(alpha = 0.2f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.EnhancedEncryption,
                            contentDescription = null,
                            tint = Cyan500,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = "Bagaimana Privasi Anda Terlindungi?",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = PureWhite
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))

                Text(
                    text = "PrivasiKu menggunakan prinsip k-Anonymity: Kata sandi atau email Anda di-hash menggunakan SHA-1 secara lokal. " +
                            "Hanya 5 karakter awalan (prefix) yang dikirim ke server. Sisa 35 karakter (suffix) dicocokkan di memori ponsel. " +
                            "Data asli Anda TIDAK PERNAH meninggalkan perangkat atau ditulis ke disk.",
                    fontSize = 12.sp,
                    color = Slate300,
                    lineHeight = 17.sp
                )
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        // Tabs: Kata Sandi vs Email / Teks
        TabRow(
            selectedTabIndex = if (uiState.queryType == QueryType.PASSWORD) 0 else 1,
            containerColor = Slate800,
            contentColor = PureWhite,
            indicator = { tabPositions ->
                val index = if (uiState.queryType == QueryType.PASSWORD) 0 else 1
                TabRowDefaults.Indicator(
                    modifier = Modifier.tabIndicatorOffset(tabPositions[index]),
                    color = Cyan500,
                    height = 3.dp
                )
            },
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
        ) {
            Tab(
                selected = uiState.queryType == QueryType.PASSWORD,
                onClick = { viewModel.setQueryType(QueryType.PASSWORD) },
                text = {
                    Text(
                        text = "Uji Kata Sandi",
                        fontWeight = if (uiState.queryType == QueryType.PASSWORD) FontWeight.Bold else FontWeight.Normal,
                        fontSize = 13.sp
                    )
                }
            )
            Tab(
                selected = uiState.queryType == QueryType.EMAIL,
                onClick = { viewModel.setQueryType(QueryType.EMAIL) },
                text = {
                    Text(
                        text = "Uji Teks / Identitas",
                        fontWeight = if (uiState.queryType == QueryType.EMAIL) FontWeight.Bold else FontWeight.Normal,
                        fontSize = 13.sp
                    )
                }
            )
        }

        Spacer(modifier = Modifier.height(18.dp))

        // Input Field
        OutlinedTextField(
            value = uiState.inputQuery,
            onValueChange = { viewModel.onInputChanged(it) },
            modifier = Modifier.fillMaxWidth(),
            label = {
                Text(
                    text = if (uiState.queryType == QueryType.PASSWORD) "Masukkan Kata Sandi untuk Diuji" else "Masukkan Alamat Email / Nama Pengguna",
                    color = Slate400,
                    fontSize = 13.sp
                )
            },
            singleLine = true,
            visualTransformation = if (uiState.queryType == QueryType.PASSWORD && isPasswordHidden) {
                PasswordVisualTransformation()
            } else {
                VisualTransformation.None
            },
            keyboardOptions = KeyboardOptions(
                keyboardType = if (uiState.queryType == QueryType.PASSWORD) KeyboardType.Password else KeyboardType.Email,
                imeAction = ImeAction.Search
            ),
            keyboardActions = KeyboardActions(
                onSearch = {
                    focusManager.clearFocus()
                    viewModel.checkCurrentBreach()
                }
            ),
            leadingIcon = {
                Icon(
                    imageVector = Icons.Default.Lock,
                    contentDescription = null,
                    tint = Cyan500
                )
            },
            trailingIcon = {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    if (uiState.inputQuery.isNotEmpty()) {
                        IconButton(onClick = { viewModel.clearInput() }) {
                            Icon(
                                imageVector = Icons.Default.Clear,
                                contentDescription = "Hapus",
                                tint = Slate400
                            )
                        }
                    }
                    if (uiState.queryType == QueryType.PASSWORD) {
                        IconButton(onClick = { isPasswordHidden = !isPasswordHidden }) {
                            Icon(
                                imageVector = if (isPasswordHidden) Icons.Default.Visibility else Icons.Default.VisibilityOff,
                                contentDescription = "Tampilkan Sandi",
                                tint = Slate400
                            )
                        }
                    }
                }
            },
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = Cyan500,
                unfocusedBorderColor = Slate700,
                focusedContainerColor = Slate800,
                unfocusedContainerColor = Slate800,
                focusedTextColor = PureWhite,
                unfocusedTextColor = PureWhite
            ),
            shape = RoundedCornerShape(14.dp)
        )

        // Real-Time Local Cryptographic Flow Visualizer
        if (uiState.localSha1Preview.isNotEmpty()) {
            Spacer(modifier = Modifier.height(14.dp))
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(Slate800)
                    .border(1.dp, Slate700, RoundedCornerShape(12.dp))
                    .padding(14.dp)
            ) {
                Text(
                    text = "Pipeline Kriptografi Memori Volatil:",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = Slate400
                )
                Spacer(modifier = Modifier.height(8.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Prefix Card
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(Cyan500.copy(alpha = 0.2f))
                            .border(1.dp, Cyan500, RoundedCornerShape(8.dp))
                            .padding(horizontal = 8.dp, vertical = 6.dp)
                    ) {
                        Column {
                            Text(
                                text = "Prefix (Terkirim via TLS)",
                                fontSize = 9.sp,
                                color = Cyan500,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = uiState.prefixPreview,
                                fontSize = 14.sp,
                                fontFamily = FontFamily.Monospace,
                                fontWeight = FontWeight.ExtraBold,
                                color = PureWhite
                            )
                        }
                    }

                    Spacer(modifier = Modifier.width(8.dp))

                    // Suffix Card (Masked)
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(8.dp))
                            .background(Slate900)
                            .border(1.dp, Slate700, RoundedCornerShape(8.dp))
                            .padding(horizontal = 8.dp, vertical = 6.dp)
                    ) {
                        Column {
                            Text(
                                text = "Suffix (Tetap di RAM HP)",
                                fontSize = 9.sp,
                                color = Emerald500,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = uiState.suffixPreview,
                                fontSize = 12.sp,
                                fontFamily = FontFamily.Monospace,
                                color = Slate300
                            )
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(18.dp))

        // CTA Check Button
        Button(
            onClick = {
                focusManager.clearFocus()
                viewModel.checkCurrentBreach()
            },
            enabled = !uiState.isChecking && uiState.inputQuery.isNotBlank(),
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp),
            shape = RoundedCornerShape(14.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = Cyan500,
                disabledContainerColor = Slate800
            )
        ) {
            if (uiState.isChecking) {
                CircularProgressIndicator(
                    modifier = Modifier.size(20.dp),
                    color = Slate900,
                    strokeWidth = 2.dp
                )
                Spacer(modifier = Modifier.width(10.dp))
                Text(
                    text = "Mencocokkan Hash k-Anonymity...",
                    color = Slate900,
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp
                )
            } else {
                Icon(
                    imageVector = Icons.Default.Security,
                    contentDescription = null,
                    tint = Slate900,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Audit Kebocoran (Zero-Knowledge)",
                    color = Slate900,
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp
                )
            }
        }

        // Error message if any
        if (uiState.errorMessage != null) {
            Spacer(modifier = Modifier.height(14.dp))
            Text(
                text = uiState.errorMessage!!,
                color = Crimson400,
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold
            )
        }

        // Breach Results Presentation
        AnimatedVisibility(
            visible = uiState.checkResult != null,
            enter = fadeIn() + slideInVertically()
        ) {
            val result = uiState.checkResult
            if (result != null) {
                Spacer(modifier = Modifier.height(24.dp))

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(if (result.isPwned) Crimson900.copy(alpha = 0.35f) else Emerald900.copy(alpha = 0.35f))
                        .border(
                            1.dp,
                            if (result.isPwned) Crimson500 else Emerald500,
                            RoundedCornerShape(16.dp)
                        )
                        .padding(18.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(CircleShape)
                                .background(if (result.isPwned) Crimson500.copy(alpha = 0.2f) else Emerald500.copy(alpha = 0.2f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = if (result.isPwned) Icons.Default.Warning else Icons.Default.CheckCircle,
                                contentDescription = null,
                                tint = if (result.isPwned) Crimson400 else Emerald400,
                                modifier = Modifier.size(24.dp)
                            )
                        }

                        Spacer(modifier = Modifier.width(12.dp))

                        Column {
                            Text(
                                text = if (result.isPwned) "KREDENSIAL BOCOR!" else "Kredensial Aman",
                                fontSize = 17.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = if (result.isPwned) Crimson400 else Emerald400
                            )
                            Text(
                                text = if (result.isPwned) {
                                    "Ditemukan ${result.breachCount} kali dalam pangkalan data bocor publik"
                                } else {
                                    "0 kecocokan ditemukan dalam pangkalan data publik global"
                                },
                                fontSize = 12.sp,
                                color = PureWhite
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    // Compromised categories
                    Text(
                        text = "Kategori Paparan:",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = Slate300
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        for (cat in result.compromisedCategories) {
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(Slate800)
                                    .padding(horizontal = 8.dp, vertical = 4.dp)
                            ) {
                                Text(
                                    text = cat,
                                    fontSize = 11.sp,
                                    color = PureWhite
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    // Educational remediation under UU PDP
                    Text(
                        text = result.educationalAdvice,
                        fontSize = 12.sp,
                        color = Slate300,
                        lineHeight = 17.sp
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(28.dp))
    }
}
