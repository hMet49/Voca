package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Book
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.ViewModelProvider
import com.example.data.local.AppDatabase
import com.example.data.repository.WordRepository
import com.example.ui.screens.CardsScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.TestScreen
import com.example.ui.theme.MyApplicationTheme
import com.example.ui.viewmodel.VocaViewModel
import com.example.ui.viewmodel.VocaViewModelFactory

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        // Initializing our local database and repository
        val database = AppDatabase.getDatabase(this)
        val repository = WordRepository(database.wordDao())
        
        // Creating the ViewModel
        val factory = VocaViewModelFactory(repository)
        val viewModel = ViewModelProvider(this, factory)[VocaViewModel::class.java]

        enableEdgeToEdge()
        setContent {
            // Collect Dark Mode preference directly from Room database!
            val appSettings by viewModel.appSettings.collectAsState()
            val isDarkTheme = appSettings.isDarkMode

            MyApplicationTheme(darkTheme = isDarkTheme) {
                val quizState by viewModel.quizState.collectAsState()
                
                // Track current active Tab (0 = Home, 1 = Words, 2 = Settings)
                var currentTab by remember { mutableStateOf(0) }

                Scaffold(
                    modifier = Modifier.fillMaxSize(),
                    bottomBar = {
                        // Render Comic bar only if quiz is NOT active
                        if (!quizState.isRunning) {
                            ComicBottomNavigationBar(
                                currentTab = currentTab,
                                onTabSelected = { currentTab = it }
                            )
                        }
                    },
                    contentWindowInsets = WindowInsets.safeDrawing // respect both systems status bar and navigation bounds
                ) { innerPadding ->
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(MaterialTheme.colorScheme.background)
                            .padding(innerPadding)
                    ) {
                        AnimatedContent(
                            targetState = if (quizState.isRunning) -1 else currentTab,
                            transitionSpec = {
                                fadeIn() togetherWith fadeOut()
                            },
                            label = "screenTransitions"
                        ) { targetScreen ->
                            when (targetScreen) {
                                -1 -> {
                                    // Soru/Quiz page (fullscreen mode)
                                    TestScreen(
                                        viewModel = viewModel,
                                        onBackToHomeClicked = {
                                            currentTab = 0 // take back to home
                                        }
                                    )
                                }
                                0 -> {
                                    // Ana Ekran page
                                    HomeScreen(
                                        viewModel = viewModel,
                                        onStartTestClicked = {
                                            // Start test handles state inside VM, which triggers quizState.isRunning = true
                                        }
                                    )
                                }
                                1 -> {
                                    // Kelimeler kartlar listesi page
                                    CardsScreen(viewModel = viewModel)
                                }
                                2 -> {
                                    // Ayarlar page
                                    SettingsScreen(viewModel = viewModel)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun ComicBottomNavigationBar(
    currentTab: Int,
    onTabSelected: (Int) -> Unit
) {
    // Custom Comic styled Bottom Navigation Bar
    Column(
        modifier = Modifier.fillMaxWidth()
    ) {
        // Thick top dividing comic border
        Divider(
            color = MaterialTheme.colorScheme.onBackground,
            thickness = 3.dp
        )
        
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(MaterialTheme.colorScheme.surface)
                .windowInsetsPadding(WindowInsets.navigationBars) // safety for soft keys/gesture nav pills
                .padding(vertical = 10.dp, horizontal = 12.dp),
            horizontalArrangement = Arrangement.SpaceAround,
            verticalAlignment = Alignment.CenterVertically
        ) {
            val navItems = listOf(
                VocaTabItem("Ana Sayfa", Icons.Default.Home, 0),
                VocaTabItem("Kelimeler", Icons.Default.Book, 1),
                VocaTabItem("Ayarlar", Icons.Default.Settings, 2)
            )

            navItems.forEach { item ->
                val isActive = currentTab == item.index
                
                val itemModifier = Modifier
                    .clip(RoundedCornerShape(12.dp))
                    .then(
                        if (isActive) {
                            Modifier
                                .background(MaterialTheme.colorScheme.primary)
                                .border(2.5.dp, MaterialTheme.colorScheme.onBackground, RoundedCornerShape(12.dp))
                        } else {
                            Modifier
                        }
                    )
                    .clickable { onTabSelected(item.index) }
                    .padding(horizontal = 14.dp, vertical = 8.dp)
                    .testTag("nav_tab_${item.index}")

                Box(
                    modifier = itemModifier,
                    contentAlignment = Alignment.Center
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = item.icon,
                            contentDescription = item.label,
                            tint = if (isActive) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f),
                            modifier = Modifier.size(22.dp)
                        )
                        
                        if (isActive) {
                            Text(
                                text = item.label,
                                color = MaterialTheme.colorScheme.onPrimary,
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.ExtraBold
                            )
                        }
                    }
                }
            }
        }
    }
}

data class VocaTabItem(
    val label: String,
    val icon: ImageVector,
    val index: Int
)
