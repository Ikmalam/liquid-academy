package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.curriculum.UtbkQuestionBank
import com.example.data.model.DrillMasteryFilter
import com.example.data.model.QuestionMasteryDoc
import com.example.data.model.SubtestCode
import com.example.data.model.UiState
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

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun LatihanScreen(
  viewModel: KognisiaViewModel,
  contentPadding: PaddingValues,
) {
  val drillState by viewModel.drillState.collectAsStateWithLifecycle()
  val masteryState by viewModel.questionMasteryState.collectAsStateWithLifecycle()
  val statusBanner by viewModel.statusBanner.collectAsStateWithLifecycle()

  val masteryDocs: List<QuestionMasteryDoc> =
    when (val s = masteryState) {
      is UiState.Success -> s.data
      else -> emptyList()
    }

  val activeQueue = drillState.activeQueue
  if (activeQueue != null) {
    BackHandler { viewModel.exitDrill() }
    val question = activeQueue.getOrNull(drillState.currentIndex)
    if (question != null) {
      LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding =
          PaddingValues(
            start = 16.dp,
            end = 16.dp,
            top = contentPadding.calculateTopPadding() + 4.dp,
            bottom = contentPadding.calculateBottomPadding() + 20.dp,
          ),
        verticalArrangement = Arrangement.spacedBy(14.dp),
      ) {
        item {
          Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
            Column(
              modifier = Modifier.widthIn(max = 720.dp).fillMaxWidth(),
              verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
              Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
              ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                  IconButton(
                    onClick = { viewModel.exitDrill() },
                    modifier = Modifier.size(48.dp).testTag("drill_exit_button"),
                  ) {
                    Icon(
                      imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                      contentDescription = "Keluar latihan",
                      tint = MaterialTheme.colorScheme.onBackground,
                    )
                  }
                  Column {
                    Text(
                      text = "${question.subtestCode.label} • ${question.topic}",
                      style = MaterialTheme.typography.labelMedium,
                      color = MaterialTheme.colorScheme.primary,
                    )
                    Text(
                      text = "Soal ${drillState.currentIndex + 1} dari ${activeQueue.size}",
                      style = MaterialTheme.typography.titleMedium,
                      color = MaterialTheme.colorScheme.onBackground,
                    )
                  }
                }

                Surface(
                  shape = CircleShape,
                  color = MaterialTheme.colorScheme.primaryContainer,
                ) {
                  Text(
                    text = question.format.displayName,
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                  )
                }
              }

              LinearProgressIndicator(
                progress = { (drillState.currentIndex + 1f) / activeQueue.size.toFloat() },
                modifier = Modifier.fillMaxWidth().height(6.dp).clip(CircleShape),
              )

              FrostedPaperCard(cornerRadius = 22.dp) {
                Text(
                  text = question.stimulusTitle.uppercase(),
                  style = MaterialTheme.typography.labelMedium,
                  color = MaterialTheme.colorScheme.primary,
                )
                Spacer(Modifier.height(6.dp))
                question.stimulusSentences.forEach { sentence ->
                  Text(
                    text = sentence,
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.padding(bottom = 6.dp),
                  )
                }
              }

              FrostedPaperCard(cornerRadius = 22.dp) {
                Text(
                  text = question.questionText,
                  style = MaterialTheme.typography.titleMedium,
                  color = MaterialTheme.colorScheme.onSurface,
                )
                Spacer(Modifier.height(14.dp))
                UtbkQuestionInput(
                  question = question,
                  userAnswer = drillState.currentAnswer,
                  onAnswerChanged = { viewModel.updateDrillAnswer(it) },
                  revealEvaluation = drillState.answerSubmitted,
                  enabled = !drillState.answerSubmitted,
                )

                Spacer(Modifier.height(16.dp))
                if (!drillState.answerSubmitted) {
                  LiquidPillButton(
                    text = "Periksa Jawaban",
                    onClick = { viewModel.submitDrillAnswer(masteryDocs) },
                    enabled = drillState.currentAnswer != null,
                    modifier = Modifier.fillMaxWidth().testTag("submit_drill_answer"),
                  )
                } else {
                  Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(18.dp),
                    color = if (drillState.lastCorrect) MasterEmeraldBg else TrapRedBg,
                    border =
                      BorderStroke(1.dp, if (drillState.lastCorrect) MasterEmerald else TrapRed),
                  ) {
                    Column(
                      modifier = Modifier.padding(14.dp),
                      verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                      Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                      ) {
                        Text(
                          text =
                            if (drillState.lastCorrect) "Jawaban Tepat!"
                            else "Belum Tepat — Masuk Antrean Perbaikan",
                          style = MaterialTheme.typography.titleSmall,
                          color = if (drillState.lastCorrect) MasterEmerald else TrapRed,
                        )
                        if (drillState.lastWasRecovery) {
                          Surface(shape = CircleShape, color = MasterEmerald) {
                            Row(
                              modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                              verticalAlignment = Alignment.CenterVertically,
                            ) {
                              Icon(
                                Icons.Filled.AutoAwesome,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(12.dp),
                              )
                              Spacer(Modifier.width(4.dp))
                              Text(
                                text = "Recovery 1.5x",
                                style = MaterialTheme.typography.labelMedium,
                                color = Color.White,
                              )
                            }
                          }
                        }
                      }

                      Text(
                        text = question.explanation,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurface,
                      )

                      Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = FlagAmberBg,
                      ) {
                        Text(
                          text = "Bedah Jebakan: ${question.trapAnalysis}",
                          style = MaterialTheme.typography.bodySmall,
                          color = MaterialTheme.colorScheme.onSurface,
                          modifier = Modifier.padding(10.dp),
                        )
                      }
                    }
                  }

                  Spacer(Modifier.height(14.dp))
                  val isLast = drillState.currentIndex + 1 >= activeQueue.size
                  LiquidPillButton(
                    text = if (isLast) "Selesai & Kembali" else "Soal Berikutnya →",
                    onClick = { viewModel.nextDrillQuestion() },
                    modifier = Modifier.fillMaxWidth().testTag("next_drill_question"),
                  )
                }
              }
            }
          }
        }
      }
      return
    }
  }

  val topics = UtbkQuestionBank.topicsForSubtest(drillState.selectedSubtest)
  val matchingPool = viewModel.filterDrillPool(masteryDocs)

  LazyColumn(
    modifier = Modifier.fillMaxSize(),
    contentPadding =
      PaddingValues(
        start = 16.dp,
        end = 16.dp,
        top = contentPadding.calculateTopPadding() + 4.dp,
        bottom = contentPadding.calculateBottomPadding() + 20.dp,
      ),
    verticalArrangement = Arrangement.spacedBy(14.dp),
  ) {
    item {
      Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
        Column(
          modifier = Modifier.widthIn(max = 720.dp).fillMaxWidth(),
          verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
          if (statusBanner != null) {
            Surface(
              shape = RoundedCornerShape(16.dp),
              color = FlagAmberBg,
              border = BorderStroke(1.dp, FlagAmber.copy(alpha = 0.5f)),
              modifier = Modifier.fillMaxWidth().clickable { viewModel.clearStatusBanner() },
            ) {
              Text(
                text = statusBanner ?: "",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.padding(12.dp),
              )
            }
          }

          FrostedPaperCard(cornerRadius = 24.dp) {
            Text(
              text = "CUSTOM DRILL BUILDER",
              style = MaterialTheme.typography.labelMedium,
              color = MaterialTheme.colorScheme.primary,
            )
            Spacer(Modifier.height(4.dp))
            Text(
              text = "Rakit Latihan Subtes Spesifik",
              style = MaterialTheme.typography.titleLarge,
              color = MaterialTheme.colorScheme.onSurface,
            )
            Spacer(Modifier.height(12.dp))

            Text(
              text = "1. Pilih Subtes",
              style = MaterialTheme.typography.labelLarge,
              color = MaterialTheme.colorScheme.onSurface,
            )
            Spacer(Modifier.height(8.dp))
            FlowRow(
              horizontalArrangement = Arrangement.spacedBy(8.dp),
              verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
              SubtestCode.entries.forEach { code ->
                val selected = drillState.selectedSubtest == code
                FilterChip(
                  selected = selected,
                  onClick = { viewModel.selectDrillSubtest(code) },
                  label = {
                    Text(
                      text = code.label,
                      style = MaterialTheme.typography.labelLarge.copy(fontFamily = JetBrainsMono),
                    )
                  },
                  colors =
                    FilterChipDefaults.filterChipColors(
                      selectedContainerColor = CobaltBright,
                      selectedLabelColor = Color.White,
                    ),
                  modifier = Modifier.testTag("drill_subtest_${code.name}"),
                )
              }
            }
            Text(
              text = drillState.selectedSubtest.fullName,
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.primary,
              modifier = Modifier.padding(top = 4.dp),
            )

            Spacer(Modifier.height(16.dp))
            Text(
              text = "2. Filter Topik (Opsional)",
              style = MaterialTheme.typography.labelLarge,
              color = MaterialTheme.colorScheme.onSurface,
            )
            Spacer(Modifier.height(8.dp))
            FlowRow(
              horizontalArrangement = Arrangement.spacedBy(8.dp),
              verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
              topics.forEachIndexed { idx, topic ->
                val selected = topic in drillState.selectedTopics
                FilterChip(
                  selected = selected,
                  onClick = { viewModel.toggleDrillTopic(topic) },
                  label = { Text(topic, style = MaterialTheme.typography.labelMedium) },
                  modifier = Modifier.testTag("drill_topic_$idx"),
                )
              }
            }

            Spacer(Modifier.height(16.dp))
            Text(
              text = "3. Prioritas Penguasaan",
              style = MaterialTheme.typography.labelLarge,
              color = MaterialTheme.colorScheme.onSurface,
            )
            Spacer(Modifier.height(8.dp))
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
              DrillMasteryFilter.entries.forEach { filter ->
                val selected = drillState.masteryFilter == filter
                Surface(
                  modifier =
                    Modifier
                      .fillMaxWidth()
                      .clip(RoundedCornerShape(16.dp))
                      .clickable { viewModel.selectDrillFilter(filter) }
                      .testTag("drill_filter_${filter.name}"),
                  shape = RoundedCornerShape(16.dp),
                  color =
                    if (selected) MaterialTheme.colorScheme.primaryContainer
                    else MaterialTheme.colorScheme.surface.copy(alpha = 0.65f),
                  border =
                    BorderStroke(
                      1.dp,
                      if (selected) CobaltBright else MaterialTheme.colorScheme.outlineVariant,
                    ),
                ) {
                  Column(modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)) {
                    Text(
                      text = filter.title,
                      style = MaterialTheme.typography.titleSmall,
                      color =
                        if (selected) MaterialTheme.colorScheme.primary
                        else MaterialTheme.colorScheme.onSurface,
                    )
                    Text(
                      text = filter.description,
                      style = MaterialTheme.typography.bodySmall,
                      color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                  }
                }
              }
            }

            Spacer(Modifier.height(16.dp))
            Text(
              text = "4. Jumlah Soal",
              style = MaterialTheme.typography.labelLarge,
              color = MaterialTheme.colorScheme.onSurface,
            )
            Spacer(Modifier.height(8.dp))
            Row(
              modifier = Modifier.fillMaxWidth(),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.SpaceBetween,
            ) {
              Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                listOf(3, 5, 10, 15).forEach { preset ->
                  FilterChip(
                    selected = drillState.requestedCount == preset,
                    onClick = { viewModel.setDrillRequestedCount(preset) },
                    label = {
                      Text(
                        text = preset.toString(),
                        style = MaterialTheme.typography.labelLarge.copy(fontFamily = JetBrainsMono),
                      )
                    },
                    modifier = Modifier.testTag("drill_count_preset_$preset"),
                  )
                }
              }
              Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(
                  onClick = { viewModel.setDrillRequestedCount(drillState.requestedCount - 1) },
                  modifier = Modifier.size(44.dp).testTag("drill_count_minus"),
                ) {
                  Icon(Icons.Filled.Remove, contentDescription = "Kurangi jumlah soal")
                }
                Text(
                  text = drillState.requestedCount.toString(),
                  style = MaterialTheme.typography.titleMedium.copy(fontFamily = JetBrainsMono),
                  modifier = Modifier.padding(horizontal = 6.dp),
                )
                IconButton(
                  onClick = { viewModel.setDrillRequestedCount(drillState.requestedCount + 1) },
                  modifier = Modifier.size(44.dp).testTag("drill_count_plus"),
                ) {
                  Icon(Icons.Filled.Add, contentDescription = "Tambah jumlah soal")
                }
              }
            }

            Spacer(Modifier.height(14.dp))
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Text(
                text = "Pool cocok: ${matchingPool.size} soal",
                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                color =
                  if (matchingPool.isEmpty()) TrapRed
                  else MaterialTheme.colorScheme.onSurfaceVariant,
              )
            }
            Spacer(Modifier.height(10.dp))
            val actualCount = minOf(drillState.requestedCount, matchingPool.size)
            LiquidPillButton(
              text =
                if (matchingPool.isEmpty()) "Tidak Ada Soal Cocok"
                else "Mulai Latihan ($actualCount Soal)",
              onClick = { viewModel.startCustomDrill(masteryDocs) },
              enabled = matchingPool.isNotEmpty(),
              icon = Icons.Filled.PlayArrow,
              modifier = Modifier.fillMaxWidth().testTag("start_drill_button"),
            )
          }
        }
      }
    }
  }
}
