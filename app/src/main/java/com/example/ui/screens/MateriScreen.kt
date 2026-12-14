package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Translate
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.curriculum.UtbkChapterCatalog
import com.example.data.model.AdaptiveMode
import com.example.data.model.Chapter
import com.example.data.model.ChapterProgressDoc
import com.example.data.model.GateQuestion
import com.example.data.model.KubuId
import com.example.data.model.LearningMode
import com.example.data.model.SubtestCode
import com.example.data.model.SubtestStatDoc
import com.example.data.model.UiState
import com.example.ui.KognisiaViewModel
import com.example.ui.MateriUiState
import com.example.ui.components.FrostedPaperCard
import com.example.ui.components.LiquidPillButton
import com.example.ui.theme.CobaltBright
import com.example.ui.theme.FlagAmber
import com.example.ui.theme.FlagAmberBg
import com.example.ui.theme.JetBrainsMono
import com.example.ui.theme.KubuIndoColor
import com.example.ui.theme.KubuInggrisColor
import com.example.ui.theme.KubuLogikaColor
import com.example.ui.theme.KubuMatematisColor
import com.example.ui.theme.MasterEmerald
import com.example.ui.theme.MasterEmeraldBg
import com.example.ui.theme.TrapRed
import com.example.ui.theme.TrapRedBg

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun MateriScreen(
  viewModel: KognisiaViewModel,
  learningMode: LearningMode,
  contentPadding: PaddingValues,
  onOpenSettings: () -> Unit,
) {
  val materiState by viewModel.materiState.collectAsStateWithLifecycle()
  val progressState by viewModel.chapterProgressState.collectAsStateWithLifecycle()
  val statsState by viewModel.subtestStatsState.collectAsStateWithLifecycle()

  val progressMap: Map<String, ChapterProgressDoc> =
    when (val s = progressState) {
      is UiState.Success -> s.data.associateBy { it.chapterId }
      else -> emptyMap()
    }

  val subtestStats: List<SubtestStatDoc> =
    when (val st = statsState) {
      is UiState.Success -> st.data
      else -> SubtestCode.entries.map { SubtestStatDoc(subtestCode = it.name, masteryPct = 40.0) }
    }
  val masteryBySubtest: Map<SubtestCode, Double> =
    subtestStats.mapNotNull { doc ->
      SubtestCode.entries.firstOrNull { it.name == doc.subtestCode }?.let { it to doc.masteryPct }
    }.toMap()

  val activeChapter = materiState.activeChapter
  if (activeChapter != null) {
    BackHandler { viewModel.closeChapter() }
    ChapterDetailView(
      chapter = activeChapter,
      learningMode = learningMode,
      state = materiState,
      progressDoc = progressMap[activeChapter.id],
      contentPadding = contentPadding,
      onBack = { viewModel.closeChapter() },
      onSelectMode = { viewModel.selectAdaptiveMode(it) },
      onAnswerGuided = { viewModel.answerGuidedQuestion(it) },
      onRevealGuidedHint = { viewModel.revealNextGuidedHint() },
      onAnswerComplex = { viewModel.answerComplexQuestion(it) },
      onRevealComplexHint = { viewModel.revealComplexHint() },
      onSelectGateAnswer = { qId, idx -> viewModel.selectGateAnswer(qId, idx) },
      onSubmitGate = { viewModel.submitChapterGate() },
      onResetGate = { viewModel.resetGateQuiz() },
      onOpenNextChapter = { next -> viewModel.openChapter(next) },
    )
    return
  }

  val totalCompletedAll =
    UtbkChapterCatalog.chapters.count { ch -> progressMap[ch.id]?.completed == true }

  val sortedWeakSubtests =
    SubtestCode.entries.sortedBy { masteryBySubtest[it] ?: 40.0 }
  val weakestSubtest = sortedWeakSubtests.first()
  val adaptiveRecommendedChapter =
    UtbkChapterCatalog.chaptersForSubtest(weakestSubtest)
      .firstOrNull { progressMap[it.id]?.completed != true }
      ?: UtbkChapterCatalog.chapters.firstOrNull { progressMap[it.id]?.completed != true }
      ?: UtbkChapterCatalog.chapters.first()

  val adaptiveOrderedChapters =
    UtbkChapterCatalog.chapters.sortedWith(
      compareBy<Chapter>(
        { progressMap[it.id]?.completed == true },
        { chapter ->
          chapter.kubuId.subtests.minOfOrNull { masteryBySubtest[it] ?: 40.0 } ?: 40.0
        },
        { it.order },
      )
    )

  val ruangChapters = UtbkChapterCatalog.chaptersForKubu(materiState.selectedKubu)
  val standarChapters = UtbkChapterCatalog.chaptersForSubtest(materiState.selectedStandarSubtest)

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
          // Active Mode Banner (Mode switching is in Pengaturan)
          FrostedPaperCard(cornerRadius = 24.dp) {
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Column(modifier = Modifier.weight(1f)) {
                Text(
                  text = "MODE BELAJAR: ${learningMode.title.uppercase()}",
                  style = MaterialTheme.typography.labelMedium,
                  color = MaterialTheme.colorScheme.primary,
                )
                Spacer(Modifier.height(2.dp))
                Text(
                  text = when (learningMode) {
                    LearningMode.ADAPTIF -> "Kurikulum Adaptif Otomatis"
                    LearningMode.EMPAT_RUANG -> "4 Ruang Materi UTBK"
                    LearningMode.STANDAR -> "Mode Standar • 7 Subtes UTBK"
                    LearningMode.COMPLEX -> "Mode Complex • Paham & Kuasai"
                  },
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
              Spacer(Modifier.width(12.dp))
              Surface(
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.primaryContainer,
              ) {
                Column(
                  modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                  horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                  Text(
                    text = "$totalCompletedAll/${UtbkChapterCatalog.chapters.size}",
                    style = MaterialTheme.typography.titleMedium.copy(fontFamily = JetBrainsMono),
                    color = MaterialTheme.colorScheme.primary,
                  )
                  Text(
                    text = "Bab Lulus",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                  )
                }
              }
            }
            Spacer(Modifier.height(10.dp))
            OutlinedButton(
              onClick = onOpenSettings,
              modifier = Modifier.height(44.dp).testTag("materi_change_mode_button"),
              shape = CircleShape,
            ) {
              Icon(Icons.Filled.Settings, contentDescription = null, modifier = Modifier.size(16.dp))
              Spacer(Modifier.width(6.dp))
              Text("Ganti Mode di Pengaturan")
            }
          }

          when (learningMode) {
            LearningMode.ADAPTIF -> {
              // Adaptive Highlight Card
              val weakPct = masteryBySubtest[weakestSubtest] ?: 40.0
              FrostedPaperCard(cornerRadius = 24.dp) {
                Row(
                  verticalAlignment = Alignment.CenterVertically,
                  horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                  Icon(
                    imageVector = Icons.Filled.AutoAwesome,
                    contentDescription = null,
                    tint = CobaltBright,
                    modifier = Modifier.size(20.dp),
                  )
                  Text(
                    text = "REKOMENDASI ADAPTIF UNTUKMU",
                    style = MaterialTheme.typography.labelMedium,
                    color = CobaltBright,
                  )
                }
                Spacer(Modifier.height(6.dp))
                Text(
                  text = adaptiveRecommendedChapter.title,
                  style = MaterialTheme.typography.titleMedium,
                  color = MaterialTheme.colorScheme.onSurface,
                )
                Spacer(Modifier.height(4.dp))
                Text(
                  text =
                    "Fokus pada ${weakestSubtest.fullName} (${weakestSubtest.label}: %.1f%%) untuk mendongkrak skor terlemahmu terlebih dahulu."
                      .format(weakPct),
                  style = MaterialTheme.typography.bodySmall,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Spacer(Modifier.height(12.dp))
                LiquidPillButton(
                  text = "Pelajari Rekomendasi",
                  onClick = { viewModel.openChapter(adaptiveRecommendedChapter) },
                  modifier = Modifier.fillMaxWidth().testTag("adaptive_start_recommended"),
                )
              }

              Text(
                text = "Urutan Materi Prioritas Adaptif",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onBackground,
              )
            }

            LearningMode.EMPAT_RUANG -> {
              RuangSelectorGrid(
                selectedKubu = materiState.selectedKubu,
                progressMap = progressMap,
                onSelectKubu = { viewModel.selectKubu(it) },
              )
              Text(
                text = "Daftar Bab — Ruang ${materiState.selectedKubu.title}",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onBackground,
                modifier = Modifier.padding(top = 4.dp),
              )
            }

            LearningMode.STANDAR -> {
              FrostedPaperCard(cornerRadius = 22.dp) {
                Text(
                  text = "PILIH SUBTES UTBK (7 SUBTES)",
                  style = MaterialTheme.typography.labelMedium,
                  color = MaterialTheme.colorScheme.primary,
                )
                Spacer(Modifier.height(10.dp))
                FlowRow(
                  horizontalArrangement = Arrangement.spacedBy(8.dp),
                  verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                  SubtestCode.entries.forEach { code ->
                    val selected = materiState.selectedStandarSubtest == code
                    val pct = (masteryBySubtest[code] ?: 40.0).toInt()
                    Surface(
                      modifier =
                        Modifier
                          .height(44.dp)
                          .clip(CircleShape)
                          .clickable { viewModel.selectStandarSubtest(code) }
                          .testTag("standar_subtest_${code.name}"),
                      shape = CircleShape,
                      color =
                        if (selected) CobaltBright
                        else MaterialTheme.colorScheme.surface.copy(alpha = 0.78f),
                      border =
                        BorderStroke(
                          1.dp,
                          if (selected) CobaltBright else MaterialTheme.colorScheme.outlineVariant,
                        ),
                    ) {
                      Row(
                        modifier = Modifier.padding(horizontal = 14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                      ) {
                        Text(
                          text = code.label,
                          style = MaterialTheme.typography.labelLarge,
                          color = if (selected) Color.White else MaterialTheme.colorScheme.onSurface,
                        )
                        Text(
                          text = "$pct%",
                          style = MaterialTheme.typography.labelMedium.copy(fontFamily = JetBrainsMono),
                          color = if (selected) Color.White.copy(alpha = 0.9f) else MaterialTheme.colorScheme.primary,
                        )
                      }
                    }
                  }
                }
                Spacer(Modifier.height(10.dp))
                Text(
                  text = "${materiState.selectedStandarSubtest.label} — ${materiState.selectedStandarSubtest.fullName}",
                  style = MaterialTheme.typography.titleSmall,
                  color = MaterialTheme.colorScheme.onSurface,
                )
                Text(
                  text = "${materiState.selectedStandarSubtest.normalQuestions} soal • ${materiState.selectedStandarSubtest.normalMinutes} menit pada UTBK resmi",
                  style = MaterialTheme.typography.bodySmall,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
              }

              Text(
                text = "Bab Materi ${materiState.selectedStandarSubtest.fullName}",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onBackground,
              )
            }

            LearningMode.COMPLEX -> {
              RuangSelectorGrid(
                selectedKubu = materiState.selectedKubu,
                progressMap = progressMap,
                onSelectKubu = { viewModel.selectKubu(it) },
              )
              Surface(
                shape = RoundedCornerShape(18.dp),
                color = FlagAmberBg,
                border = BorderStroke(1.dp, FlagAmber.copy(alpha = 0.35f)),
                modifier = Modifier.fillMaxWidth(),
              ) {
                Text(
                  text =
                    "Aturan Mode Complex: Pahami konsep → selesaikan Aplikasi Terbimbing dengan benar → taklukkan Aplikasi HOTS dengan benar → lulus Tes Naik Bab baru bisa lanjut ke bab berikutnya.",
                  style = MaterialTheme.typography.bodySmall,
                  color = MaterialTheme.colorScheme.onSurface,
                  modifier = Modifier.padding(12.dp),
                )
              }
              Text(
                text = "Jalur Penguasaan — ${materiState.selectedKubu.title}",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onBackground,
              )
            }
          }
        }
      }
    }

    val displayedChapters: List<Chapter> =
      when (learningMode) {
        LearningMode.ADAPTIF -> adaptiveOrderedChapters
        LearningMode.EMPAT_RUANG -> ruangChapters
        LearningMode.STANDAR -> standarChapters
        LearningMode.COMPLEX -> ruangChapters
      }

    items(displayedChapters, key = { "${learningMode.name}_${it.id}" }) { chapter ->
      val doc = progressMap[chapter.id]
      val isCompleted = doc?.completed == true

      val isUnlocked =
        when (learningMode) {
          LearningMode.ADAPTIF, LearningMode.EMPAT_RUANG, LearningMode.STANDAR -> true
          LearningMode.COMPLEX -> {
            val prevChapter = ruangChapters.firstOrNull { it.order == chapter.order - 1 }
            val prevCompleted = prevChapter != null && progressMap[prevChapter.id]?.completed == true
            chapter.order == 1 || (doc?.unlocked == true) || prevCompleted
          }
        }

      val statusBadge: String =
        when {
          doc != null && doc.completed ->
            "Lulus (${doc.bestGateCorrect.toInt()}/${doc.bestGateTotal.toInt()})"
          !isUnlocked -> "Terkunci"
          learningMode == LearningMode.ADAPTIF && chapter.id == adaptiveRecommendedChapter.id -> "Prioritas"
          learningMode == LearningMode.COMPLEX -> "Kuasai Bab"
          else -> "Belajar"
        }

      Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
        ChapterListCard(
          chapter = chapter,
          unlocked = isUnlocked,
          completed = isCompleted,
          statusBadge = statusBadge,
          accent = kubuAccentColor(chapter.kubuId),
          subtitleOverride =
            if (!isUnlocked) "Selesaikan & lulus Bab ${chapter.order - 1} terlebih dahulu"
            else "${chapter.kubuId.title} • ${chapter.subtitle}",
          onClick = { if (isUnlocked) viewModel.openChapter(chapter) },
          modifier = Modifier.widthIn(max = 720.dp).fillMaxWidth(),
        )
      }
    }
  }
}

