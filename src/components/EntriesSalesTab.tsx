import React, { useState, useEffect } from 'react';
import { StockItem, StockSale, StockEntry } from '../types';
import {
  getTodayDate,
  formatFC,
  formatUSD,
  formatDateShort,
  formatDateFull,
  formatDateWithDay,
  formatDateFullWithDay,
  calculateCodeSummary
} from '../utils/formatters';
import { exportProfessionalExcelReport } from '../utils/excelGenerator';
import {
  PackagePlus,
  ShoppingCart,
  Calendar,
  History,
  Trash2,
  Edit2,
  CheckCircle2,
  AlertOctagon,
  ArrowRight,
  TrendingDown,
  Layers,
  FileText,
  Download,
  FileSpreadsheet
} from 'lucide-react';

interface EntriesSalesTabProps {
  items: StockItem[];
  sales: StockSale[];
  taux: number;
  initialCode?: string;
  initialMode?: 'entry' | 'sale';
  onAddOrUpdateEntry: (code: string, qte: number, prixFC: number, date: string, note?: string) => void;
  onAddSale: (code: string, qte: number, prixVenteFC: number, date: string, note?: string) => { success: boolean; error?: string };
  onEditEntry: (entry: StockEntry) => void;
  onDeleteEntry: (entryId: string, code: string) => void;
  onEditSale: (sale: StockSale) => void;
  onDeleteSale: (saleId: string) => void;
  onDeleteCode: (code: string) => void;
}

