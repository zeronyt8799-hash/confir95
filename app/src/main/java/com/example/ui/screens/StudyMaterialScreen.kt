package com.example.ui.screens

import android.widget.Toast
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.RadioButtonUnchecked
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.data.AppLanguage
import com.example.data.ChapterProgress
import com.example.data.SscChapter
import com.example.data.SscCurriculumRepository
import com.example.data.SscSubject
import com.example.ui.UiState
import com.example.ui.components.MonochromeCard
import com.example.ui.components.MonochromeTopBar
import com.example.util.PdfGenerator
import kotlinx.coroutines.launch

@Composable
fun StudyMaterialScreen(
    language: AppLanguage,
    chapterProgressState: UiState<List<ChapterProgress>>,
    onToggleChapterCompleted: (SscSubject, SscChapter, Boolean, Boolean) -> Unit,
    onMarkNotesRead: (SscSubject, SscChapter, Boolean) -> Unit,
    onAskAiForChapter: (SscSubject, SscChapter) -> Unit,
    onBack: () -> Unit
) {
    var selectedSubject by remember { mutableStateOf(SscCurriculumRepository.subjects.first()) }
    var activeChapter by remember { mutableStateOf<SscChapter?>(null) }

    val progressMap = remember(chapterProgressState) {
        (chapterProgressState as? UiState.Success)?.data.orEmpty().associateBy { it.chapterId }
    }

    if (activeChapter != null) {
        BackHandler { activeChapter = null }
        val prog = progressMap[activeChapter!!.id]
        ChapterDetailScreen(
            subject = selectedSubject,
            chapter = activeChapter!!,
            language = language,
            isCompleted = prog?.completed ?: false,
            onMarkNotesRead = { onMarkNotesRead(selectedSubject, activeChapter!!, prog?.completed ?: false) },
            onToggleCompleted = {
                onToggleChapterCompleted(
                    selectedSubject,
                    activeChapter!!,
                    prog?.completed ?: false,
                    true
                )
            },
            onAskAi = { onAskAiForChapter(selectedSubject, activeChapter!!) },
            onBack = { activeChapter = null }
        )
        return
    }

    Column(modifier = Modifier.fillMaxSize()) {
        MonochromeTopBar(
            title = "Study Material & Notes",
            subtitle = "Chapter-wise Notes, Formulas, Important Qs & PDFs",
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
                item {
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(SscCurriculumRepository.subjects) { subj ->
                            FilterChip(
                                selected = subj.id == selectedSubject.id,
                                onClick = { selectedSubject = subj },
                                label = { Text(subj.localizedName(language)) },
                                modifier = Modifier.testTag("study_subject_${subj.id}")
                            )
                        }
                    }
                }

                item {
                    val doneCount = selectedSubject.chapters.count { progressMap[it.id]?.completed == true }
                    val ratio = doneCount.toFloat() / selectedSubject.chapters.size.coerceAtLeast(1)
                    MonochromeCard(inverted = true) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(selectedSubject.localizedName(language), style = MaterialTheme.typography.titleLarge)
                                Text(
                                    "Code: ${selectedSubject.code} • ${selectedSubject.totalBoardMarks} Board Marks",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.8f)
                                )
                            }
                            Text(
                                text = "$doneCount/${selectedSubject.chapters.size}",
                                style = MaterialTheme.typography.headlineMedium
                            )
                        }
                        Spacer(modifier = Modifier.height(10.dp))
                        LinearProgressIndicator(
                            progress = { ratio },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(6.dp),
                            color = MaterialTheme.colorScheme.onPrimary,
                            trackColor = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.25f)
                        )
                    }
                }

                items(selectedSubject.chapters, key = { it.id }) { chapter ->
                    val prog = progressMap[chapter.id]
                    val completed = prog?.completed ?: false
                    val localizedTitle = when (language) {
                        AppLanguage.ENGLISH -> chapter.title
                        AppLanguage.MARATHI -> chapter.titleMr
                        AppLanguage.HINDI -> chapter.titleHi
                    }
                    MonochromeCard(
                        onClick = { activeChapter = chapter },
                        modifier = Modifier.testTag("chapter_card_${chapter.id}")
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = if (completed) Icons.Filled.CheckCircle else Icons.Filled.RadioButtonUnchecked,
                                contentDescription = if (completed) "Completed" else "Pending",
                                modifier = Modifier.size(22.dp)
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Chapter ${chapter.number} • ${chapter.weightageMarks} Marks",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Text(
                                    text = localizedTitle,
                                    style = MaterialTheme.typography.titleMedium
                                )
                            }
                            Checkbox(
                                checked = completed,
                                onCheckedChange = {
                                    onToggleChapterCompleted(
                                        selectedSubject,
                                        chapter,
                                        completed,
                                        prog?.notesRead ?: false
                                    )
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ChapterDetailScreen(
    subject: SscSubject,
    chapter: SscChapter,
    language: AppLanguage,
    isCompleted: Boolean,
    onMarkNotesRead: () -> Unit,
    onToggleCompleted: () -> Unit,
    onAskAi: () -> Unit,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var isSavingPdf by remember { mutableStateOf(false) }

    LaunchedEffect(chapter.id) {
        onMarkNotesRead()
    }

    val localizedTitle = when (language) {
        AppLanguage.ENGLISH -> chapter.title
        AppLanguage.MARATHI -> chapter.titleMr
        AppLanguage.HINDI -> chapter.titleHi
    }

    Column(modifier = Modifier.fillMaxSize()) {
        MonochromeTopBar(
            title = "Chapter ${chapter.number}",
            subtitle = subject.localizedName(language),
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
                item {
                    MonochromeCard(inverted = true) {
                        Surface(
                            shape = RoundedCornerShape(6.dp),
                            color = MaterialTheme.colorScheme.onPrimary,
                            contentColor = MaterialTheme.colorScheme.primary
                        ) {
                            Text(
                                text = "Board Weightage: ${chapter.weightageMarks} Marks",
                                style = MaterialTheme.typography.labelSmall,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(localizedTitle, style = MaterialTheme.typography.headlineMedium)
                        Spacer(modifier = Modifier.height(12.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Button(
                                onClick = {
                                    isSavingPdf = true
                                    scope.launch {
                                        val res = PdfGenerator.generateChapterNotesPdf(context, subject, chapter)
                                        isSavingPdf = false
                                        Toast.makeText(context, "Saved PDF: ${res.fileName}", Toast.LENGTH_LONG).show()
                                        PdfGenerator.openPdfIntent(context, res.shareUri)
                                    }
                                },
                                enabled = !isSavingPdf,
                                colors = androidx.compose.material3.ButtonDefaults.buttonColors(
                                    containerColor = MaterialTheme.colorScheme.onPrimary,
                                    contentColor = MaterialTheme.colorScheme.primary
                                ),
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(Icons.Filled.Download, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(if (isSavingPdf) "Saving..." else "Notes PDF")
                            }
                            OutlinedButton(
                                onClick = onAskAi,
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(Icons.Filled.AutoAwesome, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Ask AI")
                            }
                        }
                    }
                }

                item {
                    MonochromeCard {
                        Text("Chapter Summary Notes", style = MaterialTheme.typography.titleMedium)
                        Spacer(modifier = Modifier.height(8.dp))
                        chapter.summaryNotes.forEach { note ->
                            Text("• $note", style = MaterialTheme.typography.bodyMedium, modifier = Modifier.padding(vertical = 3.dp))
                        }
                    }
                }

                item {
                    MonochromeCard {
                        Text("Revision Points & Key Formulas", style = MaterialTheme.typography.titleMedium)
                        Spacer(modifier = Modifier.height(8.dp))
                        chapter.keyFormulasOrPoints.forEach { pt ->
                            Text("→ $pt", style = MaterialTheme.typography.labelMedium, modifier = Modifier.padding(vertical = 4.dp))
                        }
                    }
                }

                item {
                    MonochromeCard {
                        Text("Important SSC Board Questions", style = MaterialTheme.typography.titleMedium)
                        Spacer(modifier = Modifier.height(8.dp))
                        chapter.importantQuestions.forEachIndexed { idx, q ->
                            Text("${idx + 1}. $q", style = MaterialTheme.typography.bodyMedium, modifier = Modifier.padding(vertical = 4.dp))
                        }
                    }
                }

                item {
                    MonochromeCard {
                        Text("Practice Exercises", style = MaterialTheme.typography.titleMedium)
                        Spacer(modifier = Modifier.height(8.dp))
                        chapter.practiceExercises.forEachIndexed { idx, ex ->
                            Text("${idx + 1}. $ex", style = MaterialTheme.typography.bodyMedium, modifier = Modifier.padding(vertical = 4.dp))
                        }
                    }
                }

                item {
                    Button(
                        onClick = onToggleCompleted,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp)
                    ) {
                        Icon(
                            imageVector = if (isCompleted) Icons.Filled.CheckCircle else Icons.Filled.RadioButtonUnchecked,
                            contentDescription = null
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(if (isCompleted) "Completed (Tap to Unmark)" else "Mark Chapter as Completed")
                    }
                }
            }
        }
    }
}