@Composable
private fun RuangSelectorGrid(
  selectedKubu: KubuId,
  progressMap: Map<String, ChapterProgressDoc>,
  onSelectKubu: (KubuId) -> Unit,
) {
  Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
    val rows = KubuId.entries.chunked(2)
    rows.forEach { rowKubus ->
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        rowKubus.forEach { kubu ->
          val chList = UtbkChapterCatalog.chaptersForKubu(kubu)
          val doneCount = chList.count { progressMap[it.id]?.completed == true }
          val isSelected = selectedKubu == kubu
          val accent = kubuAccentColor(kubu)
          KubuSelectorCard(
            kubu = kubu,
            accent = accent,
            completedCount = doneCount,
            totalCount = chList.size,
            selected = isSelected,
            onClick = { onSelectKubu(kubu) },
            modifier = Modifier.weight(1f),
          )
        }
      }
    }
  }
}

@Composable
private fun KubuSelectorCard(
  kubu: KubuId,
  accent: Color,
  completedCount: Int,
  totalCount: Int,
  selected: Boolean,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  Surface(
    modifier =
      modifier
        .clip(RoundedCornerShape(20.dp))
        .clickable(onClick = onClick)
        .testTag("kubu_card_${kubu.name}"),
    shape = RoundedCornerShape(20.dp),
    color =
      if (selected) accent.copy(alpha = 0.14f)
      else MaterialTheme.colorScheme.surface.copy(alpha = 0.85f),
    border =
      BorderStroke(
        width = if (selected) 1.5.dp else 1.dp,
        color = if (selected) accent else MaterialTheme.colorScheme.outlineVariant,
      ),
  ) {
    Column(
      modifier = Modifier.padding(14.dp),
      verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Box(
          modifier = Modifier.size(34.dp).clip(CircleShape).background(accent.copy(alpha = 0.18f)),
          contentAlignment = Alignment.Center,
        ) {
          Icon(
            imageVector = kubuIcon(kubu),
            contentDescription = kubu.title,
            tint = accent,
            modifier = Modifier.size(18.dp),
          )
        }
        Text(
          text = "$completedCount/$totalCount",
          style = MaterialTheme.typography.labelSmall,
          color = accent,
        )
      }
      Text(
        text = kubu.title,
        style = MaterialTheme.typography.titleSmall,
        color = MaterialTheme.colorScheme.onSurface,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
      )
      Text(
        text = kubu.subtitle,
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        maxLines = 2,
        overflow = TextOverflow.Ellipsis,
      )
    }
  }
}

