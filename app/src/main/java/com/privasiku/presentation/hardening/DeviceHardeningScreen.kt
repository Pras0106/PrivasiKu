package com.privasiku.presentation.hardening

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowForward
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.privasiku.core.model.HardeningCheckItem
import com.privasiku.presentation.hardening.components.PdpEducationCard
import com.privasiku.presentation.hardening.components.PdpQuizDialog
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

@Composable
fun DeviceHardeningScreen(
    viewModel: DeviceHardeningViewModel
) {
    val uiState by viewModel.uiState.collectAsState()
    val scrollState = rememberScrollState()
    val context = LocalContext.current

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Slate900)
            .verticalScroll(scrollState)
            .padding(horizontal = 20.dp, vertical = 24.dp)
    ) {
        // Header
        Text(
            text = "Hardening OS & UU PDP",
            fontSize = 24.sp,
            fontWeight = FontWeight.ExtraBold,
            color = PureWhite
        )
        Text(
            text = "Audit integritas firmware, sandbox, dan edukasi hukum privasi",
            fontSize = 12.sp,
            color = Slate400
        )

        Spacer(modifier = Modifier.height(20.dp))

        // System Hardening Checklist Header
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(
                text = "Pemeriksaan Keamanan Firmware & OS",
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                color = PureWhite
            )

            val hardeningScore = uiState.hardeningStatus?.overallHardeningScore ?: 100
            val scoreColor = when {
                hardeningScore >= 80 -> Emerald500
                hardeningScore >= 50 -> Amber500
                else -> Crimson500
            }

            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = "Skor Integritas: ",
                    fontSize = 13.sp,
                    color = Slate400
                )
                Text(
                    text = "$hardeningScore / 100",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = scoreColor
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Checklist Items
        if (uiState.isLoading) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(140.dp),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator(color = Cyan500)
            }
        } else if (uiState.hardeningStatus != null) {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                for (check in uiState.hardeningStatus!!.checks) {
                    HardeningCheckCard(
                        check = check,
                        onRemediate = {
                            viewModel.openRemediationSetting(context, check.remediationActionIntent)
                        }
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(28.dp))

        // UU PDP Literacy Pre/Post Assessment Section
        Text(
            text = "Evaluasi Pemahaman Privasi (UU PDP)",
            fontSize = 16.sp,
            fontWeight = FontWeight.Bold,
            color = PureWhite
        )
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = "Uji tingkat literasi Anda sebelum dan sesudah menggunakan PrivasiKu untuk mengukur peningkatan kesadaran keamanan digital.",
            fontSize = 12.sp,
            color = Slate400,
            lineHeight = 17.sp
        )

        Spacer(modifier = Modifier.height(14.dp))

        // Pre/Post Quiz Status Cards
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Pre-Test Card
            val preScore = uiState.preTestRecord?.scorePercentage
            Surface(
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(14.dp))
                    .clickable { viewModel.openQuizDialog(isPostTest = false) },
                color = Slate800,
                border = androidx.compose.foundation.BorderStroke(1.dp, Slate700),
                shape = RoundedCornerShape(14.dp)
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Text(
                        text = "1. Pre-Test",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = Cyan500
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = if (preScore != null) "$preScore%" else "Belum Diikuti",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = PureWhite
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = if (preScore != null) "Ulangi Pre-Test" else "Mulai Tes Awal",
                        fontSize = 11.sp,
                        color = Slate400
                    )
                }
            }

            // Post-Test Card
            val postScore = uiState.postTestRecord?.scorePercentage
            Surface(
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(14.dp))
                    .clickable { viewModel.openQuizDialog(isPostTest = true) },
                color = Slate800,
                border = androidx.compose.foundation.BorderStroke(1.dp, Slate700),
                shape = RoundedCornerShape(14.dp)
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Text(
                        text = "2. Post-Test",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = Emerald500
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = if (postScore != null) "$postScore%" else "Tersedia",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = PureWhite
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = if (postScore != null && preScore != null) {
                            val d = postScore - preScore
                            if (d >= 0) "+$d% Skor Meningkat!" else "$d%"
                        } else {
                            "Uji Peningkatan"
                        },
                        fontSize = 11.sp,
                        color = if (postScore != null && preScore != null && postScore > preScore) Emerald500 else Slate400,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(28.dp))

        // UU PDP Literacy Modules (Accordion List)
        Text(
            text = "Modul Edukasi UU PDP No. 27/2022",
            fontSize = 16.sp,
            fontWeight = FontWeight.Bold,
            color = PureWhite
        )
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = "Pelajari hak-hak fundamental Anda sebagai Subjek Data Pribadi:",
            fontSize = 12.sp,
            color = Slate400
        )

        Spacer(modifier = Modifier.height(14.dp))

        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            for (article in uiState.pdpArticles) {
                PdpEducationCard(article = article)
            }
        }

        Spacer(modifier = Modifier.height(30.dp))
    }

    // Interactive Quiz Modal Dialog
    if (uiState.isQuizDialogOpen) {
        PdpQuizDialog(
            questions = uiState.quizQuestions,
            currentIndex = uiState.currentQuestionIndex,
            userAnswers = uiState.userQuizAnswers,
            isPostTest = uiState.isPostTestMode,
            latestSummary = uiState.latestQuizSummary,
            preTestScore = uiState.preTestRecord?.scorePercentage,
            onSelectAnswer = { qId, optIdx -> viewModel.selectQuizAnswer(qId, optIdx) },
            onNext = { viewModel.nextQuizQuestion() },
            onPrevious = { viewModel.previousQuizQuestion() },
            onSubmit = { viewModel.submitQuiz() },
            onDismiss = { viewModel.closeQuizDialog() }
        )
    }
}

@Composable
fun HardeningCheckCard(
    check: HardeningCheckItem,
    onRemediate: () -> Unit
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        color = Slate800,
        shape = RoundedCornerShape(14.dp),
        border = androidx.compose.foundation.BorderStroke(1.dp, Slate700)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .clip(CircleShape)
                        .background(
                            if (check.isSecure) Emerald500.copy(alpha = 0.2f) else Crimson500.copy(alpha = 0.2f)
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = if (check.isSecure) Icons.Default.Check else Icons.Default.Close,
                        contentDescription = null,
                        tint = if (check.isSecure) Emerald400 else Crimson400,
                        modifier = Modifier.size(18.dp)
                    )
                }

                Spacer(modifier = Modifier.width(12.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = check.title,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = PureWhite
                    )
                    Text(
                        text = if (check.isSecure) "Status Aman (0 Poin Penalti)" else "Terdeteksi Rentan (${check.riskPenalty.toInt()} Poin Penalti)",
                        fontSize = 11.sp,
                        color = if (check.isSecure) Emerald400 else Crimson400,
                        fontWeight = FontWeight.Medium
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            Text(
                text = check.description,
                fontSize = 12.sp,
                color = Slate300,
                lineHeight = 17.sp
            )

            if (!check.isSecure) {
                Spacer(modifier = Modifier.height(12.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(8.dp))
                        .background(Slate900)
                        .clickable(onClick = onRemediate)
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = check.remediationHint,
                        fontSize = 11.sp,
                        color = Cyan500,
                        modifier = Modifier.weight(1f)
                    )
                    Icon(
                        imageVector = Icons.Default.ArrowForward,
                        contentDescription = null,
                        tint = Cyan500,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }
        }
    }
}
