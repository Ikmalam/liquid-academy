package com.example.ui

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.curriculum.UtbkChapterCatalog
import com.example.data.curriculum.UtbkQuestionBank
import com.example.data.engine.MasteryEngine
import com.example.data.firebase.KognisiaRepository
import com.example.data.model.ActivityLogDoc
import com.example.data.model.AdaptiveMode
import com.example.data.model.Chapter
import com.example.data.model.ChapterProgressDoc
import com.example.data.model.DrillMasteryFilter
import com.example.data.model.EvaluatedAttempt
import com.example.data.model.KubuId
import com.example.data.model.LearningMode
import com.example.data.model.MasteryStatus
import com.example.data.model.QuestionMasteryDoc
import com.example.data.model.SubtestCode
import com.example.data.model.SubtestStatDoc
import com.example.data.model.TryoutMode
import com.example.data.model.TryoutRecordDoc
import com.example.data.model.UiState
import com.example.data.model.UserAnswer
import com.example.data.model.UtbkQuestion
import com.example.data.preferences.DisplayPreferences
import com.example.data.preferences.ThemePreferencesRepository
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class MateriUiState(
  val selectedKubu: KubuId = KubuId.INDO,
  val selectedStandarSubtest: SubtestCode = SubtestCode.PU,
  val activeChapter: Chapter? = null,
  val activeMode: AdaptiveMode = AdaptiveMode.FUNDAMENTAL,
  val guidedAnswerIdx: Int? = null,
  val guidedHintsCount: Int = 0,
  val complexAnswerIdx: Int? = null,
  val complexHintsCount: Int = 0,
  val gateAnswers: Map<String, Int> = emptyMap(),
  val gateSubmitted: Boolean = false,
  val gateCorrectCount: Int = 0,
  val gatePassed: Boolean = false,
)

data class DrillUiState(
  val selectedSubtest: SubtestCode = SubtestCode.PK,
  val selectedTopics: Set<String> = emptySet(),
  val masteryFilter: DrillMasteryFilter = DrillMasteryFilter.NOT_MASTERED,
  val requestedCount: Int = 5,
  val activeQueue: List<UtbkQuestion>? = null,
  val currentIndex: Int = 0,
  val currentAnswer: UserAnswer? = null,
  val answerSubmitted: Boolean = false,
  val lastCorrect: Boolean = false,
  val lastWasRecovery: Boolean = false,
)

data class TryoutBlock(
  val label: String,
  val subtestCode: SubtestCode?,
  val durationSeconds: Int,
  val questions: List<UtbkQuestion>,
)

data class ActiveTryoutState(
  val mode: TryoutMode,
  val title: String,
  val blocks: List<TryoutBlock>,
  val currentBlockIndex: Int = 0,
  val currentQuestionIndex: Int = 0,
  val answers: Map<String, UserAnswer> = emptyMap(),
  val flaggedIds: Set<String> = emptySet(),
  val highlightedLines: Set<String> = emptySet(),
  val timeSpentSec: Map<String, Int> = emptyMap(),
  val blockSecondsLeft: Int,
  val totalElapsedSec: Int = 0,
  val highlighterEnabled: Boolean = false,
  val isSubmitting: Boolean = false,
) {
  val currentBlock: TryoutBlock
    get() = blocks[currentBlockIndex]

  val currentQuestion: UtbkQuestion
    get() = currentBlock.questions[currentQuestionIndex]
}

data class TryoutReviewSummary(
  val title: String,
  val mode: TryoutMode,
  val irtScore: Int,
  val correctCount: Int,
  val totalQuestions: Int,
  val durationSec: Int,
  val attempts: List<EvaluatedAttempt>,
)