@Composable
private fun ChapterListCard(
  chapter: Chapter,
  unlocked: Boolean,
  completed: Boolean,
  statusBadge: String,
  accent: Color,
  subtitleOverride: String,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  FrostedPaperCard(
    modifier = modifier.testTag("chapter_card_${chapter.id}"),
    cornerRadius = 22.dp,
    onClick = if (unlocked) onClick else null,
  ) {
    Row(
      modifier = Modifier.fillMaxWidth(),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      Box(
        modifier =
          Modifier
            .size(44.dp)
            .clip(CircleShape)
            .background(
              when {
                completed -> MasterEmeraldBg
                unlocked -> accent.copy(alpha = 0.15f)
                else -> MaterialTheme.colorScheme.surfaceVariant
              }
            ),
        contentAlignment = Alignment.Center,
      ) {
        Icon(
          imageVector =
            when {
              completed -> Icons.Filled.CheckCircle
              unlocked -> Icons.AutoMirrored.Filled.MenuBook
              else -> Icons.Filled.Lock
            },
          contentDescription = if (unlocked) "Bab terbuka" else "Bab terkunci",
          tint =
            when {
              completed -> MasterEmerald
              unlocked -> accent
              else -> MaterialTheme.colorScheme.onSurfaceVariant
            },
          modifier = Modifier.size(22.dp),
        )
      }

      Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
        Text(
          text = chapter.title,
          style = MaterialTheme.typography.titleSmall,
          color =
            if (unlocked) MaterialTheme.colorScheme.onSurface
            else MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Text(
          text = subtitleOverride,
          style = MaterialTheme.typography.bodySmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
      }

      Surface(
        shape = CircleShape,
        color =
          when {
            completed -> MasterEmeraldBg
            unlocked -> MaterialTheme.colorScheme.primaryContainer
            else -> MaterialTheme.colorScheme.surfaceVariant
          },
      ) {
        Text(
          text = statusBadge,
          style = MaterialTheme.typography.labelMedium,
          color =
            when {
              completed -> MasterEmerald
              unlocked -> MaterialTheme.colorScheme.primary
              else -> MaterialTheme.colorScheme.onSurfaceVariant
            },
          modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
        )
      }
    }
  }
}

@Composable
private fun ChapterDetailView(
  chapter: Chapter,
  learningMode: LearningMode,
  state: MateriUiState,
  progressDoc: ChapterProgressDoc?,
  contentPadding: PaddingValues,
  onBack: () -> Unit,
  onSelectMode: (AdaptiveMode) -> Unit,
  onAnswerGuided: (Int) -> Unit,
  onRevealGuidedHint: () -> Unit,
  onAnswerComplex: (Int) -> Unit,
  onRevealComplexHint: () -> Unit,
  onSelectGateAnswer: (String, Int) -> Unit,
  onSubmitGate: () -> Unit,
  onResetGate: () -> Unit,
  onOpenNextChapter: (Chapter) -> Unit,
) {
  val accent = kubuAccentColor(chapter.kubuId)
  val nextChapter = UtbkChapterCatalog.nextChapterInKubu(chapter)
  val strictComplex = learningMode == LearningMode.COMPLEX
  val guidedMastered = state.guidedAnswerIdx == chapter.guidedQuestion.correctIndex
  val complexMastered = state.complexAnswerIdx == chapter.complexQuestion.correctIndex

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
          ) {
            IconButton(
              onClick = onBack,
              modifier = Modifier.size(48.dp).testTag("chapter_back_button"),
            ) {
              Icon(
                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                contentDescription = "Kembali ke daftar bab",
                tint = MaterialTheme.colorScheme.onBackground,
              )
            }
            Column(modifier = Modifier.weight(1f)) {
              Text(
                text = "RUANG ${chapter.kubuId.title.uppercase()} • ${learningMode.badge.uppercase()}",
                style = MaterialTheme.typography.labelMedium,
                color = accent,
              )
              Text(
                text = chapter.title,
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onBackground,
              )
            }
          }

          // 4-Step Horizontal Stepper
          Row(
            modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            AdaptiveMode.entries.forEach { mode ->
              val selected = state.activeMode == mode
              val stepUnlocked =
                !strictComplex ||
                  when (mode) {
                    AdaptiveMode.FUNDAMENTAL -> true
                    AdaptiveMode.TERBIMBING -> true
                    AdaptiveMode.COMPLEX -> guidedMastered
                    AdaptiveMode.GATE -> guidedMastered && complexMastered
                  }
              Surface(
                modifier =
                  Modifier
                    .height(48.dp)
                    .clip(CircleShape)
                    .clickable(enabled = stepUnlocked) { onSelectMode(mode) }
                    .testTag("adaptive_mode_${mode.name}"),
                shape = CircleShape,
                color =
                  when {
                    selected -> CobaltBright
                    !stepUnlocked -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f)
                    else -> MaterialTheme.colorScheme.surface.copy(alpha = 0.85f)
                  },
                border =
                  BorderStroke(
                    1.dp,
                    if (selected) CobaltBright else MaterialTheme.colorScheme.outlineVariant,
                  ),
              ) {
                Row(
                  modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp),
                  verticalAlignment = Alignment.CenterVertically,
                  horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                  if (!stepUnlocked) {
                    Icon(
                      imageVector = Icons.Filled.Lock,
                      contentDescription = "Terkunci",
                      tint = MaterialTheme.colorScheme.onSurfaceVariant,
                      modifier = Modifier.size(14.dp),
                    )
                  }
                  Text(
                    text = mode.title,
                    style = MaterialTheme.typography.labelLarge,
                    color =
                      when {
                        selected -> Color.White
                        !stepUnlocked -> MaterialTheme.colorScheme.onSurfaceVariant
                        else -> MaterialTheme.colorScheme.onSurface
                      },
                  )
                }
              }
            }
          }

          when (state.activeMode) {
            AdaptiveMode.FUNDAMENTAL -> {
              FrostedPaperCard(cornerRadius = 24.dp) {
                Text(
                  text = "TAHAP 1 — KONSEP FUNDAMENTAL",
                  style = MaterialTheme.typography.labelMedium,
                  color = accent,
                )
                Spacer(Modifier.height(8.dp))
                Text(
                  text = chapter.fundamentalSummary,
                  style = MaterialTheme.typography.bodyLarge,
                  color = MaterialTheme.colorScheme.onSurface,
                )
                if (chapter.fundamentalFormula != null) {
                  Spacer(Modifier.height(14.dp))
                  Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.7f),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.25f)),
                  ) {
                    Text(
                      text = chapter.fundamentalFormula,
                      style = MaterialTheme.typography.titleSmall.copy(fontFamily = JetBrainsMono),
                      color = MaterialTheme.colorScheme.primary,
                      modifier = Modifier.padding(14.dp),
                    )
                  }
                }
                Spacer(Modifier.height(18.dp))
                LiquidPillButton(
                  text = "Lanjut ke Aplikasi Terbimbing",
                  onClick = { onSelectMode(AdaptiveMode.TERBIMBING) },
                  modifier = Modifier.fillMaxWidth().testTag("to_guided_mode_button"),
                )
              }
            }

            AdaptiveMode.TERBIMBING -> {
              AdaptiveSingleQuestionCard(
                headerLabel = "TAHAP 2 — APLIKASI TERBIMBING + HINT",
                scenarioText = null,
                question = chapter.guidedQuestion,
                selectedIdx = state.guidedAnswerIdx,
                hintsShown = state.guidedHintsCount,
                accent = accent,
                tagPrefix = "guided",
                requireCorrectToAdvance = strictComplex,
                onSelectOption = onAnswerGuided,
                onRevealHint = onRevealGuidedHint,
                nextButtonLabel = "Lanjut ke Aplikasi HOTS",
                onNextMode = { onSelectMode(AdaptiveMode.COMPLEX) },
              )
            }

            AdaptiveMode.COMPLEX -> {
              AdaptiveSingleQuestionCard(
                headerLabel = "TAHAP 3 — APLIKASI HOTS",
                scenarioText = chapter.complexScenario,
                question = chapter.complexQuestion,
                selectedIdx = state.complexAnswerIdx,
                hintsShown = state.complexHintsCount,
                accent = accent,
                tagPrefix = "complex",
                requireCorrectToAdvance = strictComplex,
                onSelectOption = onAnswerComplex,
                onRevealHint = onRevealComplexHint,
                nextButtonLabel = "Mulai Tes Naik Bab",
                onNextMode = { onSelectMode(AdaptiveMode.GATE) },
              )
            }

            AdaptiveMode.GATE -> {
              GateQuizSection(
                chapter = chapter,
                state = state,
                alreadyCompleted = progressDoc?.completed == true,
                nextChapter = nextChapter,
                onSelectGateAnswer = onSelectGateAnswer,
                onSubmitGate = onSubmitGate,
                onResetGate = onResetGate,
                onOpenNextChapter = onOpenNextChapter,
                onBackToList = onBack,
              )
            }
          }
        }
      }
    }
  }
}

