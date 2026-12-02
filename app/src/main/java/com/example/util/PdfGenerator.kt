package com.example.util

import android.content.ContentValues
import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import android.text.Layout
import android.text.StaticLayout
import android.text.TextPaint
import androidx.core.content.FileProvider
import com.example.data.BoardPaper
import com.example.data.SscChapter
import com.example.data.SscSubject
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream

data class GeneratedPdfResult(
    val fileName: String,
    val shareUri: Uri,
    val savedToDownloads: Boolean
)

object PdfGenerator {

    private const val PAGE_WIDTH = 595 // A4 width in PostScript points
    private const val PAGE_HEIGHT = 842 // A4 height in PostScript points
    private const val MARGIN = 44f
    private const val CONTENT_WIDTH = 507

    suspend fun generateBoardPaperPdf(context: Context, paper: BoardPaper): GeneratedPdfResult =
        withContext(Dispatchers.IO) {
            val lines = buildList {
                add(PdfBlock("CONFIRM 95% • MAHARASHTRA STATE BOARD (SSC CLASS 10)", isTitle = true))
                add(PdfBlock("${paper.subjectName.uppercase()} — PREVIOUS YEAR PAPER (${paper.year})", isSubtitle = true))
                add(PdfBlock("Time: ${paper.durationText}    |    Maximum Marks: ${paper.totalMarks}", isMeta = true))
                add(PdfBlock("General Instructions:", isHeading = true))
                paper.boardInstructions.forEachIndexed { idx, inst ->
                    add(PdfBlock("${idx + 1}. $inst"))
                }
                paper.sections.forEach { section ->
                    add(PdfBlock(section.sectionTitle, isHeading = true))
                    add(PdfBlock(section.instructions, isMeta = true))
                    section.questions.forEach { q ->
                        add(PdfBlock(q))
                    }
                }
            }
            val safeName = "Confirm95_${paper.subjectId}_${paper.year}.pdf"
            writePdf(context, safeName, lines)
        }

    suspend fun generateChapterNotesPdf(
        context: Context,
        subject: SscSubject,
        chapter: SscChapter
    ): GeneratedPdfResult = withContext(Dispatchers.IO) {
        val lines = buildList {
            add(PdfBlock("CONFIRM 95% • SSC CLASS 10 STUDY MATERIAL", isTitle = true))
            add(PdfBlock("${subject.nameEn} — Chapter ${chapter.number}: ${chapter.title}", isSubtitle = true))
            add(PdfBlock("Board Weightage: ${chapter.weightageMarks} Marks | Subject Code: ${subject.code}", isMeta = true))
            add(PdfBlock("1. Chapter Summary Notes", isHeading = true))
            chapter.summaryNotes.forEach { add(PdfBlock("• $it")) }
            add(PdfBlock("2. Key Formulas & Scoring Points", isHeading = true))
            chapter.keyFormulasOrPoints.forEach { add(PdfBlock("• $it")) }
            add(PdfBlock("3. Important Board Exam Questions", isHeading = true))
            chapter.importantQuestions.forEachIndexed { idx, q -> add(PdfBlock("${idx + 1}. $q")) }
            add(PdfBlock("4. Practice Exercises", isHeading = true))
            chapter.practiceExercises.forEachIndexed { idx, ex -> add(PdfBlock("${idx + 1}. $ex")) }
        }
        val safeName = "Confirm95_${subject.id}_Ch${chapter.number}_Notes.pdf"
        writePdf(context, safeName, lines)
    }

