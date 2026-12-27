package com.example

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlinx.coroutines.flow.first
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ExampleRobolectricTest {

  @Test
  fun `read string from context`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val appName = context.getString(R.string.app_name)
    assertEquals("منهجي الذكي", appName)
  }

  @Test
  fun `local repository updates profile and records attempts`() = kotlinx.coroutines.runBlocking {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val db = androidx.room.Room.inMemoryDatabaseBuilder(
      context,
      com.example.data.local.LocalLearningDatabase::class.java
    ).allowMainThreadQueries().build()

    val repo = com.example.data.local.LocalStudentRepository(db.learningDao())
    repo.ensureInitialized()

    repo.updateGradeAndName("grade_7", "أحمد")
    val profile = repo.profileFlow.first()
    assertEquals("أحمد", profile.studentName)
    assertEquals("grade_7", profile.gradeId)

    repo.recordActivity(
      gradeId = "grade_7",
      subjectId = "science",
      lessonId = "photosynthesis",
      lessonTitle = "البناء الضوئي",
      activityType = "quiz",
      score = 90,
      totalQuestions = 5,
      maxDifficultyReached = "medium",
      earnedStars = 10,
      earnedXp = 50,
      improvementSummary = "ممتاز",
      badgeToUnlock = "test_badge"
    )

    val updatedProfile = repo.profileFlow.first()
    assertEquals(25L, updatedProfile.stars) // 15 initial + 10
    assertEquals(125L, updatedProfile.xp)   // 75 initial + 50
    assertTrue(updatedProfile.unlockedBadges.contains("test_badge"))

    val attempts = repo.assessmentsFlow.first()
    assertEquals(1, attempts.size)
    assertEquals("البناء الضوئي", attempts[0].lessonTitle)
    assertEquals(90L, attempts[0].score)

    db.close()
  }
}
