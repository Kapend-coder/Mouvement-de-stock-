import { StockItem, StockSale, CodeStockSummary } from '../types';
import {
  formatFC,
  formatUSD,
  formatDateFullWithDay,
  formatDateWithDay,
  getTodayDate,
  getDayNameFrench,
  getWeekDays
} from './formatters';

interface ExportExcelParams {
  items: StockItem[];
  sales: StockSale[];
  summaries: CodeStockSummary[];
  taux: number;
  reportDate?: string;
  reportTitle?: string;
}

/**
 * Génère et télécharge un classeur Microsoft Excel (.xls) richement stylé et ultra-professionnel
 * - Palette Corporate : Bleu Royal Sombre (#0A3D8A), Or/Ambre Impérial (#D97706), Vert Émeraude (#059669)
 * - Bordures fines nettes, cellules formatées, alignements typographiques soignés
 * - Décomposition journalière DU LUNDI AU SAMEDI avec FIN SAMEDI (nombre d'articles vendus, montant, reste en stock)
 * - Journal des Arrivages avec DATES COMPLÈTES (nom du jour en toutes lettres, ex: "Vendredi 09/10/2026")
 * - Bilan de Clôture Hebdomadaire conforme aux spécifications de Lubumbashi
 */
export function exportProfessionalExcelReport({
  items,
  sales,
  summaries,
  taux,
  reportDate = getTodayDate(),
  reportTitle = 'MOUVEMENT DE STOCK & RAPPORT DES ARRIVAGES'
}: ExportExcelParams): void {
  const safeTaux = taux > 0 ? taux : 2850;
  const fullReportDateStr = formatDateWithDay(reportDate);

  // Totaux globaux
  const totalCodes = summaries.length;
  const totalPiecesEntrees = summaries.reduce((s, it) => s + it.totalIn, 0);
  const totalPiecesVendues = summaries.reduce((s, it) => s + it.totalSold, 0);
  const totalPiecesRestantes = summaries.reduce((s, it) => s + it.remainingStock, 0);

  const totalCaisseFC = summaries.reduce((s, it) => s + it.totalSalesFC, 0);
  const totalCaisseUSD = totalCaisseFC / safeTaux;

  const totalValeurStockFC = summaries.reduce((s, it) => s + it.remainingValueFC, 0);
  const totalValeurStockUSD = totalValeurStockFC / safeTaux;

  // Calcul des ventes et statistiques par jour pour la semaine (Lundi au Samedi)
  const weekDays = getWeekDays(reportDate);
  const weekDayStats = weekDays.map((wDay) => {
    const daySales = sales.filter((s) => s.date === wDay.date);
    const dayPiecesSold = daySales.reduce((sum, s) => sum + Number(s.qte || 0), 0);
    const dayAmountFC = daySales.reduce(
      (sum, s) => sum + Number(s.qte || 0) * Number(s.prixVenteFC || 0),
      0
    );
    const dayAmountUSD = dayAmountFC / safeTaux;

    const dayEntries = items.flatMap(i => i.entries).filter(e => e.date === wDay.date);
    const dayPiecesIn = dayEntries.reduce((sum, e) => sum + Number(e.qte || 0), 0);

    return {
      ...wDay,
      dayPiecesSold,
      dayAmountFC,
      dayAmountUSD,
      dayPiecesIn
    };
  });

  // Extraction de tous les arrivages individuels pour le Journal Officiel des Arrivages
  const allEntriesList: {
    code: string;
    date: string;
    dateFullWithDay: string;
    dayName: string;
    qte: number;
    prixFC: number;
    montantFC: number;
    montantUSD: number;
    note: string;
  }[] = [];

  items.forEach((item) => {
    item.entries.forEach((entry) => {
      const montantFC = Number(entry.qte || 0) * Number(entry.prixFC || 0);
      allEntriesList.push({
        code: item.code,
        date: entry.date,
        dateFullWithDay: formatDateFullWithDay(entry.date),
        dayName: getDayNameFrench(entry.date),
        qte: Number(entry.qte || 0),
        prixFC: Number(entry.prixFC || 0),
        montantFC,
        montantUSD: montantFC / safeTaux,
        note: entry.note || '-'
      });
    });
  });

  // Trier les arrivages par date décroissante puis par code
  allEntriesList.sort((a, b) => b.date.localeCompare(a.date) || a.code.localeCompare(b.code));

  // Extraction de toutes les ventes pour le Journal des Ventes
  const allSalesList = [...sales].sort((a, b) => b.date.localeCompare(a.date));

  // Construction du code HTML / XML pour Microsoft Excel avec styles professionnels
  const excelHTML = `
<html xmlns:o="urn:schemas-microsoft-com:office:office" xmlns:x="urn:schemas-microsoft-com:office:excel" xmlns="http://www.w3.org/TR/REC-html40">
<head>
  <meta http-equiv="Content-Type" content="text/html; charset=utf-8" />
  <!--[if gte mso 9]>
  <xml>
    <x:ExcelWorkbook>
      <x:ExcelWorksheets>
        <x:ExcelWorksheet>
          <x:Name>Mouvement Stock & Arrivages</x:Name>
          <x:WorksheetOptions>
            <x:DisplayGridlines/>
          </x:WorksheetOptions>
        </x:ExcelWorksheet>
      </x:ExcelWorksheets>
    </x:ExcelWorkbook>
  </xml>
  <![endif]-->
  <style>
    body { font-family: 'Segoe UI', Calibri, Arial, Helvetica, sans-serif; font-size: 10.5pt; color: #0F172A; }
    table { border-collapse: collapse; width: 100%; margin-bottom: 24px; }
    th, td { border: 1px solid #CBD5E1; padding: 7px 10px; font-size: 10pt; }
    
    .title-banner { background-color: #0A3D8A; color: #FFFFFF; font-size: 16pt; font-weight: bold; text-align: center; padding: 14px; }
    .sub-banner { background-color: #082F6C; color: #F59E0B; font-size: 11pt; font-weight: bold; text-align: center; padding: 8px; }
    .meta-cell { background-color: #F8FAFC; font-size: 10pt; color: #334155; }
    .meta-label { font-weight: bold; color: #0A3D8A; }
    
    .section-header { background-color: #0A3D8A; color: #FFFFFF; font-size: 12pt; font-weight: bold; padding: 9px; }
    .section-header-amber { background-color: #B45309; color: #FFFFFF; font-size: 12pt; font-weight: bold; padding: 9px; }
    .section-header-green { background-color: #065F46; color: #FFFFFF; font-size: 12pt; font-weight: bold; padding: 9px; }
    
    .table-header { background-color: #1E3A8A; color: #FFFFFF; font-weight: bold; font-size: 9.5pt; text-align: center; vertical-align: middle; }
    .table-header-green { background-color: #065F46; color: #FFFFFF; font-weight: bold; font-size: 9.5pt; text-align: center; }
    .table-header-amber { background-color: #92400E; color: #FFFFFF; font-weight: bold; font-size: 9.5pt; text-align: center; }
    
    .row-even { background-color: #FFFFFF; }
    .row-odd { background-color: #F8FAFC; }
    .row-highlight-sat { background-color: #FEF3C7; font-weight: bold; }
    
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
    
    .kpi-title { background-color: #F1F5F9; font-weight: bold; color: #475569; font-size: 9.5pt; text-align: center; }
    .kpi-value { background-color: #FFFFFF; font-size: 13pt; font-weight: bold; text-align: center; color: #0A3D8A; }
    .kpi-green { color: #059669; }
    .kpi-gold { color: #D97706; }
    
    .footer-note { font-size: 9pt; color: #64748B; text-align: center; padding: 12px; font-style: italic; background-color: #F8FAFC; }
  </style>
</head>
<body>

  <!-- 1. EN-TÊTE OFFICIEL DE L'ÉDITION LUBUMBASHI -->
  <table>
    <tr>
      <td colspan="12" class="title-banner">
        MOUVEMENT DE STOCK BOUTIQUE PRO • ÉDITION LUBUMBASHI (RDC)
      </td>
    </tr>
    <tr>
      <td colspan="12" class="sub-banner">
        ${reportTitle.toUpperCase()} • CONFORME GESTION FINANCIÈRE & STOCK HORS-LIGNE
      </td>
    </tr>
    <tr>
      <td colspan="6" class="meta-cell">
        <span class="meta-label">📅 Date Officielle du Rapport :</span> ${fullReportDateStr}
      </td>
      <td colspan="6" class="meta-cell text-right">
        <span class="meta-label">💱 Taux de Change Appliqué :</span> 1 $ = ${safeTaux.toLocaleString('fr-FR')} FC
      </td>
    </tr>
    <tr>
      <td colspan="6" class="meta-cell">
        <span class="meta-label">👨‍💻 Concepteur :</span> Arsène KAPEND A KALEND (Ingénieur Réseaux & Développeur Mobile)
      </td>
      <td colspan="6" class="meta-cell text-right">
        <span class="meta-label">📍 Ville :</span> Lubumbashi • Province du Haut-Katanga • RDC
      </td>
    </tr>
  </table>

  <!-- 2. TABLEAU DE BORD & SYNTHÈSE EXÉCUTIVE FIN SAMEDI -->
  <table>
    <tr>
      <td colspan="12" class="section-header">
        📊 TABLEAU DE BORD EXÉCUTIF • BILAN DE CLÔTURE HEBDOMADAIRE (FIN SAMEDI)
      </td>
    </tr>
    <tr>
      <td colspan="2" class="kpi-title">ARTICLES GÉRÉS</td>
      <td colspan="2" class="kpi-title">TOTAL INITIAL ENTRÉ</td>
      <td colspan="2" class="kpi-title">TOTAL ARTICLES VENDUS</td>
      <td colspan="2" class="kpi-title">CLÔTURE : RESTE EN STOCK</td>
      <td colspan="2" class="kpi-title">TOTAL CAISSE VENTES (FC / $)</td>
      <td colspan="2" class="kpi-title">VALEUR STOCK RESTANT (FC / $)</td>
    </tr>
    <tr>
      <td colspan="2" class="kpi-value">${totalCodes} CODES</td>
      <td colspan="2" class="kpi-value">${totalPiecesEntrees.toLocaleString('fr-FR')} pcs</td>
      <td colspan="2" class="kpi-value kpi-green">${totalPiecesVendues.toLocaleString('fr-FR')} pcs</td>
      <td colspan="2" class="kpi-value">${totalPiecesRestantes.toLocaleString('fr-FR')} pcs</td>
      <td colspan="2" class="kpi-value kpi-green">
        ${formatFC(totalCaisseFC)}<br/><span style="font-size:9.5pt; color:#065F46;">(∼${formatUSD(totalCaisseUSD)})</span>
      </td>
      <td colspan="2" class="kpi-value kpi-gold">
        ${formatFC(totalValeurStockFC)}<br/><span style="font-size:9.5pt; color:#B45309;">(∼${formatUSD(totalValeurStockUSD)})</span>
      </td>
    </tr>
  </table>

  <!-- 3. CALENDRIER DE LA SEMAINE : DU LUNDI AU SAMEDI AVEC DATES COMPLÈTES ET FIN SAMEDI -->
  <table>
    <tr>
      <td colspan="8" class="section-header" style="background-color: #1E3A8A;">
        📅 SUIVI CHRONOLOGIQUE : DU LUNDI AU SAMEDI (VENTES JOURNALIÈRES & FIN SAMEDI)
      </td>
    </tr>
    <tr>
      <th class="table-header" style="width: 50px;">N°</th>
      <th class="table-header" style="width: 220px;">JOUR & DATE COMPLÈTE</th>
      <th class="table-header" style="width: 140px;">STATUT DU CYCLE</th>
      <th class="table-header-green" style="width: 120px;">ARTICLES VENDUS</th>
      <th class="table-header-green" style="width: 160px;">MONTANT VENTES (FC)</th>
      <th class="table-header-green" style="width: 130px;">MONTANT VENTES ($)</th>
      <th class="table-header-amber" style="width: 120px;">ARRIVAGES DU JOUR</th>
      <th class="table-header" style="width: 160px;">REMARQUE</th>
    </tr>

    ${weekDayStats
      .map((day, idx) => {
        const isSat = day.isSaturday;
        const rowBg = isSat ? 'background-color: #FEF3C7;' : idx % 2 === 1 ? 'background-color: #F8FAFC;' : 'background-color: #FFFFFF;';
        const dayLabel = isSat
          ? `<strong style="color: #92400E;">Samedi ${day.fullDateFormatted} (Clôture de Semaine)</strong>`
          : `<strong>${day.dayName} ${day.fullDateFormatted}</strong>`;
        const statusBadge = isSat
          ? `<span style="background-color: #F59E0B; color: #0F172A; padding: 2px 6px; font-weight: bold; border-radius: 4px;">JOUR DE CLÔTURE</span>`
          : day.isToday
          ? `<span style="background-color: #2563EB; color: #FFFFFF; padding: 2px 6px; font-weight: bold; border-radius: 4px;">Aujourd'hui</span>`
          : `<span style="color: #64748B;">Jour ouvrable</span>`;

        return `
    <tr style="${rowBg}">
      <td class="text-center" style="color: #64748B; font-weight: bold;">${idx + 1}</td>
      <td class="text-left">${dayLabel}</td>
      <td class="text-center">${statusBadge}</td>
      <td class="text-center" style="font-weight: bold; color: #065F46; font-size: 11pt;">${day.dayPiecesSold > 0 ? `${day.dayPiecesSold} pcs` : '0'}</td>
      <td class="text-right" style="font-weight: bold; color: #065F46;">${formatFC(day.dayAmountFC)}</td>
      <td class="text-right" style="color: #065F46;">${formatUSD(day.dayAmountUSD)}</td>
      <td class="text-center" style="font-weight: bold; color: #B45309;">${day.dayPiecesIn > 0 ? `+${day.dayPiecesIn} pcs` : '-'}</td>
      <td class="text-left" style="font-size: 9pt; color: #475569;">
        ${isSat ? 'Fin Samedi : Récapitulatif clôturé et stock restant vérifié' : `Ventes enregistrées le ${day.dayName.toLowerCase()}`}
      </td>
    </tr>
        `;
      })
      .join('')}

    <!-- LIGNE DE BILAN FIN SAMEDI -->
    <tr class="total-row" style="background-color: #0A3D8A;">
      <td colspan="3" class="text-left" style="padding-left: 14px; font-size: 11pt;">
        🏆 FIN SAMEDI : TOTAL DE LA SEMAINE (ARTICLES VENDUS, MONTANT ET RESTE EN STOCK)
      </td>
      <td class="text-center total-green" style="font-size: 11.5pt;">${totalPiecesVendues} pcs</td>
      <td class="text-right total-green" style="font-size: 11.5pt;">${formatFC(totalCaisseFC)}</td>
      <td class="text-right total-green" style="font-size: 11.5pt;">${formatUSD(totalCaisseUSD)}</td>
      <td class="text-center total-gold">${totalPiecesEntrees} pcs</td>
      <td class="text-center total-gold" style="font-size: 11pt;">Reste : ${totalPiecesRestantes} pcs</td>
    </tr>
  </table>

  <!-- 4. FEUILLE DE CALCUL PRINCIPALE : MOUVEMENT DE STOCK PAR CODE -->
  <table>
    <tr>
      <td colspan="12" class="section-header">
        📋 FEUILLE DE CALCUL : MOUVEMENT DE STOCK & ÉTAT DES RAYONS PAR CODE
      </td>
    </tr>
    <tr>
      <th class="table-header" style="width: 40px;">N°</th>
      <th class="table-header" style="width: 120px;">CODE ARTICLE</th>
      <th class="table-header" style="width: 300px;">DATES COMPLÈTES DES ARRIVAGES (AVEC JOURS ÉCRITS)</th>
      <th class="table-header" style="width: 80px;">STOCK INITIAL</th>
      <th class="table-header-green" style="width: 80px;">TOTAL VENDUS</th>
      <th class="table-header" style="width: 90px; background-color:#0F172A;">RESTE EN STOCK</th>
      <th class="table-header" style="width: 90px;">ÉTAT STOCK</th>
      <th class="table-header" style="width: 110px;">PRIX DE VENTE (FC)</th>
      <th class="table-header-green" style="width: 130px;">RECETTES VENTES (FC)</th>
      <th class="table-header-green" style="width: 110px;">RECETTES (USD)</th>
      <th class="table-header" style="width: 130px;">VALEUR RESTE (FC)</th>
      <th class="table-header" style="width: 110px;">VALEUR RESTE (USD)</th>
    </tr>

    ${summaries
      .map((item, idx) => {
        const isOdd = idx % 2 === 1;
        const rowClass = isOdd ? 'row-odd' : 'row-even';
        const isZero = item.remainingStock === 0;
        const isLow = item.remainingStock > 0 && item.remainingStock <= 2;
        const statusClass = isZero ? 'status-out' : isLow ? 'status-low' : 'status-ok';
        const statusLabel = isZero ? 'RUPTURE (0)' : isLow ? 'ALERTE (≤2)' : 'EN STOCK';

        return `
    <tr class="${rowClass}">
      <td class="text-center" style="color: #64748B;">${idx + 1}</td>
      <td class="code-cell">${item.code}</td>
      <td class="text-left" style="font-size: 9.5pt;">${item.arrivagesFormatted}</td>
      <td class="text-center" style="font-weight: bold;">${item.totalIn}</td>
      <td class="text-center" style="font-weight: bold; color: #065F46; background-color: #F0FDF4;">${item.totalSold}</td>
      <td class="text-center" style="font-weight: bold; font-size: 11pt; color: ${isZero ? '#DC2626' : '#0A3D8A'}; background-color: #F8FAFC;">${item.remainingStock}</td>
      <td class="${statusClass}">${statusLabel}</td>
      <td class="text-right" style="font-weight: bold;">${formatFC(item.prixFC)}</td>
      <td class="text-right" style="font-weight: bold; color: #065F46; background-color: #F0FDF4;">${formatFC(item.totalSalesFC)}</td>
      <td class="text-right" style="color: #065F46; background-color: #F0FDF4;">${formatUSD(item.totalSalesUSD)}</td>
      <td class="text-right" style="font-weight: bold; color: #0A3D8A;">${formatFC(item.remainingValueFC)}</td>
      <td class="text-right" style="color: #B45309;">${formatUSD(item.remainingValueUSD)}</td>
    </tr>
        `;
      })
      .join('')}

    <!-- LIGNE DE TOTAUX FIN SAMEDI -->
    <tr class="total-row">
      <td colspan="3" class="text-left" style="padding-left: 14px;">
        TOTAL GÉNÉRAL SEMAINE (BILAN DE CLÔTURE FIN SAMEDI)
      </td>
      <td class="text-center total-gold">${totalPiecesEntrees}</td>
      <td class="text-center total-green">${totalPiecesVendues} pcs</td>
      <td class="text-center total-gold" style="font-size: 11.5pt;">${totalPiecesRestantes} pcs</td>
      <td class="text-center">-</td>
      <td class="text-center">-</td>
      <td class="text-right total-green">${formatFC(totalCaisseFC)}</td>
      <td class="text-right total-green">${formatUSD(totalCaisseUSD)}</td>
      <td class="text-right total-gold">${formatFC(totalValeurStockFC)}</td>
      <td class="text-right total-gold">${formatUSD(totalValeurStockUSD)}</td>
    </tr>
  </table>

  <!-- 5. RAPPORT D'ARRIVAGE COMPLET (JOURNAL OFFICIEL DES APPROVISIONNEMENTS DU LUNDI AU SAMEDI) -->
  <table>
    <tr>
      <td colspan="8" class="section-header-amber">
        📦 RAPPORT D'ARRIVAGE COMPLET : JOURNAL DES ENTRÉES DU LUNDI AU SAMEDI (DATES COMPLÈTES AVEC JOURS)
      </td>
    </tr>
    <tr>
      <th class="table-header-amber" style="width: 40px;">N°</th>
      <th class="table-header-amber" style="width: 240px;">DATE COMPLÈTE AVEC NOM DU JOUR</th>
      <th class="table-header-amber" style="width: 130px;">CODE ARTICLE</th>
      <th class="table-header-amber" style="width: 100px;">QUANTITÉ ENTRÉE</th>
      <th class="table-header-amber" style="width: 130px;">PRIX UNITAIRE (FC)</th>
      <th class="table-header-amber" style="width: 150px;">VALEUR ARRIVAGE (FC)</th>
      <th class="table-header-amber" style="width: 120px;">VALEUR (USD)</th>
      <th class="table-header-amber" style="width: 180px;">BORDEREAU / OBSERVATION</th>
    </tr>

    ${
      allEntriesList.length === 0
        ? `
    <tr>
      <td colspan="8" class="text-center" style="padding: 16px; color: #64748B;">
        Aucun arrivage enregistré dans le système pour cette période.
      </td>
    </tr>
        `
        : allEntriesList
            .map((entry, idx) => {
              const isOdd = idx % 2 === 1;
              const rowClass = isOdd ? 'row-odd' : 'row-even';
              const dayLower = entry.dayName.toLowerCase();
              const isFriday = dayLower === 'vendredi';
              const isSaturday = dayLower === 'samedi';

              return `
    <tr class="${rowClass}">
      <td class="text-center" style="color: #64748B;">${idx + 1}</td>
      <td class="text-left" style="font-weight: bold; color: ${isSaturday ? '#B45309' : isFriday ? '#1E40AF' : '#0F172A'};">
        ${entry.dateFullWithDay}
      </td>
      <td class="code-cell">${entry.code}</td>
      <td class="text-center" style="font-weight: bold; font-size: 10.5pt; color: #065F46;">+${entry.qte} pcs</td>
      <td class="text-right" style="font-weight: bold;">${formatFC(entry.prixFC)}</td>
      <td class="text-right" style="font-weight: bold; color: #0A3D8A;">${formatFC(entry.montantFC)}</td>
      <td class="text-right" style="color: #B45309;">${formatUSD(entry.montantUSD)}</td>
      <td class="text-left" style="color: #64748B;">${entry.note}</td>
    </tr>
              `;
            })
            .join('')
    }

    <!-- LIGNE DE TOTAL DES ARRIVAGES -->
    <tr class="total-row" style="background-color: #92400E;">
      <td colspan="3" class="text-left" style="padding-left: 14px;">
        TOTAL DE TOUS LES ARRIVAGES ENREGISTRÉS
      </td>
      <td class="text-center total-gold">
        ${allEntriesList.reduce((s, e) => s + e.qte, 0)} pcs
      </td>
      <td class="text-center">-</td>
      <td class="text-right total-gold">
        ${formatFC(allEntriesList.reduce((s, e) => s + e.montantFC, 0))}
      </td>
      <td class="text-right total-gold">
        ${formatUSD(allEntriesList.reduce((s, e) => s + e.montantUSD, 0))}
      </td>
      <td class="text-center">-</td>
    </tr>
  </table>

  <!-- 6. JOURNAL RÉCAPITULATIF DES VENTES JOURNALIÈRES (DU LUNDI AU SAMEDI) -->
  <table>
    <tr>
      <td colspan="6" class="section-header-green">
        💰 JOURNAL DES VENTES JOURNALIÈRES (DU LUNDI AU SAMEDI)
      </td>
    </tr>
    <tr>
      <th class="table-header-green" style="width: 40px;">N°</th>
      <th class="table-header-green" style="width: 240px;">DATE DE VENTE (AVEC JOUR ÉCRIT)</th>
      <th class="table-header-green" style="width: 140px;">CODE ARTICLE</th>
      <th class="table-header-green" style="width: 100px;">QUANTITÉ VENDUE</th>
      <th class="table-header-green" style="width: 140px;">PRIX UNITAIRE (FC)</th>
      <th class="table-header-green" style="width: 180px;">TOTAL ENCAISSÉ (FC / USD)</th>
    </tr>

    ${
      allSalesList.length === 0
        ? `
    <tr>
      <td colspan="6" class="text-center" style="padding: 16px; color: #64748B;">
        Aucune vente enregistrée pour le moment cette semaine.
      </td>
    </tr>
        `
        : allSalesList
            .map((sale, idx) => {
              const isOdd = idx % 2 === 1;
              const rowClass = isOdd ? 'row-odd' : 'row-even';
              const montantFC = Number(sale.qte || 0) * Number(sale.prixVenteFC || 0);
              const montantUSD = montantFC / safeTaux;

              return `
    <tr class="${rowClass}">
      <td class="text-center" style="color: #64748B;">${idx + 1}</td>
      <td class="text-left" style="font-weight: bold; color: #065F46;">
        ${formatDateFullWithDay(sale.date)}
      </td>
      <td class="code-cell">${sale.code}</td>
      <td class="text-center" style="font-weight: bold; color: #065F46;">${sale.qte} pcs</td>
      <td class="text-right" style="font-weight: bold;">${formatFC(sale.prixVenteFC)}</td>
      <td class="text-right" style="font-weight: bold; color: #065F46;">
        ${formatFC(montantFC)} <span style="font-size:8.5pt; color:#64748B;">(∼${formatUSD(montantUSD)})</span>
      </td>
    </tr>
              `;
            })
            .join('')
    }

    <tr class="total-row" style="background-color: #065F46;">
      <td colspan="3" class="text-left" style="padding-left: 14px;">
        TOTAL DES VENTES DE LA SEMAINE (FIN SAMEDI)
      </td>
      <td class="text-center total-green">${totalPiecesVendues} pcs</td>
      <td class="text-center">-</td>
      <td class="text-right total-green">
        ${formatFC(totalCaisseFC)} (∼${formatUSD(totalCaisseUSD)})
      </td>
    </tr>
  </table>

  <!-- 7. PIED DE PAGE & SIGNATURE DU CONCEPTEUR -->
  <table>
    <tr>
      <td colspan="12" class="footer-note">
        <strong>Document officiel généré par MOUVEMENT DE STOCK BOUTIQUE PRO • Édition Lubumbashi</strong><br/>
        Solution 100% Hors-Ligne conçue par <strong>KAPEND A KALEND Arsène</strong> • Ingénieur Réseaux & Développeur Mobile<br/>
        Contact : (+243) 977 811 446 | arsenekapendakalend@gmail.com • Ville de Lubumbashi, République Démocratique du Congo
      </td>
    </tr>
  </table>

</body>
</html>
  `;

  // Télécharger le document Excel avec MIME type officiel .xls
  const blob = new Blob(['\uFEFF' + excelHTML], {
    type: 'application/vnd.ms-excel;charset=utf-8;'
  });
  const url = URL.createObjectURL(blob);
  const link = document.createElement('a');
  link.href = url;
  link.download = `Stock_Boutique_Pro_Lubumbashi_${reportDate}.xls`;
  document.body.appendChild(link);
  link.click();
  document.body.removeChild(link);
  URL.revokeObjectURL(url);
}
