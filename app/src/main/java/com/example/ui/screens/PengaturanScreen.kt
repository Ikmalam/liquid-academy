package com.example.ui.screens

import androidx.activity.compose.BackHandler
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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.School
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.data.model.LearningMode
import com.example.data.preferences.DisplayPreferences
import com.example.ui.components.FrostedPaperCard
import com.example.ui.theme.CobaltBright
import com.example.ui.theme.MasterEmerald

@Composable
fun PengaturanScreen(
  displayPrefs: DisplayPreferences,
  onSelectLearningMode: (LearningMode) -> Unit,
  onToggleDarkMode: (Boolean) -> Unit,
  onToggleSolidFocus: (Boolean) -> Unit,
  onBack: () -> Unit,
) {
  BackHandler { onBack() }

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
              onClick = onBack,
              modifier = Modifier.size(48.dp).testTag("settings_back_button"),
            ) {
              Icon(
                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                contentDescription = "Kembali",
                tint = MaterialTheme.colorScheme.onBackground,
              )
            }
            Column {
              Text(
                text = "KONFIGURASI KOGNISIA",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.primary,
              )
              Text(
                text = "Pengaturan",
                style = MaterialTheme.typography.headlineSmall,
                color = MaterialTheme.colorScheme.onBackground,
              )
            }
          }

          FrostedPaperCard(cornerRadius = 24.dp) {
            Text(
              text = "PILIH CARA BELAJAR MATERI (4 MODE)",
              style = MaterialTheme.typography.labelMedium,
              color = MaterialTheme.colorScheme.primary,
            )
            Spacer(Modifier.height(4.dp))
            Text(
              text = "Pengaturan ini mengubah tampilan & alur belajar pada tab Materi.",
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(Modifier.height(12.dp))

            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
              LearningMode.entries.forEach { mode ->
                val selected = displayPrefs.learningMode == mode
                Surface(
                  modifier =
                    Modifier
                      .fillMaxWidth()
                      .clip(RoundedCornerShape(18.dp))
                      .clickable { onSelectLearningMode(mode) }
                      .testTag("settings_mode_${mode.name}"),
                  shape = RoundedCornerShape(18.dp),
                  color =
                    if (selected) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.78f)
                    else MaterialTheme.colorScheme.surface.copy(alpha = 0.55f),
                  border =
                    BorderStroke(
                      width = if (selected) 1.5.dp else 1.dp,
                      color = if (selected) CobaltBright else MaterialTheme.colorScheme.outlineVariant,
                    ),
                ) {
                  Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.Top,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                  ) {
                    Icon(
                      imageVector = modeIcon(mode),
                      contentDescription = mode.title,
                      tint = if (selected) CobaltBright else MaterialTheme.colorScheme.onSurfaceVariant,
                      modifier = Modifier.size(22.dp).padding(top = 2.dp),
                    )
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                      Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                      ) {
                        Text(
                          text = mode.title,
                          style = MaterialTheme.typography.titleSmall,
                          color =
                            if (selected) MaterialTheme.colorScheme.primary
                            else MaterialTheme.colorScheme.onSurface,
                        )
                        Surface(
                          shape = CircleShape,
                          color =
                            if (selected) CobaltBright.copy(alpha = 0.16f)
                            else MaterialTheme.colorScheme.surfaceVariant,
                        ) {
                          Text(
                            text = mode.badge,
                            style = MaterialTheme.typography.labelMedium,
                            color =
                              if (selected) CobaltBright
                              else MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                          )
                        }
                      }
                      Text(
                        text = mode.description,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                      )
                    }
                    if (selected) {
                      Icon(
                        imageVector = Icons.Filled.CheckCircle,
                        contentDescription = "Aktif",
                        tint = MasterEmerald,
                        modifier = Modifier.size(20.dp),
                      )
                    }
                  }
                }
              }
            }
          }

          FrostedPaperCard(cornerRadius = 24.dp) {
            Text(
              text = "TAMPILAN LIQUID GLASS",
              style = MaterialTheme.typography.labelMedium,
              color = MaterialTheme.colorScheme.primary,
            )
            Spacer(Modifier.height(10.dp))

            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
                Text(
                  text = "Mode Gelap",
                  style = MaterialTheme.typography.titleSmall,
                  color = MaterialTheme.colorScheme.onSurface,
                )
                Text(
                  text = "Tampilan gelap nyaman untuk belajar malam hari",
                  style = MaterialTheme.typography.bodySmall,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
              }
              Switch(
                checked = displayPrefs.darkMode,
                onCheckedChange = onToggleDarkMode,
                modifier = Modifier.testTag("settings_dark_mode_switch"),
              )
            }

            Spacer(Modifier.height(12.dp))

            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
                Text(
                  text = "Mode Fokus Solid",
                  style = MaterialTheme.typography.titleSmall,
                  color = MaterialTheme.colorScheme.onSurface,
                )
                Text(
                  text = "Kurangi efek transparansi kaca agar fokus membaca maksimal",
                  style = MaterialTheme.typography.bodySmall,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
              }
              Switch(
                checked = displayPrefs.solidFocusMode,
                onCheckedChange = onToggleSolidFocus,
                modifier = Modifier.testTag("settings_solid_focus_switch"),
              )
            }
          }
        }
      }
    }
  }
}

private fun modeIcon(mode: LearningMode): ImageVector =
  when (mode) {
    LearningMode.ADAPTIF -> Icons.Filled.AutoAwesome
    LearningMode.EMPAT_RUANG -> Icons.Filled.GridView
    LearningMode.STANDAR -> Icons.Filled.School
    LearningMode.COMPLEX -> Icons.Filled.Lock
  }
