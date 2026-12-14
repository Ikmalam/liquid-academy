package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Book
import androidx.compose.material.icons.filled.Forum
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.curriculum.UtbkChapterCatalog
import com.example.data.model.LearningMode
import com.example.data.model.SubtestCode
import com.example.data.model.SubtestStatDoc
import com.example.data.model.UiState
import com.example.ui.KognisiaViewModel
import com.example.ui.components.FrostedPaperCard
import com.example.ui.components.LiquidPillButton
import com.example.ui.components.MainNavTab
import com.example.ui.theme.CobaltBright
import com.example.ui.theme.FlagAmber
import com.example.ui.theme.FlagAmberBg
import com.example.ui.theme.JetBrainsMono
import com.example.ui.theme.KubuIndoColor
import com.example.ui.theme.KubuLogikaColor
import com.example.ui.theme.MasterEmerald
import com.example.ui.theme.MasterEmeraldBg
import kotlin.math.roundToInt

@Composable
fun BerandaScreen(
  userName: String,
  learningMode: LearningMode,
  viewModel: KognisiaViewModel,
  contentPadding: PaddingValues,
  onNavigateTab: (MainNavTab) -> Unit,
  onOpenSettings: () -> Unit,
  onOpenAi: () -> Unit,
  onQuickRecoverWeakest: (SubtestCode) -> Unit,
) {
  val statsState by viewModel.subtestStatsState.collectAsStateWithLifecycle()
  val progressState by viewModel.chapterProgressState.collectAsStateWithLifecycle()

  val stats: List<SubtestStatDoc> =
    when (val s = statsState) {
      is UiState.Success -> s.data
      else -> SubtestCode.entries.map { SubtestStatDoc(subtestCode = it.name, masteryPct = 40.0) }
    }

  val avgMastery =
    if (stats.isNotEmpty()) stats.sumOf { it.masteryPct } / stats.size else 40.0
  val estIrt = (250.0 + (avgMastery / 100.0) * 650.0).roundToInt().coerceIn(200, 1000)
  val pendingErrors = stats.sumOf { it.wrongPendingCount }

  val weakestStat = stats.minByOrNull { it.masteryPct }
  val weakestCode =
    SubtestCode.entries.firstOrNull { it.name == weakestStat?.subtestCode } ?: SubtestCode.PU

  val completedChapters =
    when (val p = progressState) {
      is UiState.Success -> p.data.count { it.completed }
      else -> 0
    }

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
          // Hero Overview Card
          FrostedPaperCard(cornerRadius = 26.dp) {
            Text(
              text = "SELAMAT DATANG KEMBALI",
              style = MaterialTheme.typography.labelMedium,
              color = MaterialTheme.colorScheme.primary,
            )
            Spacer(Modifier.height(4.dp))
            Text(
              text = "Halo, ${userName.ifBlank { "Pejuang UTBK" }}",
              style = MaterialTheme.typography.headlineSmall,
              color = MaterialTheme.colorScheme.onSurface,
            )
            Spacer(Modifier.height(12.dp))

            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
              MetricChip(
                label = "Penguasaan",
                value = "%.1f%%".format(avgMastery),
                accent = CobaltBright,
                modifier = Modifier.weight(1f),
              )
              MetricChip(
                label = "Est. IRT",
                value = estIrt.toString(),
                accent = MasterEmerald,
                modifier = Modifier.weight(1f),
              )
              MetricChip(
                label = "Bab Lulus",
                value = "$completedChapters/${UtbkChapterCatalog.chapters.size}",
                accent = KubuLogikaColor,
                modifier = Modifier.weight(1f),
              )
            }
          }

          // Active Learning Mode Card
          FrostedPaperCard(cornerRadius = 24.dp) {
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Column(modifier = Modifier.weight(1f)) {
                Text(
                  text = "MODE BELAJAR AKTIF",
                  style = MaterialTheme.typography.labelMedium,
                  color = MaterialTheme.colorScheme.primary,
                )
                Spacer(Modifier.height(2.dp))
                Text(
                  text = "Mode ${learningMode.title}",
                  style = MaterialTheme.typography.titleLarge,
                  color = MaterialTheme.colorScheme.onSurface,
                )
                Spacer(Modifier.height(4.dp))
                Text(
                  text = learningMode.description,
                  style = MaterialTheme.typography.bodySmall,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
              }
            }
            Spacer(Modifier.height(12.dp))
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
              LiquidPillButton(
                text = "Buka Materi",
                onClick = { onNavigateTab(MainNavTab.MATERI) },
                icon = Icons.Filled.Book,
                modifier = Modifier.weight(1f).testTag("beranda_open_materi"),
              )
              OutlinedButton(
                onClick = onOpenSettings,
                modifier = Modifier.height(48.dp).testTag("beranda_open_settings"),
                shape = CircleShape,
              ) {
                Icon(Icons.Filled.Settings, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(6.dp))
                Text("Ganti Mode")
              }
            }
          }

          // Adaptive Focus Suggestion
          FrostedPaperCard(cornerRadius = 24.dp) {
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Surface(
                shape = CircleShape,
                color = if (pendingErrors > 0) FlagAmberBg else MasterEmeraldBg,
              ) {
                Text(
                  text =
                    if (pendingErrors > 0) "$pendingErrors SOAL PERLU PERBAIKAN"
                    else "FOKUS ADAPTIF HARI INI",
                  style = MaterialTheme.typography.labelMedium,
                  color = if (pendingErrors > 0) FlagAmber else MasterEmerald,
                  modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                )
              }
              Text(
                text = weakestCode.label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.primary,
              )
            }
            Spacer(Modifier.height(8.dp))
            Text(
              text = "Prioritaskan ${weakestCode.fullName}",
              style = MaterialTheme.typography.titleMedium,
              color = MaterialTheme.colorScheme.onSurface,
            )
            Text(
              text =
                "Pemahaman subtes ${weakestCode.label} saat ini %.1f%%. Asah sekarang untuk menaikkan skor IRT."
                  .format(weakestStat?.masteryPct ?: 40.0),
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(Modifier.height(12.dp))
            OutlinedButton(
              onClick = { onQuickRecoverWeakest(weakestCode) },
              modifier = Modifier.fillMaxWidth().height(48.dp).testTag("beranda_quick_recover"),
              shape = CircleShape,
            ) {
              Text("Mulai Latihan ${weakestCode.label}")
              Spacer(Modifier.width(8.dp))
              Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null, modifier = Modifier.size(18.dp))
            }
          }

          // Quick Menu Grid (2x2)
          Text(
            text = "Akses Cepat",
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onBackground,
          )

          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
          ) {
            QuickTile(
              title = "Latihan Soal",
              subtitle = "Filter topik & soal salah",
              icon = Icons.Filled.Tune,
              accent = CobaltBright,
              onClick = { onNavigateTab(MainNavTab.LATIHAN) },
              modifier = Modifier.weight(1f).testTag("beranda_tile_latihan"),
            )
            QuickTile(
              title = "Try Out CBT",
              subtitle = "Mini & Full Blocking Time",
              icon = Icons.Filled.Timer,
              accent = KubuIndoColor,
              onClick = { onNavigateTab(MainNavTab.TRYOUT) },
              modifier = Modifier.weight(1f).testTag("beranda_tile_tryout"),
            )
          }

          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
          ) {
            QuickTile(
              title = "Tutor AI",
              subtitle = "Tanya konsep & soal UTBK",
              icon = Icons.Filled.AutoAwesome,
              accent = KubuLogikaColor,
              onClick = onOpenAi,
              modifier = Modifier.weight(1f).testTag("beranda_tile_ai"),
            )
            QuickTile(
              title = "Medsos Belajar",
              subtitle = "Diskusi bareng pejuang UTBK",
              icon = Icons.Filled.Forum,
              accent = FlagAmber,
              onClick = { onNavigateTab(MainNavTab.MEDSOS) },
              modifier = Modifier.weight(1f).testTag("beranda_tile_medsos"),
            )
          }
        }
      }
    }
  }
}

