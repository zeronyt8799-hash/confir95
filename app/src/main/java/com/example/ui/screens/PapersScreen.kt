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
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.OpenInNew
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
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
import com.example.data.BoardPaper
import com.example.data.SscCurriculumRepository
import com.example.data.SscPapersRepository
import com.example.ui.components.MonochromeCard
import com.example.ui.components.MonochromeTopBar
import com.example.util.GeneratedPdfResult
import com.example.util.PdfGenerator
import kotlinx.coroutines.launch

@Composable
fun PapersScreen(
    language: AppLanguage,
    onBack: (() -> Unit)? = null
) {
    var selectedYear by remember { mutableStateOf<Int?>(null) }
    var selectedSubjectId by remember { mutableStateOf<String?>(null) }
    var openedPaper by remember { mutableStateOf<BoardPaper?>(null) }

    if (openedPaper != null) {
        BackHandler { openedPaper = null }
        PaperDetailView(
            paper = openedPaper!!,
            onBack = { openedPaper = null }
        )
        return
    }

    val filteredPapers = remember(selectedYear, selectedSubjectId) {
        SscPapersRepository.allPapers.filter { paper ->
            (selectedYear == null || paper.year == selectedYear) &&
                (selectedSubjectId == null || paper.subjectId == selectedSubjectId)
        }
    }

    Column(modifier = Modifier.fillMaxSize()) {
        MonochromeTopBar(
            title = "SSC Previous Year Papers",
            subtitle = "Maharashtra Board 2021–2025 • PDF View & Download",
            onBack = onBack
        )

        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.TopCenter
        ) {
            LazyColumn(
                modifier = Modifier
                    .widthIn(max = 680.dp)
                    .fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item {
                    Text("Filter by Year", style = MaterialTheme.typography.labelLarge)
                    Spacer(modifier = Modifier.height(6.dp))
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        item {
                            FilterChip(
                                selected = selectedYear == null,
                                onClick = { selectedYear = null },
                                label = { Text("All Years") }
                            )
                        }
                        items(SscPapersRepository.availableYears) { yr ->
                            FilterChip(
                                selected = selectedYear == yr,
                                onClick = { selectedYear = if (selectedYear == yr) null else yr },
                                label = { Text(yr.toString()) },
                                modifier = Modifier.testTag("year_chip_$yr")
                            )
                        }
                    }
                }

                item {
                    Text("Filter by Subject (All 9 SSC Subjects)", style = MaterialTheme.typography.labelLarge)
                    Spacer(modifier = Modifier.height(6.dp))
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        item {
                            FilterChip(
                                selected = selectedSubjectId == null,
                                onClick = { selectedSubjectId = null },
                                label = { Text("All Subjects") }
                            )
                        }
                        items(SscCurriculumRepository.subjects) { subj ->
                            FilterChip(
                                selected = selectedSubjectId == subj.id,
                                onClick = { selectedSubjectId = if (selectedSubjectId == subj.id) null else subj.id },
                                label = { Text(subj.localizedName(language)) }
                            )
                        }
                    }
                }

                items(filteredPapers, key = { it.id }) { paper ->
                    PaperListItem(
                        paper = paper,
                        onView = { openedPaper = paper }
                    )
                }
            }
        }
    }
}

