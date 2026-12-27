package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.OpenInNew
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.PlayCircleFilled
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.SportsEsports
import androidx.compose.material.icons.filled.Star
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
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.curriculum.CurriculumLesson
import com.example.data.curriculum.EducationalVideo
import com.example.data.curriculum.SaudiCurriculumCatalog
import com.example.data.model.AssessmentAttempt
import com.example.data.model.StudentProfile
import com.example.ui.AiGenerationState

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun VideosCatalogScreen(
    lesson: CurriculumLesson,
    aiVideosState: AiGenerationState<List<EducationalVideo>>,
    onGenerateAiVideos: (String) -> Unit,
    onSelectIslamicGrade4Preset: () -> Unit,
    onWatchVideoReward: (String) -> Unit
) {
    val context = LocalContext.current
    val videos = when (aiVideosState) {
        is AiGenerationState.Success -> aiVideosState.data
        else -> lesson.videos
    }

    val categories = remember(videos) {
        listOf("الكل") + videos.map { it.category }.distinct()
    }
    var selectedCategory by remember(videos) { mutableStateOf("الكل") }
    var activeWatchingVideo by remember { mutableStateOf<EducationalVideo?>(null) }
    var customVideoTopic by remember { mutableStateOf("") }

    val filteredVideos = if (selectedCategory == "الكل") {
        videos
    } else {
        videos.filter { it.category == selectedCategory }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("videos_catalog_list"),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Header Card
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFF78350F))
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.PlayCircleFilled,
                            contentDescription = null,
                            tint = Color(0xFFFDE047),
                            modifier = Modifier.size(28.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "مكتبة الفيديوهات التعليمية المصنفة",
                            style = MaterialTheme.typography.titleLarge,
                            color = Color.White
                        )
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "الدرس الحالي: ${lesson.title} (${lesson.bookTitle})",
                        style = MaterialTheme.typography.bodyLarge,
                        color = Color(0xFFFEF3C7),
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    FilledTonalButton(
                        onClick = onSelectIslamicGrade4Preset,
                        modifier = Modifier.testTag("preset_islamic4_videos_btn")
                    ) {
                        Text("🕌 عرض فيديوهات الدراسات الإسلامية - الصف الرابع الابتدائي")
                    }
                }
            }
        }

        // AI Video Finder & Categorizer
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "البحث وتصنيف فيديوهات المنهج السعودي بالذكاء الاصطناعي:",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(
                        value = customVideoTopic,
                        onValueChange = { customVideoTopic = it },
                        label = { Text("مثال: الدراسات الإسلامية الصف الرابع / علوم الصف السابع") },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("ai_video_topic_input"),
                        singleLine = true
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Button(
                        onClick = { onGenerateAiVideos(customVideoTopic) },
                        enabled = aiVideosState !is AiGenerationState.Loading,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("generate_ai_videos_button")
                    ) {
                        if (aiVideosState is AiGenerationState.Loading) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(20.dp),
                                color = MaterialTheme.colorScheme.onPrimary,
                                strokeWidth = 2.dp
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("جاري تصنيف الفيديوهات التعليمية...")
                        } else {
                            Icon(Icons.Default.AutoAwesome, contentDescription = null)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("البحث وتصنيف فيديوهات الدرس بالذكاء الاصطناعي")
                        }
                    }
                }
            }
        }

        // Category Filter Chips
        item {
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                categories.forEach { cat ->
                    FilterChip(
                        selected = selectedCategory == cat,
                        onClick = { selectedCategory = cat },
                        label = { Text(cat) }
                    )
                }
            }
        }

        // Active In-App Lesson Video Player Card (when a video is selected)
        if (activeWatchingVideo != null) {
            item {
                val vid = activeWatchingVideo!!
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFF0F172A))
                ) {
                    Column(modifier = Modifier.padding(18.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Surface(
                                color = Color(0xFF10B981),
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                Text(
                                    text = "مشغل ملخص الدرس المرئي التفاعلي ▶",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = Color.White,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                )
                            }
                            Text(
                                text = "المدة: ${vid.durationText}",
                                style = MaterialTheme.typography.bodyMedium,
                                color = Color(0xFF94A3B8)
                            )
                        }
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = vid.title,
                            style = MaterialTheme.typography.titleLarge,
                            color = Color.White
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = vid.description,
                            style = MaterialTheme.typography.bodyMedium,
                            color = Color(0xFFCBD5E1)
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = "أهم الفوائد والنقاط المشروحة في هذا الفيديو:",
                            style = MaterialTheme.typography.labelLarge,
                            color = Color(0xFFFBBF24)
                        )
                        vid.keyTakeaways.forEach { point ->
                            Text(
                                text = "• $point",
                                style = MaterialTheme.typography.bodyMedium,
                                color = Color.White,
                                modifier = Modifier.padding(vertical = 2.dp)
                            )
                        }
                        Spacer(modifier = Modifier.height(12.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Button(
                                onClick = {
                                    onWatchVideoReward(vid.title)
                                },
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(Icons.Default.Star, contentDescription = null)
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("أتممت المشاهدة (+5 ⭐)")
                            }
                            OutlinedButton(
                                onClick = {
                                    try {
                                        val intent = Intent(Intent.ACTION_VIEW, Uri.parse(vid.searchQueryUrl))
                                        context.startActivity(intent)
                                    } catch (_: Exception) {
                                    }
                                }
                            ) {
                                Icon(Icons.Default.OpenInNew, contentDescription = null, tint = Color.White)
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("يوتيوب / عين", color = Color.White)
                            }
                        }
                    }
                }
            }
        }

        // Video Items List
        items(filteredVideos, key = { it.id }) { video ->
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { activeWatchingVideo = video },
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
                        Surface(
                            color = MaterialTheme.colorScheme.primaryContainer,
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text(
                                text = video.category,
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.onPrimaryContainer,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }
                        Text(
                            text = "⏱ ${video.durationText}",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = video.title,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = video.channelName,
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = video.description,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(
                            onClick = { activeWatchingVideo = video }
                        ) {
                            Icon(Icons.Default.PlayArrow, contentDescription = null)
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("عرض الشرح والملخص")
                        }
                        FilledTonalButton(
                            onClick = {
                                try {
                                    val intent = Intent(Intent.ACTION_VIEW, Uri.parse(video.searchQueryUrl))
                                    context.startActivity(intent)
                                } catch (_: Exception) {
                                }
                            }
                        ) {
                            Icon(Icons.Default.OpenInNew, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("فتح في قناة عين")
                        }
                    }
                }
            }
        }
    }
}

