package com.arsene.stockcaisse.utils

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.pdf.PdfDocument
import com.arsene.stockcaisse.data.model.ArticleStockSummary
import java.io.File
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.*

object PdfGenerator {

    fun generateStockCloturePdf(
        context: Context,
        summaries: List<ArticleStockSummary>,
        taux: Double,
        grandTotalSalesFC: Double,
        grandTotalSalesUSD: Double,
        grandTotalRemainingFC: Double,
        grandTotalRemainingUSD: Double
    ): File {
        val document = PdfDocument()
        val pageInfo = PdfDocument.PageInfo.Builder(595, 842, 1).create() // A4 standard
        val page = document.startPage(pageInfo)
        val canvas: Canvas = page.canvas

        val paint = Paint().apply { isAntiAlias = true }
        val dateFormat = SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.FRANCE)
        val todayStr = dateFormat.format(Date())

        // 1. Fond blanc pur
        canvas.drawColor(Color.WHITE)

        // 2. En-tête
        paint.color = Color.rgb(10, 61, 138) // Royal Blue
        paint.textSize = 16f
        paint.isFakeBoldText = true
        canvas.drawText("MOUVEMENT DE STOCK BOUTIQUE PRO", 30f, 45f, paint)

        paint.color = Color.rgb(71, 85, 105) // Slate
        paint.textSize = 10f
        paint.isFakeBoldText = false
        canvas.drawText("Édition Lubumbashi • Bilan de Clôture Hebdomadaire", 30f, 62f, paint)

        // Ligne dorée
        paint.color = Color.rgb(245, 158, 11)
        paint.strokeWidth = 2f
        canvas.drawLine(30f, 72f, 565f, 72f, paint)

        // Boîte infos (Date & Taux)
        paint.color = Color.rgb(248, 250, 252)
        canvas.drawRect(30f, 82f, 565f, 115f, paint)

        paint.color = Color.rgb(15, 23, 42)
        paint.textSize = 9f
        paint.isFakeBoldText = true
        canvas.drawText("Date : $todayStr", 40f, 102f, paint)
        canvas.drawText("Taux du jour : 1$ = ${String.format(Locale.FRANCE, "%,.0f", taux)} FC", 360f, 102f, paint)

        // 3. Tableau - En-tête
        var yPos = 135f
        paint.color = Color.rgb(241, 245, 249)
        canvas.drawRect(30f, yPos - 12f, 565f, yPos + 8f, paint)

        paint.color = Color.rgb(15, 23, 42)
        paint.textSize = 8.5f
        paint.isFakeBoldText = true
        canvas.drawText("CODE", 35f, yPos, paint)
        canvas.drawText("DESCRIPTION", 85f, yPos, paint)
        canvas.drawText("INITIAL", 230f, yPos, paint)
        canvas.drawText("VENDU", 280f, yPos, paint)
        canvas.drawText("RESTE", 330f, yPos, paint)
        canvas.drawText("VENTES (FC)", 385f, yPos, paint)
        canvas.drawText("VAL. RESTE", 475f, yPos, paint)

        // Lignes du tableau
        paint.isFakeBoldText = false
        paint.textSize = 8f
        val linePaint = Paint().apply {
            color = Color.rgb(226, 232, 240)
            strokeWidth = 0.5f
        }

        yPos += 18f
        for (item in summaries) {
            if (yPos > 750f) break // Limite de page A4

            paint.color = Color.rgb(15, 23, 42)
            canvas.drawText(item.code, 35f, yPos, paint)
            val desc = if (item.description.length > 26) item.description.take(24) + ".." else item.description
            canvas.drawText(desc, 85f, yPos, paint)
            canvas.drawText("${item.initialStock}", 235f, yPos, paint)

            paint.color = Color.rgb(5, 150, 105) // Vert Vendu
            canvas.drawText("${item.totalSold}", 285f, yPos, paint)

            paint.color = Color.rgb(10, 61, 138) // Bleu Reste
            paint.isFakeBoldText = true
            canvas.drawText("${item.remainingStock}", 335f, yPos, paint)
            paint.isFakeBoldText = false

            paint.color = Color.rgb(15, 23, 42)
            canvas.drawText(String.format(Locale.FRANCE, "%,.0f", item.totalSalesFC), 385f, yPos, paint)
            canvas.drawText(String.format(Locale.FRANCE, "%,.0f", item.remainingValueFC), 475f, yPos, paint)

            canvas.drawLine(30f, yPos + 4f, 565f, yPos + 4f, linePaint)
            yPos += 16f
        }

        // Totaux Généraux
        yPos += 15f
        paint.color = Color.rgb(10, 61, 138)
        canvas.drawRect(30f, yPos - 12f, 565f, yPos + 28f, paint)

        paint.color = Color.WHITE
        paint.isFakeBoldText = true
        paint.textSize = 9.5f
        canvas.drawText("TOTAL VENTES : ${String.format(Locale.FRANCE, "%,.0f FC", grandTotalSalesFC)} (~${String.format(Locale.FRANCE, "%.2f $", grandTotalSalesUSD)})", 40f, yPos + 4f, paint)
        canvas.drawText("VALEUR STOCK RESTANT : ${String.format(Locale.FRANCE, "%,.0f FC", grandTotalRemainingFC)} (~${String.format(Locale.FRANCE, "%.2f $", grandTotalRemainingUSD)})", 40f, yPos + 20f, paint)

        // Signature Concepteur
        paint.color = Color.rgb(148, 163, 184)
        paint.textSize = 8f
        paint.isFakeBoldText = false
        canvas.drawText("Concepteur : Arsène KAPEND A KALEND • Gestion de Stock & Caisse Pro", 30f, 810f, paint)

        document.finishPage(page)

        // Sauvegarde sur le stockage de l'appareil
        val outputDir = context.getExternalFilesDir(null) ?: context.cacheDir
        val file = File(outputDir, "Cloture_Stock_${System.currentTimeMillis()}.pdf")
        FileOutputStream(file).use { out ->
            document.writeTo(out)
        }
        document.close()

        return file
    }
}
