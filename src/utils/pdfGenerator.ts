import jsPDF from 'jspdf';
import autoTable from 'jspdf-autotable';
import { CodeStockSummary } from '../types';
import { formatFC, formatUSD, formatDateFull, formatDateWithDay } from './formatters';

interface ExportPDFParams {
  items: CodeStockSummary[];
  taux: number;
  clotureDate?: string;
  isExample?: boolean;
}

/**
 * Générateur PDF professionnel haute lisibilité
 * Fond blanc pur, contraste maximal, texte net et sans fond bleu foncé illisible
 */
export function generateStockCloturePDF({
  items,
  taux,
  clotureDate = new Date().toISOString().split('T')[0],
  isExample = false
}: ExportPDFParams): void {
  // Format A4 paysage pour affichage optimal des 8 colonnes
  const doc = new jsPDF({
    orientation: 'landscape',
    unit: 'mm',
    format: 'a4'
  });

  const pageWidth = doc.internal.pageSize.getWidth();
  const pageHeight = doc.internal.pageSize.getHeight();

  // 1. En-tête sur fond blanc avec ligne d'accentuation dorée
  // Titre principal en bleu marine foncé très net
  doc.setTextColor(10, 61, 138); // #0a3d8a
  doc.setFont('helvetica', 'bold');
  doc.setFontSize(15);
  doc.text('MOUVEMENT DE STOCK BOUTIQUE PRO - LUBUMBASHI', 14, 14);

  // Sous-titre en gris ardoise lisible
  doc.setFont('helvetica', 'normal');
  doc.setFontSize(9);
  doc.setTextColor(71, 85, 105); // #475569
  doc.text('RAPPORT OFFICIEL DE GESTION DE STOCK & CLÔTURE HEBDOMADAIRE (FIN SAMEDI)', 14, 20);

  // Boîte récapitulative à droite (Date & Taux du jour)
  doc.setFillColor(248, 250, 252); // gris très clair
  doc.setDrawColor(203, 213, 225); // bordure douce
  doc.roundedRect(pageWidth - 105, 8, 91, 16, 2, 2, 'FD');

  doc.setFont('helvetica', 'bold');
  doc.setFontSize(8.5);
  doc.setTextColor(15, 23, 42); // noir profond
  doc.text(`Date : ${formatDateWithDay(clotureDate)}`, pageWidth - 101, 14);

  doc.setFont('helvetica', 'normal');
  doc.setFontSize(8.5);
  doc.setTextColor(51, 65, 85);
  doc.text(`Taux appliqué : 1 $ = ${taux.toLocaleString('fr-FR')} FC`, pageWidth - 101, 20);

  // Ligne de séparation élégante dorée / ambre
  doc.setDrawColor(245, 158, 11); // #f59e0b
  doc.setLineWidth(0.8);
  doc.line(14, 27, pageWidth - 14, 27);

  let startY = 32;

  // Bandeau d'avertissement si inventaire vierge (modèle d'exemple)
  if (items.length === 0 || isExample) {
    doc.setFillColor(254, 243, 199); // jaune ambre clair
    doc.setDrawColor(245, 158, 11);
    doc.roundedRect(14, startY, pageWidth - 28, 8, 1.5, 1.5, 'FD');
    doc.setTextColor(146, 64, 14); // ambre foncé
    doc.setFont('helvetica', 'bold');
    doc.setFontSize(8);
    doc.text('MODE MODÈLE D\'EXEMPLE : Votre stock actuel est vierge. Voici un aperçu du format officiel de clôture.', 18, startY + 5.5);
    startY += 12;
  }

  // Préparation des données du tableau
  const tableData: any[] = [];
  let grandTotalIn = 0;
  let grandTotalSold = 0;
  let grandTotalRemaining = 0;
  let grandTotalSalesFC = 0;
  let grandTotalRemainingFC = 0;

  if (items.length === 0 || isExample) {
    // Exemple spécifié dans le cahier des charges
    const exPrixFC = 25000;
    const exSalesFC = 200000;
    const exResteFC = 250000;
    tableData.push([
      'Ex: 2530 (Modèle)',
      '0',
      '06/10: 12, 08/10: 6',
      '18',
      '8',
      '10',
      `${formatFC(exSalesFC)}\n(∼${formatUSD(exSalesFC / taux)})`,
      `${formatFC(exResteFC)}\n(∼${formatUSD(exResteFC / taux)})`
    ]);

    grandTotalIn = 18;
    grandTotalSold = 8;
    grandTotalRemaining = 10;
    grandTotalSalesFC = exSalesFC;
    grandTotalRemainingFC = exResteFC;
  } else {
    items.forEach((item) => {
      grandTotalIn += item.totalIn;
      grandTotalSold += item.totalSold;
      grandTotalRemaining += item.remainingStock;
      grandTotalSalesFC += item.totalSalesFC;
      grandTotalRemainingFC += item.remainingValueFC;

      tableData.push([
        `CODE ${item.code}`,
        item.initialStock.toString(),
        item.arrivagesFormatted || 'Aucun',
        item.totalIn.toString(),
        item.totalSold.toString(),
        item.remainingStock.toString(),
        `${formatFC(item.totalSalesFC)}\n(∼${formatUSD(item.totalSalesUSD)})`,
        `${formatFC(item.remainingValueFC)}\n(∼${formatUSD(item.remainingValueUSD)})`
      ]);
    });
  }

  const grandTotalSalesUSD = grandTotalSalesFC / (taux > 0 ? taux : 2270);
  const grandTotalRemainingUSD = grandTotalRemainingFC / (taux > 0 ? taux : 2270);

  // Construction du tableau avec CONTRASTE MAXIMAL (fond clair, texte noir net)
  autoTable(doc, {
    startY: startY,
    head: [[
      'CODE PRODUIT',
      'DÉBUT',
      'ARRIVAGES (DATES & QTÉ)',
      'TOTAL ENTRÉES',
      'VENDU',
      'CLÔTURE (RESTE)',
      'ARGENT VENDU (FC / USD)',
      'VALEUR RESTE (FC / USD)'
    ]],
    body: tableData,
    foot: [[
      'FIN SAMEDI (TOTAL)',
      '-',
      `${items.length || 1} CODE(S)`,
      `${grandTotalIn} pcs`,
      `${grandTotalSold} pcs`,
      `${grandTotalRemaining} pcs`,
      `${formatFC(grandTotalSalesFC)}\n${formatUSD(grandTotalSalesUSD)}`,
      `${formatFC(grandTotalRemainingFC)}\n${formatUSD(grandTotalRemainingUSD)}`
    ]],
    theme: 'grid',
    headStyles: {
      fillColor: [241, 245, 249], // Gris clair perle très doux #f1f5f9
      textColor: [15, 23, 42],    // Noir ardoise profond #0f172a (100% LISIBLE)
      fontStyle: 'bold',
      fontSize: 8,
      halign: 'center',
      valign: 'middle',
      lineWidth: 0.2,
      lineColor: [203, 213, 225]
    },
    bodyStyles: {
      fontSize: 8,
      textColor: [30, 41, 59], // Gris-noir lisible
      valign: 'middle',
      cellPadding: 2.5,
      lineWidth: 0.1,
      lineColor: [226, 232, 240]
    },
    columnStyles: {
      0: { fontStyle: 'bold', halign: 'left', cellWidth: 32, textColor: [10, 61, 138] },
      1: { halign: 'center', cellWidth: 16 },
      2: { halign: 'left', cellWidth: 58 },
      3: { halign: 'center', fontStyle: 'bold', cellWidth: 24 },
      4: { halign: 'center', cellWidth: 20 },
      5: { halign: 'center', fontStyle: 'bold', cellWidth: 26, textColor: [10, 61, 138], fillColor: [239, 246, 255] },
      6: { halign: 'right', fontStyle: 'bold', cellWidth: 46, textColor: [21, 128, 61] }, // Vert foncé lisible
      7: { halign: 'right', fontStyle: 'bold', cellWidth: 46, textColor: [15, 23, 42] }
    },
    footStyles: {
      fillColor: [226, 232, 240], // Fond gris doux
      textColor: [15, 23, 42],    // Noir très gras
      fontStyle: 'bold',
      fontSize: 8.5,
      halign: 'center',
      valign: 'middle',
      lineWidth: 0.3,
      lineColor: [148, 163, 184]
    },
    alternateRowStyles: {
      fillColor: [248, 250, 252] // Fond alterné blanc cassé très léger
    },
    margin: { left: 14, right: 14 }
  });

  // Bloc de synthèse sous le tableau
  const finalY = (doc as any).lastAutoTable.finalY + 6;
  if (finalY < pageHeight - 25) {
    doc.setFillColor(248, 250, 252);
    doc.setDrawColor(203, 213, 225);
    doc.roundedRect(14, finalY, pageWidth - 28, 13, 1.5, 1.5, 'FD');

    doc.setFont('helvetica', 'bold');
    doc.setFontSize(8.5);
    doc.setTextColor(10, 61, 138);
    doc.text('SYNTHÈSE DE LA BOUTIQUE :', 18, finalY + 5.5);

    doc.setFont('helvetica', 'normal');
    doc.setFontSize(8);
    doc.setTextColor(30, 41, 59);
    doc.text(
      `Articles en stock : ${grandTotalRemaining} pièces   |   Recettes encaissées : ${formatFC(grandTotalSalesFC)} (${formatUSD(grandTotalSalesUSD)})   |   Valeur marchandise active : ${formatFC(grandTotalRemainingFC)} (${formatUSD(grandTotalRemainingUSD)})`,
      18,
      finalY + 10
    );
  }

  // Pied de page sur toutes les pages avec contraste net
  const totalPages = (doc.internal as any).getNumberOfPages();
  for (let i = 1; i <= totalPages; i++) {
    doc.setPage(i);
    doc.setDrawColor(226, 232, 240);
    doc.line(14, pageHeight - 11, pageWidth - 14, pageHeight - 11);

    doc.setFont('helvetica', 'normal');
    doc.setFontSize(7.5);
    doc.setTextColor(71, 85, 105); // Gris ardoise lisible
    doc.text('Généré par App Pro de KAPEND Arsène - 100% Offline', 14, pageHeight - 6);
    doc.text('Édition Lubumbashi - Système autonome sans connexion internet', pageWidth / 2, pageHeight - 6, { align: 'center' });
    doc.text(`Page ${i} / ${totalPages}`, pageWidth - 14, pageHeight - 6, { align: 'right' });
  }

  // Sauvegarde et téléchargement du PDF
  const fileName = `Cloture_Stock_Lubumbashi_${clotureDate}.pdf`;
  doc.save(fileName);
}
