package com.example.data

import android.content.Context
import com.example.R
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await

class StudentRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth = Firebase.auth
) {
    constructor(context: Context) : this(
        FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        )
    )

    private fun requireUserId(): String {
        return auth.currentUser?.uid
            ?: throw IllegalStateException("Student must be signed in with Google before accessing Firestore.")
    }

    fun observeStudentProfile(userId: String): Flow<StudentProfile?> = flow {
        require(userId.isNotBlank()) { "User ID must not be blank" }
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
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val exceptionToLog = firestoreError ?: (error as? Exception)
                    if (exceptionToLog != null && auth.currentUser?.uid == userId) {
                        handleFirestoreError(exceptionToLog, OperationType.GET, docRef.path)
                    }
                    throw error
                }
        )
    }

    suspend fun ensureStudentProfile(
        userId: String,
        defaultName: String,
        defaultEmail: String
    ): Result<Unit> {
        val docPath = "users/$userId"
        return try {
            val uid = requireUserId()
            check(uid == userId) { "Signed-in user mismatch." }
            val docRef = db.collection("users").document(uid)
            val snap = docRef.get().await()
            if (!snap.exists()) {
                val safeName = defaultName.trim().ifBlank { "SSC Scholar" }.take(80)
                val payload = mapOf(
                    "userId" to uid,
                    "displayName" to safeName,
                    "email" to defaultEmail.trim().take(120),
                    "mobileNumber" to "",
                    "schoolName" to "",
                    "preferredLanguage" to AppLanguage.ENGLISH.name,
                    "targetPercentage" to 95L,
                    "boardMedium" to "English",
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                docRef.set(payload).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docPath)
            Result.failure(e)
        }
    }

    suspend fun updateStudentProfile(
        userId: String,
        displayName: String,
        mobileNumber: String,
        schoolName: String,
        preferredLanguage: AppLanguage,
        targetPercentage: Int,
        boardMedium: String
    ): Result<Unit> {
        val docPath = "users/$userId"
        return try {
            val uid = requireUserId()
            check(uid == userId) { "Signed-in user mismatch." }
            val trimmedName = displayName.trim().ifBlank { "SSC Scholar" }.take(80)
            val clampedTarget = targetPercentage.coerceIn(35, 100).toLong()
            val docRef = db.collection("users").document(uid)
            docRef.update(
                mapOf(
                    "displayName" to trimmedName,
                    "mobileNumber" to mobileNumber.trim().take(20),
                    "schoolName" to schoolName.trim().take(120),
                    "preferredLanguage" to preferredLanguage.name,
                    "targetPercentage" to clampedTarget,
                    "boardMedium" to boardMedium.trim().ifBlank { "English" }.take(40),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun updatePreferredLanguage(userId: String, language: AppLanguage): Result<Unit> {
        val docPath = "users/$userId"
        return try {
            val uid = requireUserId()
            check(uid == userId) { "Signed-in user mismatch." }
            db.collection("users").document(uid)
                .update(
                    mapOf(
                        "preferredLanguage" to language.name,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    fun observeTestAttempts(userId: String): Flow<List<TestAttempt>> = flow {
        require(userId.isNotBlank()) { "User ID must not be blank" }
        val colPath = "users/$userId/testAttempts"
        emitAll(
            db.collection("users").document(userId).collection("testAttempts")
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        TestAttempt::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    ).sortedByDescending { it.createdAt?.seconds ?: 0L }
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val exceptionToLog = firestoreError ?: (error as? Exception)
                    if (exceptionToLog != null && auth.currentUser?.uid == userId) {
                        handleFirestoreError(exceptionToLog, OperationType.LIST, colPath)
                    }
                    throw error
                }
        )
    }

    suspend fun saveTestAttempt(userId: String, result: EvaluatedTestResult): Result<Unit> {
        var docPath = "users/$userId/testAttempts"
        return try {
            val uid = requireUserId()
            check(uid == userId) { "Signed-in user mismatch." }
            val docRef = db.collection("users").document(uid)
                .collection("testAttempts").document()
            docPath = docRef.path
            val safeWeakTopics = result.weakTopics.take(15).map { it.take(120) }
            val payload = mapOf(
                "userId" to uid,
                "subjectId" to result.subjectId.take(40),
                "subjectName" to result.subjectName.take(80),
                "scope" to result.scope.take(120),
                "difficulty" to result.difficulty.name,
                "language" to result.language.name,
                "questionCount" to result.evaluations.size.coerceIn(1, 100).toLong(),
                "correctCount" to result.correctCount.coerceIn(0, 100).toLong(),
                "wrongCount" to result.wrongCount.coerceIn(0, 100).toLong(),
                "scoredMarks" to result.scoredMarks.coerceIn(0, 500).toLong(),
                "totalMarks" to result.totalMarks.coerceIn(1, 500).toLong(),
                "percentage" to result.percentage.coerceIn(0.0, 100.0),
                "grade" to result.grade.take(40),
                "weakTopics" to safeWeakTopics,
                "suggestions" to result.suggestions.take(1500),
                "durationSeconds" to result.durationSeconds.coerceIn(0L, 18000L),
                "createdAt" to FieldValue.serverTimestamp()
            )
            docRef.set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun deleteTestAttempt(userId: String, attemptId: String): Result<Unit> {
        val docPath = "users/$userId/testAttempts/$attemptId"
        return try {
            val uid = requireUserId()
            check(uid == userId) { "Signed-in user mismatch." }
            require(attemptId.isNotBlank()) { "Attempt ID cannot be blank." }
            db.collection("users").document(uid)
                .collection("testAttempts").document(attemptId)
                .delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, docPath)
            Result.failure(e)
        }
    }

    fun observeChapterProgress(userId: String): Flow<List<ChapterProgress>> = flow {
        require(userId.isNotBlank()) { "User ID must not be blank" }
        val colPath = "users/$userId/chapterProgress"
        emitAll(
            db.collection("users").document(userId).collection("chapterProgress")
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        ChapterProgress::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    )
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val exceptionToLog = firestoreError ?: (error as? Exception)
                    if (exceptionToLog != null && auth.currentUser?.uid == userId) {
                        handleFirestoreError(exceptionToLog, OperationType.LIST, colPath)
                    }
                    throw error
                }
        )
    }

    suspend fun toggleChapterProgress(
        userId: String,
        subjectId: String,
        chapterId: String,
        chapterTitle: String,
        completed: Boolean,
        notesRead: Boolean
    ): Result<Unit> {
        val safeDocId = chapterId.replace(Regex("[^a-zA-Z0-9_\\-]"), "_").take(128)
        val docPath = "users/$userId/chapterProgress/$safeDocId"
        return try {
            val uid = requireUserId()
            check(uid == userId) { "Signed-in user mismatch." }
            val docRef = db.collection("users").document(uid)
                .collection("chapterProgress").document(safeDocId)
            val existing = docRef.get().await()
            if (existing.exists()) {
                docRef.update(
                    mapOf(
                        "completed" to completed,
                        "notesRead" to notesRead,
                        "chapterTitle" to chapterTitle.take(150),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            } else {
                docRef.set(
                    mapOf(
                        "userId" to uid,
                        "subjectId" to subjectId.take(40),
                        "chapterId" to safeDocId.take(60),
                        "chapterTitle" to chapterTitle.take(150),
                        "completed" to completed,
                        "notesRead" to notesRead,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docPath)
            Result.failure(e)
        }
    }
}
