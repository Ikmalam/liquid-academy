package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.data.model.QuestionFormat
import com.example.data.model.UserAnswer
import com.example.data.model.UtbkQuestion
import com.example.ui.theme.CobaltBright
import com.example.ui.theme.JetBrainsMono
import com.example.ui.theme.MasterEmerald
import com.example.ui.theme.MasterEmeraldBg
import com.example.ui.theme.TrapRed
import com.example.ui.theme.TrapRedBg

@Composable
fun UtbkQuestionInput(
  question: UtbkQuestion,
  userAnswer: UserAnswer?,
  onAnswerChanged: (UserAnswer) -> Unit,
  revealEvaluation: Boolean = false,
  enabled: Boolean = true,
) {
  when (question.format) {
    QuestionFormat.MCQ -> {
      val selectedKey = (userAnswer as? UserAnswer.Mcq)?.selectedKey
      Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        question.mcqOptions.forEach { opt ->
          val isSelected = selectedKey == opt.key
          val isCorrectOpt = opt.key == question.correctMcqKey
          val bgColor: Color
          val borderColor: Color
          val textColor: Color
          val badgeBg: Color
          val badgeText: Color

          if (revealEvaluation) {
            when {
              isCorrectOpt -> {
                bgColor = MasterEmeraldBg
                borderColor = MasterEmerald
                textColor = MaterialTheme.colorScheme.onSurface
                badgeBg = MasterEmerald
                badgeText = Color.White
              }
              isSelected -> {
                bgColor = TrapRedBg
                borderColor = TrapRed
                textColor = MaterialTheme.colorScheme.onSurface
                badgeBg = TrapRed
                badgeText = Color.White
              }
              else -> {
                bgColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.55f)
                borderColor = MaterialTheme.colorScheme.outlineVariant
                textColor = MaterialTheme.colorScheme.onSurfaceVariant
                badgeBg = MaterialTheme.colorScheme.surfaceVariant
                badgeText = MaterialTheme.colorScheme.onSurfaceVariant
              }
            }
          } else if (isSelected) {
            bgColor = CobaltBright
            borderColor = CobaltBright
            textColor = Color.White
            badgeBg = Color.White.copy(alpha = 0.24f)
            badgeText = Color.White
          } else {
            bgColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.65f)
            borderColor = MaterialTheme.colorScheme.outlineVariant
            textColor = MaterialTheme.colorScheme.onSurface
            badgeBg = MaterialTheme.colorScheme.surfaceVariant
            badgeText = MaterialTheme.colorScheme.onSurfaceVariant
          }

          Surface(
            modifier =
              Modifier
                .fillMaxWidth()
                .heightIn(min = 52.dp)
                .clip(RoundedCornerShape(16.dp))
                .clickable(enabled = enabled) {
                  onAnswerChanged(UserAnswer.Mcq(opt.key))
                }
                .testTag("mcq_option_${opt.key}"),
            shape = RoundedCornerShape(16.dp),
            color = bgColor,
            border = BorderStroke(1.dp, borderColor),
          ) {
            Row(
              modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Box(
                modifier = Modifier.size(30.dp).clip(CircleShape).background(badgeBg),
                contentAlignment = Alignment.Center,
              ) {
                Text(
                  text = opt.key,
                  style = MaterialTheme.typography.labelLarge,
                  color = badgeText,
                )
              }
              Spacer(Modifier.width(12.dp))
              Text(
                text = opt.text,
                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
                color = textColor,
              )
            }
          }
        }
      }
    }

    QuestionFormat.COMPLEX_TABLE -> {
      val currentMap = (userAnswer as? UserAnswer.Table)?.choices ?: emptyMap()
      Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surface.copy(alpha = 0.72f),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
      ) {
        Column {
          Row(
            modifier =
              Modifier
                .fillMaxWidth()
                .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f))
                .padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Text(
              text = "Pernyataan",
              style = MaterialTheme.typography.labelMedium,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
              modifier = Modifier.weight(1f),
            )
            Text(
              text = "Benar",
              style = MaterialTheme.typography.labelMedium,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
              textAlign = TextAlign.Center,
              modifier = Modifier.width(52.dp),
            )
            Text(
              text = "Salah",
              style = MaterialTheme.typography.labelMedium,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
              textAlign = TextAlign.Center,
              modifier = Modifier.width(52.dp),
            )
          }

          question.tableRows.forEachIndexed { idx, row ->
            if (idx > 0) HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
            val chosen = currentMap[row.id]
            val correctChoice = question.correctTableMap[row.id]
            Row(
              modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 12.dp),
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Text(
                text = row.statement,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.weight(1f).padding(end = 8.dp),
              )
              listOf("B", "S").forEach { choice ->
                val isSelected = chosen == choice
                val isCorrectCell = revealEvaluation && correctChoice == choice
                val isWrongCell = revealEvaluation && isSelected && correctChoice != choice
                val pillBg =
                  when {
                    isCorrectCell -> MasterEmerald
                    isWrongCell -> TrapRed
                    isSelected -> CobaltBright
                    else -> Color.Transparent
                  }
                val pillText =
                  if (isSelected || isCorrectCell || isWrongCell) Color.White
                  else MaterialTheme.colorScheme.onSurfaceVariant
                val pillBorder =
                  when {
                    isCorrectCell -> MasterEmerald
                    isWrongCell -> TrapRed
                    isSelected -> CobaltBright
                    else -> MaterialTheme.colorScheme.outline
                  }

                Box(
                  modifier = Modifier.width(52.dp),
                  contentAlignment = Alignment.Center,
                ) {
                  Surface(
                    modifier =
                      Modifier
                        .size(44.dp)
                        .clip(CircleShape)
                        .clickable(enabled = enabled) {
                          onAnswerChanged(UserAnswer.Table(currentMap + (row.id to choice)))
                        }
                        .testTag("table_${row.id}_$choice"),
                    shape = CircleShape,
                    color = pillBg,
                    border = BorderStroke(1.dp, pillBorder),
                  ) {
                    Box(contentAlignment = Alignment.Center) {
                      Text(
                        text = choice,
                        style = MaterialTheme.typography.labelLarge,
                        color = pillText,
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

    QuestionFormat.SHORT_ANSWER -> {
      val currentText = (userAnswer as? UserAnswer.Short)?.text ?: ""
      Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surface.copy(alpha = 0.72f),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
      ) {
        Column(modifier = Modifier.padding(16.dp)) {
          Text(
            text = "ISIAN SINGKAT",
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
          Spacer(Modifier.height(8.dp))
          OutlinedTextField(
            value = currentText,
            onValueChange = { if (enabled) onAnswerChanged(UserAnswer.Short(it)) },
            enabled = enabled,
            singleLine = true,
            placeholder = { Text(question.shortAnswerPlaceholder) },
            textStyle = MaterialTheme.typography.titleMedium.copy(fontFamily = JetBrainsMono),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Text),
            modifier = Modifier.fillMaxWidth().testTag("short_answer_input"),
            shape = RoundedCornerShape(14.dp),
          )
          if (revealEvaluation) {
            Spacer(Modifier.height(8.dp))
            Text(
              text = "Kunci jawaban: ${question.acceptedShortAnswers.joinToString(" / ")}",
              style = MaterialTheme.typography.labelLarge,
              color = MasterEmerald,
            )
          }
        }
      }
    }
  }
}