class KognisiaViewModel(
  private val repository: KognisiaRepository,
  private val prefsRepository: ThemePreferencesRepository,
  private val currentUserId: String,
) : ViewModel() {

  val displayPrefs: StateFlow<DisplayPreferences> =
    prefsRepository.displayPreferences.stateIn(
      scope = viewModelScope,
      started = SharingStarted.WhileSubscribed(5000L),
      initialValue = DisplayPreferences(),
    )

  val chapterProgressState: StateFlow<UiState<List<ChapterProgressDoc>>> =
    repository.observeChapterProgress(currentUserId)
      .toUiStateFlow("Gagal memuat progres bab")

  val questionMasteryState: StateFlow<UiState<List<QuestionMasteryDoc>>> =
    repository.observeQuestionMastery(currentUserId)
      .toUiStateFlow("Gagal memuat riwayat penguasaan soal")

  val subtestStatsState: StateFlow<UiState<List<SubtestStatDoc>>> =
    repository.observeSubtestStats(currentUserId)
      .toUiStateFlow("Gagal memuat statistik pemahaman subtes")

  val tryoutHistoryState: StateFlow<UiState<List<TryoutRecordDoc>>> =
    repository.observeTryoutHistory(currentUserId)
      .toUiStateFlow("Gagal memuat riwayat tryout")

  val activityLogsState: StateFlow<UiState<List<ActivityLogDoc>>> =
    repository.observeActivityLogs(currentUserId)
      .toUiStateFlow("Gagal memuat log aktivitas")

  private val _materiState = MutableStateFlow(MateriUiState())
  val materiState: StateFlow<MateriUiState> = _materiState.asStateFlow()

  private val _drillState = MutableStateFlow(DrillUiState())
  val drillState: StateFlow<DrillUiState> = _drillState.asStateFlow()

  private val _activeTryout = MutableStateFlow<ActiveTryoutState?>(null)
  val activeTryout: StateFlow<ActiveTryoutState?> = _activeTryout.asStateFlow()

  private val _latestReview = MutableStateFlow<TryoutReviewSummary?>(null)
  val latestReview: StateFlow<TryoutReviewSummary?> = _latestReview.asStateFlow()

  private val _statusBanner = MutableStateFlow<String?>(null)
  val statusBanner: StateFlow<String?> = _statusBanner.asStateFlow()

  private var tickerJob: Job? = null

  init {
    viewModelScope.launch {
      repository.ensureInitialSeedIfEmpty(currentUserId)
    }
  }

  private fun <T> Flow<T>.toUiStateFlow(fallbackError: String): StateFlow<UiState<T>> =
    this.map<T, UiState<T>> { UiState.Success(it) }
      .catch { error ->
        val firestoreError =
          generateSequence(error) { it.cause }
            .filterIsInstance<FirebaseFirestoreException>()
            .firstOrNull()
        if (firestoreError == null && error is CancellationException) throw error
        val rootError = firestoreError ?: error
        Log.w(TAG, fallbackError, rootError)
        emit(UiState.Error(rootError.localizedMessage ?: fallbackError))
      }
      .stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000L),
        initialValue = UiState.Loading,
      )

  fun clearStatusBanner() {
    _statusBanner.value = null
  }

  fun toggleDarkMode(enabled: Boolean) {
    viewModelScope.launch { prefsRepository.setDarkMode(enabled) }
  }

  fun toggleSolidFocusMode(enabled: Boolean) {
    viewModelScope.launch { prefsRepository.setSolidFocusMode(enabled) }
  }

  fun setLearningMode(mode: LearningMode) {
    viewModelScope.launch {
      prefsRepository.setLearningMode(mode)
      _materiState.update { it.copy(activeChapter = null) }
    }
  }

  // ==================== 1. MATERI (4 MODE BELAJAR) ====================

  fun selectKubu(kubuId: KubuId) {
    _materiState.update { it.copy(selectedKubu = kubuId) }
  }

  fun selectStandarSubtest(subtest: SubtestCode) {
    _materiState.update { it.copy(selectedStandarSubtest = subtest) }
  }

  fun openChapter(chapter: Chapter) {
    _materiState.update {
      it.copy(
        selectedKubu = chapter.kubuId,
        activeChapter = chapter,
        activeMode = AdaptiveMode.FUNDAMENTAL,
        guidedAnswerIdx = null,
        guidedHintsCount = 0,
        complexAnswerIdx = null,
        complexHintsCount = 0,
        gateAnswers = emptyMap(),
        gateSubmitted = false,
        gateCorrectCount = 0,
        gatePassed = false,
      )
    }
  }

  fun closeChapter() {
    _materiState.update { it.copy(activeChapter = null) }
  }

  fun selectAdaptiveMode(mode: AdaptiveMode) {
    _materiState.update { it.copy(activeMode = mode) }
  }

  fun answerGuidedQuestion(optionIndex: Int) {
    val state = _materiState.value
    val chapter = state.activeChapter ?: return
    val isCorrect = optionIndex == chapter.guidedQuestion.correctIndex
    _materiState.update {
      it.copy(
        guidedAnswerIdx = optionIndex,
        guidedHintsCount =
          if (!isCorrect && it.guidedHintsCount == 0) 1 else it.guidedHintsCount,
      )
    }
  }

  fun revealNextGuidedHint() {
    val chapter = _materiState.value.activeChapter ?: return
    _materiState.update {
      val max = chapter.guidedQuestion.hints.size
      it.copy(guidedHintsCount = (it.guidedHintsCount + 1).coerceAtMost(max))
    }
  }

  fun answerComplexQuestion(optionIndex: Int) {
    val chapter = _materiState.value.activeChapter ?: return
    val isCorrect = optionIndex == chapter.complexQuestion.correctIndex
    _materiState.update {
      it.copy(
        complexAnswerIdx = optionIndex,
        complexHintsCount =
          if (!isCorrect && it.complexHintsCount == 0) 1 else it.complexHintsCount,
      )
    }
  }

  fun revealComplexHint() {
    val chapter = _materiState.value.activeChapter ?: return
    _materiState.update {
      val max = chapter.complexQuestion.hints.size
      it.copy(complexHintsCount = (it.complexHintsCount + 1).coerceAtMost(max))
    }
  }

  fun selectGateAnswer(questionId: String, optionIndex: Int) {
    if (_materiState.value.gateSubmitted) return
    _materiState.update {
      it.copy(gateAnswers = it.gateAnswers + (questionId to optionIndex))
    }
  }

  fun resetGateQuiz() {
    _materiState.update {
      it.copy(
        gateAnswers = emptyMap(),
        gateSubmitted = false,
        gateCorrectCount = 0,
        gatePassed = false,
      )
    }
  }

  fun submitChapterGate() {
    val state = _materiState.value
    val chapter = state.activeChapter ?: return
    val correctCount =
      chapter.gateQuestions.count { q -> state.gateAnswers[q.id] == q.correctIndex }
    val passed = correctCount >= chapter.passThreshold
    val nextChap = UtbkChapterCatalog.nextChapterInKubu(chapter)

    _materiState.update {
      it.copy(
        gateSubmitted = true,
        gateCorrectCount = correctCount,
        gatePassed = passed,
      )
    }

    viewModelScope.launch {
      val res =
        repository.saveChapterGateProgress(
          userId = currentUserId,
          chapterId = chapter.id,
          kubuId = chapter.kubuId,
          correctCount = correctCount,
          totalCount = chapter.gateQuestions.size,
          passed = passed,
          nextChapterId = nextChap?.id,
        )
      if (res.isFailure) {
        _statusBanner.value = "Gagal menyimpan progres bab ke cloud."
      }
      // Update subtest comprehension stats for each gate question answered
      chapter.gateQuestions.forEach { gq ->
        val answeredIdx = state.gateAnswers[gq.id]
        if (answeredIdx != null) {
          val ok = answeredIdx == gq.correctIndex
          repository.recordQuestionOutcome(
            userId = currentUserId,
            questionId = gq.id,
            subtestCode = gq.subtestCode,
            isCorrect = ok,
            difficulty = 0.25,
            reasonSummary =
              if (ok) "Lulus soal Tes Bab ${chapter.order}" else "Salah di Tes Bab ${chapter.order}",
          )
        }
      }
    }
  }

  // ==================== 2. LATIHAN CUSTOM DRILL ====================

  fun selectDrillSubtest(subtest: SubtestCode) {
    _drillState.update {
      it.copy(selectedSubtest = subtest, selectedTopics = emptySet())
    }
  }

  fun toggleDrillTopic(topic: String) {
    _drillState.update { state ->
      val next =
        if (topic in state.selectedTopics) state.selectedTopics - topic
        else state.selectedTopics + topic
      state.copy(selectedTopics = next)
    }
  }

  fun selectDrillFilter(filter: DrillMasteryFilter) {
    _drillState.update { it.copy(masteryFilter = filter) }
  }

  fun setDrillRequestedCount(count: Int) {
    _drillState.update { it.copy(requestedCount = count.coerceIn(1, 50)) }
  }

  fun filterDrillPool(masteryDocs: List<QuestionMasteryDoc>): List<UtbkQuestion> {
    val state = _drillState.value
    val masteryById = masteryDocs.associateBy { it.questionId }
    return UtbkQuestionBank.allQuestions.filter { q ->
      if (q.subtestCode != state.selectedSubtest) return@filter false
      if (state.selectedTopics.isNotEmpty() && q.topic !in state.selectedTopics) return@filter false

      val doc = masteryById[q.id]
      val status =
        doc?.status?.let { raw ->
          MasteryStatus.entries.firstOrNull { it.name == raw }
        } ?: MasteryStatus.UNSEEN

      when (state.masteryFilter) {
        DrillMasteryFilter.NOT_MASTERED -> status != MasteryStatus.MASTERED
        DrillMasteryFilter.WRONG_ONLY -> (doc?.wrongCount ?: 0L) > 0L || status == MasteryStatus.WRONG
        DrillMasteryFilter.ALL -> true
      }
    }
  }

  fun startCustomDrill(masteryDocs: List<QuestionMasteryDoc>) {
    val pool = filterDrillPool(masteryDocs)
    if (pool.isEmpty()) {
      _statusBanner.value = "Tidak ada soal yang cocok dengan filter ini."
      return
    }
    val selected = pool.take(_drillState.value.requestedCount)
    _drillState.update {
      it.copy(
        activeQueue = selected,
        currentIndex = 0,
        currentAnswer = null,
        answerSubmitted = false,
        lastCorrect = false,
        lastWasRecovery = false,
      )
    }
  }

  fun startQuickRecoveryForSubtest(
    subtest: SubtestCode,
    masteryDocs: List<QuestionMasteryDoc>,
  ) {
    _drillState.update {
      it.copy(
        selectedSubtest = subtest,
        selectedTopics = emptySet(),
        masteryFilter = DrillMasteryFilter.WRONG_ONLY,
        requestedCount = 10,
      )
    }
    val wrongPool = filterDrillPool(masteryDocs)
    val fallbackPool =
      if (wrongPool.isNotEmpty()) wrongPool
      else UtbkQuestionBank.allQuestions.filter { it.subtestCode == subtest }
    _drillState.update {
      it.copy(
        activeQueue = fallbackPool.take(10),
        currentIndex = 0,
        currentAnswer = null,
        answerSubmitted = false,
      )
    }
  }

  fun updateDrillAnswer(answer: UserAnswer) {
    if (_drillState.value.answerSubmitted) return
    _drillState.update { it.copy(currentAnswer = answer) }
  }

  fun submitDrillAnswer(masteryDocs: List<QuestionMasteryDoc>) {
    val state = _drillState.value
    val queue = state.activeQueue ?: return
    val q = queue.getOrNull(state.currentIndex) ?: return
    val ans = state.currentAnswer ?: return

    val isCorrect = MasteryEngine.validateAnswer(q, ans)
    val prevDoc = masteryDocs.firstOrNull { it.questionId == q.id }
    val wasWrongBefore =
      prevDoc != null &&
        (prevDoc.status == MasteryStatus.WRONG.name ||
          prevDoc.status == MasteryStatus.LEARNING.name)

    _drillState.update {
      it.copy(
        answerSubmitted = true,
        lastCorrect = isCorrect,
        lastWasRecovery = isCorrect && wasWrongBefore,
      )
    }

    viewModelScope.launch {
      val res =
        repository.recordQuestionOutcome(
          userId = currentUserId,
          questionId = q.id,
          subtestCode = q.subtestCode,
          isCorrect = isCorrect,
          difficulty = q.irtDifficulty,
          reasonSummary =
            if (isCorrect) "Latihan ${q.topic} benar"
            else "Salah di ${q.topic} (siap diperbaiki)",
        )
      if (res.isFailure) {
        _statusBanner.value = "Skor lokal diperbarui; sinkronisasi cloud tertunda."
      }
    }
  }

  fun nextDrillQuestion() {
    _drillState.update { state ->
      val queue = state.activeQueue ?: return@update state
      if (state.currentIndex + 1 < queue.size) {
        state.copy(
          currentIndex = state.currentIndex + 1,
          currentAnswer = null,
          answerSubmitted = false,
          lastCorrect = false,
          lastWasRecovery = false,
        )
      } else {
        state.copy(activeQueue = null)
      }
    }
  }

  fun exitDrill() {
    _drillState.update {
      it.copy(activeQueue = null, currentAnswer = null, answerSubmitted = false)
    }
  }

  // ==================== 3. TRYOUT MINI & TRYOUT NORMAL (CBT) ====================

  fun startTryout(mode: TryoutMode) {
    val blocks: List<TryoutBlock> =
      when (mode) {
        TryoutMode.MINI -> {
          val set = UtbkQuestionBank.buildMiniTryoutSet()
          listOf(
            TryoutBlock(
              label = "Tryout Mini (7 Subtes Proporsional)",
              subtestCode = null,
              durationSeconds = 20 * 60,
              questions = set,
            )
          )
        }
        TryoutMode.NORMAL -> {
          UtbkQuestionBank.buildNormalTryoutBlocks().mapNotNull { (code, qs) ->
            if (qs.isEmpty()) null
            else
              TryoutBlock(
                label = "${code.label} — ${code.fullName}",
                subtestCode = code,
                durationSeconds = code.normalMinutes * 60,
                questions = qs,
              )
          }
        }
      }

    if (blocks.isEmpty()) return
    val initialState =
      ActiveTryoutState(
        mode = mode,
        title =
          if (mode == TryoutMode.MINI) "Tryout Mini SNBT"
          else "Tryout Normal Full SNBT",
        blocks = blocks,
        blockSecondsLeft = blocks.first().durationSeconds,
      )
    _activeTryout.value = initialState
    startTicker()
  }

  private fun startTicker() {
    tickerJob?.cancel()
    tickerJob =
      viewModelScope.launch {
        while (true) {
          delay(1000L)
          val current = _activeTryout.value ?: break
          if (current.isSubmitting) continue
          val qId = current.currentQuestion.id
          val nextSpent = (current.timeSpentSec[qId] ?: 0) + 1
          val nextLeft = (current.blockSecondsLeft - 1).coerceAtLeast(0)

          _activeTryout.value =
            current.copy(
              blockSecondsLeft = nextLeft,
              totalElapsedSec = current.totalElapsedSec + 1,
              timeSpentSec = current.timeSpentSec + (qId to nextSpent),
            )

          if (nextLeft == 0) {
            advanceSubtestBlockOrFinish()
          }
        }
      }
  }

  fun setTryoutAnswer(questionId: String, answer: UserAnswer) {
    _activeTryout.update { state ->
      state?.copy(answers = state.answers + (questionId to answer))
    }
  }

  fun toggleTryoutFlag(questionId: String) {
    _activeTryout.update { state ->
      if (state == null) return@update null
      val nextFlags =
        if (questionId in state.flaggedIds) state.flaggedIds - questionId
        else state.flaggedIds + questionId
      state.copy(flaggedIds = nextFlags)
    }
  }

  fun toggleHighlighterMode() {
    _activeTryout.update { state ->
      state?.copy(highlighterEnabled = !state.highlighterEnabled)
    }
  }

  fun toggleSentenceHighlight(questionId: String, lineIndex: Int) {
    _activeTryout.update { state ->
      if (state == null || !state.highlighterEnabled) return@update state
      val key = "${questionId}_$lineIndex"
      val next =
        if (key in state.highlightedLines) state.highlightedLines - key
        else state.highlightedLines + key
      state.copy(highlightedLines = next)
    }
  }

  fun navigateTryoutQuestion(index: Int) {
    _activeTryout.update { state ->
      if (state == null) return@update null
      val max = state.currentBlock.questions.lastIndex
      state.copy(currentQuestionIndex = index.coerceIn(0, max))
    }
  }

  fun advanceSubtestBlockOrFinish(onFinished: (() -> Unit)? = null) {
    val current = _activeTryout.value ?: return
    if (current.isSubmitting) return

    if (current.currentBlockIndex + 1 < current.blocks.size) {
      val nextBlockIdx = current.currentBlockIndex + 1
      _activeTryout.value =
        current.copy(
          currentBlockIndex = nextBlockIdx,
          currentQuestionIndex = 0,
          blockSecondsLeft = current.blocks[nextBlockIdx].durationSeconds,
        )
    } else {
      finishTryout(onFinished)
    }
  }

  fun finishTryout(onFinished: (() -> Unit)? = null) {
    val state = _activeTryout.value ?: return
    if (state.isSubmitting) return
    _activeTryout.value = state.copy(isSubmitting = true)
    tickerJob?.cancel()

    val allQuestions = state.blocks.flatMap { it.questions }
    val evaluated =
      allQuestions.map { q ->
        val userAns = state.answers[q.id]
        EvaluatedAttempt(
          question = q,
          userAnswer = userAns,
          correct = MasteryEngine.validateAnswer(q, userAns),
          flagged = q.id in state.flaggedIds,
          timeSpentSec = state.timeSpentSec[q.id] ?: 0,
        )
      }

    val irtScore = MasteryEngine.calculateEstimatedIRT(evaluated)
    val correctCount = evaluated.count { it.correct }
    val summary =
      TryoutReviewSummary(
        title = state.title,
        mode = state.mode,
        irtScore = irtScore,
        correctCount = correctCount,
        totalQuestions = evaluated.size,
        durationSec = state.totalElapsedSec,
        attempts = evaluated,
      )
    _latestReview.value = summary
    _activeTryout.value = null
    onFinished?.invoke()

    viewModelScope.launch {
      repository.saveTryoutRecord(
        userId = currentUserId,
        mode = state.mode,
        title = state.title,
        irtScore = irtScore,
        correctCount = correctCount,
        totalQuestions = evaluated.size,
        durationSec = state.totalElapsedSec,
      )
      // Record every answered or wrong question outcome to subtestStats & questionMastery
      evaluated.forEach { attempt ->
        if (attempt.userAnswer != null || !attempt.correct) {
          repository.recordQuestionOutcome(
            userId = currentUserId,
            questionId = attempt.question.id,
            subtestCode = attempt.question.subtestCode,
            isCorrect = attempt.correct,
            difficulty = attempt.question.irtDifficulty,
            reasonSummary =
              if (attempt.correct) "${state.mode.title}: ${attempt.question.topic} benar"
              else "${state.mode.title}: salah di ${attempt.question.topic}",
          )
        }
      }
    }
  }

  fun cancelTryout() {
    tickerJob?.cancel()
    _activeTryout.value = null
  }

  override fun onCleared() {
    super.onCleared()
    tickerJob?.cancel()
  }

  private companion object {
    const val TAG = "KognisiaVM"
  }
}
