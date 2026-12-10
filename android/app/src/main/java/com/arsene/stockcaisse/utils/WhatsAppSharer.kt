package com.arsene.stockcaisse.utils

import android.content.Context
import android.content.Intent
import androidx.core.content.FileProvider
import com.arsene.stockcaisse.data.model.ArticleStockSummary
import java.io.File
import java.text.SimpleDateFormat
import java.util.*

object WhatsAppSharer {

    fun shareSummaryOnWhatsApp(
        context: Context,
        summaries: List<ArticleStockSummary>,
        taux: Double,
        grandTotalSalesFC: Double,
        grandTotalSalesUSD: Double,
        grandTotalRemainingFC: Double,
        grandTotalRemainingUSD: Double
    ) {
        val dateFormat = SimpleDateFormat("dd/MM/yyyy", Locale.FRANCE)
        val todayStr = dateFormat.format(Date())

        val sb = StringBuilder()
        sb.append("📊 *BILAN DE CLÔTURE DE STOCK • LUBUMBASHI*\n")
        sb.append("📅 Date : $todayStr\n")
        sb.append("💱 Taux du jour : 1$ = ${String.format(Locale.FRANCE, "%,.0f", taux)} FC\n")
        sb.append("------------------------------------\n\n")

        for (item in summaries) {
            sb.append("🔹 *CODE ${item.code}* - ${item.description}\n")
            sb.append("   • Initial : ${item.initialStock} | Vendu : ${item.totalSold} | *Reste : ${item.remainingStock}*\n")
            sb.append("   • Ventes : ${String.format(Locale.FRANCE, "%,.0f", item.totalSalesFC)} FC\n\n")
        }

        sb.append("------------------------------------\n")
        sb.append("💰 *TOTAL CAISSE VENTES :* ${String.format(Locale.FRANCE, "%,.0f FC", grandTotalSalesFC)} (~${String.format(Locale.FRANCE, "%.2f $", grandTotalSalesUSD)})\n")
        sb.append("📦 *VALEUR STOCK RESTANT :* ${String.format(Locale.FRANCE, "%,.0f FC", grandTotalRemainingFC)} (~${String.format(Locale.FRANCE, "%.2f $", grandTotalRemainingUSD)})\n\n")
        sb.append("👨‍💻 _Conçu par Arsène KAPEND A KALEND_")

        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_TEXT, sb.toString())
            setPackage("com.whatsapp")
        }

        try {
            context.startActivity(intent)
        } catch (e: Exception) {
            // Si WhatsApp n'est pas installé, partage universel
            val universalIntent = Intent(Intent.ACTION_SEND).apply {
                type = "text/plain"
                putExtra(Intent.EXTRA_TEXT, sb.toString())
            }
            context.startActivity(Intent.createChooser(universalIntent, "Partager le bilan via"))
        }
    }

    fun sharePdfFile(context: Context, pdfFile: File) {
        val uri = FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            pdfFile
        )

        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "application/pdf"
            putExtra(Intent.EXTRA_STREAM, uri)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }

        context.startActivity(Intent.createChooser(intent, "Partager le rapport PDF"))
    }
}
