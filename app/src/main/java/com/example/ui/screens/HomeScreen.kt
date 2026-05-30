package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.components.ComicButton
import com.example.ui.components.ComicCard
import com.example.ui.components.ComicProgressBar
import com.example.ui.viewmodel.VocaViewModel

@Composable
fun HomeScreen(
    viewModel: VocaViewModel,
    onStartTestClicked: () -> Unit,
    modifier: Modifier = Modifier
) {
    val stats by viewModel.learningStats.collectAsState()
    val quizState by viewModel.quizState.collectAsState()
    val words by viewModel.allWords.collectAsState()
    val scrollState = rememberScrollState()

    val generalProgress = stats["Genel"] ?: 0f
    val a1Progress = stats["A1"] ?: 0f
    val a2Progress = stats["A2"] ?: 0f
    val b1Progress = stats["B1"] ?: 0f

    val generalTotal = words.size
    val generalSolved = words.count { it.isSolved }

    val a1Words = words.filter { it.level == "A1" }
    val a1Total = a1Words.size
    val a1Solved = a1Words.count { it.isSolved }

    val a2Words = words.filter { it.level == "A2" }
    val a2Total = a2Words.size
    val a2Solved = a2Words.count { it.isSolved }

    val b1Words = words.filter { it.level == "B1" }
    val b1Total = b1Words.size
    val b1Solved = b1Words.count { it.isSolved }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(scrollState)
            .padding(start = 16.dp, end = 16.dp, bottom = 16.dp, top = 32.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {
        // App Welcome Header
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Iconic V Character Box from Clean Minimalism layout
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .background(MaterialTheme.colorScheme.onBackground, RoundedCornerShape(12.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "V",
                        color = MaterialTheme.colorScheme.background,
                        fontWeight = FontWeight.Black,
                        fontSize = 20.sp
                    )
                }
                Column {
                    Text(
                        text = "Voca",
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Black,
                        letterSpacing = (-0.5).sp,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Text(
                        text = "Merhaba 👋  OFFLINE LEARNING",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.secondary
                    )
                }
            }
        }

        // Overall Stats Panel
        ComicCard(
            backgroundColor = MaterialTheme.colorScheme.surface,
            elevation = 4.dp
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Genel Öğrenme Özeti  ",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.ExtraBold,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Text(
                    text = "$generalSolved / $generalTotal Kelime",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Black,
                    color = MaterialTheme.colorScheme.primary
                )
            }
            Spacer(modifier = Modifier.height(14.dp))
            
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Kelimelerin tamamını çözme yüzdenizi takip edin.",
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.secondary
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    ComicProgressBar(
                        progress = generalProgress,
                        fillColor = MaterialTheme.colorScheme.onBackground,
                        backgroundColor = MaterialTheme.colorScheme.background,
                        borderColor = MaterialTheme.colorScheme.onBackground
                    )
                }
                
                // Huge Percentage Circle representation
                Box(
                    modifier = Modifier
                        .size(80.dp)
                        .background(MaterialTheme.colorScheme.secondary.copy(alpha = 0.1f), RoundedCornerShape(50.dp))
                        .border(3.dp, MaterialTheme.colorScheme.onBackground, RoundedCornerShape(50.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "${(generalProgress * 100).toInt()}%",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.ExtraBold,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                }
            }
        }

        // Level Specific Learning Percentages
        Text(
            text = "Seviye İlerlemesi",
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.ExtraBold,
            color = MaterialTheme.colorScheme.onBackground,
            modifier = Modifier.padding(top = 4.dp)
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(modifier = Modifier.weight(1f)) {
                LevelStatCard(
                    levelName = "A1 Seviyesi",
                    progress = a1Progress,
                    solvedCount = a1Solved,
                    totalCount = a1Total,
                    color = Color(0xFFA7F3D0)
                )
            }
            Box(modifier = Modifier.weight(1f)) {
                LevelStatCard(
                    levelName = "A2 Seviyesi",
                    progress = a2Progress,
                    solvedCount = a2Solved,
                    totalCount = a2Total,
                    color = Color(0xFFBFDBFE)
                )
            }
            Box(modifier = Modifier.weight(1f)) {
                LevelStatCard(
                    levelName = "B1 Seviyesi",
                    progress = b1Progress,
                    solvedCount = b1Solved,
                    totalCount = b1Total,
                    color = Color(0xFFFEF08A)
                )
            }
        }

        // START TEST CONFIGURATION CARD
        ComicCard(
            backgroundColor = MaterialTheme.colorScheme.surface,
            borderColor = MaterialTheme.colorScheme.onBackground,
            shadowColor = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.2f),
            elevation = 6.dp
        ) {
            Text(
                text = "Kelime Testi Başlat 🎯",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.ExtraBold,
                color = MaterialTheme.colorScheme.onBackground
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "Test etmek istediğiniz kelime seviyelerini seçin:",
                color = MaterialTheme.colorScheme.secondary,
                style = MaterialTheme.typography.bodyMedium
            )

            Spacer(modifier = Modifier.height(14.dp))

            // Custom multi-selection Level pills
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                listOf("A1", "A2", "B1").forEach { lvl ->
                    val isLvlSelected = quizState.selectedLevels.contains(lvl)
                    val lvlColor = when (lvl) {
                        "A1" -> Color(0xFFA7F3D0)
                        "A2" -> Color(0xFFBFDBFE)
                        "B1" -> Color(0xFFFEF08A)
                        else -> MaterialTheme.colorScheme.surface
                    }
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .background(
                                color = if (isLvlSelected) lvlColor else MaterialTheme.colorScheme.onBackground.copy(alpha = 0.05f),
                                shape = RoundedCornerShape(12.dp)
                            )
                            .border(
                                width = 2.dp,
                                color = MaterialTheme.colorScheme.onBackground,
                                shape = RoundedCornerShape(12.dp)
                            )
                            .clickable {
                                viewModel.toggleQuizLevelSelection(lvl)
                            }
                            .padding(vertical = 10.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = lvl,
                            color = if (isLvlSelected) Color.Black else MaterialTheme.colorScheme.onBackground,
                            fontWeight = FontWeight.ExtraBold,
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            ComicButton(
                text = "Teste Başla ⚡",
                modifier = Modifier.testTag("start_test_button"),
                onClick = {
                    viewModel.startQuiz()
                    onStartTestClicked()
                }
            )
        }
    }
}

