package com.example.ui.screens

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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.data.AppLanguage
import com.example.data.EvaluatedTestResult
import com.example.data.SscChapter
import com.example.data.SscCurriculumRepository
import com.example.data.SscSubject
import com.example.data.TestDifficulty
import com.example.data.TestQuestionMode
import com.example.ui.TestSessionState
import com.example.ui.components.ErrorBanner
import com.example.ui.components.LanguagePillSelector
import com.example.ui.components.MonochromeCard
import com.example.ui.components.MonochromeTopBar
import com.example.ui.theme.LocalConfirmColors
import java.util.Locale

@Composable
fun AiTestScreen(
    language: AppLanguage,
    sessionState: TestSessionState,
    onLanguageSelected: (AppLanguage) -> Unit,
    onStartAiTest: (SscSubject, SscChapter?, TestDifficulty, Int, TestQuestionMode, AppLanguage) -> Unit,
    onStartInstantMock: (SscSubject, AppLanguage) -> Unit,
    onSelectMcqOption: (Int, Int) -> Unit,
    onUpdateWrittenAnswer: (Int, String) -> Unit,
    onJumpToQuestion: (Int) -> Unit,
    onSubmitTest: () -> Unit,
    onResetTest: () -> Unit,
    onBack: (() -> Unit)? = null
) {
    when (sessionState) {
        is TestSessionState.Config -> TestConfiguratorView(
            language = language,
            onLanguageSelected = onLanguageSelected,
            onStartAiTest = onStartAiTest,
            onStartInstantMock = onStartInstantMock,
            onBack = onBack
        )
        is TestSessionState.Generating -> LoadingTestView(
            title = "Generating ${sessionState.count} Questions...",
            subtitle = "Crafting Maharashtra SSC ${sessionState.subjectName} exam with AI"
        )
        is TestSessionState.InProgress -> ActiveTestView(
            state = sessionState,
            onSelectMcqOption = onSelectMcqOption,
            onUpdateWrittenAnswer = onUpdateWrittenAnswer,
            onJumpToQuestion = onJumpToQuestion,
            onSubmit = onSubmitTest,
            onExit = onResetTest
        )
        is TestSessionState.Grading -> LoadingTestView(
            title = "Grading & Analyzing Performance...",
            subtitle = "Calculating marks, SSC grade, weak topics & personalized suggestions"
        )
        is TestSessionState.Completed -> TestResultView(
            result = sessionState.result,
            savedToProfile = sessionState.savedToProfile,
            onNewTest = onResetTest
        )
        is TestSessionState.Error -> {
            Column(modifier = Modifier.fillMaxSize()) {
                MonochromeTopBar(title = "AI Test System", onBack = onResetTest)
                Column(modifier = Modifier.padding(20.dp)) {
                    ErrorBanner(message = sessionState.message)
                    Spacer(modifier = Modifier.height(16.dp))
                    Button(onClick = onResetTest, modifier = Modifier.fillMaxWidth()) {
                        Text("Back to Test Setup")
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun TestConfiguratorView(
    language: AppLanguage,
    onLanguageSelected: (AppLanguage) -> Unit,
    onStartAiTest: (SscSubject, SscChapter?, TestDifficulty, Int, TestQuestionMode, AppLanguage) -> Unit,
    onStartInstantMock: (SscSubject, AppLanguage) -> Unit,
    onBack: (() -> Unit)?
) {
    var selectedSubject by remember { mutableStateOf(SscCurriculumRepository.subjects.first()) }
    var selectedChapter by remember { mutableStateOf<SscChapter?>(null) }
    var selectedDifficulty by remember { mutableStateOf(TestDifficulty.MEDIUM) }
    var selectedCount by remember { mutableIntStateOf(10) }
    var selectedMode by remember { mutableStateOf(TestQuestionMode.MIXED) }

    Column(modifier = Modifier.fillMaxSize()) {
        MonochromeTopBar(
            title = "AI All-Subjects Test System",
            subtitle = "Maharashtra SSC Syllabus • MCQ & Written",
            onBack = onBack
        )

        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
            LazyColumn(
                modifier = Modifier
                    .widthIn(max = 680.dp)
                    .fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Test Language", style = MaterialTheme.typography.titleSmall)
                        LanguagePillSelector(selected = language, onSelect = onLanguageSelected)
                    }
                }

                item {
                    MonochromeCard {
                        Text("1. Select SSC Subject", style = MaterialTheme.typography.titleMedium)
                        Spacer(modifier = Modifier.height(8.dp))
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            SscCurriculumRepository.subjects.forEach { subj ->
                                FilterChip(
                                    selected = subj.id == selectedSubject.id,
                                    onClick = {
                                        selectedSubject = subj
                                        selectedChapter = null
                                    },
                                    label = { Text(subj.localizedName(language)) },
                                    modifier = Modifier.testTag("test_subject_${subj.id}")
                                )
                            }
                        }
                    }
                }

                item {
                    MonochromeCard {
                        Text("2. Chapter-wise or Full Syllabus", style = MaterialTheme.typography.titleMedium)
                        Spacer(modifier = Modifier.height(8.dp))
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            item {
                                FilterChip(
                                    selected = selectedChapter == null,
                                    onClick = { selectedChapter = null },
                                    label = { Text("Full Syllabus") }
                                )
                            }
                            items(selectedSubject.chapters) { ch ->
                                FilterChip(
                                    selected = selectedChapter?.id == ch.id,
                                    onClick = { selectedChapter = ch },
                                    label = { Text("Ch ${ch.number}: ${ch.title.take(22)}") }
                                )
                            }
                        }
                    }
                }

                item {
                    MonochromeCard {
                        Text("3. Difficulty & Question Count", style = MaterialTheme.typography.titleMedium)
                        Spacer(modifier = Modifier.height(8.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            TestDifficulty.entries.forEach { diff ->
                                FilterChip(
                                    selected = selectedDifficulty == diff,
                                    onClick = { selectedDifficulty = diff },
                                    label = { Text(diff.label) }
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(10.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            listOf(10, 20, 30, 50).forEach { count ->
                                FilterChip(
                                    selected = selectedCount == count,
                                    onClick = { selectedCount = count },
                                    label = { Text("$count Qs") },
                                    modifier = Modifier.testTag("test_count_$count")
                                )
                            }
                        }
                    }
                }

                item {
                    MonochromeCard {
                        Text("4. Question Format", style = MaterialTheme.typography.titleMedium)
                        Spacer(modifier = Modifier.height(8.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            TestQuestionMode.entries.forEach { mode ->
                                FilterChip(
                                    selected = selectedMode == mode,
                                    onClick = { selectedMode = mode },
                                    label = { Text(mode.label) }
                                )
                            }
                        }
                    }
                }

                item {
                    Button(
                        onClick = {
                            onStartAiTest(
                                selectedSubject,
                                selectedChapter,
                                selectedDifficulty,
                                selectedCount,
                                selectedMode,
                                language
                            )
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(54.dp)
                            .testTag("generate_ai_test_button")
                    ) {
                        Icon(Icons.Filled.AutoAwesome, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Generate & Start AI Test ($selectedCount Qs)")
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    OutlinedButton(
                        onClick = { onStartInstantMock(selectedSubject, language) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                            .testTag("start_quick_mock_button")
                    ) {
                        Icon(Icons.Filled.Timer, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Instant Offline 10-Q Mock Test")
                    }
                }
            }
        }
    }
}

@Composable
private fun LoadingTestView(title: String, subtitle: String) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            CircularProgressIndicator(modifier = Modifier.size(44.dp), strokeWidth = 3.dp)
            Spacer(modifier = Modifier.height(20.dp))
            Text(title, style = MaterialTheme.typography.headlineMedium)
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                subtitle,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun ActiveTestView(
    state: TestSessionState.InProgress,
    onSelectMcqOption: (Int, Int) -> Unit,
    onUpdateWrittenAnswer: (Int, String) -> Unit,
    onJumpToQuestion: (Int) -> Unit,
    onSubmit: () -> Unit,
    onExit: () -> Unit
) {
    val question = state.questions[state.currentIndex]
    val mins = state.remainingSeconds / 60
    val secs = state.remainingSeconds % 60
    val timerText = String.format(Locale.US, "%02d:%02d", mins, secs)
    val hairline = LocalConfirmColors.current.hairline

    Column(modifier = Modifier.fillMaxSize()) {
        MonochromeTopBar(
            title = state.subject.localizedName(state.language),
            subtitle = "${state.scope} • ${state.currentIndex + 1}/${state.questions.size}",
            onBack = onExit,
            actions = {
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary,
                    modifier = Modifier.padding(end = 12.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Filled.Timer, contentDescription = "Timer", modifier = Modifier.size(14.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(timerText, style = MaterialTheme.typography.labelMedium)
                    }
                }
            }
        )

        LinearProgressIndicator(
            progress = { (state.currentIndex + 1).toFloat() / state.questions.size.coerceAtLeast(1) },
            modifier = Modifier
                .fillMaxWidth()
                .height(4.dp)
        )

        Box(modifier = Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.TopCenter) {
            LazyColumn(
                modifier = Modifier
                    .widthIn(max = 680.dp)
                    .fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Question Navigator Strip
                item {
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(state.questions.indices.toList()) { idx ->
                            val isCurrent = idx == state.currentIndex
                            val isAnswered = state.selectedOptions.containsKey(idx) ||
                                !state.writtenAnswers[idx].isNullOrBlank()
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = when {
                                    isCurrent -> MaterialTheme.colorScheme.primary
                                    isAnswered -> MaterialTheme.colorScheme.secondaryContainer
                                    else -> MaterialTheme.colorScheme.surface
                                },
                                contentColor = if (isCurrent) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface,
                                border = BorderStroke(1.dp, hairline),
                                modifier = Modifier
                                    .size(36.dp)
                                    .clip(RoundedCornerShape(8.dp))
                                    .clickable { onJumpToQuestion(idx) }
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Text("${idx + 1}", style = MaterialTheme.typography.labelMedium)
                                }
                            }
                        }
                    }
                }

                item {
                    MonochromeCard {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "Q.${state.currentIndex + 1} • ${question.topic}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                text = "${question.maxMarks} Marks • ${question.type}",
                                style = MaterialTheme.typography.labelSmall
                            )
                        }
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(question.questionText, style = MaterialTheme.typography.titleMedium)
                    }
                }

                if (question.type == "MCQ") {
                    items(question.options.indices.toList()) { optIdx ->
                        val isSelected = state.selectedOptions[question.index] == optIdx
                        MonochromeCard(
                            inverted = isSelected,
                            onClick = { onSelectMcqOption(question.index, optIdx) },
                            modifier = Modifier.fillMaxWidth().testTag("mcq_option_$optIdx")
                        ) {
                            Text(
                                text = "${('A' + optIdx)}. ${question.options[optIdx]}",
                                style = MaterialTheme.typography.bodyLarge
                            )
                        }
                    }
                } else {
                    item {
                        val writtenText = state.writtenAnswers[question.index].orEmpty()
                        OutlinedTextField(
                            value = writtenText,
                            onValueChange = { onUpdateWrittenAnswer(question.index, it) },
                            label = { Text("Write your SSC answer (${question.maxMarks} Marks)") },
                            placeholder = { Text("Write clear points / steps...") },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(180.dp)
                                .testTag("written_answer_input"),
                            shape = MaterialTheme.shapes.medium
                        )
                    }
                }
            }
        }

        Surface(border = BorderStroke(1.dp, hairline)) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(14.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedButton(
                    onClick = { onJumpToQuestion(state.currentIndex - 1) },
                    enabled = state.currentIndex > 0,
                    modifier = Modifier.weight(1f)
                ) {
                    Text("Previous")
                }
                if (state.currentIndex < state.questions.lastIndex) {
                    Button(
                        onClick = { onJumpToQuestion(state.currentIndex + 1) },
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("Next")
                    }
                } else {
                    Button(
                        onClick = onSubmit,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("submit_test_button")
                    ) {
                        Text("Submit Test")
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun TestResultView(
    result: EvaluatedTestResult,
    savedToProfile: Boolean,
    onNewTest: () -> Unit
) {
    val colors = LocalConfirmColors.current
    Column(modifier = Modifier.fillMaxSize()) {
        MonochromeTopBar(
            title = "Test Result & Analysis",
            subtitle = "${result.subjectName} • ${result.scope}",
            onBack = onNewTest
        )

        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
            LazyColumn(
                modifier = Modifier
                    .widthIn(max = 680.dp)
                    .fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item {
                    MonochromeCard(inverted = true) {
                        Text(
                            text = if (savedToProfile) "Saved to Student Profile" else "Result Summary",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.75f)
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "${result.scoredMarks} / ${result.totalMarks} Marks (${String.format(Locale.US, "%.1f%%", result.percentage)})",
                            style = MaterialTheme.typography.displayMedium
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Grade: ${result.grade}",
                            style = MaterialTheme.typography.titleMedium
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                            Text("Correct: ${result.correctCount}", style = MaterialTheme.typography.labelLarge)
                            Text("Wrong: ${result.wrongCount}", style = MaterialTheme.typography.labelLarge)
                            Text("Time: ${result.durationSeconds / 60}m ${result.durationSeconds % 60}s", style = MaterialTheme.typography.labelLarge)
                        }
                    }
                }

                item {
                    MonochromeCard {
                        Text("Weak Topics & Practice Suggestions", style = MaterialTheme.typography.titleMedium)
                        Spacer(modifier = Modifier.height(8.dp))
                        if (result.weakTopics.isNotEmpty()) {
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                result.weakTopics.forEach { topic ->
                                    Surface(
                                        shape = RoundedCornerShape(8.dp),
                                        color = MaterialTheme.colorScheme.surfaceVariant
                                    ) {
                                        Text(
                                            text = topic,
                                            style = MaterialTheme.typography.labelSmall,
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                                        )
                                    }
                                }
                            }
                            Spacer(modifier = Modifier.height(10.dp))
                        }
                        Text(result.suggestions, style = MaterialTheme.typography.bodyMedium)
                    }
                }

                item {
                    Text("Detailed Explanations", style = MaterialTheme.typography.titleMedium)
                }

                items(result.evaluations) { eval ->
                    MonochromeCard {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = if (eval.isCorrect) Icons.Filled.CheckCircle else Icons.Filled.Close,
                                contentDescription = if (eval.isCorrect) "Correct" else "Incorrect",
                                tint = if (eval.isCorrect) colors.success else colors.error,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "Q.${eval.question.index + 1} (${eval.awardedMarks}/${eval.question.maxMarks} Marks)",
                                style = MaterialTheme.typography.labelLarge
                            )
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(eval.question.questionText, style = MaterialTheme.typography.titleSmall)
                        Spacer(modifier = Modifier.height(6.dp))
                        if (eval.question.type == "MCQ") {
                            val pickedStr = eval.userSelectedOption?.let { eval.question.options.getOrNull(it) } ?: "Not answered"
                            val correctStr = eval.question.options.getOrNull(eval.question.correctOptionIndex).orEmpty()
                            Text("Your Answer: $pickedStr", style = MaterialTheme.typography.bodySmall)
                            Text("Correct Answer: $correctStr", style = MaterialTheme.typography.bodySmall, color = colors.success)
                        } else {
                            Text("Your Answer: ${eval.userWrittenAnswer.ifBlank { "(Blank)" }}", style = MaterialTheme.typography.bodySmall)
                            Text("Model Answer: ${eval.question.modelAnswer}", style = MaterialTheme.typography.bodySmall, color = colors.success)
                            Text("AI Feedback: ${eval.aiFeedback}", style = MaterialTheme.typography.bodySmall)
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Explanation: ${eval.question.explanation}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                item {
                    Button(
                        onClick = onNewTest,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp)
                    ) {
                        Text("Take Another Test")
                    }
                }
            }
        }
    }
}
