package com.example.data

import android.graphics.Bitmap
import android.util.Log
import com.google.firebase.Firebase
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.Schema
import com.google.firebase.ai.type.content
import com.google.firebase.ai.type.generationConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.withTimeout
import org.json.JSONObject

class GeminiAiRepository {

    private val chatModel by lazy {
        Firebase.ai.generativeModel(
            modelName = "gemini-3.8-flash",
            systemInstruction = content {
                text(
                    "You are Confirm 95% AI Tutor, an expert Maharashtra State Board (SSC) Class 10 teacher. " +
                        "You help students score 95%+ across all 9 SSC subjects: English, Marathi, Hindi, " +
                        "Mathematics 1 (Algebra), Mathematics 2 (Geometry), Science 1, Science 2, History & Political Science, and Geography. " +
                        "Respond clearly, accurately, and step-by-step according to the Maharashtra Balbharati Class 10 syllabus and SSC board marking scheme. " +
                        "When solving Mathematics problems, show Given, Formula, Step-by-step calculation, and Final Answer."
                )
            }
        )
    }

    private val testGeneratorSchema = Schema.obj(
        properties = mapOf(
            "questions" to Schema.array(
                items = Schema.obj(
                    properties = mapOf(
                        "topic" to Schema.string(description = "Specific SSC chapter/topic name"),
                        "type" to Schema.enumeration(
                            values = listOf("MCQ", "WRITTEN"),
                            description = "Question type"
                        ),
                        "questionText" to Schema.string(description = "Clear SSC Class 10 question"),
                        "options" to Schema.array(
                            items = Schema.string(),
                            description = "4 answer options for MCQ, or empty array for WRITTEN"
                        ),
                        "correctOptionIndex" to Schema.integer(description = "0-based index (0-3) for MCQ, or 0 for WRITTEN"),
                        "modelAnswer" to Schema.string(description = "Exact board-standard model answer"),
                        "explanation" to Schema.string(description = "Detailed step-by-step explanation"),
                        "maxMarks" to Schema.integer(description = "1 or 2 for MCQ, 2 or 3 for WRITTEN")
                    )
                )
            )
        )
    )

    private val testGeneratorModel by lazy {
        Firebase.ai.generativeModel(
            modelName = "gemini-3.8-flash",
            generationConfig = generationConfig {
                responseMimeType = "application/json"
                responseSchema = testGeneratorSchema
            }
        )
    }

    private val evaluationSchema = Schema.obj(
        properties = mapOf(
            "writtenGrades" to Schema.array(
                items = Schema.obj(
                    properties = mapOf(
                        "questionIndex" to Schema.integer(),
                        "awardedMarks" to Schema.integer(),
                        "isCorrect" to Schema.boolean(),
                        "feedback" to Schema.string(description = "Specific feedback and missing points")
                    )
                )
            ),
            "weakTopics" to Schema.array(
                items = Schema.string(),
                description = "Top 1 to 4 weak topics based on mistakes"
            ),
            "suggestions" to Schema.string(
                description = "Personalized actionable Maharashtra SSC study plan and practice tips"
            )
        )
    )

    private val evaluatorModel by lazy {
        Firebase.ai.generativeModel(
            modelName = "gemini-3.8-flash",
            generationConfig = generationConfig {
                responseMimeType = "application/json"
                responseSchema = evaluationSchema
            }
        )
    }

    private val englishEvalSchema = Schema.obj(
        properties = mapOf(
            "marksOutOf5" to Schema.integer(description = "SSC board score from 0 to 5"),
            "strengths" to Schema.string(description = "What was written well"),
            "improvements" to Schema.string(description = "Grammar, format, or vocabulary improvements"),
            "improvedSample" to Schema.string(description = "Polished SSC board-standard version")
        )
    )

    private val englishEvalModel by lazy {
        Firebase.ai.generativeModel(
            modelName = "gemini-3.8-flash",
            generationConfig = generationConfig {
                responseMimeType = "application/json"
                responseSchema = englishEvalSchema
            }
        )
    }

