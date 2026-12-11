package com.arsene.stockcaisse.platform

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import android.net.Uri
import android.os.Environment
import androidx.core.content.FileProvider
import com.arsene.stockcaisse.data.local.AndroidSqliteDatabase
import com.arsene.stockcaisse.data.local.LocalDatabase
import com.arsene.stockcaisse.data.model.ActionResult
import com.arsene.stockcaisse.data.model.Article
import com.arsene.stockcaisse.data.model.ArticleStockSummary
import com.arsene.stockcaisse.data.model.Sale
import com.arsene.stockcaisse.utils.ExcelReportBuilder
import com.arsene.stockcaisse.utils.Formatters
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import java.lang.ref.WeakReference
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object AndroidPlatformBridge {
    private lateinit var appContext: Context
    private var activityRef: WeakReference<Context>? = null

    private var exportLauncher: ((String) -> Unit)? = null
    private var importLauncher: (() -> Unit)? = null

    private var pendingExportJson: String? = null
    private var exportResultDeferred: CompletableDeferred<ActionResult>? = null
    private var importResultDeferred: CompletableDeferred<Result<String>>? = null

    fun initApplication(context: Context) {
        appContext = context.applicationContext
    }

    fun attachActivity(
        activity: Context,
        onLaunchCreateDocument: (suggestedName: String) -> Unit,
        onLaunchOpenDocument: () -> Unit
    ) {
        activityRef = WeakReference(activity)
        exportLauncher = onLaunchCreateDocument
        importLauncher = onLaunchOpenDocument
    }

    fun detachActivity() {
        activityRef = null
        exportLauncher = null
        importLauncher = null
    }

    fun onCreateDocumentResult(uri: Uri?) {
        val deferred = exportResultDeferred ?: return
        exportResultDeferred = null
        val json = pendingExportJson
        pendingExportJson = null
        if (uri == null || json == null) {
            deferred.complete(ActionResult(false, "Exportation annulée."))
            return
        }
        try {
            appContext.contentResolver.openOutputStream(uri)?.use { out ->
                out.write(json.toByteArray(Charsets.UTF_8))
            }
            deferred.complete(ActionResult(true, "Sauvegarde JSON enregistrée avec succès.", uri.toString()))
        } catch (e: Exception) {
            deferred.complete(ActionResult(false, "Erreur sauvegarde : ${e.message}"))
        }
    }

    fun onOpenDocumentResult(uri: Uri?) {
        val deferred = importResultDeferred ?: return
        importResultDeferred = null
        if (uri == null) {
            deferred.complete(Result.failure(IllegalStateException("Sélection de fichier annulée.")))
            return
        }
        try {
            val content = appContext.contentResolver.openInputStream(uri)?.use { input ->
                input.bufferedReader(Charsets.UTF_8).readText()
            } ?: ""
            if (content.isBlank()) {
                deferred.complete(Result.failure(IllegalArgumentException("Fichier JSON vide.")))
            } else {
                deferred.complete(Result.success(content))
            }
        } catch (e: Exception) {
            deferred.complete(Result.failure(e))
        }
    }

    suspend fun requestExportJson(jsonContent: String, suggestedFileName: String): ActionResult {
        val launcher = exportLauncher
        if (launcher != null) {
            val deferred = CompletableDeferred<ActionResult>()
            pendingExportJson = jsonContent
            exportResultDeferred = deferred
            withContext(Dispatchers.Main) {
                launcher(suggestedFileName)
            }
            return deferred.await()
        }
        return withContext(Dispatchers.IO) {
            try {
                val dir = getBackupDirectory()
                val file = File(dir, suggestedFileName)
                file.writeText(jsonContent, Charsets.UTF_8)
                ActionResult(true, "Sauvegarde enregistrée : ${file.name}", file.absolutePath)
            } catch (e: Exception) {
                ActionResult(false, "Erreur : ${e.message}")
            }
        }
    }

    suspend fun requestImportJson(): Result<String> {
        val launcher = importLauncher
        if (launcher != null) {
            val deferred = CompletableDeferred<Result<String>>()
            importResultDeferred = deferred
            withContext(Dispatchers.Main) {
                launcher()
            }
            return deferred.await()
        }
        return withContext(Dispatchers.IO) {
            val latest = getBackupDirectory()
                .listFiles { f -> f.extension.equals("json", ignoreCase = true) }
                ?.maxByOrNull { it.lastModified() }
            if (latest != null && latest.exists()) {
                Result.success(latest.readText(Charsets.UTF_8))
            } else {
                Result.failure(IllegalStateException("Aucun fichier de sauvegarde trouvé."))
            }
        }
    }

    fun context(): Context = activityRef?.get() ?: appContext

    fun applicationContext(): Context = appContext

    fun getReportsDirectory(): File {
        val base = appContext.getExternalFilesDir(Environment.DIRECTORY_DOCUMENTS) ?: appContext.filesDir
        return File(base, "Rapports_StockCaissePro").apply { mkdirs() }
    }

    fun getBackupDirectory(): File {
        val base = appContext.getExternalFilesDir(Environment.DIRECTORY_DOCUMENTS) ?: appContext.filesDir
        return File(base, "Sauvegardes_StockCaissePro").apply { mkdirs() }
    }
}

