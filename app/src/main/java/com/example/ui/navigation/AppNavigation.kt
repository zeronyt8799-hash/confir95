package com.example.ui.navigation

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Insights
import androidx.compose.material.icons.filled.Quiz
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Insights
import androidx.compose.material.icons.outlined.Quiz
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.R
import com.example.data.EnglishLearningData
import com.example.data.GeminiAiRepository
import com.example.data.SscCurriculumRepository
import com.example.data.StudentRepository
import com.example.localization.stringsFor
import com.example.ui.MainViewModel
import com.example.ui.screens.AiChatScreen
import com.example.ui.screens.AiTestScreen
import com.example.ui.screens.AuthScreen
import com.example.ui.screens.EnglishHubScreen
import com.example.ui.screens.HomeDashboardScreen
import com.example.ui.screens.PapersScreen
import com.example.ui.screens.ProfileScreen
import com.example.ui.screens.ProgressScreen
import com.example.ui.screens.StudyMaterialScreen
import com.example.ui.theme.InkBlack
import com.example.ui.theme.PureWhite
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.delay

object Routes {
    const val HOME = "home"
    const val PAPERS = "papers"
    const val AI_CHAT = "ai_chat"
    const val AI_TEST = "ai_test"
    const val PROGRESS = "progress"
    const val STUDY_MATERIAL = "study_material"
    const val ENGLISH_HUB = "english_hub"
    const val PROFILE = "profile"
}

private data class NavTab(
    val route: String,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
)

@Composable
fun AppNavigation() {
    var currentUser by remember { mutableStateOf(Firebase.auth.currentUser) }
    var showSplash by remember { mutableStateOf(true) }

    LaunchedEffect(Unit) {
        delay(950L)
        showSplash = false
    }

    DisposableEffect(Unit) {
        val listener = FirebaseAuth.AuthStateListener { auth ->
            currentUser = auth.currentUser
        }
        Firebase.auth.addAuthStateListener(listener)
        onDispose { Firebase.auth.removeAuthStateListener(listener) }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        if (currentUser == null) {
            AuthScreen(
                onAuthSuccess = { currentUser = Firebase.auth.currentUser }
            )
        } else {
            val uid = currentUser!!.uid
            key(uid) {
                AuthenticatedAppShell(currentUserId = uid)
            }
        }

        AnimatedVisibility(
            visible = showSplash,
            enter = fadeIn(),
            exit = fadeOut()
        ) {
            SplashOverlay()
        }
    }
}

@Composable
private fun SplashOverlay() {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(InkBlack),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Image(
                painter = painterResource(id = R.drawable.ic_confirm_logo),
                contentDescription = "Confirm 95% Logo",
                modifier = Modifier
                    .size(110.dp)
                    .clip(RoundedCornerShape(24.dp))
            )
            Spacer(modifier = Modifier.height(18.dp))
            Text(
                text = "Confirm 95%",
                style = MaterialTheme.typography.displayMedium,
                color = PureWhite
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "MAHARASHTRA SSC CLASS 10",
                style = MaterialTheme.typography.labelSmall,
                color = PureWhite.copy(alpha = 0.7f)
            )
        }
    }
}

