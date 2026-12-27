package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.TouchApp
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.curriculum.CurriculumLesson
import com.example.data.curriculum.DragDropExercise
import com.example.data.curriculum.FillBlankExercise
import com.example.data.curriculum.InteractiveExerciseSet
import com.example.data.curriculum.McqExercise
import com.example.ui.AiGenerationState

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun InteractiveExercisesScreen(
    lesson: CurriculumLesson,
    aiExercisesState: AiGenerationState<InteractiveExerciseSet>,
    onGenerateAiExercises: (String) -> Unit,
    onSelectPresetLesson: (String) -> Unit,
    onCompleteExerciseSet: (Int, Int, Int, String) -> Unit
) {
    val activeExerciseSet = when (aiExercisesState) {
        is AiGenerationState.Success -> aiExercisesState.data
        else -> lesson.exercises
    }

    var customTopicInput by remember { mutableStateOf("") }
    var selectedSectionTab by remember { mutableStateOf(0) } // 0 = All, 1 = MCQ, 2 = Fill Blank, 3 = Drag & Drop

    // Track user answers for immediate feedback
    val mcqAnswers = remember(activeExerciseSet) { mutableStateMapOf<String, Int>() }
    val fillBlankAnswers = remember(activeExerciseSet) { mutableStateMapOf<String, String>() }
    val dragDropAssignments = remember(activeExerciseSet) { mutableStateMapOf<String, String>() }
    var selectedDragItem by remember(activeExerciseSet) { mutableStateOf<String?>(null) }
    var rewardClaimed by remember(activeExerciseSet) { mutableStateOf(false) }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("interactive_exercises_list"),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Header & Quick Preset Switcher (especially 5th Grade Math)
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer
                )
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = activeExerciseSet.topicTitle,
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "تمارين تفاعلية شاملة (اختيار من متعدد • إكمال الفراغ • السحب والإفلات) مع تغذية راجعة فورية لكل إجابة!",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        FilledTonalButton(
                            onClick = { onSelectPresetLesson("math_5_fractions") },
                            modifier = Modifier.testTag("switch_math5_exercises")
                        ) {
                            Text("📐 رياضيات خامس (الكسور)")
                        }
                        FilledTonalButton(
                            onClick = { onSelectPresetLesson("sci_7_photosynthesis") }
                        ) {
                            Text("🔬 علوم سابع (البناء الضوئي)")
                        }
                        FilledTonalButton(
                            onClick = { onSelectPresetLesson("isl_4_mosque_prayer") }
                        ) {
                            Text("🕌 إسلامية رابع (آداب المسجد)")
                        }
                    }
                }
            }
        }

        // AI Custom Exercise Generator Card
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surface
                ),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.AutoAwesome,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.secondary
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "مولّد التمارين الذكي (لأي درس في المنهج السعودي)",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(
                        value = customTopicInput,
                        onValueChange = { customTopicInput = it },
                        label = { Text("اكتب الصف والمادة والدرس (مثال: رياضيات الصف الخامس - الكسور)") },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("ai_exercises_topic_input"),
                        singleLine = true
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Button(
                        onClick = { onGenerateAiExercises(customTopicInput) },
                        enabled = aiExercisesState !is AiGenerationState.Loading,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("generate_ai_exercises_button")
                    ) {
                        if (aiExercisesState is AiGenerationState.Loading) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(20.dp),
                                color = MaterialTheme.colorScheme.onPrimary,
                                strokeWidth = 2.dp
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("جاري توليد التمارين التفاعلية...")
                        } else {
                            Icon(Icons.Default.AutoAwesome, contentDescription = null)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("توليد تمارين تفاعلية جديدة بالذكاء الاصطناعي")
                        }
                    }
                    if (aiExercisesState is AiGenerationState.Error) {
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = aiExercisesState.message,
                            color = MaterialTheme.colorScheme.error,
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }
                }
            }
        }

        // Exercise Type Filter Tabs
        item {
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FilterChip(
                    selected = selectedSectionTab == 0,
                    onClick = { selectedSectionTab = 0 },
                    label = { Text("الكل") }
                )
                FilterChip(
                    selected = selectedSectionTab == 1,
                    onClick = { selectedSectionTab = 1 },
                    label = { Text("1. اختيار من متعدد") }
                )
                FilterChip(
                    selected = selectedSectionTab == 2,
                    onClick = { selectedSectionTab = 2 },
                    label = { Text("2. أكمل الفراغ") }
                )
                FilterChip(
                    selected = selectedSectionTab == 3,
                    onClick = { selectedSectionTab = 3 },
                    label = { Text("3. السحب والإفلات") }
                )
            }
        }

        // SECTION 1: Multiple-Choice Questions (اختيار من متعدد)
        if (selectedSectionTab == 0 || selectedSectionTab == 1) {
            item {
                Text(
                    text = "أولاً: أسئلة الاختيار من متعدد (مع التغذية الراجعة الفورية)",
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.primary
                )
            }
            activeExerciseSet.multipleChoiceList.forEachIndexed { index, mcq ->
                item(key = "mcq_${mcq.id}_$index") {
                    McqInteractiveCard(
                        index = index + 1,
                        mcq = mcq,
                        selectedOption = mcqAnswers[mcq.id],
                        onSelectOption = { optIndex -> mcqAnswers[mcq.id] = optIndex }
                    )
                }
            }
        }

        // SECTION 2: Fill-in-the-Blanks (أكمل الفراغ)
        if (selectedSectionTab == 0 || selectedSectionTab == 2) {
            item {
                Text(
                    text = "ثانياً: تمارين أكمل الفراغ التفاعلية",
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.secondary
                )
            }
            activeExerciseSet.fillInBlankList.forEachIndexed { index, fib ->
                item(key = "fib_${fib.id}_$index") {
                    FillBlankInteractiveCard(
                        index = index + 1,
                        exercise = fib,
                        chosenWord = fillBlankAnswers[fib.id],
                        onChooseWord = { word -> fillBlankAnswers[fib.id] = word }
                    )
                }
            }
        }

        // SECTION 3: Drag-and-Drop / Bucket Matching (السحب والإفلات والمطابقة)
        if (selectedSectionTab == 0 || selectedSectionTab == 3) {
            item {
                Text(
                    text = "ثالثاً: نشاط السحب والإفلات والمطابقة التفاعلي",
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.tertiary
                )
            }
            activeExerciseSet.dragAndDropList.forEach { ddExercise ->
                item(key = "dd_${ddExercise.id}") {
                    DragAndDropInteractiveCard(
                        exercise = ddExercise,
                        selectedItem = selectedDragItem,
                        assignments = dragDropAssignments,
                        onSelectDragItem = { item ->
                            selectedDragItem = if (selectedDragItem == item) null else item
                        },
                        onDropOnTarget = { targetCategory ->
                            val item = selectedDragItem
                            if (item != null) {
                                dragDropAssignments[targetCategory] = item
                                selectedDragItem = null
                            }
                        },
                        onReset = {
                            dragDropAssignments.clear()
                            selectedDragItem = null
                        }
                    )
                }
            }
        }

        // Claim Rewards & Save Progress Footer
        item {
            val totalItems = activeExerciseSet.multipleChoiceList.size +
                activeExerciseSet.fillInBlankList.size +
                activeExerciseSet.dragAndDropList.sumOf { it.pairs.size }

            val correctMcq = activeExerciseSet.multipleChoiceList.count { mcqAnswers[it.id] == it.correctIndex }
            val correctFib = activeExerciseSet.fillInBlankList.count { fillBlankAnswers[it.id] == it.correctWord }
            val correctDd = activeExerciseSet.dragAndDropList.sumOf { dd ->
                dd.pairs.count { pair -> dragDropAssignments[pair.targetCategory] == pair.itemText }
            }
            val totalCorrect = correctMcq + correctFib + correctDd
            val scorePercent = if (totalItems > 0) (totalCorrect * 100) / totalItems else 100

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.tertiaryContainer
                )
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "نتيجتك الحالية في التمارين التفاعلية: $totalCorrect من $totalItems ($scorePercent%)",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onTertiaryContainer
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Button(
                        onClick = {
                            rewardClaimed = true
                            val stars = (scorePercent / 10).coerceAtLeast(5)
                            val xp = stars * 5
                            onCompleteExerciseSet(
                                scorePercent,
                                totalItems.coerceAtLeast(1),
                                stars,
                                "أكمل التمارين التفاعلية (اختيار من متعدد، إكمال الفراغ، والسحب والإفلات) بنسبة $scorePercent%"
                            )
                        },
                        enabled = !rewardClaimed,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("claim_exercise_rewards_btn")
                    ) {
                        Icon(Icons.Default.EmojiEvents, contentDescription = null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            if (rewardClaimed) "تم حفظ النتيجة وإضافة النجوم لرصيدك! 🌟"
                            else "حفظ التمرين واستلام النجوم والمكافآت (+10 ⭐)"
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun McqInteractiveCard(
    index: Int,
    mcq: McqExercise,
    selectedOption: Int?,
    onSelectOption: (Int) -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = "سؤال $index: ${mcq.question}",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(10.dp))

            mcq.options.forEachIndexed { optIdx, optionText ->
                val isSelected = selectedOption == optIdx
                val isCorrectOption = optIdx == mcq.correctIndex
                val bgColor = when {
                    !isSelected -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
                    isCorrectOption -> Color(0xFFD1FAE5)
                    else -> Color(0xFFFEE2E2)
                }
                val borderColor = when {
                    !isSelected -> Color.Transparent
                    isCorrectOption -> Color(0xFF059669)
                    else -> Color(0xFFDC2626)
                }

                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = bgColor,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp)
                        .border(1.5.dp, borderColor, RoundedCornerShape(12.dp))
                        .clickable { onSelectOption(optIdx) }
                        .testTag("mcq_${mcq.id}_opt_$optIdx")
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = optionText,
                            style = MaterialTheme.typography.bodyLarge,
                            modifier = Modifier.weight(1f),
                            color = Color(0xFF1E293B)
                        )
                        if (isSelected) {
                            Icon(
                                imageVector = if (isCorrectOption) Icons.Default.CheckCircle else Icons.Default.Error,
                                contentDescription = null,
                                tint = if (isCorrectOption) Color(0xFF059669) else Color(0xFFDC2626)
                            )
                        }
                    }
                }
            }

            // Immediate Feedback Box
            AnimatedVisibility(visible = selectedOption != null) {
                val isCorrect = selectedOption == mcq.correctIndex
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = if (isCorrect) Color(0xFFECFDF5) else Color(0xFFFFFBEB),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 10.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = if (isCorrect) Icons.Default.CheckCircle else Icons.Default.Error,
                            contentDescription = null,
                            tint = if (isCorrect) Color(0xFF059669) else Color(0xFFD97706)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = if (isCorrect) mcq.correctFeedback else mcq.incorrectFeedback,
                            style = MaterialTheme.typography.bodyMedium,
                            color = Color(0xFF1E293B)
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun FillBlankInteractiveCard(
    index: Int,
    exercise: FillBlankExercise,
    chosenWord: String?,
    onChooseWord: (String) -> Unit
) {
    val displaySentence = if (chosenWord != null) {
        exercise.sentenceWithBlank.replace("____", " [ $chosenWord ] ")
    } else {
        exercise.sentenceWithBlank
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = "أكمل الفراغ ($index):",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.secondary
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = displaySentence,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = "اختر الكلمة المناسبة لملء الفراغ:",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(8.dp))
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                exercise.wordBank.forEach { word ->
                    val isSelected = chosenWord == word
                    FilterChip(
                        selected = isSelected,
                        onClick = { onChooseWord(word) },
                        label = {
                            Text(
                                text = word,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                            )
                        }
                    )
                }
            }

            AnimatedVisibility(visible = chosenWord != null) {
                val isCorrect = chosenWord == exercise.correctWord
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = if (isCorrect) Color(0xFFECFDF5) else Color(0xFFFFFBEB),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 10.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = if (isCorrect) Icons.Default.CheckCircle else Icons.Default.Error,
                            contentDescription = null,
                            tint = if (isCorrect) Color(0xFF059669) else Color(0xFFD97706)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = if (isCorrect) exercise.correctFeedback else exercise.incorrectFeedback,
                            style = MaterialTheme.typography.bodyMedium,
                            color = Color(0xFF1E293B)
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun DragAndDropInteractiveCard(
    exercise: DragDropExercise,
    selectedItem: String?,
    assignments: Map<String, String>,
    onSelectDragItem: (String) -> Unit,
    onDropOnTarget: (String) -> Unit,
    onReset: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = exercise.instruction,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.weight(1f)
                )
                OutlinedButton(onClick = onReset) {
                    Icon(Icons.Default.Refresh, contentDescription = "إعادة ضبط", modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("إعادة")
                }
            }

            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = "1️⃣ المس العنصر من الصندوق العلوي لسحبه، ثم 2️⃣ المس الخانة المناسبة بالأسفل لإفلاته فيها:",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(10.dp))

            // Draggable Source Items Tray
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                exercise.pairs.forEach { pair ->
                    val alreadyAssigned = assignments.values.contains(pair.itemText)
                    val isCurrentlySelected = selectedItem == pair.itemText
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = when {
                            isCurrentlySelected -> MaterialTheme.colorScheme.primary
                            alreadyAssigned -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f)
                            else -> MaterialTheme.colorScheme.secondaryContainer
                        },
                        modifier = Modifier
                            .clip(RoundedCornerShape(12.dp))
                            .clickable { onSelectDragItem(pair.itemText) }
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Default.TouchApp,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp),
                                tint = if (isCurrentlySelected) Color.White else MaterialTheme.colorScheme.onSecondaryContainer
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = pair.itemText,
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.Bold,
                                color = if (isCurrentlySelected) Color.White else MaterialTheme.colorScheme.onSecondaryContainer
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Drop Target Buckets
            exercise.pairs.forEach { pair ->
                val droppedItem = assignments[pair.targetCategory]
                val isCorrectMatch = droppedItem != null && droppedItem == pair.itemText
                val borderColor = when {
                    droppedItem == null -> MaterialTheme.colorScheme.outlineVariant
                    isCorrectMatch -> Color(0xFF059669)
                    else -> Color(0xFFDC2626)
                }
                val containerColor = when {
                    droppedItem == null -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f)
                    isCorrectMatch -> Color(0xFFECFDF5)
                    else -> Color(0xFFFEF2F2)
                }

                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = containerColor,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp)
                        .border(1.5.dp, borderColor, RoundedCornerShape(14.dp))
                        .clickable { onDropOnTarget(pair.targetCategory) }
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "الخانة: ${pair.targetCategory}",
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF1E293B),
                                modifier = Modifier.weight(1f)
                            )
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = if (droppedItem != null) Color.White else MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f)
                            ) {
                                Text(
                                    text = droppedItem ?: "أفلت العنصر هنا 📥",
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = if (droppedItem != null) Color(0xFF0F172A) else MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                )
                            }
                        }
                        if (droppedItem != null) {
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = if (isCorrectMatch) "✅ مطابقة صحيحة! أحسنت."
                                else "❌ غير مطابق تماماً، جرب سحب عنصر آخر لهذه الخانة.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = if (isCorrectMatch) Color(0xFF059669) else Color(0xFFDC2626)
                            )
                        }
                    }
                }
            }

            if (assignments.size == exercise.pairs.size) {
                val allMatch = exercise.pairs.all { assignments[it.targetCategory] == it.itemText }
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = if (allMatch) Color(0xFFECFDF5) else Color(0xFFFFFBEB),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 10.dp)
                ) {
                    Text(
                        text = if (allMatch) exercise.correctFeedback else exercise.incorrectFeedback,
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF1E293B),
                        modifier = Modifier.padding(12.dp)
                    )
                }
            }
        }
    }
}
