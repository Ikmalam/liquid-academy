package com.example.data.engine

import com.example.data.model.EvaluatedAttempt
import com.example.data.model.MasteryStatus
import com.example.data.model.QuestionFormat
import com.example.data.model.SubtestStatDoc
import com.example.data.model.UserAnswer
import com.example.data.model.UtbkQuestion
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt

data class MasteryTierBadge(
  val label: String,
  val tierRank: Int,
)

object MasteryEngine {

  fun validateAnswer(question: UtbkQuestion, answer: UserAnswer?): Boolean {
    if (answer == null) return false
    return when (question.format) {
      QuestionFormat.MCQ -> {
        answer is UserAnswer.Mcq && answer.selectedKey == question.correctMcqKey
      }
      QuestionFormat.COMPLEX_TABLE -> {
        if (answer !is UserAnswer.Table) return false
        question.tableRows.all { row ->
          answer.choices[row.id] == question.correctTableMap[row.id]
        }
      }
      QuestionFormat.SHORT_ANSWER -> {
        if (answer !is UserAnswer.Short) return false
        val normalized = answer.text.trim().replace(",", ".").lowercase()
        if (normalized.isEmpty()) return false
        question.acceptedShortAnswers.any {
          it.trim().replace(",", ".").lowercase() == normalized
        }
      }
    }
  }

  fun calculateEstimatedIRT(attempts: List<EvaluatedAttempt>): Int {
    if (attempts.isEmpty()) return 200
    var weightedEarned = 0.0
    var maxWeighted = 0.0
    for (attempt in attempts) {
      val weight = max(1.0, 2.5 + attempt.question.irtDifficulty * 0.5)
      maxWeighted += weight
      if (attempt.correct) {
        weightedEarned += weight
      }
    }
    val ratio = if (maxWeighted > 0.0) weightedEarned / maxWeighted else 0.0
    return (200.0 + ratio * 800.0).roundToInt().coerceIn(200, 1000)
  }

  /**
   * Menghitung perubahan persentase pemahaman subtes (0.0 - 100.0) ala Gradient & SainsIn:
   * - Benar biasa: naik bertahap (asymptotic menuju 100%)
   * - Salah: turun realistis & menambah antrean perbaikan
   * - Benar pada soal perbaikan (isRecovery = true): Recovery Boost 1.5x & kurangi antrean perbaikan
   */
  fun calculateNextSubtestStat(
    current: SubtestStatDoc,
    isCorrect: Boolean,
    isRecovery: Boolean,
    difficulty: Double = 0.3,
  ): SubtestStatDoc {
    val diffMultiplier = max(0.75, min(1.4, 1.0 + difficulty * 0.15))
    val delta: Double =
      if (isCorrect) {
        val roomToGrow = max(15.0, 100.0 - current.masteryPct)
        val baseGain = max(1.8, min(5.5, roomToGrow * 0.075))
        val recoveryBoost = if (isRecovery) 1.5 else 1.0
        roundOneDecimal(baseGain * diffMultiplier * recoveryBoost)
      } else {
        val penaltyFactor = max(0.8, 1.15 - difficulty * 0.15)
        val rawDrop = max(2.0, min(4.8, (current.masteryPct * 0.06 + 1.5) * penaltyFactor))
        -roundOneDecimal(rawDrop)
      }

    val nextPct = roundOneDecimal((current.masteryPct + delta).coerceIn(0.0, 100.0))
    val actualDelta = roundOneDecimal(nextPct - current.masteryPct)

    val nextPending =
      if (isCorrect) {
        if (isRecovery) max(0L, current.wrongPendingCount - 1L) else current.wrongPendingCount
      } else {
        current.wrongPendingCount + 1L
      }

    return current.copy(
      masteryPct = nextPct,
      lastDelta = actualDelta,
      totalAnswered = current.totalAnswered + 1L,
      totalCorrect = current.totalCorrect + if (isCorrect) 1L else 0L,
      wrongPendingCount = nextPending,
    )
  }

  fun nextQuestionMastery(
    prevStatus: MasteryStatus,
    prevWrongCount: Long,
    prevStreak: Long,
    isCorrect: Boolean,
  ): Triple<MasteryStatus, Long, Long> {
    return if (!isCorrect) {
      Triple(MasteryStatus.WRONG, prevWrongCount + 1L, 0L)
    } else {
      val nextStreak = prevStreak + 1L
      val status =
        if (prevWrongCount > 0L && nextStreak < 2L && prevStatus == MasteryStatus.WRONG) {
          MasteryStatus.LEARNING
        } else {
          MasteryStatus.MASTERED
        }
      Triple(status, prevWrongCount, nextStreak)
    }
  }

  fun getMasteryTierBadge(pct: Double): MasteryTierBadge =
    when {
      pct >= 85.0 -> MasteryTierBadge("Master", 3)
      pct >= 65.0 -> MasteryTierBadge("Proficient", 2)
      pct >= 35.0 -> MasteryTierBadge("Developing", 1)
      else -> MasteryTierBadge("Fundamental", 0)
    }

  private fun roundOneDecimal(value: Double): Double = (value * 10.0).roundToInt() / 10.0
}