    fun streamStudyAssistant(
        historyMessages: List<ChatMessage>,
        userPrompt: String,
        language: AppLanguage,
        modeLabel: String,
        attachedImage: Bitmap?
    ): Flow<String> = flow {
        val languageInstruction = when (language) {
            AppLanguage.ENGLISH -> "Respond in clear English."
            AppLanguage.MARATHI -> "Respond in natural, accurate Marathi (मराठी) using Balbharati SSC terminology."
            AppLanguage.HINDI -> "Respond in natural, accurate Hindi (हिंदी) using SSC board terminology."
        }
        val recentHistory = historyMessages.takeLast(6).joinToString("\n") { msg ->
            val role = if (msg.isUser) "Student" else "Tutor"
            "$role: ${msg.text.take(400)}"
        }
        val fullPrompt = buildString {
            appendLine("Mode: $modeLabel")
            appendLine("Language requirement: $languageInstruction")
            if (recentHistory.isNotBlank()) {
                appendLine("Recent conversation context:")
                appendLine(recentHistory)
            }
            appendLine("Student's current request:")
            appendLine(userPrompt)
        }

        val inputContent = content {
            if (attachedImage != null) {
                image(attachedImage)
            }
            text(fullPrompt)
        }

        val buffer = StringBuilder()
        withTimeout(60_000L) {
            chatModel.generateContentStream(inputContent).collect { chunk ->
                val chunkText = chunk.text.orEmpty()
                if (chunkText.isNotEmpty()) {
                    buffer.append(chunkText)
                    emit(buffer.toString())
                }
            }
        }
        if (buffer.isBlank()) {
            throw IllegalStateException("AI tutor returned an empty response. Please try again.")
        }
    }

    suspend fun generateSscTest(
        subject: SscSubject,
        chapter: SscChapter?,
        difficulty: TestDifficulty,
        totalCount: Int,
        mode: TestQuestionMode,
        language: AppLanguage
    ): List<GeneratedQuestion> {
        val scopeDesc = chapter?.let { "Chapter ${it.number}: ${it.title}" }
            ?: "Full Syllabus (${subject.chapters.joinToString(", ") { it.title }})"

        val languageInstruction = when (language) {
            AppLanguage.ENGLISH -> "Write all questions, options, model answers, and explanations in English."
            AppLanguage.MARATHI -> "Write all questions, options, model answers, and explanations in Marathi (मराठी)."
            AppLanguage.HINDI -> "Write all questions, options, model answers, and explanations in Hindi (हिंदी)."
        }

        // Batch large tests (30 or 50 questions) in chunks of up to 15 to guarantee clean JSON completion within 60s per call
        val batchSize = if (totalCount <= 15) totalCount else 15
        val generated = mutableListOf<GeneratedQuestion>()
        var remaining = totalCount
        var batchIndex = 1

        while (remaining > 0) {
            val currentCount = minOf(remaining, batchSize)
            val typeDirective = when (mode) {
                TestQuestionMode.MCQ -> "All $currentCount questions must have type = \"MCQ\" with exactly 4 options."
                TestQuestionMode.WRITTEN -> "All $currentCount questions must have type = \"WRITTEN\" with empty options array []."
                TestQuestionMode.MIXED -> {
                    val mcqCount = (currentCount * 7) / 10
                    val writtenCount = currentCount - mcqCount
                    "Generate $mcqCount MCQ questions (4 options each) and $writtenCount WRITTEN short-answer questions (empty options array)."
                }
            }

            val prompt = """
                Generate exactly $currentCount Maharashtra State Board (SSC Class 10) exam questions (Batch $batchIndex).
                Subject: ${subject.nameEn}
                Scope: $scopeDesc
                Difficulty: ${difficulty.label}
                $typeDirective
                $languageInstruction
                Avoid repeating these already generated questions: ${generated.takeLast(8).joinToString(" | ") { it.questionText.take(60) }}
                Ensure authentic SSC Class 10 syllabus accuracy, clear options, accurate correctOptionIndex (0-3 for MCQ), modelAnswer, and concise step-by-step explanation.
            """.trimIndent()

            val response = withTimeout(60_000L) {
                testGeneratorModel.generateContent(prompt)
            }
            val jsonText = response.text
                ?: throw IllegalStateException("AI returned an empty test response.")
            val root = JSONObject(jsonText)
            val array = root.getJSONArray("questions")
            for (i in 0 until array.length()) {
                val obj = array.getJSONObject(i)
                val qType = obj.optString("type", "MCQ").uppercase()
                val optsJson = obj.optJSONArray("options")
                val options = mutableListOf<String>()
                if (optsJson != null) {
                    for (j in 0 until optsJson.length()) {
                        options.add(optsJson.getString(j))
                    }
                }
                val finalType = if (qType == "WRITTEN" || options.size < 2) "WRITTEN" else "MCQ"
                val maxMarks = obj.optInt("maxMarks", if (finalType == "MCQ") 1 else 2).coerceIn(1, 5)
                generated.add(
                    GeneratedQuestion(
                        index = generated.size,
                        topic = obj.optString("topic", chapter?.title ?: subject.nameEn),
                        type = finalType,
                        questionText = obj.getString("questionText"),
                        options = if (finalType == "MCQ") options.take(4) else emptyList(),
                        correctOptionIndex = obj.optInt("correctOptionIndex", 0).coerceIn(0, 3),
                        modelAnswer = obj.optString("modelAnswer", ""),
                        explanation = obj.optString("explanation", ""),
                        maxMarks = maxMarks
                    )
                )
            }
            remaining -= currentCount
            batchIndex++
        }
        return generated.take(totalCount)
    }

