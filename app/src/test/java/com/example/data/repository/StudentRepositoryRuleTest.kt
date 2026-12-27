package com.example.data.repository

import com.example.base.FirestoreEmulatorTestBase
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withTimeout
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Assert.fail
import org.junit.Test
import org.junit.Ignore

@Ignore("Skipped because Firebase backend setup was declined; app operates with local Room database")
class StudentRepositoryRuleTest : FirestoreEmulatorTestBase() {

    @Test
    fun ensureOrGetProfile_authenticatedUser_createsAndReadsProfile() = runBlocking {
        val uid = signInTestUser(ALICE_EMAIL)
        val repository = StudentRepository(firestore)

        val result = withTimeout(DEFAULT_TIMEOUT_MS) {
            repository.ensureOrGetProfile(defaultName = "سارة", defaultGradeId = "grade_4")
        }
        assertTrue(result.isSuccess)
        val profile = result.getOrThrow()
        assertEquals(uid, profile.userId)
        assertEquals("grade_4", profile.gradeId)
    }

    @Test
    fun recordAssessmentAttempt_validPayload_createsAttemptAndUpdatesStars() = runBlocking {
        val uid = signInTestUser(ALICE_EMAIL)
        val repository = StudentRepository(firestore)

        withTimeout(DEFAULT_TIMEOUT_MS) {
            repository.ensureOrGetProfile(defaultName = "سارة", defaultGradeId = "grade_7")
        }

        val attemptResult = withTimeout(DEFAULT_TIMEOUT_MS) {
            repository.recordAssessmentAttempt(
                gradeId = "grade_7",
                subjectId = "science",
                lessonId = "sci_7_photosynthesis",
                lessonTitle = "البناء الضوئي",
                activityType = "smart_quiz",
                score = 85,
                totalQuestions = 5,
                maxDifficultyReached = "hard",
                earnedStars = 15,
                earnedXp = 75,
                improvementSummary = "أداء رائع في معادلة البناء الضوئي",
                badgeToUnlock = "science_star"
            )
        }
        assertTrue(attemptResult.isSuccess)
        val attemptId = attemptResult.getOrThrow()

        val emittedAttempts = withTimeout(FLOW_TIMEOUT_MS) {
            repository.observeAssessments(uid).first { list -> list.any { it.id == attemptId } }
        }
        assertTrue(emittedAttempts.any { it.id == attemptId })
    }

    @Test
    fun getProfileByUserId_crossUserAccess_failsWithPermissionDenied() = runBlocking {
        val aliceUid = signInTestUser(ALICE_EMAIL)
        val aliceRepo = StudentRepository(firestore)
        withTimeout(DEFAULT_TIMEOUT_MS) {
            aliceRepo.ensureOrGetProfile(defaultName = "أليس", defaultGradeId = "grade_5")
        }

        signInTestUser(BOB_EMAIL)
        val bobRepo = StudentRepository(firestore)
        try {
            withTimeout(DEFAULT_TIMEOUT_MS) {
                bobRepo.getProfileByUserId(aliceUid)
            }
            fail("Expected FirebaseFirestoreException PERMISSION_DENIED")
        } catch (e: FirebaseFirestoreException) {
            assertEquals(FirebaseFirestoreException.Code.PERMISSION_DENIED, e.code)
        }
    }

    @Test
    fun observeAssessments_unauthenticatedUser_failsWithPermissionDenied() = runBlocking {
        auth.signOut()
        val repository = StudentRepository(firestore)

        try {
            withTimeout(FLOW_TIMEOUT_MS) {
                repository.observeAssessments("unauth_user_123").first()
            }
            fail("Expected exception for unauthenticated user")
        } catch (e: Exception) {
            val firestoreEx = e.unwrapFirestoreException()
            assertNotNull("Expected nested FirebaseFirestoreException, got $e", firestoreEx)
            assertEquals(FirebaseFirestoreException.Code.PERMISSION_DENIED, firestoreEx?.code)
        }
    }

    private companion object {
        const val ALICE_EMAIL = "alice_student@test.com"
        const val BOB_EMAIL = "bob_student@test.com"
        const val DEFAULT_TIMEOUT_MS = 5000L
        const val FLOW_TIMEOUT_MS = 3000L
    }
}