private data class MemoryCardTile(
    val uniqueId: Int,
    val pairId: String,
    val text: String,
    val isConcept: Boolean
)

@Composable
fun RewardsAndGamesScreen(
    lesson: CurriculumLesson,
    profile: StudentProfile?,
    assessments: List<AssessmentAttempt>,
    onWinGameReward: (Int, Int, String) -> Unit
) {
    // Prepare memory game cards from the current lesson's memoryPairs
    val memoryDeck = remember(lesson.id) {
        val tiles = mutableListOf<MemoryCardTile>()
        var idx = 0
        lesson.memoryPairs.forEach { pair ->
            tiles.add(MemoryCardTile(idx++, pair.id, pair.concept, true))
            tiles.add(MemoryCardTile(idx++, pair.id, pair.matchText, false))
        }
        tiles.shuffled()
    }

    val matchedPairIds = remember(lesson.id) { mutableStateListOf<String>() }
    var firstFlippedIndex by remember(lesson.id) { mutableIntStateOf(-1) }
    var secondFlippedIndex by remember(lesson.id) { mutableIntStateOf(-1) }
    var movesCount by remember(lesson.id) { mutableIntStateOf(0) }
    var gameRewardClaimed by remember(lesson.id) { mutableStateOf(false) }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("rewards_and_games_list"),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // 1. Rewards & Trophy Header Card
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFF312E81))
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "صندوق المكافآت والألعاب التعليمية 🏆",
                            style = MaterialTheme.typography.titleLarge,
                            color = Color.White
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "رصيدك الحالي: ${profile?.stars ?: 10} نجمة ⭐ • ${profile?.xp ?: 50} XP",
                            style = MaterialTheme.typography.titleMedium,
                            color = Color(0xFFFDE047),
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "الدروس والاختبارات المنجزة: ${profile?.completedLessonsCount ?: 0}",
                            style = MaterialTheme.typography.bodyMedium,
                            color = Color(0xFFE0E7FF)
                        )
                    }
                    Image(
                        painter = painterResource(id = R.drawable.ic_reward_chest),
                        contentDescription = "كأس المكافآت",
                        modifier = Modifier.size(76.dp),
                        contentScale = ContentScale.Fit
                    )
                }
            }
        }

        // 2. Interactive Educational Game: Memory Match Challenge
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.SportsEsports,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "لعبة تحدي الذاكرة والمطابقة للدرس",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        OutlinedButton(
                            onClick = {
                                matchedPairIds.clear()
                                firstFlippedIndex = -1
                                secondFlippedIndex = -1
                                movesCount = 0
                                gameRewardClaimed = false
                            }
                        ) {
                            Icon(Icons.Default.Refresh, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("جولة جديدة")
                        }
                    }

                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "طابق كل مفهوم في (${lesson.title}) بمعناه الصحيح لتربح +15 نجمة! (المحاولات: $movesCount)",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(12.dp))

                    // 2-column grid of memory cards
                    val rows = memoryDeck.chunked(2)
                    rows.forEach { rowTiles ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            rowTiles.forEach { tile ->
                                val tileIndex = memoryDeck.indexOf(tile)
                                val isMatched = matchedPairIds.contains(tile.pairId)
                                val isFlipped = isMatched || tileIndex == firstFlippedIndex || tileIndex == secondFlippedIndex

                                Surface(
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(84.dp)
                                        .clip(RoundedCornerShape(14.dp))
                                        .clickable(enabled = !isMatched) {
                                            if (firstFlippedIndex == -1) {
                                                firstFlippedIndex = tileIndex
                                            } else if (secondFlippedIndex == -1 && tileIndex != firstFlippedIndex) {
                                                secondFlippedIndex = tileIndex
                                                movesCount++
                                                val firstTile = memoryDeck[firstFlippedIndex]
                                                if (firstTile.pairId == tile.pairId) {
                                                    matchedPairIds.add(tile.pairId)
                                                    firstFlippedIndex = -1
                                                    secondFlippedIndex = -1
                                                }
                                            } else {
                                                firstFlippedIndex = tileIndex
                                                secondFlippedIndex = -1
                                            }
                                        },
                                    color = when {
                                        isMatched -> Color(0xFFD1FAE5)
                                        isFlipped -> MaterialTheme.colorScheme.primaryContainer
                                        else -> MaterialTheme.colorScheme.secondaryContainer
                                    },
                                    shape = RoundedCornerShape(14.dp)
                                ) {
                                    Box(
                                        contentAlignment = Alignment.Center,
                                        modifier = Modifier.padding(8.dp)
                                    ) {
                                        Text(
                                            text = if (isFlipped) tile.text else "❓ اضغط للكشف",
                                            style = MaterialTheme.typography.bodyMedium,
                                            fontWeight = FontWeight.Bold,
                                            textAlign = TextAlign.Center,
                                            color = if (isMatched) Color(0xFF065F46) else MaterialTheme.colorScheme.onSecondaryContainer
                                        )
                                    }
                                }
                            }
                        }
                    }

                    if (matchedPairIds.size == lesson.memoryPairs.size && lesson.memoryPairs.isNotEmpty()) {
                        Spacer(modifier = Modifier.height(12.dp))
                        Button(
                            onClick = {
                                gameRewardClaimed = true
                                onWinGameReward(15, 80, "game_champion")
                            },
                            enabled = !gameRewardClaimed,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("claim_game_reward_btn")
                        ) {
                            Icon(Icons.Default.EmojiEvents, contentDescription = null)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                if (gameRewardClaimed) "تمت إضافة +15 نجمة ووسام بطل الألعاب! 🎉"
                                else "فزت باللعبة! استلم +15 نجمة و +80 XP 🏆"
                            )
                        }
                    }
                }
            }
        }

        // 3. Badges & Achievements Showcase
        item {
            Text(
                text = "أوسمة الأبطال ومكافآت التميز:",
                style = MaterialTheme.typography.titleLarge
            )
        }

        items(SaudiCurriculumCatalog.rewardBadges, key = { it.id }) { badge ->
            val currentStars = (profile?.stars ?: 10L).toInt()
            val isUnlocked = currentStars >= badge.requiredStars ||
                (profile?.unlockedBadges?.contains(badge.id) == true)

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(
                    containerColor = if (isUnlocked) MaterialTheme.colorScheme.surface else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f)
                )
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .clip(CircleShape)
                            .background(if (isUnlocked) Color(0xFFFEF3C7) else Color(0xFFE2E8F0)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = if (isUnlocked) Icons.Default.EmojiEvents else Icons.Default.Lock,
                            contentDescription = null,
                            tint = if (isUnlocked) Color(0xFFD97706) else Color(0xFF64748B)
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = badge.title,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = badge.description,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Surface(
                        color = if (isUnlocked) Color(0xFFD1FAE5) else MaterialTheme.colorScheme.secondaryContainer,
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Text(
                            text = if (isUnlocked) "مفتوح ✅" else "${badge.requiredStars} ⭐",
                            style = MaterialTheme.typography.labelLarge,
                            color = if (isUnlocked) Color(0xFF065F46) else MaterialTheme.colorScheme.onSecondaryContainer,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }
                }
            }
        }

        // 4. Recent Assessments History
        if (assessments.isNotEmpty()) {
            item {
                Text(
                    text = "سجل الإنجازات والاختبارات الأخيرة:",
                    style = MaterialTheme.typography.titleLarge
                )
            }
            items(assessments.take(6), key = { it.id }) { attempt ->
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = attempt.lessonTitle,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "${attempt.score}% (+${attempt.earnedStars} ⭐)",
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = attempt.improvementSummary,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }
}
