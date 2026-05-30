package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.example.data.model.Word
import com.example.ui.components.ComicButton
import com.example.ui.components.ComicCard
import com.example.ui.components.LevelBadge
import com.example.ui.viewmodel.VocaViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CardsScreen(
    viewModel: VocaViewModel,
    modifier: Modifier = Modifier
) {
    val words by viewModel.filteredWords.collectAsState()
    val searchQuery by viewModel.searchQuery.collectAsState()
    val selectedLevelFilter by viewModel.selectedLevelFilter.collectAsState()
    val showSolvedFilter by viewModel.showSolvedFilter.collectAsState()

    var showAddDialog by remember { mutableStateOf(false) }
    var wordToEdit by remember { mutableStateOf<Word?>(null) }

    Box(
        modifier = modifier
            .fillMaxSize()
            .padding(start = 16.dp, end = 16.dp, bottom = 16.dp, top = 32.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Screen Header & Add Button
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Kelime Kartları 📇",
                    style = MaterialTheme.typography.displayMedium,
                    fontWeight = FontWeight.ExtraBold,
                    color = MaterialTheme.colorScheme.onBackground
                )

                // Add word fast trigger button
                Box(
                    modifier = Modifier
                        .size(46.dp)
                        .background(MaterialTheme.colorScheme.primary, RoundedCornerShape(12.dp))
                        .border(2.5.dp, MaterialTheme.colorScheme.onBackground, RoundedCornerShape(12.dp))
                        .clickable { showAddDialog = true }
                        .testTag("add_word_fab"),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Add,
                        contentDescription = "Kelime Ekle",
                        tint = MaterialTheme.colorScheme.onPrimary,
                        modifier = Modifier.size(24.dp)
                    )
                }
            }

            // High Contrast SEARCH BAR
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { viewModel.setSearchQuery(it) },
                placeholder = { Text("Kelime ara (Türkçe veya İngilizce)...", color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.5f)) },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = "Ara", tint = MaterialTheme.colorScheme.onBackground) },
                trailingIcon = {
                    if (searchQuery.isNotEmpty()) {
                        IconButton(onClick = { viewModel.setSearchQuery("") }) {
                            Icon(Icons.Default.Clear, contentDescription = "Temizle", tint = MaterialTheme.colorScheme.onBackground)
                        }
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("search_bar")
                    .border(2.dp, MaterialTheme.colorScheme.onBackground, RoundedCornerShape(12.dp)),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = MaterialTheme.colorScheme.surface,
                    unfocusedContainerColor = MaterialTheme.colorScheme.surface,
                    focusedBorderColor = Color.Transparent,
                    unfocusedBorderColor = Color.Transparent,
                    focusedTextColor = MaterialTheme.colorScheme.onBackground,
                    unfocusedTextColor = MaterialTheme.colorScheme.onBackground
                ),
                shape = RoundedCornerShape(12.dp),
                singleLine = true
            )

            // FILTERS SECTION (Horizontal Row of Levels & Solved Toggle)
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Solved states toggle button (Tümü, Çözülenler, Çözülmeyenler)
                Box(
                    modifier = Modifier
                        .background(
                            when (showSolvedFilter) {
                                true -> Color(0xFF86EFAC) // solved
                                false -> Color(0xFFFCA5A5) // unsolved
                                null -> MaterialTheme.colorScheme.surface
                            },
                            shape = RoundedCornerShape(8.dp)
                        )
                        .border(2.dp, MaterialTheme.colorScheme.onBackground, RoundedCornerShape(8.dp))
                        .clickable { viewModel.toggleSolvedFilter() }
                        .padding(horizontal = 12.dp, vertical = 8.dp)
                        .testTag("solved_filter_toggle"),
                    contentAlignment = Alignment.Center
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = when (showSolvedFilter) {
                                true -> Icons.Default.CheckCircle
                                false -> Icons.Default.Cancel
                                null -> Icons.Default.FilterList
                            },
                            contentDescription = "Solved status filter",
                            tint = if (showSolvedFilter != null) Color.Black else MaterialTheme.colorScheme.onBackground,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = when (showSolvedFilter) {
                                true -> "Çözülenler"
                                false -> "Çözülmeyen"
                                null -> "Tüm Durumlar"
                            },
                            color = if (showSolvedFilter != null) Color.Black else MaterialTheme.colorScheme.onBackground,
                            fontWeight = FontWeight.Bold,
                            style = MaterialTheme.typography.labelLarge
                        )
                    }
                }

                // Level Filter horizontal row
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    contentPadding = PaddingValues(end = 16.dp)
                ) {
                    val levels = listOf("Tümü", "A1", "A2", "B1")
                    items(levels) { level ->
                        val isSelected = selectedLevelFilter == level
                        val lvlColor = when (level) {
                            "A1" -> Color(0xFFA7F3D0)
                            "A2" -> Color(0xFFBFDBFE)
                            "B1" -> Color(0xFFFEF08A)
                            "Tümü" -> MaterialTheme.colorScheme.primary
                            else -> MaterialTheme.colorScheme.surface
                        }
                        Box(
                            modifier = Modifier
                                .background(
                                    color = if (isSelected) lvlColor else MaterialTheme.colorScheme.surface,
                                    shape = RoundedCornerShape(8.dp)
                                )
                                .border(
                                    width = 2.dp,
                                    color = MaterialTheme.colorScheme.onBackground,
                                    shape = RoundedCornerShape(8.dp)
                                )
                                .clickable { viewModel.setLevelFilter(level) }
                                .padding(horizontal = 12.dp, vertical = 8.dp)
                                .testTag("level_filter_$level"),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = level,
                                color = if (isSelected) {
                                    if (level == "Tümü") MaterialTheme.colorScheme.onPrimary else Color.Black
                                } else {
                                    MaterialTheme.colorScheme.onBackground
                                },
                                fontWeight = FontWeight.Bold,
                                style = MaterialTheme.typography.labelLarge
                            )
                        }
                    }
                }
            }

            // Results summary with dynamic word count
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Bulunan Kelimeler 🔍",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.ExtraBold,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Text(
                    text = "${words.size} Kelime",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Black,
                    color = MaterialTheme.colorScheme.primary
                )
            }

            // WORDS CARDS GRID LIST
            if (words.isEmpty()) {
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
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Info,
                            contentDescription = "Boş Liste",
                            tint = MaterialTheme.colorScheme.onBackground,
                            modifier = Modifier.size(48.dp)
                        )
                        Text(
                            text = "Aradığınız kriterde kelime bulunamadı.",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.ExtraBold,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                        Text(
                            text = "Yeni bir kelime ekleyebilir veya filtreleri temizleyebilirsiniz.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.secondary
                        )
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier
                        .weight(1f)
                        .testTag("vocabulary_list"),
                    verticalArrangement = Arrangement.spacedBy(14.dp),
                    contentPadding = PaddingValues(bottom = 80.dp)
                ) {
                    items(words, key = { it.id }) { word ->
                        WordItemCard(
                            word = word,
                            onCardClicked = { wordToEdit = word },
                            onSolvedToggled = {
                                viewModel.editWord(word, word.english, word.turkish, word.level, !word.isSolved)
                            }
                        )
                    }
                }
            }
        }

        // ADD WORD DIALOG
        if (showAddDialog) {
            WordDialog(
                title = "Yeni Kelime Ekle ✍️",
                onDismiss = { showAddDialog = false },
                onSave = { eng, tur, lvl ->
                    viewModel.addWord(eng, tur, lvl)
                    showAddDialog = false
                }
            )
        }

        // EDIT / DELETE WORD DIALOG
        wordToEdit?.let { word ->
            WordDialog(
                title = "Kelimeyi Düzenle 📝",
                word = word,
                onDismiss = { wordToEdit = null },
                onSave = { eng, tur, lvl ->
                    viewModel.editWord(word, eng, tur, lvl, word.isSolved)
                    wordToEdit = null
                },
                onDelete = {
                    viewModel.deleteWord(word)
                    wordToEdit = null
                }
            )
        }
    }
}

