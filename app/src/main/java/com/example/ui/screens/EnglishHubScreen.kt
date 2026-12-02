package com.example.ui.screens

import android.speech.tts.TextToSpeech
import androidx.activity.compose.BackHandler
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Flip
import androidx.compose.material.icons.filled.Quiz
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.data.EnglishCategory
import com.example.data.EnglishLearningData
import com.example.ui.EnglishFeedbackState
import com.example.ui.components.ErrorBanner
import com.example.ui.components.MonochromeCard
import com.example.ui.components.MonochromeTopBar
import java.util.Locale

@Composable
fun EnglishHubScreen(
    feedbackState: EnglishFeedbackState,
    onEvaluateWriting: (taskTitle: String, draft: String) -> Unit,
    onResetFeedback: () -> Unit,
    onLaunchEnglishMcqTest: () -> Unit,
    onBack: () -> Unit
) {
    var selectedCategory by remember { mutableStateOf<EnglishCategory?>(null) }

    if (selectedCategory != null) {
        BackHandler {
            onResetFeedback()
            selectedCategory = null
        }
        EnglishModuleDetailScreen(
            category = selectedCategory!!,
            feedbackState = feedbackState,
            onEvaluateWriting = onEvaluateWriting,
            onLaunchEnglishMcqTest = onLaunchEnglishMcqTest,
            onBack = {
                onResetFeedback()
                selectedCategory = null
            }
        )
        return
    }

    Column(modifier = Modifier.fillMaxSize()) {
        MonochromeTopBar(
            title = "Complete English Learning",
            subtitle = "10 SSC Class 10 Mastery Modules",
            onBack = onBack
        )

        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
            LazyColumn(
                modifier = Modifier
                    .widthIn(max = 680.dp)
                    .fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(EnglishCategory.entries) { category ->
                    MonochromeCard(
                        onClick = {
                            if (category == EnglishCategory.MCQ_TEST) {
                                onLaunchEnglishMcqTest()
                            } else {
                                selectedCategory = category
                            }
                        },
                        inverted = category == EnglishCategory.MCQ_TEST,
                        modifier = Modifier.testTag("english_module_${category.name.lowercase()}")
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(category.title, style = MaterialTheme.typography.titleMedium)
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    category.subtitle,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = if (category == EnglishCategory.MCQ_TEST) {
                                        MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.8f)
                                    } else {
                                        MaterialTheme.colorScheme.onSurfaceVariant
                                    }
                                )
                            }
                            if (category == EnglishCategory.MCQ_TEST) {
                                Icon(Icons.Filled.Quiz, contentDescription = "Start English MCQ Test")
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun EnglishModuleDetailScreen(
    category: EnglishCategory,
    feedbackState: EnglishFeedbackState,
    onEvaluateWriting: (String, String) -> Unit,
    onLaunchEnglishMcqTest: () -> Unit,
    onBack: () -> Unit
) {
    Column(modifier = Modifier.fillMaxSize()) {
        MonochromeTopBar(
            title = category.title,
            subtitle = "SSC English Mastery",
            onBack = onBack
        )

        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
            LazyColumn(
                modifier = Modifier
                    .widthIn(max = 680.dp)
                    .fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                when (category) {
                    EnglishCategory.GRAMMAR -> {
                        items(EnglishLearningData.grammarLessons) { lesson ->
                            MonochromeCard {
                                Text(lesson.title, style = MaterialTheme.typography.titleMedium)
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(lesson.ruleSummary, style = MaterialTheme.typography.bodyMedium)
                                Spacer(modifier = Modifier.height(8.dp))
                                lesson.examples.forEach { ex ->
                                    Text("• $ex", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                            }
                        }
                    }
                    EnglishCategory.TENSES -> {
                        items(EnglishLearningData.tensesChart) { tense ->
                            MonochromeCard {
                                Text(tense.title, style = MaterialTheme.typography.titleMedium)
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(tense.ruleSummary, style = MaterialTheme.typography.labelMedium)
                                Spacer(modifier = Modifier.height(6.dp))
                                tense.examples.forEach { ex ->
                                    Text("Example: $ex", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                            }
                        }
                    }
                    EnglishCategory.VOCABULARY -> {
                        item {
                            VocabularyFlashcardsDeck()
                        }
                    }
                    EnglishCategory.VOICE -> {
                        items(EnglishLearningData.voiceDrills) { drill ->
                            DrillRevealCard(drill.prompt, drill.answer, drill.ruleNote)
                        }
                    }
                    EnglishCategory.SPEECH -> {
                        items(EnglishLearningData.speechDrills) { drill ->
                            DrillRevealCard(drill.prompt, drill.answer, drill.ruleNote)
                        }
                    }
                    EnglishCategory.ESSAY -> {
                        item {
                            MonochromeCard {
                                Text("SSC Board Essay Topics (5 Marks)", style = MaterialTheme.typography.titleMedium)
                                Spacer(modifier = Modifier.height(8.dp))
                                EnglishLearningData.essayTopics.forEachIndexed { i, t ->
                                    Text("${i + 1}. $t", style = MaterialTheme.typography.bodyMedium, modifier = Modifier.padding(vertical = 2.dp))
                                }
                            }
                        }
                        item {
                            AiWritingEvaluatorCard(
                                title = "SSC Essay Practice",
                                placeholder = "Write a 120–150 word essay on any topic above for AI grading out of 5 marks...",
                                feedbackState = feedbackState,
                                onEvaluate = onEvaluateWriting
                            )
                        }
                    }
                    EnglishCategory.LETTER -> {
                        items(EnglishLearningData.letterTemplates) { (kind, body) ->
                            MonochromeCard {
                                Text("$kind Template (5 Marks)", style = MaterialTheme.typography.titleMedium)
                                Spacer(modifier = Modifier.height(8.dp))
                                Text(body, style = MaterialTheme.typography.bodySmall)
                            }
                        }
                        item {
                            AiWritingEvaluatorCard(
                                title = "SSC Letter Writing Practice",
                                placeholder = "Write a formal or informal letter following block format for AI checking...",
                                feedbackState = feedbackState,
                                onEvaluate = onEvaluateWriting
                            )
                        }
                    }
                    EnglishCategory.COMPREHENSION -> {
                        items(EnglishLearningData.comprehensions) { item ->
                            MonochromeCard {
                                Text(item.title, style = MaterialTheme.typography.titleMedium)
                                Spacer(modifier = Modifier.height(8.dp))
                                Text(item.passage, style = MaterialTheme.typography.bodyMedium)
                            }
                            Spacer(modifier = Modifier.height(8.dp))
                            item.questionsAndAnswers.forEach { (q, a) ->
                                DrillRevealCard(prompt = q, answer = a, ruleNote = "SSC A1–A5 Activity")
                                Spacer(modifier = Modifier.height(8.dp))
                            }
                        }
                    }
                    EnglishCategory.SPEAKING -> {
                        item {
                            SpeakingPracticeCard()
                        }
                    }
                    EnglishCategory.MCQ_TEST -> {
                        item {
                            Button(onClick = onLaunchEnglishMcqTest, modifier = Modifier.fillMaxWidth()) {
                                Text("Start English MCQ Test")
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun VocabularyFlashcardsDeck() {
    var index by remember { mutableIntStateOf(0) }
    var flipped by remember { mutableStateOf(false) }
    val card = EnglishLearningData.vocabularyFlashcards[index]

    MonochromeCard(inverted = flipped) {
        Text(
            text = "Flashcard ${index + 1} / ${EnglishLearningData.vocabularyFlashcards.size}",
            style = MaterialTheme.typography.labelSmall
        )
        Spacer(modifier = Modifier.height(14.dp))
        Text(card.word, style = MaterialTheme.typography.displayMedium)
        Spacer(modifier = Modifier.height(8.dp))
        if (flipped) {
            Text("Meaning: ${card.meaning}", style = MaterialTheme.typography.bodyLarge)
            Spacer(modifier = Modifier.height(4.dp))
            Text("Synonyms: ${card.synonym}", style = MaterialTheme.typography.bodySmall)
            Spacer(modifier = Modifier.height(6.dp))
            Text("\"${card.exampleSentence}\"", style = MaterialTheme.typography.bodyMedium)
        } else {
            Text("Tap 'Flip Card' to reveal meaning, synonyms & sentence.", style = MaterialTheme.typography.bodyMedium)
        }
        Spacer(modifier = Modifier.height(16.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedButton(
                onClick = { flipped = !flipped },
                modifier = Modifier.weight(1f)
            ) {
                Icon(Icons.Filled.Flip, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("Flip Card")
            }
            Button(
                onClick = {
                    flipped = false
                    index = (index + 1) % EnglishLearningData.vocabularyFlashcards.size
                },
                modifier = Modifier.weight(1f)
            ) {
                Text("Next Word")
            }
        }
    }
}

@Composable
private fun DrillRevealCard(prompt: String, answer: String, ruleNote: String) {
    var showAnswer by remember { mutableStateOf(false) }
    MonochromeCard {
        Text(prompt, style = MaterialTheme.typography.titleSmall)
        Spacer(modifier = Modifier.height(8.dp))
        if (showAnswer) {
            Text("Answer: $answer", style = MaterialTheme.typography.bodyMedium)
            Spacer(modifier = Modifier.height(4.dp))
            Text(ruleNote, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        } else {
            OutlinedButton(onClick = { showAnswer = true }) {
                Icon(Icons.Filled.Visibility, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("Reveal Answer")
            }
        }
    }
}

@Composable
private fun AiWritingEvaluatorCard(
    title: String,
    placeholder: String,
    feedbackState: EnglishFeedbackState,
    onEvaluate: (String, String) -> Unit
) {
    var draft by remember { mutableStateOf("") }

    MonochromeCard {
        Text("AI Board Examiner ($title)", style = MaterialTheme.typography.titleMedium)
        Spacer(modifier = Modifier.height(8.dp))
        OutlinedTextField(
            value = draft,
            onValueChange = { draft = it },
            placeholder = { Text(placeholder) },
            modifier = Modifier
                .fillMaxWidth()
                .height(160.dp),
            shape = MaterialTheme.shapes.small
        )
        Spacer(modifier = Modifier.height(10.dp))
        Button(
            onClick = { onEvaluate(title, draft) },
            enabled = feedbackState !is EnglishFeedbackState.Loading,
            modifier = Modifier.fillMaxWidth()
        ) {
            if (feedbackState is EnglishFeedbackState.Loading) {
                CircularProgressIndicator(
                    modifier = Modifier.size(18.dp),
                    color = MaterialTheme.colorScheme.onPrimary,
                    strokeWidth = 2.dp
                )
            } else {
                Icon(Icons.Filled.AutoAwesome, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text("Check & Score (Out of 5)")
            }
        }

        when (feedbackState) {
            is EnglishFeedbackState.Error -> {
                Spacer(modifier = Modifier.height(10.dp))
                ErrorBanner(message = feedbackState.message)
            }
            is EnglishFeedbackState.Success -> {
                val fb = feedbackState.feedback
                Spacer(modifier = Modifier.height(12.dp))
                Text("SSC Score: ${fb.marksOutOf5} / 5", style = MaterialTheme.typography.titleMedium)
                Spacer(modifier = Modifier.height(4.dp))
                Text("Strengths: ${fb.strengths}", style = MaterialTheme.typography.bodySmall)
                Spacer(modifier = Modifier.height(4.dp))
                Text("Improvements: ${fb.improvements}", style = MaterialTheme.typography.bodySmall)
                Spacer(modifier = Modifier.height(6.dp))
                Text("Polished Version:\n${fb.improvedSample}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            else -> Unit
        }
    }
}

@Composable
private fun SpeakingPracticeCard() {
    val context = LocalContext.current
    var tts by remember { mutableStateOf<TextToSpeech?>(null) }
    var ttsReady by remember { mutableStateOf(false) }

    DisposableEffect(context) {
        var engine: TextToSpeech? = null
        engine = TextToSpeech(context) { status ->
            if (status == TextToSpeech.SUCCESS) {
                engine?.language = Locale.US
                ttsReady = true
            }
        }
        tts = engine
        onDispose {
            engine.stop()
            engine.shutdown()
        }
    }

    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        MonochromeCard(inverted = true) {
            Text("Pronunciation & Fluency Practice", style = MaterialTheme.typography.titleMedium)
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                "Tap the speaker icon to hear clear pronunciation, then read each sentence aloud carefully.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.85f)
            )
        }
        EnglishLearningData.speakingPrompts.forEachIndexed { idx, line ->
            MonochromeCard {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "${idx + 1}. $line",
                        style = MaterialTheme.typography.bodyMedium,
                        modifier = Modifier.weight(1f)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    IconButton(
                        onClick = {
                            if (ttsReady) {
                                tts?.speak(line, TextToSpeech.QUEUE_FLUSH, null, "speak_$idx")
                            }
                        }
                    ) {
                        Icon(Icons.AutoMirrored.Filled.VolumeUp, contentDescription = "Listen to pronunciation")
                    }
                }
            }
        }
    }
}
