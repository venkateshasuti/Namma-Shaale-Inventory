package com.nammashaale.inventory.viewmodel

import android.content.Context
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import android.net.Uri
import android.os.Environment
import androidx.core.content.FileProvider
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.nammashaale.inventory.data.model.*
import com.nammashaale.inventory.data.repository.AssetRepository
import kotlinx.coroutines.flow.*
import java.io.File
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.*

data class ReportData(
    val totalAssets: Int = 0,
    val workingCount: Int = 0,
    val repairCount: Int = 0,
    val brokenCount: Int = 0,
    val categoryCounts: Map<String, Int> = emptyMap(),
    val issueCount: Int = 0,
    val pendingRepairCount: Int = 0
)

class ReportViewModel(private val repository: AssetRepository) : ViewModel() {

    val reportData = combine(
        repository.getAssetCount(),
        repository.getAssetCountByStatus("working"),
        repository.getAssetCountByStatus("repair"),
        repository.getAssetCountByStatus("broken"),
        repository.getAllAssets(),
        repository.getAllIssues(),
        repository.getPendingRepairRequests()
    ) { args ->
        val total = args[0] as Int
        val working = args[1] as Int
        val repair = args[2] as Int
        val broken = args[3] as Int
        val assets = args[4] as List<Asset>
        val issues = args[5] as List<IssueLog>
        val pending = args[6] as List<RepairRequest>
        ReportData(
            totalAssets = total,
            workingCount = working,
            repairCount = repair,
            brokenCount = broken,
            categoryCounts = assets.groupBy { it.category }.mapValues { it.value.size },
            issueCount = issues.size,
            pendingRepairCount = pending.size
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), ReportData())

    fun generateShareText(): String {
        val data = reportData.value
        return """
            Namma-Shaale Inventory Report
            Date: ${SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()).format(Date())}
            
            Total Assets: ${data.totalAssets}
            Working: ${data.workingCount}
            Needs Repair: ${data.repairCount}
            Broken: ${data.brokenCount}
            
            Issues Logged: ${data.issueCount}
            Pending Repairs: ${data.pendingRepairCount}
        """.trimIndent()
    }

    fun generatePdfReport(context: Context): Uri? {
        val data = reportData.value
        val pdfDocument = PdfDocument()
        val pageInfo = PdfDocument.PageInfo.Builder(595, 842, 1).create()
        val page = pdfDocument.startPage(pageInfo)
        val canvas: Canvas = page.canvas
        val paint = Paint()

        // Title
        paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        paint.textSize = 24f
        canvas.drawText("Namma-Shaale Inventory Report", 50f, 50f, paint)

        paint.textSize = 16f
        paint.typeface = Typeface.DEFAULT
        canvas.drawText("Date: ${SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()).format(Date())}", 50f, 80f, paint)

        // Stats
        var yPos = 120f
        canvas.drawText("Total Assets: ${data.totalAssets}", 50f, yPos, paint); yPos += 25f
        canvas.drawText("Working: ${data.workingCount}", 50f, yPos, paint); yPos += 25f
        canvas.drawText("Needs Repair: ${data.repairCount}", 50f, yPos, paint); yPos += 25f
        canvas.drawText("Broken: ${data.brokenCount}", 50f, yPos, paint); yPos += 40f

        // Category breakdown
        paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        canvas.drawText("Category Breakdown:", 50f, yPos, paint); yPos += 30f
        paint.typeface = Typeface.DEFAULT
        data.categoryCounts.forEach { (category, count) ->
            canvas.drawText("$category: $count", 70f, yPos, paint)
            yPos += 25f
        }

        pdfDocument.finishPage(page)

        val fileName = "NammaShaalReport_${SimpleDateFormat("MMyyyy", Locale.getDefault()).format(Date())}.pdf"
        val file = File(context.getExternalFilesDir(Environment.DIRECTORY_DOCUMENTS), fileName)

        return try {
            pdfDocument.writeTo(FileOutputStream(file))
            pdfDocument.close()
            FileProvider.getUriForFile(context, "${context.packageName}.provider", file)
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }
}
