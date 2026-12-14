package com.example.ui

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.firebase.AiTutorRepository
import com.example.data.firebase.KognisiaRepository
import com.example.data.model.SocialCategory
import com.example.data.model.SocialCommentDoc
import com.example.data.model.SocialPostDoc
import com.example.data.model.UiState
import com.google.firebase.ai.type.content
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class AiChatMessage(
  val id: String,
  val isUser: Boolean,
  val text: String,
)

sealed interface AiStreamState {
  data object Idle : AiStreamState
  data object Loading : AiStreamState
  data class Streaming(val text: String) : AiStreamState
  data class Error(val message: String) : AiStreamState
}

class SocialAndAiViewModel(
  private val repository: KognisiaRepository,
  private val aiRepository: AiTutorRepository,
  private val currentUserId: String,
  private val currentUserName: String,
) : ViewModel() {

  val socialPostsState: StateFlow<UiState<List<SocialPostDoc>>> =
    repository.observeSocialPosts()
      .map<List<SocialPostDoc>, UiState<List<SocialPostDoc>>> { UiState.Success(it) }
      .catch { error ->
        val firestoreError =
          generateSequence(error) { it.cause }
            .filterIsInstance<FirebaseFirestoreException>()
            .firstOrNull()
        if (firestoreError == null && error is CancellationException) throw error
        Log.w(TAG, "Gagal memuat feed medsos", firestoreError ?: error)
        emit(UiState.Error((firestoreError ?: error).localizedMessage ?: "Gagal memuat Medsos."))
      }
      .stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000L),
        initialValue = UiState.Loading,
      )

  private val _selectedSocialCategory = MutableStateFlow<SocialCategory?>(null)
  val selectedSocialCategory: StateFlow<SocialCategory?> = _selectedSocialCategory.asStateFlow()

  private val _activeCommentPost = MutableStateFlow<SocialPostDoc?>(null)
  val activeCommentPost: StateFlow<SocialPostDoc?> = _activeCommentPost.asStateFlow()

  private val _commentsState = MutableStateFlow<UiState<List<SocialCommentDoc>>>(UiState.Loading)
  val commentsState: StateFlow<UiState<List<SocialCommentDoc>>> = _commentsState.asStateFlow()

  private val _socialNotice = MutableStateFlow<String?>(null)
  val socialNotice: StateFlow<String?> = _socialNotice.asStateFlow()

  private val _aiMessages = MutableStateFlow<List<AiChatMessage>>(emptyList())
  val aiMessages: StateFlow<List<AiChatMessage>> = _aiMessages.asStateFlow()

  private val _aiStreamState = MutableStateFlow<AiStreamState>(AiStreamState.Idle)
  val aiStreamState: StateFlow<AiStreamState> = _aiStreamState.asStateFlow()

  private var commentsJob: Job? = null

  fun clearSocialNotice() {
    _socialNotice.value = null
  }

  fun selectSocialCategory(category: SocialCategory?) {
    _selectedSocialCategory.value = category
  }

  fun createPost(category: SocialCategory, content: String, onDone: () -> Unit) {
    val clean = content.trim()
    if (clean.isEmpty()) return
    viewModelScope.launch {
      val res = repository.createSocialPost(
        authorName = currentUserName,
        category = category,
        content = clean,
      )
      if (res.isSuccess) {
        onDone()
      } else {
        _socialNotice.value = res.exceptionOrNull()?.localizedMessage ?: "Gagal mengirim postingan."
      }
    }
  }

  fun toggleLike(post: SocialPostDoc) {
    val isLiked = currentUserId in post.likedBy
    viewModelScope.launch {
      val res = repository.toggleLikePost(post.id, currentlyLiked = isLiked)
      if (res.isFailure) {
        _socialNotice.value = "Gagal memperbarui suka."
      }
    }
  }

  fun deletePost(postId: String) {
    viewModelScope.launch {
      val res = repository.deleteSocialPost(postId)
      if (res.isFailure) {
        _socialNotice.value = "Gagal menghapus postingan."
      }
    }
  }

  fun openComments(post: SocialPostDoc) {
    _activeCommentPost.value = post
    _commentsState.value = UiState.Loading
    commentsJob?.cancel()
    commentsJob = viewModelScope.launch {
      repository.observePostComments(post.id)
        .catch { err ->
          if (err is CancellationException) throw err
          _commentsState.value = UiState.Error(err.localizedMessage ?: "Gagal memuat komentar.")
        }
        .collect { list ->
          _commentsState.value = UiState.Success(list)
        }
    }
  }

  fun closeComments() {
    commentsJob?.cancel()
    _activeCommentPost.value = null
  }

  fun sendComment(content: String) {
    val post = _activeCommentPost.value ?: return
    val clean = content.trim()
    if (clean.isEmpty()) return
    viewModelScope.launch {
      val res = repository.addPostComment(
        postId = post.id,
        authorName = currentUserName,
        content = clean,
      )
      if (res.isFailure) {
        _socialNotice.value = "Gagal mengirim komentar."
      }
    }
  }

  fun sendAiMessage(promptText: String) {
    val clean = promptText.trim()
    if (clean.isEmpty()) return
    if (_aiStreamState.value is AiStreamState.Loading || _aiStreamState.value is AiStreamState.Streaming) {
      return
    }

    val historyBefore = _aiMessages.value.map { msg ->
      content(if (msg.isUser) "user" else "model") { text(msg.text) }
    }
    val userMsg = AiChatMessage(
      id = "u_${System.currentTimeMillis()}",
      isUser = true,
      text = clean,
    )
    _aiMessages.update { it + userMsg }
    _aiStreamState.value = AiStreamState.Loading

    viewModelScope.launch {
      try {
        val reply = aiRepository.streamChatReply(
          history = historyBefore,
          userMessage = clean,
          onChunk = { partial ->
            _aiStreamState.value = AiStreamState.Streaming(partial)
          },
        )
        if (reply.isNotBlank()) {
          _aiMessages.update {
            it + AiChatMessage(
              id = "a_${System.currentTimeMillis()}",
              isUser = false,
              text = reply,
            )
          }
          _aiStreamState.value = AiStreamState.Idle
        } else {
          _aiStreamState.value = AiStreamState.Error("Tutor AI tidak mengembalikan jawaban.")
        }
      } catch (e: TimeoutCancellationException) {
        Log.e(TAG, "AI Tutor request timed out after fallback attempt", e)
        _aiStreamState.value = AiStreamState.Error("Permintaan AI melebihi batas waktu. Coba lagi.")
      } catch (e: CancellationException) {
        throw e
      } catch (e: Exception) {
        Log.e(TAG, "AI Tutor request failed", e)
        _aiStreamState.value = AiStreamState.Error(
          e.localizedMessage ?: "Gagal terhubung ke Tutor AI."
        )
      }
    }
  }

  fun clearAiChat() {
    _aiMessages.value = emptyList()
    _aiStreamState.value = AiStreamState.Idle
  }

  override fun onCleared() {
    super.onCleared()
    commentsJob?.cancel()
  }

  private companion object {
    const val TAG = "SocialAndAiVM"
  }
}
