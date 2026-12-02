package com.example.ui.screens

import androidx.compose.foundation.Image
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Insights
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.AppLanguage
import com.example.data.ChapterProgress
import com.example.data.SscCurriculumRepository
import com.example.data.TestAttempt
import com.example.ui.UiState
import com.example.ui.components.ErrorBanner
import com.example.ui.components.MetricBadge
import com.example.ui.components.MonochromeCard
import com.example.ui.components.MonochromeTopBar
import java.util.Locale

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ProgressScreen(
    language: AppLanguage,
    attemptsState: UiState<List<TestAttempt>>,
    chapterProgressState: UiState<List<ChapterProgress>>,
    onDeleteAttempt: (String) -> Unit,
    onLaunchTest: () -> Unit,
    onBack: (() -> Unit)? = null
) {
    val attempts = (attemptsState as? UiState.Success)?.data.orEmpty()
    val chapterProgress = (chapterProgressState as? UiState.Success)?.data.orEmpty()
    val completedSet = chapterProgress.filter { it.completed }.map { it.chapterId }.toSet()

    val avgPercentage = if (attempts.isNotEmpty()) attempts.map { it.percentage }.average() else 0.0
    val bestScore = attempts.maxOfOrNull { it.percentage } ?: 0.0
    val weakTopicsAll = attempts.flatMap { it.weakTopics }.distinct().take(8)

    Column(modifier = Modifier.fillMaxSize()) {
        MonochromeTopBar(
            title = "Student Progress",
            subtitle = "Performance Reports, Chapters & Weak Topics",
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
                if (attemptsState is UiState.Error) {
                    item { ErrorBanner(message = attemptsState.message) }
                }

                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        MetricBadge(
                            label = "Average Score",
                            value = if (attempts.isEmpty()) "--" else String.format(Locale.US, "%.1f%%", avgPercentage),
                            icon = Icons.Filled.Insights,
                            modifier = Modifier.weight(1f)
                        )
                        MetricBadge(
                            label = "Best Score",
                            value = if (attempts.isEmpty()) "--" else String.format(Locale.US, "%.0f%%", bestScore),
                            icon = Icons.Filled.CheckCircle,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }

                // Subject-wise syllabus mastery
                item {
                    MonochromeCard {
                        Text("Subject-wise Chapter Mastery", style = MaterialTheme.typography.titleMedium)
                        Spacer(modifier = Modifier.height(10.dp))
                        SscCurriculumRepository.subjects.forEach { subj ->
                            val done = subj.chapters.count { completedSet.contains(it.id) }
                            val total = subj.chapters.size.coerceAtLeast(1)
                            val pct = done.toFloat() / total
                            Column(modifier = Modifier.padding(vertical = 4.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(subj.localizedName(language), style = MaterialTheme.typography.bodySmall)
                                    Text("$done / $total", style = MaterialTheme.typography.labelSmall)
                                }
                                Spacer(modifier = Modifier.height(4.dp))
                                LinearProgressIndicator(
                                    progress = { pct },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(6.dp)
                                )
                            }
                        }
                    }
                }

                if (weakTopicsAll.isNotEmpty()) {
                    item {
                        MonochromeCard(inverted = true) {
                            Text("Focus Areas (Weak Topics)", style = MaterialTheme.typography.titleMedium)
                            Spacer(modifier = Modifier.height(8.dp))
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                weakTopicsAll.forEach { topic ->
                                    Surface(
                                        shape = RoundedCornerShape(8.dp),
                                        color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.15f)
                                    ) {
                                        Text(
                                            text = topic,
                                            style = MaterialTheme.typography.labelSmall,
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                item {
                    Text("Test History (${attempts.size})", style = MaterialTheme.typography.titleMedium)
                }

                when {
                    attemptsState is UiState.Loading -> {
                        item {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(24.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                CircularProgressIndicator()
                            }
                        }
                    }
                    attempts.isEmpty() -> {
                        item {
                            MonochromeCard {
                                Image(
                                    painter = painterResource(id = R.drawable.img_empty_progress),
                                    contentDescription = "No test attempts yet",
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(170.dp)
                                        .clip(MaterialTheme.shapes.small)
                                )
                                Spacer(modifier = Modifier.height(12.dp))
                                Text("No Test History Yet", style = MaterialTheme.typography.titleMedium)
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    "Complete an AI Test or Mock Test to record your scores, grade, and personalized revision plan.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Spacer(modifier = Modifier.height(12.dp))
                                Button(
                                    onClick = onLaunchTest,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text("Start First Test")
                                }
                            }
                        }
                    }
                    else -> {
                        items(attempts, key = { it.id }) { attempt ->
                            MonochromeCard(modifier = Modifier.testTag("attempt_card_${attempt.id}")) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(attempt.subjectName, style = MaterialTheme.typography.titleMedium)
                                        Text(
                                            "${attempt.scope} • ${attempt.difficulty} • ${attempt.questionCount} Qs",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                        Spacer(modifier = Modifier.height(4.dp))
                                        Text(
                                            "Score: ${attempt.scoredMarks}/${attempt.totalMarks} (${String.format(Locale.US, "%.1f%%", attempt.percentage)}) • ${attempt.grade}",
                                            style = MaterialTheme.typography.labelMedium
                                        )
                                        if (attempt.suggestions.isNotBlank()) {
                                            Spacer(modifier = Modifier.height(4.dp))
                                            Text(
                                                attempt.suggestions,
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                    }
                                    IconButton(
                                        onClick = { onDeleteAttempt(attempt.id) }
                                    ) {
                                        Icon(
                                            Icons.Filled.DeleteOutline,
                                            contentDescription = "Delete test record"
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
}
