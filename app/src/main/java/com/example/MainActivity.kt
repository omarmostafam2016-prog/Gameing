package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Extension
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.PlayCircleFilled
import androidx.compose.material.icons.filled.Quiz
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.auth.configureAppCheck
import com.example.data.curriculum.SaudiCurriculumCatalog
import com.example.data.local.LocalLearningDatabase
import com.example.data.local.LocalStudentRepository
import com.example.ui.DataUiState
import com.example.ui.LearningViewModel
import com.example.ui.screens.CurriculumHomeScreen
import com.example.ui.screens.InteractiveExercisesScreen
import com.example.ui.screens.RewardsAndGamesScreen
import com.example.ui.screens.SmartAdaptiveQuizScreen
import com.example.ui.screens.VideosCatalogScreen
import com.example.ui.theme.MyApplicationTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // STEP 1: Configure App Check with launch intent before any UI or Firebase operations
        configureAppCheck(this, intent)

        enableEdgeToEdge()
        setContent {
            MyApplicationTheme {
                MainFeatureScreen()
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun MainFeatureScreen() {
    val viewModel: LearningViewModel = viewModel(
        factory = viewModelFactory {
            initializer {
                val app = checkNotNull(this[APPLICATION_KEY]) {
                    "APPLICATION_KEY missing from CreationExtras"
                }
                val db = LocalLearningDatabase.getInstance(app)
                LearningViewModel(
                    localRepository = LocalStudentRepository(db.learningDao())
                )
            }
        }
    )

    val profileState by viewModel.profileState.collectAsStateWithLifecycle()
    val hasSelectedGrade by viewModel.hasSelectedGrade.collectAsStateWithLifecycle()
    val assessmentsState by viewModel.assessmentsState.collectAsStateWithLifecycle()
    val selectedGradeId by viewModel.selectedGradeId.collectAsStateWithLifecycle()
    val selectedLesson by viewModel.selectedLesson.collectAsStateWithLifecycle()
    val aiQuizState by viewModel.aiQuizState.collectAsStateWithLifecycle()
    val aiExercisesState by viewModel.aiExercisesState.collectAsStateWithLifecycle()
    val aiVideosState by viewModel.aiVideosState.collectAsStateWithLifecycle()
    val rewardBanner by viewModel.rewardBannerMessage.collectAsStateWithLifecycle()

    val profile = (profileState as? DataUiState.Success)?.data
    val assessments = (assessmentsState as? DataUiState.Success)?.data.orEmpty()
    val books = remember(selectedGradeId) { SaudiCurriculumCatalog.getBooksForGrade(selectedGradeId) }

    var currentTab by rememberSaveable { mutableIntStateOf(0) }
    var showGradePickerDialog by rememberSaveable { mutableStateOf(false) }

    // Mandatory BackHandler for secondary tabs to return to Home screen
    if (currentTab != 0) {
        BackHandler {
            currentTab = 0
        }
    }

    // Show Grade & Curriculum Selector Dialog if user hasn't picked a grade yet or clicked the TopBar button
    if (!hasSelectedGrade || showGradePickerDialog) {
        GradeSelectionDialog(
            currentGradeId = selectedGradeId,
            currentStudentName = profile?.studentName ?: "بطل المعرفة",
            onConfirmGrade = { chosenGradeId, chosenName ->
                viewModel.selectGrade(chosenGradeId, chosenName)
                showGradePickerDialog = false
            },
            onDismiss = {
                if (!hasSelectedGrade) {
                    viewModel.selectGrade(selectedGradeId, profile?.studentName)
                }
                showGradePickerDialog = false
            }
        )
    }

    Scaffold(
        contentWindowInsets = WindowInsets.safeDrawing,
        topBar = {
            TopAppBar(
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = stringResource(R.string.app_name),
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Surface(
                            color = Color(0xFFFEF3C7),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Star,
                                    contentDescription = null,
                                    tint = Color(0xFFD97706),
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = "${profile?.stars ?: 15}",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = Color(0xFF78350F)
                                )
                            }
                        }
                    }
                },
                actions = {
                    val currentGradeObj = SaudiCurriculumCatalog.grades.find { it.id == selectedGradeId }
                    FilledTonalButton(
                        onClick = { showGradePickerDialog = true },
                        modifier = Modifier
                            .padding(end = 8.dp)
                            .testTag("open_grade_picker_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.School,
                            contentDescription = "تغيير الصف الدراسي",
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = currentGradeObj?.title ?: "اختر الصف",
                            style = MaterialTheme.typography.labelLarge
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface
                )
            )
        },
        bottomBar = {
            NavigationBar {
                NavigationBarItem(
                    selected = currentTab == 0,
                    onClick = { currentTab = 0 },
                    icon = { Icon(Icons.Default.MenuBook, contentDescription = null) },
                    label = { Text(stringResource(R.string.tab_curriculum)) },
                    modifier = Modifier.testTag("nav_tab_curriculum")
                )
                NavigationBarItem(
                    selected = currentTab == 1,
                    onClick = { currentTab = 1 },
                    icon = { Icon(Icons.Default.Extension, contentDescription = null) },
                    label = { Text(stringResource(R.string.tab_exercises)) },
                    modifier = Modifier.testTag("nav_tab_exercises")
                )
                NavigationBarItem(
                    selected = currentTab == 2,
                    onClick = { currentTab = 2 },
                    icon = { Icon(Icons.Default.Quiz, contentDescription = null) },
                    label = { Text(stringResource(R.string.tab_smart_quiz)) },
                    modifier = Modifier.testTag("nav_tab_smart_quiz")
                )
                NavigationBarItem(
                    selected = currentTab == 3,
                    onClick = { currentTab = 3 },
                    icon = { Icon(Icons.Default.PlayCircleFilled, contentDescription = null) },
                    label = { Text(stringResource(R.string.tab_videos)) },
                    modifier = Modifier.testTag("nav_tab_videos")
                )
                NavigationBarItem(
                    selected = currentTab == 4,
                    onClick = { currentTab = 4 },
                    icon = { Icon(Icons.Default.EmojiEvents, contentDescription = null) },
                    label = { Text(stringResource(R.string.tab_rewards)) },
                    modifier = Modifier.testTag("nav_tab_rewards")
                )
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            AnimatedVisibility(visible = rewardBanner != null) {
                Surface(
                    color = Color(0xFF059669),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 6.dp),
                    shape = RoundedCornerShape(14.dp),
                    onClick = { viewModel.clearRewardBanner() }
                ) {
                    Text(
                        text = rewardBanner ?: "",
                        color = Color.White,
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(12.dp)
                    )
                }
            }

            Box(modifier = Modifier.weight(1f)) {
                when (currentTab) {
                    0 -> CurriculumHomeScreen(
                        profile = profile,
                        selectedGradeId = selectedGradeId,
                        selectedLesson = selectedLesson,
                        books = books,
                        onSelectGrade = { viewModel.selectGrade(it) },
                        onSelectLesson = { viewModel.selectLesson(it) },
                        onSelectPreset = { presetId, targetTab ->
                            viewModel.selectPresetHighlight(presetId)
                            currentTab = targetTab
                        },
                        onNavigateToTab = { currentTab = it }
                    )

                    1 -> InteractiveExercisesScreen(
                        lesson = selectedLesson,
                        aiExercisesState = aiExercisesState,
                        onGenerateAiExercises = { topic -> viewModel.generateInteractiveExercisesWithAi(topic) },
                        onSelectPresetLesson = { presetId -> viewModel.selectPresetHighlight(presetId) },
                        onCompleteExerciseSet = { score, total, stars, summary ->
                            viewModel.recordCompletedActivity(
                                activityType = "exercise",
                                score = score,
                                totalQuestions = total,
                                maxDifficultyReached = "medium",
                                earnedStars = stars,
                                earnedXp = stars * 5,
                                improvementSummary = summary,
                                badgeToUnlock = "math_genius"
                            )
                        }
                    )

                    2 -> SmartAdaptiveQuizScreen(
                        lesson = selectedLesson,
                        aiQuizState = aiQuizState,
                        onGenerateAiQuiz = { topic -> viewModel.generateSmartAdaptiveQuizWithAi(topic) },
                        onSelectPhotosynthesisPreset = { viewModel.selectPresetHighlight("sci_7_photosynthesis") },
                        onQuizCompleted = { score, total, maxDiff, stars, xp, summary ->
                            viewModel.recordCompletedActivity(
                                activityType = "smart_quiz",
                                score = score,
                                totalQuestions = total,
                                maxDifficultyReached = maxDiff,
                                earnedStars = stars,
                                earnedXp = xp,
                                improvementSummary = summary,
                                badgeToUnlock = "science_star"
                            )
                        }
                    )

                    3 -> VideosCatalogScreen(
                        lesson = selectedLesson,
                        aiVideosState = aiVideosState,
                        onGenerateAiVideos = { topic -> viewModel.generateCategorizedVideosWithAi(topic) },
                        onSelectIslamicGrade4Preset = { viewModel.selectPresetHighlight("isl_4_mosque_prayer") },
                        onWatchVideoReward = { videoTitle ->
                            viewModel.recordCompletedActivity(
                                activityType = "exercise",
                                score = 100,
                                totalQuestions = 1,
                                maxDifficultyReached = "easy",
                                earnedStars = 5,
                                earnedXp = 25,
                                improvementSummary = "شاهد وراجع الفيديو التعليمي: $videoTitle",
                                badgeToUnlock = "islamic_light"
                            )
                        }
                    )

                    4 -> RewardsAndGamesScreen(
                        lesson = selectedLesson,
                        profile = profile,
                        assessments = assessments,
                        onWinGameReward = { stars, xp, badgeId ->
                            viewModel.recordCompletedActivity(
                                activityType = "game",
                                score = 100,
                                totalQuestions = 4,
                                maxDifficultyReached = "hard",
                                earnedStars = stars,
                                earnedXp = xp,
                                improvementSummary = "فاز في لعبة تحدي الذاكرة والمطابقة للدرس",
                                badgeToUnlock = badgeId
                            )
                        }
                    )
                }
            }
        }
    }
}