@Composable
fun WordItemCard(
    word: Word,
    onCardClicked: () -> Unit,
    onSolvedToggled: () -> Unit
) {
    ComicCard(
        backgroundColor = MaterialTheme.colorScheme.surface,
        onClick = onCardClicked,
        modifier = Modifier.testTag("word_item_${word.english}")
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = word.english,
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.ExtraBold,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    
                    if (word.isUserAdded) {
                        Box(
                            modifier = Modifier
                                .background(Color(0xFFE9D5FF), RoundedCornerShape(4.dp))
                                .border(1.dp, Color.Black, RoundedCornerShape(4.dp))
                                .padding(horizontal = 4.dp, vertical = 2.dp)
                        ) {
                            Text(
                                text = "Sizin",
                                color = Color.Black,
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = word.turkish,
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.secondary
                )
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                LevelBadge(level = word.level)
                
                // SOLVED CHECK BOX indicator ("testte çözülenler tikli olcak", can also toggle manually)
                Box(
                    modifier = Modifier
                        .size(32.dp)
                        .background(
                            if (word.isSolved) Color(0xFF86EFAC) else MaterialTheme.colorScheme.background,
                            RoundedCornerShape(6.dp)
                        )
                        .border(2.dp, MaterialTheme.colorScheme.onBackground, RoundedCornerShape(6.dp))
                        .clickable { onSolvedToggled() }
                        .testTag("word_checkbox_${word.english}"),
                    contentAlignment = Alignment.Center
                ) {
                    if (word.isSolved) {
                        Icon(
                            imageVector = Icons.Default.Check,
                            contentDescription = "Çözüldü",
                            tint = Color.Black,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }
        }
    }
}

// Dialog for Add/Edit actions in Comic style
@Composable
fun WordDialog(
    title: String,
    word: Word? = null,
    onDismiss: () -> Unit,
    onSave: (english: String, turkish: String, level: String) -> Unit,
    onDelete: (() -> Unit)? = null
) {
    var englishText by remember { mutableStateOf(word?.english ?: "") }
    var turkishText by remember { mutableStateOf(word?.turkish ?: "") }
    var selectedLevel by remember { mutableStateOf(word?.level ?: "A1") }

    var showError by remember { mutableStateOf(false) }

    Dialog(onDismissRequest = onDismiss) {
        Box(
            modifier = Modifier
                .padding(4.dp)
        ) {
            // solid shadow
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .offset(6.dp, 6.dp)
                    .background(MaterialTheme.colorScheme.onBackground, RoundedCornerShape(16.dp))
            )
            // main plate
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(MaterialTheme.colorScheme.surface, RoundedCornerShape(16.dp))
                    .border(3.dp, MaterialTheme.colorScheme.onBackground, RoundedCornerShape(16.dp))
                    .padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.ExtraBold,
                    color = MaterialTheme.colorScheme.onBackground
                )

                Divider(color = MaterialTheme.colorScheme.onBackground, modifier = Modifier.height(1.5.dp))

                // English input
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = "İngilizce Kelime",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    OutlinedTextField(
                        value = englishText,
                        onValueChange = { englishText = it },
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(1.5.dp, MaterialTheme.colorScheme.onBackground, RoundedCornerShape(8.dp)),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedContainerColor = MaterialTheme.colorScheme.background,
                            unfocusedContainerColor = MaterialTheme.colorScheme.background,
                            focusedBorderColor = Color.Transparent,
                            unfocusedBorderColor = Color.Transparent,
                        ),
                        shape = RoundedCornerShape(8.dp)
                    )
                }

                // Turkish input
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = "Türkçe Karşılığı",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    OutlinedTextField(
                        value = turkishText,
                        onValueChange = { turkishText = it },
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(1.5.dp, MaterialTheme.colorScheme.onBackground, RoundedCornerShape(8.dp)),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedContainerColor = MaterialTheme.colorScheme.background,
                            unfocusedContainerColor = MaterialTheme.colorScheme.background,
                            focusedBorderColor = Color.Transparent,
                            unfocusedBorderColor = Color.Transparent,
                        ),
                        shape = RoundedCornerShape(8.dp)
                    )
                }

                // Level Picker (A1, A2, B1, B2)
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = "Kelime Seviyesi",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        listOf("A1", "A2", "B1").forEach { lvl ->
                            val isChosen = selectedLevel == lvl
                            val lvlColor = when (lvl) {
                                "A1" -> Color(0xFFA7F3D0)
                                "A2" -> Color(0xFFBFDBFE)
                                "B1" -> Color(0xFFFEF08A)
                                else -> MaterialTheme.colorScheme.primary
                            }
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .background(
                                        if (isChosen) lvlColor else MaterialTheme.colorScheme.background,
                                        RoundedCornerShape(8.dp)
                                    )
                                    .border(1.5.dp, MaterialTheme.colorScheme.onBackground, RoundedCornerShape(8.dp))
                                    .clickable { selectedLevel = lvl }
                                    .padding(vertical = 10.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = lvl,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = if (isChosen) Color.Black else MaterialTheme.colorScheme.onBackground
                                )
                            }
                        }
                    }
                }

                if (showError) {
                    Text(
                        text = "Lütfen alanları boş bırakmayın!",
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold
                    )
                }

                Spacer(modifier = Modifier.height(6.dp))

                // Actions
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    ComicButton(
                        text = "Kaydet 💾",
                        containerColor = MaterialTheme.colorScheme.primary,
                        contentColor = MaterialTheme.colorScheme.onPrimary,
                        onClick = {
                            if (englishText.isBlank() || turkishText.isBlank()) {
                                showError = true
                            } else {
                                onSave(englishText, turkishText, selectedLevel)
                            }
                        }
                    )
                    
                    if (onDelete != null) {
                        ComicButton(
                            text = "Sil 🗑️",
                            containerColor = Color(0xFFFCA5A5), // Soft red
                            contentColor = Color.Black,
                            onClick = onDelete
                        )
                    }

                    ComicButton(
                        text = "İptal",
                        containerColor = MaterialTheme.colorScheme.surface,
                        contentColor = MaterialTheme.colorScheme.onBackground,
                        onClick = onDismiss
                    )
                }
            }
        }
    }
}
