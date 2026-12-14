package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.curriculum.UtbkQuestionBank
import com.example.data.model.SubtestCode
import com.example.data.model.TryoutMode
import com.example.data.model.TryoutRecordDoc
import com.example.data.model.UiState
import com.example.ui.KognisiaViewModel
import com.example.ui.components.FrostedPaperCard
import com.example.ui.components.LiquidPillButton
import com.example.ui.theme.JetBrainsMono
import com.example.ui.theme.MasterEmerald
import com.example.ui.theme.MasterEmeraldBg
import com.example.ui.theme.TrapRed

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun TryoutScreen(
  viewModel: KognisiaViewModel,
  contentPadding: PaddingValues,
  onStartTryout: (TryoutMode) -> Unit,
) {
  val historyState by viewModel.tryoutHistoryState.collectAsStateWithLifecycle()
  val miniCount = UtbkQuestionBank.buildMiniTryoutSet().size
  val fullCount = UtbkQuestionBank.allQuestions.size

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
          // Tryout Mini Card
          FrostedPaperCard(cornerRadius = 24.dp) {
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Surface(shape = CircleShape, color = MaterialTheme.colorScheme.primaryContainer) {
                Row(
                  modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                  verticalAlignment = Alignment.CenterVertically,
                ) {
                  Icon(
                    Icons.Filled.Bolt,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(16.dp),
                  )
                  Spacer(Modifier.width(4.dp))
                  Text(
                    text = "SIMULASI KILAT",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.primary,
                  )
                }
              }
              Text(
                text = "$miniCount Soal • 20 Menit",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
            }
            Spacer(Modifier.height(10.dp))
            Text(
              text = "Tryout Mini SNBT",
              style = MaterialTheme.typography.titleLarge,
              color = MaterialTheme.colorScheme.onSurface,
            )
            Spacer(Modifier.height(4.dp))
            Text(
              text =
                "Paket proporsional mencakup seluruh 7 subtes (PU, PPU, PBM, PK, LBI, LBE, PM) dengan 3 format soal CBT resmi untuk pemanasan harian.",
              style = MaterialTheme.typography.bodyMedium,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(Modifier.height(14.dp))
            LiquidPillButton(
              text = "Mulai Tryout Mini",
              onClick = { onStartTryout(TryoutMode.MINI) },
              icon = Icons.Filled.Timer,
              modifier = Modifier.fillMaxWidth().testTag("start_tryout_mini"),
            )
          }

          // Tryout Normal Card
          FrostedPaperCard(cornerRadius = 24.dp) {
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Surface(shape = CircleShape, color = MasterEmeraldBg) {
                Text(
                  text = "7 BLOK SUBTES BERURUTAN",
                  style = MaterialTheme.typography.labelMedium,
                  color = MasterEmerald,
                  modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                )
              }
              Text(
                text = "$fullCount Soal • Blocking Time",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
            }
            Spacer(Modifier.height(10.dp))
            Text(
              text = "Tryout Normal Full SNBT",
              style = MaterialTheme.typography.titleLarge,
              color = MaterialTheme.colorScheme.onSurface,
            )
            Spacer(Modifier.height(4.dp))
            Text(
              text =
                "Simulasi penuh berurutan dengan sistem blocking time per subtes, penanda Ragu-ragu, stabilo kalimat stimulus, dan Bedah Jebakan pasca-ujian.",
              style = MaterialTheme.typography.bodyMedium,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(Modifier.height(10.dp))
            FlowRow(
              horizontalArrangement = Arrangement.spacedBy(6.dp),
              verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
              SubtestCode.entries.forEach { code ->
                Surface(
                  shape = RoundedCornerShape(10.dp),
                  color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.7f),
                ) {
                  Text(
                    text = "${code.label} (${code.normalMinutes}m)",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                  )
                }
              }
            }
            Spacer(Modifier.height(14.dp))
            LiquidPillButton(
              text = "Mulai Tryout Normal",
              onClick = { onStartTryout(TryoutMode.NORMAL) },
              icon = Icons.Filled.Timer,
              modifier = Modifier.fillMaxWidth().testTag("start_tryout_normal"),
            )
          }

          Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.padding(top = 4.dp),
          ) {
            Icon(
              Icons.Filled.History,
              contentDescription = null,
              tint = MaterialTheme.colorScheme.primary,
              modifier = Modifier.size(18.dp),
            )
            Text(
              text = "Riwayat Tryout Tersimpan",
              style = MaterialTheme.typography.titleMedium,
              color = MaterialTheme.colorScheme.onBackground,
            )
          }
        }
      }
    }

    when (val state = historyState) {
      is UiState.Loading -> {
        item {
          Box(modifier = Modifier.fillMaxWidth().padding(24.dp), contentAlignment = Alignment.Center) {
            CircularProgressIndicator()
          }
        }
      }
      is UiState.Error -> {
        item {
          Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
            FrostedPaperCard(modifier = Modifier.widthIn(max = 720.dp).fillMaxWidth()) {
              Text(text = state.message, style = MaterialTheme.typography.bodySmall, color = TrapRed)
            }
          }
        }
      }
      is UiState.Success -> {
        if (state.data.isEmpty()) {
          item {
            Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
              FrostedPaperCard(modifier = Modifier.widthIn(max = 720.dp).fillMaxWidth()) {
                Text(
                  text = "Belum ada riwayat tryout. Selesaikan Tryout Mini atau Normal untuk melihat estimasi skor IRT pertamamu.",
                  style = MaterialTheme.typography.bodyMedium,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
              }
            }
          }
        } else {
          items(state.data, key = { it.id }) { record ->
            Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
              TryoutHistoryItemCard(
                record = record,
                modifier = Modifier.widthIn(max = 720.dp).fillMaxWidth(),
              )
            }
          }
        }
      }
    }
  }
}

@Composable
private fun TryoutHistoryItemCard(
  record: TryoutRecordDoc,
  modifier: Modifier = Modifier,
) {
  val minutes = record.durationSec / 60
  val seconds = record.durationSec % 60
  FrostedPaperCard(modifier = modifier, cornerRadius = 20.dp) {
    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.SpaceBetween,
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(
          text = record.title,
          style = MaterialTheme.typography.titleSmall,
          color = MaterialTheme.colorScheme.onSurface,
        )
        Text(
          text = "Benar ${record.correctCount}/${record.totalQuestions} • Durasi %02d:%02d".format(minutes, seconds),
          style = MaterialTheme.typography.bodySmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
      }
      Surface(
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.primaryContainer,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.2f)),
      ) {
        Column(
          modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
          horizontalAlignment = Alignment.CenterHorizontally,
        ) {
          Text(
            text = record.irtScore.toString(),
            style = MaterialTheme.typography.titleMedium.copy(fontFamily = JetBrainsMono),
            color = MaterialTheme.colorScheme.primary,
          )
          Text(
            text = "IRT",
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onPrimaryContainer,
          )
        }
      }
    }
  }
}
