package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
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
import com.example.ui.components.ComicCard
import com.example.ui.viewmodel.VocaViewModel

@Composable
fun SettingsScreen(
    viewModel: VocaViewModel,
    modifier: Modifier = Modifier
) {
    val settings by viewModel.appSettings.collectAsState()
    val scrollState = rememberScrollState()

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(scrollState)
            .padding(start = 16.dp, end = 16.dp, bottom = 16.dp, top = 32.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {
        // Page Title
        Text(
            text = "Ayarlar ⚙️",
            style = MaterialTheme.typography.displayMedium,
            fontWeight = FontWeight.ExtraBold,
            color = MaterialTheme.colorScheme.onBackground
        )

        // SECTION: COMFORT AND PREFERENCES
        Text(
            text = "Uygulama Tercihleri",
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.ExtraBold,
            color = MaterialTheme.colorScheme.onBackground
        )

        ComicCard(elevation = 4.dp) {
            // Dark Mode Toggle Switch
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { viewModel.toggleDarkMode() }
                    .padding(vertical = 4.dp)
                    .testTag("dark_mode_option"),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .background(Color(0xFFD8B4FE), RoundedCornerShape(8.dp))
                            .border(1.5.dp, MaterialTheme.colorScheme.onBackground, RoundedCornerShape(8.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = if (settings.isDarkMode) Icons.Default.DarkMode else Icons.Default.LightMode,
                            contentDescription = "Tema İkonu",
                            tint = Color.Black,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    Column {
                        Text(
                            text = "Koyu Tema",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                        Text(
                            text = "Karanlık modu aktifleştirin",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.secondary
                        )
                    }
                }
                
                // Cartoon Styled Toggle Indicator
                Box(
                    modifier = Modifier
                        .width(52.dp)
                        .height(28.dp)
                        .background(
                            if (settings.isDarkMode) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.secondary.copy(alpha = 0.2f),
                            RoundedCornerShape(14.dp)
                        )
                        .border(2.dp, MaterialTheme.colorScheme.onBackground, RoundedCornerShape(14.dp))
                        .padding(horizontal = 4.dp),
                    contentAlignment = if (settings.isDarkMode) Alignment.CenterEnd else Alignment.CenterStart
                ) {
                    Box(
                        modifier = Modifier
                            .size(20.dp)
                            .background(Color.White, RoundedCornerShape(10.dp))
                            .border(1.5.dp, Color.Black, RoundedCornerShape(10.dp))
                    )
                }
            }

        }

        // SECTION: ABOUT DEVELOPER
        Text(
            text = "Geliştirici & Bilgi 🧑‍💻",
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.ExtraBold,
            color = MaterialTheme.colorScheme.onBackground
        )

        // Developer note strip
        ComicCard(
            backgroundColor = Color(0xFFFCA5A5), // Soft red comic highlight
            elevation = 4.dp
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.ChatBubble,
                        contentDescription = "Developer Note",
                        tint = Color.Black
                    )
                    Text(
                        text = "Geliştirici Notu",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.ExtraBold,
                        color = Color.Black
                    )
                }
                Text(
                    text = "Merhaba! İngilizce öğrenimini keyifli kılmak için Voca'yı geliştirdim. " +
                           "Basit kelime kartları hazırlayabilir, kendinizi seviye testleriyle test edebilirsiniz. " +
                           "Tüm verileriniz tamamen cihazınızda (Room DB) saklanır. Bol şans ve keyifli çalışmalar!",
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color.Black.copy(alpha = 0.85f)
                )
            }
        }

        // App metadata specs
        ComicCard(elevation = 4.dp) {
            Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                MetadataItem(label = "Uygulama Adı", value = "Voca")
                Divider(color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.1f))
                MetadataItem(label = "Versiyon", value = "v1.0.0")
                Divider(color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.1f))
                MetadataItem(label = "Geliştirici", value = "Ahmet Demir")
                Divider(color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.1f))
                MetadataItem(label = "İletişim", value = "ad49334933@gmail.com")
            }
        }

        Spacer(modifier = Modifier.height(20.dp))
    }
}

@Composable
fun MetadataItem(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyLarge,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onBackground
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodyLarge,
            fontWeight = FontWeight.ExtraBold,
            color = MaterialTheme.colorScheme.secondary
        )
    }
}
