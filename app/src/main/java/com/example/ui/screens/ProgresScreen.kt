package com.example.ui.screens

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.material.icons.automirrored.filled.TrendingDown
import androidx.compose.material.icons.automirrored.filled.TrendingUp
import androidx.compose.material.icons.filled.Build
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.engine.MasteryEngine
import com.example.data.model.ActivityLogDoc
import com.example.data.model.SubtestCode
import com.example.data.model.SubtestStatDoc
import com.example.data.model.UiState
import com.example.ui.KognisiaViewModel
import com.example.ui.components.FrostedPaperCard
import com.example.ui.components.SubtestRadarChart
import com.example.ui.theme.FlagAmber
import com.example.ui.theme.FlagAmberBg
import com.example.ui.theme.JetBrainsMono
import com.example.ui.theme.MasterEmerald
import com.example.ui.theme.MasterEmeraldBg
import com.example.ui.theme.TrapRed
import com.example.ui.theme.TrapRedBg
import kotlin.math.roundToInt

@Composable
fun ProgresScreen(
  viewModel: KognisiaViewModel,
  contentPadding: PaddingValues,
  onRecoverSubtest: (SubtestCode) -> Unit,
) {
  val statsState by viewModel.subtestStatsState.collectAsStateWithLifecycle()
  val logsState by viewModel.activityLogsState.collectAsStateWithLifecycle()

  val orderedStats: List<SubtestStatDoc> =
    when (val s = statsState) {
      is UiState.Success -> {
        val byCode = s.data.associateBy { it.subtestCode }
        SubtestCode.entries.map { code ->
          byCode[code.name] ?: SubtestStatDoc(subtestCode = code.name, masteryPct = 40.0)
        }
      }
      else -> SubtestCode.entries.map { SubtestStatDoc(subtestCode = it.name, masteryPct = 40.0) }
    }

  val avgMastery =
    if (orderedStats.isNotEmpty()) orderedStats.sumOf { it.masteryPct } / orderedStats.size
    else 40.0
  val estIrt = (250.0 + (avgMastery / 100.0) * 650.0).roundToInt().coerceIn(200, 1000)
  val totalPending = orderedStats.sumOf { it.wrongPendingCount }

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
          // Summary Banner Card
          FrostedPaperCard(cornerRadius = 24.dp) {
            Text(
              text = "ANALITIK PEMAHAMAN REAL-TIME",
              style = MaterialTheme.typography.labelMedium,
              color = MaterialTheme.colorScheme.primary,
            )
            Spacer(Modifier.height(8.dp))
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Column {
                Text(
                  text = "%.1f%%".format(avgMastery),
                  style = MaterialTheme.typography.displaySmall.copy(fontFamily = JetBrainsMono),
                  color = MaterialTheme.colorScheme.onSurface,
                )
                Text(
                  text = "Penguasaan Global (7 Subtes)",
                  style = MaterialTheme.typography.bodySmall,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
              }

              Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Surface(
                  shape = RoundedCornerShape(14.dp),
                  color = MaterialTheme.colorScheme.primaryContainer,
                ) {
                  Column(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                  ) {
                    Text(
                      text = estIrt.toString(),
                      style = MaterialTheme.typography.titleMedium.copy(fontFamily = JetBrainsMono),
                      color = MaterialTheme.colorScheme.primary,
                    )
                    Text(
                      text = "Est. IRT",
                      style = MaterialTheme.typography.labelMedium,
                      color = MaterialTheme.colorScheme.onPrimaryContainer,
                    )
                  }
                }
                Surface(
                  shape = RoundedCornerShape(14.dp),
                  color = if (totalPending > 0) TrapRedBg else MasterEmeraldBg,
                ) {
                  Column(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                  ) {
                    Text(
                      text = totalPending.toString(),
                      style = MaterialTheme.typography.titleMedium.copy(fontFamily = JetBrainsMono),
                      color = if (totalPending > 0) TrapRed else MasterEmerald,
                    )
                    Text(
                      text = "Perlu Perbaikan",
                      style = MaterialTheme.typography.labelMedium,
                      color = if (totalPending > 0) TrapRed else MasterEmerald,
                    )
                  }
                }
              }
            }
          }

          // 7-Axis Radar Chart Card
          FrostedPaperCard(cornerRadius = 24.dp) {
            Text(
              text = "Peta Kekuatan 7 Subtes",
              style = MaterialTheme.typography.titleMedium,
              color = MaterialTheme.colorScheme.onSurface,
            )
            Text(
              text = "Skor naik saat benar, turun jika salah, dan mendapat Recovery Boost 1.5x saat soal salah berhasil diperbaiki.",
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(Modifier.height(10.dp))
            Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
              if (statsState is UiState.Loading) {
                CircularProgressIndicator(modifier = Modifier.padding(32.dp))
              } else {
                SubtestRadarChart(stats = orderedStats)
              }
            }
          }

          Text(
            text = "Rincian Pemahaman Per Subtes",
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onBackground,
          )
        }
      }
    }

    items(orderedStats, key = { it.subtestCode }) { stat ->
      val code = SubtestCode.entries.firstOrNull { it.name == stat.subtestCode } ?: SubtestCode.PU
      Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
        SubtestDetailCard(
          code = code,
          stat = stat,
          onRecover = { onRecoverSubtest(code) },
          modifier = Modifier.widthIn(max = 720.dp).fillMaxWidth(),
        )
      }
    }

    item {
      Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
        Column(
          modifier = Modifier.widthIn(max = 720.dp).fillMaxWidth(),
          verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          Text(
            text = "Log Perubahan Skor Terkini",
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onBackground,
            modifier = Modifier.padding(top = 6.dp),
          )
          when (val logs = logsState) {
            is UiState.Loading -> CircularProgressIndicator()
            is UiState.Error -> Text(logs.message, color = TrapRed)
            is UiState.Success -> {
              if (logs.data.isEmpty()) {
                FrostedPaperCard {
                  Text(
                    text = "Belum ada aktivitas soal tercatat. Kerjakan Latihan atau Tryout untuk melihat dinamika persentase pemahamanmu.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                  )
                }
              } else {
                logs.data.forEach { log -> ActivityLogCard(log = log) }
              }
            }
          }
        }
      }
    }
  }
}

