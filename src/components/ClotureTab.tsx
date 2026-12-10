import React, { useState, useMemo } from 'react';
import { StockItem, StockSale, CodeStockSummary } from '../types';
import {
  calculateCodeSummary,
  formatFC,
  formatUSD,
  getTodayDate,
  formatDateFull,
  formatDateWithDay,
  getDayNameFrench,
  downloadExcelCSV
} from '../utils/formatters';
import { exportProfessionalExcelReport } from '../utils/excelGenerator';
import { generateStockCloturePDF } from '../utils/pdfGenerator';
import {
  FileDown,
  Trash2,
  Calendar,
  Layers,
  ArrowRight,
  Sparkles,
  Download,
  Upload,
  AlertTriangle,
  FileSpreadsheet,
  RotateCcw,
  Share2,
  Table as TableIcon
} from 'lucide-react';

interface ClotureTabProps {
  items: StockItem[];
  sales: StockSale[];
  taux: number;
  onClearAll: () => void;
  onExportBackup: () => void;
  onImportBackup: (json: string) => boolean;
}

export const ClotureTab: React.FC<ClotureTabProps> = ({
  items,
  sales,
  taux,
  onClearAll,
  onExportBackup,
  onImportBackup
}) => {
  const [clotureDate, setClotureDate] = useState(getTodayDate());
  const [showClearModal, setShowClearModal] = useState(false);
  const [showImportModal, setShowImportModal] = useState(false);
  const [importJsonText, setImportJsonText] = useState('');
  const [importFeedback, setImportFeedback] = useState<string | null>(null);

  // Summaries
  const summaries: CodeStockSummary[] = useMemo(() => {
    return items.map(item => calculateCodeSummary(item, sales, taux));
  }, [items, sales, taux]);

  // Overall Totals
  const grandTotalIn = summaries.reduce((s, it) => s + it.totalIn, 0);
  const grandTotalSold = summaries.reduce((s, it) => s + it.totalSold, 0);
  const grandTotalRemaining = summaries.reduce((s, it) => s + it.remainingStock, 0);

  const grandTotalSalesFC = summaries.reduce((s, it) => s + it.totalSalesFC, 0);
  const grandTotalSalesUSD = grandTotalSalesFC / (taux > 0 ? taux : 2270);

  const grandTotalRemainingFC = summaries.reduce((s, it) => s + it.remainingValueFC, 0);
  const grandTotalRemainingUSD = grandTotalRemainingFC / (taux > 0 ? taux : 2270);

  // Handle PDF Export
  const handleExportPDF = () => {
    generateStockCloturePDF({
      items: summaries,
      taux,
      clotureDate,
      isExample: items.length === 0
    });
  };

  const handleShareWhatsApp = () => {
    const fullDateWithDay = formatDateWithDay(clotureDate);
    const text = `📊 *BILAN DE CLÔTURE DE STOCK • LUBUMBASHI*\n` +
      `📅 Date : ${fullDateWithDay}\n` +
      `💱 Taux : 1$ = ${taux.toLocaleString('fr-FR')} FC\n` +
      `------------------------------------\n\n` +
      summaries.map(it => `🔹 *CODE ${it.code}*\n   • Initial : ${it.totalIn} pcs | Vendu : ${it.totalSold} pcs | *Reste : ${it.remainingStock} pcs*\n   • Ventes : ${formatFC(it.totalSalesFC)} (${formatUSD(it.totalSalesUSD)})\n`).join('\n') +
      `\n------------------------------------\n` +
      `💰 *TOTAL CAISSE VENTES :* ${formatFC(grandTotalSalesFC)} (~${formatUSD(grandTotalSalesUSD)})\n` +
      `📦 *VALEUR STOCK RESTANT :* ${formatFC(grandTotalRemainingFC)} (~${formatUSD(grandTotalRemainingUSD)})\n\n` +
      `👨‍💻 _Conçu par Arsène KAPEND A KALEND_`;

    window.open(`https://api.whatsapp.com/send?text=${encodeURIComponent(text)}`, '_blank');
  };

  const handleExportExcelCSV = () => {
    exportProfessionalExcelReport({
      items,
      sales,
      summaries,
      taux,
      reportDate: clotureDate,
      reportTitle: 'Bilan Officiel de Clôture Hebdomadaire'
    });
  };

  const handleImportSubmit = () => {
    setImportFeedback(null);
    if (!importJsonText.trim()) {
      setImportFeedback('Veuillez coller le contenu JSON de sauvegarde.');
      return;
    }
    const success = onImportBackup(importJsonText.trim());
    if (success) {
      setShowImportModal(false);
      setImportJsonText('');
      alert('Restauration des données réussie avec succès !');
    } else {
      setImportFeedback('Fichier JSON invalide. Vérifiez le format du fichier.');
    }
  };

  const handleClearBrowserCache = async () => {
    try {
      if ('caches' in window) {
        const keys = await caches.keys();
        await Promise.all(keys.map(k => caches.delete(k)));
      }
      if ('serviceWorker' in navigator) {
        const registrations = await navigator.serviceWorker.getRegistrations();
        for (const registration of registrations) {
          await registration.unregister();
        }
      }
      alert('Cache du navigateur nettoyé avec succès ! Tous les fichiers temporaires ont été libérés.');
    } catch (e) {
      alert('Nettoyage du cache terminé.');
    }
  };

  return (
    <div className="space-y-6 pb-28">
      {/* Top Banner Action: CLÔTURE SEMAINE SAMEDI */}
      <div className="bg-gradient-to-r from-[#0a3d8a] via-blue-900 to-[#082f6c] rounded-2xl p-6 sm:p-7 text-white shadow-xl border border-blue-800">
        <div className="flex flex-col lg:flex-row items-start lg:items-center justify-between gap-6">
          <div className="space-y-1">
            <div className="inline-flex items-center gap-1.5 bg-amber-400 text-slate-950 px-3 py-1 rounded-full text-xs font-black uppercase tracking-wider mb-2">
              <Sparkles className="w-3.5 h-3.5" />
              <span>RAPPORT OFFICIEL HEBDOMADAIRE</span>
            </div>
            <h2 className="text-xl sm:text-2xl font-black tracking-tight">
              CLÔTURE SEMAINE SAMEDI
            </h2>
            <p className="text-xs sm:text-sm text-blue-200 max-w-xl">
              Synthèse complète de tous les arrivages de la semaine par dates, articles vendus, stock physique de clôture et recettes boutique.
            </p>
          </div>

          <div className="flex flex-col sm:flex-row items-stretch sm:items-center gap-3 w-full lg:w-auto">
            {/* Cloture Date Picker */}
            <div className="flex items-center gap-2 bg-blue-950/60 px-3.5 py-2.5 rounded-xl border border-blue-700/60">
              <Calendar className="w-4 h-4 text-amber-400 shrink-0" />
              <div className="text-left">
                <span className="block text-[10px] text-blue-300 font-bold uppercase">
                  Date de clôture :
                </span>
                <input
                  type="date"
                  value={clotureDate}
                  onChange={(e) => setClotureDate(e.target.value)}
                  className="bg-transparent text-white font-bold text-xs outline-none cursor-pointer"
                />
              </div>
            </div>

            {/* Export Excel Button */}
            <button
              onClick={handleExportExcelCSV}
              style={{ height: '56px', borderRadius: '12px' }}
              className="bg-emerald-700 hover:bg-emerald-800 active:scale-95 text-white font-black text-sm px-4 flex items-center justify-center gap-2 shadow-lg shadow-emerald-950/30 transition cursor-pointer"
              title="Télécharger la liste sous format feuille Excel (.csv)"
            >
              <TableIcon className="w-5 h-5 stroke-[2.5]" />
              <span>EXCEL (.CSV)</span>
            </button>

            {/* Export PDF Button (56px tactile height) */}
            <button
              onClick={handleExportPDF}
              style={{ height: '56px', borderRadius: '12px' }}
              className="bg-amber-500 hover:bg-amber-600 active:scale-95 text-slate-950 font-black text-sm px-4 flex items-center justify-center gap-2 shadow-lg shadow-amber-900/30 transition cursor-pointer"
            >
              <FileDown className="w-5 h-5 stroke-[2.5]" />
              <span>EXPORTER PDF</span>
            </button>

            {/* Partager WhatsApp Button */}
            <button
              onClick={handleShareWhatsApp}
              style={{ height: '56px', borderRadius: '12px' }}
              className="bg-emerald-600 hover:bg-emerald-700 active:scale-95 text-white font-black text-sm px-4 flex items-center justify-center gap-2 shadow-lg shadow-emerald-950/30 transition cursor-pointer"
              title="Partager le bilan complet directement sur WhatsApp"
            >
              <Share2 className="w-5 h-5 stroke-[2.5]" />
              <span>WHATSAPP</span>
            </button>
          </div>
        </div>
      </div>

      {/* Résumé Fin Samedi Spécifique */}
      {getDayNameFrench(clotureDate).toLowerCase() === 'samedi' && (
        <div className="bg-gradient-to-r from-amber-400 via-amber-500 to-amber-400 text-slate-950 rounded-2xl p-4 sm:p-5 shadow-lg border-2 border-amber-300 flex flex-col md:flex-row items-start md:items-center justify-between gap-4">
          <div className="flex items-center gap-3">
            <div className="w-11 h-11 rounded-xl bg-slate-950 text-amber-400 flex items-center justify-center font-black text-base shadow-sm">
              SAM
            </div>
            <div>
              <div className="flex items-center gap-2">
                <span className="bg-slate-950 text-amber-300 text-[10px] font-black uppercase px-2 py-0.5 rounded-full">
                  FIN SAMEDI
                </span>
                <h3 className="text-sm font-black uppercase tracking-tight text-slate-950">
                  CLÔTURE HEBDOMADAIRE OFFICIELLE
                </h3>
              </div>
              <p className="text-xs font-bold text-slate-900 mt-0.5">
                {formatDateWithDay(clotureDate)}
              </p>
            </div>
          </div>

          <div className="grid grid-cols-3 gap-2.5 w-full md:w-auto bg-amber-600/30 p-2.5 rounded-xl text-center">
            <div className="bg-white/80 p-2 rounded-lg">
              <span className="text-[10px] uppercase font-bold text-slate-600 block">Articles vendus :</span>
              <span className="text-sm font-black text-emerald-900">{grandTotalSold} pcs</span>
            </div>
            <div className="bg-white/80 p-2 rounded-lg">
              <span className="text-[10px] uppercase font-bold text-slate-600 block">Montant encaissé :</span>
              <span className="text-xs sm:text-sm font-black text-slate-950">{formatFC(grandTotalSalesFC)}</span>
            </div>
            <div className="bg-white/80 p-2 rounded-lg">
              <span className="text-[10px] uppercase font-bold text-slate-600 block">Reste en stock :</span>
              <span className="text-sm font-black text-[#0a3d8a]">{grandTotalRemaining} pcs</span>
            </div>
          </div>
        </div>
      )}

      {/* Main Content: If empty vs If populated */}
      {items.length === 0 ? (
        /* Empty State with Exact Example Required in Brief */
        <div className="bg-white rounded-2xl p-6 sm:p-10 shadow-lg border border-slate-200">
          <div className="max-w-2xl mx-auto text-center">
            <div className="w-16 h-16 rounded-2xl bg-amber-50 border border-amber-200 text-amber-600 flex items-center justify-center mx-auto mb-4">
              <FileSpreadsheet className="w-8 h-8" />
            </div>

            <h3 className="text-lg font-black text-slate-900 mb-2">
              Le tableau de clôture est actuellement vierge
            </h3>

            <p className="text-xs sm:text-sm text-slate-600 mb-6">
              Aucun CODE enregistré pour cette semaine. Lorsque vous saisirez des entrées et des ventes, le rapport s'actualisera en direct selon ce modèle :
            </p>

            {/* Model example card as specified in section C.5 */}
            <div className="bg-slate-50 border-2 border-dashed border-slate-300 rounded-xl p-5 text-left mb-6 font-mono text-xs text-slate-700 shadow-inner">
              <div className="font-bold text-[#0a3d8a] mb-2 font-sans flex items-center gap-2">
                <span className="w-2 h-2 rounded-full bg-[#0a3d8a]"></span>
                <span>Modèle d'affichage officiel en clôture :</span>
              </div>
              <p className="bg-white p-3 rounded-lg border border-slate-200 leading-relaxed text-slate-900 font-semibold break-all">
                Exemple : CODE 2530 | Début 0 | Arrivages 06/10:12, 08/10:6 | Total 18 | Vendu 8 | Clôture 10 | Vendu 200.000 FC | Reste 250.000 FC
              </p>
              <div className="mt-3 text-[11px] text-slate-500 font-sans">
                💡 Vous pouvez quand même cliquer sur <span className="font-bold text-slate-800">"EXPORTER PDF"</span> ci-dessus pour prévisualiser ou imprimer le modèle vierge officiel.
              </div>
            </div>

            <button
              onClick={handleExportPDF}
              className="inline-flex items-center gap-2 px-5 py-3 rounded-xl bg-slate-800 hover:bg-slate-900 text-white font-bold text-xs transition"
            >
              <FileDown className="w-4 h-4 text-amber-400" />
              <span>Générer le PDF modèle d'exemple</span>
            </button>
          </div>
        </div>
      ) : (
        /* Populated Table with sticky header, live calculations, footer totals */
        <div className="bg-white rounded-2xl shadow-lg border border-slate-200 overflow-hidden">
          <div className="p-4 sm:p-5 border-b border-slate-200 flex flex-col sm:flex-row items-start sm:items-center justify-between gap-3 bg-slate-50/70">
            <div>
              <h3 className="text-base font-black text-slate-900">
                Tableau de Synthèse par CODE - Clôture {formatDateFull(clotureDate)}
              </h3>
              <p className="text-xs text-slate-500">
                Taux de conversion : 1 $ = {taux.toLocaleString('fr-FR')} FC
              </p>
            </div>

            <div className="flex items-center gap-2">
              <button
                onClick={handleExportExcelCSV}
                className="bg-emerald-700 hover:bg-emerald-800 text-white font-bold text-xs px-3.5 py-2.5 rounded-xl flex items-center gap-1.5 shadow-sm transition cursor-pointer"
                title="Télécharger sous format feuille Excel (.csv)"
              >
                <TableIcon className="w-4 h-4" />
                <span>Exporter Excel</span>
              </button>

              <button
                onClick={handleExportPDF}
                className="bg-[#0a3d8a] hover:bg-blue-800 text-white font-bold text-xs px-4 py-2.5 rounded-xl flex items-center gap-2 shadow-sm transition cursor-pointer"
              >
                <FileDown className="w-4 h-4 text-amber-400" />
                <span>Télécharger PDF</span>
              </button>

              <button
                onClick={() => setShowClearModal(true)}
                className="bg-rose-50 hover:bg-rose-100 text-rose-700 font-bold text-xs px-3.5 py-2.5 rounded-xl flex items-center gap-1.5 transition"
                title="Réinitialiser pour une nouvelle semaine"
              >
                <Trash2 className="w-4 h-4" />
                <span>Vider tout</span>
              </button>
            </div>
          </div>

          {/* Table Container */}
          <div className="overflow-x-auto max-h-[550px] relative">
            <table className="w-full text-left text-xs border-collapse">
              <thead className="sticky top-0 z-10 bg-[#0a3d8a] text-white font-bold text-[11px] shadow-sm">
                <tr>
                  <th className="py-3 px-3">CODE</th>
                  <th className="py-3 px-2 text-center">Début</th>
                  <th className="py-3 px-3">Arrivages en Semaine (Dates & Qté)</th>
                  <th className="py-3 px-2 text-center">Total Arrivé</th>
                  <th className="py-3 px-2 text-center">Vendu</th>
                  <th className="py-3 px-3 text-center bg-blue-950 font-black">Clôture (Reste)</th>
                  <th className="py-3 px-3 text-right">Argent Vendu (Recette)</th>
                  <th className="py-3 px-3 text-right">Valeur Reste en Stock</th>
                </tr>
              </thead>

              <tbody className="divide-y divide-slate-100">
                {summaries.map((summary) => (
                  <tr key={summary.code} className="hover:bg-blue-50/40 transition">
                    <td className="py-3 px-3 font-black text-[#0a3d8a] whitespace-nowrap">
                      CODE {summary.code}
                    </td>

                    <td className="py-3 px-2 text-center font-medium text-slate-500">
                      {summary.initialStock}
                    </td>

                    <td className="py-3 px-3 text-slate-700 font-medium max-w-xs">
                      {summary.arrivagesFormatted}
                    </td>

                    <td className="py-3 px-2 text-center font-bold text-slate-800">
                      {summary.totalIn}
                    </td>

                    <td className="py-3 px-2 text-center font-bold text-emerald-700">
                      {summary.totalSold}
                    </td>

                    <td className="py-3 px-3 text-center font-black bg-blue-50/50 text-[#0a3d8a] text-sm">
                      {summary.remainingStock}
                    </td>

                    <td className="py-3 px-3 text-right font-bold text-emerald-800 whitespace-nowrap">
                      {formatFC(summary.totalSalesFC)}
                      <span className="block text-[10px] text-slate-400 font-normal">
                        ∼ {formatUSD(summary.totalSalesUSD)}
                      </span>
                    </td>

                    <td className="py-3 px-3 text-right font-extrabold text-slate-900 whitespace-nowrap">
                      {formatFC(summary.remainingValueFC)}
                      <span className="block text-[10px] text-amber-600 font-semibold">
                        ∼ {formatUSD(summary.remainingValueUSD)}
                      </span>
                    </td>
                  </tr>
                ))}
              </tbody>

              {/* Footer Totals */}
              <tfoot className="sticky bottom-0 bg-slate-100 border-t-2 border-slate-300 font-black text-xs text-slate-900">
                <tr>
                  <td className="py-3 px-3 uppercase text-[#0a3d8a]">
                    TOTAUX GÉNÉRAUX
                  </td>
                  <td className="py-3 px-2 text-center text-slate-500">-</td>
                  <td className="py-3 px-3 text-slate-600 text-[11px]">
                    {summaries.length} CODE(S) gérés
                  </td>
                  <td className="py-3 px-2 text-center text-slate-900">
                    {grandTotalIn} pcs
                  </td>
                  <td className="py-3 px-2 text-center text-emerald-800">
                    {grandTotalSold} pcs
                  </td>
                  <td className="py-3 px-3 text-center bg-slate-200 text-[#0a3d8a] text-sm">
                    {grandTotalRemaining} pcs
                  </td>
                  <td className="py-3 px-3 text-right text-emerald-900 whitespace-nowrap">
                    <div>{formatFC(grandTotalSalesFC)}</div>
                    <div className="text-[10px] text-emerald-700 font-bold">
                      {formatUSD(grandTotalSalesUSD)}
                    </div>
                  </td>
                  <td className="py-3 px-3 text-right text-slate-900 whitespace-nowrap">
                    <div>{formatFC(grandTotalRemainingFC)}</div>
                    <div className="text-[10px] text-amber-700 font-bold">
                      {formatUSD(grandTotalRemainingUSD)}
                    </div>
                  </td>
                </tr>
              </tfoot>
            </table>
          </div>
        </div>
      )}

      {/* Backup & Data Safety Card */}
      <div className="bg-white rounded-2xl p-5 shadow-md border border-slate-200">
        <div className="flex flex-col sm:flex-row items-start sm:items-center justify-between gap-3">
          <div>
            <h4 className="text-sm font-black text-slate-900 flex items-center gap-2">
              <Download className="w-4 h-4 text-[#0a3d8a]" />
              <span>Sauvegarde & Transfert (APK / PC)</span>
            </h4>
            <p className="text-xs text-slate-500 mt-0.5">
              Sauvegardez vos données hors-ligne ou transférez-les facilement entre votre téléphone et votre ordinateur.
            </p>
          </div>

          <div className="flex flex-wrap items-center gap-2 w-full sm:w-auto">
            <button
              onClick={onExportBackup}
              className="flex-1 sm:flex-none bg-slate-100 hover:bg-slate-200 text-slate-800 font-bold text-xs px-3.5 py-2.5 rounded-xl transition flex items-center justify-center gap-1.5 cursor-pointer"
            >
              <Download className="w-3.5 h-3.5" />
              <span>Sauvegarder JSON</span>
            </button>

            <button
              onClick={() => {
                setImportFeedback(null);
                setImportJsonText('');
                setShowImportModal(true);
              }}
              className="flex-1 sm:flex-none bg-slate-100 hover:bg-slate-200 text-slate-800 font-bold text-xs px-3.5 py-2.5 rounded-xl transition flex items-center justify-center gap-1.5 cursor-pointer"
            >
              <Upload className="w-3.5 h-3.5" />
              <span>Restaurer JSON</span>
            </button>

            <button
              onClick={handleClearBrowserCache}
              className="flex-1 sm:flex-none bg-amber-50 hover:bg-amber-100 text-amber-900 border border-amber-200 font-bold text-xs px-3.5 py-2.5 rounded-xl transition flex items-center justify-center gap-1.5 cursor-pointer"
              title="Vider les caches et libérer la mémoire du navigateur"
            >
              <RotateCcw className="w-3.5 h-3.5 text-amber-600" />
              <span>Vider le Cache</span>
            </button>
          </div>
        </div>
      </div>

      {/* Confirmation Modal: VIDER TOUT */}
      {showClearModal && (
        <div className="fixed inset-0 z-50 flex items-center justify-center bg-slate-950/60 backdrop-blur-sm p-4">
          <div className="bg-white rounded-2xl max-w-md w-full p-6 shadow-2xl border border-slate-200 animate-fadeIn">
            <div className="w-12 h-12 rounded-2xl bg-rose-100 text-rose-600 flex items-center justify-center mx-auto mb-4">
              <AlertTriangle className="w-6 h-6" />
            </div>

            <h3 className="text-lg font-black text-slate-900 text-center mb-2">
              Confirmer la réinitialisation ?
            </h3>

            <p className="text-xs sm:text-sm text-slate-600 text-center mb-6 leading-relaxed">
              Êtes-vous sûr de vouloir vider toutes les données de stock et ventes ? <br />
              <strong className="text-rose-700">Cette action est irréversible.</strong> Pensez à exporter votre PDF de clôture ou à sauvegarder en JSON avant de continuer.
            </p>

            <div className="flex items-center gap-3">
              <button
                onClick={() => setShowClearModal(false)}
                className="flex-1 h-12 rounded-xl bg-slate-100 hover:bg-slate-200 text-slate-700 font-bold text-xs sm:text-sm transition cursor-pointer"
              >
                Annuler
              </button>

              <button
                onClick={() => {
                  onClearAll();
                  setShowClearModal(false);
                }}
                className="flex-1 h-12 rounded-xl bg-rose-600 hover:bg-rose-700 text-white font-black text-xs sm:text-sm transition shadow-lg shadow-rose-900/20 cursor-pointer"
              >
                Oui, Vider Tout
              </button>
            </div>
          </div>
        </div>
      )}

      {/* Import Modal */}
      {showImportModal && (
        <div className="fixed inset-0 z-50 flex items-center justify-center bg-slate-950/60 backdrop-blur-sm p-4">
          <div className="bg-white rounded-2xl max-w-lg w-full p-6 shadow-2xl border border-slate-200 animate-fadeIn">
            <h3 className="text-lg font-black text-slate-900 mb-2">
              Restaurer une sauvegarde JSON
            </h3>
            <p className="text-xs text-slate-500 mb-4">
              Collez ici le texte JSON de sauvegarde généré précédemment.
            </p>

            {importFeedback && (
              <div className="mb-3 p-3 rounded-xl bg-rose-50 text-rose-800 text-xs font-semibold border border-rose-200">
                {importFeedback}
              </div>
            )}

            <textarea
              rows={6}
              value={importJsonText}
              onChange={(e) => setImportJsonText(e.target.value)}
              placeholder="Collez le code JSON ici..."
              className="w-full p-3 font-mono text-xs bg-slate-50 border border-slate-200 rounded-xl outline-none focus:ring-2 focus:ring-[#0a3d8a] focus:bg-white mb-4"
            />

            <div className="flex items-center justify-end gap-3">
              <button
                onClick={() => setShowImportModal(false)}
                className="px-4 py-2.5 rounded-xl bg-slate-100 text-slate-700 font-bold text-xs"
              >
                Annuler
              </button>
              <button
                onClick={handleImportSubmit}
                className="px-5 py-2.5 rounded-xl bg-[#0a3d8a] text-white font-black text-xs hover:bg-blue-800 shadow-sm"
              >
                Restaurer les données
              </button>
            </div>
          </div>
        </div>
      )}
    </div>
  );
};
