package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ChatBubbleOutline
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.model.SocialCategory
import com.example.data.model.SocialPostDoc
import com.example.data.model.UiState
import com.example.ui.SocialAndAiViewModel
import com.example.ui.components.FrostedPaperCard
import com.example.ui.theme.CobaltBright
import com.example.ui.theme.KubuIndoColor
import com.example.ui.theme.KubuInggrisColor
import com.example.ui.theme.KubuLogikaColor
import com.example.ui.theme.KubuMatematisColor
import com.example.ui.theme.TrapRed

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MedsosScreen(
  currentUserId: String,
  viewModel: SocialAndAiViewModel,
  contentPadding: PaddingValues,
) {
  val postsState by viewModel.socialPostsState.collectAsStateWithLifecycle()
  val selectedCategory by viewModel.selectedSocialCategory.collectAsStateWithLifecycle()
  val activeCommentPost by viewModel.activeCommentPost.collectAsStateWithLifecycle()
  val commentsState by viewModel.commentsState.collectAsStateWithLifecycle()
  val notice by viewModel.socialNotice.collectAsStateWithLifecycle()

  var showCreateDialog by remember { mutableStateOf(false) }

  Box(modifier = Modifier.fillMaxSize()) {
    LazyColumn(
      modifier = Modifier.fillMaxSize(),
      contentPadding =
        PaddingValues(
          start = 16.dp,
          end = 16.dp,
          top = contentPadding.calculateTopPadding() + 4.dp,
          bottom = contentPadding.calculateBottomPadding() + 84.dp,
        ),
      verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      item {
        Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
          Column(
            modifier = Modifier.widthIn(max = 720.dp).fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(10.dp),
          ) {
            FrostedPaperCard(cornerRadius = 24.dp) {
              Text(
                text = "KOMUNITAS PEJUANG UTBK",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.primary,
              )
              Spacer(Modifier.height(2.dp))
              Text(
                text = "Medsos Belajar Kognisia",
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onSurface,
              )
              Text(
                text = "Bagikan ringkasan materi, tanyakan soal sulit, atau saling semangati persiapan SNBT.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
            }

            if (notice != null) {
              Surface(
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.errorContainer,
                modifier = Modifier.fillMaxWidth().clickable { viewModel.clearSocialNotice() },
              ) {
                Text(
                  text = notice ?: "",
                  style = MaterialTheme.typography.bodySmall,
                  color = MaterialTheme.colorScheme.error,
                  modifier = Modifier.padding(12.dp),
                )
              }
            }

            Row(
              modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
              horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              FilterChip(
                selected = selectedCategory == null,
                onClick = { viewModel.selectSocialCategory(null) },
                label = { Text("Semua") },
                modifier = Modifier.testTag("medsos_filter_all"),
              )
              SocialCategory.entries.forEach { cat ->
                FilterChip(
                  selected = selectedCategory == cat,
                  onClick = { viewModel.selectSocialCategory(cat) },
                  label = { Text(cat.label) },
                  modifier = Modifier.testTag("medsos_filter_${cat.name}"),
                )
              }
            }
          }
        }
      }

      when (val s = postsState) {
        is UiState.Loading -> {
          item {
            Box(modifier = Modifier.fillMaxWidth().padding(32.dp), contentAlignment = Alignment.Center) {
              CircularProgressIndicator()
            }
          }
        }
        is UiState.Error -> {
          item {
            Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
              FrostedPaperCard(modifier = Modifier.widthIn(max = 720.dp).fillMaxWidth()) {
                Text(text = s.message, style = MaterialTheme.typography.bodySmall, color = TrapRed)
              }
            }
          }
        }
        is UiState.Success -> {
          val filtered =
            if (selectedCategory == null) s.data
            else s.data.filter { it.category == selectedCategory?.name }

          if (filtered.isEmpty()) {
            item {
              Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                FrostedPaperCard(modifier = Modifier.widthIn(max = 720.dp).fillMaxWidth()) {
                  Text(
                    text = "Belum ada postingan di kategori ini. Tekan tombol + untuk mulai berdiskusi!",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                  )
                }
              }
            }
          } else {
            items(filtered, key = { it.id }) { post ->
              Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                SocialPostCard(
                  post = post,
                  currentUserId = currentUserId,
                  onToggleLike = { viewModel.toggleLike(post) },
                  onOpenComments = { viewModel.openComments(post) },
                  onDelete = { viewModel.deletePost(post.id) },
                  modifier = Modifier.widthIn(max = 720.dp).fillMaxWidth(),
                )
              }
            }
          }
        }
      }
    }

    FloatingActionButton(
      onClick = { showCreateDialog = true },
      containerColor = CobaltBright,
      contentColor = Color.White,
      shape = CircleShape,
      modifier =
        Modifier
          .align(Alignment.BottomEnd)
          .padding(end = 20.dp, bottom = contentPadding.calculateBottomPadding() + 16.dp)
          .testTag("medsos_create_fab"),
    ) {
      Icon(Icons.Filled.Add, contentDescription = "Buat postingan baru")
    }
  }

  if (showCreateDialog) {
    CreatePostDialog(
      onDismiss = { showCreateDialog = false },
      onSubmit = { cat, text ->
        viewModel.createPost(cat, text) { showCreateDialog = false }
      },
    )
  }

  val targetPost = activeCommentPost
  if (targetPost != null) {
    ModalBottomSheet(onDismissRequest = { viewModel.closeComments() }) {
      var replyText by remember { mutableStateOf("") }
      Column(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        Text(
          text = "Diskusi — ${targetPost.authorName}",
          style = MaterialTheme.typography.titleMedium,
          color = MaterialTheme.colorScheme.onSurface,
        )
        Text(
          text = targetPost.content,
          style = MaterialTheme.typography.bodySmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        HorizontalDivider()

        when (val cs = commentsState) {
          is UiState.Loading -> CircularProgressIndicator(modifier = Modifier.align(Alignment.CenterHorizontally))
          is UiState.Error -> Text(cs.message, color = TrapRed, style = MaterialTheme.typography.bodySmall)
          is UiState.Success -> {
            if (cs.data.isEmpty()) {
              Text(
                text = "Belum ada balasan. Jadilah yang pertama menanggapi!",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
            } else {
              Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                cs.data.forEach { comment ->
                  Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f),
                  ) {
                    Column(modifier = Modifier.padding(10.dp)) {
                      Text(
                        text = comment.authorName,
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.primary,
                      )
                      Text(
                        text = comment.content,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurface,
                      )
                    }
                  }
                }
              }
            }
          }
        }

        Row(
          modifier = Modifier.fillMaxWidth().padding(bottom = 18.dp),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          OutlinedTextField(
            value = replyText,
            onValueChange = { if (it.length <= 400) replyText = it },
            placeholder = { Text("Tulis balasan...") },
            modifier = Modifier.weight(1f).testTag("medsos_comment_input"),
            shape = RoundedCornerShape(16.dp),
            singleLine = true,
          )
          IconButton(
            onClick = {
              if (replyText.isNotBlank()) {
                viewModel.sendComment(replyText)
                replyText = ""
              }
            },
            modifier = Modifier.size(48.dp).testTag("medsos_send_comment"),
          ) {
            Icon(
              Icons.AutoMirrored.Filled.Send,
              contentDescription = "Kirim balasan",
              tint = CobaltBright,
            )
          }
        }
      }
    }
  }
}

