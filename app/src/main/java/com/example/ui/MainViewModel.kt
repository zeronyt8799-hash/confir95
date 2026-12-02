package com.example.ui

import android.graphics.Bitmap
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AppLanguage
import com.example.data.ChapterProgress
import com.example.data.ChatMessage
import com.example.data.EnglishWritingFeedback
import com.example.data.EvaluatedTestResult
import com.example.data.GeminiAiRepository
import com.example.data.GeneratedQuestion
import com.example.data.SscChapter
import com.example.data.SscCurriculumRepository
import com.example.data.SscPapersRepository
import com.example.data.SscSubject
import com.example.data.StudentProfile
import com.example.data.StudentRepository
import com.example.data.TestAttempt
import com.example.data.TestDifficulty
import com.example.data.TestQuestionMode
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.util.UUID

sealed interface UiState<out T> {
    data object Loading : UiState<Nothing>
    data class Success<T>(val data: T) : UiState<T>
    data class Error(val message: String) : UiState<Nothing>
}

sealed interface AiChatStatus {
    data object Idle : AiChatStatus
    data object Streaming : AiChatStatus
    data class Error(val message: String) : AiChatStatus
}

sealed interface TestSessionState {
    data object Config : TestSessionState
    data class Generating(val subjectName: String, val count: Int) : TestSessionState
    data class InProgress(
        val subject: SscSubject,
        val scope: String,
        val difficulty: TestDifficulty,
        val language: AppLanguage,
        val questions: List<GeneratedQuestion>,
        val selectedOptions: Map<Int, Int>,
        val writtenAnswers: Map<Int, String>,
        val currentIndex: Int,
        val remainingSeconds: Int,
        val totalSeconds: Int
    ) : TestSessionState
    data object Grading : TestSessionState
    data class Completed(val result: EvaluatedTestResult, val savedToProfile: Boolean) : TestSessionState
    data class Error(val message: String) : TestSessionState
}

sealed interface EnglishFeedbackState {
    data object Idle : EnglishFeedbackState
    data object Loading : EnglishFeedbackState
    data class Success(val feedback: EnglishWritingFeedback) : EnglishFeedbackState
    data class Error(val message: String) : EnglishFeedbackState
}

