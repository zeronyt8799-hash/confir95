package com.example.data

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

enum class AppLanguage(val displayName: String, val nativeName: String, val code: String) {
    ENGLISH("English", "English", "EN"),
    MARATHI("Marathi", "मराठी", "MR"),
    HINDI("Hindi", "हिंदी", "HI");

    companion object {
        fun fromRaw(raw: String?): AppLanguage =
            entries.firstOrNull { it.name.equals(raw, ignoreCase = true) } ?: ENGLISH
    }
}

enum class TestDifficulty(val label: String) {
    EASY("Easy"),
    MEDIUM("Medium"),
    HARD("Hard");

    companion object {
        fun fromRaw(raw: String?): TestDifficulty =
            entries.firstOrNull { it.name.equals(raw, ignoreCase = true) } ?: MEDIUM
    }
}

enum class TestQuestionMode(val label: String) {
    MCQ("MCQ Only"),
    WRITTEN("Written Only"),
    MIXED("MCQ + Written")
}

@Keep
@IgnoreExtraProperties
data class StudentProfile(
    @DocumentId val id: String = "",
    val userId: String = "",
    val displayName: String = "",
    val email: String = "",
    val mobileNumber: String = "",
    val schoolName: String = "",
    val preferredLanguage: String = AppLanguage.ENGLISH.name,
    val targetPercentage: Long = 95L,
    val boardMedium: String = "English",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class TestAttempt(
    @DocumentId val id: String = "",
    val userId: String = "",
    val subjectId: String = "",
    val subjectName: String = "",
    val scope: String = "Full Syllabus",
    val difficulty: String = TestDifficulty.MEDIUM.name,
    val language: String = AppLanguage.ENGLISH.name,
    val questionCount: Long = 10L,
    val correctCount: Long = 0L,
    val wrongCount: Long = 0L,
    val scoredMarks: Long = 0L,
    val totalMarks: Long = 20L,
    val percentage: Double = 0.0,
    val grade: String = "Pass",
    val weakTopics: List<String> = emptyList(),
    val suggestions: String = "",
    val durationSeconds: Long = 0L,
    @ServerTimestamp val createdAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class ChapterProgress(
    @DocumentId val id: String = "",
    val userId: String = "",
    val subjectId: String = "",
    val chapterId: String = "",
    val chapterTitle: String = "",
    val completed: Boolean = false,
    val notesRead: Boolean = false,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

data class SscChapter(
    val id: String,
    val number: Int,
    val title: String,
    val titleMr: String,
    val titleHi: String,
    val weightageMarks: Int,
    val summaryNotes: List<String>,
    val keyFormulasOrPoints: List<String>,
    val importantQuestions: List<String>,
    val practiceExercises: List<String>
)

data class SscSubject(
    val id: String,
    val code: String,
    val nameEn: String,
    val nameMr: String,
    val nameHi: String,
    val totalBoardMarks: Int,
    val chapters: List<SscChapter>
) {
    fun localizedName(lang: AppLanguage): String = when (lang) {
        AppLanguage.ENGLISH -> nameEn
        AppLanguage.MARATHI -> nameMr
        AppLanguage.HINDI -> nameHi
    }
}

data class BoardPaperSection(
    val sectionTitle: String,
    val instructions: String,
    val marks: Int,
    val questions: List<String>
)

data class BoardPaper(
    val id: String,
    val subjectId: String,
    val subjectName: String,
    val year: Int,
    val totalMarks: Int,
    val durationText: String,
    val boardInstructions: List<String>,
    val sections: List<BoardPaperSection>
)

data class GeneratedQuestion(
    val index: Int,
    val topic: String,
    val type: String, // "MCQ" or "WRITTEN"
    val questionText: String,
    val options: List<String>,
    val correctOptionIndex: Int,
    val modelAnswer: String,
    val explanation: String,
    val maxMarks: Int
)

data class QuestionEvaluation(
    val question: GeneratedQuestion,
    val userSelectedOption: Int?,
    val userWrittenAnswer: String,
    val awardedMarks: Int,
    val isCorrect: Boolean,
    val aiFeedback: String
)

data class EvaluatedTestResult(
    val subjectId: String,
    val subjectName: String,
    val scope: String,
    val difficulty: TestDifficulty,
    val language: AppLanguage,
    val evaluations: List<QuestionEvaluation>,
    val scoredMarks: Int,
    val totalMarks: Int,
    val correctCount: Int,
    val wrongCount: Int,
    val percentage: Double,
    val grade: String,
    val weakTopics: List<String>,
    val suggestions: String,
    val durationSeconds: Long
)

data class ChatMessage(
    val id: String,
    val isUser: Boolean,
    val text: String,
    val imageUriString: String? = null,
    val isStreaming: Boolean = false
)

enum class EnglishCategory(val title: String, val subtitle: String) {
    GRAMMAR("English Grammar", "Parts of speech, clauses, modals & articles"),
    TENSES("Tenses", "All 12 tense structures with SSC examples"),
    VOCABULARY("Vocabulary", "Synonyms, antonyms, idioms & word power"),
    VOICE("Active & Passive Voice", "Board exam voice transformation drills"),
    SPEECH("Direct & Indirect Speech", "Reporting verbs & narration rules"),
    ESSAY("Essay Writing", "SSC scoring formats & AI essay evaluation"),
    LETTER("Letter Writing", "Formal & informal board templates + AI grader"),
    COMPREHENSION("Reading Comprehension", "Seen/unseen passages with A1–A5 Q&A"),
    SPEAKING("Speaking Practice", "Spoken English playback & fluency prompts"),
    MCQ_TEST("English MCQ Tests", "Timed SSC English grammar & prose quiz")
}
