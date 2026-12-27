package com.example.data.model

import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

@IgnoreExtraProperties
data class StudentProfile(
    @DocumentId val id: String = "",
    val userId: String = "",
    val studentName: String = "",
    val gradeId: String = "grade_5",
    val stars: Long = 0L,
    val xp: Long = 0L,
    val streakDays: Long = 1L,
    val completedLessonsCount: Long = 0L,
    val unlockedBadges: List<String> = emptyList(),
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@IgnoreExtraProperties
data class AssessmentAttempt(
    @DocumentId val id: String = "",
    val userId: String = "",
    val gradeId: String = "",
    val subjectId: String = "",
    val lessonId: String = "",
    val lessonTitle: String = "",
    val activityType: String = "smart_quiz",
    val score: Long = 0L,
    val totalQuestions: Long = 1L,
    val maxDifficultyReached: String = "easy",
    val earnedStars: Long = 0L,
    val improvementSummary: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null
)