class MainViewModel(
    private val repository: StudentRepository,
    private val aiRepository: GeminiAiRepository,
    val currentUserId: String
) : ViewModel() {

    private val _selectedLanguage = MutableStateFlow(AppLanguage.ENGLISH)
    val selectedLanguage: StateFlow<AppLanguage> = _selectedLanguage.asStateFlow()

    private val _actionError = MutableStateFlow<String?>(null)
    val actionError: StateFlow<String?> = _actionError.asStateFlow()

    val profileState: StateFlow<UiState<StudentProfile?>> = repository.observeStudentProfile(currentUserId)
        .map<StudentProfile?, UiState<StudentProfile?>> { profile ->
            if (profile != null) {
                _selectedLanguage.value = AppLanguage.fromRaw(profile.preferredLanguage)
            }
            UiState.Success(profile)
        }
        .catch { error ->
            val firestoreError = generateSequence(error) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>()
                .firstOrNull()
            if (firestoreError == null && error is CancellationException) throw error
            val root = firestoreError ?: error
            Log.w(TAG, "Error observing profile", root)
            emit(UiState.Error(root.localizedMessage ?: "Failed to load student profile"))
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
            initialValue = UiState.Loading
        )

    val attemptsState: StateFlow<UiState<List<TestAttempt>>> = repository.observeTestAttempts(currentUserId)
        .map<List<TestAttempt>, UiState<List<TestAttempt>>> { UiState.Success(it) }
        .catch { error ->
            val firestoreError = generateSequence(error) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>()
                .firstOrNull()
            if (firestoreError == null && error is CancellationException) throw error
            val root = firestoreError ?: error
            Log.w(TAG, "Error observing test attempts", root)
            emit(UiState.Error(root.localizedMessage ?: "Failed to load test history"))
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
            initialValue = UiState.Loading
        )

    val chapterProgressState: StateFlow<UiState<List<ChapterProgress>>> = repository.observeChapterProgress(currentUserId)
        .map<List<ChapterProgress>, UiState<List<ChapterProgress>>> { UiState.Success(it) }
        .catch { error ->
            val firestoreError = generateSequence(error) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>()
                .firstOrNull()
            if (firestoreError == null && error is CancellationException) throw error
            val root = firestoreError ?: error
            Log.w(TAG, "Error observing chapter progress", root)
            emit(UiState.Error(root.localizedMessage ?: "Failed to load chapter progress"))
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
            initialValue = UiState.Loading
        )

    private val _chatMessages = MutableStateFlow(
        listOf(
            ChatMessage(
                id = "welcome_msg",
                isUser = false,
                text = "Namaste! I am your Confirm 95% AI Study Assistant for Maharashtra SSC Class 10. Ask any doubt in English, मराठी, or हिंदी — or attach a photo of a Maths/Science question for step-by-step solutions!"
            )
        )
    )
    val chatMessages: StateFlow<List<ChatMessage>> = _chatMessages.asStateFlow()

    private val _chatStatus = MutableStateFlow<AiChatStatus>(AiChatStatus.Idle)
    val chatStatus: StateFlow<AiChatStatus> = _chatStatus.asStateFlow()

    private val _testSessionState = MutableStateFlow<TestSessionState>(TestSessionState.Config)
    val testSessionState: StateFlow<TestSessionState> = _testSessionState.asStateFlow()

    private val _englishFeedbackState = MutableStateFlow<EnglishFeedbackState>(EnglishFeedbackState.Idle)
    val englishFeedbackState: StateFlow<EnglishFeedbackState> = _englishFeedbackState.asStateFlow()

    private var timerJob: Job? = null

    init {
        viewModelScope.launch {
            val user = Firebase.auth.currentUser
            repository.ensureStudentProfile(
                userId = currentUserId,
                defaultName = user?.displayName ?: "SSC Scholar",
                defaultEmail = user?.email ?: ""
            )
        }
    }

    fun clearActionError() {
        _actionError.value = null
    }

    fun setLanguage(language: AppLanguage) {
        _selectedLanguage.value = language
        viewModelScope.launch {
            repository.updatePreferredLanguage(currentUserId, language)
        }
    }

    fun saveStudentProfile(
        displayName: String,
        mobileNumber: String,
        schoolName: String,
        preferredLanguage: AppLanguage,
        targetPercentage: Int,
        boardMedium: String,
        onComplete: (Boolean) -> Unit
    ) {
        viewModelScope.launch {
            _selectedLanguage.value = preferredLanguage
            val result = repository.updateStudentProfile(
                userId = currentUserId,
                displayName = displayName,
                mobileNumber = mobileNumber,
                schoolName = schoolName,
                preferredLanguage = preferredLanguage,
                targetPercentage = targetPercentage,
                boardMedium = boardMedium
            )
            if (result.isFailure) {
                _actionError.value = result.exceptionOrNull()?.localizedMessage ?: "Could not update profile."
            }
            onComplete(result.isSuccess)
        }
    }

    fun toggleChapterCompleted(subject: SscSubject, chapter: SscChapter, currentlyCompleted: Boolean, notesRead: Boolean) {
        viewModelScope.launch {
            val res = repository.toggleChapterProgress(
                userId = currentUserId,
                subjectId = subject.id,
                chapterId = chapter.id,
                chapterTitle = chapter.title,
                completed = !currentlyCompleted,
                notesRead = notesRead
            )
            if (res.isFailure) {
                _actionError.value = res.exceptionOrNull()?.localizedMessage ?: "Failed to save progress."
            }
        }
    }

    fun markNotesRead(subject: SscSubject, chapter: SscChapter, completed: Boolean) {
        viewModelScope.launch {
            repository.toggleChapterProgress(
                userId = currentUserId,
                subjectId = subject.id,
                chapterId = chapter.id,
                chapterTitle = chapter.title,
                completed = completed,
                notesRead = true
            )
        }
    }

    fun deleteTestAttempt(attemptId: String) {
        viewModelScope.launch {
            val res = repository.deleteTestAttempt(currentUserId, attemptId)
            if (res.isFailure) {
                _actionError.value = res.exceptionOrNull()?.localizedMessage ?: "Could not delete attempt."
            }
        }
    }

    // --- AI Study Assistant ---

    fun sendChatMessage(
        prompt: String,
        modeLabel: String,
        attachedImage: Bitmap?,
        imageUriString: String?
    ) {
        val cleanPrompt = prompt.trim()
        if (cleanPrompt.isEmpty() && attachedImage == null) return
        val effectivePrompt = cleanPrompt.ifBlank { "Please solve and explain the question shown in this image step by step." }

        val userMsg = ChatMessage(
            id = UUID.randomUUID().toString(),
            isUser = true,
            text = effectivePrompt,
            imageUriString = imageUriString
        )
        val assistantMsgId = UUID.randomUUID().toString()
        val historySnapshot = _chatMessages.value

        _chatMessages.value = historySnapshot + userMsg + ChatMessage(
            id = assistantMsgId,
            isUser = false,
            text = "",
            isStreaming = true
        )
        _chatStatus.value = AiChatStatus.Streaming

        viewModelScope.launch {
            try {
                aiRepository.streamStudyAssistant(
                    historyMessages = historySnapshot,
                    userPrompt = effectivePrompt,
                    language = _selectedLanguage.value,
                    modeLabel = modeLabel,
                    attachedImage = attachedImage
                ).collect { partial ->
                    _chatMessages.value = _chatMessages.value.map { msg ->
                        if (msg.id == assistantMsgId) msg.copy(text = partial, isStreaming = true) else msg
                    }
                }
                _chatMessages.value = _chatMessages.value.map { msg ->
                    if (msg.id == assistantMsgId) msg.copy(isStreaming = false) else msg
                }
                _chatStatus.value = AiChatStatus.Idle
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "Chat timed out", e)
                removeStreamingPlaceholder(assistantMsgId)
                _chatStatus.value = AiChatStatus.Error("AI response timed out. Please try again.")
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Chat error", e)
                removeStreamingPlaceholder(assistantMsgId)
                _chatStatus.value = AiChatStatus.Error(
                    e.localizedMessage ?: "AI tutor could not respond right now."
                )
            }
        }
    }

    private fun removeStreamingPlaceholder(assistantMsgId: String) {
        _chatMessages.value = _chatMessages.value.filterNot { it.id == assistantMsgId && it.text.isBlank() }
            .map { if (it.id == assistantMsgId) it.copy(isStreaming = false) else it }
    }

    fun clearChat() {
        _chatStatus.value = AiChatStatus.Idle
        _chatMessages.value = listOf(
            ChatMessage(
                id = "welcome_reset",
                isUser = false,
                text = "New study session started! Ask any SSC Class 10 question in English, मराठी, or हिंदी."
            )
        )
    }

    fun seedChapterChatPrompt(subjectName: String, chapterTitle: String) {
        sendChatMessage(
            prompt = "Summarize '$chapterTitle' ($subjectName) with top board exam points and 3 likely SSC questions.",
            modeLabel = "Summarize Chapter",
            attachedImage = null,
            imageUriString = null
        )
    }

    // --- AI All-Subjects Test System & Mock Tests ---

    fun startAiTest(
        subject: SscSubject,
        chapter: SscChapter?,
        difficulty: TestDifficulty,
        questionCount: Int,
        mode: TestQuestionMode,
        language: AppLanguage
    ) {
        timerJob?.cancel()
        _testSessionState.value = TestSessionState.Generating(subject.localizedName(language), questionCount)
        viewModelScope.launch {
            try {
                val questions = aiRepository.generateSscTest(
                    subject = subject,
                    chapter = chapter,
                    difficulty = difficulty,
                    totalCount = questionCount,
                    mode = mode,
                    language = language
                )
                if (questions.isEmpty()) {
                    _testSessionState.value = TestSessionState.Error("No questions were generated. Please try again.")
                    return@launch
                }
                val totalSeconds = when (mode) {
                    TestQuestionMode.MCQ -> questions.size * 60
                    TestQuestionMode.WRITTEN -> questions.size * 150
                    TestQuestionMode.MIXED -> questions.size * 90
                }.coerceAtLeast(300)

                val scopeName = chapter?.title ?: "Full Syllabus"
                _testSessionState.value = TestSessionState.InProgress(
                    subject = subject,
                    scope = scopeName,
                    difficulty = difficulty,
                    language = language,
                    questions = questions,
                    selectedOptions = emptyMap(),
                    writtenAnswers = emptyMap(),
                    currentIndex = 0,
                    remainingSeconds = totalSeconds,
                    totalSeconds = totalSeconds
                )
                startCountdownTimer()
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "AI Test generation timed out", e)
                _testSessionState.value = TestSessionState.Error("Test generation timed out. Try 10 or 20 questions or check connection.")
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "AI Test generation failed", e)
                _testSessionState.value = TestSessionState.Error(
                    e.localizedMessage ?: "Failed to generate AI test."
                )
            }
        }
    }

    fun startInstantMockTest(
        subject: SscSubject,
        language: AppLanguage,
        overrideQuestions: List<GeneratedQuestion>? = null,
        scopeTitle: String = "SSC Quick Mock"
    ) {
        timerJob?.cancel()
        val questions = overrideQuestions ?: SscPapersRepository.getQuickOfflineMockQuestions(subject)
        val totalSeconds = questions.size * 60
        _testSessionState.value = TestSessionState.InProgress(
            subject = subject,
            scope = scopeTitle,
            difficulty = TestDifficulty.MEDIUM,
            language = language,
            questions = questions,
            selectedOptions = emptyMap(),
            writtenAnswers = emptyMap(),
            currentIndex = 0,
            remainingSeconds = totalSeconds,
            totalSeconds = totalSeconds
        )
        startCountdownTimer()
    }

    private fun startCountdownTimer() {
        timerJob?.cancel()
        timerJob = viewModelScope.launch {
            while (true) {
                delay(1000L)
                val current = _testSessionState.value as? TestSessionState.InProgress ?: break
                if (current.remainingSeconds <= 1) {
                    submitCurrentTest()
                    break
                } else {
                    _testSessionState.value = current.copy(remainingSeconds = current.remainingSeconds - 1)
                }
            }
        }
    }

    fun selectMcqOption(questionIndex: Int, optionIndex: Int) {
        val current = _testSessionState.value as? TestSessionState.InProgress ?: return
        _testSessionState.value = current.copy(
            selectedOptions = current.selectedOptions + (questionIndex to optionIndex)
        )
    }

    fun updateWrittenAnswer(questionIndex: Int, text: String) {
        val current = _testSessionState.value as? TestSessionState.InProgress ?: return
        _testSessionState.value = current.copy(
            writtenAnswers = current.writtenAnswers + (questionIndex to text)
        )
    }

    fun jumpToQuestion(index: Int) {
        val current = _testSessionState.value as? TestSessionState.InProgress ?: return
        if (index in current.questions.indices) {
            _testSessionState.value = current.copy(currentIndex = index)
        }
    }

    fun submitCurrentTest() {
        val current = _testSessionState.value as? TestSessionState.InProgress ?: return
        timerJob?.cancel()
        _testSessionState.value = TestSessionState.Grading
        val elapsed = (current.totalSeconds - current.remainingSeconds).coerceAtLeast(1).toLong()

        viewModelScope.launch {
            try {
                val result = aiRepository.evaluateTestSubmission(
                    subject = current.subject,
                    scope = current.scope,
                    difficulty = current.difficulty,
                    language = current.language,
                    questions = current.questions,
                    selectedOptions = current.selectedOptions,
                    writtenAnswers = current.writtenAnswers,
                    durationSeconds = elapsed
                )
                val saveRes = repository.saveTestAttempt(currentUserId, result)
                _testSessionState.value = TestSessionState.Completed(
                    result = result,
                    savedToProfile = saveRes.isSuccess
                )
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Grading failed", e)
                _testSessionState.value = TestSessionState.Error(e.localizedMessage ?: "Failed to grade test.")
            }
        }
    }

    fun resetTestSession() {
        timerJob?.cancel()
        _testSessionState.value = TestSessionState.Config
    }

    // --- English Writing Evaluator ---

    fun evaluateEnglishWriting(taskTitle: String, draft: String) {
        if (draft.trim().length < 20) {
            _englishFeedbackState.value = EnglishFeedbackState.Error("Please write at least 20 characters for meaningful feedback.")
            return
        }
        _englishFeedbackState.value = EnglishFeedbackState.Loading
        viewModelScope.launch {
            try {
                val fb = aiRepository.evaluateEnglishWriting(taskTitle, draft)
                _englishFeedbackState.value = EnglishFeedbackState.Success(fb)
            } catch (e: TimeoutCancellationException) {
                _englishFeedbackState.value = EnglishFeedbackState.Error("Evaluation timed out. Try again.")
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _englishFeedbackState.value = EnglishFeedbackState.Error(e.localizedMessage ?: "Evaluation failed.")
            }
        }
    }

    fun resetEnglishFeedback() {
        _englishFeedbackState.value = EnglishFeedbackState.Idle
    }

    override fun onCleared() {
        super.onCleared()
        timerJob?.cancel()
    }

    private companion object {
        const val TAG = "MainViewModel"
        const val STOP_TIMEOUT_MILLIS = 5000L
    }
}
