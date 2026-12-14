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
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.DeleteSweep
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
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
import com.example.ui.AiStreamState
import com.example.ui.SocialAndAiViewModel
import com.example.ui.components.FrostedPaperCard
import com.example.ui.theme.CobaltBright
import com.example.ui.theme.TrapRed

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AiTutorScreen(
  viewModel: SocialAndAiViewModel,
  onBack: () -> Unit,
) {
  BackHandler { onBack() }

  val messages by viewModel.aiMessages.collectAsStateWithLifecycle()
  val streamState by viewModel.aiStreamState.collectAsStateWithLifecycle()
  var inputText by remember { mutableStateOf("") }
  val listState = rememberLazyListState()

  val quickPrompts = listOf(
    "Jelaskan cara cepat silogisme & kontraposisi PU",
    "Strategi bedah soal Kecukupan Data PK",
    "Cara membedakan gagasan utama vs detail di LBI",
    "Tips menentukan Author's Tone dalam LBE",
  )

  LaunchedEffect(messages.size, streamState) {
    val total = messages.size + if (streamState is AiStreamState.Streaming) 1 else 0
    if (total > 0) {
      listState.animateScrollToItem(total - 1)
    }
  }

  Column(
    modifier =
      Modifier
        .fillMaxSize()
        .statusBarsPadding()
        .navigationBarsPadding()
        .imePadding(),
  ) {
    Row(
      modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 8.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.SpaceBetween,
    ) {
      Row(verticalAlignment = Alignment.CenterVertically) {
        IconButton(
          onClick = onBack,
          modifier = Modifier.size(48.dp).testTag("ai_back_button"),
        ) {
          Icon(
            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
            contentDescription = "Kembali",
            tint = MaterialTheme.colorScheme.onBackground,
          )
        }
        Column {
          Text(
            text = "TUTOR UTBK CERDAS",
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.primary,
          )
          Text(
            text = "AI Tutor Kognisia",
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.onBackground,
          )
        }
      }

      if (messages.isNotEmpty()) {
        IconButton(
          onClick = { viewModel.clearAiChat() },
          modifier = Modifier.size(48.dp).testTag("ai_clear_button"),
        ) {
          Icon(
            imageVector = Icons.Filled.DeleteSweep,
            contentDescription = "Hapus riwayat chat",
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
      }
    }

    LazyColumn(
      state = listState,
      modifier = Modifier.weight(1f).fillMaxWidth(),
      contentPadding = PaddingValues(16.dp),
      verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
      if (messages.isEmpty() && streamState is AiStreamState.Idle) {
        item {
          Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
            FrostedPaperCard(
              modifier = Modifier.widthIn(max = 720.dp).fillMaxWidth(),
              cornerRadius = 24.dp,
            ) {
              Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                  Icons.Filled.AutoAwesome,
                  contentDescription = null,
                  tint = CobaltBright,
                  modifier = Modifier.size(22.dp),
                )
                Spacer(Modifier.width(8.dp))
                Text(
                  text = "Tanya Konsep & Bedah Soal UTBK",
                  style = MaterialTheme.typography.titleMedium,
                  color = MaterialTheme.colorScheme.onSurface,
                )
              }
              Spacer(Modifier.height(6.dp))
              Text(
                text = "Mulai dari pertanyaan cepat di bawah atau ketik soal/materi yang ingin kamu pahami.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
              Spacer(Modifier.height(12.dp))
              FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
              ) {
                quickPrompts.forEachIndexed { idx, prompt ->
                  Surface(
                    modifier =
                      Modifier
                        .clip(RoundedCornerShape(16.dp))
                        .clickable { viewModel.sendAiMessage(prompt) }
                        .testTag("ai_quick_prompt_$idx"),
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.72f),
                    border = BorderStroke(1.dp, CobaltBright.copy(alpha = 0.25f)),
                  ) {
                    Text(
                      text = prompt,
                      style = MaterialTheme.typography.labelLarge,
                      color = MaterialTheme.colorScheme.primary,
                      modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                    )
                  }
                }
              }
            }
          }
        }
      }

      items(messages, key = { it.id }) { msg ->
        ChatBubble(isUser = msg.isUser, text = msg.text)
      }

      when (val st = streamState) {
        is AiStreamState.Loading -> {
          item {
            Row(
              modifier = Modifier.fillMaxWidth().padding(8.dp),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
              CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp)
              Text(
                text = "Tutor AI sedang menyusun penjelasan...",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
            }
          }
        }
        is AiStreamState.Streaming -> {
          item {
            ChatBubble(isUser = false, text = st.text)
          }
        }
        is AiStreamState.Error -> {
          item {
            Surface(
              modifier = Modifier.fillMaxWidth(),
              shape = RoundedCornerShape(16.dp),
              color = MaterialTheme.colorScheme.errorContainer,
              border = BorderStroke(1.dp, TrapRed.copy(alpha = 0.4f)),
            ) {
              Text(
                text = st.message,
                style = MaterialTheme.typography.bodySmall,
                color = TrapRed,
                modifier = Modifier.padding(12.dp),
              )
            }
          }
        }
        is AiStreamState.Idle -> Unit
      }
    }

    Surface(
      modifier = Modifier.fillMaxWidth(),
      color = MaterialTheme.colorScheme.surface.copy(alpha = 0.85f),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        OutlinedTextField(
          value = inputText,
          onValueChange = { inputText = it },
          placeholder = { Text("Tanya materi atau soal UTBK...") },
          modifier = Modifier.weight(1f).testTag("ai_chat_input"),
          shape = RoundedCornerShape(22.dp),
          maxLines = 4,
        )
        val busy = streamState is AiStreamState.Loading || streamState is AiStreamState.Streaming
        Surface(
          modifier =
            Modifier
              .size(48.dp)
              .clip(CircleShape)
              .clickable(enabled = !busy && inputText.isNotBlank()) {
                val msg = inputText
                inputText = ""
                viewModel.sendAiMessage(msg)
              }
              .testTag("ai_send_button"),
          shape = CircleShape,
          color = if (!busy && inputText.isNotBlank()) CobaltBright else MaterialTheme.colorScheme.surfaceVariant,
        ) {
          Box(contentAlignment = Alignment.Center) {
            Icon(
              imageVector = Icons.AutoMirrored.Filled.Send,
              contentDescription = "Kirim pertanyaan ke AI",
              tint = if (!busy && inputText.isNotBlank()) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }
        }
      }
    }
  }
}

@Composable
private fun ChatBubble(isUser: Boolean, text: String) {
  Row(
    modifier = Modifier.fillMaxWidth(),
    horizontalArrangement = if (isUser) Arrangement.End else Arrangement.Start,
  ) {
    Surface(
      modifier = Modifier.widthIn(max = 560.dp),
      shape =
        RoundedCornerShape(
          topStart = 20.dp,
          topEnd = 20.dp,
          bottomStart = if (isUser) 20.dp else 6.dp,
          bottomEnd = if (isUser) 6.dp else 20.dp,
        ),
      color =
        if (isUser) CobaltBright
        else MaterialTheme.colorScheme.surface.copy(alpha = 0.88f),
      border =
        if (isUser) null
        else BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    ) {
      Text(
        text = text,
        style = MaterialTheme.typography.bodyMedium,
        color = if (isUser) Color.White else MaterialTheme.colorScheme.onSurface,
        modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
      )
    }
  }
}
