package com.example.data.repository

import android.content.Context
import com.example.R
import com.example.data.model.AssessmentAttempt
import com.example.data.model.StudentProfile
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await
import java.util.UUID

class StudentRepository(private val db: FirebaseFirestore) {

    constructor(context: Context) : this(
        FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        )
    )

    private val auth = Firebase.auth

    private fun requireUserId(): String {
        return auth.currentUser?.uid
            ?: throw IllegalStateException("User must be signed in with Google before accessing Firestore.")
    }

    suspend fun ensureOrGetProfile(
        defaultName: String = "بطل المعرفة",
        defaultGradeId: String = "grade_5"
    ): Result<StudentProfile> {
        val uid = requireUserId()
        val docRef = db.collection("users").document(uid)
        return try {
            val snapshot = docRef.get().await()
            if (snapshot.exists()) {
                val profile = snapshot.toObject(
                    StudentProfile::class.java,
                    DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                ) ?: StudentProfile(id = uid, userId = uid, studentName = defaultName, gradeId = defaultGradeId)
                Result.success(profile)
            } else {
                val safeName = defaultName.trim().ifBlank { "بطل المعرفة" }.take(80)
                val payload = mapOf(
                    "userId" to uid,
                    "studentName" to safeName,
                    "gradeId" to defaultGradeId,
                    "stars" to 10L,
                    "xp" to 50L,
                    "streakDays" to 1L,
                    "completedLessonsCount" to 0L,
                    "unlockedBadges" to listOf("welcome_hero"),
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                docRef.set(payload).await()
                val created = docRef.get().await().toObject(
                    StudentProfile::class.java,
                    DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                ) ?: StudentProfile(
                    id = uid,
                    userId = uid,
                    studentName = safeName,
                    gradeId = defaultGradeId,
                    stars = 10L,
                    xp = 50L,
                    streakDays = 1L,
                    completedLessonsCount = 0L,
                    unlockedBadges = listOf("welcome_hero")
                )
                Result.success(created)
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docRef.path)
            Result.failure(e)
        }
    }

    fun observeProfile(userId: String): Flow<StudentProfile?> = flow {
        val docRef = db.collection("users").document(userId)
        emitAll(
            docRef.snapshots()
                .map { snapshot ->
                    if (snapshot.exists()) {
                        snapshot.toObject(
                            StudentProfile::class.java,
                            DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                        )
                    } else {
                        null
                    }
                }
                .catch { error ->
                    if (error is Exception) handleFirestoreError(error, OperationType.GET, docRef.path)
                    throw error
                }
        )
    }

    suspend fun updateGradeAndName(gradeId: String, studentName: String? = null): Result<Unit> {
        val uid = requireUserId()
        val docRef = db.collection("users").document(uid)
        return try {
            val updates = mutableMapOf<String, Any>(
                "gradeId" to gradeId.take(30),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            if (!studentName.isNullOrBlank()) {
                updates["studentName"] = studentName.trim().take(80)
            }
            docRef.update(updates).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docRef.path)
            Result.failure(e)
        }
    }

    suspend fun recordAssessmentAttempt(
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
        badgeToUnlock: String? = null
    ): Result<String> {
        val uid = requireUserId()
        val attemptId = "att_${UUID.randomUUID().toString().replace("-", "").take(20)}"
        val attemptRef = db.collection("users").document(uid).collection("assessments").document(attemptId)
        val userRef = db.collection("users").document(uid)

        return try {
            val attemptPayload = mapOf(
                "userId" to uid,
                "gradeId" to gradeId.take(30),
                "subjectId" to subjectId.take(50),
                "lessonId" to lessonId.take(80),
                "lessonTitle" to lessonTitle.take(150),
                "activityType" to activityType,
                "score" to score.coerceIn(0, 100).toLong(),
                "totalQuestions" to totalQuestions.coerceIn(1, 100).toLong(),
                "maxDifficultyReached" to maxDifficultyReached,
                "earnedStars" to earnedStars.coerceIn(0, 100).toLong(),
                "improvementSummary" to improvementSummary.take(1000),
                "createdAt" to FieldValue.serverTimestamp()
            )
            attemptRef.set(attemptPayload).await()

            val userSnap = userRef.get().await()
            if (userSnap.exists()) {
                val currentStars = userSnap.getLong("stars") ?: 0L
                val currentXp = userSnap.getLong("xp") ?: 0L
                val currentCompleted = userSnap.getLong("completedLessonsCount") ?: 0L
                val existingBadges = (userSnap.get("unlockedBadges") as? List<*>)
                    ?.filterIsInstance<String>()
                    .orEmpty()
                val updatedBadges = if (!badgeToUnlock.isNullOrBlank() && !existingBadges.contains(badgeToUnlock)) {
                    (existingBadges + badgeToUnlock).take(50)
                } else {
                    existingBadges.take(50)
                }
                userRef.update(
                    mapOf(
                        "stars" to (currentStars + earnedStars.coerceAtLeast(0)).coerceAtMost(1_000_000L),
                        "xp" to (currentXp + earnedXp.coerceAtLeast(0)).coerceAtMost(10_000_000L),
                        "completedLessonsCount" to (currentCompleted + 1L).coerceAtMost(10_000L),
                        "unlockedBadges" to updatedBadges,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(attemptId)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, attemptRef.path)
            Result.failure(e)
        }
    }

    fun observeAssessments(userId: String): Flow<List<AssessmentAttempt>> = flow {
        val collectionPath = "users/$userId/assessments"
        emitAll(
            db.collection("users").document(userId).collection("assessments")
                .whereEqualTo("userId", userId)
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        AssessmentAttempt::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    ).sortedByDescending { it.createdAt?.seconds ?: 0L }
                }
                .catch { error ->
                    if (error is Exception) handleFirestoreError(error, OperationType.LIST, collectionPath)
                    throw error
                }
        )
    }

    suspend fun getProfileByUserId(targetUserId: String): Result<StudentProfile?> {
        val docRef = db.collection("users").document(targetUserId)
        return try {
            val snap = docRef.get().await()
            Result.success(
                snap.toObject(
                    StudentProfile::class.java,
                    DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                )
            )
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.GET, docRef.path)
            throw e
        }
    }
}