@Composable
private fun MetricChip(
  label: String,
  value: String,
  accent: Color,
  modifier: Modifier = Modifier,
) {
  Surface(
    modifier = modifier,
    shape = RoundedCornerShape(18.dp),
    color = accent.copy(alpha = 0.12f),
    border = BorderStroke(1.dp, accent.copy(alpha = 0.25f)),
  ) {
    Column(
      modifier = Modifier.padding(horizontal = 10.dp, vertical = 10.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
    ) {
      Text(
        text = value,
        style = MaterialTheme.typography.titleMedium.copy(fontFamily = JetBrainsMono),
        color = accent,
      )
      Text(
        text = label,
        style = MaterialTheme.typography.labelMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )
    }
  }
}

@Composable
private fun QuickTile(
  title: String,
  subtitle: String,
  icon: ImageVector,
  accent: Color,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  FrostedPaperCard(
    modifier = modifier.clip(RoundedCornerShape(22.dp)).clickable(onClick = onClick),
    cornerRadius = 22.dp,
    contentPadding = PaddingValues(14.dp),
  ) {
    Icon(
      imageVector = icon,
      contentDescription = title,
      tint = accent,
      modifier = Modifier.size(22.dp),
    )
    Spacer(Modifier.height(8.dp))
    Text(
      text = title,
      style = MaterialTheme.typography.titleSmall,
      color = MaterialTheme.colorScheme.onSurface,
    )
    Text(
      text = subtitle,
      style = MaterialTheme.typography.bodySmall,
      color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
  }
}
