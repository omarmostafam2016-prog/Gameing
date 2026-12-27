package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Error
import androidx.compose.material.icons.filled.Insights
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.curriculum.AdaptiveQuizQuestion
import com.example.data.curriculum.CurriculumLesson
import com.example.data.curriculum.QuestionDifficulty
import com.example.ui.AiGenerationState

private data class AnsweredAdaptiveStep(
    val question: AdaptiveQuizQuestion,
    val selectedOption: Int,
    val isCorrect: Boolean
)

@Composable
fun SmartAdaptiveQuizScreen(
    lesson: CurriculumLesson,
    aiQuizState: AiGenerationState<List<AdaptiveQuizQuestion>>,
    onGenerateAiQuiz: (String) -> Unit,
    onSelectPhotosynthesisPreset: () -> Unit,
    onQuizCompleted: (
        scorePercent: Int,
        totalQuestions: Int,
        maxDifficultyReached: String,
        earnedStars: Int,
        earnedXp: Int,
        improvementSummary: String
    ) -> Unit
) {
    val questionPool = when (aiQuizState) {
        is AiGenerationState.Success -> aiQuizState.data
        else -> lesson.adaptiveQuestions
    }

    var customTopic by remember { mutableStateOf("") }
    var currentDifficulty by remember(questionPool) { mutableStateOf(QuestionDifficulty.EASY) }
    var maxDifficultyReached by remember(questionPool) { mutableStateOf(QuestionDifficulty.EASY) }
    val answeredSteps = remember(questionPool) { mutableStateListOf<AnsweredAdaptiveStep>() }
    val usedQuestionIds = remember(questionPool) { mutableStateListOf<String>() }

    // Select the next question matching currentDifficulty (or closest available)
    val currentQuestion: AdaptiveQuizQuestion? = remember(questionPool, currentDifficulty, usedQuestionIds.size) {
        questionPool.firstOrNull { it.difficulty == currentDifficulty && !usedQuestionIds.contains(it.id) }
            ?: questionPool.firstOrNull { !usedQuestionIds.contains(it.id) }
    }

    var selectedOptionIndex by remember(currentQuestion?.id) { mutableIntStateOf(-1) }
    var hasSubmittedCurrent by remember(currentQuestion?.id) { mutableStateOf(false) }
    var isQuizFinished by remember(questionPool) { mutableStateOf(false) }
    var resultsSaved by remember(questionPool) { mutableStateOf(false) }

    val totalTargetQuestions = questionPool.size.coerceAtMost(5).coerceAtLeast(1)

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("smart_adaptive_quiz_list"),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // 1. Header Banner explaining the Smart Adaptive Quiz Engine
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(
                    containerColor = Color(0xFF1E3A8A)
                )
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.TrendingUp,
                            contentDescription = null,
                            tint = Color(0xFFFBBF24)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "اختبار قياس المستوى الذكي المتكيف",
                            style = MaterialTheme.typography.titleLarge,
                            color = Color.White
                        )
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "الموضوع الحالي: ${lesson.title} (${lesson.bookTitle})",
                        style = MaterialTheme.typography.bodyLarge,
                        color = Color(0xFFBFDBFE),
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "يتكيف الاختبار تلقائياً مع إجاباتك: الإجابة الصحيحة ترفع مستوى التحدي (سهل ⬅ متوسط ⬅ متقدم)، وفي النهاية تحصل على تقرير تشخيصي لنقاط القوة والمهارات التي تحتاج إلى تحسين!",
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color(0xFFE2E8F0)
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    FilledTonalButton(
                        onClick = onSelectPhotosynthesisPreset,
                        modifier = Modifier.testTag("preset_photosynthesis_quiz_btn")
                    ) {
                        Text("🔬 اختبار علوم الصف السابع: البناء الضوئي (Photosynthesis)")
                    }
                }
            }
        }

        // 2. AI Smart Quiz Generator for any topic
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "توليد اختبار ذكي مخصص بالذكاء الاصطناعي لأي درس:",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(
                        value = customTopic,
                        onValueChange = { customTopic = it },
                        label = { Text("مثال: علوم الصف السابع - البناء الضوئي / رياضيات خامس") },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("ai_quiz_topic_input"),
                        singleLine = true
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Button(
                        onClick = { onGenerateAiQuiz(customTopic) },
                        enabled = aiQuizState !is AiGenerationState.Loading,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("generate_ai_quiz_button")
                    ) {
                        if (aiQuizState is AiGenerationState.Loading) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(20.dp),
                                color = MaterialTheme.colorScheme.onPrimary,
                                strokeWidth = 2.dp
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("جاري إعداد الأسئلة المتكيفة بالذكاء الاصطناعي...")
                        } else {
                            Icon(Icons.Default.AutoAwesome, contentDescription = null)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("توليد اختبار ذكي متكيف بالذكاء الاصطناعي")
                        }
                    }
                    if (aiQuizState is AiGenerationState.Error) {
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = aiQuizState.message,
                            color = MaterialTheme.colorScheme.error,
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }
                }
            }
        }

        // 3. Active Adaptive Question OR Final Diagnostic Summary
        if (!isQuizFinished && currentQuestion != null) {
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
                ) {
                    Column(modifier = Modifier.padding(18.dp)) {
                        // Progress & Difficulty Pill
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "السؤال ${answeredSteps.size + 1} من $totalTargetQuestions",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                            DifficultyBadge(difficulty = currentQuestion.difficulty)
                        }

                        Spacer(modifier = Modifier.height(8.dp))
                        LinearProgressIndicator(
                            progress = { (answeredSteps.size.toFloat() / totalTargetQuestions.toFloat()).coerceIn(0f, 1f) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(8.dp)
                        )

                        Spacer(modifier = Modifier.height(10.dp))
                        Surface(
                            color = MaterialTheme.colorScheme.secondaryContainer,
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text(
                                text = "المهارة المقاسة: ${currentQuestion.skillTag}",
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.onSecondaryContainer,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }

                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = currentQuestion.question,
                            style = MaterialTheme.typography.titleLarge
                        )

                        Spacer(modifier = Modifier.height(12.dp))
                        currentQuestion.options.forEachIndexed { idx, optText ->
                            val isSelected = selectedOptionIndex == idx
                            val isCorrectOption = idx == currentQuestion.correctIndex
                            val bgColor = when {
                                !hasSubmittedCurrent && isSelected -> MaterialTheme.colorScheme.primaryContainer
                                !hasSubmittedCurrent -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f)
                                isCorrectOption -> Color(0xFFD1FAE5)
                                isSelected && !isCorrectOption -> Color(0xFFFEE2E2)
                                else -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f)
                            }
                            val borderColor = when {
                                !hasSubmittedCurrent && isSelected -> MaterialTheme.colorScheme.primary
                                hasSubmittedCurrent && isCorrectOption -> Color(0xFF059669)
                                hasSubmittedCurrent && isSelected -> Color(0xFFDC2626)
                                else -> Color.Transparent
                            }

                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = bgColor,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 4.dp)
                                    .border(1.5.dp, borderColor, RoundedCornerShape(14.dp))
                                    .clickable(enabled = !hasSubmittedCurrent) {
                                        selectedOptionIndex = idx
                                    }
                                    .testTag("adaptive_opt_$idx")
                            ) {
                                Row(
                                    modifier = Modifier.padding(14.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = optText,
                                        style = MaterialTheme.typography.bodyLarge,
                                        modifier = Modifier.weight(1f),
                                        color = Color(0xFF0F172A)
                                    )
                                    if (hasSubmittedCurrent && (isCorrectOption || isSelected)) {
                                        Icon(
                                            imageVector = if (isCorrectOption) Icons.Default.CheckCircle else Icons.Default.Error,
                                            contentDescription = null,
                                            tint = if (isCorrectOption) Color(0xFF059669) else Color(0xFFDC2626)
                                        )
                                    }
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(14.dp))

                        if (!hasSubmittedCurrent) {
                            Button(
                                onClick = {
                                    if (selectedOptionIndex >= 0) {
                                        hasSubmittedCurrent = true
                                    }
                                },
                                enabled = selectedOptionIndex >= 0,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("submit_adaptive_answer_btn")
                            ) {
                                Text("تأكيد الإجابة ومعرفة التقييم الذكي")
                            }
                        } else {
                            val isCorrect = selectedOptionIndex == currentQuestion.correctIndex
                            val nextDifficultyPreview = if (isCorrect) {
                                when (currentQuestion.difficulty) {
                                    QuestionDifficulty.EASY -> "يرتفع المستوى إلى: متوسط 📈"
                                    QuestionDifficulty.MEDIUM -> "يرتفع المستوى إلى: متقدم (ذكي) 🚀"
                                    QuestionDifficulty.HARD -> "يستمر في المستوى المتقدم 🏆"
                                }
                            } else {
                                when (currentQuestion.difficulty) {
                                    QuestionDifficulty.HARD -> "يتدرج المستوى إلى: متوسط لتثبيت المفهوم 💡"
                                    else -> "يستمر في المستوى التدريبي لتثبيت المهارة 🌱"
                                }
                            }

                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = if (isCorrect) Color(0xFFECFDF5) else Color(0xFFFFFBEB),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(modifier = Modifier.padding(14.dp)) {
                                    Text(
                                        text = if (isCorrect) "✅ إجابة صحيحة! أحسنت يا بطل!" else "💡 إجابة غير دقيقة — راجع الشرح لتتقن المهارة:",
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = if (isCorrect) Color(0xFF065F46) else Color(0xFF92400E)
                                    )
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = currentQuestion.explanation,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = Color(0xFF1E293B)
                                    )
                                    Spacer(modifier = Modifier.height(6.dp))
                                    Text(
                                        text = "التكيف الذكي للسؤال القادم: $nextDifficultyPreview",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(12.dp))
                            Button(
                                onClick = {
                                    val wasCorrect = selectedOptionIndex == currentQuestion.correctIndex
                                    answeredSteps.add(
                                        AnsweredAdaptiveStep(
                                            question = currentQuestion,
                                            selectedOption = selectedOptionIndex,
                                            isCorrect = wasCorrect
                                        )
                                    )
                                    usedQuestionIds.add(currentQuestion.id)

                                    if (wasCorrect) {
                                        currentDifficulty = when (currentQuestion.difficulty) {
                                            QuestionDifficulty.EASY -> QuestionDifficulty.MEDIUM
                                            QuestionDifficulty.MEDIUM -> QuestionDifficulty.HARD
                                            QuestionDifficulty.HARD -> QuestionDifficulty.HARD
                                        }
                                        if (currentDifficulty.points > maxDifficultyReached.points) {
                                            maxDifficultyReached = currentDifficulty
                                        }
                                    } else {
                                        currentDifficulty = when (currentQuestion.difficulty) {
                                            QuestionDifficulty.HARD -> QuestionDifficulty.MEDIUM
                                            QuestionDifficulty.MEDIUM -> QuestionDifficulty.EASY
                                            QuestionDifficulty.EASY -> QuestionDifficulty.EASY
                                        }
                                    }

                                    if (answeredSteps.size >= totalTargetQuestions || usedQuestionIds.size >= questionPool.size) {
                                        isQuizFinished = true
                                    }
                                },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("next_adaptive_question_btn")
                            ) {
                                Text(
                                    if (answeredSteps.size + 1 >= totalTargetQuestions)
                                        "عرض تقرير الأداء الذكي ونقاط التحسين 📊"
                                    else "السؤال المتكيف التالي ⬅"
                                )
                            }
                        }
                    }
                }
            }
        } else {
            // 4. Diagnostic Performance & Areas Needing Improvement Summary Card
            item {
                val totalAnswered = answeredSteps.size.coerceAtLeast(1)
                val correctCount = answeredSteps.count { it.isCorrect }
                val scorePercent = (correctCount * 100) / totalAnswered
                val strongSkills = answeredSteps.filter { it.isCorrect }.map { it.question.skillTag }.distinct()
                val weakSkills = answeredSteps.filter { !it.isCorrect }.map { it.question.skillTag }.distinct()
                val earnedStars = (scorePercent / 8).coerceAtLeast(5)
                val earnedXp = earnedStars * 6

                val summaryText = buildString {
                    append("النتيجة: $scorePercent% ($correctCount/$totalAnswered). ")
                    append("أعلى مستوى صعوبة تم الوصول إليه: ${maxDifficultyReached.arabicLabel}. ")
                    if (weakSkills.isNotEmpty()) {
                        append("المهارات التي تحتاج إلى تحسين: ${weakSkills.joinToString("، ")}.")
                    } else {
                        append("أتقنت جميع مهارات الدرس بامتياز!")
                    }
                }

                // Automatically save once on finish
                if (!resultsSaved) {
                    resultsSaved = true
                    onQuizCompleted(
                        scorePercent,
                        totalAnswered,
                        maxDifficultyReached.key,
                        earnedStars,
                        earnedXp,
                        summaryText
                    )
                }

                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("adaptive_quiz_summary_card"),
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
                ) {
                    Column(modifier = Modifier.padding(20.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.Insights,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(30.dp)
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Text(
                                text = "تقرير قياس مستوى الأداء الذكي",
                                style = MaterialTheme.typography.headlineMedium,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }

                        Spacer(modifier = Modifier.height(12.dp))
                        Surface(
                            color = MaterialTheme.colorScheme.primaryContainer,
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(16.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column {
                                    Text(
                                        text = "الدرجة النهائية: $scorePercent%",
                                        style = MaterialTheme.typography.titleLarge,
                                        color = MaterialTheme.colorScheme.onPrimaryContainer
                                    )
                                    Text(
                                        text = "أعلى مستوى صعوبة: ${maxDifficultyReached.arabicLabel}",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onPrimaryContainer
                                    )
                                }
                                Surface(
                                    color = Color(0xFFFBBF24),
                                    shape = RoundedCornerShape(12.dp)
                                ) {
                                    Text(
                                        text = "+$earnedStars ⭐  +$earnedXp XP",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = Color(0xFF451A03),
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(16.dp))
                        Text(
                            text = "🌟 نقاط القوة والمهارات المتقنة:",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF059669)
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        if (strongSkills.isEmpty()) {
                            Text(
                                text = "• بداية جيدة! ننصح بمشاهدة فيديو الدرس ثم إعادة المحاولة.",
                                style = MaterialTheme.typography.bodyMedium
                            )
                        } else {
                            strongSkills.forEach { skill ->
                                Text(
                                    text = "✅ $skill",
                                    style = MaterialTheme.typography.bodyMedium,
                                    modifier = Modifier.padding(vertical = 2.dp)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(14.dp))
                        Text(
                            text = "🎯 مجالات ومهارات تحتاج إلى تحسين ومراجعة:",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFFD97706)
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        if (weakSkills.isEmpty()) {
                            Text(
                                text = "🎉 ما شاء الله! لم تظهر أي نقاط ضعف في هذا الاختبار؛ أنت جاهز للمستوى المتقدم.",
                                style = MaterialTheme.typography.bodyMedium
                            )
                        } else {
                            weakSkills.forEach { skill ->
                                Text(
                                    text = "📌 مراجعة مهارة: $skill (ننصح بمشاهدة شرح الفيديو وحل تمرين السحب والإفلات الخاص بها).",
                                    style = MaterialTheme.typography.bodyMedium,
                                    modifier = Modifier.padding(vertical = 2.dp)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(18.dp))
                        OutlinedButton(
                            onClick = {
                                answeredSteps.clear()
                                usedQuestionIds.clear()
                                currentDifficulty = QuestionDifficulty.EASY
                                maxDifficultyReached = QuestionDifficulty.EASY
                                isQuizFinished = false
                                resultsSaved = false
                            },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Icon(Icons.Default.Refresh, contentDescription = null)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("إعادة الاختبار الذكي لرفع مستواك")
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun DifficultyBadge(difficulty: QuestionDifficulty) {
    val bgColor = when (difficulty) {
        QuestionDifficulty.EASY -> Color(0xFFD1FAE5)
        QuestionDifficulty.MEDIUM -> Color(0xFFFEF3C7)
        QuestionDifficulty.HARD -> Color(0xFFEDE9FE)
    }
    val textColor = when (difficulty) {
        QuestionDifficulty.EASY -> Color(0xFF065F46)
        QuestionDifficulty.MEDIUM -> Color(0xFF92400E)
        QuestionDifficulty.HARD -> Color(0xFF5B21B6)
    }
    Surface(
        color = bgColor,
        shape = RoundedCornerShape(10.dp)
    ) {
        Text(
            text = difficulty.arabicLabel,
            style = MaterialTheme.typography.labelLarge,
            color = textColor,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
        )
    }
}
