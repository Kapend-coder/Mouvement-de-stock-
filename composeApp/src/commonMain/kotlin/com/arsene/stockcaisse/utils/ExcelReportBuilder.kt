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
        reportDateIso: String,
        reportTitle: String = "MOUVEMENT DE STOCK & RAPPORT DES ARRIVAGES"
    ): String {
        val safeTaux = if (taux > 0) taux else 2850.0
        val fullReportDateStr = Formatters.formatDateFullWithDay(reportDateIso)

        val totalCodes = summaries.size
        val totalPiecesEntrees = summaries.sumOf { it.totalIn }
        val totalPiecesVendues = summaries.sumOf { it.totalSold }
        val totalPiecesRestantes = summaries.sumOf { it.remainingStock }
        val totalCaisseFC = summaries.sumOf { it.totalSalesFC }
        val totalCaisseUSD = totalCaisseFC / safeTaux
        val totalValeurStockFC = summaries.sumOf { it.remainingValueFC }
        val totalValeurStockUSD = totalValeurStockFC / safeTaux

        val allEntries = summaries
            .flatMap { it.entries }
            .sortedWith(compareByDescending<com.arsene.stockcaisse.data.model.StockEntry> { it.arrivalDate }.thenBy { it.articleCode })

        val allSales = sales.sortedByDescending { it.saleDate }
        val weekDays = Formatters.getCurrentWeekMondayToSaturday(reportDateIso)

        val sb = StringBuilder()
        sb.append(
            """
            <html xmlns:o="urn:schemas-microsoft-com:office:office" xmlns:x="urn:schemas-microsoft-com:office:excel" xmlns="http://www.w3.org/TR/REC-html40">
            <head>
              <meta http-equiv="Content-Type" content="text/html; charset=utf-8" />
              <style>
                body { font-family: 'Segoe UI', Calibri, Arial, Helvetica, sans-serif; font-size: 10.5pt; color: #0F172A; }
                table { border-collapse: collapse; width: 100%; margin-bottom: 22px; }
                th, td { border: 1px solid #CBD5E1; padding: 6px 9px; font-size: 10pt; }
                .title-banner { background-color: #0A3D8A; color: #FFFFFF; font-size: 15pt; font-weight: bold; text-align: center; padding: 12px; }
                .sub-banner { background-color: #082F6C; color: #F59E0B; font-size: 10.5pt; font-weight: bold; text-align: center; padding: 7px; }
                .meta-cell { background-color: #F8FAFC; font-size: 10pt; color: #334155; }
                .meta-label { font-weight: bold; color: #0A3D8A; }
                .section-header { background-color: #0A3D8A; color: #FFFFFF; font-size: 11.5pt; font-weight: bold; padding: 8px; }
                .section-header-amber { background-color: #B45309; color: #FFFFFF; font-size: 11.5pt; font-weight: bold; padding: 8px; }
                .section-header-green { background-color: #065F46; color: #FFFFFF; font-size: 11.5pt; font-weight: bold; padding: 8px; }
                .table-header { background-color: #1E3A8A; color: #FFFFFF; font-weight: bold; font-size: 9.5pt; text-align: center; }
                .table-header-green { background-color: #065F46; color: #FFFFFF; font-weight: bold; font-size: 9.5pt; text-align: center; }
                .table-header-amber { background-color: #92400E; color: #FFFFFF; font-weight: bold; font-size: 9.5pt; text-align: center; }
                .row-even { background-color: #FFFFFF; }
                .row-odd { background-color: #F8FAFC; }
                .code-cell { font-weight: bold; color: #0A3D8A; text-align: center; font-size: 10.5pt; }
                .text-left { text-align: left; }
                .text-center { text-align: center; }
                .text-right { text-align: right; }
                .status-ok { background-color: #ECFDF5; color: #065F46; font-weight: bold; text-align: center; }
                .status-low { background-color: #FEF3C7; color: #92400E; font-weight: bold; text-align: center; }
                .status-out { background-color: #FEE2E2; color: #991B1B; font-weight: bold; text-align: center; }
                .total-row { background-color: #0A3D8A; color: #FFFFFF; font-weight: bold; font-size: 10.5pt; }
                .total-gold { color: #FCD34D; font-weight: bold; }
                .total-green { color: #A7F3D0; font-weight: bold; }
                .kpi-title { background-color: #F1F5F9; font-weight: bold; color: #475569; font-size: 9pt; text-align: center; }
                .kpi-value { background-color: #FFFFFF; font-size: 12.5pt; font-weight: bold; text-align: center; color: #0A3D8A; }
                .footer-note { font-size: 9pt; color: #64748B; text-align: center; padding: 10px; font-style: italic; background-color: #F8FAFC; }
              </style>
            </head>
            <body>
            """.trimIndent()
        )

        // 1. Official Header
        sb.append(
            """
            <table>
              <tr><td colspan="12" class="title-banner">MOUVEMENT DE STOCK BOUTIQUE PRO • ÉDITION LUBUMBASHI (RDC)</td></tr>
              <tr><td colspan="12" class="sub-banner">${esc(reportTitle.uppercase())} • CONFORME GESTION FINANCIÈRE &amp; STOCK HORS-LIGNE</td></tr>
              <tr>
                <td colspan="6" class="meta-cell"><span class="meta-label">Date Officielle du Rapport :</span> ${esc(fullReportDateStr)}</td>
                <td colspan="6" class="meta-cell text-right"><span class="meta-label">Taux de Change Appliqué :</span> 1 $ = ${Formatters.formatFC(safeTaux)}</td>
              </tr>
              <tr>
                <td colspan="6" class="meta-cell"><span class="meta-label">Concepteur :</span> Arsène KAPEND A KALEND (Ingénieur Réseaux &amp; Développeur Mobile)</td>
                <td colspan="6" class="meta-cell text-right"><span class="meta-label">Ville :</span> Lubumbashi • Province du Haut-Katanga • RDC</td>
              </tr>
            </table>
            """.trimIndent()
        )

        // 2. Executive KPIs (FIN SAMEDI)
        sb.append(
            """
            <table>
              <tr><td colspan="12" class="section-header">TABLEAU DE BORD EXÉCUTIF • BILAN DE CLÔTURE HEBDOMADAIRE (FIN SAMEDI)</td></tr>
              <tr>
                <td colspan="2" class="kpi-title">ARTICLES GÉRÉS</td>
                <td colspan="2" class="kpi-title">TOTAL ENTRÉES</td>
                <td colspan="2" class="kpi-title">TOTAL ARTICLES VENDUS</td>
                <td colspan="2" class="kpi-title">CLÔTURE : RESTE EN STOCK</td>
                <td colspan="2" class="kpi-title">TOTAL CAISSE VENTES (FC / $)</td>
                <td colspan="2" class="kpi-title">VALEUR STOCK RESTANT (FC / $)</td>
              </tr>
              <tr>
                <td colspan="2" class="kpi-value">$totalCodes CODES</td>
                <td colspan="2" class="kpi-value">$totalPiecesEntrees pcs</td>
                <td colspan="2" class="kpi-value" style="color:#059669;">$totalPiecesVendues pcs</td>
                <td colspan="2" class="kpi-value">$totalPiecesRestantes pcs</td>
                <td colspan="2" class="kpi-value" style="color:#059669;">${Formatters.formatFC(totalCaisseFC)}<br/><span style="font-size:9pt;color:#065F46;">(~${Formatters.formatUSD(totalCaisseUSD)})</span></td>
                <td colspan="2" class="kpi-value" style="color:#D97706;">${Formatters.formatFC(totalValeurStockFC)}<br/><span style="font-size:9pt;color:#B45309;">(~${Formatters.formatUSD(totalValeurStockUSD)})</span></td>
              </tr>
            </table>
            """.trimIndent()
        )

        // 3. Chronological Lundi au Samedi
        sb.append(
            """
            <table>
              <tr><td colspan="8" class="section-header" style="background-color:#1E3A8A;">SUIVI CHRONOLOGIQUE : DU LUNDI AU SAMEDI (VENTES JOURNALIÈRES &amp; FIN SAMEDI)</td></tr>
              <tr>
                <th class="table-header">N°</th>
                <th class="table-header">JOUR &amp; DATE COMPLÈTE</th>
                <th class="table-header">STATUT DU CYCLE</th>
                <th class="table-header-green">ARTICLES VENDUS</th>
                <th class="table-header-green">MONTANT VENTES (FC)</th>
                <th class="table-header-green">MONTANT VENTES ($)</th>
                <th class="table-header-amber">ARRIVAGES DU JOUR</th>
                <th class="table-header">REMARQUE</th>
              </tr>
            """.trimIndent()
        )
        weekDays.forEachIndexed { idx, day ->
            val daySales = sales.filter { it.saleDate == day.isoDate }
            val qtySold = daySales.sumOf { it.quantitySold }
            val amountFC = daySales.sumOf { it.quantitySold * it.salePriceFC }
            val amountUSD = amountFC / safeTaux
            val qtyIn = allEntries.filter { it.arrivalDate == day.isoDate }.sumOf { it.quantity }
            val rowBg = when {
                day.isSaturday -> "background-color:#FEF3C7;"
                idx % 2 == 1 -> "background-color:#F8FAFC;"
                else -> "background-color:#FFFFFF;"
            }
            val label = if (day.isSaturday) {
                "<strong style='color:#92400E;'>Samedi ${day.fullDateFr} (Clôture de Semaine)</strong>"
            } else {
                "<strong>${day.dayName} ${day.fullDateFr}</strong>"
            }
            val badge = when {
                day.isSaturday -> "<span style='background-color:#F59E0B;color:#0F172A;padding:2px 6px;font-weight:bold;'>JOUR DE CLÔTURE</span>"
                day.isToday -> "<span style='background-color:#2563EB;color:#FFFFFF;padding:2px 6px;font-weight:bold;'>Aujourd'hui</span>"
                else -> "<span style='color:#64748B;'>Jour ouvrable</span>"
            }
            val note = if (day.isSaturday) {
                "Fin Samedi : Récapitulatif clôturé et stock restant vérifié"
            } else {
                "Ventes enregistrées le ${day.dayName.lowercase()}"
            }
            sb.append(
                """
                <tr style="$rowBg">
                  <td class="text-center">${idx + 1}</td>
                  <td class="text-left">$label</td>
                  <td class="text-center">$badge</td>
                  <td class="text-center" style="font-weight:bold;color:#065F46;">${if (qtySold > 0) "$qtySold pcs" else "0"}</td>
                  <td class="text-right" style="font-weight:bold;color:#065F46;">${Formatters.formatFC(amountFC)}</td>
                  <td class="text-right" style="color:#065F46;">${Formatters.formatUSD(amountUSD)}</td>
                  <td class="text-center" style="font-weight:bold;color:#B45309;">${if (qtyIn > 0) "+$qtyIn pcs" else "-"}</td>
                  <td class="text-left" style="font-size:9pt;color:#475569;">${esc(note)}</td>
                </tr>
                """.trimIndent()
            )
        }
        sb.append(
            """
              <tr class="total-row">
                <td colspan="3" class="text-left">FIN SAMEDI : TOTAL DE LA SEMAINE (ARTICLES VENDUS, MONTANT ET RESTE EN STOCK)</td>
                <td class="text-center total-green">$totalPiecesVendues pcs</td>
                <td class="text-right total-green">${Formatters.formatFC(totalCaisseFC)}</td>
                <td class="text-right total-green">${Formatters.formatUSD(totalCaisseUSD)}</td>
                <td class="text-center total-gold">$totalPiecesEntrees pcs</td>
                <td class="text-center total-gold">Reste : $totalPiecesRestantes pcs</td>
              </tr>
            </table>
            """.trimIndent()
        )

        // 4. 12-Column Stock Movement Sheet by CODE
        sb.append(
            """
            <table>
              <tr><td colspan="12" class="section-header">FEUILLE DE CALCUL : MOUVEMENT DE STOCK &amp; ÉTAT DES RAYONS PAR CODE</td></tr>
              <tr>
                <th class="table-header">N°</th>
                <th class="table-header">CODE ARTICLE</th>
                <th class="table-header">DATES COMPLÈTES DES ARRIVAGES (AVEC JOURS ÉCRITS)</th>
                <th class="table-header">TOTAL ENTRÉ</th>
                <th class="table-header-green">TOTAL VENDUS</th>
                <th class="table-header" style="background-color:#0F172A;">RESTE EN STOCK</th>
                <th class="table-header">ÉTAT STOCK</th>
                <th class="table-header">PRIX UNITAIRE (FC)</th>
                <th class="table-header-green">RECETTES VENTES (FC)</th>
                <th class="table-header-green">RECETTES (USD)</th>
                <th class="table-header">VALEUR RESTE (FC)</th>
                <th class="table-header">VALEUR RESTE (USD)</th>
              </tr>
            """.trimIndent()
        )
        summaries.forEachIndexed { idx, s ->
            val rowCls = if (idx % 2 == 1) "row-odd" else "row-even"
            val statusCls = when {
                s.remainingStock == 0 -> "status-out"
                s.remainingStock <= 2 -> "status-low"
                else -> "status-ok"
            }
            val statusLbl = when {
                s.remainingStock == 0 -> "RUPTURE (0)"
                s.remainingStock <= 2 -> "ALERTE (<=2)"
                else -> "EN STOCK"
            }
            sb.append(
                """
                <tr class="$rowCls">
                  <td class="text-center">${idx + 1}</td>
                  <td class="code-cell">${esc(s.code)}</td>
                  <td class="text-left" style="font-size:9.5pt;">${esc(s.arrivagesFormatted)}</td>
                  <td class="text-center" style="font-weight:bold;">${s.totalIn}</td>
                  <td class="text-center" style="font-weight:bold;color:#065F46;background-color:#F0FDF4;">${s.totalSold}</td>
                  <td class="text-center" style="font-weight:bold;color:${if (s.remainingStock == 0) "#DC2626" else "#0A3D8A"};background-color:#F8FAFC;">${s.remainingStock}</td>
                  <td class="$statusCls">$statusLbl</td>
                  <td class="text-right" style="font-weight:bold;">${Formatters.formatFC(s.unitPriceFC)}</td>
                  <td class="text-right" style="font-weight:bold;color:#065F46;background-color:#F0FDF4;">${Formatters.formatFC(s.totalSalesFC)}</td>
                  <td class="text-right" style="color:#065F46;background-color:#F0FDF4;">${Formatters.formatUSD(s.totalSalesUSD)}</td>
                  <td class="text-right" style="font-weight:bold;color:#0A3D8A;">${Formatters.formatFC(s.remainingValueFC)}</td>
                  <td class="text-right" style="color:#B45309;">${Formatters.formatUSD(s.remainingValueUSD)}</td>
                </tr>
                """.trimIndent()
            )
        }
        sb.append(
            """
              <tr class="total-row">
                <td colspan="3" class="text-left">TOTAL GÉNÉRAL SEMAINE (BILAN DE CLÔTURE FIN SAMEDI)</td>
                <td class="text-center total-gold">$totalPiecesEntrees</td>
                <td class="text-center total-green">$totalPiecesVendues pcs</td>
                <td class="text-center total-gold">$totalPiecesRestantes pcs</td>
                <td class="text-center">-</td>
                <td class="text-center">-</td>
                <td class="text-right total-green">${Formatters.formatFC(totalCaisseFC)}</td>
                <td class="text-right total-green">${Formatters.formatUSD(totalCaisseUSD)}</td>
                <td class="text-right total-gold">${Formatters.formatFC(totalValeurStockFC)}</td>
                <td class="text-right total-gold">${Formatters.formatUSD(totalValeurStockUSD)}</td>
              </tr>
            </table>
            """.trimIndent()
        )

        // 5. Complete Arrivals Journal with full French dates
        sb.append(
            """
            <table>
              <tr><td colspan="8" class="section-header-amber">RAPPORT D'ARRIVAGE COMPLET : JOURNAL DES ENTRÉES (DATES COMPLÈTES AVEC JOURS)</td></tr>
              <tr>
                <th class="table-header-amber">N°</th>
                <th class="table-header-amber">DATE COMPLÈTE AVEC NOM DU JOUR</th>
                <th class="table-header-amber">CODE ARTICLE</th>
                <th class="table-header-amber">QUANTITÉ ENTRÉE</th>
                <th class="table-header-amber">PRIX UNITAIRE (FC)</th>
                <th class="table-header-amber">VALEUR ARRIVAGE (FC)</th>
                <th class="table-header-amber">VALEUR (USD)</th>
                <th class="table-header-amber">BORDEREAU / OBSERVATION</th>
              </tr>
            """.trimIndent()
        )
        var totalArrQty = 0
        var totalArrFC = 0.0
        if (allEntries.isEmpty()) {
            sb.append(
                """<tr><td colspan="8" class="text-center" style="padding:14px;color:#64748B;">Aucun arrivage enregistré pour cette période.</td></tr>"""
            )
        } else {
            allEntries.forEachIndexed { idx, entry ->
                val rowCls = if (idx % 2 == 1) "row-odd" else "row-even"
                val dayName = Formatters.getDayNameFrench(entry.arrivalDate).lowercase()
                val dateColor = when (dayName) {
                    "samedi" -> "#B45309"
                    "vendredi" -> "#1E40AF"
                    else -> "#0F172A"
                }
                val montantFC = entry.quantity * entry.unitPriceFC
                totalArrQty += entry.quantity
                totalArrFC += montantFC
                sb.append(
                    """
                    <tr class="$rowCls">
                      <td class="text-center">${idx + 1}</td>
                      <td class="text-left" style="font-weight:bold;color:$dateColor;">${esc(Formatters.formatDateFullWithDay(entry.arrivalDate))}</td>
                      <td class="code-cell">${esc(entry.articleCode)}</td>
                      <td class="text-center" style="font-weight:bold;color:#065F46;">+${entry.quantity} pcs</td>
                      <td class="text-right" style="font-weight:bold;">${Formatters.formatFC(entry.unitPriceFC)}</td>
                      <td class="text-right" style="font-weight:bold;color:#0A3D8A;">${Formatters.formatFC(montantFC)}</td>
                      <td class="text-right" style="color:#B45309;">${Formatters.formatUSD(montantFC / safeTaux)}</td>
                      <td class="text-left" style="color:#64748B;">${esc(entry.note.ifBlank { "-" })}</td>
                    </tr>
                    """.trimIndent()
                )
            }
        }
        sb.append(
            """
              <tr class="total-row" style="background-color:#92400E;">
                <td colspan="3" class="text-left">TOTAL DE TOUS LES ARRIVAGES ENREGISTRÉS</td>
                <td class="text-center total-gold">$totalArrQty pcs</td>
                <td class="text-center">-</td>
                <td class="text-right total-gold">${Formatters.formatFC(totalArrFC)}</td>
                <td class="text-right total-gold">${Formatters.formatUSD(totalArrFC / safeTaux)}</td>
                <td class="text-center">-</td>
              </tr>
            </table>
            """.trimIndent()
        )

        // 6. Daily Sales Journal
        sb.append(
            """
            <table>
              <tr><td colspan="7" class="section-header-green">JOURNAL DES VENTES JOURNALIÈRES (DU LUNDI AU SAMEDI)</td></tr>
              <tr>
                <th class="table-header-green">N°</th>
                <th class="table-header-green">DATE DE VENTE (AVEC JOUR ÉCRIT)</th>
                <th class="table-header-green">CODE ARTICLE</th>
                <th class="table-header-green">QUANTITÉ VENDUE</th>
                <th class="table-header-green">PRIX UNITAIRE (FC)</th>
                <th class="table-header-green">TOTAL ENCAISSÉ (FC / USD)</th>
                <th class="table-header-green">CLIENT / NOTE</th>
              </tr>
            """.trimIndent()
        )
        if (allSales.isEmpty()) {
            sb.append(
                """<tr><td colspan="7" class="text-center" style="padding:14px;color:#64748B;">Aucune vente enregistrée pour le moment cette semaine.</td></tr>"""
            )
        } else {
            allSales.forEachIndexed { idx, sale ->
                val rowCls = if (idx % 2 == 1) "row-odd" else "row-even"
                val montantFC = sale.quantitySold * sale.salePriceFC
                sb.append(
                    """
                    <tr class="$rowCls">
                      <td class="text-center">${idx + 1}</td>
                      <td class="text-left" style="font-weight:bold;color:#065F46;">${esc(Formatters.formatDateFullWithDay(sale.saleDate))}</td>
                      <td class="code-cell">${esc(sale.articleCode)}</td>
                      <td class="text-center" style="font-weight:bold;color:#065F46;">${sale.quantitySold} pcs</td>
                      <td class="text-right" style="font-weight:bold;">${Formatters.formatFC(sale.salePriceFC)}</td>
                      <td class="text-right" style="font-weight:bold;color:#065F46;">${Formatters.formatFC(montantFC)} <span style="font-size:8.5pt;color:#64748B;">(~${Formatters.formatUSD(montantFC / safeTaux)})</span></td>
                      <td class="text-left" style="color:#64748B;">${esc(sale.note.ifBlank { "-" })}</td>
                    </tr>
                    """.trimIndent()
                )
            }
        }
        sb.append(
            """
              <tr class="total-row" style="background-color:#065F46;">
                <td colspan="3" class="text-left">TOTAL DES VENTES DE LA SEMAINE (FIN SAMEDI)</td>
                <td class="text-center total-green">$totalPiecesVendues pcs</td>
                <td class="text-center">-</td>
                <td class="text-right total-green">${Formatters.formatFC(totalCaisseFC)} (~${Formatters.formatUSD(totalCaisseUSD)})</td>
                <td class="text-center">${articles.size} codes</td>
              </tr>
            </table>
            """.trimIndent()
        )

        // 7. Footer & Contacts
        sb.append(
            """
            <table>
              <tr>
                <td colspan="12" class="footer-note">
                  <strong>Document officiel généré par MOUVEMENT DE STOCK BOUTIQUE PRO • Édition Lubumbashi</strong><br/>
                  Solution 100% Hors-Ligne conçue par <strong>KAPEND A KALEND Arsène</strong> • Ingénieur Réseaux &amp; Développeur Mobile<br/>
                  Contact : (+243) 977 811 446 | arsenekapendakalend@gmail.com • Ville de Lubumbashi, République Démocratique du Congo
                </td>
              </tr>
            </table>
            </body>
            </html>
            """.trimIndent()
        )

        return sb.toString()
    }

    private fun esc(value: String): String {
        return value
            .replace("&", "&amp;")
            .replace("<", "&lt;")
            .replace(">", "&gt;")
            .replace("\"", "&quot;")
    }
}
