package com.example.data.model

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

@Keep
@IgnoreExtraProperties
data class ChapterProgressDoc(
  @DocumentId val id: String = "",
  val userId: String = "",
  val chapterId: String = "",
  val kubuId: String = KubuId.LOGIKA.name,
  val unlocked: Boolean = false,
  val completed: Boolean = false,
  val bestGateCorrect: Long = 0L,
  val bestGateTotal: Long = 3L,
  @ServerTimestamp val createdAt: Timestamp? = null,
  @ServerTimestamp val updatedAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class QuestionMasteryDoc(
  @DocumentId val id: String = "",
  val userId: String = "",
  val questionId: String = "",
  val subtestCode: String = SubtestCode.PK.name,
  val status: String = MasteryStatus.LEARNING.name,
  val wrongCount: Long = 0L,
  val correctStreak: Long = 0L,
  @ServerTimestamp val createdAt: Timestamp? = null,
  @ServerTimestamp val updatedAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class SubtestStatDoc(
  @DocumentId val id: String = "",
  val userId: String = "",
  val subtestCode: String = SubtestCode.PU.name,
  val masteryPct: Double = 45.0,
  val lastDelta: Double = 0.0,
  val totalAnswered: Long = 0L,
  val totalCorrect: Long = 0L,
  val wrongPendingCount: Long = 0L,
  @ServerTimestamp val createdAt: Timestamp? = null,
  @ServerTimestamp val updatedAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class TryoutRecordDoc(
  @DocumentId val id: String = "",
  val userId: String = "",
  val mode: String = TryoutMode.MINI.name,
  val title: String = "",
  val irtScore: Long = 500L,
  val correctCount: Long = 0L,
  val totalQuestions: Long = 1L,
  val durationSec: Long = 0L,
  @ServerTimestamp val createdAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class ActivityLogDoc(
  @DocumentId val id: String = "",
  val userId: String = "",
  val subtestCode: String = SubtestCode.PU.name,
  val delta: Double = 0.0,
  val summary: String = "",
  val positive: Boolean = true,
  @ServerTimestamp val createdAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class SocialPostDoc(
  @DocumentId val id: String = "",
  val authorId: String = "",
  val authorName: String = "",
  val category: String = SocialCategory.TIPS.name,
  val content: String = "",
  val likedBy: List<String> = emptyList(),
  @ServerTimestamp val createdAt: Timestamp? = null,
  @ServerTimestamp val updatedAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class SocialCommentDoc(
  @DocumentId val id: String = "",
  val postId: String = "",
  val authorId: String = "",
  val authorName: String = "",
  val content: String = "",
  @ServerTimestamp val createdAt: Timestamp? = null,
)

sealed interface UiState<out T> {
  data object Loading : UiState<Nothing>
  data class Success<T>(val data: T) : UiState<T>
  data class Error(val message: String) : UiState<Nothing>
}