@Composable
private fun GradeSelectionDialog(
    currentGradeId: String,
    currentStudentName: String,
    onConfirmGrade: (String, String) -> Unit,
    onDismiss: () -> Unit
) {
    var tempGradeId by remember(currentGradeId) { mutableStateOf(currentGradeId) }
    var tempName by remember(currentStudentName) { mutableStateOf(currentStudentName) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = "اختر صفك الدراسي ومنهجك 🇸🇦",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = tempName,
                    onValueChange = { tempName = it },
                    label = { Text("اسم البطل / البطلة (اختياري)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "حدد الصف الدراسي لعرض الكتب والدروس والتمارين:",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                SaudiCurriculumCatalog.grades.forEach { grade ->
                    val isSelected = grade.id == tempGradeId
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { tempGradeId = grade.id }
                            .testTag("dialog_grade_${grade.id}"),
                        shape = RoundedCornerShape(14.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = if (isSelected) {
                                MaterialTheme.colorScheme.primaryContainer
                            } else {
                                MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
                            }
                        )
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column {
                                Text(
                                    text = "${grade.badgeEmoji} ${grade.title}",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = grade.stageName,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            if (isSelected) {
                                Text(
                                    text = "✅",
                                    style = MaterialTheme.typography.titleMedium
                                )
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { onConfirmGrade(tempGradeId, tempName) },
                modifier = Modifier.testTag("confirm_grade_selection_btn")
            ) {
                Text("ابدأ التعلم الآن 🚀")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("إغلاق")
            }
        }
    )
}
