package com.example.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Insights
import androidx.compose.material.icons.filled.LibraryBooks
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Quiz
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Spellcheck
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.AppLanguage
import com.example.data.ChapterProgress
import com.example.data.SscCurriculumRepository
import com.example.data.StudentProfile
import com.example.data.TestAttempt
import com.example.localization.stringsFor
import com.example.ui.UiState
import com.example.ui.components.LanguagePillSelector
import com.example.ui.components.MetricBadge
import com.example.ui.components.MonochromeCard
import com.example.ui.components.SectionHeader
import com.example.ui.theme.InkBlack
import com.example.ui.theme.PureWhite
import java.util.Locale

@Composable
fun HomeDashboardScreen(
    language: AppLanguage,
    profileState: UiState<StudentProfile?>,
    attemptsState: UiState<List<TestAttempt>>,
    chapterProgressState: UiState<List<ChapterProgress>>,
    onLanguageSelected: (AppLanguage) -> Unit,
    onNavigatePapers: () -> Unit,
    onNavigateStudyMaterial: () -> Unit,
    onNavigateAiChat: () -> Unit,
    onNavigateMockTests: () -> Unit,
    onNavigateEnglishHub: () -> Unit,
    onNavigateProgress: () -> Unit,
    onNavigateProfile: () -> Unit
) {
    val strings = stringsFor(language)
    val profile = (profileState as? UiState.Success)?.data
    val attempts = (attemptsState as? UiState.Success)?.data.orEmpty()
    val chapterProgress = (chapterProgressState as? UiState.Success)?.data.orEmpty()

    val completedChapters = chapterProgress.count { it.completed }
    val totalChapters = SscCurriculumRepository.totalSyllabusChapters
    val avgScore = if (attempts.isNotEmpty()) {
        String.format(Locale.US, "%.1f%%", attempts.map { it.percentage }.average())
    } else {
        "--"
    }
    val studentFirstName = profile?.displayName?.substringBefore(" ")?.ifBlank { "Scholar" } ?: "Scholar"
    val targetPct = profile?.targetPercentage ?: 95L

    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .widthIn(max = 680.dp)
                .fillMaxSize(),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Top Brand Bar
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "${strings.welcomePrefix}$studentFirstName",
                            style = MaterialTheme.typography.headlineMedium,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = strings.subtitleSsc,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Surface(
                            shape = RoundedCornerShape(999.dp),
                            color = MaterialTheme.colorScheme.primary,
                            contentColor = MaterialTheme.colorScheme.onPrimary
                        ) {
                            Text(
                                text = "$targetPct%",
                                style = MaterialTheme.typography.labelMedium,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        IconButton(
                            onClick = onNavigateProfile,
                            modifier = Modifier
                                .size(44.dp)
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.surfaceVariant)
                                .testTag("dashboard_profile_button")
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Person,
                                contentDescription = "Student Profile"
                            )
                        }
                    }
                }
            }

            // Language Switcher
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Medium / Language",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    LanguagePillSelector(
                        selected = language,
                        onSelect = onLanguageSelected
                    )
                }
            }

            // Featured AI All-Subjects Test System Hero Banner
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(MaterialTheme.shapes.large)
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.img_hero_banner),
                        contentDescription = "AI Test System Banner",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.matchParentSize()
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(
                                Brush.horizontalGradient(
                                    colors = listOf(
                                        InkBlack.copy(alpha = 0.94f),
                                        InkBlack.copy(alpha = 0.65f)
                                    )
                                )
                            )
                            .padding(20.dp)
                    ) {
                        Column {
                            Surface(
                                shape = RoundedCornerShape(6.dp),
                                color = PureWhite,
                                contentColor = InkBlack
                            ) {
                                Text(
                                    text = "POWERED BY AI",
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                )
                            }
                            Spacer(modifier = Modifier.height(10.dp))
                            Text(
                                text = strings.aiTestHeroTitle,
                                style = MaterialTheme.typography.headlineMedium,
                                color = PureWhite
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = strings.aiTestHeroDesc,
                                style = MaterialTheme.typography.bodyMedium,
                                color = PureWhite.copy(alpha = 0.85f)
                            )
                            Spacer(modifier = Modifier.height(14.dp))
                            Button(
                                onClick = onNavigateMockTests,
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = PureWhite,
                                    contentColor = InkBlack
                                ),
                                shape = MaterialTheme.shapes.small,
                                modifier = Modifier.testTag("hero_launch_ai_test_button")
                            ) {
                                Icon(Icons.Filled.Quiz, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(strings.startAiTestCta, style = MaterialTheme.typography.labelLarge)
                            }
                        }
                    }
                }
            }

            // Quick Metrics Row
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    MetricBadge(
                        label = strings.syllabusProgressLabel,
                        value = "$completedChapters / $totalChapters",
                        icon = Icons.Filled.CheckCircle,
                        modifier = Modifier.weight(1f)
                    )
                    MetricBadge(
                        label = strings.averageScoreLabel,
                        value = avgScore,
                        icon = Icons.Filled.Insights,
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            // 7 Core Dashboard Sections
            item {
                SectionHeader(title = strings.dashboardGridTitle)
            }

            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        DashboardTile(
                            title = strings.tilePreviousPapers,
                            subtitle = strings.tilePreviousPapersSub,
                            icon = Icons.Filled.Description,
                            testTag = "tile_previous_papers",
                            onClick = onNavigatePapers,
                            modifier = Modifier.weight(1f)
                        )
                        DashboardTile(
                            title = strings.tileStudyMaterial,
                            subtitle = strings.tileStudyMaterialSub,
                            icon = Icons.Filled.LibraryBooks,
                            testTag = "tile_study_material",
                            onClick = onNavigateStudyMaterial,
                            modifier = Modifier.weight(1f)
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        DashboardTile(
                            title = strings.tileAiChat,
                            subtitle = strings.tileAiChatSub,
                            icon = Icons.Filled.AutoAwesome,
                            testTag = "tile_ai_chat",
                            onClick = onNavigateAiChat,
                            inverted = true,
                            modifier = Modifier.weight(1f)
                        )
                        DashboardTile(
                            title = strings.tileMockTests,
                            subtitle = strings.tileMockTestsSub,
                            icon = Icons.Filled.Timer,
                            testTag = "tile_mock_tests",
                            onClick = onNavigateMockTests,
                            modifier = Modifier.weight(1f)
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        DashboardTile(
                            title = strings.tileEnglishHub,
                            subtitle = strings.tileEnglishHubSub,
                            icon = Icons.Filled.Spellcheck,
                            testTag = "tile_english_learning",
                            onClick = onNavigateEnglishHub,
                            modifier = Modifier.weight(1f)
                        )
                        DashboardTile(
                            title = strings.tileSubjectNotes,
                            subtitle = strings.tileSubjectNotesSub,
                            icon = Icons.AutoMirrored.Filled.MenuBook,
                            testTag = "tile_subject_notes",
                            onClick = onNavigateStudyMaterial,
                            modifier = Modifier.weight(1f)
                        )
                    }
                    DashboardTile(
                        title = strings.tileStudentProgress,
                        subtitle = "${strings.tileStudentProgressSub} • ${attempts.size} tests logged",
                        icon = Icons.Filled.School,
                        testTag = "tile_student_progress",
                        onClick = onNavigateProgress,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }

            // Recent Performance
            item {
                SectionHeader(
                    title = strings.recentTestsTitle,
                    trailing = if (attempts.isNotEmpty()) "View All" else null,
                    onTrailingClick = onNavigateProgress
                )
            }

            if (attempts.isEmpty()) {
                item {
                    MonochromeCard(onClick = onNavigateMockTests) {
                        Text(
                            text = strings.noTestsYet,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            } else {
                items(minOf(3, attempts.size)) { idx ->
                    val attempt = attempts[idx]
                    MonochromeCard(onClick = onNavigateProgress) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(attempt.subjectName, style = MaterialTheme.typography.titleSmall)
                                Text(
                                    "${attempt.scope} • ${attempt.difficulty}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = MaterialTheme.colorScheme.primary,
                                contentColor = MaterialTheme.colorScheme.onPrimary
                            ) {
                                Text(
                                    text = "${attempt.scoredMarks}/${attempt.totalMarks} (${attempt.percentage.toInt()}%)",
                                    style = MaterialTheme.typography.labelMedium,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun DashboardTile(
    title: String,
    subtitle: String,
    icon: ImageVector,
    testTag: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    inverted: Boolean = false
) {
    MonochromeCard(
        modifier = modifier.testTag(testTag),
        onClick = onClick,
        inverted = inverted
    ) {
        Surface(
            shape = RoundedCornerShape(10.dp),
            color = if (inverted) {
                MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.14f)
            } else {
                MaterialTheme.colorScheme.surfaceVariant
            },
            modifier = Modifier.size(38.dp)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = icon,
                    contentDescription = title,
                    modifier = Modifier.size(20.dp),
                    tint = if (inverted) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface
                )
            }
        }
        Spacer(modifier = Modifier.height(12.dp))
        Text(
            text = title,
            style = MaterialTheme.typography.titleSmall,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = subtitle,
            style = MaterialTheme.typography.bodySmall,
            color = if (inverted) {
                MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.8f)
            } else {
                MaterialTheme.colorScheme.onSurfaceVariant
            },
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}