export const EntriesSalesTab: React.FC<EntriesSalesTabProps> = ({
  items,
  sales,
  taux,
  initialCode = '',
  initialMode = 'entry',
  onAddOrUpdateEntry,
  onAddSale,
  onEditEntry,
  onDeleteEntry,
  onEditSale,
  onDeleteSale,
  onDeleteCode
}) => {
  // Mode selection: 'entry' or 'sale'
  const [activeSubTab, setActiveSubTab] = useState<'entry' | 'sale'>(initialMode);
  const [historyFilterCode, setHistoryFilterCode] = useState<string>('ALL');

  // Form states - ENTRÉE
  const [entryCode, setEntryCode] = useState(initialCode);
  const [entryQte, setEntryQte] = useState('');
  const [entryPrixFC, setEntryPrixFC] = useState('');
  const [entryDate, setEntryDate] = useState(getTodayDate());
  const [entryNote, setEntryNote] = useState('');

  // Form states - VENTE
  const [saleCode, setSaleCode] = useState(initialCode || (items[0]?.code || ''));
  const [saleQte, setSaleQte] = useState('');
  const [salePrixFC, setSalePrixFC] = useState('');
  const [saleDate, setSaleDate] = useState(getTodayDate());
  const [saleNote, setSaleNote] = useState('');

  // Alerts & Notifications
  const [entryNotification, setEntryNotification] = useState<{ type: 'success' | 'info'; message: string } | null>(null);
  const [saleError, setSaleError] = useState<string | null>(null);
  const [saleSuccess, setSaleSuccess] = useState<string | null>(null);

  // When initialCode changes from outside (e.g. quick button)
  useEffect(() => {
    if (initialCode) {
      if (initialMode === 'sale') {
        setSaleCode(initialCode);
        setActiveSubTab('sale');
      } else {
        setEntryCode(initialCode);
        setActiveSubTab('entry');
      }
    }
  }, [initialCode, initialMode]);

  // When selected sale code changes, auto-fill unit price from the item
  useEffect(() => {
    if (saleCode) {
      const found = items.find(i => i.code.toUpperCase() === saleCode.toUpperCase());
      if (found) {
        setSalePrixFC(found.prixFC.toString());
      }
    }
  }, [saleCode, items]);

  // Calculate remaining stock for currently selected sale code
  const currentSaleStockRemaining = React.useMemo(() => {
    if (!saleCode) return 0;
    const item = items.find(i => i.code.toUpperCase() === saleCode.toUpperCase());
    if (!item) return 0;
    const totalIn = item.entries.reduce((sum, e) => sum + e.qte, 0);
    const totalOut = sales
      .filter(s => s.code.toUpperCase() === saleCode.toUpperCase())
      .reduce((sum, s) => sum + s.qte, 0);
    return Math.max(0, totalIn - totalOut);
  }, [saleCode, items, sales]);

  // Handle submit entry
  const handleSubmitEntry = (e: React.FormEvent) => {
    e.preventDefault();
    setEntryNotification(null);

    const cleanCode = entryCode.trim().toUpperCase();
    const qteNum = parseInt(entryQte, 10);
    const prixNum = parseFloat(entryPrixFC.replace(/\s/g, ''));

    if (!cleanCode) {
      alert('Veuillez renseigner un CODE (Ex: 2530)');
      return;
    }
    if (isNaN(qteNum) || qteNum <= 0) {
      alert('Veuillez renseigner une quantité valide (Ex: 12)');
      return;
    }
    if (isNaN(prixNum) || prixNum <= 0) {
      alert('Veuillez renseigner un prix unitaire en FC valide (Ex: 25000)');
      return;
    }

    const existingItem = items.find(i => i.code.toUpperCase() === cleanCode);
    const oldStock = existingItem ? existingItem.entries.reduce((s, e) => s + e.qte, 0) : 0;

    onAddOrUpdateEntry(cleanCode, qteNum, prixNum, entryDate, entryNote.trim());

    if (existingItem) {
      setEntryNotification({
        type: 'info',
        message: `Arrivage cumulé pour le CODE ${cleanCode} (+${qteNum} pcs ajoutées à l'ancien total de ${oldStock}). Nouveau total : ${oldStock + qteNum} pcs.`
      });
    } else {
      setEntryNotification({
        type: 'success',
        message: `Nouveau CODE ${cleanCode} enregistré avec succès (+${qteNum} pcs à ${formatFC(prixNum)}).`
      });
    }

    // Reset inputs except date
    setEntryQte('');
    setEntryNote('');
  };

  // Handle submit sale
  const handleSubmitSale = (e: React.FormEvent) => {
    e.preventDefault();
    setSaleError(null);
    setSaleSuccess(null);

    const cleanCode = saleCode.trim().toUpperCase();
    const qteNum = parseInt(saleQte, 10);
    const prixNum = parseFloat(salePrixFC.replace(/\s/g, ''));

    if (!cleanCode) {
      setSaleError('Veuillez sélectionner un CODE pour la vente.');
      return;
    }
    if (isNaN(qteNum) || qteNum <= 0) {
      setSaleError('Veuillez renseigner une quantité vendue valide (Ex: 3).');
      return;
    }
    if (isNaN(prixNum) || prixNum <= 0) {
      setSaleError('Veuillez renseigner un prix de vente unitaire en FC.');
      return;
    }

    // Stock verification
    if (qteNum > currentSaleStockRemaining) {
      setSaleError(
        `Stock insuffisant pour CODE ${cleanCode} : Reste ${currentSaleStockRemaining}, demandé ${qteNum}`
      );
      return;
    }

    const result = onAddSale(cleanCode, qteNum, prixNum, saleDate, saleNote.trim());
    if (result.success) {
      const totalAmountFC = qteNum * prixNum;
      setSaleSuccess(
        `Vente enregistrée pour CODE ${cleanCode} : ${qteNum} pcs vendues pour un montant de ${formatFC(totalAmountFC)} (∼${formatUSD(totalAmountFC / taux)}). Nouveau reste en stock : ${currentSaleStockRemaining - qteNum} pcs.`
      );
      setSaleQte('');
      setSaleNote('');
    } else {
      setSaleError(result.error || 'Erreur lors de la vente.');
    }
  };

  // Extract all entries across all items
  const allEntriesList = React.useMemo(() => {
    const list: StockEntry[] = [];
    items.forEach(it => {
      it.entries.forEach(entry => list.push(entry));
    });
    list.sort((a, b) => b.createdAt - a.createdAt);
    return list;
  }, [items]);

  // Extract filtered entries
  const filteredEntries = React.useMemo(() => {
    if (historyFilterCode === 'ALL') return allEntriesList;
    return allEntriesList.filter(e => e.code.toUpperCase() === historyFilterCode.toUpperCase());
  }, [allEntriesList, historyFilterCode]);

  // Extract filtered sales
  const filteredSales = React.useMemo(() => {
    const list = [...sales].sort((a, b) => b.createdAt - a.createdAt);
    if (historyFilterCode === 'ALL') return list;
    return list.filter(s => s.code.toUpperCase() === historyFilterCode.toUpperCase());
  }, [sales, historyFilterCode]);

  return (
    <div className="space-y-6 pb-24">
      {/* Sub-tab Navigation */}
      <div className="bg-white rounded-2xl p-1.5 shadow-sm border border-slate-200 flex items-center gap-1.5">
        <button
          onClick={() => setActiveSubTab('entry')}
          className={`flex-1 py-3 px-4 rounded-xl font-black text-sm flex items-center justify-center gap-2 transition cursor-pointer ${
            activeSubTab === 'entry'
              ? 'bg-[#0a3d8a] text-white shadow-md'
              : 'text-slate-600 hover:text-slate-900 hover:bg-slate-50'
          }`}
        >
          <PackagePlus className="w-5 h-5 text-amber-400" />
          <span>1. NOUVEL ARRIVAGE (ENTRÉE)</span>
        </button>

        <button
          onClick={() => setActiveSubTab('sale')}
          className={`flex-1 py-3 px-4 rounded-xl font-black text-sm flex items-center justify-center gap-2 transition cursor-pointer ${
            activeSubTab === 'sale'
              ? 'bg-emerald-700 text-white shadow-md'
              : 'text-slate-600 hover:text-slate-900 hover:bg-slate-50'
          }`}
        >
          <ShoppingCart className="w-5 h-5 text-emerald-200" />
          <span>2. VENTE DU JOUR (SORTIE)</span>
        </button>
      </div>

      {/* ===================== SECTION 1: FORMULAIRE ENTRÉE ===================== */}
      {activeSubTab === 'entry' && (
        <div className="space-y-6">
          <div className="bg-white rounded-2xl p-6 shadow-md border border-slate-200">
            <div className="flex items-center justify-between border-b border-slate-100 pb-4 mb-5">
              <div className="flex items-center gap-2.5">
                <div className="w-10 h-10 rounded-xl bg-blue-50 text-[#0a3d8a] flex items-center justify-center font-bold">
                  <PackagePlus className="w-5 h-5" />
                </div>
                <div>
                  <h2 className="text-lg font-black text-slate-900 tracking-tight">
                    Enregistrer une Entrée de Marchandise
                  </h2>
                  <p className="text-xs text-slate-500">
                    Nouveau CODE ou nouvel arrivage en semaine (addition automatique)
                  </p>
                </div>
              </div>

              <span className="hidden sm:inline-block text-xs font-bold text-[#0a3d8a] bg-blue-50 px-3 py-1 rounded-full border border-blue-100">
                Arrivage Réception
              </span>
            </div>

            {/* Notification alert */}
            {entryNotification && (
              <div
                className={`mb-5 p-4 rounded-xl text-xs sm:text-sm font-semibold flex items-start gap-3 border ${
                  entryNotification.type === 'success'
                    ? 'bg-emerald-50 text-emerald-900 border-emerald-200'
                    : 'bg-blue-50 text-blue-900 border-blue-200'
                }`}
              >
                <CheckCircle2 className="w-5 h-5 text-emerald-600 shrink-0 mt-0.5" />
                <div className="flex-1">
                  <span>{entryNotification.message}</span>
                </div>
              </div>
            )}

            <form onSubmit={handleSubmitEntry} className="space-y-4">
              <div className="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-4 gap-4">
                
                {/* Field 1: CODE */}
                <div>
                  <label className="block text-xs font-bold text-slate-700 uppercase tracking-wider mb-1.5">
                    CODE Produit <span className="text-rose-500">*</span>
                  </label>
                  <input
                    type="text"
                    value={entryCode}
                    onChange={(e) => setEntryCode(e.target.value.toUpperCase())}
                    placeholder="Ex: 2530"
                    required
                    className="w-full px-4 py-3 bg-slate-50 border border-slate-200 rounded-xl font-bold text-slate-900 placeholder:text-slate-400 placeholder:font-normal focus:bg-white focus:outline-none focus:ring-2 focus:ring-[#0a3d8a] text-base uppercase"
                  />
                  <p className="text-[11px] text-slate-500 mt-1 font-medium">
                    Identifiant unique du vêtement/article
                  </p>
                </div>

                {/* Field 2: Quantité */}
                <div>
                  <label className="block text-xs font-bold text-slate-700 uppercase tracking-wider mb-1.5">
                    Quantité reçue <span className="text-rose-500">*</span>
                  </label>
                  <input
                    type="number"
                    min="1"
                    step="1"
                    value={entryQte}
                    onChange={(e) => setEntryQte(e.target.value)}
                    placeholder="Ex: 12"
                    required
                    className="w-full px-4 py-3 bg-slate-50 border border-slate-200 rounded-xl font-bold text-slate-900 placeholder:text-slate-400 placeholder:font-normal focus:bg-white focus:outline-none focus:ring-2 focus:ring-[#0a3d8a] text-base"
                  />
                  <p className="text-[11px] text-slate-500 mt-1 font-medium">
                    Nombre de pièces reçues dans le colis
                  </p>
                </div>

                {/* Field 3: Prix unitaire FC */}
                <div>
                  <label className="block text-xs font-bold text-slate-700 uppercase tracking-wider mb-1.5">
                    Prix de vente FC <span className="text-rose-500">*</span>
                  </label>
                  <input
                    type="number"
                    min="100"
                    step="100"
                    value={entryPrixFC}
                    onChange={(e) => setEntryPrixFC(e.target.value)}
                    placeholder="Ex: 25000"
                    required
                    className="w-full px-4 py-3 bg-slate-50 border border-slate-200 rounded-xl font-bold text-slate-900 placeholder:text-slate-400 placeholder:font-normal focus:bg-white focus:outline-none focus:ring-2 focus:ring-[#0a3d8a] text-base"
                  />
                  <p className="text-[11px] text-slate-500 mt-1 font-medium">
                    {entryPrixFC ? (
                      <span className="text-amber-700 font-bold">
                        Soit ∼ {formatUSD(parseFloat(entryPrixFC || '0') / taux)} (taux {taux} FC)
                      </span>
                    ) : (
                      'Prix unitaire en Francs Congolais'
                    )}
                  </p>
                </div>

                {/* Field 4: Date d'arrivage */}
                <div>
                  <label className="block text-xs font-bold text-slate-700 uppercase tracking-wider mb-1.5">
                    Date d'arrivage <span className="text-rose-500">*</span>
                  </label>
                  <div className="relative">
                    <input
                      type="date"
                      value={entryDate}
                      onChange={(e) => setEntryDate(e.target.value)}
                      required
                      className="w-full px-4 py-3 bg-slate-50 border border-slate-200 rounded-xl font-bold text-slate-900 focus:bg-white focus:outline-none focus:ring-2 focus:ring-[#0a3d8a] text-sm"
                    />
                  </div>
                  {/* Dynamic full day name & date indicator */}
                  <div className="mt-1.5 flex items-center gap-1.5 text-xs font-bold text-[#0a3d8a] bg-blue-50 px-2.5 py-1.5 rounded-xl border border-blue-200">
                    <Calendar className="w-3.5 h-3.5 text-amber-600 shrink-0" />
                    <span>Jour sélectionné : <strong>{formatDateWithDay(entryDate)}</strong></span>
                  </div>
                </div>

              </div>

              {/* Note optionnelle */}
              <div>
                <label className="block text-xs font-bold text-slate-700 uppercase tracking-wider mb-1.5">
                  Observation / Origine du colis (Optionnel)
                </label>
                <input
                  type="text"
                  value={entryNote}
                  onChange={(e) => setEntryNote(e.target.value)}
                  placeholder="Ex: Colis arrivé par bus Classic Coach de Kasumbalesa"
                  className="w-full px-4 py-2.5 bg-slate-50 border border-slate-200 rounded-xl text-xs text-slate-800 placeholder:text-slate-400 focus:bg-white focus:outline-none focus:ring-1 focus:ring-[#0a3d8a]"
                />
              </div>

              {/* Submit CTA Button: Exactly 56px height, rounded-12px, orange accent hover */}
              <div className="pt-2">
                <button
                  type="submit"
                  style={{ height: '56px', borderRadius: '12px' }}
                  className="w-full bg-[#0a3d8a] hover:bg-amber-600 active:scale-98 text-white font-extrabold text-base tracking-wide flex items-center justify-center gap-2.5 shadow-lg shadow-blue-900/20 transition-all duration-200 cursor-pointer"
                >
                  <PackagePlus className="w-5 h-5 text-amber-300" />
                  <span>ENREGISTRER CETTE ENTRÉE (ARRIVAGE)</span>
                </button>
              </div>
            </form>
          </div>
        </div>
      )}

      {/* ===================== SECTION 2: FORMULAIRE VENTE ===================== */}
      {activeSubTab === 'sale' && (
        <div className="space-y-6">
          <div className="bg-white rounded-2xl p-6 shadow-md border border-slate-200">
            <div className="flex items-center justify-between border-b border-slate-100 pb-4 mb-5">
              <div className="flex items-center gap-2.5">
                <div className="w-10 h-10 rounded-xl bg-emerald-50 text-emerald-700 flex items-center justify-center font-bold">
                  <ShoppingCart className="w-5 h-5" />
                </div>
                <div>
                  <h2 className="text-lg font-black text-slate-900 tracking-tight">
                    Enregistrer une Vente Journalière
                  </h2>
                  <p className="text-xs text-slate-500">
                    Déduit le stock en temps réel et comptabilise la recette FC / USD
                  </p>
                </div>
              </div>

              <span className="hidden sm:inline-block text-xs font-bold text-emerald-800 bg-emerald-50 px-3 py-1 rounded-full border border-emerald-100">
                Sortie de Stock
              </span>
            </div>

            {/* If no codes exist in system yet */}
            {items.length === 0 ? (
              <div className="p-8 text-center bg-amber-50/70 border border-amber-200 rounded-2xl">
                <AlertOctagon className="w-10 h-10 text-amber-600 mx-auto mb-3" />
                <h4 className="text-base font-black text-amber-900 mb-1">
                  Aucun CODE disponible pour la vente
                </h4>
                <p className="text-xs text-amber-800 mb-4 max-w-md mx-auto">
                  Aucun CODE disponible. Ajoutez d'abord un CODE en ENTRÉE. <br />
                  <span className="font-bold">Exemple : CODE 2530</span>
                </p>
                <button
                  onClick={() => setActiveSubTab('entry')}
                  style={{ height: '56px', borderRadius: '12px' }}
                  className="px-6 bg-[#0a3d8a] hover:bg-amber-600 text-white text-sm font-bold inline-flex items-center gap-2 shadow-md transition"
                >
                  <PackagePlus className="w-4 h-4 text-amber-300" />
                  <span>Aller à l'onglet ENTRÉES</span>
                </button>
              </div>
            ) : (
              <>
                {/* Red alert toast for insufficient stock */}
                {saleError && (
                  <div className="mb-5 p-4 rounded-xl bg-rose-50 border border-rose-300 text-rose-900 text-xs sm:text-sm font-bold flex items-center gap-3 animate-shake">
                    <AlertOctagon className="w-5 h-5 text-rose-600 shrink-0" />
                    <div className="flex-1">
                      <span>{saleError}</span>
                    </div>
                  </div>
                )}

                {/* Green success banner */}
                {saleSuccess && (
                  <div className="mb-5 p-4 rounded-xl bg-emerald-50 border border-emerald-300 text-emerald-900 text-xs sm:text-sm font-semibold flex items-center gap-3">
                    <CheckCircle2 className="w-5 h-5 text-emerald-600 shrink-0" />
                    <div className="flex-1">
                      <span>{saleSuccess}</span>
                    </div>
                  </div>
                )}

                <form onSubmit={handleSubmitSale} className="space-y-4">
                  <div className="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-4 gap-4">
                    
                    {/* Field 1: Dropdown CODE */}
                    <div>
                      <div className="flex items-center justify-between mb-1.5">
                        <label className="block text-xs font-bold text-slate-700 uppercase tracking-wider">
                          Choisir le CODE <span className="text-rose-500">*</span>
                        </label>
                        <span className="text-[11px] font-black text-[#0a3d8a]">
                          Dispo: {currentSaleStockRemaining} pcs
                        </span>
                      </div>
                      <select
                        value={saleCode}
                        onChange={(e) => setSaleCode(e.target.value)}
                        required
                        className="w-full px-4 py-3 bg-slate-50 border border-slate-200 rounded-xl font-black text-slate-900 focus:bg-white focus:outline-none focus:ring-2 focus:ring-emerald-600 text-base cursor-pointer"
                      >
                        {items.map((it) => {
                          const totIn = it.entries.reduce((s, e) => s + e.qte, 0);
                          const totOut = sales.filter(s => s.code.toUpperCase() === it.code.toUpperCase()).reduce((s, e) => s + e.qte, 0);
                          const rest = Math.max(0, totIn - totOut);
                          return (
                            <option key={it.code} value={it.code}>
                              CODE {it.code} (Stock restant: {rest} pcs)
                            </option>
                          );
                        })}
                      </select>
                      <p className="text-[11px] text-slate-500 mt-1 font-medium">
                        Sélectionnez le CODE vendu
                      </p>
                    </div>

                    {/* Field 2: Quantité vendue */}
                    <div>
                      <label className="block text-xs font-bold text-slate-700 uppercase tracking-wider mb-1.5">
                        Quantité vendue <span className="text-rose-500">*</span>
                      </label>
                      <input
                        type="number"
                        min="1"
                        max={currentSaleStockRemaining}
                        value={saleQte}
                        onChange={(e) => setSaleQte(e.target.value)}
                        placeholder="Ex: 3"
                        required
                        className="w-full px-4 py-3 bg-slate-50 border border-slate-200 rounded-xl font-bold text-slate-900 placeholder:text-slate-400 placeholder:font-normal focus:bg-white focus:outline-none focus:ring-2 focus:ring-emerald-600 text-base"
                      />
                      <p className="text-[11px] text-slate-500 mt-1 font-medium">
                        Nombre d'articles emportés par le client
                      </p>
                    </div>

                    {/* Field 3: Prix unitaire de vente FC */}
                    <div>
                      <label className="block text-xs font-bold text-slate-700 uppercase tracking-wider mb-1.5">
                        Prix de vente unitaire FC <span className="text-rose-500">*</span>
                      </label>
                      <input
                        type="number"
                        min="100"
                        step="100"
                        value={salePrixFC}
                        onChange={(e) => setSalePrixFC(e.target.value)}
                        placeholder="Ex: 25000"
                        required
                        className="w-full px-4 py-3 bg-slate-50 border border-slate-200 rounded-xl font-bold text-slate-900 placeholder:text-slate-400 placeholder:font-normal focus:bg-white focus:outline-none focus:ring-2 focus:ring-emerald-600 text-base"
                      />
                      <p className="text-[11px] text-slate-500 mt-1 font-medium">
                        {salePrixFC ? (
                          <span className="text-emerald-700 font-bold">
                            Soit ∼ {formatUSD(parseFloat(salePrixFC || '0') / taux)}
                          </span>
                        ) : (
                          'Prix appliqué pour cet article'
                        )}
                      </p>
                    </div>

                    {/* Field 4: Date de vente */}
                    <div>
                      <label className="block text-xs font-bold text-slate-700 uppercase tracking-wider mb-1.5">
                        Date de la vente <span className="text-rose-500">*</span>
                      </label>
                      <input
                        type="date"
                        value={saleDate}
                        onChange={(e) => setSaleDate(e.target.value)}
                        required
                        className="w-full px-4 py-3 bg-slate-50 border border-slate-200 rounded-xl font-bold text-slate-900 focus:bg-white focus:outline-none focus:ring-2 focus:ring-emerald-600 text-sm"
                      />
                      {/* Dynamic full day name & date indicator */}
                      <div className="mt-1.5 flex items-center gap-1.5 text-xs font-bold text-emerald-800 bg-emerald-50 px-2.5 py-1.5 rounded-xl border border-emerald-200">
                        <Calendar className="w-3.5 h-3.5 text-emerald-600 shrink-0" />
                        <span>Jour de vente : <strong>{formatDateWithDay(saleDate)}</strong></span>
                      </div>
                    </div>

                  </div>

                  {/* Note optionnelle / Client */}
                  <div>
                    <label className="block text-xs font-bold text-slate-700 uppercase tracking-wider mb-1.5">
                      Client / Remarque (Optionnel)
                    </label>
                    <input
                      type="text"
                      value={saleNote}
                      onChange={(e) => setSaleNote(e.target.value)}
                      placeholder="Ex: Client comptoir, payé cash Francs"
                      className="w-full px-4 py-2.5 bg-slate-50 border border-slate-200 rounded-xl text-xs text-slate-800 placeholder:text-slate-400 focus:bg-white focus:outline-none focus:ring-1 focus:ring-emerald-600"
                    />
                  </div>

                  {/* Total estimé de la transaction */}
                  {saleQte && salePrixFC && (
                    <div className="p-3 bg-emerald-50/60 rounded-xl border border-emerald-200 flex items-center justify-between text-xs">
                      <span className="font-medium text-emerald-900">Total à encaisser :</span>
                      <span className="text-sm font-black text-emerald-800">
                        {formatFC(parseInt(saleQte, 10) * parseFloat(salePrixFC))}
                        <span className="text-xs font-semibold text-emerald-600 ml-1.5">
                          (∼{formatUSD((parseInt(saleQte, 10) * parseFloat(salePrixFC)) / taux)})
                        </span>
                      </span>
                    </div>
                  )}

                  {/* Submit CTA Button: Exactly 56px height, rounded-12px, tactile */}
                  <div className="pt-2">
                    <button
                      type="submit"
                      disabled={currentSaleStockRemaining <= 0}
                      style={{ height: '56px', borderRadius: '12px' }}
                      className={`w-full font-extrabold text-base tracking-wide flex items-center justify-center gap-2.5 shadow-lg transition-all duration-200 cursor-pointer ${
                        currentSaleStockRemaining <= 0
                          ? 'bg-slate-300 text-slate-500 cursor-not-allowed shadow-none'
                          : 'bg-emerald-700 hover:bg-emerald-800 active:scale-98 text-white shadow-emerald-900/20'
                      }`}
                    >
                      <ShoppingCart className="w-5 h-5 text-emerald-300" />
                      <span>VALIDER LA VENTE DU JOUR</span>
                    </button>
                  </div>
                </form>
              </>
            )}
          </div>
        </div>
      )}

      {/* ===================== SECTION 3: HISTORIQUE ET ACTIONS ===================== */}
      <div className="bg-white rounded-2xl p-6 shadow-md border border-slate-200">
        <div className="flex flex-col sm:flex-row items-start sm:items-center justify-between gap-3 border-b border-slate-100 pb-4 mb-4">
          <div className="flex items-center gap-2">
            <History className="w-5 h-5 text-[#0a3d8a]" />
            <h3 className="text-base font-black text-slate-900">
              Historique des Mouvements ({activeSubTab === 'entry' ? 'Arrivages Réception' : 'Ventes Effectuées'})
            </h3>
          </div>

          <div className="flex flex-wrap items-center gap-2">
            {/* Bouton Export Excel Rapport d'Arrivage & Ventes */}
            <button
              type="button"
              onClick={() => {
                const sums = items.map(it => calculateCodeSummary(it, sales, taux));
                exportProfessionalExcelReport({
                  items,
                  sales,
                  summaries: sums,
                  taux,
                  reportTitle: activeSubTab === 'entry' ? "Rapport Officiel des Arrivages" : "Journal des Ventes"
                });
              }}
              className="bg-emerald-700 hover:bg-emerald-800 text-white font-bold text-xs px-3 py-1.5 rounded-xl flex items-center gap-1.5 shadow-sm transition cursor-pointer"
              title="Télécharger le rapport officiel complet sous format Excel (.xls)"
            >
              <Download className="w-3.5 h-3.5" />
              <span>Exporter Rapport Excel</span>
            </button>

            {/* Filter by code */}
            {items.length > 0 && (
              <div className="flex items-center gap-2">
                <span className="text-xs font-semibold text-slate-500">Filtrer :</span>
                <select
                  value={historyFilterCode}
                  onChange={(e) => setHistoryFilterCode(e.target.value)}
                  className="bg-slate-50 border border-slate-200 rounded-xl px-3 py-1.5 text-xs font-bold text-slate-800 cursor-pointer outline-none"
                >
                  <option value="ALL">Tous les CODES</option>
                  {items.map(it => (
                    <option key={it.code} value={it.code}>CODE {it.code}</option>
                  ))}
                </select>
              </div>
            )}
          </div>
        </div>

        {/* Entries Table */}
        {activeSubTab === 'entry' && (
          <div className="space-y-3">
            {/* Arrivage KPI Strip */}
            {filteredEntries.length > 0 && (
              <div className="bg-amber-50/80 border border-amber-200 rounded-xl p-3 flex flex-wrap items-center justify-between gap-2 text-xs">
                <div className="flex items-center gap-2 text-amber-900 font-bold">
                  <span className="bg-amber-500 text-slate-950 px-2 py-0.5 rounded text-[10px] font-black uppercase">
                    RAPPORT D'ARRIVAGES
                  </span>
                  <span>{filteredEntries.length} arrivage(s) enregistré(s)</span>
                </div>
                <div className="flex items-center gap-3">
                  <span className="text-slate-600">
                    Total reçu : <strong className="text-emerald-700 font-black">+{filteredEntries.reduce((s, e) => s + e.qte, 0)} pcs</strong>
                  </span>
                  <span className="text-slate-600">
                    Valeur arrivages : <strong className="text-[#0a3d8a] font-black">{formatFC(filteredEntries.reduce((s, e) => s + e.qte * e.prixFC, 0))}</strong>
                  </span>
                </div>
              </div>
            )}

            {filteredEntries.length === 0 ? (
              <p className="text-xs text-slate-500 italic py-6 text-center">
                Aucun arrivage enregistré pour le moment.
              </p>
            ) : (
              <div className="overflow-x-auto rounded-xl border border-slate-200">
                <table className="w-full text-left text-xs border-collapse">
                  <thead>
                    <tr className="border-b border-slate-200 bg-slate-100 text-slate-700 font-black uppercase tracking-wider text-[11px]">
                      <th className="py-2.5 px-3">Date Complète avec Jour</th>
                      <th className="py-2.5 px-3">CODE</th>
                      <th className="py-2.5 px-3 text-center">Quantité Entrée</th>
                      <th className="py-2.5 px-3 text-right">Prix Unitaire</th>
                      <th className="py-2.5 px-3 text-right">Valeur Lot (FC / $)</th>
                      <th className="py-2.5 px-3">Observation</th>
                      <th className="py-2.5 px-3 text-center">Actions</th>
                    </tr>
                  </thead>
                  <tbody className="divide-y divide-slate-100">
                    {filteredEntries.map((entry) => {
                      const lotTotalFC = entry.qte * entry.prixFC;
                      return (
                        <tr key={entry.id} className="hover:bg-amber-50/40 transition">
                          <td className="py-2.5 px-3 font-black text-slate-900 whitespace-nowrap">
                            <span className="bg-slate-100 text-slate-800 px-2 py-0.5 rounded border border-slate-200">
                              {formatDateFullWithDay(entry.date)}
                            </span>
                          </td>
                          <td className="py-2.5 px-3 font-black text-[#0a3d8a]">
                            <span className="bg-blue-50 text-[#0a3d8a] px-2 py-0.5 rounded font-bold border border-blue-200">
                              CODE {entry.code}
                            </span>
                          </td>
                          <td className="py-2.5 px-3 text-center font-black text-emerald-700">
                            +{entry.qte} pcs
                          </td>
                          <td className="py-2.5 px-3 text-right font-medium text-slate-700 whitespace-nowrap">
                            {formatFC(entry.prixFC)}
                          </td>
                          <td className="py-2.5 px-3 text-right font-black text-[#0a3d8a] whitespace-nowrap">
                            <div>{formatFC(lotTotalFC)}</div>
                            <div className="text-[10px] text-amber-700 font-bold">
                              ∼{formatUSD(lotTotalFC / taux)}
                            </div>
                          </td>
                          <td className="py-2.5 px-3 text-slate-500 text-[11px] max-w-xs truncate">
                            {entry.note || '-'}
                          </td>
                          <td className="py-2.5 px-3 text-center whitespace-nowrap">
                            <div className="flex items-center justify-center gap-1.5">
                              <button
                                onClick={() => onEditEntry(entry)}
                                className="p-1.5 text-blue-700 hover:bg-blue-50 rounded-lg transition cursor-pointer"
                                title="Modifier cet arrivage"
                              >
                                <Edit2 className="w-3.5 h-3.5" />
                              </button>
                              <button
                                onClick={() => onDeleteEntry(entry.id, entry.code)}
                                className="p-1.5 text-rose-600 hover:bg-rose-50 rounded-lg transition cursor-pointer"
                                title="Supprimer cet arrivage"
                              >
                                <Trash2 className="w-3.5 h-3.5" />
                              </button>
                            </div>
                          </td>
                        </tr>
                      );
                    })}
                  </tbody>
                  {/* Table Footer Totals */}
                  <tfoot className="bg-slate-100 border-t-2 border-slate-300 font-black text-slate-900 text-xs">
                    <tr>
                      <td colSpan={2} className="py-2.5 px-3">
                        TOTAL DE TOUS LES ARRIVAGES
                      </td>
                      <td className="py-2.5 px-3 text-center text-emerald-800 font-black">
                        +{filteredEntries.reduce((s, e) => s + e.qte, 0)} pcs
                      </td>
                      <td className="py-2.5 px-3 text-right text-slate-500">
                        -
                      </td>
                      <td className="py-2.5 px-3 text-right text-[#0a3d8a] font-black">
                        <div>{formatFC(filteredEntries.reduce((s, e) => s + e.qte * e.prixFC, 0))}</div>
                        <div className="text-[10px] text-amber-700">
                          ∼{formatUSD(filteredEntries.reduce((s, e) => s + e.qte * e.prixFC, 0) / taux)}
                        </div>
                      </td>
                      <td colSpan={2} className="py-2.5 px-3 text-slate-500 font-medium">
                        Approvisionnements conformes
                      </td>
                    </tr>
                  </tfoot>
                </table>
              </div>
            )}
          </div>
        )}

        {/* Sales Table */}
        {activeSubTab === 'sale' && (
          <div className="space-y-3">
            {/* Sales KPI Strip */}
            {filteredSales.length > 0 && (
              <div className="bg-emerald-50/80 border border-emerald-200 rounded-xl p-3 flex flex-wrap items-center justify-between gap-2 text-xs">
                <div className="flex items-center gap-2 text-emerald-950 font-bold">
                  <span className="bg-emerald-600 text-white px-2 py-0.5 rounded text-[10px] font-black uppercase">
                    JOURNAL DES VENTES
                  </span>
                  <span>{filteredSales.length} transaction(s) de vente</span>
                </div>
                <div className="flex items-center gap-3">
                  <span className="text-slate-600">
                    Articles vendus : <strong className="text-emerald-700 font-black">{filteredSales.reduce((s, e) => s + e.qte, 0)} pcs</strong>
                  </span>
                  <span className="text-slate-600">
                    Total encaissé : <strong className="text-emerald-800 font-black">{formatFC(filteredSales.reduce((s, e) => s + e.qte * e.prixVenteFC, 0))}</strong>
                  </span>
                </div>
              </div>
            )}

            {filteredSales.length === 0 ? (
              <p className="text-xs text-slate-500 italic py-6 text-center">
                Aucune vente enregistrée pour le moment.
              </p>
            ) : (
              <div className="overflow-x-auto rounded-xl border border-slate-200">
                <table className="w-full text-left text-xs border-collapse">
                  <thead>
                    <tr className="border-b border-slate-200 bg-slate-100 text-slate-700 font-black uppercase tracking-wider text-[11px]">
                      <th className="py-2.5 px-3">Date Complète avec Jour</th>
                      <th className="py-2.5 px-3">CODE</th>
                      <th className="py-2.5 px-3 text-center">Quantité Vendue</th>
                      <th className="py-2.5 px-3 text-right">Prix Unitaire</th>
                      <th className="py-2.5 px-3 text-right">Montant Encaissé</th>
                      <th className="py-2.5 px-3">Client / Note</th>
                      <th className="py-2.5 px-3 text-center">Actions</th>
                    </tr>
                  </thead>
                  <tbody className="divide-y divide-slate-100">
                    {filteredSales.map((sale) => {
                      const totalSaleFC = sale.qte * sale.prixVenteFC;
                      return (
                        <tr key={sale.id} className="hover:bg-emerald-50/40 transition">
                          <td className="py-2.5 px-3 font-black text-slate-900 whitespace-nowrap">
                            <span className="bg-slate-100 text-slate-800 px-2 py-0.5 rounded border border-slate-200">
                              {formatDateFullWithDay(sale.date)}
                            </span>
                          </td>
                          <td className="py-2.5 px-3 font-black text-emerald-800">
                            <span className="bg-emerald-50 text-emerald-800 px-2 py-0.5 rounded font-bold border border-emerald-200">
                              CODE {sale.code}
                            </span>
                          </td>
                          <td className="py-2.5 px-3 text-center font-black text-emerald-700">
                            -{sale.qte} pcs
                          </td>
                          <td className="py-2.5 px-3 text-right font-medium text-slate-700 whitespace-nowrap">
                            {formatFC(sale.prixVenteFC)}
                          </td>
                          <td className="py-2.5 px-3 text-right font-black text-emerald-800 whitespace-nowrap">
                            <div>{formatFC(totalSaleFC)}</div>
                            <div className="text-[10px] text-emerald-600 font-bold">
                              ∼{formatUSD(totalSaleFC / taux)}
                            </div>
                          </td>
                          <td className="py-2.5 px-3 text-slate-500 text-[11px] max-w-xs truncate">
                            {sale.note || '-'}
                          </td>
                          <td className="py-2.5 px-3 text-center whitespace-nowrap">
                            <div className="flex items-center justify-center gap-1.5">
                              <button
                                onClick={() => onEditSale(sale)}
                                className="p-1.5 text-blue-700 hover:bg-blue-50 rounded-lg transition cursor-pointer"
                                title="Modifier cette vente"
                              >
                                <Edit2 className="w-3.5 h-3.5" />
                              </button>
                              <button
                                onClick={() => onDeleteSale(sale.id)}
                                className="p-1.5 text-rose-600 hover:bg-rose-50 rounded-lg transition cursor-pointer"
                                title="Supprimer cette vente"
                              >
                                <Trash2 className="w-3.5 h-3.5" />
                              </button>
                            </div>
                          </td>
                        </tr>
                      );
                    })}
                  </tbody>
                  {/* Table Footer Totals */}
                  <tfoot className="bg-emerald-900 text-white font-black text-xs">
                    <tr>
                      <td colSpan={2} className="py-2.5 px-3">
                        TOTAL DE TOUTES LES VENTES (FIN SAMEDI)
                      </td>
                      <td className="py-2.5 px-3 text-center text-emerald-300 font-black">
                        {filteredSales.reduce((s, e) => s + e.qte, 0)} pcs
                      </td>
                      <td className="py-2.5 px-3 text-right text-emerald-200">
                        -
                      </td>
                      <td className="py-2.5 px-3 text-right text-emerald-200 font-black">
                        <div>{formatFC(filteredSales.reduce((s, e) => s + e.qte * e.prixVenteFC, 0))}</div>
                        <div className="text-[10px] text-emerald-300">
                          ∼{formatUSD(filteredSales.reduce((s, e) => s + e.qte * e.prixVenteFC, 0) / taux)}
                        </div>
                      </td>
                      <td colSpan={2} className="py-2.5 px-3 text-emerald-200 font-medium">
                        Recettes enregistrées
                      </td>
                    </tr>
                  </tfoot>
                </table>
              </div>
            )}
          </div>
        )}

      </div>
    </div>
  );
};