@Composable
private fun SocialPostCard(
  post: SocialPostDoc,
  currentUserId: String,
  onToggleLike: () -> Unit,
  onOpenComments: () -> Unit,
  onDelete: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val category = SocialCategory.entries.firstOrNull { it.name == post.category } ?: SocialCategory.TIPS
  val catColor = categoryAccent(category)
  val isLiked = currentUserId in post.likedBy
  val initials = post.authorName.trim().take(2).uppercase().ifBlank { "KU" }

  FrostedPaperCard(modifier = modifier, cornerRadius = 22.dp) {
    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.SpaceBetween,
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        Box(
          modifier = Modifier.size(38.dp).clip(CircleShape).background(catColor.copy(alpha = 0.18f)),
          contentAlignment = Alignment.Center,
        ) {
          Text(
            text = initials,
            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
            color = catColor,
          )
        }
        Column {
          Text(
            text = post.authorName,
            style = MaterialTheme.typography.titleSmall,
            color = MaterialTheme.colorScheme.onSurface,
          )
          Surface(shape = CircleShape, color = catColor.copy(alpha = 0.14f)) {
            Text(
              text = category.label,
              style = MaterialTheme.typography.labelMedium,
              color = catColor,
              modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
            )
          }
        }
      }

      if (post.authorId == currentUserId) {
        IconButton(
          onClick = onDelete,
          modifier = Modifier.size(44.dp).testTag("medsos_delete_${post.id}"),
        ) {
          Icon(
            Icons.Filled.DeleteOutline,
            contentDescription = "Hapus postingan",
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
      }
    }

    Spacer(Modifier.height(10.dp))
    Text(
      text = post.content,
      style = MaterialTheme.typography.bodyMedium,
      color = MaterialTheme.colorScheme.onSurface,
    )
    Spacer(Modifier.height(10.dp))

    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.spacedBy(12.dp),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Surface(
        modifier =
          Modifier
            .height(40.dp)
            .clip(CircleShape)
            .clickable(onClick = onToggleLike)
            .testTag("medsos_like_${post.id}"),
        shape = CircleShape,
        color = if (isLiked) TrapRed.copy(alpha = 0.12f) else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
        border = BorderStroke(1.dp, if (isLiked) TrapRed.copy(alpha = 0.4f) else MaterialTheme.colorScheme.outlineVariant),
      ) {
        Row(
          modifier = Modifier.padding(horizontal = 12.dp),
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Icon(
            imageVector = if (isLiked) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
            contentDescription = "Suka",
            tint = if (isLiked) TrapRed else MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(16.dp),
          )
          Spacer(Modifier.width(6.dp))
          Text(
            text = "${post.likedBy.size}",
            style = MaterialTheme.typography.labelMedium,
            color = if (isLiked) TrapRed else MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
      }

      Surface(
        modifier =
          Modifier
            .height(40.dp)
            .clip(CircleShape)
            .clickable(onClick = onOpenComments)
            .testTag("medsos_comment_${post.id}"),
        shape = CircleShape,
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
      ) {
        Row(
          modifier = Modifier.padding(horizontal = 12.dp),
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Icon(
            imageVector = Icons.Filled.ChatBubbleOutline,
            contentDescription = "Komentar",
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(16.dp),
          )
          Spacer(Modifier.width(6.dp))
          Text(
            text = "Diskusi",
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
      }
    }
  }
}

@Composable
private fun CreatePostDialog(
  onDismiss: () -> Unit,
  onSubmit: (SocialCategory, String) -> Unit,
) {
  var selectedCategory by remember { mutableStateOf(SocialCategory.TIPS) }
  var content by remember { mutableStateOf("") }

  AlertDialog(
    onDismissRequest = onDismiss,
    title = { Text("Bagikan ke Medsos Belajar") },
    text = {
      Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Row(
          modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
          horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
          SocialCategory.entries.forEach { cat ->
            FilterChip(
              selected = selectedCategory == cat,
              onClick = { selectedCategory = cat },
              label = { Text(cat.label) },
            )
          }
        }
        OutlinedTextField(
          value = content,
          onValueChange = { if (it.length <= 600) content = it },
          label = { Text("Tulis catatan, soal, atau tips...") },
          minLines = 3,
          maxLines = 6,
          modifier = Modifier.fillMaxWidth().testTag("medsos_post_input"),
          shape = RoundedCornerShape(16.dp),
        )
      }
    },
    confirmButton = {
      Button(
        onClick = { onSubmit(selectedCategory, content) },
        enabled = content.isNotBlank(),
        modifier = Modifier.testTag("medsos_publish_button"),
      ) {
        Text("Kirim")
      }
    },
    dismissButton = {
      TextButton(onClick = onDismiss) { Text("Batal") }
    },
  )
}

private fun categoryAccent(cat: SocialCategory): Color =
  when (cat) {
    SocialCategory.INDONESIA -> KubuIndoColor
    SocialCategory.INGGRIS -> KubuInggrisColor
    SocialCategory.LOGIKA -> KubuLogikaColor
    SocialCategory.MATEMATIKA -> KubuMatematisColor
    SocialCategory.TIPS -> CobaltBright
  }
