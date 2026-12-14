package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.BorderColor
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Flag
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.outlined.Flag
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.model.UtbkQuestion
import com.example.ui.ActiveTryoutState
import com.example.ui.KognisiaViewModel
import com.example.ui.components.FrostedPaperCard
import com.example.ui.components.LiquidCanvasBackground
import com.example.ui.components.LiquidGlassCapsule
import com.example.ui.components.UtbkQuestionInput
import com.example.ui.theme.CobaltBright
import com.example.ui.theme.FlagAmber
import com.example.ui.theme.FlagAmberBg
import com.example.ui.theme.JetBrainsMono
import com.example.ui.theme.MasterEmerald
import com.example.ui.theme.TrapRed

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CbtExamScreen(
  viewModel: KognisiaViewModel,
  onTryoutFinished: () -> Unit,
  onExitCancelled: () -> Unit,
) {
  val tryoutState by viewModel.activeTryout.collectAsStateWithLifecycle()
  val active = tryoutState ?: return

  var showGridSheet by remember { mutableStateOf(false) }
  var showExitDialog by remember { mutableStateOf(false) }
  var showFinishDialog by remember { mutableStateOf(false) }
  var compactShowStimulus by remember { mutableStateOf(true) }

  BackHandler { showExitDialog = true }

  val block = active.currentBlock
  val question = active.currentQuestion
  val isFlagged = question.id in active.flaggedIds
  val isLastQuestionInBlock = active.currentQuestionIndex >= block.questions.lastIndex
  val isLastBlock = active.currentBlockIndex >= active.blocks.lastIndex

  LiquidCanvasBackground {
    Column(modifier = Modifier.fillMaxSize()) {
      // Distraction-free CBT Top Bar
      Row(
        modifier =
          Modifier
            .fillMaxWidth()
            .statusBarsPadding()
            .padding(horizontal = 12.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
      ) {
        IconButton(
          onClick = { showExitDialog = true },
          modifier = Modifier.size(48.dp).testTag("cbt_exit_button"),
        ) {
          Icon(
            imageVector = Icons.Filled.Close,
            contentDescription = "Batalkan tryout",
            tint = MaterialTheme.colorScheme.onBackground,
          )
        }

        Column(modifier = Modifier.weight(1f).padding(horizontal = 4.dp)) {
          Text(
            text = block.label,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.primary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
          )
          Text(
            text =
              "Soal ${active.currentQuestionIndex + 1}/${block.questions.size}" +
                if (active.blocks.size > 1) " • Subtes ${active.currentBlockIndex + 1}/${active.blocks.size}"
                else "",
            style = MaterialTheme.typography.titleSmall,
            color = MaterialTheme.colorScheme.onBackground,
            maxLines = 1,
          )
        }

        // Dynamic Countdown Capsule
        val timerColor =
          when {
            active.blockSecondsLeft <= 30 -> TrapRed
            active.blockSecondsLeft <= 120 -> FlagAmber
            else -> MaterialTheme.colorScheme.primary
          }
        LiquidGlassCapsule(modifier = Modifier.padding(end = 6.dp)) {
          Text(
            text = formatMmSs(active.blockSecondsLeft),
            style = MaterialTheme.typography.titleSmall.copy(
              fontFamily = JetBrainsMono,
              fontFeatureSettings = "tnum",
            ),
            color = timerColor,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
          )
        }

        IconButton(
          onClick = { viewModel.toggleHighlighterMode() },
          modifier = Modifier.size(44.dp).testTag("cbt_highlighter_toggle"),
        ) {
          Icon(
            imageVector = Icons.Filled.BorderColor,
            contentDescription = "Mode stabilo kalimat",
            tint =
              if (active.highlighterEnabled) FlagAmber
              else MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }

        IconButton(
          onClick = { viewModel.toggleTryoutFlag(question.id) },
          modifier = Modifier.size(44.dp).testTag("cbt_flag_button"),
        ) {
          Icon(
            imageVector = if (isFlagged) Icons.Filled.Flag else Icons.Outlined.Flag,
            contentDescription = if (isFlagged) "Hapus tanda ragu-ragu" else "Tandai ragu-ragu",
            tint = if (isFlagged) FlagAmber else MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }

        IconButton(
          onClick = { showGridSheet = true },
          modifier = Modifier.size(44.dp).testTag("cbt_nav_grid_button"),
        ) {
          Icon(
            imageVector = Icons.Filled.GridView,
            contentDescription = "Peta nomor soal",
            tint = MaterialTheme.colorScheme.onBackground,
          )
        }
      }

      // Adaptive Split-Screen Body
      BoxWithConstraints(
        modifier = Modifier.weight(1f).fillMaxWidth().padding(horizontal = 14.dp),
      ) {
        if (maxWidth >= 700.dp) {
          Row(
            modifier = Modifier.fillMaxSize(),
            horizontalArrangement = Arrangement.spacedBy(14.dp),
          ) {
            StimulusPane(
              question = question,
              active = active,
              onToggleLine = { lineIdx -> viewModel.toggleSentenceHighlight(question.id, lineIdx) },
              modifier = Modifier.weight(1f).fillMaxHeight(),
            )
            QuestionPane(
              question = question,
              active = active,
              onAnswerChanged = { viewModel.setTryoutAnswer(question.id, it) },
              modifier = Modifier.weight(1f).fillMaxHeight(),
            )
          }
        } else {
          Column(modifier = Modifier.fillMaxSize()) {
            // Compact Phone [Stimulus] | [Soal] Toggle
            Row(
              modifier = Modifier.fillMaxWidth().padding(bottom = 10.dp),
              horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              Surface(
                modifier =
                  Modifier
                    .weight(1f)
                    .height(44.dp)
                    .clip(CircleShape)
                    .clickable { compactShowStimulus = true }
                    .testTag("cbt_tab_stimulus"),
                shape = CircleShape,
                color =
                  if (compactShowStimulus) CobaltBright
                  else MaterialTheme.colorScheme.surface.copy(alpha = 0.8f),
                border =
                  BorderStroke(
                    1.dp,
                    if (compactShowStimulus) CobaltBright else MaterialTheme.colorScheme.outlineVariant,
                  ),
              ) {
                Box(contentAlignment = Alignment.Center) {
                  Text(
                    text = "Bacaan / Stimulus",
                    style = MaterialTheme.typography.labelLarge,
                    color =
                      if (compactShowStimulus) Color.White else MaterialTheme.colorScheme.onSurface,
                  )
                }
              }

              Surface(
                modifier =
                  Modifier
                    .weight(1f)
                    .height(44.dp)
                    .clip(CircleShape)
                    .clickable { compactShowStimulus = false }
                    .testTag("cbt_tab_question"),
                shape = CircleShape,
                color =
                  if (!compactShowStimulus) CobaltBright
                  else MaterialTheme.colorScheme.surface.copy(alpha = 0.8f),
                border =
                  BorderStroke(
                    1.dp,
                    if (!compactShowStimulus) CobaltBright else MaterialTheme.colorScheme.outlineVariant,
                  ),
              ) {
                Box(contentAlignment = Alignment.Center) {
                  Text(
                    text = "Soal & Jawaban",
                    style = MaterialTheme.typography.labelLarge,
                    color =
                      if (!compactShowStimulus) Color.White else MaterialTheme.colorScheme.onSurface,
                  )
                }
              }
            }

            if (compactShowStimulus) {
              StimulusPane(
                question = question,
                active = active,
                onToggleLine = { lineIdx -> viewModel.toggleSentenceHighlight(question.id, lineIdx) },
                modifier = Modifier.weight(1f).fillMaxWidth(),
              )
            } else {
              QuestionPane(
                question = question,
                active = active,
                onAnswerChanged = { viewModel.setTryoutAnswer(question.id, it) },
                modifier = Modifier.weight(1f).fillMaxWidth(),
              )
            }
          }
        }
      }

      // Bottom CBT Navigation Bar
      Row(
        modifier =
          Modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(horizontal = 14.dp, vertical = 10.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        OutlinedButton(
          onClick = { viewModel.navigateTryoutQuestion(active.currentQuestionIndex - 1) },
          enabled = active.currentQuestionIndex > 0,
          modifier = Modifier.weight(1f).height(48.dp).testTag("cbt_prev_button"),
          shape = CircleShape,
        ) {
          Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = null, modifier = Modifier.size(18.dp))
          Spacer(Modifier.width(6.dp))
          Text("Sebelumnya", maxLines = 1)
        }

        if (!isLastQuestionInBlock) {
          Button(
            onClick = { viewModel.navigateTryoutQuestion(active.currentQuestionIndex + 1) },
            modifier = Modifier.weight(1f).height(48.dp).testTag("cbt_next_button"),
            shape = CircleShape,
            colors = ButtonDefaults.buttonColors(containerColor = CobaltBright),
          ) {
            Text("Selanjutnya", maxLines = 1)
            Spacer(Modifier.width(6.dp))
            Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null, modifier = Modifier.size(18.dp))
          }
        } else {
          Button(
            onClick = { showFinishDialog = true },
            modifier = Modifier.weight(1f).height(48.dp).testTag("cbt_finish_button"),
            shape = CircleShape,
            colors = ButtonDefaults.buttonColors(containerColor = MasterEmerald),
          ) {
            Text(if (isLastBlock) "Kumpulkan Tryout" else "Lanjut Subtes", maxLines = 1)
          }
        }
      }
    }
  }

  if (showGridSheet) {
    ModalBottomSheet(onDismissRequest = { showGridSheet = false }) {
      Column(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        Text(
          text = "Navigasi Soal — ${block.label}",
          style = MaterialTheme.typography.titleMedium,
          color = MaterialTheme.colorScheme.onSurface,
        )
        LazyVerticalGrid(
          columns = GridCells.Adaptive(minSize = 52.dp),
          horizontalArrangement = Arrangement.spacedBy(8.dp),
          verticalArrangement = Arrangement.spacedBy(8.dp),
          modifier = Modifier.height(220.dp),
        ) {
          items(block.questions.size) { idx ->
            val q = block.questions[idx]
            val answered = active.answers.containsKey(q.id)
            val flagged = q.id in active.flaggedIds
            val current = idx == active.currentQuestionIndex

            val bg =
              when {
                flagged -> FlagAmber
                answered -> CobaltBright
                else -> MaterialTheme.colorScheme.surfaceVariant
              }
            val fg =
              if (flagged || answered) Color.White else MaterialTheme.colorScheme.onSurface

            Surface(
              modifier =
                Modifier
                  .aspectRatio(1f)
                  .clip(RoundedCornerShape(12.dp))
                  .clickable {
                    viewModel.navigateTryoutQuestion(idx)
                    showGridSheet = false
                  }
                  .testTag("cbt_grid_item_$idx"),
              shape = RoundedCornerShape(12.dp),
              color = bg,
              border =
                if (current) BorderStroke(2.5.dp, MaterialTheme.colorScheme.onBackground) else null,
            ) {
              Box(contentAlignment = Alignment.Center) {
                Text(
                  text = "${idx + 1}",
                  style = MaterialTheme.typography.titleSmall.copy(fontFamily = JetBrainsMono),
                  color = fg,
                )
              }
            }
          }
        }
        Spacer(Modifier.height(12.dp))
      }
    }
  }

  if (showExitDialog) {
    AlertDialog(
      onDismissRequest = { showExitDialog = false },
      title = { Text("Keluar dari Tryout?") },
      text = { Text("Sesi CBT yang sedang berlangsung akan dibatalkan dan tidak disimpan ke riwayat.") },
      confirmButton = {
        TextButton(
          onClick = {
            showExitDialog = false
            viewModel.cancelTryout()
            onExitCancelled()
          }
        ) {
          Text("Batalkan Sesi", color = TrapRed)
        }
      },
      dismissButton = {
        TextButton(onClick = { showExitDialog = false }) { Text("Lanjutkan Ujian") }
      },
    )
  }

  if (showFinishDialog) {
    AlertDialog(
      onDismissRequest = { showFinishDialog = false },
      title = { Text(if (isLastBlock) "Kumpulkan Jawaban Tryout?" else "Akhiri Blok Subtes Ini?") },
      text = {
        val answeredCount = block.questions.count { active.answers.containsKey(it.id) }
        Text(
          "Kamu telah menjawab $answeredCount dari ${block.questions.size} soal di blok ini." +
            if (!isLastBlock) " Kamu tidak bisa kembali ke blok subtes ini setelah lanjut." else ""
        )
      },
      confirmButton = {
        Button(
          onClick = {
            showFinishDialog = false
            viewModel.advanceSubtestBlockOrFinish(onFinished = onTryoutFinished)
          },
          colors = ButtonDefaults.buttonColors(containerColor = MasterEmerald),
        ) {
          Text(if (isLastBlock) "Kumpulkan" else "Lanjut Subtes")
        }
      },
      dismissButton = {
        TextButton(onClick = { showFinishDialog = false }) { Text("Periksa Lagi") }
      },
    )
  }
}

@Composable
private fun StimulusPane(
  question: UtbkQuestion,
  active: ActiveTryoutState,
  onToggleLine: (Int) -> Unit,
  modifier: Modifier = Modifier,
) {
  FrostedPaperCard(
    modifier = modifier,
    cornerRadius = 22.dp,
    contentPadding = PaddingValues(16.dp),
  ) {
    Column(
      modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()),
      verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Text(
          text = question.subtestCode.label + " • " + question.topic,
          style = MaterialTheme.typography.labelMedium,
          color = MaterialTheme.colorScheme.primary,
        )
        if (active.highlighterEnabled) {
          Text(
            text = "Mode Stabilo Aktif (Ketuk kalimat)",
            style = MaterialTheme.typography.labelMedium,
            color = FlagAmber,
          )
        }
      }
      Text(
        text = question.stimulusTitle,
        style = MaterialTheme.typography.titleMedium,
        color = MaterialTheme.colorScheme.onSurface,
      )
      question.stimulusSentences.forEachIndexed { idx, line ->
        val key = "${question.id}_$idx"
        val isHighlighted = key in active.highlightedLines
        Box(
          modifier =
            Modifier
              .fillMaxWidth()
              .clip(RoundedCornerShape(10.dp))
              .background(if (isHighlighted) FlagAmberBg else Color.Transparent)
              .clickable(enabled = active.highlighterEnabled) { onToggleLine(idx) }
              .padding(horizontal = 6.dp, vertical = 4.dp),
        ) {
          Text(
            text = line,
            style = MaterialTheme.typography.bodyLarge.copy(
              fontWeight = if (isHighlighted) FontWeight.Medium else FontWeight.Normal
            ),
            color = MaterialTheme.colorScheme.onSurface,
          )
        }
      }
    }
  }
}

@Composable
private fun QuestionPane(
  question: UtbkQuestion,
  active: ActiveTryoutState,
  onAnswerChanged: (com.example.data.model.UserAnswer) -> Unit,
  modifier: Modifier = Modifier,
) {
  FrostedPaperCard(
    modifier = modifier,
    cornerRadius = 22.dp,
    contentPadding = PaddingValues(16.dp),
  ) {
    Column(
      modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()),
      verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      Text(
        text = question.format.displayName,
        style = MaterialTheme.typography.labelMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )
      Text(
        text = question.questionText,
        style = MaterialTheme.typography.titleMedium,
        color = MaterialTheme.colorScheme.onSurface,
      )
      UtbkQuestionInput(
        question = question,
        userAnswer = active.answers[question.id],
        onAnswerChanged = onAnswerChanged,
        revealEvaluation = false,
        enabled = true,
      )
    }
  }
}

private fun formatMmSs(totalSeconds: Int): String {
  val m = totalSeconds / 60
  val s = totalSeconds % 60
  return "%02d:%02d".format(m, s)
}