    private fun writePdf(
        context: Context,
        fileName: String,
        blocks: List<PdfBlock>
    ): GeneratedPdfResult {
        val pdfDocument = PdfDocument()
        val linePaint = Paint().apply {
            color = Color.DKGRAY
            strokeWidth = 1f
        }

        var pageNumber = 1
        var page = pdfDocument.startPage(PdfDocument.PageInfo.Builder(PAGE_WIDTH, PAGE_HEIGHT, pageNumber).create())
        var canvas = page.canvas
        var y = MARGIN

        fun nextPage() {
            // Draw footer
            val footerPaint = TextPaint().apply {
                color = Color.GRAY
                textSize = 9f
            }
            canvas.drawText("Confirm 95% • Maharashtra SSC Class 10 • Page $pageNumber", MARGIN, PAGE_HEIGHT - 22f, footerPaint)
            pdfDocument.finishPage(page)
            pageNumber++
            page = pdfDocument.startPage(PdfDocument.PageInfo.Builder(PAGE_WIDTH, PAGE_HEIGHT, pageNumber).create())
            canvas = page.canvas
            y = MARGIN
        }

        for (block in blocks) {
            val paint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
                color = when {
                    block.isMeta -> Color.rgb(85, 85, 85)
                    else -> Color.rgb(15, 15, 15)
                }
                textSize = when {
                    block.isTitle -> 13f
                    block.isSubtitle -> 15f
                    block.isHeading -> 12.5f
                    block.isMeta -> 10f
                    else -> 11f
                }
                typeface = when {
                    block.isTitle || block.isSubtitle || block.isHeading -> Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
                    else -> Typeface.DEFAULT
                }
            }

            val layout = StaticLayout.Builder.obtain(block.text, 0, block.text.length, paint, CONTENT_WIDTH)
                .setAlignment(Layout.Alignment.ALIGN_NORMAL)
                .setLineSpacing(2f, 1.15f)
                .build()

            val extraSpacing = when {
                block.isTitle -> 8f
                block.isSubtitle -> 10f
                block.isHeading -> 12f
                else -> 6f
            }

            if (y + layout.height + extraSpacing > PAGE_HEIGHT - MARGIN - 20f) {
                nextPage()
            }

            if (block.isHeading) {
                y += 6f
                canvas.drawLine(MARGIN, y, PAGE_WIDTH - MARGIN, y, linePaint)
                y += 8f
            }

            canvas.save()
            canvas.translate(MARGIN, y)
            layout.draw(canvas)
            canvas.restore()
            y += layout.height + extraSpacing
        }

        val footerPaint = TextPaint().apply {
            color = Color.GRAY
            textSize = 9f
        }
        canvas.drawText("Confirm 95% • Maharashtra SSC Class 10 • Page $pageNumber", MARGIN, PAGE_HEIGHT - 22f, footerPaint)
        pdfDocument.finishPage(page)

        // Save internal FileProvider copy for instant viewing/sharing
        val pdfDir = File(context.filesDir, "pdfs").apply { mkdirs() }
        val internalFile = File(pdfDir, fileName)
        FileOutputStream(internalFile).use { out ->
            pdfDocument.writeTo(out)
        }

        // Also save to MediaStore.Downloads on API 29+ (zero permissions required)
        var savedToDownloads = false
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            try {
                val values = ContentValues().apply {
                    put(MediaStore.Downloads.DISPLAY_NAME, fileName)
                    put(MediaStore.Downloads.MIME_TYPE, "application/pdf")
                    put(MediaStore.Downloads.RELATIVE_PATH, "${Environment.DIRECTORY_DOWNLOADS}/Confirm95")
                }
                val resolver = context.contentResolver
                val downloadUri = resolver.insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, values)
                if (downloadUri != null) {
                    resolver.openOutputStream(downloadUri)?.use { out ->
                        internalFile.inputStream().use { input -> input.copyTo(out) }
                    }
                    savedToDownloads = true
                }
            } catch (_: Exception) {
                savedToDownloads = false
            }
        }

        pdfDocument.close()
        val shareUri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", internalFile)
        return GeneratedPdfResult(fileName, shareUri, savedToDownloads)
    }

    fun openPdfIntent(context: Context, uri: Uri): Boolean {
        val viewIntent = Intent(Intent.ACTION_VIEW).apply {
            setDataAndType(uri, "application/pdf")
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        return try {
            context.startActivity(Intent.createChooser(viewIntent, "Open SSC PDF"))
            true
        } catch (_: Exception) {
            false
        }
    }

    fun sharePdfIntent(context: Context, uri: Uri, title: String) {
        val shareIntent = Intent(Intent.ACTION_SEND).apply {
            type = "application/pdf"
            putExtra(Intent.EXTRA_STREAM, uri)
            putExtra(Intent.EXTRA_SUBJECT, title)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        context.startActivity(Intent.createChooser(shareIntent, "Share SSC PDF"))
    }

    private data class PdfBlock(
        val text: String,
        val isTitle: Boolean = false,
        val isSubtitle: Boolean = false,
        val isHeading: Boolean = false,
        val isMeta: Boolean = false
    )
}
