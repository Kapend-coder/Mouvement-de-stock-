package com.arsene.stockcaisse.platform

import com.arsene.stockcaisse.data.local.DesktopSqliteDatabase
import com.arsene.stockcaisse.data.local.LocalDatabase
import com.arsene.stockcaisse.data.model.ActionResult
import com.arsene.stockcaisse.data.model.Article
import com.arsene.stockcaisse.data.model.ArticleStockSummary
import com.arsene.stockcaisse.data.model.Sale
import com.arsene.stockcaisse.utils.ExcelReportBuilder
import com.arsene.stockcaisse.utils.Formatters
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.swing.Swing
import kotlinx.coroutines.withContext
import java.awt.Desktop
import java.awt.Toolkit
import java.awt.datatransfer.StringSelection
import java.io.File
import java.net.URI
import java.net.URLEncoder
import java.time.LocalDate
import javax.swing.JFileChooser
import javax.swing.filechooser.FileNameExtensionFilter

actual object PlatformServices {
    actual fun todayIsoDate(): String = LocalDate.now().toString()

    actual fun currentTimeMillis(): Long = System.currentTimeMillis()

    actual fun createDatabase(): LocalDatabase = DesktopSqliteDatabase()

    actual suspend fun exportPdfReport(
        articles: List<Article>,
        sales: List<Sale>,
        summaries: List<ArticleStockSummary>,
        taux: Double,
        reportDateIso: String
    ): ActionResult = withContext(Dispatchers.IO) {
        try {
            val safeTaux = if (taux > 0) taux else 2850.0
            val lines = mutableListOf<String>()
            lines.add("STOCK & CAISSE PRO - BILAN HEBDOMADAIRE OFFICIEL")
            lines.add("Date : ${Formatters.formatDateFullWithDay(reportDateIso)} | Taux : 1 $ = ${Formatters.formatFC(safeTaux)}")
            lines.add("----------------------------------------------------------------------")
            lines.add("SUIVI HEBDOMADAIRE : DU LUNDI AU SAMEDI")
            val weekDays = Formatters.getCurrentWeekMondayToSaturday(reportDateIso)
            weekDays.forEach { day ->
                val daySales = sales.filter { it.saleDate == day.isoDate }
                val qty = daySales.sumOf { it.quantitySold }
                val fc = daySales.sumOf { it.quantitySold * it.salePriceFC }
                val label = if (day.isSaturday) "Samedi ${day.fullDateFr} (Cloture)" else "${day.dayName} ${day.fullDateFr}"
                lines.add("  $label : $qty pcs | ${Formatters.formatFC(fc)} | ${Formatters.formatUSD(fc / safeTaux)}")
            }
            val totalSold = summaries.sumOf { it.totalSold }
            val totalRemaining = summaries.sumOf { it.remainingStock }
            val totalSalesFC = summaries.sumOf { it.totalSalesFC }
            val totalRemainingFC = summaries.sumOf { it.remainingValueFC }
            lines.add("----------------------------------------------------------------------")
            lines.add("FIN SAMEDI : $totalSold pcs vendues | Recettes : ${Formatters.formatFC(totalSalesFC)} (${Formatters.formatUSD(totalSalesFC / safeTaux)})")
            lines.add("RESTE STOCK : $totalRemaining pcs | Valeur : ${Formatters.formatFC(totalRemainingFC)} (${Formatters.formatUSD(totalRemainingFC / safeTaux)})")
            lines.add("----------------------------------------------------------------------")
            lines.add("DETAIL PAR ARTICLE (CODE | DESCRIPTION | INIT | VENDU | RESTE | RECETTES)")
            summaries.forEach { s ->
                lines.add("${s.code} | ${s.description.take(26)} | ${s.initialStock} | ${s.totalSold} | ${s.remainingStock} | ${Formatters.formatFC(s.totalSalesFC)}")
            }
            lines.add("----------------------------------------------------------------------")
            lines.add("Concepteur : Arsene KAPEND A KALEND - Edition Multiplateforme")

            val file = File(getReportsDir(), "Bilan_StockCaisse_$reportDateIso.pdf")
            writeSimplePdf(file, lines)
            runCatching {
                if (Desktop.isDesktopSupported()) Desktop.getDesktop().open(file)
            }
            ActionResult(true, "PDF enregistré : ${file.absolutePath}", file.absolutePath)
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
            val file = File(getReportsDir(), "Liste_Stock_Excel_$reportDateIso.xls")
            file.writeText(html, Charsets.UTF_8)
            runCatching {
                if (Desktop.isDesktopSupported()) Desktop.getDesktop().open(file)
            }
            ActionResult(true, "Excel enregistré : ${file.absolutePath}", file.absolutePath)
        } catch (e: Exception) {
            ActionResult(false, "Erreur Excel : ${e.message}")
        }
    }

    actual suspend fun shareWhatsAppSummary(summaryText: String): ActionResult = withContext(Dispatchers.IO) {
        try {
            runCatching {
                val clip = Toolkit.getDefaultToolkit().systemClipboard
                clip.setContents(StringSelection(summaryText), null)
            }
            val encoded = URLEncoder.encode(summaryText, Charsets.UTF_8.name()).replace("+", "%20")
            val url = "https://wa.me/?text=$encoded"
            val opened = runCatching {
                if (Desktop.isDesktopSupported() && Desktop.getDesktop().isSupported(Desktop.Action.BROWSE)) {
                    Desktop.getDesktop().browse(URI(url))
                    true
                } else {
                    false
                }
            }.getOrDefault(false)
            if (opened) {
                ActionResult(true, "WhatsApp Web ouvert et résumé copié dans le presse-papiers.")
            } else {
                ActionResult(true, "Résumé copié dans le presse-papiers.")
            }
        } catch (e: Exception) {
            ActionResult(false, "Erreur partage : ${e.message}")
        }
    }

    actual suspend fun exportBackupJsonFile(jsonContent: String, suggestedFileName: String): ActionResult =
        withContext(Dispatchers.Swing) {
            try {
                val backupDir = getBackupDir()
                val chooser = JFileChooser(backupDir).apply {
                    dialogTitle = "Enregistrer la sauvegarde JSON (Données & Licence)"
                    fileFilter = FileNameExtensionFilter("Sauvegarde JSON (*.json)", "json")
                    selectedFile = File(backupDir, suggestedFileName)
                }
                val choice = chooser.showSaveDialog(null)
                if (choice != JFileChooser.APPROVE_OPTION) {
                    return@withContext ActionResult(false, "Sauvegarde annulée.")
                }
                var target = chooser.selectedFile
                if (!target.name.endsWith(".json", ignoreCase = true)) {
                    target = File(target.parentFile, "${target.name}.json")
                }
                target.writeText(jsonContent, Charsets.UTF_8)
                ActionResult(true, "Sauvegarde JSON enregistrée : ${target.name}", target.absolutePath)
            } catch (e: Exception) {
                ActionResult(false, "Erreur sauvegarde JSON : ${e.message}")
            }
        }

    actual suspend fun importBackupJsonFile(): Result<String> = withContext(Dispatchers.Swing) {
        try {
            val chooser = JFileChooser(getBackupDir()).apply {
                dialogTitle = "Restaurer une sauvegarde JSON"
                fileFilter = FileNameExtensionFilter("Sauvegarde JSON (*.json)", "json")
            }
            val choice = chooser.showOpenDialog(null)
            if (choice != JFileChooser.APPROVE_OPTION) {
                return@withContext Result.failure(IllegalStateException("Restauration annulée."))
            }
            val selected = chooser.selectedFile
            Result.success(selected.readText(Charsets.UTF_8))
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    private fun getDocumentsBase(): File {
        val home = System.getProperty("user.home")
        val docs = File(home, "Documents")
        return if (docs.exists()) docs else File(home)
    }

    private fun getReportsDir(): File = File(getDocumentsBase(), "StockCaissePro_Rapports").apply { mkdirs() }

    private fun getBackupDir(): File = File(getDocumentsBase(), "StockCaissePro_Sauvegardes").apply { mkdirs() }

    private fun writeSimplePdf(file: File, lines: List<String>) {
        val pages = lines.chunked(46).ifEmpty { listOf(emptyList()) }
        val objects = mutableListOf<String>()
        val pageObjectIds = mutableListOf<Int>()
        val contentObjectIds = mutableListOf<Int>()
        var nextId = 4
        pages.forEach { _ ->
            pageObjectIds.add(nextId++)
            contentObjectIds.add(nextId++)
        }

        objects.add("1 0 obj\n<< /Type /Catalog /Pages 2 0 R >>\nendobj\n")
        objects.add("2 0 obj\n<< /Type /Pages /Kids [${pageObjectIds.joinToString(" ") { "$it 0 R" }}] /Count ${pages.size} >>\nendobj\n")
        objects.add("3 0 obj\n<< /Type /Font /Subtype /Type1 /BaseFont /Courier /Encoding /WinAnsiEncoding >>\nendobj\n")

        pages.forEachIndexed { idx, pageLines ->
            val pageId = pageObjectIds[idx]
            val contentId = contentObjectIds[idx]
            objects.add(
                "$pageId 0 obj\n<< /Type /Page /Parent 2 0 R /MediaBox [0 0 595 842] /Resources << /Font << /F1 3 0 R >> >> /Contents $contentId 0 R >>\nendobj\n"
            )
            val stream = buildString {
                append("BT\n/F1 9 Tf\n36 800 Td\n15 TL\n")
                pageLines.forEachIndexed { lineIdx, raw ->
                    val safe = sanitizePdfText(raw)
                    if (lineIdx == 0) {
                        append("($safe) Tj\n")
                    } else {
                        append("T* ($safe) Tj\n")
                    }
                }
                append("ET\n")
            }
            val streamBytes = stream.toByteArray(Charsets.ISO_8859_1)
            objects.add("$contentId 0 obj\n<< /Length ${streamBytes.size} >>\nstream\n$stream\nendstream\nendobj\n")
        }

        val out = StringBuilder("%PDF-1.4\n")
        val offsets = mutableListOf<Int>()
        objects.forEach { obj ->
            offsets.add(out.toString().toByteArray(Charsets.ISO_8859_1).size)
            out.append(obj)
        }
        val xrefOffset = out.toString().toByteArray(Charsets.ISO_8859_1).size
        out.append("xref\n0 ${objects.size + 1}\n0000000000 65535 f \n")
        offsets.forEach { off ->
            out.append(off.toString().padStart(10, '0')).append(" 00000 n \n")
        }
        out.append("trailer\n<< /Size ${objects.size + 1} /Root 1 0 R >>\nstartxref\n$xrefOffset\n%%EOF")
        file.writeBytes(out.toString().toByteArray(Charsets.ISO_8859_1))
    }

    private fun sanitizePdfText(raw: String): String {
        return raw
            .replace('é', 'e').replace('è', 'e').replace('ê', 'e').replace('ë', 'e')
            .replace('à', 'a').replace('â', 'a')
            .replace('ô', 'o').replace('ù', 'u').replace('û', 'u')
            .replace('ç', 'c').replace('î', 'i').replace('ï', 'i')
            .replace('É', 'E').replace('À', 'A').replace('Ç', 'C')
            .replace("\\", "\\\\")
            .replace("(", "\\(")
            .replace(")", "\\)")
            .filter { it.code in 32..126 }
    }
}