@Composable
private fun AdaptiveSingleQuestionCard(
  headerLabel: String,
  scenarioText: String?,
  question: GateQuestion,
  selectedIdx: Int?,
  hintsShown: Int,
  accent: Color,
  tagPrefix: String,
  requireCorrectToAdvance: Boolean,
  onSelectOption: (Int) -> Unit,
  onRevealHint: () -> Unit,
  nextButtonLabel: String,
  onNextMode: () -> Unit,
) {
  val answered = selectedIdx != null
  val isCorrect = selectedIdx == question.correctIndex
  val canAdvance = !requireCorrectToAdvance || isCorrect

  FrostedPaperCard(cornerRadius = 24.dp) {
    Text(
      text = headerLabel,
      style = MaterialTheme.typography.labelMedium,
      color = accent,
    )
    if (scenarioText != null) {
      Spacer(Modifier.height(10.dp))
      Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
      ) {
        Text(
          text = scenarioText,
          style = MaterialTheme.typography.bodyMedium,
          color = MaterialTheme.colorScheme.onSurface,
          modifier = Modifier.padding(14.dp),
        )
      }
    }
    Spacer(Modifier.height(12.dp))
    Text(
      text = question.question,
      style = MaterialTheme.typography.titleMedium,
      color = MaterialTheme.colorScheme.onSurface,
    )
    Spacer(Modifier.height(14.dp))

    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
      question.options.forEachIndexed { idx, optText ->
        val selected = selectedIdx == idx
        val correctOpt = idx == question.correctIndex
        val bg =
          when {
            answered && correctOpt -> MasterEmeraldBg
            answered && selected -> TrapRedBg
            else -> MaterialTheme.colorScheme.surface.copy(alpha = 0.7f)
          }
        val border =
          when {
            answered && correctOpt -> MasterEmerald
            answered && selected -> TrapRed
            else -> MaterialTheme.colorScheme.outlineVariant
          }

        Surface(
          modifier =
            Modifier
              .fillMaxWidth()
              .clip(RoundedCornerShape(16.dp))
              .clickable { onSelectOption(idx) }
              .testTag("${tagPrefix}_opt_$idx"),
          shape = RoundedCornerShape(16.dp),
          color = bg,
          border = BorderStroke(1.dp, border),
        ) {
          Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Text(
              text = ('A' + idx).toString(),
              style = MaterialTheme.typography.labelLarge.copy(fontFamily = JetBrainsMono),
              color = if (answered && correctOpt) MasterEmerald else MaterialTheme.colorScheme.primary,
            )
            Spacer(Modifier.width(12.dp))
            Text(
              text = optText,
              style = MaterialTheme.typography.bodyMedium,
              color = MaterialTheme.colorScheme.onSurface,
            )
          }
        }
      }
    }

    if (question.hints.isNotEmpty() && hintsShown < question.hints.size) {
      Spacer(Modifier.height(12.dp))
      OutlinedButton(
        onClick = onRevealHint,
        modifier = Modifier.height(48.dp).testTag("${tagPrefix}_hint_button"),
        shape = CircleShape,
      ) {
        Icon(Icons.Filled.Lightbulb, contentDescription = null, modifier = Modifier.size(18.dp))
        Spacer(Modifier.width(8.dp))
        Text("Buka Hint (${hintsShown}/${question.hints.size})")
      }
    }

    if (hintsShown > 0) {
      Spacer(Modifier.height(12.dp))
      question.hints.take(hintsShown).forEachIndexed { idx, hint ->
        Surface(
          modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp),
          shape = RoundedCornerShape(14.dp),
          color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f),
        ) {
          Text(
            text = "Hint ${idx + 1}: $hint",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onPrimaryContainer,
            modifier = Modifier.padding(12.dp),
          )
        }
      }
    }

    if (answered) {
      Spacer(Modifier.height(10.dp))
      Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = if (isCorrect) MasterEmeraldBg else TrapRedBg,
        border = BorderStroke(1.dp, if (isCorrect) MasterEmerald else TrapRed),
      ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
          Text(
            text = if (isCorrect) "Tepat!" else "Belum Tepat — Pahami Konsep & Coba Pilih Jawaban Benar",
            style = MaterialTheme.typography.titleSmall,
            color = if (isCorrect) MasterEmerald else TrapRed,
          )
          Text(
            text = question.explanation,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurface,
          )
        }
      }
    }

    if (requireCorrectToAdvance && !isCorrect) {
      Spacer(Modifier.height(10.dp))
      Text(
        text = "Mode Complex aktif: pilih jawaban yang benar agar bisa lanjut ke tahap berikutnya.",
        style = MaterialTheme.typography.bodySmall,
        color = FlagAmber,
      )
    }

    Spacer(Modifier.height(16.dp))
    LiquidPillButton(
      text = nextButtonLabel,
      onClick = onNextMode,
      enabled = canAdvance,
      modifier = Modifier.fillMaxWidth().testTag("${tagPrefix}_next_mode_button"),
    )
  }
}

