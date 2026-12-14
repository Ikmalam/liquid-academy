package com.example.data.firebase

import android.content.Context
import com.example.R
import com.example.data.engine.MasteryEngine
import com.example.data.model.ActivityLogDoc
import com.example.data.model.ChapterProgressDoc
import com.example.data.model.KubuId
import com.example.data.model.MasteryStatus
import com.example.data.model.QuestionMasteryDoc
import com.example.data.model.SocialCategory
import com.example.data.model.SocialCommentDoc
import com.example.data.model.SocialPostDoc
import com.example.data.model.SubtestCode
import com.example.data.model.SubtestStatDoc
import com.example.data.model.TryoutMode
import com.example.data.model.TryoutRecordDoc
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class KognisiaRepository(
  dbProvider: () -> FirebaseFirestore,
  authProvider: () -> FirebaseAuth = { Firebase.auth },
) {
  constructor(db: FirebaseFirestore, auth: FirebaseAuth = Firebase.auth) : this({ db }, { auth })

  constructor(context: Context) : this(
    dbProvider = {
      val appCtx = context.applicationContext
      FirebaseFirestore.getInstance(appCtx.getString(R.string.firestore_database_id))
    }
  )

  private val db: FirebaseFirestore by lazy { dbProvider() }
  private val auth: FirebaseAuth by lazy { authProvider() }

  suspend fun warmUp() {
    withContext(Dispatchers.IO) {
      auth
      db
    }
  }

  private fun requireUserId(): String =
    auth.currentUser?.uid
      ?: throw IllegalStateException("Pengguna harus masuk dengan Google sebelum mengakses Firestore.")

  fun observeChapterProgress(userId: String): Flow<List<ChapterProgressDoc>> = flow {
    val path = "users/$userId/chapterProgress"
    emitAll(
      db.collection("users")
        .document(userId)
        .collection("chapterProgress")
        .snapshots()
        .map { snap ->
          snap.toObjects(
            ChapterProgressDoc::class.java,
            DocumentSnapshot.ServerTimestampBehavior.ESTIMATE,
          )
        }
        .catch { error ->
          handleStreamError(error, OperationType.LIST, path, userId)
          throw error
        }
    )
  }

  fun observeQuestionMastery(userId: String): Flow<List<QuestionMasteryDoc>> = flow {
    val path = "users/$userId/questionMastery"
    emitAll(
      db.collection("users")
        .document(userId)
        .collection("questionMastery")
        .snapshots()
        .map { snap ->
          snap.toObjects(
            QuestionMasteryDoc::class.java,
            DocumentSnapshot.ServerTimestampBehavior.ESTIMATE,
          )
        }
        .catch { error ->
          handleStreamError(error, OperationType.LIST, path, userId)
          throw error
        }
    )
  }

  fun observeSubtestStats(userId: String): Flow<List<SubtestStatDoc>> = flow {
    val path = "users/$userId/subtestStats"
    emitAll(
      db.collection("users")
        .document(userId)
        .collection("subtestStats")
        .snapshots()
        .map { snap ->
          snap.toObjects(
            SubtestStatDoc::class.java,
            DocumentSnapshot.ServerTimestampBehavior.ESTIMATE,
          )
        }
        .catch { error ->
          handleStreamError(error, OperationType.LIST, path, userId)
          throw error
        }
    )
  }

  fun observeTryoutHistory(userId: String): Flow<List<TryoutRecordDoc>> = flow {
    val path = "users/$userId/tryoutHistory"
    emitAll(
      db.collection("users")
        .document(userId)
        .collection("tryoutHistory")
        .orderBy("createdAt", Query.Direction.DESCENDING)
        .limit(20)
        .snapshots()
        .map { snap ->
          snap.toObjects(
            TryoutRecordDoc::class.java,
            DocumentSnapshot.ServerTimestampBehavior.ESTIMATE,
          )
        }
        .catch { error ->
          handleStreamError(error, OperationType.LIST, path, userId)
          throw error
        }
    )
  }

  fun observeActivityLogs(userId: String): Flow<List<ActivityLogDoc>> = flow {
    val path = "users/$userId/activityLogs"
    emitAll(
      db.collection("users")
        .document(userId)
        .collection("activityLogs")
        .orderBy("createdAt", Query.Direction.DESCENDING)
        .limit(12)
        .snapshots()
        .map { snap ->
          snap.toObjects(
            ActivityLogDoc::class.java,
            DocumentSnapshot.ServerTimestampBehavior.ESTIMATE,
          )
        }
        .catch { error ->
          handleStreamError(error, OperationType.LIST, path, userId)
          throw error
        }
    )
  }

  suspend fun ensureInitialSeedIfEmpty(userId: String): Result<Unit> {
    val statsPath = "users/$userId/subtestStats"
    return try {
      val uid = requireUserId()
      check(uid == userId) { "UID mismatch" }

      val userDoc = db.collection("users").document(uid)
      val existingStats = userDoc.collection("subtestStats").get().await()
      if (existingStats.isEmpty) {
        val batch = db.batch()
        SubtestCode.entries.forEach { code ->
          val ref = userDoc.collection("subtestStats").document(code.name)
          batch.set(
            ref,
            mapOf(
              "userId" to uid,
              "subtestCode" to code.name,
              "masteryPct" to 40.0,
              "lastDelta" to 0.0,
              "totalAnswered" to 0L,
              "totalCorrect" to 0L,
              "wrongPendingCount" to 0L,
              "createdAt" to FieldValue.serverTimestamp(),
              "updatedAt" to FieldValue.serverTimestamp(),
            ),
          )
        }
        // Unlock Bab 1 of every Kubu
        val firstChapters =
          listOf(
            "log_1" to KubuId.LOGIKA.name,
            "mat_1" to KubuId.MATEMATIS.name,
            "id_1" to KubuId.INDO.name,
            "en_1" to KubuId.INGGRIS.name,
          )
        firstChapters.forEach { (chapId, kubuName) ->
          val chapRef = userDoc.collection("chapterProgress").document(chapId)
          batch.set(
            chapRef,
            mapOf(
              "userId" to uid,
              "chapterId" to chapId,
              "kubuId" to kubuName,
              "unlocked" to true,
              "completed" to false,
              "bestGateCorrect" to 0L,
              "bestGateTotal" to 3L,
              "createdAt" to FieldValue.serverTimestamp(),
              "updatedAt" to FieldValue.serverTimestamp(),
            ),
          )
        }
        batch.commit().await()
      }
      Result.success(Unit)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.WRITE, statsPath)
      Result.failure(e)
    }
  }

  suspend fun saveChapterGateProgress(
    userId: String,
    chapterId: String,
    kubuId: KubuId,
    correctCount: Int,
    totalCount: Int,
    passed: Boolean,
    nextChapterId: String?,
  ): Result<Unit> {
    val chapPath = "users/$userId/chapterProgress/$chapterId"
    return try {
      val uid = requireUserId()
      check(uid == userId) { "UID mismatch" }
      val userDoc = db.collection("users").document(uid)
      val chapRef = userDoc.collection("chapterProgress").document(chapterId)
      val snap = chapRef.get().await()

      if (snap.exists()) {
        val prevBest = snap.getLong("bestGateCorrect") ?: 0L
        val prevCompleted = snap.getBoolean("completed") ?: false
        chapRef
          .update(
            mapOf(
              "unlocked" to true,
              "completed" to (prevCompleted || passed),
              "bestGateCorrect" to maxOf(prevBest, correctCount.toLong()),
              "bestGateTotal" to totalCount.toLong(),
              "updatedAt" to FieldValue.serverTimestamp(),
            )
          )
          .await()
      } else {
        chapRef
          .set(
            mapOf(
              "userId" to uid,
              "chapterId" to chapterId,
              "kubuId" to kubuId.name,
              "unlocked" to true,
              "completed" to passed,
              "bestGateCorrect" to correctCount.toLong(),
              "bestGateTotal" to totalCount.toLong(),
              "createdAt" to FieldValue.serverTimestamp(),
              "updatedAt" to FieldValue.serverTimestamp(),
            )
          )
          .await()
      }

      if (passed && nextChapterId != null) {
        val nextRef = userDoc.collection("chapterProgress").document(nextChapterId)
        val nextSnap = nextRef.get().await()
        if (nextSnap.exists()) {
          nextRef
            .update(
              mapOf(
                "unlocked" to true,
                "updatedAt" to FieldValue.serverTimestamp(),
              )
            )
            .await()
        } else {
          nextRef
            .set(
              mapOf(
                "userId" to uid,
                "chapterId" to nextChapterId,
                "kubuId" to kubuId.name,
                "unlocked" to true,
                "completed" to false,
                "bestGateCorrect" to 0L,
                "bestGateTotal" to 3L,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp(),
              )
            )
            .await()
        }
      }
      Result.success(Unit)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.WRITE, chapPath)
      Result.failure(e)
    }
  }

  suspend fun recordQuestionOutcome(
    userId: String,
    questionId: String,
    subtestCode: SubtestCode,
    isCorrect: Boolean,
    difficulty: Double,
    reasonSummary: String,
  ): Result<Unit> {
    val masteryPath = "users/$userId/questionMastery/$questionId"
    return try {
      val uid = requireUserId()
      check(uid == userId) { "UID mismatch" }
      val userDoc = db.collection("users").document(uid)

      // 1. Read existing question mastery to detect recovery
      val masteryRef = userDoc.collection("questionMastery").document(questionId)
      val masterySnap = masteryRef.get().await()
      val prevStatus =
        if (masterySnap.exists()) {
          val raw = masterySnap.getString("status") ?: MasteryStatus.LEARNING.name
          MasteryStatus.entries.firstOrNull { it.name == raw } ?: MasteryStatus.LEARNING
        } else {
          MasteryStatus.UNSEEN
        }
      val prevWrong = if (masterySnap.exists()) masterySnap.getLong("wrongCount") ?: 0L else 0L
      val prevStreak = if (masterySnap.exists()) masterySnap.getLong("correctStreak") ?: 0L else 0L

      val isRecovery = isCorrect && (prevStatus == MasteryStatus.WRONG || prevStatus == MasteryStatus.LEARNING)
      val (nextStatus, nextWrong, nextStreak) =
        MasteryEngine.nextQuestionMastery(prevStatus, prevWrong, prevStreak, isCorrect)

      // 2. Read existing subtest stat
      val statRef = userDoc.collection("subtestStats").document(subtestCode.name)
      val statSnap = statRef.get().await()
      val currentStat =
        if (statSnap.exists()) {
          SubtestStatDoc(
            id = statSnap.id,
            userId = uid,
            subtestCode = subtestCode.name,
            masteryPct = (statSnap.get("masteryPct") as? Number)?.toDouble() ?: 40.0,
            lastDelta = (statSnap.get("lastDelta") as? Number)?.toDouble() ?: 0.0,
            totalAnswered = (statSnap.get("totalAnswered") as? Number)?.toLong() ?: 0L,
            totalCorrect = (statSnap.get("totalCorrect") as? Number)?.toLong() ?: 0L,
            wrongPendingCount = (statSnap.get("wrongPendingCount") as? Number)?.toLong() ?: 0L,
          )
        } else {
          SubtestStatDoc(userId = uid, subtestCode = subtestCode.name)
        }

      val nextStat =
        MasteryEngine.calculateNextSubtestStat(
          current = currentStat,
          isCorrect = isCorrect,
          isRecovery = isRecovery,
          difficulty = difficulty,
        )

      val deltaPrefix = if (nextStat.lastDelta >= 0) "+" else ""
      val logSummary =
        "${subtestCode.label}: $deltaPrefix${nextStat.lastDelta}% — " +
          if (isRecovery) "Perbaikan soal salah (Recovery Boost!)" else reasonSummary

      // 3. Persist questionMastery
      if (masterySnap.exists()) {
        masteryRef
          .update(
            mapOf(
              "status" to nextStatus.name,
              "wrongCount" to nextWrong,
              "correctStreak" to nextStreak,
              "updatedAt" to FieldValue.serverTimestamp(),
            )
          )
          .await()
      } else {
        masteryRef
          .set(
            mapOf(
              "userId" to uid,
              "questionId" to questionId,
              "subtestCode" to subtestCode.name,
              "status" to nextStatus.name,
              "wrongCount" to nextWrong,
              "correctStreak" to nextStreak,
              "createdAt" to FieldValue.serverTimestamp(),
              "updatedAt" to FieldValue.serverTimestamp(),
            )
          )
          .await()
      }

      // 4. Persist subtestStats
      if (statSnap.exists()) {
        statRef
          .update(
            mapOf(
              "masteryPct" to nextStat.masteryPct,
              "lastDelta" to nextStat.lastDelta,
              "totalAnswered" to nextStat.totalAnswered,
              "totalCorrect" to nextStat.totalCorrect,
              "wrongPendingCount" to nextStat.wrongPendingCount,
              "updatedAt" to FieldValue.serverTimestamp(),
            )
          )
          .await()
      } else {
        statRef
          .set(
            mapOf(
              "userId" to uid,
              "subtestCode" to subtestCode.name,
              "masteryPct" to nextStat.masteryPct,
              "lastDelta" to nextStat.lastDelta,
              "totalAnswered" to nextStat.totalAnswered,
              "totalCorrect" to nextStat.totalCorrect,
              "wrongPendingCount" to nextStat.wrongPendingCount,
              "createdAt" to FieldValue.serverTimestamp(),
              "updatedAt" to FieldValue.serverTimestamp(),
            )
          )
          .await()
      }

      // 5. Append activity log
      userDoc
        .collection("activityLogs")
        .document()
        .set(
          mapOf(
            "userId" to uid,
            "subtestCode" to subtestCode.name,
            "delta" to nextStat.lastDelta,
            "summary" to logSummary.take(235),
            "positive" to (nextStat.lastDelta >= 0.0),
            "createdAt" to FieldValue.serverTimestamp(),
          )
        )
        .await()

      Result.success(Unit)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.WRITE, masteryPath)
      Result.failure(e)
    }
  }

  suspend fun saveTryoutRecord(
    userId: String,
    mode: TryoutMode,
    title: String,
    irtScore: Int,
    correctCount: Int,
    totalQuestions: Int,
    durationSec: Int,
  ): Result<Unit> {
    val path = "users/$userId/tryoutHistory"
    return try {
      val uid = requireUserId()
      check(uid == userId) { "UID mismatch" }
      db.collection("users")
        .document(uid)
        .collection("tryoutHistory")
        .document()
        .set(
          mapOf(
            "userId" to uid,
            "mode" to mode.name,
            "title" to title.take(120),
            "irtScore" to irtScore.coerceIn(200, 1000).toLong(),
            "correctCount" to correctCount.toLong(),
            "totalQuestions" to maxOf(1, totalQuestions).toLong(),
            "durationSec" to maxOf(0, durationSec).toLong(),
            "createdAt" to FieldValue.serverTimestamp(),
          )
        )
        .await()
      Result.success(Unit)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.CREATE, path)
      Result.failure(e)
    }
  }

  fun observeSocialPosts(): Flow<List<SocialPostDoc>> = flow {
    val path = "socialPosts"
    val uid = auth.currentUser?.uid ?: ""
    emitAll(
      db.collection("socialPosts")
        .orderBy("createdAt", Query.Direction.DESCENDING)
        .limit(40)
        .snapshots()
        .map { snap ->
          snap.toObjects(
            SocialPostDoc::class.java,
            DocumentSnapshot.ServerTimestampBehavior.ESTIMATE,
          )
        }
        .catch { error ->
          handleStreamError(error, OperationType.LIST, path, uid)
          throw error
        }
    )
  }

  fun observePostComments(postId: String): Flow<List<SocialCommentDoc>> = flow {
    val path = "socialPosts/$postId/comments"
    val uid = auth.currentUser?.uid ?: ""
    emitAll(
      db.collection("socialPosts")
        .document(postId)
        .collection("comments")
        .orderBy("createdAt", Query.Direction.ASCENDING)
        .limit(50)
        .snapshots()
        .map { snap ->
          snap.toObjects(
            SocialCommentDoc::class.java,
            DocumentSnapshot.ServerTimestampBehavior.ESTIMATE,
          )
        }
        .catch { error ->
          handleStreamError(error, OperationType.LIST, path, uid)
          throw error
        }
    )
  }

  suspend fun createSocialPost(
    authorName: String,
    category: SocialCategory,
    content: String,
  ): Result<Unit> {
    val path = "socialPosts"
    return try {
      val uid = requireUserId()
      val cleanName = authorName.trim().ifBlank { "Pejuang UTBK" }.take(60)
      val cleanContent = content.trim().take(600)
      require(cleanContent.isNotEmpty()) { "Konten postingan tidak boleh kosong." }
      db.collection("socialPosts")
        .document()
        .set(
          mapOf(
            "authorId" to uid,
            "authorName" to cleanName,
            "category" to category.name,
            "content" to cleanContent,
            "likedBy" to emptyList<String>(),
            "createdAt" to FieldValue.serverTimestamp(),
            "updatedAt" to FieldValue.serverTimestamp(),
          )
        )
        .await()
      Result.success(Unit)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.CREATE, path)
      Result.failure(e)
    }
  }

  suspend fun toggleLikePost(postId: String, currentlyLiked: Boolean): Result<Unit> {
    val path = "socialPosts/$postId"
    return try {
      val uid = requireUserId()
      val mutation =
        if (currentlyLiked) FieldValue.arrayRemove(uid)
        else FieldValue.arrayUnion(uid)
      db.collection("socialPosts")
        .document(postId)
        .update(
          mapOf(
            "likedBy" to mutation,
            "updatedAt" to FieldValue.serverTimestamp(),
          )
        )
        .await()
      Result.success(Unit)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.WRITE, path)
      Result.failure(e)
    }
  }

  suspend fun deleteSocialPost(postId: String): Result<Unit> {
    val path = "socialPosts/$postId"
    return try {
      requireUserId()
      db.collection("socialPosts").document(postId).delete().await()
      Result.success(Unit)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.WRITE, path)
      Result.failure(e)
    }
  }

  suspend fun addPostComment(
    postId: String,
    authorName: String,
    content: String,
  ): Result<Unit> {
    val path = "socialPosts/$postId/comments"
    return try {
      val uid = requireUserId()
      val cleanName = authorName.trim().ifBlank { "Pejuang UTBK" }.take(60)
      val cleanContent = content.trim().take(400)
      require(cleanContent.isNotEmpty()) { "Komentar tidak boleh kosong." }
      db.collection("socialPosts")
        .document(postId)
        .collection("comments")
        .document()
        .set(
          mapOf(
            "postId" to postId,
            "authorId" to uid,
            "authorName" to cleanName,
            "content" to cleanContent,
            "createdAt" to FieldValue.serverTimestamp(),
          )
        )
        .await()
      Result.success(Unit)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.CREATE, path)
      Result.failure(e)
    }
  }

  private fun handleStreamError(
    error: Throwable,
    op: OperationType,
    path: String,
    userId: String,
  ) {
    val firestoreError =
      generateSequence(error) { it.cause }
        .filterIsInstance<FirebaseFirestoreException>()
        .firstOrNull()
    if (firestoreError == null && error is CancellationException) return
    val toLog = firestoreError ?: (error as? Exception)
    if (toLog != null && auth.currentUser?.uid == userId) {
      handleFirestoreError(toLog, op, path)
    }
  }
}
