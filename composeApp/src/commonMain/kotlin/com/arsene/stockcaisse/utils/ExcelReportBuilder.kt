package com.arsene.stockcaisse.utils

import com.arsene.stockcaisse.data.model.Article
import com.arsene.stockcaisse.data.model.ArticleStockSummary
import com.arsene.stockcaisse.data.model.Sale

object ExcelReportBuilder {
    fun buildExcelHtml(
        articles: List<Article>,
        sales: List<Sale>,
        summaries: List<ArticleStockSummary>,
        taux: Double,
        reportDateIso: String
    ): String {
        val safeTaux = if (taux > 0) taux else 2850.0
        val totalSold = summaries.sumOf { it.totalSold }
        val totalRemaining = summaries.sumOf { it.remainingStock }
        val totalSalesFC = summaries.sumOf { it.totalSalesFC }
        val totalRemainingFC = summaries.sumOf { it.remainingValueFC }
        val weekDays = Formatters.getCurrentWeekMondayToSaturday(reportDateIso)

        val sb = StringBuilder()
        sb.append(
            """
            <html xmlns:o="urn:schemas-microsoft-com:office:office" xmlns:x="urn:schemas-microsoft-com:office:excel">
            <head>
              <meta http-equiv="Content-Type" content="text/html; charset=utf-8" />
              <style>
                body { font-family: Calibri, Arial, sans-serif; font-size: 10.5pt; color: #0F172A; }
                table { border-collapse: collapse; width: 100%; margin-bottom: 18px; }
                th, td { border: 1px solid #CBD5E1; padding: 6px 8px; }
                .title { background: #0A3D8A; color: #FFF; font-size: 14pt; font-weight: bold; text-align: center; }
                .sub { background: #082F6C; color: #F59E0B; font-weight: bold; text-align: center; }
                .hdr { background: #1E3A8A; color: #FFF; font-weight: bold; text-align: center; }
                .hdr-green { background: #065F46; color: #FFF; font-weight: bold; text-align: center; }
                .hdr-amber { background: #92400E; color: #FFF; font-weight: bold; text-align: center; }
                .tot { background: #0A3D8A; color: #FFF; font-weight: bold; }
                .sat { background: #FEF3C7; font-weight: bold; }
              </style>
            </head>
            <body>
            """.trimIndent()
        )

        sb.append(
            """
            <table>
              <tr><td colspan="8" class="title">MOUVEMENT DE STOCK BOUTIQUE PRO • ÉDITION LUBUMBASHI</td></tr>
              <tr><td colspan="8" class="sub">Rapport du ${Formatters.formatDateFullWithDay(reportDateIso)} • Taux : 1 $ = ${Formatters.formatFC(safeTaux)} • ${articles.size} Références</td></tr>
            </table>
            """.trimIndent()
        )

        sb.append(
            """
            <table>
              <tr><td colspan="4" class="hdr">SUIVI HEBDOMADAIRE : DU LUNDI AU SAMEDI</td></tr>
              <tr>
                <th class="hdr">Jour &amp; Date Complète</th>
                <th class="hdr-green">Articles Vendus</th>
                <th class="hdr-green">Montant (FC)</th>
                <th class="hdr-green">Montant (USD)</th>
              </tr>
            """.trimIndent()
        )
        weekDays.forEach { day ->
            val daySales = sales.filter { it.saleDate == day.isoDate }
            val qty = daySales.sumOf { it.quantitySold }
            val fc = daySales.sumOf { it.quantitySold * it.salePriceFC }
            val rowCls = if (day.isSaturday) " class=\"sat\"" else ""
            val label = if (day.isSaturday) "Samedi ${day.fullDateFr} (Clôture)" else "${day.dayName} ${day.fullDateFr}"
            sb.append(
                "<tr$rowCls><td>$label</td><td align='center'>$qty pcs</td><td align='right'>${Formatters.formatFC(fc)}</td><td align='right'>${Formatters.formatUSD(fc / safeTaux)}</td></tr>"
            )
        }
        sb.append(
            """
              <tr class="tot">
                <td>FIN SAMEDI : TOTAL SEMAINE</td>
                <td align="center">$totalSold pcs</td>
                <td align="right">${Formatters.formatFC(totalSalesFC)}</td>
                <td align="right">Reste : $totalRemaining pcs (${Formatters.formatFC(totalRemainingFC)})</td>
              </tr>
            </table>
            """.trimIndent()
        )

        sb.append(
            """
            <table>
              <tr><td colspan="8" class="hdr">FEUILLE DE CALCUL : MOUVEMENT DE STOCK PAR CODE</td></tr>
              <tr>
                <th class="hdr">CODE</th>
                <th class="hdr">Description</th>
                <th class="hdr-amber">Date Arrivage</th>
                <th class="hdr">Initial</th>
                <th class="hdr-green">Vendu</th>
                <th class="hdr">Reste</th>
                <th class="hdr-green">Recettes (FC)</th>
                <th class="hdr">Valeur Reste (FC)</th>
              </tr>
            """.trimIndent()
        )
        summaries.forEach { s ->
            sb.append(
                "<tr><td><b>${s.code}</b></td><td>${s.description}</td><td>${s.arrivalDateLabel}</td><td align='center'>${s.initialStock}</td><td align='center'>${s.totalSold}</td><td align='center'><b>${s.remainingStock}</b></td><td align='right'>${Formatters.formatFC(s.totalSalesFC)}</td><td align='right'>${Formatters.formatFC(s.remainingValueFC)}</td></tr>"
            )
        }
        sb.append("</table></body></html>")
        return sb.toString()
    }
}
