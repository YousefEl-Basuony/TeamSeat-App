package com.stackmates.teamseat.core.utils

import android.content.ContentValues
import android.content.Context
import android.graphics.Paint
import android.graphics.pdf.PdfDocument
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import com.stackmates.teamseat.core.model.Seat
import com.stackmates.teamseat.core.model.SeatStatus
import com.stackmates.teamseat.core.model.Team
import java.io.File
import java.io.FileOutputStream

data class ExportedPdfResult(
    val fileName: String,
    val contentUri: Uri?,
    val cacheFile: File
)

/**
 * أداة توليد كشف التيم الرسمي كملف PDF (Native Android PdfDocument)
 * يحفظ نسخة في مجلد التنزيلات (Downloads/TeamSeat) لسهولة الوصول والمشاركة.
 */
object PdfExporter {

    fun exportTeamSheetPdf(
        context: Context,
        team: Team,
        seats: List<Seat>
    ): Result<File> = exportTeamSheetWithUri(context, team, seats).map { it.cacheFile }

    fun exportTeamSheetWithUri(
        context: Context,
        team: Team,
        seats: List<Seat>
    ): Result<ExportedPdfResult> = runCatching {
        val document = PdfDocument()
        val pageInfo = PdfDocument.PageInfo.Builder(595, 842, 1).create()
        val page = document.startPage(pageInfo)
        val canvas = page.canvas

        val titlePaint = Paint().apply {
            textSize = 20f
            isFakeBoldText = true
        }
        val bodyPaint = Paint().apply {
            textSize = 14f
        }

        var y = 60f
        canvas.drawText("كشف اعتماد تيم المشروع: ${team.projectName}", 50f, y, titlePaint)
        y += 35f
        canvas.drawText("الفئة / المادة: ${team.category}", 50f, y, bodyPaint)
        y += 25f
        canvas.drawText("المشرف الأكاديمي: ${team.supervisorDoctor}", 50f, y, bodyPaint)
        y += 25f
        canvas.drawText("المعيدة المسؤولة: ${team.teachingAssistant}", 50f, y, bodyPaint)
        y += 25f
        val joinedSeats = seats.filter { seat ->
            seat.status == SeatStatus.BOOKED ||
                seat.seatNumber == 1 ||
                (!seat.applicantId.isNullOrBlank() && seat.applicantId == team.leaderId)
        }
        val lockText = when {
            team.isLocked -> "مقفول ومعتمد 🔒"
            joinedSeats.size >= team.totalSeats -> "مكتمل العدد ✓"
            else -> "قيد التشكيل (${joinedSeats.size} من ${team.totalSeats} أعضاء)"
        }
        canvas.drawText("حالة التيم: $lockText", 50f, y, bodyPaint)
        y += 35f
        canvas.drawText("قائد التيم: ${team.leaderName}", 50f, y, titlePaint)
        y += 35f

        joinedSeats.forEachIndexed { index, seat ->
            val memberName = when {
                seat.seatNumber == 1 || seat.applicantId == team.leaderId ->
                    seat.applicantName?.takeIf { it.isNotBlank() } ?: team.leaderName
                else -> seat.applicantName?.takeIf { it.isNotBlank() } ?: "عضو معتمد"
            }
            canvas.drawText(
                "${index + 1}. $memberName — [${seat.roleRequired}]",
                50f,
                y,
                bodyPaint
            )
            y += 26f
        }

        document.finishPage(page)

        val safeName = team.projectName
            .replace(Regex("[^a-zA-Z0-9\\u0600-\\u06FF_-]+"), "_")
            .trim('_')
            .ifBlank { team.teamId }
        val fileName = "TeamSheet_${safeName}_${System.currentTimeMillis() % 10000}.pdf"

        val cacheFile = File(context.cacheDir, fileName)
        FileOutputStream(cacheFile).use { out ->
            document.writeTo(out)
        }

        var savedUri: Uri? = null
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            val values = ContentValues().apply {
                put(MediaStore.Downloads.DISPLAY_NAME, fileName)
                put(MediaStore.Downloads.MIME_TYPE, "application/pdf")
                put(MediaStore.Downloads.RELATIVE_PATH, "${Environment.DIRECTORY_DOWNLOADS}/TeamSeat")
                put(MediaStore.Downloads.IS_PENDING, 1)
            }
            val resolver = context.contentResolver
            val uri = resolver.insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, values)
            if (uri != null) {
                runCatching {
                    resolver.openOutputStream(uri)?.use { out ->
                        document.writeTo(out)
                    }
                    values.clear()
                    values.put(MediaStore.Downloads.IS_PENDING, 0)
                    resolver.update(uri, values, null, null)
                    savedUri = uri
                }
            }
        } else {
            runCatching {
                val downloadsDir = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS)
                val targetDir = File(downloadsDir, "TeamSeat").apply { mkdirs() }
                val targetFile = File(targetDir, fileName)
                FileOutputStream(targetFile).use { out ->
                    document.writeTo(out)
                }
                savedUri = Uri.fromFile(targetFile)
            }
        }

        document.close()
        ExportedPdfResult(
            fileName = fileName,
            contentUri = savedUri,
            cacheFile = cacheFile
        )
    }
}