@Composable
private fun AuthenticatedAppShell(currentUserId: String) {
    val viewModel: MainViewModel = viewModel(
        key = currentUserId,
        factory = viewModelFactory {
            initializer {
                val app = checkNotNull(this[APPLICATION_KEY]) {
                    "APPLICATION_KEY missing from CreationExtras"
                }
                val databaseId = app.getString(R.string.firestore_database_id)
                val db = FirebaseFirestore.getInstance(databaseId)
                MainViewModel(
                    repository = StudentRepository(db),
                    aiRepository = GeminiAiRepository(),
                    currentUserId = currentUserId
                )
            }
        }
    )

    val language by viewModel.selectedLanguage.collectAsStateWithLifecycle()
    val profileState by viewModel.profileState.collectAsStateWithLifecycle()
    val attemptsState by viewModel.attemptsState.collectAsStateWithLifecycle()
    val chapterProgressState by viewModel.chapterProgressState.collectAsStateWithLifecycle()
    val chatMessages by viewModel.chatMessages.collectAsStateWithLifecycle()
    val chatStatus by viewModel.chatStatus.collectAsStateWithLifecycle()
    val testSessionState by viewModel.testSessionState.collectAsStateWithLifecycle()
    val englishFeedbackState by viewModel.englishFeedbackState.collectAsStateWithLifecycle()
    val actionError by viewModel.actionError.collectAsStateWithLifecycle()

    val snackbarHostState = remember { SnackbarHostState() }
    LaunchedEffect(actionError) {
        val msg = actionError
        if (msg != null) {
            snackbarHostState.showSnackbar(msg)
            viewModel.clearActionError()
        }
    }

    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route ?: Routes.HOME
    val strings = stringsFor(language)

    val tabs = listOf(
        NavTab(Routes.HOME, strings.navHome, Icons.Filled.Home, Icons.Outlined.Home),
        NavTab(Routes.PAPERS, strings.navPapers, Icons.Filled.Description, Icons.Outlined.Description),
        NavTab(Routes.AI_CHAT, strings.navAiChat, Icons.Filled.AutoAwesome, Icons.Outlined.AutoAwesome),
        NavTab(Routes.AI_TEST, strings.navAiTest, Icons.Filled.Quiz, Icons.Outlined.Quiz),
        NavTab(Routes.PROGRESS, strings.navProgress, Icons.Filled.Insights, Icons.Outlined.Insights)
    )
    val showBottomChrome = currentRoute in tabs.map { it.route }

    fun navigateTopTab(route: String) {
        navController.navigate(route) {
            popUpTo(Routes.HOME) { saveState = true }
            launchSingleTop = true
            restoreState = true
        }
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val isExpanded = maxWidth >= 720.dp

        Scaffold(
            snackbarHost = { SnackbarHost(snackbarHostState) },
            contentWindowInsets = WindowInsets.navigationBars,
            bottomBar = {
                if (showBottomChrome && !isExpanded) {
                    NavigationBar {
                        tabs.forEach { tab ->
                            val selected = currentRoute == tab.route
                            NavigationBarItem(
                                selected = selected,
                                onClick = { navigateTopTab(tab.route) },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                        contentDescription = tab.label
                                    )
                                },
                                label = { Text(tab.label, maxLines = 1) },
                                modifier = Modifier.testTag("bottom_nav_${tab.route}")
                            )
                        }
                    }
                }
            }
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                if (showBottomChrome && isExpanded) {
                    NavigationRail(modifier = Modifier.fillMaxHeight()) {
                        Spacer(modifier = Modifier.height(16.dp))
                        tabs.forEach { tab ->
                            val selected = currentRoute == tab.route
                            NavigationRailItem(
                                selected = selected,
                                onClick = { navigateTopTab(tab.route) },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                        contentDescription = tab.label
                                    )
                                },
                                label = { Text(tab.label) }
                            )
                        }
                    }
                }

                NavHost(
                    navController = navController,
                    startDestination = Routes.HOME,
                    modifier = Modifier.weight(1f)
                ) {
                    composable(Routes.HOME) {
                        HomeDashboardScreen(
                            language = language,
                            profileState = profileState,
                            attemptsState = attemptsState,
                            chapterProgressState = chapterProgressState,
                            onLanguageSelected = { viewModel.setLanguage(it) },
                            onNavigatePapers = { navigateTopTab(Routes.PAPERS) },
                            onNavigateStudyMaterial = { navController.navigate(Routes.STUDY_MATERIAL) },
                            onNavigateAiChat = { navigateTopTab(Routes.AI_CHAT) },
                            onNavigateMockTests = { navigateTopTab(Routes.AI_TEST) },
                            onNavigateEnglishHub = { navController.navigate(Routes.ENGLISH_HUB) },
                            onNavigateProgress = { navigateTopTab(Routes.PROGRESS) },
                            onNavigateProfile = { navController.navigate(Routes.PROFILE) }
                        )
                    }
                    composable(Routes.PAPERS) {
                        PapersScreen(language = language)
                    }
                    composable(Routes.AI_CHAT) {
                        AiChatScreen(
                            language = language,
                            messages = chatMessages,
                            status = chatStatus,
                            onLanguageSelected = { viewModel.setLanguage(it) },
                            onSendMessage = { prompt, mode, bmp, uriStr ->
                                viewModel.sendChatMessage(prompt, mode, bmp, uriStr)
                            },
                            onClearChat = { viewModel.clearChat() }
                        )
                    }
                    composable(Routes.AI_TEST) {
                        AiTestScreen(
                            language = language,
                            sessionState = testSessionState,
                            onLanguageSelected = { viewModel.setLanguage(it) },
                            onStartAiTest = { subj, ch, diff, count, mode, lang ->
                                viewModel.startAiTest(subj, ch, diff, count, mode, lang)
                            },
                            onStartInstantMock = { subj, lang ->
                                viewModel.startInstantMockTest(subj, lang)
                            },
                            onSelectMcqOption = { qIdx, optIdx -> viewModel.selectMcqOption(qIdx, optIdx) },
                            onUpdateWrittenAnswer = { qIdx, txt -> viewModel.updateWrittenAnswer(qIdx, txt) },
                            onJumpToQuestion = { idx -> viewModel.jumpToQuestion(idx) },
                            onSubmitTest = { viewModel.submitCurrentTest() },
                            onResetTest = { viewModel.resetTestSession() }
                        )
                    }
                    composable(Routes.PROGRESS) {
                        ProgressScreen(
                            language = language,
                            attemptsState = attemptsState,
                            chapterProgressState = chapterProgressState,
                            onDeleteAttempt = { viewModel.deleteTestAttempt(it) },
                            onLaunchTest = { navigateTopTab(Routes.AI_TEST) }
                        )
                    }
                    composable(Routes.STUDY_MATERIAL) {
                        StudyMaterialScreen(
                            language = language,
                            chapterProgressState = chapterProgressState,
                            onToggleChapterCompleted = { subj, ch, done, notesRead ->
                                viewModel.toggleChapterCompleted(subj, ch, done, notesRead)
                            },
                            onMarkNotesRead = { subj, ch, done ->
                                viewModel.markNotesRead(subj, ch, done)
                            },
                            onAskAiForChapter = { subj, ch ->
                                viewModel.seedChapterChatPrompt(subj.localizedName(language), ch.title)
                                navigateTopTab(Routes.AI_CHAT)
                            },
                            onBack = { navController.popBackStack() }
                        )
                    }
                    composable(Routes.ENGLISH_HUB) {
                        EnglishHubScreen(
                            feedbackState = englishFeedbackState,
                            onEvaluateWriting = { title, draft ->
                                viewModel.evaluateEnglishWriting(title, draft)
                            },
                            onResetFeedback = { viewModel.resetEnglishFeedback() },
                            onLaunchEnglishMcqTest = {
                                val englishSubject = SscCurriculumRepository.getSubjectById("english")
                                viewModel.startInstantMockTest(
                                    subject = englishSubject,
                                    language = language,
                                    overrideQuestions = EnglishLearningData.englishMcqQuestions,
                                    scopeTitle = "SSC English Grammar & Usage"
                                )
                                navigateTopTab(Routes.AI_TEST)
                            },
                            onBack = { navController.popBackStack() }
                        )
                    }
                    composable(Routes.PROFILE) {
                        ProfileScreen(
                            language = language,
                            profileState = profileState,
                            onSaveProfile = { name, mobile, school, lang, target, medium, cb ->
                                viewModel.saveStudentProfile(name, mobile, school, lang, target, medium, cb)
                            },
                            onBack = { navController.popBackStack() }
                        )
                    }
                }
            }
        }
    }
}
