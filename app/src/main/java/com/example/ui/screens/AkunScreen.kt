package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.material.icons.automirrored.outlined.Logout
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.ButtonDefaults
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.model.LearningMode
import com.example.data.model.UiState
import com.example.ui.KognisiaViewModel
import com.example.ui.components.FrostedPaperCard
import com.example.ui.components.LiquidPillButton
import com.example.ui.theme.CobaltBright
import com.example.ui.theme.JetBrainsMono
import com.example.ui.theme.MasterEmerald
import com.example.ui.theme.TrapRed

@Composable
fun AkunScreen(
  displayName: String,
  email: String,
  learningMode: LearningMode,
  darkMode: Boolean,
  viewModel: KognisiaViewModel,
  contentPadding: PaddingValues,
  onOpenSettings: () -> Unit,
  onOpenAi: () -> Unit,
  onToggleDarkMode: () -> Unit,
  onSignOut: () -> Unit,
) {
  val progressState by viewModel.chapterProgressState.collectAsStateWithLifecycle()
  val historyState by viewModel.tryoutHistoryState.collectAsStateWithLifecycle()
  val statsState by viewModel.subtestStatsState.collectAsStateWithLifecycle()

  val chaptersDone =
    when (val p = progressState) {
      is UiState.Success -> p.data.count { it.completed }
      else -> 0
    }
  val tryoutCount =
    when (val h = historyState) {
      is UiState.Success -> h.data.size
      else -> 0
    }
  val avgPct =
    when (val s = statsState) {
      is UiState.Success ->
        if (s.data.isNotEmpty()) s.data.sumOf { it.masteryPct } / s.data.size else 40.0
      else -> 40.0
    }

  val initials = displayName.trim().take(2).uppercase().ifBlank { "KU" }

  LazyColumn(
    modifier = Modifier.fillMaxSize(),
    contentPadding =
      PaddingValues(
        start = 16.dp,
        end = 16.dp,
        top = contentPadding.calculateTopPadding() + 4.dp,
        bottom = contentPadding.calculateBottomPadding() + 24.dp,
      ),
    verticalArrangement = Arrangement.spacedBy(14.dp),
  ) {
    item {
      Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
        Column(
          modifier = Modifier.widthIn(max = 720.dp).fillMaxWidth(),
          verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
          FrostedPaperCard(cornerRadius = 26.dp) {
            Row(
              modifier = Modifier.fillMaxWidth(),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(14.dp),
            ) {
              Box(
                modifier =
                  Modifier
                    .size(58.dp)
                    .clip(CircleShape)
                    .background(CobaltBright.copy(alpha = 0.18f)),
                contentAlignment = Alignment.Center,
              ) {
                Text(
                  text = initials,
                  style = MaterialTheme.typography.titleLarge,
                  color = CobaltBright,
                )
              }
              Column(modifier = Modifier.weight(1f)) {
                Text(
                  text = displayName.ifBlank { "Pejuang UTBK" },
                  style = MaterialTheme.typography.titleLarge,
                  color = MaterialTheme.colorScheme.onSurface,
                )
                Text(
                  text = email.ifBlank { "Akun Google Terverifikasi" },
                  style = MaterialTheme.typography.bodySmall,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
              }
            }

            Spacer(Modifier.height(16.dp))
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
              Surface(
                modifier = Modifier.weight(1f),
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f),
              ) {
                Column(modifier = Modifier.padding(12.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                  Text(
                    text = "%.1f%%".format(avgPct),
                    style = MaterialTheme.typography.titleMedium.copy(fontFamily = JetBrainsMono),
                    color = MaterialTheme.colorScheme.primary,
                  )
                  Text("Penguasaan", style = MaterialTheme.typography.labelMedium)
                }
              }
              Surface(
                modifier = Modifier.weight(1f),
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f),
              ) {
                Column(modifier = Modifier.padding(12.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                  Text(
                    text = chaptersDone.toString(),
                    style = MaterialTheme.typography.titleMedium.copy(fontFamily = JetBrainsMono),
                    color = MasterEmerald,
                  )
                  Text("Bab Lulus", style = MaterialTheme.typography.labelMedium)
                }
              }
              Surface(
                modifier = Modifier.weight(1f),
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f),
              ) {
                Column(modifier = Modifier.padding(12.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                  Text(
                    text = tryoutCount.toString(),
                    style = MaterialTheme.typography.titleMedium.copy(fontFamily = JetBrainsMono),
                    color = MaterialTheme.colorScheme.primary,
                  )
                  Text("Try Out", style = MaterialTheme.typography.labelMedium)
                }
              }
            }
          }

          FrostedPaperCard(cornerRadius = 24.dp) {
            Text(
              text = "MODE BELAJAR SAAT INI",
              style = MaterialTheme.typography.labelMedium,
              color = MaterialTheme.colorScheme.primary,
            )
            Spacer(Modifier.height(4.dp))
            Text(
              text = "${learningMode.title} (${learningMode.badge})",
              style = MaterialTheme.typography.titleMedium,
              color = MaterialTheme.colorScheme.onSurface,
            )
            Text(
              text = learningMode.description,
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(Modifier.height(14.dp))
            LiquidPillButton(
              text = "Buka Pengaturan Mode Belajar",
              onClick = onOpenSettings,
              icon = Icons.Filled.Settings,
              modifier = Modifier.fillMaxWidth().testTag("akun_open_settings"),
            )
          }

          FrostedPaperCard(cornerRadius = 24.dp) {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
              OutlinedButton(
                onClick = onOpenAi,
                modifier = Modifier.fillMaxWidth().height(48.dp).testTag("akun_open_ai"),
                shape = CircleShape,
              ) {
                Icon(Icons.Filled.AutoAwesome, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(8.dp))
                Text("Buka AI Tutor Kognisia")
              }

              OutlinedButton(
                onClick = onToggleDarkMode,
                modifier = Modifier.fillMaxWidth().height(48.dp).testTag("akun_toggle_theme"),
                shape = CircleShape,
              ) {
                Icon(
                  imageVector = if (darkMode) Icons.Filled.LightMode else Icons.Filled.DarkMode,
                  contentDescription = null,
                  modifier = Modifier.size(18.dp),
                )
                Spacer(Modifier.width(8.dp))
                Text(if (darkMode) "Ganti ke Mode Terang" else "Ganti ke Mode Gelap")
              }

              OutlinedButton(
                onClick = onSignOut,
                modifier = Modifier.fillMaxWidth().height(48.dp).testTag("akun_sign_out"),
                shape = CircleShape,
                border = BorderStroke(1.dp, TrapRed.copy(alpha = 0.5f)),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = TrapRed),
              ) {
                Icon(Icons.AutoMirrored.Outlined.Logout, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(8.dp))
                Text("Keluar dari Akun Google")
              }
            }
          }
        }
      }
    }
  }
}