@Composable
private fun PaperListItem(
    paper: BoardPaper,
    onView: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var isExporting by remember { mutableStateOf(false) }

    MonochromeCard(
        onClick = onView,
        modifier = Modifier.testTag("paper_card_${paper.id}")
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Surface(
                        shape = RoundedCornerShape(6.dp),
                        color = MaterialTheme.colorScheme.primary,
                        contentColor = MaterialTheme.colorScheme.onPrimary
                    ) {
                        Text(
                            text = "${paper.year}",
                            style = MaterialTheme.typography.labelSmall,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "${paper.totalMarks} Marks • ${paper.durationText}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "${paper.subjectName} — March ${paper.year}",
                    style = MaterialTheme.typography.titleMedium
                )
            }
        }
        Spacer(modifier = Modifier.height(10.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedButton(
                onClick = onView,
                modifier = Modifier.weight(1f)
            ) {
                Icon(Icons.Filled.Visibility, contentDescription = "View Paper", modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("View Paper")
            }
            Button(
                onClick = {
                    isExporting = true
                    scope.launch {
                        val res = PdfGenerator.generateBoardPaperPdf(context, paper)
                        isExporting = false
                        val dest = if (res.savedToDownloads) "Downloads/Confirm95/${res.fileName}" else res.fileName
                        Toast.makeText(context, "Saved PDF: $dest", Toast.LENGTH_LONG).show()
                        PdfGenerator.openPdfIntent(context, res.shareUri)
                    }
                },
                enabled = !isExporting,
                modifier = Modifier.weight(1f)
            ) {
                if (isExporting) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(16.dp),
                        color = MaterialTheme.colorScheme.onPrimary,
                        strokeWidth = 2.dp
                    )
                } else {
                    Icon(Icons.Filled.Download, contentDescription = "Download PDF", modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("PDF")
                }
            }
        }
    }
}

@Composable
private fun PaperDetailView(
    paper: BoardPaper,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var lastPdf by remember { mutableStateOf<GeneratedPdfResult?>(null) }
    var isGenerating by remember { mutableStateOf(false) }

    Column(modifier = Modifier.fillMaxSize()) {
        MonochromeTopBar(
            title = "${paper.subjectName} (${paper.year})",
            subtitle = "${paper.totalMarks} Marks • ${paper.durationText}",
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
                        Text(
                            text = "Maharashtra State Board SSC Question Paper",
                            style = MaterialTheme.typography.titleMedium
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        paper.boardInstructions.forEachIndexed { idx, line ->
                            Text(
                                text = "${idx + 1}. $line",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.85f)
                            )
                        }
                        Spacer(modifier = Modifier.height(12.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Button(
                                onClick = {
                                    isGenerating = true
                                    scope.launch {
                                        val res = PdfGenerator.generateBoardPaperPdf(context, paper)
                                        lastPdf = res
                                        isGenerating = false
                                        Toast.makeText(
                                            context,
                                            if (res.savedToDownloads) "Saved to Downloads/Confirm95/${res.fileName}" else "PDF ready",
                                            Toast.LENGTH_LONG
                                        ).show()
                                    }
                                },
                                enabled = !isGenerating,
                                colors = androidx.compose.material3.ButtonDefaults.buttonColors(
                                    containerColor = MaterialTheme.colorScheme.onPrimary,
                                    contentColor = MaterialTheme.colorScheme.primary
                                )
                            ) {
                                Icon(Icons.Filled.Download, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(if (isGenerating) "Creating PDF..." else "Download PDF")
                            }
                            if (lastPdf != null) {
                                OutlinedButton(
                                    onClick = { PdfGenerator.openPdfIntent(context, lastPdf!!.shareUri) }
                                ) {
                                    Icon(Icons.Filled.OpenInNew, contentDescription = "Open PDF", modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("Open")
                                }
                                OutlinedButton(
                                    onClick = { PdfGenerator.sharePdfIntent(context, lastPdf!!.shareUri, "${paper.subjectName} ${paper.year}") }
                                ) {
                                    Icon(Icons.Filled.Share, contentDescription = "Share PDF", modifier = Modifier.size(16.dp))
                                }
                            }
                        }
                    }
                }

                items(paper.sections) { section ->
                    MonochromeCard {
                        Text(section.sectionTitle, style = MaterialTheme.typography.titleMedium)
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            section.instructions,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        section.questions.forEach { q ->
                            Text(
                                text = q,
                                style = MaterialTheme.typography.bodyMedium,
                                modifier = Modifier.padding(vertical = 4.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}