actual object PlatformServices {
    actual fun todayIsoDate(): String {
        val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.US)
        return sdf.format(Date())
    }

    actual fun currentTimeMillis(): Long = System.currentTimeMillis()

    actual fun createDatabase(): LocalDatabase {
        return AndroidSqliteDatabase(AndroidPlatformBridge.applicationContext())
    }

    actual suspend fun exportPdfReport(
        articles: List<Article>,
        sales: List<Sale>,
        summaries: List<ArticleStockSummary>,
        taux: Double,
        reportDateIso: String
    ): ActionResult = withContext(Dispatchers.IO) {
        try {
            val safeTaux = if (taux > 0) taux else 2850.0
            val document = PdfDocument()
            val pageInfo = PdfDocument.PageInfo.Builder(595, 842, 1).create()
            var page = document.startPage(pageInfo)
            var canvas = page.canvas

            val headerPaint = Paint().apply { color = Color.rgb(10, 61, 138) }
            val titlePaint = Paint().apply {
                color = Color.WHITE
                textSize = 15f
                typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            }
            val subTitlePaint = Paint().apply {
                color = Color.rgb(254, 243, 199)
                textSize = 10f
            }
            val sectionPaint = Paint().apply {
                color = Color.rgb(10, 61, 138)
                textSize = 11.5f
                typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            }
            val textPaint = Paint().apply {
                color = Color.rgb(15, 23, 42)
                textSize = 9.5f
            }
            val boldPaint = Paint().apply {
                color = Color.rgb(15, 23, 42)
                textSize = 9.5f
                typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            }

            canvas.drawRect(0f, 0f, 595f, 76f, headerPaint)
            canvas.drawText("STOCK & CAISSE PRO • BILAN OFFICIEL", 30f, 34f, titlePaint)
            canvas.drawText(
                "Date : ${Formatters.formatDateFullWithDay(reportDateIso)}   |   Taux : 1 $ = ${Formatters.formatFC(safeTaux)}",
                30f,
                56f,
                subTitlePaint
            )

            var y = 102f
            canvas.drawText("SUIVI HEBDOMADAIRE (LUNDI AU SAMEDI)", 30f, y, sectionPaint)
            y += 18f

            val weekDays = Formatters.getCurrentWeekMondayToSaturday(reportDateIso)
            weekDays.forEach { day ->
                val daySales = sales.filter { it.saleDate == day.isoDate }
                val qty = daySales.sumOf { it.quantitySold }
                val fc = daySales.sumOf { it.quantitySold * it.salePriceFC }
                val label = if (day.isSaturday) "Samedi ${day.fullDateFr} (Clôture)" else "${day.dayName} ${day.fullDateFr}"
                canvas.drawText(label, 34f, y, if (day.isSaturday) boldPaint else textPaint)
                canvas.drawText("$qty pcs", 280f, y, textPaint)
                canvas.drawText(Formatters.formatFC(fc), 360f, y, textPaint)
                canvas.drawText(Formatters.formatUSD(fc / safeTaux), 475f, y, textPaint)
                y += 16f
            }

            val totalSold = summaries.sumOf { it.totalSold }
            val totalRemaining = summaries.sumOf { it.remainingStock }
            val totalSalesFC = summaries.sumOf { it.totalSalesFC }
            val totalRemainingFC = summaries.sumOf { it.remainingValueFC }

            y += 8f
            canvas.drawText(
                "FIN SAMEDI : $totalSold pcs vendues | Recettes : ${Formatters.formatFC(totalSalesFC)} (${Formatters.formatUSD(totalSalesFC / safeTaux)})",
                30f,
                y,
                boldPaint
            )
            y += 15f
            canvas.drawText(
                "RESTE EN STOCK : $totalRemaining pcs | Valeur : ${Formatters.formatFC(totalRemainingFC)} (${Formatters.formatUSD(totalRemainingFC / safeTaux)})",
                30f,
                y,
                boldPaint
            )

            y += 28f
            canvas.drawText("MOUVEMENT DE STOCK PAR CODE", 30f, y, sectionPaint)
            y += 18f
            canvas.drawText("CODE", 30f, y, boldPaint)
            canvas.drawText("ARTICLE", 95f, y, boldPaint)
            canvas.drawText("INIT", 290f, y, boldPaint)
            canvas.drawText("VENDU", 335f, y, boldPaint)
            canvas.drawText("RESTE", 390f, y, boldPaint)
            canvas.drawText("RECETTES FC", 450f, y, boldPaint)
            y += 14f

            var pageNum = 1
            summaries.forEach { s ->
                if (y > 790f) {
                    document.finishPage(page)
                    pageNum++
                    val nextInfo = PdfDocument.PageInfo.Builder(595, 842, pageNum).create()
                    page = document.startPage(nextInfo)
                    canvas = page.canvas
                    y = 40f
                }
                val desc = if (s.description.length > 28) s.description.take(27) + "…" else s.description
                canvas.drawText(s.code, 30f, y, boldPaint)
                canvas.drawText(desc, 95f, y, textPaint)
                canvas.drawText(s.initialStock.toString(), 295f, y, textPaint)
                canvas.drawText(s.totalSold.toString(), 342f, y, textPaint)
                canvas.drawText(s.remainingStock.toString(), 395f, y, boldPaint)
                canvas.drawText(Formatters.formatFC(s.totalSalesFC), 450f, y, textPaint)
                y += 15f
            }

            document.finishPage(page)
            val file = File(AndroidPlatformBridge.getReportsDirectory(), "Bilan_StockCaisse_$reportDateIso.pdf")
            FileOutputStream(file).use { out -> document.writeTo(out) }
            document.close()

            shareOrOpenFile(file, "application/pdf", "Bilan Stock & Caisse ($reportDateIso)")
            ActionResult(true, "PDF enregistré : ${file.name}", file.absolutePath)
        } catch (e: Exception) {
            ActionResult(false, "Erreur PDF : ${e.message}")
        }
    }

    actual suspend fun exportExcelReport(
        articles: List<Article>,
        sales: List<Sale>,
        summaries: List<ArticleStockSummary>,
        taux: Double,
        reportDateIso: String
    ): ActionResult = withContext(Dispatchers.IO) {
        try {
            val html = ExcelReportBuilder.buildExcelHtml(articles, sales, summaries, taux, reportDateIso)
            val file = File(AndroidPlatformBridge.getReportsDirectory(), "Liste_Stock_Excel_$reportDateIso.xls")
            file.writeText(html, Charsets.UTF_8)
            shareOrOpenFile(file, "application/vnd.ms-excel", "Tableau Excel Stock ($reportDateIso)")
            ActionResult(true, "Excel exporté : ${file.name}", file.absolutePath)
        } catch (e: Exception) {
            ActionResult(false, "Erreur Excel : ${e.message}")
        }
    }

    actual suspend fun shareWhatsAppSummary(summaryText: String): ActionResult = withContext(Dispatchers.Main) {
        val ctx = AndroidPlatformBridge.context()
        val waIntent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_TEXT, summaryText)
            setPackage("com.whatsapp")
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        try {
            ctx.startActivity(waIntent)
            ActionResult(true, "Ouverture de WhatsApp...")
        } catch (_: ActivityNotFoundException) {
            val chooser = Intent.createChooser(
                Intent(Intent.ACTION_SEND).apply {
                    type = "text/plain"
                    putExtra(Intent.EXTRA_TEXT, summaryText)
                },
                "Partager le bilan"
            ).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            try {
                ctx.startActivity(chooser)
                ActionResult(true, "Partage ouvert.")
            } catch (e: Exception) {
                ActionResult(false, "Impossible d'ouvrir le partage : ${e.message}")
            }
        }
    }

    actual suspend fun exportBackupJsonFile(jsonContent: String, suggestedFileName: String): ActionResult {
        return AndroidPlatformBridge.requestExportJson(jsonContent, suggestedFileName)
    }

    actual suspend fun importBackupJsonFile(): Result<String> {
        return AndroidPlatformBridge.requestImportJson()
    }

    private fun shareOrOpenFile(file: File, mimeType: String, title: String) {
        val ctx = AndroidPlatformBridge.context()
        val authority = "${AndroidPlatformBridge.applicationContext().packageName}.fileprovider"
        val uri = FileProvider.getUriForFile(ctx, authority, file)
        val viewIntent = Intent(Intent.ACTION_VIEW).apply {
            setDataAndType(uri, mimeType)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        try {
            ctx.startActivity(viewIntent)
        } catch (_: Exception) {
            val sendIntent = Intent.createChooser(
                Intent(Intent.ACTION_SEND).apply {
                    type = mimeType
                    putExtra(Intent.EXTRA_STREAM, uri)
                    addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                },
                title
            ).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            runCatching { ctx.startActivity(sendIntent) }
        }
    }
}
