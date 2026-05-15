package com.example.nammakathey1.ui.screens

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.nammakathey1.ui.viewmodel.QuizViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun QuizScreen(
    heroId: String,
    isKannada: Boolean,
    onDone: () -> Unit,
    vm: QuizViewModel = viewModel()
) {
    LaunchedEffect(heroId) { vm.load(heroId, isKannada) }
    val state by vm.state.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(if (isKannada) "🎯 ರಸಪ್ರಶ್ನೆ" else "🎯 Hero Quiz", fontWeight = FontWeight.Bold) },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Color(0xFFFF6B35),
                    titleContentColor = Color.White
                )
            )
        }
    ) { padding ->
        if (state.finished) {
            ResultScreen(
                score = state.score,
                total = state.hero?.quiz?.size ?: 0,
                badgeEmoji = state.hero?.badge?.emoji ?: "🏅",
                badgeName = if (isKannada) state.hero?.badge?.nameKn ?: "" else state.hero?.badge?.name ?: "",
                onDone = onDone
            )
        } else {
            val question = state.currentQuestion ?: return@Scaffold
            val options = if (isKannada) question.optionsKn else question.options
            val questionText = if (isKannada) question.questionKn else question.question

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                LinearProgressIndicator(
                    progress = { (state.currentIndex + 1).toFloat() / (state.hero?.quiz?.size ?: 1) },
                    modifier = Modifier.fillMaxWidth().height(8.dp).clip(RoundedCornerShape(4.dp)),
                    color = Color(0xFFFF6B35),
                    trackColor = MaterialTheme.colorScheme.surfaceVariant
                )

                Spacer(Modifier.height(8.dp))
                Text(
                    "${if (isKannada) "ಪ್ರಶ್ನೆ" else "Question"} ${state.currentIndex + 1}/${state.hero?.quiz?.size ?: 0}",
                    fontSize = 13.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Spacer(Modifier.height(24.dp))

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    elevation = CardDefaults.cardElevation(4.dp),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFFFFF9F0))
                ) {
                    Text(
                        text = questionText,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.SemiBold,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(24.dp),
                        color = Color(0xFF3E2723)
                    )
                }

                Spacer(Modifier.height(24.dp))

                options.forEachIndexed { index, option ->
                    OptionButton(
                        text = option,
                        index = index,
                        selectedAnswer = state.selectedAnswer,
                        correctAnswer = question.answerIndex,
                        onClick = { vm.selectAnswer(index) }
                    )
                    Spacer(Modifier.height(12.dp))
                }

                Spacer(Modifier.weight(1f))

                if (state.selectedAnswer != null) {
                    Button(
                        onClick = { vm.nextQuestion() },
                        modifier = Modifier.fillMaxWidth().height(56.dp),
                        shape = RoundedCornerShape(16.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFFF6B35))
                    ) {
                        val isLast = state.currentIndex == (state.hero?.quiz?.size ?: 1) - 1
                        Text(
                            if (isLast) (if (isKannada) "ಫಲಿತಾಂಶ ನೋಡಿ" else "See Result")
                            else (if (isKannada) "ಮುಂದಿನ ಪ್ರಶ್ನೆ" else "Next Question"),
                            fontSize = 16.sp, fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun OptionButton(
    text: String,
    index: Int,
    selectedAnswer: Int?,
    correctAnswer: Int,
    onClick: () -> Unit
) {
    val bgColor by animateColorAsState(
        targetValue = when {
            selectedAnswer == null -> MaterialTheme.colorScheme.surface
            index == correctAnswer -> Color(0xFF4CAF50)
            index == selectedAnswer -> Color(0xFFF44336)
            else -> MaterialTheme.colorScheme.surface
        },
        label = "option_color"
    )
    val borderColor = when {
        selectedAnswer == null -> MaterialTheme.colorScheme.outline
        index == correctAnswer -> Color(0xFF4CAF50)
        index == selectedAnswer -> Color(0xFFF44336)
        else -> MaterialTheme.colorScheme.outlineVariant
    }
    val textColor = if (selectedAnswer != null && (index == correctAnswer || index == selectedAnswer))
        Color.White else MaterialTheme.colorScheme.onSurface

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(bgColor)
            .border(2.dp, borderColor, RoundedCornerShape(14.dp))
            .clickable(enabled = selectedAnswer == null, onClick = onClick)
            .padding(16.dp)
    ) {
        Text(text, fontSize = 15.sp, color = textColor, fontWeight = FontWeight.Medium)
    }
}

@Composable
private fun ResultScreen(score: Int, total: Int, badgeEmoji: String, badgeName: String, onDone: () -> Unit) {
    Column(
        modifier = Modifier.fillMaxSize().padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(if (score == total) "🎉" else if (score >= total / 2) "👍" else "💪", fontSize = 72.sp)
        Spacer(Modifier.height(16.dp))
        Text("$score / $total", fontSize = 48.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
        Text(
            when {
                score == total -> "Perfect Score!"
                score >= total / 2 -> "Well Done!"
                else -> "Keep Learning!"
            },
            fontSize = 22.sp, fontWeight = FontWeight.SemiBold
        )

        Spacer(Modifier.height(32.dp))

        Card(
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = Color(0xFFFFF9C4)),
            elevation = CardDefaults.cardElevation(4.dp)
        ) {
            Column(
                modifier = Modifier.padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text("🏅 Badge Earned!", fontSize = 14.sp, color = Color(0xFF795548))
                Spacer(Modifier.height(8.dp))
                Text(badgeEmoji, fontSize = 48.sp)
                Text(badgeName, fontSize = 16.sp, fontWeight = FontWeight.Bold, color = Color(0xFF4E342E))
            }
        }

        Spacer(Modifier.height(32.dp))
        Button(
            onClick = onDone,
            modifier = Modifier.fillMaxWidth().height(56.dp),
            shape = RoundedCornerShape(16.dp),
            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
        ) {
            Text("Back to Home", fontSize = 16.sp, fontWeight = FontWeight.Bold)
        }
    }
}