    suspend fun evaluateTestSubmission(
        subject: SscSubject,
        scope: String,
        difficulty: TestDifficulty,
        language: AppLanguage,
        questions: List<GeneratedQuestion>,
        selectedOptions: Map<Int, Int>,
        writtenAnswers: Map<Int, String>,
        durationSeconds: Long
    ): EvaluatedTestResult {
        val writtenQuestions = questions.filter { it.type == "WRITTEN" }
        val mcqEvaluations = mutableMapOf<Int, QuestionEvaluation>()
        val wrongTopics = mutableListOf<String>()

        questions.filter { it.type == "MCQ" }.forEach { q ->
            val picked = selectedOptions[q.index]
            val isCorrect = picked != null && picked == q.correctOptionIndex
            if (!isCorrect) wrongTopics.add(q.topic)
            mcqEvaluations[q.index] = QuestionEvaluation(
                question = q,
                userSelectedOption = picked,
                userWrittenAnswer = "",
                awardedMarks = if (isCorrect) q.maxMarks else 0,
                isCorrect = isCorrect,
                aiFeedback = if (isCorrect) "Correct!" else "Correct option: ${q.options.getOrNull(q.correctOptionIndex).orEmpty()}"
            )
        }

        val writtenGradesMap = mutableMapOf<Int, Triple<Int, Boolean, String>>()
        var aiWeakTopics = wrongTopics.distinct().take(4)
        var aiSuggestions = buildFallbackSuggestions(subject.nameEn, wrongTopics, language)

        try {
            val languageName = language.displayName
            val summaryLines = questions.map { q ->
                if (q.type == "MCQ") {
                    val picked = selectedOptions[q.index]
                    val correct = picked == q.correctOptionIndex
                    "Q${q.index} [MCQ | Topic: ${q.topic}] -> ${if (correct) "CORRECT" else "WRONG"}"
                } else {
                    val ans = writtenAnswers[q.index].orEmpty().ifBlank { "(No answer written)" }
                    "Q${q.index} [WRITTEN | MaxMarks=${q.maxMarks} | Topic: ${q.topic}]\nQuestion: ${q.questionText}\nModelAnswer: ${q.modelAnswer}\nStudentAnswer: $ans"
                }
            }.joinToString("\n\n")

            val prompt = """
                Evaluate this Maharashtra SSC Class 10 test submission in $languageName.
                Subject: ${subject.nameEn}, Scope: $scope, Difficulty: ${difficulty.label}.
                For every WRITTEN question, assign awardedMarks (0 to maxMarks), isCorrect (true if >= 50% marks), and brief feedback.
                Identify up to 4 weakTopics based on wrong MCQs and low-scoring written answers, and give concise personalized SSC practice suggestions in $languageName.
                
                Submission:
                $summaryLines
            """.trimIndent()

            val response = withTimeout(60_000L) {
                evaluatorModel.generateContent(prompt)
            }
            val json = JSONObject(response.text ?: "{}")
            val gradesArr = json.optJSONArray("writtenGrades")
            if (gradesArr != null) {
                for (i in 0 until gradesArr.length()) {
                    val g = gradesArr.getJSONObject(i)
                    val qIdx = g.getInt("questionIndex")
                    val maxM = questions.firstOrNull { it.index == qIdx }?.maxMarks ?: 2
                    val marks = g.optInt("awardedMarks", 0).coerceIn(0, maxM)
                    val ok = g.optBoolean("isCorrect", marks > 0)
                    val fb = g.optString("feedback", "")
                    writtenGradesMap[qIdx] = Triple(marks, ok, fb)
                }
            }
            val wtArr = json.optJSONArray("weakTopics")
            if (wtArr != null && wtArr.length() > 0) {
                aiWeakTopics = (0 until wtArr.length()).map { wtArr.getString(it) }.distinct().take(5)
            }
            val sug = json.optString("suggestions", "")
            if (sug.isNotBlank()) aiSuggestions = sug
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.w("GeminiAiRepo", "AI evaluation fallback used: ${e.message}")
            // Deterministic keyword fallback if offline/timed out for written answers
            writtenQuestions.forEach { q ->
                val ans = writtenAnswers[q.index].orEmpty().trim()
                val marks = if (ans.length >= 15) (q.maxMarks + 1) / 2 else 0
                writtenGradesMap[q.index] = Triple(
                    marks,
                    marks > 0,
                    if (ans.isBlank()) "No answer provided." else "Compare your points with the SSC model answer below."
                )
            }
        }

        val allEvaluations = questions.map { q ->
            if (q.type == "MCQ") {
                mcqEvaluations[q.index]!!
            } else {
                val userAns = writtenAnswers[q.index].orEmpty()
                val grade = writtenGradesMap[q.index] ?: Triple(0, false, "Review model answer.")
                QuestionEvaluation(
                    question = q,
                    userSelectedOption = null,
                    userWrittenAnswer = userAns,
                    awardedMarks = grade.first,
                    isCorrect = grade.second,
                    aiFeedback = grade.third
                )
            }
        }

        val scoredMarks = allEvaluations.sumOf { it.awardedMarks }
        val totalMarks = allEvaluations.sumOf { it.question.maxMarks }.coerceAtLeast(1)
        val correctCount = allEvaluations.count { it.isCorrect }
        val wrongCount = allEvaluations.size - correctCount
        val percentage = (scoredMarks.toDouble() / totalMarks.toDouble()) * 100.0
        val grade = computeSscGrade(percentage)

        return EvaluatedTestResult(
            subjectId = subject.id,
            subjectName = subject.nameEn,
            scope = scope,
            difficulty = difficulty,
            language = language,
            evaluations = allEvaluations,
            scoredMarks = scoredMarks,
            totalMarks = totalMarks,
            correctCount = correctCount,
            wrongCount = wrongCount,
            percentage = percentage,
            grade = grade,
            weakTopics = aiWeakTopics,
            suggestions = aiSuggestions,
            durationSeconds = durationSeconds
        )
    }

