package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.model.EvaluatedAttempt
import com.example.data.model.SubtestCode
import com.example.ui.KognisiaViewModel
import com.example.ui.components.FrostedPaperCard
import com.example.ui.components.LiquidPillButton
import com.example.ui.components.UtbkQuestionInput
import com.example.ui.theme.CobaltBright
import com.example.ui.theme.FlagAmber
import com.example.ui.theme.FlagAmberBg
import com.example.ui.theme.JetBrainsMono
import com.example.ui.theme.MasterEmerald
import com.example.ui.theme.MasterEmeraldBg
import com.example.ui.theme.TrapRed
import com.example.ui.theme.TrapRedBg

private enum class ReviewFilter(val label: String) {
  ALL("Semua"),
  WRONG("Salah"),
  SLOW("Lambat (>60d)"),
  FLAGGED("Ragu-ragu"),
}

@Composable
fun ReviewScreen(
  viewModel: KognisiaViewModel,
  onBackToTryout: () -> Unit,
  onPracticeSubtest: (SubtestCode) -> Unit,
) {
  val summary by viewModel.latestReview.collectAsStateWithLifecycle()
  val review = summary ?: return

  BackHandler { onBackToTryout() }

  var selectedFilter by remember { mutableStateOf(ReviewFilter.ALL) }
  val filteredAttempts: List<EvaluatedAttempt> =
    remember(review, selectedFilter) {
      when (selectedFilter) {
        ReviewFilter.ALL -> review.attempts
        ReviewFilter.WRONG -> review.attempts.filter { !it.correct }
        ReviewFilter.SLOW -> review.attempts.filter { it.timeSpentSec > 60 }
        ReviewFilter.FLAGGED -> review.attempts.filter { it.flagged }
      }
    }
  var selectedIdx by remember(selectedFilter) { mutableIntStateOf(0) }
  val currentAttempt = filteredAttempts.getOrNull(selectedIdx)

  LazyColumn(
    modifier = Modifier.fillMaxSize().statusBarsPadding().navigationBarsPadding(),
    contentPadding = PaddingValues(16.dp),
    verticalArrangement = Arrangement.spacedBy(14.dp),
  ) {
    item {
      Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
        Column(
          modifier = Modifier.widthIn(max = 720.dp).fillMaxWidth(),
          verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
          Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(
              onClick = onBackToTryout,
              modifier = Modifier.size(48.dp).testTag("review_back_button"),
            ) {
              Icon(
                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                contentDescription = "Kembali ke Tryout",
              )
            }
            Column {
              Text(
                text = "BEDAH JEBAKAN & REVIEW",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.primary,
              )
              Text(
                text = review.title,
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onBackground,
              )
            }
          }

          FrostedPaperCard(cornerRadius = 24.dp) {
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Column {
                Text(
                  text = "ESTIMASI SKOR IRT",
                  style = MaterialTheme.typography.labelMedium,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Text(
                  text = review.irtScore.toString(),
                  style = MaterialTheme.typography.displaySmall.copy(fontFamily = JetBrainsMono),
                  color = MaterialTheme.colorScheme.primary,
                )
              }
              Column(horizontalAlignment = Alignment.End) {
                Text(
                  text = "Akurasi: ${review.correctCount}/${review.totalQuestions}",
                  style = MaterialTheme.typography.titleSmall,
                  color = MasterEmerald,
                )
                Text(
                  text = "Durasi: ${review.durationSec / 60}m ${review.durationSec % 60}d",
                  style = MaterialTheme.typography.bodySmall,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
              }
            }
          }

          Row(
            modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            ReviewFilter.entries.forEach { filter ->
              FilterChip(
                selected = selectedFilter == filter,
                onClick = { selectedFilter = filter },
                label = { Text(filter.label) },
                modifier = Modifier.testTag("review_filter_${filter.name}"),
              )
            }
          }

          if (filteredAttempts.isEmpty()) {
            FrostedPaperCard {
              Text(
                text = "Tidak ada soal pada kategori filter '${selectedFilter.label}'.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
            }
          } else {
            Row(
              modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
              horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              filteredAttempts.forEachIndexed { idx, attempt ->
                val isSelected = idx == selectedIdx
                val pillColor =
                  when {
                    isSelected -> CobaltBright
                    attempt.correct -> MasterEmeraldBg
                    else -> TrapRedBg
                  }
                val textColor =
                  when {
                    isSelected -> Color.White
                    attempt.correct -> MasterEmerald
                    else -> TrapRed
                  }
                Surface(
                  modifier =
                    Modifier
                      .height(40.dp)
                      .clip(CircleShape)
                      .clickable { selectedIdx = idx }
                      .testTag("review_pill_$idx"),
                  shape = CircleShape,
                  color = pillColor,
                  border =
                    BorderStroke(
                      1.dp,
                      if (isSelected) CobaltBright
                      else if (attempt.correct) MasterEmerald.copy(alpha = 0.4f)
                      else TrapRed.copy(alpha = 0.4f),
                    ),
                ) {
                  Box(
                    modifier = Modifier.padding(horizontal = 14.dp),
                    contentAlignment = Alignment.Center,
                  ) {
                    Text(
                      text = "${idx + 1}. ${attempt.question.subtestCode.label}",
                      style = MaterialTheme.typography.labelLarge,
                      color = textColor,
                    )
                  }
                }
              }
            }

            if (currentAttempt != null) {
              val q = currentAttempt.question
              FrostedPaperCard(cornerRadius = 22.dp) {
                Row(
                  modifier = Modifier.fillMaxWidth(),
                  horizontalArrangement = Arrangement.SpaceBetween,
                  verticalAlignment = Alignment.CenterVertically,
                ) {
                  Text(
                    text = "${q.subtestCode.label} • ${q.topic}",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.primary,
                  )
                  Text(
                    text =
                      (if (currentAttempt.correct) "BENAR" else "SALAH") +
                        " • ${currentAttempt.timeSpentSec}d",
                    style = MaterialTheme.typography.labelSmall,
                    color = if (currentAttempt.correct) MasterEmerald else TrapRed,
                  )
                }
                Spacer(Modifier.height(8.dp))
                q.stimulusSentences.forEach { sentence ->
                  Text(
                    text = sentence,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(bottom = 4.dp),
                  )
                }
                Spacer(Modifier.height(8.dp))
                Text(
                  text = q.questionText,
                  style = MaterialTheme.typography.titleMedium,
                  color = MaterialTheme.colorScheme.onSurface,
                )
                Spacer(Modifier.height(12.dp))
                UtbkQuestionInput(
                  question = q,
                  userAnswer = currentAttempt.userAnswer,
                  onAnswerChanged = {},
                  revealEvaluation = true,
                  enabled = false,
                )
                Spacer(Modifier.height(14.dp))
                Text(
                  text = "Pembahasan:",
                  style = MaterialTheme.typography.titleSmall,
                  color = MaterialTheme.colorScheme.onSurface,
                )
                Spacer(Modifier.height(4.dp))
                Text(
                  text = q.explanation,
                  style = MaterialTheme.typography.bodyMedium,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Spacer(Modifier.height(12.dp))
                Surface(
                  modifier = Modifier.fillMaxWidth(),
                  shape = RoundedCornerShape(16.dp),
                  color = FlagAmberBg,
                  border = BorderStroke(1.dp, FlagAmber.copy(alpha = 0.45f)),
                ) {
                  Row(
                    modifier = Modifier.padding(12.dp),
                    verticalAlignment = Alignment.Top,
                  ) {
                    Icon(
                      imageVector = Icons.Filled.Warning,
                      contentDescription = null,
                      tint = FlagAmber,
                      modifier = Modifier.size(18.dp).padding(top = 2.dp),
                    )
                    Spacer(Modifier.width(8.dp))
                    Column {
                      Text(
                        text = "Bedah Jebakan",
                        style = MaterialTheme.typography.labelLarge,
                        color = FlagAmber,
                      )
                      Text(
                        text = q.trapAnalysis,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurface,
                      )
                    }
                  }
                }
                Spacer(Modifier.height(14.dp))
                if (!currentAttempt.correct) {
                  LiquidPillButton(
                    text = "Perbaiki di Latihan ${q.subtestCode.label}",
                    onClick = { onPracticeSubtest(q.subtestCode) },
                    modifier = Modifier.fillMaxWidth().testTag("review_recover_button"),
                  )
                }
              }
            }
          }
        }
      }
    }
  }
}
