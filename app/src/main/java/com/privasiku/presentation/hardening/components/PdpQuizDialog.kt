package com.privasiku.presentation.hardening.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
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
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.School
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.privasiku.core.model.PdpQuizSummary
import com.privasiku.core.model.QuizQuestion
import com.privasiku.presentation.theme.Amber500
import com.privasiku.presentation.theme.Crimson500
import com.privasiku.presentation.theme.Cyan500
import com.privasiku.presentation.theme.Emerald500
import com.privasiku.presentation.theme.PureWhite
import com.privasiku.presentation.theme.Slate300
import com.privasiku.presentation.theme.Slate400
import com.privasiku.presentation.theme.Slate700
import com.privasiku.presentation.theme.Slate800
import com.privasiku.presentation.theme.Slate900

@Composable
fun PdpQuizDialog(
    questions: List<QuizQuestion>,
    currentIndex: Int,
    userAnswers: Map<Int, Int>,
    isPostTest: Boolean,
    latestSummary: PdpQuizSummary?,
    preTestScore: Int?,
    onSelectAnswer: (questionId: Int, optionIndex: Int) -> Unit,
    onNext: () -> Unit,
    onPrevious: () -> Unit,
    onSubmit: () -> Unit,
    onDismiss: () -> Unit
) {
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth(0.94f)
                .clip(RoundedCornerShape(20.dp)),
            color = Slate800,
            border = androidx.compose.foundation.BorderStroke(1.dp, Slate700)
        ) {
            val scrollState = rememberScrollState()

            Column(
                modifier = Modifier
                    .padding(20.dp)
                    .verticalScroll(scrollState)
            ) {
                // Header Row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(32.dp)
                                .clip(CircleShape)
                                .background(Cyan500.copy(alpha = 0.2f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.School,
                                contentDescription = null,
                                tint = Cyan500,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = if (isPostTest) "Kuis Evaluasi (Post-Test)" else "Kuis Pemahaman Awal (Pre-Test)",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            color = PureWhite
                        )
                    }

                    IconButton(onClick = onDismiss) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "Tutup",
                            tint = Slate400
                        )
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                if (latestSummary != null) {
                    // Summary Result View
                    QuizResultSummaryView(
                        summary = latestSummary,
                        preTestScore = preTestScore,
                        questions = questions,
                        userAnswers = userAnswers,
                        onClose = onDismiss
                    )
                } else if (questions.isNotEmpty()) {
                    // Question Pager View
                    val currentQuestion = questions[currentIndex]
                    val answeredOption = userAnswers[currentQuestion.id]

                    // Progress indicator
                    LinearProgressIndicator(
                        progress = { (currentIndex + 1) / questions.size.toFloat() },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(6.dp)
                            .clip(RoundedCornerShape(3.dp)),
                        color = Cyan500,
                        trackColor = Slate700,
                        strokeCap = StrokeCap.Round
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    Text(
                        text = "Pertanyaan ${currentIndex + 1} dari ${questions.size}",
                        fontSize = 12.sp,
                        color = Slate400,
                        fontWeight = FontWeight.Medium
                    )

                    Spacer(modifier = Modifier.height(14.dp))

                    Text(
                        text = currentQuestion.question,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = PureWhite,
                        lineHeight = 22.sp
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    // Options List
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        currentQuestion.options.forEachIndexed { index, optionText ->
                            val isSelected = answeredOption == index
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(if (isSelected) Cyan500.copy(alpha = 0.15f) else Slate900)
                                    .border(
                                        1.dp,
                                        if (isSelected) Cyan500 else Slate700,
                                        RoundedCornerShape(12.dp)
                                    )
                                    .clickable { onSelectAnswer(currentQuestion.id, index) }
                                    .padding(14.dp)
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Box(
                                        modifier = Modifier
                                            .size(20.dp)
                                            .clip(CircleShape)
                                            .background(if (isSelected) Cyan500 else Slate700),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        if (isSelected) {
                                            Icon(
                                                imageVector = Icons.Default.Check,
                                                contentDescription = null,
                                                tint = Slate900,
                                                modifier = Modifier.size(14.dp)
                                            )
                                        }
                                    }
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Text(
                                        text = optionText,
                                        fontSize = 13.sp,
                                        color = if (isSelected) PureWhite else Slate300,
                                        lineHeight = 18.sp
                                    )
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(24.dp))

                    // Navigation buttons
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        if (currentIndex > 0) {
                            Button(
                                onClick = onPrevious,
                                shape = RoundedCornerShape(10.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = Slate700)
                            ) {
                                Text(text = "Sebelumnya", color = PureWhite)
                            }
                        } else {
                            Spacer(modifier = Modifier.width(10.dp))
                        }

                        if (currentIndex < questions.size - 1) {
                            Button(
                                onClick = onNext,
                                shape = RoundedCornerShape(10.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = Cyan500)
                            ) {
                                Text(text = "Selanjutnya", color = Slate900, fontWeight = FontWeight.Bold)
                            }
                        } else {
                            val allAnswered = userAnswers.size == questions.size
                            Button(
                                onClick = onSubmit,
                                enabled = allAnswered,
                                shape = RoundedCornerShape(10.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = Emerald500,
                                    disabledContainerColor = Slate700
                                )
                            ) {
                                Text(
                                    text = "Selesaikan Kuis",
                                    color = if (allAnswered) Slate900 else Slate400,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun QuizResultSummaryView(
    summary: PdpQuizSummary,
    preTestScore: Int?,
    questions: List<QuizQuestion>,
    userAnswers: Map<Int, Int>,
    onClose: () -> Unit
) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        val scoreColor = when {
            summary.scorePercentage >= 80 -> Emerald500
            summary.scorePercentage >= 60 -> Amber500
            else -> Crimson500
        }

        Text(
            text = "${summary.scorePercentage}%",
            fontSize = 46.sp,
            fontWeight = FontWeight.ExtraBold,
            color = scoreColor
        )
        Text(
            text = "${summary.correctAnswers} dari ${summary.totalQuestions} Benar",
            fontSize = 13.sp,
            color = Slate300
        )

        // Delta improvement metric if Post-Test
        if (summary.isPostTest && preTestScore != null) {
            Spacer(modifier = Modifier.height(10.dp))
            val delta = summary.scorePercentage - preTestScore
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .background(if (delta >= 0) Emerald500.copy(alpha = 0.2f) else Crimson500.copy(alpha = 0.2f))
                    .padding(horizontal = 12.dp, vertical = 6.dp)
            ) {
                Text(
                    text = if (delta >= 0) "Peningkatan Literasi: +$delta%" else "Perubahan: $delta%",
                    color = if (delta >= 0) Emerald500 else Crimson500,
                    fontWeight = FontWeight.Bold,
                    fontSize = 12.sp
                )
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        // Question Explanations List
        Text(
            text = "Pembahasan Kunci Jawaban:",
            fontSize = 14.sp,
            fontWeight = FontWeight.Bold,
            color = PureWhite,
            modifier = Modifier.align(Alignment.Start)
        )
        Spacer(modifier = Modifier.height(10.dp))

        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            for (q in questions) {
                val userChoice = userAnswers[q.id]
                val isCorrect = userChoice == q.correctIndex

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .background(Slate900)
                        .border(
                            1.dp,
                            if (isCorrect) Emerald500.copy(alpha = 0.5f) else Crimson500.copy(alpha = 0.5f),
                            RoundedCornerShape(10.dp)
                        )
                        .padding(12.dp)
                ) {
                    Column {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = if (isCorrect) "✓ Benar" else "✗ Keliru",
                                color = if (isCorrect) Emerald500 else Crimson500,
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.sp
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Soal ${q.id}",
                                fontSize = 12.sp,
                                color = Slate400
                            )
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = q.question,
                            fontSize = 12.sp,
                            color = PureWhite,
                            fontWeight = FontWeight.Medium
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "Penjelasan: ${q.explanation}",
                            fontSize = 11.sp,
                            color = Slate300,
                            lineHeight = 15.sp
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        Button(
            onClick = onClose,
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(10.dp),
            colors = ButtonDefaults.buttonColors(containerColor = Cyan500)
        ) {
            Text(text = "Selesai", color = Slate900, fontWeight = FontWeight.Bold)
        }
    }
}