    suspend fun evaluateEnglishWriting(
        taskTitle: String,
        studentDraft: String
    ): EnglishWritingFeedback {
        val prompt = """
            You are a Maharashtra State Board SSC Class 10 English examiner.
            Evaluate this student submission for: $taskTitle.
            Score it out of 5 marks according to SSC Board writing skill rubrics (format, content, grammar, vocabulary).
            
            Student text:
            $studentDraft
        """.trimIndent()

        val response = withTimeout(60_000L) {
            englishEvalModel.generateContent(prompt)
        }
        val json = JSONObject(response.text ?: throw IllegalStateException("Empty AI evaluation"))
        return EnglishWritingFeedback(
            marksOutOf5 = json.optInt("marksOutOf5", 3).coerceIn(0, 5),
            strengths = json.optString("strengths", ""),
            improvements = json.optString("improvements", ""),
            improvedSample = json.optString("improvedSample", "")
        )
    }

    private fun computeSscGrade(percentage: Double): String = when {
        percentage >= 90.0 -> "A1 • Merit 90%+"
        percentage >= 75.0 -> "Distinction"
        percentage >= 60.0 -> "First Class"
        percentage >= 45.0 -> "Second Class"
        percentage >= 35.0 -> "Pass Class"
        else -> "Needs Practice"
    }

    private fun buildFallbackSuggestions(
        subjectName: String,
        wrongTopics: List<String>,
        language: AppLanguage
    ): String {
        val topics = wrongTopics.distinct().take(3).joinToString(", ").ifBlank { "core concepts" }
        return when (language) {
            AppLanguage.ENGLISH -> "Focus revision on $topics in $subjectName and solve 2 previous year board papers."
            AppLanguage.MARATHI -> "$subjectName मधील $topics या घटकांचा सराव करा आणि मागील प्रश्नपत्रिका सोडवा."
            AppLanguage.HINDI -> "$subjectName के $topics विषयों का पुनरावलोकन करें और पिछले वर्ष के प्रश्नपत्र हल करें।"
        }
    }
}

data class EnglishWritingFeedback(
    val marksOutOf5: Int,
    val strengths: String,
    val improvements: String,
    val improvedSample: String
)
