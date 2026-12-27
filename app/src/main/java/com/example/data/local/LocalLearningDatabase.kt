package com.example.data.local

import android.content.Context
import androidx.room.Dao
import androidx.room.Database
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.Room
import androidx.room.RoomDatabase
import com.example.data.model.AssessmentAttempt
import com.example.data.model.StudentProfile
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

@Entity(tableName = "student_profile")
data class LocalStudentProfileEntity(
    @PrimaryKey val id: Int = 1,
    val studentName: String = "بطل المعرفة",
    val gradeId: String = "grade_5",
    val hasSelectedGrade: Boolean = false,
    val stars: Long = 15L,
    val xp: Long = 75L,
    val streakDays: Long = 1L,
    val completedLessonsCount: Long = 0L,
    val unlockedBadgesCsv: String = "welcome_hero"
) {
    fun toDomainModel(): StudentProfile = StudentProfile(
        id = "local_student",
        userId = "local_student",
        studentName = studentName,
        gradeId = gradeId,
        stars = stars,
        xp = xp,
        streakDays = streakDays,
        completedLessonsCount = completedLessonsCount,
        unlockedBadges = unlockedBadgesCsv.split(",").map { it.trim() }.filter { it.isNotEmpty() }
    )
}

@Entity(tableName = "assessment_attempts")
data class LocalAssessmentAttemptEntity(
    @PrimaryKey(autoGenerate = true) val localId: Long = 0L,
    val gradeId: String,
    val subjectId: String,
    val lessonId: String,
    val lessonTitle: String,
    val activityType: String,
    val score: Long,
    val totalQuestions: Long,
    val maxDifficultyReached: String,
    val earnedStars: Long,
    val improvementSummary: String,
    val timestampMillis: Long = System.currentTimeMillis()
) {
    fun toDomainModel(): AssessmentAttempt = AssessmentAttempt(
        id = "local_att_$localId",
        userId = "local_student",
        gradeId = gradeId,
        subjectId = subjectId,
        lessonId = lessonId,
        lessonTitle = lessonTitle,
        activityType = activityType,
        score = score,
        totalQuestions = totalQuestions,
        maxDifficultyReached = maxDifficultyReached,
        earnedStars = earnedStars,
        improvementSummary = improvementSummary
    )
}

@Dao
interface LocalLearningDao {
    @Query("SELECT * FROM student_profile WHERE id = 1 LIMIT 1")
    fun observeProfile(): Flow<LocalStudentProfileEntity?>

    @Query("SELECT * FROM student_profile WHERE id = 1 LIMIT 1")
    suspend fun getProfileOnce(): LocalStudentProfileEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertProfile(profile: LocalStudentProfileEntity)

    @Query("SELECT * FROM assessment_attempts ORDER BY timestampMillis DESC")
    fun observeAttempts(): Flow<List<LocalAssessmentAttemptEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAttempt(attempt: LocalAssessmentAttemptEntity)
}

@Database(
    entities = [LocalStudentProfileEntity::class, LocalAssessmentAttemptEntity::class],
    version = 1,
    exportSchema = false
)
abstract class LocalLearningDatabase : RoomDatabase() {
    abstract fun learningDao(): LocalLearningDao

    companion object {
        @Volatile
        private var INSTANCE: LocalLearningDatabase? = null

        fun getInstance(context: Context): LocalLearningDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    LocalLearningDatabase::class.java,
                    "saudi_smart_curriculum.db"
                ).build().also { INSTANCE = it }
            }
        }
    }
}

class LocalStudentRepository(private val dao: LocalLearningDao) {

    val profileFlow: Flow<StudentProfile> = dao.observeProfile().map { entity ->
        (entity ?: LocalStudentProfileEntity()).toDomainModel()
    }

    val hasSelectedGradeFlow: Flow<Boolean> = dao.observeProfile().map { entity ->
        entity?.hasSelectedGrade ?: false
    }

    val assessmentsFlow: Flow<List<AssessmentAttempt>> = dao.observeAttempts().map { list ->
        list.map { it.toDomainModel() }
    }

    suspend fun ensureInitialized() {
        if (dao.getProfileOnce() == null) {
            dao.upsertProfile(LocalStudentProfileEntity())
        }
    }

    suspend fun updateGradeAndName(gradeId: String, studentName: String? = null) {
        val current = dao.getProfileOnce() ?: LocalStudentProfileEntity()
        val updated = current.copy(
            gradeId = gradeId,
            hasSelectedGrade = true,
            studentName = if (!studentName.isNullOrBlank()) studentName.trim() else current.studentName
        )
        dao.upsertProfile(updated)
    }

    suspend fun recordActivity(
        gradeId: String,
        subjectId: String,
        lessonId: String,
        lessonTitle: String,
        activityType: String,
        score: Int,
        totalQuestions: Int,
        maxDifficultyReached: String,
        earnedStars: Int,
        earnedXp: Int,
        improvementSummary: String,
        badgeToUnlock: String?
    ) {
        dao.insertAttempt(
            LocalAssessmentAttemptEntity(
                gradeId = gradeId,
                subjectId = subjectId,
                lessonId = lessonId,
                lessonTitle = lessonTitle,
                activityType = activityType,
                score = score.coerceIn(0, 100).toLong(),
                totalQuestions = totalQuestions.coerceAtLeast(1).toLong(),
                maxDifficultyReached = maxDifficultyReached,
                earnedStars = earnedStars.coerceAtLeast(0).toLong(),
                improvementSummary = improvementSummary
            )
        )

        val current = dao.getProfileOnce() ?: LocalStudentProfileEntity()
        val currentBadges = current.unlockedBadgesCsv.split(",").map { it.trim() }.filter { it.isNotEmpty() }
        val newBadges = if (!badgeToUnlock.isNullOrBlank() && !currentBadges.contains(badgeToUnlock)) {
            currentBadges + badgeToUnlock
        } else {
            currentBadges
        }
        dao.upsertProfile(
            current.copy(
                stars = current.stars + earnedStars.coerceAtLeast(0),
                xp = current.xp + earnedXp.coerceAtLeast(0),
                completedLessonsCount = current.completedLessonsCount + 1,
                unlockedBadgesCsv = newBadges.joinToString(",")
            )
        )
    }
}
