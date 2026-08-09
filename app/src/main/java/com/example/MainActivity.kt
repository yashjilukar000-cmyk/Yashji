package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.MenuBook
import androidx.compose.material.icons.outlined.Psychology
import androidx.compose.material.icons.outlined.ReceiptLong
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.components.AddExpenseDialog
import com.example.ui.components.QuizPlayerDialog
import com.example.ui.components.TopAppBarWithThemeToggle
import com.example.ui.screens.DesiAiAssistantScreen
import com.example.ui.screens.HisabExpenseTrackerScreen
import com.example.ui.screens.HomeDashboardScreen
import com.example.ui.screens.StudyAiScreen
import com.example.ui.theme.AiBharatTheme
import com.example.ui.viewmodel.MainViewModel

class MainActivity : ComponentActivity() {

    private val viewModel: MainViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            val isDarkTheme by viewModel.isDarkTheme.collectAsState()

            AiBharatTheme(darkTheme = isDarkTheme) {
                AiBharatAppContent(viewModel = viewModel)
            }
        }
    }
}

data class NavTabItem(
    val title: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
)

@Composable
fun AiBharatAppContent(viewModel: MainViewModel) {
    val activeTab by viewModel.activeTab.collectAsState()
    val isDarkTheme by viewModel.isDarkTheme.collectAsState()
    val smartAiTip by viewModel.smartAiTip.collectAsState()
    val isTipLoading by viewModel.isTipLoading.collectAsState()

    val expenses by viewModel.expenses.collectAsState()
    val studyNotes by viewModel.studyNotes.collectAsState()
    val chatMessages by viewModel.chatMessages.collectAsState()
    val selectedLanguage by viewModel.selectedLanguage.collectAsState()
    val isChatLoading by viewModel.isChatLoading.collectAsState()

    val currentStudyContent by viewModel.currentStudyContent.collectAsState()
    val isStudyLoading by viewModel.isStudyLoading.collectAsState()

    val activeQuizQuestions by viewModel.activeQuizQuestions.collectAsState()
    val activeQuizTopic by viewModel.activeQuizTopic.collectAsState()

    var showAddExpenseDialog by remember { mutableStateOf(false) }

    val navTabs = listOf(
        NavTabItem("Home", Icons.Filled.Home, Icons.Outlined.Home),
        NavTabItem("Desi AI", Icons.Filled.Psychology, Icons.Outlined.Psychology),
        NavTabItem("Study AI", Icons.Filled.MenuBook, Icons.Outlined.MenuBook),
        NavTabItem("Hisab", Icons.Filled.ReceiptLong, Icons.Outlined.ReceiptLong)
    )

    Scaffold(
        contentWindowInsets = WindowInsets.safeDrawing,
        topBar = {
            TopAppBarWithThemeToggle(
                isDarkTheme = isDarkTheme,
                onToggleDarkTheme = { viewModel.toggleDarkTheme() }
            )
        },
        bottomBar = {
            NavigationBar(
                containerColor = MaterialTheme.colorScheme.surface,
                tonalElevation = 6.dp
            ) {
                navTabs.forEachIndexed { index, item ->
                    val isSelected = activeTab == index
                    NavigationBarItem(
                        selected = isSelected,
                        onClick = { viewModel.setTab(index) },
                        icon = {
                            Icon(
                                imageVector = if (isSelected) item.selectedIcon else item.unselectedIcon,
                                contentDescription = item.title
                            )
                        },
                        label = {
                            Text(
                                text = item.title,
                                style = MaterialTheme.typography.labelMedium.copy(
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                    fontSize = 11.sp
                                )
                            )
                        },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = MaterialTheme.colorScheme.primary,
                            indicatorColor = MaterialTheme.colorScheme.primaryContainer
                        )
                    )
                }
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            when (activeTab) {
                0 -> HomeDashboardScreen(
                    smartAiTip = smartAiTip,
                    isTipLoading = isTipLoading,
                    expenses = expenses,
                    studyNotes = studyNotes,
                    onRefreshTip = { viewModel.refreshAiTip() },
                    onNavigateToTab = { index -> viewModel.setTab(index) },
                    onOpenAddExpense = { showAddExpenseDialog = true }
                )

                1 -> DesiAiAssistantScreen(
                    messages = chatMessages,
                    selectedLanguage = selectedLanguage,
                    isLoading = isChatLoading,
                    onLanguageSelected = { lang -> viewModel.selectedLanguage.value = lang },
                    onSendMessage = { text -> viewModel.sendChatMessage(text) },
                    onClearHistory = { viewModel.clearChatHistory() }
                )

                2 -> StudyAiScreen(
                    currentContent = currentStudyContent,
                    studyNotes = studyNotes,
                    isLoading = isStudyLoading,
                    onGenerateTopic = { topic -> viewModel.generateStudyContent(topic) },
                    onStartQuiz = { questions, topic -> viewModel.startQuiz(questions, topic) },
                    onDeleteNote = { note -> viewModel.deleteStudyNote(note) }
                )

                3 -> HisabExpenseTrackerScreen(
                    expenses = expenses,
                    onAddExpenseClick = { showAddExpenseDialog = true },
                    onDeleteExpense = { item -> viewModel.deleteExpense(item) }
                )
            }
        }

        // Add Expense Ledger Dialog
        if (showAddExpenseDialog) {
            AddExpenseDialog(
                onDismiss = { showAddExpenseDialog = false },
                onSaveExpense = { title, amount, category, isIncome, isKhata, khataType, contactName ->
                    viewModel.addExpense(title, amount, category, isIncome, isKhata, khataType, contactName)
                }
            )
        }

        // Interactive Quiz Player Dialog
        if (activeQuizQuestions != null && activeQuizQuestions!!.isNotEmpty()) {
            QuizPlayerDialog(
                topicName = activeQuizTopic,
                questions = activeQuizQuestions!!,
                onDismiss = { viewModel.closeQuiz() }
            )
        }
    }
}
