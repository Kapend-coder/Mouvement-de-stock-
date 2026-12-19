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
            val file = File(getReportsDir(), "Cloture_Stock_Lubumbashi_$reportDateIso.pdf")
            writeLandscapeClosurePdf(file, summaries, safeTaux, reportDateIso)
            runCatching {
                if (Desktop.isDesktopSupported()) Desktop.getDesktop().open(file)
            }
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

    private fun writeLandscapeClosurePdf(
        file: File,
        summaries: List<ArticleStockSummary>,
        safeTaux: Double,
        reportDateIso: String
    ) {
        val pageW = 842.0
        val pageH = 595.0
        val marginX = 28.0
        val tableW = pageW - marginX * 2.0
        val colWidths = doubleArrayOf(82.0, 44.0, 178.0, 64.0, 52.0, 70.0, 148.0, 148.0)
        val colLabels = arrayOf(
            "CODE PRODUIT", "DEBUT", "ARRIVAGES (DATES & QTE)",
            "TOTAL ENTRE", "VENDU", "CLOTURE (RESTE)",
            "ARGENT VENDU (FC/USD)", "VALEUR RESTE (FC/USD)"
        )
        val colXs = DoubleArray(colWidths.size)
        var cx = marginX
        for (i in colWidths.indices) {
            colXs[i] = cx
            cx += colWidths[i]
        }

        val isExample = summaries.isEmpty()
        data class DesktopPdfRow(
            val code: String, val init: String, val arrivages: String,
            val totalIn: String, val sold: String, val reste: String,
            val soldFC: String, val soldUSD: String, val resteFC: String, val resteUSD: String
        )

        val rows = if (isExample) {
            val exSalesFC = 200000.0
            val exResteFC = 250000.0
            listOf(
                DesktopPdfRow(
                    "Ex: 2530 (Modele)", "0", "06/10: +12 pcs, 08/10: +6 pcs",
                    "18", "8", "10",
                    Formatters.formatFC(exSalesFC), "(~${Formatters.formatUSD(exSalesFC / safeTaux)})",
                    Formatters.formatFC(exResteFC), "(~${Formatters.formatUSD(exResteFC / safeTaux)})"
                )
            )
        } else {
            summaries.map { s ->
                DesktopPdfRow(
                    "CODE ${s.code}", s.initialStock.toString(), s.arrivagesFormatted.ifBlank { "Aucun" },
                    s.totalIn.toString(), s.totalSold.toString(), s.remainingStock.toString(),
                    Formatters.formatFC(s.totalSalesFC), "(~${Formatters.formatUSD(s.totalSalesUSD)})",
                    Formatters.formatFC(s.remainingValueFC), "(~${Formatters.formatUSD(s.remainingValueUSD)})"
                )
            }
        }

        val grandTotalIn = if (isExample) 18 else summaries.sumOf { it.totalIn }
        val grandTotalSold = if (isExample) 8 else summaries.sumOf { it.totalSold }
        val grandTotalRemaining = if (isExample) 10 else summaries.sumOf { it.remainingStock }
        val grandTotalSalesFC = if (isExample) 200000.0 else summaries.sumOf { it.totalSalesFC }
        val grandTotalRemainingFC = if (isExample) 250000.0 else summaries.sumOf { it.remainingValueFC }
        val gSoldFC = Formatters.formatFC(grandTotalSalesFC)
        val gSoldUSD = Formatters.formatUSD(grandTotalSalesFC / safeTaux)
        val gRemFC = Formatters.formatFC(grandTotalRemainingFC)
        val gRemUSD = Formatters.formatUSD(grandTotalRemainingFC / safeTaux)

        fun py(topY: Double): Double = pageH - topY
        fun rgb(r: Int, g: Int, b: Int): String = "${"%.3f".format(java.util.Locale.US, r / 255.0)} ${"%.3f".format(java.util.Locale.US, g / 255.0)} ${"%.3f".format(java.util.Locale.US, b / 255.0)}"
        fun rect(sb: StringBuilder, x: Double, topY: Double, w: Double, h: Double, fillRgb: String?, strokeRgb: String? = null, lineW: Double = 0.6) {
            sb.append("$lineW w\n")
            if (fillRgb != null) sb.append("$fillRgb rg\n")
            if (strokeRgb != null) sb.append("$strokeRgb RG\n")
            sb.append("${"%.1f".format(java.util.Locale.US, x)} ${"%.1f".format(java.util.Locale.US, py(topY + h))} ${"%.1f".format(java.util.Locale.US, w)} ${"%.1f".format(java.util.Locale.US, h)} re ")
            sb.append(when {
                fillRgb != null && strokeRgb != null -> "B\n"
                fillRgb != null -> "f\n"
                else -> "S\n"
            })
        }
        fun drawLine(sb: StringBuilder, x1: Double, topY1: Double, x2: Double, topY2: Double, strokeRgb: String, lineW: Double = 0.6) {
            sb.append("$lineW w $strokeRgb RG ${"%.1f".format(java.util.Locale.US, x1)} ${"%.1f".format(java.util.Locale.US, py(topY1))} m ${"%.1f".format(java.util.Locale.US, x2)} ${"%.1f".format(java.util.Locale.US, py(topY2))} l S\n")
        }
        fun drawText(sb: StringBuilder, text: String, x: Double, topY: Double, font: String, size: Double, colorRgb: String) {
            val safe = sanitizePdfText(text)
            sb.append("BT /$font $size Tf $colorRgb rg 1 0 0 1 ${"%.1f".format(java.util.Locale.US, x)} ${"%.1f".format(java.util.Locale.US, py(topY))} Tm ($safe) Tj ET\n")
        }
        fun drawHeader(sb: StringBuilder) {
            rect(sb, 0.0, 0.0, pageW, pageH, rgb(255, 255, 255))
            drawText(sb, "MOUVEMENT DE STOCK BOUTIQUE PRO - LUBUMBASHI", marginX, 34.0, "F2", 14.5, rgb(10, 61, 138))
            drawText(sb, "RAPPORT OFFICIEL DE GESTION DE STOCK & CLOTURE HEBDOMADAIRE (FIN SAMEDI)", marginX, 48.0, "F1", 8.5, rgb(71, 85, 105))
            val boxLeft = pageW - marginX - 245.0
            rect(sb, boxLeft, 18.0, 245.0, 38.0, rgb(248, 250, 252), rgb(203, 213, 225), 0.7)
            drawText(sb, "Date : ${Formatters.formatDateFullWithDay(reportDateIso)}", boxLeft + 8.0, 33.0, "F2", 8.0, rgb(15, 23, 42))
            drawText(sb, "Taux applique : 1 $ = ${Formatters.formatFC(safeTaux)}", boxLeft + 8.0, 48.0, "F1", 8.0, rgb(51, 65, 85))
            drawLine(sb, marginX, 64.0, pageW - marginX, 64.0, rgb(245, 158, 11), 2.0)
        }
        fun drawTableHead(sb: StringBuilder, topY: Double): Double {
            val h = 24.0
            rect(sb, marginX, topY, tableW, h, rgb(241, 245, 249), rgb(203, 213, 225), 0.7)
            for (i in colWidths.indices) {
                if (i > 0) drawLine(sb, colXs[i], topY, colXs[i], topY + h, rgb(203, 213, 225), 0.6)
                drawText(sb, colLabels[i], colXs[i] + 5.0, topY + 15.0, "F2", 6.8, rgb(15, 23, 42))
            }
            return topY + h
        }

        val pageStreams = mutableListOf<StringBuilder>()
        var sb = StringBuilder()
        pageStreams.add(sb)
        drawHeader(sb)
        var y = 76.0
        if (isExample) {
            rect(sb, marginX, y, tableW, 20.0, rgb(254, 243, 199), rgb(245, 158, 11), 0.7)
            drawText(sb, "MODE MODELE D'EXEMPLE : Votre stock actuel est vierge. Apercu du format officiel de cloture.", marginX + 10.0, y + 13.0, "F2", 7.8, rgb(146, 64, 14))
            y += 28.0
        }
        y = drawTableHead(sb, y)

        rows.forEachIndexed { idx, row ->
            val arrLines = wrapPdfText(row.arrivages, 35).take(3)
            val rowH = (arrLines.size * 11.0 + 12.0).coerceAtLeast(28.0)
            if (y + rowH > pageH - 70.0) {
                sb = StringBuilder()
                pageStreams.add(sb)
                drawHeader(sb)
                y = drawTableHead(sb, 76.0)
            }
            if (idx % 2 == 1) rect(sb, marginX, y, tableW, rowH, rgb(248, 250, 252))
            rect(sb, colXs[5], y, colWidths[5], rowH, rgb(239, 246, 255))
            rect(sb, marginX, y, tableW, rowH, null, rgb(203, 213, 225), 0.5)
            for (i in 1 until colWidths.size) drawLine(sb, colXs[i], y, colXs[i], y + rowH, rgb(203, 213, 225), 0.5)
            val midY = y + rowH / 2.0 + 3.0
            drawText(sb, row.code.take(16), colXs[0] + 5.0, midY, "F2", 7.5, rgb(10, 61, 138))
            drawText(sb, row.init, colXs[1] + 15.0, midY, "F1", 7.5, rgb(30, 41, 59))
            arrLines.forEachIndexed { lIdx, line ->
                drawText(sb, line, colXs[2] + 5.0, y + 12.0 + lIdx * 10.5, "F1", 7.1, rgb(30, 41, 59))
            }
            drawText(sb, row.totalIn, colXs[3] + 22.0, midY, "F2", 7.5, rgb(15, 23, 42))
            drawText(sb, row.sold, colXs[4] + 18.0, midY, "F1", 7.5, rgb(30, 41, 59))
            drawText(sb, row.reste, colXs[5] + 25.0, midY, "F2", 7.8, rgb(10, 61, 138))
            drawText(sb, row.soldFC, colXs[6] + 10.0, y + 12.0, "F2", 7.5, rgb(21, 128, 61))
            drawText(sb, row.soldUSD, colXs[6] + 10.0, y + 23.0, "F1", 6.8, rgb(71, 85, 105))
            drawText(sb, row.resteFC, colXs[7] + 10.0, y + 12.0, "F2", 7.5, rgb(15, 23, 42))
            drawText(sb, row.resteUSD, colXs[7] + 10.0, y + 23.0, "F1", 6.8, rgb(71, 85, 105))
            y += rowH
        }

        val totH = 28.0
        if (y + totH + 46.0 > pageH - 36.0) {
            sb = StringBuilder()
            pageStreams.add(sb)
            drawHeader(sb)
            y = drawTableHead(sb, 76.0)
        }
        rect(sb, marginX, y, tableW, totH, rgb(226, 232, 240), rgb(148, 163, 184), 0.8)
        for (i in 1 until colWidths.size) drawLine(sb, colXs[i], y, colXs[i], y + totH, rgb(148, 163, 184), 0.6)
        val totMidY = y + 17.0
        drawText(sb, "FIN SAMEDI (TOT.)", colXs[0] + 4.0, totMidY, "F2", 7.2, rgb(15, 23, 42))
        drawText(sb, "-", colXs[1] + 19.0, totMidY, "F2", 7.5, rgb(15, 23, 42))
        drawText(sb, "${if (isExample) 1 else summaries.size} CODE(S)", colXs[2] + 8.0, totMidY, "F2", 7.5, rgb(15, 23, 42))
        drawText(sb, "$grandTotalIn pcs", colXs[3] + 10.0, totMidY, "F2", 7.4, rgb(15, 23, 42))
        drawText(sb, "$grandTotalSold pcs", colXs[4] + 8.0, totMidY, "F2", 7.4, rgb(15, 23, 42))
        drawText(sb, "$grandTotalRemaining pcs", colXs[5] + 12.0, totMidY, "F2", 7.6, rgb(10, 61, 138))
        drawText(sb, gSoldFC, colXs[6] + 10.0, y + 12.0, "F2", 7.5, rgb(21, 128, 61))
        drawText(sb, gSoldUSD, colXs[6] + 10.0, y + 23.0, "F1", 6.8, rgb(71, 85, 105))
        drawText(sb, gRemFC, colXs[7] + 10.0, y + 12.0, "F2", 7.5, rgb(15, 23, 42))
        drawText(sb, gRemUSD, colXs[7] + 10.0, y + 23.0, "F1", 6.8, rgb(71, 85, 105))
        y += totH + 14.0

        rect(sb, marginX, y, tableW, 34.0, rgb(248, 250, 252), rgb(203, 213, 225), 0.7)
        drawText(sb, "SYNTHESE DE LA BOUTIQUE :", marginX + 10.0, y + 13.0, "F2", 8.0, rgb(10, 61, 138))
        drawText(
            sb,
            "Articles en stock : $grandTotalRemaining pieces  |  Recettes encaissees : $gSoldFC ($gSoldUSD)  |  Valeur marchandise active : $gRemFC ($gRemUSD)",
            marginX + 10.0,
            y + 26.0,
            "F1",
            7.6,
            rgb(30, 41, 59)
        )

        val totalPages = pageStreams.size
        pageStreams.forEachIndexed { idx, pageSb ->
            drawLine(pageSb, marginX, pageH - 26.0, pageW - marginX, pageH - 26.0, rgb(226, 232, 240), 0.6)
            drawText(pageSb, "Genere par App Pro de KAPEND Arsene - 100% Offline", marginX, pageH - 13.0, "F1", 7.0, rgb(71, 85, 105))
            drawText(pageSb, "Edition Lubumbashi - Systeme autonome sans connexion internet", 290.0, pageH - 13.0, "F1", 7.0, rgb(71, 85, 105))
            drawText(pageSb, "Page ${idx + 1} / $totalPages", pageW - marginX - 48.0, pageH - 13.0, "F1", 7.0, rgb(71, 85, 105))
        }

        val objects = mutableListOf<String>()
        val pageObjectIds = mutableListOf<Int>()
        val contentObjectIds = mutableListOf<Int>()
        var nextId = 5
        pageStreams.forEach { _ ->
            pageObjectIds.add(nextId++)
            contentObjectIds.add(nextId++)
        }
        objects.add("1 0 obj\n<< /Type /Catalog /Pages 2 0 R >>\nendobj\n")
        objects.add("2 0 obj\n<< /Type /Pages /Kids [${pageObjectIds.joinToString(" ") { "$it 0 R" }}] /Count ${pageStreams.size} >>\nendobj\n")
        objects.add("3 0 obj\n<< /Type /Font /Subtype /Type1 /BaseFont /Helvetica /Encoding /WinAnsiEncoding >>\nendobj\n")
        objects.add("4 0 obj\n<< /Type /Font /Subtype /Type1 /BaseFont /Helvetica-Bold /Encoding /WinAnsiEncoding >>\nendobj\n")

        pageStreams.forEachIndexed { idx, streamSb ->
            val pageId = pageObjectIds[idx]
            val contentId = contentObjectIds[idx]
            objects.add(
                "$pageId 0 obj\n<< /Type /Page /Parent 2 0 R /MediaBox [0 0 842 595] /Resources << /Font << /F1 3 0 R /F2 4 0 R >> >> /Contents $contentId 0 R >>\nendobj\n"
            )
            val streamStr = streamSb.toString()
            val streamBytes = streamStr.toByteArray(Charsets.ISO_8859_1)
            objects.add("$contentId 0 obj\n<< /Length ${streamBytes.size} >>\nstream\n$streamStr\nendstream\nendobj\n")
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

    private fun sanitizePdfText(raw: String): String {
        return raw
            .replace('é', 'e').replace('è', 'e').replace('ê', 'e').replace('ë', 'e')
            .replace('à', 'a').replace('â', 'a')
            .replace('ô', 'o').replace('ù', 'u').replace('û', 'u')
            .replace('ç', 'c').replace('î', 'i').replace('ï', 'i')
            .replace('É', 'E').replace('À', 'A').replace('Ç', 'C')
            .replace('Ô', 'O').replace('Û', 'U').replace('È', 'E').replace('Ê', 'E')
            .replace('•', '-').replace('…', '.').replace('∼', '~')
            .replace("\\", "\\\\")
            .replace("(", "\\(")
            .replace(")", "\\)")
            .filter { it.code in 32..126 }
    }
}
