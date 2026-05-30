package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowForward
import androidx.compose.material.icons.filled.Cancel
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.KeyboardArrowLeft
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.components.ComicButton
import com.example.ui.components.ComicCard
import com.example.ui.components.ComicProgressBar
import com.example.ui.components.LevelBadge
import com.example.ui.viewmodel.VocaViewModel

@Composable
fun TestScreen(
    viewModel: VocaViewModel,
    onBackToHomeClicked: () -> Unit,
    modifier: Modifier = Modifier
) {
    val quizState by viewModel.quizState.collectAsState()
    var showScoreCard by remember { mutableStateOf(false) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(start = 16.dp, end = 16.dp, bottom = 16.dp, top = 32.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // App header bar
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .clickable { 
                        if (quizState.totalCount > 0) {
                            showScoreCard = true
                        } else {
                            viewModel.finishQuiz()
                            onBackToHomeClicked() 
                        }
                    }
                    .testTag("exit_test_button")
            ) {
                Icon(
                    imageVector = Icons.Default.KeyboardArrowLeft,
                    contentDescription = "Testten Çık",
                    modifier = Modifier.size(28.dp)
                )
                Text(
                    text = "Testi Sonlandır",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
            }
            
            if (quizState.isRunning && quizState.questions.isNotEmpty() && !showScoreCard) {
                val currentQIndex = quizState.currentIndex
                Box(
                    modifier = Modifier
                        .background(MaterialTheme.colorScheme.onBackground, RoundedCornerShape(8.dp))
                        .padding(horizontal = 10.dp, vertical = 6.dp)
                ) {
                    Text(
                        text = "Soru: ${currentQIndex + 1}",
                        color = MaterialTheme.colorScheme.background,
                        fontWeight = FontWeight.ExtraBold,
                        style = MaterialTheme.typography.labelLarge
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(4.dp))

        // Deciding screen display stages
        if (!quizState.isRunning || quizState.questions.isEmpty()) {
            // Not running - Fallback screen
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .border(2.5.dp, MaterialTheme.colorScheme.onBackground, RoundedCornerShape(16.dp))
                    .background(MaterialTheme.colorScheme.surface)
                    .padding(24.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = "Aktif bir test bulunmuyor 🤷‍♂️",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.ExtraBold,
                        textAlign = TextAlign.Center
                    )
                    Text(
                        text = "Ana sayfaya dönüp seviyelerinizi seçin ve 'Teste Başla' butonuna basın.",
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.secondary,
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    ComicButton(
                        text = "Ana Sayfaya Dön",
                        onClick = onBackToHomeClicked
                    )
                }
            }
        } else {
            if (showScoreCard) {
                // QUIZ SCORECARD SCREEN
                QuizScorecard(
                    correctCount = quizState.correctCount,
                    totalCount = quizState.totalCount,
                    onFinishClicked = {
                        showScoreCard = false
                        viewModel.finishQuiz()
                        onBackToHomeClicked()
                    }
                )
            } else {
                // ACTIVE QUESTION VIEW
                val currentQuestion = quizState.questions[quizState.currentIndex]
                val selectedIndex = quizState.selectedOptionIndex
                val isAnswered = quizState.isShowingAnswer

                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    // Question bubble / Board
                    ComicCard(
                        backgroundColor = MaterialTheme.colorScheme.surface,
                        elevation = 6.dp,
                        modifier = Modifier.weight(0.4f)
                    ) {
                        Column(
                            modifier = Modifier.fillMaxSize(),
                            verticalArrangement = Arrangement.Center,
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            LevelBadge(level = currentQuestion.word.level)
                            Spacer(modifier = Modifier.height(14.dp))
                            Text(
                                text = currentQuestion.word.english,
                                style = MaterialTheme.typography.displayLarge,
                                fontWeight = FontWeight.ExtraBold,
                                textAlign = TextAlign.Center
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = "kelimesinin Türkçe karşılığı hangisidir?",
                                style = MaterialTheme.typography.bodyLarge,
                                color = MaterialTheme.colorScheme.secondary,
                                textAlign = TextAlign.Center
                            )
                        }
                    }

                    // 4 Multiple choices options
                    Column(
                        modifier = Modifier.weight(0.6f),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        currentQuestion.options.forEachIndexed { optIndex, optionText ->
                            val isThisSelected = selectedIndex == optIndex
                            val isCorrectIdx = optIndex == currentQuestion.correctIndex

                            // Determine Comic border background colors after selection
                            val choiceBgColor = when {
                                !isAnswered -> MaterialTheme.colorScheme.surface
                                isCorrectIdx -> Color(0xFF86EFAC) // Green for correct answer card
                                isThisSelected && !isCorrectIdx -> Color(0xFFFCA5A5) // Red for selected wrong card
                                else -> MaterialTheme.colorScheme.surface.copy(alpha = 0.5f) // Muted others
                            }

                            val choiceBorderColor = when {
                                !isAnswered -> MaterialTheme.colorScheme.onBackground
                                isCorrectIdx || (isThisSelected && !isCorrectIdx) -> Color.Black
                                else -> MaterialTheme.colorScheme.onBackground.copy(alpha = 0.3f)
                            }

                            ComicCard(
                                backgroundColor = choiceBgColor,
                                borderColor = choiceBorderColor,
                                onClick = {
                                    if (!isAnswered) {
                                        viewModel.selectQuizOption(optIndex)
                                    }
                                },
                                elevation = if (isAnswered) 2.dp else 4.dp,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("quiz_choice_$optIndex")
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = optionText,
                                        style = MaterialTheme.typography.titleLarge,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = if (isAnswered && (isCorrectIdx || (isThisSelected && !isCorrectIdx))) Color.Black else MaterialTheme.colorScheme.onBackground
                                    )

                                    // Hand-drawn checkmark/cancel icon inside choice card
                                    if (isAnswered) {
                                        when {
                                            isCorrectIdx -> {
                                                Icon(
                                                    imageVector = Icons.Default.CheckCircle,
                                                    contentDescription = "Doğru Seçek",
                                                    tint = Color.Black
                                                )
                                            }
                                            isThisSelected && !isCorrectIdx -> {
                                                Icon(
                                                    imageVector = Icons.Default.Cancel,
                                                    contentDescription = "Yanlış Seçenek",
                                                    tint = Color.Black
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                // BOTTOM ACTION AREA OR "NEXT QUESTION" BUTTON
                // "Sonraki Soru" button is shown only after an answer is clicked!
                // This lets users study the answer.
                AnimatedVisibility(
                    visible = isAnswered,
                    enter = slideInVertically(initialOffsetY = { it }) + fadeIn(),
                    exit = slideOutVertically(targetOffsetY = { it }) + fadeOut()
                ) {
                    ComicButton(
                        text = "Sonraki Soru ➡️",
                        containerColor = MaterialTheme.colorScheme.onBackground,
                        contentColor = MaterialTheme.colorScheme.background,
                        onClick = {
                            viewModel.nextQuizQuestion()
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 8.dp)
                            .testTag("next_question_button")
                    )
                }
            }
        }
    }
}

@Composable
fun QuizScorecard(
    correctCount: Int,
    totalCount: Int,
    onFinishClicked: () -> Unit
) {
    val scorePercent = if (totalCount > 0) (correctCount.toFloat() / totalCount.toFloat() * 100).toInt() else 0
    
    val feedbackTitle = when {
        scorePercent >= 80 -> "Harika İş! 🎉"
        scorePercent >= 50 -> "Süper Gelişme! 🔥"
        else -> "Bol Sıkı Çalış! 📖"
    }

    val feedbackSubtext = when {
        scorePercent >= 80 -> "Kelimeleri harika ezberlediniz. Böyle devam ederek dilinizi zirveye taşıyın!"
        scorePercent >= 50 -> "İyi performans! Hatalarınızı kelime kartları ekranından pekiştirerek çözeceksiniz."
        else -> "Hiç pes etmeyin! Günlük kartları inceleyip tekrar testlere katılın, başaracaksınız!"
    }

    val feedbackBgColor = when {
        scorePercent >= 80 -> Color(0xFF86EFAC)
        scorePercent >= 50 -> Color(0xFFFDE047)
        else -> Color(0xFFFCA5A5)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(vertical = 16.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        ComicCard(
            backgroundColor = feedbackBgColor,
            elevation = 6.dp,
            modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp)
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(16.dp),
                modifier = Modifier.padding(12.dp)
            ) {
                Text(
                    text = feedbackTitle,
                    style = MaterialTheme.typography.displayMedium,
                    fontWeight = FontWeight.ExtraBold,
                    color = Color.Black,
                    textAlign = TextAlign.Center
                )

                Divider(color = Color.Black, modifier = Modifier.height(2.dp))

                // Large Graphic Score display circle
                Box(
                    modifier = Modifier
                        .size(120.dp)
                        .background(Color.White, RoundedCornerShape(100.dp))
                        .border(3.5.dp, Color.Black, RoundedCornerShape(100.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = "%$scorePercent",
                            style = MaterialTheme.typography.displayLarge,
                            fontWeight = FontWeight.ExtraBold,
                            color = Color.Black,
                            fontSize = 32.sp
                        )
                        Text(
                            text = "Başarı Oranı",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = Color.Black.copy(alpha = 0.6f)
                        )
                    }
                }

                Text(
                    text = "Doğru Sayısı: $correctCount / $totalCount",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.ExtraBold,
                    color = Color.Black
                )

                Text(
                    text = feedbackSubtext,
                    style = MaterialTheme.typography.bodyLarge,
                    color = Color.Black.copy(alpha = 0.85f),
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(8.dp))

                ComicButton(
                    text = "Testi Tamamla 👍",
                    containerColor = Color.Black,
                    contentColor = Color.White,
                    onClick = onFinishClicked,
                    modifier = Modifier.testTag("finish_quiz_button")
                )
            }
        }
    }
}
