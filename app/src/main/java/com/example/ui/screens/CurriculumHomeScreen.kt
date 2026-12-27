package com.example.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Extension
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.PlayCircleFilled
import androidx.compose.material.icons.filled.Quiz
import androidx.compose.material.icons.filled.SportsEsports
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.AssistChip
import androidx.compose.material3.AssistChipDefaults
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.curriculum.CurriculumBook
import com.example.data.curriculum.CurriculumLesson
import com.example.data.curriculum.SaudiCurriculumCatalog
import com.example.data.model.StudentProfile

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun CurriculumHomeScreen(
    profile: StudentProfile?,
    selectedGradeId: String,
    selectedLesson: CurriculumLesson,
    books: List<CurriculumBook>,
    onSelectGrade: (String) -> Unit,
    onSelectLesson: (CurriculumLesson) -> Unit,
    onSelectPreset: (String, Int) -> Unit,
    onNavigateToTab: (Int) -> Unit
) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("curriculum_home_list"),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // 1. Hero Student Progress & Motivation Card
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(
                    containerColor = Color(0xFF005B40)
                ),
                elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "أهلاً بك يا ${profile?.studentName ?: "بطل المعرفة"} 👋",
                                style = MaterialTheme.typography.headlineMedium,
                                color = Color.White
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            val gradeTitle = SaudiCurriculumCatalog.grades.find { it.id == selectedGradeId }?.title
                                ?: "الصف الأول المتوسط (السابع)"
                            Text(
                                text = "المنهج السعودي • $gradeTitle",
                                style = MaterialTheme.typography.bodyLarge,
                                color = Color(0xFFA7F3D0)
                            )
                        }
                        Image(
                            painter = painterResource(id = R.drawable.ic_hero_saudi_edu),
                            contentDescription = "طالب يتعلم",
                            modifier = Modifier
                                .size(84.dp)
                                .clip(RoundedCornerShape(16.dp)),
                            contentScale = ContentScale.Fit
                        )
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    // Stats bar (Stars, XP, Streak, Completed)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        StatBadgePill(
                            modifier = Modifier.weight(1f),
                            label = "النجوم",
                            value = "${profile?.stars ?: 10} ⭐",
                            bgColor = Color(0x33FBBF24)
                        )
                        StatBadgePill(
                            modifier = Modifier.weight(1f),
                            label = "نقاط الخبرة",
                            value = "${profile?.xp ?: 50} XP",
                            bgColor = Color(0x3360A5FA)
                        )
                        StatBadgePill(
                            modifier = Modifier.weight(1f),
                            label = "أيام الحماس",
                            value = "${profile?.streakDays ?: 1} 🔥",
                            bgColor = Color(0x33F87171)
                        )
                    }
                }
            }
        }

        // 2. Quick Featured Saudi Curriculum Tracks (Matching the 3 core user journeys)
        item {
            Text(
                text = "مسارات التعلم السريعة (أبرز دروس المنهج السعودي)",
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onBackground
            )
            Spacer(modifier = Modifier.height(8.dp))
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                QuickCurriculumShowcaseCard(
                    badgeText = "علوم الصف السابع • اختبار ذكي متكيف",
                    title = "البناء الضوئي والتنفس الخلوي (Photosynthesis)",
                    subtitle = "اختبار ذكي يتدرج في الصعوبة حسب إجاباتك مع ملخص نقاط القوة والتحسين",
                    accentColor = Color(0xFF059669),
                    buttonLabel = "ابدأ الاختبار الذكي",
                    tag = "preset_sci7_quiz",
                    onClick = { onSelectPreset("sci_7_photosynthesis", 2) }
                )
                QuickCurriculumShowcaseCard(
                    badgeText = "رياضيات الصف الخامس • تمارين تفاعلية",
                    title = "جمع الكسور وطرحها والعمليات الحسابية",
                    subtitle = "اختيار من متعدد، إكمال الفراغ، والسحب والإفلات مع تصحيح وتغذية راجعة فورية",
                    accentColor = Color(0xFF2563EB),
                    buttonLabel = "ابدأ التمارين التفاعلية",
                    tag = "preset_math5_exercises",
                    onClick = { onSelectPreset("math_5_fractions", 1) }
                )
                QuickCurriculumShowcaseCard(
                    badgeText = "الدراسات الإسلامية الصف الرابع • فيديوهات مشروحة",
                    title = "آداب المسجد وفضل صلاة الجماعة وأقسام التوحيد",
                    subtitle = "مكتبة فيديوهات تعليمية مصنفة حسب الموضوع مع شرح وأهم الفوائد",
                    accentColor = Color(0xFFD97706),
                    buttonLabel = "شاهد الفيديوهات المصنفة",
                    tag = "preset_isl4_videos",
                    onClick = { onSelectPreset("isl_4_mosque_prayer", 3) }
                )
            }
        }

        // 3. Saudi Grade Selector
        item {
            Text(
                text = "اختر الصف الدراسي في المنهج السعودي:",
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onBackground
            )
            Spacer(modifier = Modifier.height(8.dp))
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(SaudiCurriculumCatalog.grades, key = { it.id }) { grade ->
                    val isSelected = grade.id == selectedGradeId
                    FilterChip(
                        selected = isSelected,
                        onClick = { onSelectGrade(grade.id) },
                        label = {
                            Text(
                                text = "${grade.badgeEmoji} ${grade.title}",
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                            )
                        },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = MaterialTheme.colorScheme.primary,
                            selectedLabelColor = MaterialTheme.colorScheme.onPrimary
                        ),
                        modifier = Modifier.testTag("grade_chip_${grade.id}")
                    )
                }
            }
        }

        // 4. Currently Active Lesson Banner
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.secondaryContainer
                )
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.AutoAwesome,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.secondary
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "الدرس المختار حالياً: ${selectedLesson.title}",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSecondaryContainer
                        )
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = selectedLesson.summary,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSecondaryContainer
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = "أهم مفاهيم الدرس:",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSecondaryContainer
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    selectedLesson.keyConcepts.forEach { concept ->
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(vertical = 2.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.CheckCircle,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = concept,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSecondaryContainer
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(
                            onClick = { onNavigateToTab(1) },
                            modifier = Modifier.testTag("launch_exercises_btn")
                        ) {
                            Icon(Icons.Default.Extension, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("التمارين التفاعلية")
                        }
                        Button(
                            onClick = { onNavigateToTab(2) },
                            modifier = Modifier.testTag("launch_smart_quiz_btn")
                        ) {
                            Icon(Icons.Default.Quiz, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("اختبار المستوى الذكي")
                        }
                        FilledTonalButton(
                            onClick = { onNavigateToTab(3) },
                            modifier = Modifier.testTag("launch_videos_btn")
                        ) {
                            Icon(Icons.Default.PlayCircleFilled, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("فيديوهات الدرس")
                        }
                        FilledTonalButton(
                            onClick = { onNavigateToTab(4) },
                            modifier = Modifier.testTag("launch_games_btn")
                        ) {
                            Icon(Icons.Default.SportsEsports, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("الألعاب والمكافآت")
                        }
                    }
                }
            }
        }

        // 5. All Books for Selected Grade
        item {
            Text(
                text = "الكتب الدراسية المقررة لهذا الصف:",
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onBackground
            )
        }

        items(books, key = { it.id }) { book ->
            BookCardItem(
                book = book,
                selectedLessonId = selectedLesson.id,
                onSelectLesson = onSelectLesson,
                onNavigateToTab = onNavigateToTab
            )
        }
    }
}