@Composable
private fun SubtestDetailCard(
  code: SubtestCode,
  stat: SubtestStatDoc,
  onRecover: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val tier = MasteryEngine.getMasteryTierBadge(stat.masteryPct)
  val animProgress by
    animateFloatAsState(
      targetValue = (stat.masteryPct / 100.0).toFloat().coerceIn(0f, 1f),
      label = "progress_${code.name}",
    )

  FrostedPaperCard(modifier = modifier, cornerRadius = 22.dp) {
    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.SpaceBetween,
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Row(
        modifier = Modifier.weight(1f),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        Surface(shape = CircleShape, color = MaterialTheme.colorScheme.primaryContainer) {
          Text(
            text = code.label,
            style = MaterialTheme.typography.labelLarge.copy(fontFamily = JetBrainsMono),
            color = MaterialTheme.colorScheme.primary,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
          )
        }
        Column {
          Text(
            text = code.fullName,
            style = MaterialTheme.typography.titleSmall,
            color = MaterialTheme.colorScheme.onSurface,
          )
          Text(
            text = "Tier: ${tier.label} • ${stat.totalCorrect}/${stat.totalAnswered} benar",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
      }

      Column(horizontalAlignment = Alignment.End) {
        Text(
          text = "%.1f%%".format(stat.masteryPct),
          style = MaterialTheme.typography.titleMedium.copy(fontFamily = JetBrainsMono),
          color = MaterialTheme.colorScheme.onSurface,
        )
        if (stat.lastDelta != 0.0) {
          val positive = stat.lastDelta >= 0.0
          Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
              imageVector =
                if (positive) Icons.AutoMirrored.Filled.TrendingUp
                else Icons.AutoMirrored.Filled.TrendingDown,
              contentDescription = null,
              tint = if (positive) MasterEmerald else TrapRed,
              modifier = Modifier.size(14.dp),
            )
            Spacer(Modifier.width(3.dp))
            Text(
              text = "${if (positive) "+" else ""}${stat.lastDelta}%",
              style = MaterialTheme.typography.labelSmall,
              color = if (positive) MasterEmerald else TrapRed,
            )
          }
        }
      }
    }

    Spacer(Modifier.height(10.dp))
    LinearProgressIndicator(
      progress = { animProgress },
      modifier = Modifier.fillMaxWidth().height(8.dp).clip(CircleShape),
      color =
        when {
          stat.masteryPct >= 80.0 -> MasterEmerald
          stat.masteryPct >= 50.0 -> MaterialTheme.colorScheme.primary
          else -> FlagAmber
        },
    )

    if (stat.wrongPendingCount > 0L) {
      Spacer(Modifier.height(10.dp))
      OutlinedButton(
        onClick = onRecover,
        modifier = Modifier.fillMaxWidth().height(48.dp).testTag("recover_subtest_${code.name}"),
        shape = CircleShape,
        border = BorderStroke(1.dp, FlagAmber.copy(alpha = 0.6f)),
        colors = ButtonDefaults.outlinedButtonColors(contentColor = FlagAmber),
      ) {
        Icon(Icons.Filled.Build, contentDescription = null, modifier = Modifier.size(16.dp))
        Spacer(Modifier.width(8.dp))
        Text(
          text = "Perbaiki ${stat.wrongPendingCount} soal salah (Recovery 1.5x) →",
          style = MaterialTheme.typography.labelLarge,
        )
      }
    }
  }
}

@Composable
private fun ActivityLogCard(log: ActivityLogDoc) {
  Surface(
    modifier = Modifier.fillMaxWidth(),
    shape = RoundedCornerShape(16.dp),
    color = MaterialTheme.colorScheme.surface.copy(alpha = 0.78f),
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
  ) {
    Row(
      modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
      horizontalArrangement = Arrangement.SpaceBetween,
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Text(
        text = log.summary,
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurface,
        modifier = Modifier.weight(1f).padding(end = 8.dp),
      )
      Surface(
        shape = CircleShape,
        color = if (log.positive) MasterEmeraldBg else TrapRedBg,
      ) {
        Text(
          text = "${if (log.delta >= 0) "+" else ""}${log.delta}%",
          style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
          color = if (log.positive) MasterEmerald else TrapRed,
          modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
        )
      }
    }
  }
}
