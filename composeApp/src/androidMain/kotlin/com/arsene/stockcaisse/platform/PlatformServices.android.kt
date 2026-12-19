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
            val pageW = 842
            val pageH = 595
            val marginX = 28f
            val tableW = pageW - marginX * 2f

            // 8 columns summing to 786 pt
            val colWidths = floatArrayOf(82f, 44f, 178f, 64f, 52f, 70f, 148f, 148f)
            val colLabels = arrayOf(
                "CODE PRODUIT", "DÉBUT", "ARRIVAGES (DATES & QTÉ)",
                "TOTAL ENTRÉ", "VENDU", "CLÔTURE (RESTE)",
                "ARGENT VENDU (FC / USD)", "VALEUR RESTE (FC / USD)"
            )
            val colXs = FloatArray(colWidths.size)
            var curX = marginX
            for (i in colWidths.indices) {
                colXs[i] = curX
                curX += colWidths[i]
            }

            val document = PdfDocument()
            var pageNum = 1
            var page = document.startPage(PdfDocument.PageInfo.Builder(pageW, pageH, pageNum).create())
            var canvas = page.canvas

            val whiteBg = Paint().apply { color = Color.WHITE }
            val fillLight = Paint().apply { color = Color.rgb(248, 250, 252) }
            val fillHeader = Paint().apply { color = Color.rgb(241, 245, 249) }
            val fillReste = Paint().apply { color = Color.rgb(239, 246, 255) }
            val fillFooter = Paint().apply { color = Color.rgb(226, 232, 240) }
            val fillAmber = Paint().apply { color = Color.rgb(254, 243, 199) }
            val strokeSlate = Paint().apply {
                color = Color.rgb(203, 213, 225)
                style = Paint.Style.STROKE
                strokeWidth = 0.7f
            }
            val strokeGold = Paint().apply {
                color = Color.rgb(245, 158, 11)
                strokeWidth = 2.2f
            }
            val titlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.rgb(10, 61, 138)
                textSize = 15f
                typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            }
            val subPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.rgb(71, 85, 105)
                textSize = 8.5f
            }
            val headTextPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.rgb(15, 23, 42)
                textSize = 7.4f
                typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            }
            val cellPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.rgb(30, 41, 59)
                textSize = 7.6f
            }
            val boldBluePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.rgb(10, 61, 138)
                textSize = 7.8f
                typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            }
            val boldGreenPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.rgb(21, 128, 61)
                textSize = 7.6f
                typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            }
            val boldInkPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.rgb(15, 23, 42)
                textSize = 7.8f
                typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            }
            val amberTextPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.rgb(146, 64, 14)
                textSize = 8f
                typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            }

            fun drawHeaderAndMeta() {
                canvas.drawRect(0f, 0f, pageW.toFloat(), pageH.toFloat(), whiteBg)
                canvas.drawText("MOUVEMENT DE STOCK BOUTIQUE PRO - LUBUMBASHI", marginX, 34f, titlePaint)
                canvas.drawText(
                    "RAPPORT OFFICIEL DE GESTION DE STOCK & CLÔTURE HEBDOMADAIRE (FIN SAMEDI)",
                    marginX,
                    48f,
                    subPaint
                )
                // Date & Rate box on right
                val boxLeft = pageW - marginX - 245f
                canvas.drawRect(boxLeft, 18f, pageW - marginX, 56f, fillLight)
                canvas.drawRect(boxLeft, 18f, pageW - marginX, 56f, strokeSlate)
                canvas.drawText("Date : ${Formatters.formatDateFullWithDay(reportDateIso)}", boxLeft + 8f, 33f, boldInkPaint)
                canvas.drawText("Taux appliqué : 1 $ = ${Formatters.formatFC(safeTaux)}", boxLeft + 8f, 48f, subPaint)
                // Gold divider
                canvas.drawLine(marginX, 64f, pageW - marginX, 64f, strokeGold)
            }

            fun drawTableHead(topY: Float): Float {
                val h = 24f
                canvas.drawRect(marginX, topY, marginX + tableW, topY + h, fillHeader)
                canvas.drawRect(marginX, topY, marginX + tableW, topY + h, strokeSlate)
                for (i in colWidths.indices) {
                    if (i > 0) canvas.drawLine(colXs[i], topY, colXs[i], topY + h, strokeSlate)
                    val textW = headTextPaint.measureText(colLabels[i])
                    val tx = (colXs[i] + (colWidths[i] - textW) / 2f).coerceAtLeast(colXs[i] + 3f)
                    canvas.drawText(colLabels[i], tx, topY + 15f, headTextPaint)
                }
                return topY + h
            }

            drawHeaderAndMeta()
            var y = 76f

            val isExample = summaries.isEmpty()
            if (isExample) {
                canvas.drawRect(marginX, y, marginX + tableW, y + 20f, fillAmber)
                canvas.drawRect(marginX, y, marginX + tableW, y + 20f, strokeSlate)
                canvas.drawText(
                    "MODE MODÈLE D'EXEMPLE : Votre stock actuel est vierge. Voici un aperçu du format officiel de clôture.",
                    marginX + 10f,
                    y + 13f,
                    amberTextPaint
                )
                y += 28f
            }

            y = drawTableHead(y)

            data class PdfRow(
                val code: String,
                val init: String,
                val arrivages: String,
                val totalIn: String,
                val sold: String,
                val reste: String,
                val soldFC: String,
                val soldUSD: String,
                val resteFC: String,
                val resteUSD: String
            )

            val rows = if (isExample) {
                val exSalesFC = 200000.0
                val exResteFC = 250000.0
                listOf(
                    PdfRow(
                        code = "Ex: 2530 (Modèle)",
                        init = "0",
                        arrivages = "06/10: +12 pcs, 08/10: +6 pcs",
                        totalIn = "18",
                        sold = "8",
                        reste = "10",
                        soldFC = Formatters.formatFC(exSalesFC),
                        soldUSD = "(~${Formatters.formatUSD(exSalesFC / safeTaux)})",
                        resteFC = Formatters.formatFC(exResteFC),
                        resteUSD = "(~${Formatters.formatUSD(exResteFC / safeTaux)})"
                    )
                )
            } else {
                summaries.map { s ->
                    PdfRow(
                        code = "CODE ${s.code}",
                        init = s.initialStock.toString(),
                        arrivages = s.arrivagesFormatted.ifBlank { "Aucun" },
                        totalIn = s.totalIn.toString(),
                        sold = s.totalSold.toString(),
                        reste = s.remainingStock.toString(),
                        soldFC = Formatters.formatFC(s.totalSalesFC),
                        soldUSD = "(~${Formatters.formatUSD(s.totalSalesUSD)})",
                        resteFC = Formatters.formatFC(s.remainingValueFC),
                        resteUSD = "(~${Formatters.formatUSD(s.remainingValueUSD)})"
                    )
                }
            }

            val grandTotalIn = if (isExample) 18 else summaries.sumOf { it.totalIn }
            val grandTotalSold = if (isExample) 8 else summaries.sumOf { it.totalSold }
            val grandTotalRemaining = if (isExample) 10 else summaries.sumOf { it.remainingStock }
            val grandTotalSalesFC = if (isExample) 200000.0 else summaries.sumOf { it.totalSalesFC }
            val grandTotalRemainingFC = if (isExample) 250000.0 else summaries.sumOf { it.remainingValueFC }
            val grandTotalSalesUSD = grandTotalSalesFC / safeTaux
            val grandTotalRemainingUSD = grandTotalRemainingFC / safeTaux

            val pagesList = mutableListOf<PdfDocument.Page>()
            fun finishCurrentPageAndStartNext() {
                document.finishPage(page)
                pageNum++
                page = document.startPage(PdfDocument.PageInfo.Builder(pageW, pageH, pageNum).create())
                canvas = page.canvas
                drawHeaderAndMeta()
                y = drawTableHead(76f)
            }

            fun drawPageFooter(pageIndex: Int) {
                canvas.drawLine(marginX, pageH - 26f, pageW - marginX, pageH - 26f, strokeSlate)
                canvas.drawText("Généré par App Pro de KAPEND Arsène - 100% Offline", marginX, pageH - 13f, subPaint)
                val midText = "Édition Lubumbashi - Système autonome sans connexion internet"
                canvas.drawText(midText, (pageW - subPaint.measureText(midText)) / 2f, pageH - 13f, subPaint)
                val pTxt = "Page $pageIndex"
                canvas.drawText(pTxt, pageW - marginX - subPaint.measureText(pTxt), pageH - 13f, subPaint)
            }

            rows.forEachIndexed { idx, row ->
                val arrLines = wrapPdfText(row.arrivages, 35).take(3)
                val rowH = (arrLines.size * 11f + 12f).coerceAtLeast(28f)
                if (y + rowH > pageH - 72f) {
                    drawPageFooter(pageNum)
                    finishCurrentPageAndStartNext()
                }
                if (idx % 2 == 1) {
                    canvas.drawRect(marginX, y, marginX + tableW, y + rowH, fillLight)
                }
                // Highlighted CLOTURE column
                canvas.drawRect(colXs[5], y, colXs[5] + colWidths[5], y + rowH, fillReste)
                canvas.drawRect(marginX, y, marginX + tableW, y + rowH, strokeSlate)
                for (i in 1 until colWidths.size) {
                    canvas.drawLine(colXs[i], y, colXs[i], y + rowH, strokeSlate)
                }
                val midY = y + rowH / 2f + 3f
                canvas.drawText(row.code.take(18), colXs[0] + 5f, midY, boldBluePaint)
                canvas.drawText(row.init, colXs[1] + (colWidths[1] - cellPaint.measureText(row.init)) / 2f, midY, cellPaint)
                arrLines.forEachIndexed { lineIdx, line ->
                    canvas.drawText(line, colXs[2] + 5f, y + 12f + lineIdx * 10.5f, cellPaint)
                }
                canvas.drawText(row.totalIn, colXs[3] + (colWidths[3] - boldInkPaint.measureText(row.totalIn)) / 2f, midY, boldInkPaint)
                canvas.drawText(row.sold, colXs[4] + (colWidths[4] - cellPaint.measureText(row.sold)) / 2f, midY, cellPaint)
                canvas.drawText(row.reste, colXs[5] + (colWidths[5] - boldBluePaint.measureText(row.reste)) / 2f, midY, boldBluePaint)

                canvas.drawText(row.soldFC, colXs[6] + colWidths[6] - boldGreenPaint.measureText(row.soldFC) - 6f, y + 12f, boldGreenPaint)
                canvas.drawText(row.soldUSD, colXs[6] + colWidths[6] - subPaint.measureText(row.soldUSD) - 6f, y + 23f, subPaint)

                canvas.drawText(row.resteFC, colXs[7] + colWidths[7] - boldInkPaint.measureText(row.resteFC) - 6f, y + 12f, boldInkPaint)
                canvas.drawText(row.resteUSD, colXs[7] + colWidths[7] - subPaint.measureText(row.resteUSD) - 6f, y + 23f, subPaint)
                y += rowH
            }

            // Footer Total row: FIN SAMEDI (TOTAL)
            val totH = 28f
            if (y + totH + 46f > pageH - 36f) {
                drawPageFooter(pageNum)
                finishCurrentPageAndStartNext()
            }
            canvas.drawRect(marginX, y, marginX + tableW, y + totH, fillFooter)
            canvas.drawRect(marginX, y, marginX + tableW, y + totH, strokeSlate)
            for (i in 1 until colWidths.size) {
                canvas.drawLine(colXs[i], y, colXs[i], y + totH, strokeSlate)
            }
            val totMidY = y + 17f
            canvas.drawText("FIN SAMEDI (TOT.)", colXs[0] + 5f, totMidY, boldInkPaint)
            canvas.drawText("-", colXs[1] + colWidths[1] / 2f - 2f, totMidY, boldInkPaint)
            canvas.drawText("${if (isExample) 1 else summaries.size} CODE(S)", colXs[2] + 8f, totMidY, boldInkPaint)
            val tInStr = "$grandTotalIn pcs"
            canvas.drawText(tInStr, colXs[3] + (colWidths[3] - boldInkPaint.measureText(tInStr)) / 2f, totMidY, boldInkPaint)
            val tSoldStr = "$grandTotalSold pcs"
            canvas.drawText(tSoldStr, colXs[4] + (colWidths[4] - boldInkPaint.measureText(tSoldStr)) / 2f, totMidY, boldInkPaint)
            val tRemStr = "$grandTotalRemaining pcs"
            canvas.drawText(tRemStr, colXs[5] + (colWidths[5] - boldBluePaint.measureText(tRemStr)) / 2f, totMidY, boldBluePaint)

            val gSoldFC = Formatters.formatFC(grandTotalSalesFC)
            val gSoldUSD = Formatters.formatUSD(grandTotalSalesUSD)
            canvas.drawText(gSoldFC, colXs[6] + colWidths[6] - boldGreenPaint.measureText(gSoldFC) - 6f, y + 12f, boldGreenPaint)
            canvas.drawText(gSoldUSD, colXs[6] + colWidths[6] - subPaint.measureText(gSoldUSD) - 6f, y + 23f, subPaint)

            val gRemFC = Formatters.formatFC(grandTotalRemainingFC)
            val gRemUSD = Formatters.formatUSD(grandTotalRemainingUSD)
            canvas.drawText(gRemFC, colXs[7] + colWidths[7] - boldInkPaint.measureText(gRemFC) - 6f, y + 12f, boldInkPaint)
            canvas.drawText(gRemUSD, colXs[7] + colWidths[7] - subPaint.measureText(gRemUSD) - 6f, y + 23f, subPaint)
            y += totH + 14f

            // Synthesis box
            canvas.drawRect(marginX, y, marginX + tableW, y + 34f, fillLight)
            canvas.drawRect(marginX, y, marginX + tableW, y + 34f, strokeSlate)
            canvas.drawText("SYNTHÈSE DE LA BOUTIQUE :", marginX + 10f, y + 13f, boldBluePaint)
            canvas.drawText(
                "Articles en stock : $grandTotalRemaining pièces   |   Recettes encaissées : $gSoldFC ($gSoldUSD)   |   Valeur marchandise active : $gRemFC ($gRemUSD)",
                marginX + 10f,
                y + 26f,
                cellPaint
            )

            drawPageFooter(pageNum)
            pagesList.add(page)
            document.finishPage(page)

            val file = File(AndroidPlatformBridge.getReportsDirectory(), "Cloture_Stock_Lubumbashi_$reportDateIso.pdf")
            FileOutputStream(file).use { out -> document.writeTo(out) }
            document.close()

            shareOrOpenFile(file, "application/pdf", "Bilan Stock & Caisse ($reportDateIso)")
            ActionResult(true, "PDF enregistré : ${file.name}", file.absolutePath)
        } catch (e: Exception) {
            ActionResult(false, "Erreur PDF : ${e.message}")
        }
    }

    private fun wrapPdfText(text: String, maxCharsPerLine: Int): List<String> {
        if (text.length <= maxCharsPerLine) return listOf(text)
        val result = mutableListOf<String>()
        var remaining = text
        while (remaining.length > maxCharsPerLine) {
            var splitIdx = remaining.lastIndexOf(' ', maxCharsPerLine)
            if (splitIdx <= 0) splitIdx = maxCharsPerLine
            result.add(remaining.substring(0, splitIdx).trim())
            remaining = remaining.substring(splitIdx).trim()
        }
        if (remaining.isNotEmpty()) result.add(remaining)
        return result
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