@Composable
fun LevelStatCard(
    levelName: String,
    progress: Float,
    solvedCount: Int,
    totalCount: Int,
    color: Color
) {
    ComicCard(
        backgroundColor = MaterialTheme.colorScheme.surface,
        borderColor = MaterialTheme.colorScheme.onBackground,
        shadowColor = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.15f),
        elevation = 3.dp
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            // Clean high contrast pill label matching Clean Minimalism HTML
            Box(
                modifier = Modifier
                    .background(color, RoundedCornerShape(12.dp))
                    .border(1.5.dp, MaterialTheme.colorScheme.onBackground, RoundedCornerShape(12.dp))
                    .padding(horizontal = 10.dp, vertical = 4.dp)
            ) {
                Text(
                    text = levelName.substringBefore(" "), // Extract A1, A2, B1
                    color = Color.Black,
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Black
                )
            }

            Text(
                text = "${(progress * 100).toInt()}%",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Black,
                color = MaterialTheme.colorScheme.onBackground
            )
        }
        Spacer(modifier = Modifier.height(12.dp))
        
        // Minimalist narrow horizontal bar with zinc-like background track and solid color fill
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(8.dp)
                .background(MaterialTheme.colorScheme.onBackground.copy(alpha = 0.08f), RoundedCornerShape(4.dp))
                .clip(RoundedCornerShape(4.dp))
        ) {
            Box(
                modifier = Modifier
                    .fillMaxHeight()
                    .fillMaxWidth(progress.coerceIn(0f, 1f))
                    .background(color, RoundedCornerShape(4.dp))
            )
        }
        
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = "$solvedCount / $totalCount Kelime",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.secondary,
            fontWeight = FontWeight.Bold
        )
    }
}