@Composable
private fun GateQuizSection(
  chapter: Chapter,
  state: MateriUiState,
  alreadyCompleted: Boolean,
  nextChapter: Chapter?,
  onSelectGateAnswer: (String, Int) -> Unit,
  onSubmitGate: () -> Unit,
  onResetGate: () -> Unit,
  onOpenNextChapter: (Chapter) -> Unit,
  onBackToList: () -> Unit,
) {
  val allAnswered = chapter.gateQuestions.all { state.gateAnswers.containsKey(it.id) }

  Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
    FrostedPaperCard(cornerRadius = 22.dp) {
      Text(
        text = "TAHAP 4 — TES NAIK BAB (MASTERY GATE)",
        style = MaterialTheme.typography.labelMedium,
        color = MaterialTheme.colorScheme.primary,
      )
      Spacer(Modifier.height(4.dp))
      Text(
        text = "Jawab minimal ${chapter.passThreshold} dari ${chapter.gateQuestions.size} soal dengan benar untuk lulus" +
          if (nextChapter != null) " dan membuka ${nextChapter.title}." else " dan menuntaskan ruang ini.",
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )
      if (alreadyCompleted) {
        Spacer(Modifier.height(8.dp))
        Text(
          text = "Status: Bab ini sudah berstatus LULUS.",
          style = MaterialTheme.typography.labelLarge,
          color = MasterEmerald,
        )
      }
    }

    chapter.gateQuestions.forEachIndexed { qIdx, gq ->
      val chosen = state.gateAnswers[gq.id]
      FrostedPaperCard(cornerRadius = 22.dp) {
        Text(
          text = "Soal ${qIdx + 1} (${gq.subtestCode.label})",
          style = MaterialTheme.typography.labelMedium,
          color = MaterialTheme.colorScheme.primary,
        )
        Spacer(Modifier.height(6.dp))
        Text(
          text = gq.question,
          style = MaterialTheme.typography.titleSmall,
          color = MaterialTheme.colorScheme.onSurface,
        )
        Spacer(Modifier.height(10.dp))
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
          gq.options.forEachIndexed { optIdx, optText ->
            val isSelected = chosen == optIdx
            val isCorrect = optIdx == gq.correctIndex
            val bg =
              when {
                state.gateSubmitted && isCorrect -> MasterEmeraldBg
                state.gateSubmitted && isSelected -> TrapRedBg
                isSelected -> CobaltBright
                else -> MaterialTheme.colorScheme.surface.copy(alpha = 0.7f)
              }
            val border =
              when {
                state.gateSubmitted && isCorrect -> MasterEmerald
                state.gateSubmitted && isSelected -> TrapRed
                isSelected -> CobaltBright
                else -> MaterialTheme.colorScheme.outlineVariant
              }
            val textColor =
              if (!state.gateSubmitted && isSelected) Color.White
              else MaterialTheme.colorScheme.onSurface

            Surface(
              modifier =
                Modifier
                  .fillMaxWidth()
                  .clip(RoundedCornerShape(14.dp))
                  .clickable(enabled = !state.gateSubmitted) {
                    onSelectGateAnswer(gq.id, optIdx)
                  }
                  .testTag("gate_${gq.id}_opt_$optIdx"),
              shape = RoundedCornerShape(14.dp),
              color = bg,
              border = BorderStroke(1.dp, border),
            ) {
              Row(
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
              ) {
                Text(
                  text = ('A' + optIdx).toString(),
                  style = MaterialTheme.typography.labelLarge.copy(fontFamily = JetBrainsMono),
                  color = textColor,
                )
                Spacer(Modifier.width(10.dp))
                Text(
                  text = optText,
                  style = MaterialTheme.typography.bodyMedium,
                  color = textColor,
                )
              }
            }
          }
        }
        if (state.gateSubmitted) {
          Spacer(Modifier.height(10.dp))
          Text(
            text = "Pembahasan: ${gq.explanation}",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
      }
    }

    if (!state.gateSubmitted) {
      LiquidPillButton(
        text = "Kirim Jawaban Tes Bab",
        onClick = onSubmitGate,
        enabled = allAnswered,
        modifier = Modifier.fillMaxWidth().testTag("submit_gate_button"),
      )
    } else {
      FrostedPaperCard(cornerRadius = 22.dp) {
        val passed = state.gatePassed
        Text(
          text =
            if (passed) "Lulus! Skor ${state.gateCorrectCount}/${chapter.gateQuestions.size}"
            else "Belum Lulus (${state.gateCorrectCount}/${chapter.gateQuestions.size})",
          style = MaterialTheme.typography.titleLarge,
          color = if (passed) MasterEmerald else TrapRed,
        )
        Spacer(Modifier.height(6.dp))
        Text(
          text =
            if (passed && nextChapter != null) "${nextChapter.title} telah terbuka."
            else if (passed) "Selamat! Seluruh bab pada ruang ini telah dikuasai."
            else "Minimal ${chapter.passThreshold} jawaban benar diperlukan. Pelajari pembahasannya lalu coba lagi.",
          style = MaterialTheme.typography.bodyMedium,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Spacer(Modifier.height(14.dp))
        if (passed) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
          ) {
            OutlinedButton(
              onClick = onBackToList,
              modifier = Modifier.weight(1f).height(48.dp).testTag("gate_back_list_button"),
              shape = CircleShape,
            ) {
              Text("Daftar Bab")
            }
            if (nextChapter != null) {
              Button(
                onClick = { onOpenNextChapter(nextChapter) },
                modifier = Modifier.weight(1f).height(48.dp).testTag("gate_next_chapter_button"),
                shape = CircleShape,
                colors = ButtonDefaults.buttonColors(containerColor = MasterEmerald),
              ) {
                Text("Buka Bab ${nextChapter.order}")
              }
            }
          }
        } else {
          LiquidPillButton(
            text = "Ulangi Tes Bab",
            onClick = onResetGate,
            icon = Icons.Filled.Refresh,
            modifier = Modifier.fillMaxWidth().testTag("retry_gate_button"),
          )
        }
      }
    }
  }
}

private fun kubuAccentColor(kubu: KubuId): Color =
  when (kubu) {
    KubuId.LOGIKA -> KubuLogikaColor
    KubuId.MATEMATIS -> KubuMatematisColor
    KubuId.INDO -> KubuIndoColor
    KubuId.INGGRIS -> KubuInggrisColor
  }

private fun kubuIcon(kubu: KubuId): ImageVector =
  when (kubu) {
    KubuId.LOGIKA -> Icons.Filled.Psychology
    KubuId.MATEMATIS -> Icons.Filled.Calculate
    KubuId.INDO -> Icons.AutoMirrored.Filled.MenuBook
    KubuId.INGGRIS -> Icons.Filled.Translate
  }