@Composable
private fun StatBadgePill(
    modifier: Modifier = Modifier,
    label: String,
    value: String,
    bgColor: Color
) {
    Surface(
        modifier = modifier,
        color = bgColor,
        shape = RoundedCornerShape(14.dp)
    ) {
        Column(
            modifier = Modifier.padding(vertical = 10.dp, horizontal = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = value,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = Color.White
            )
            Text(
                text = label,
                style = MaterialTheme.typography.bodyMedium,
                color = Color(0xFFE2E8F0)
            )
        }
    }
}

@Composable
private fun QuickCurriculumShowcaseCard(
    badgeText: String,
    title: String,
    subtitle: String,
    accentColor: Color,
    buttonLabel: String,
    tag: String,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .testTag(tag),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .width(6.dp)
                    .height(74.dp)
                    .clip(RoundedCornerShape(4.dp))
                    .background(accentColor)
            )
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Surface(
                    color = accentColor.copy(alpha = 0.14f),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text(
                        text = badgeText,
                        style = MaterialTheme.typography.labelLarge,
                        color = accentColor,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(8.dp))
                Button(
                    onClick = onClick,
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text(buttonLabel)
                }
            }
        }
    }
}

@Composable
private fun BookCardItem(
    book: CurriculumBook,
    selectedLessonId: String,
    onSelectLesson: (CurriculumLesson) -> Unit,
    onNavigateToTab: (Int) -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(Color(book.colorHex).copy(alpha = 0.15f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.MenuBook,
                        contentDescription = null,
                        tint = Color(book.colorHex)
                    )
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = book.title,
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = book.subtitle,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            book.lessons.forEach { lesson ->
                val isCurrent = lesson.id == selectedLessonId
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = if (isCurrent) {
                        MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f)
                    } else {
                        MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onSelectLesson(lesson) }
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text(
                            text = lesson.unitTitle,
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = lesson.title,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            AssistChip(
                                onClick = {
                                    onSelectLesson(lesson)
                                    onNavigateToTab(1)
                                },
                                label = { Text("تمارين الدرس") },
                                leadingIcon = {
                                    Icon(Icons.Default.Extension, contentDescription = null, modifier = Modifier.size(16.dp))
                                }
                            )
                            AssistChip(
                                onClick = {
                                    onSelectLesson(lesson)
                                    onNavigateToTab(2)
                                },
                                label = { Text("الاختبار الذكي") },
                                leadingIcon = {
                                    Icon(Icons.Default.Quiz, contentDescription = null, modifier = Modifier.size(16.dp))
                                }
                            )
                            AssistChip(
                                onClick = {
                                    onSelectLesson(lesson)
                                    onNavigateToTab(3)
                                },
                                label = { Text("الفيديوهات") },
                                leadingIcon = {
                                    Icon(Icons.Default.PlayCircleFilled, contentDescription = null, modifier = Modifier.size(16.dp))
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}
