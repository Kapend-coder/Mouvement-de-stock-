import React, { useState } from 'react';
import { StockEntry, StockSale, StockItem } from '../types';
import { formatFC, formatUSD, formatDateFull, formatDateFullWithDay } from '../utils/formatters';
import {
  X,
  AlertTriangle,
  Save,
  Trash2,
  Calendar,
  Layers,
  History,
  TrendingDown,
  PackagePlus
} from 'lucide-react';

/* ==========================================================================
   MODAL 1: MODIFIER UNE ENTRÉE (ARRIVAGE)
   ========================================================================== */
interface EditEntryModalProps {
  entry: StockEntry;
  taux: number;
  onSave: (updated: StockEntry) => void;
  onClose: () => void;
}

export const EditEntryModal: React.FC<EditEntryModalProps> = ({
  entry,
  taux,
  onSave,
  onClose
}) => {
  const [qte, setQte] = useState(entry.qte.toString());
  const [prixFC, setPrixFC] = useState(entry.prixFC.toString());
  const [date, setDate] = useState(entry.date);
  const [note, setNote] = useState(entry.note || '');

  const handleSubmit = (e: React.FormEvent) => {
    e.preventDefault();
    const qteNum = parseInt(qte, 10);
    const prixNum = parseFloat(prixFC.replace(/\s/g, ''));

    if (isNaN(qteNum) || qteNum <= 0) {
      alert('Veuillez spécifier une quantité valide.');
      return;
    }
    if (isNaN(prixNum) || prixNum <= 0) {
      alert('Veuillez spécifier un prix valide en FC.');
      return;
    }

    onSave({
      ...entry,
      qte: qteNum,
      prixFC: prixNum,
      date,
      note: note.trim()
    });
  };

  return (
    <div className="fixed inset-0 z-50 flex items-center justify-center bg-slate-950/60 backdrop-blur-sm p-4 animate-fadeIn">
      <div className="bg-white rounded-2xl max-w-md w-full p-6 shadow-2xl border border-slate-200">
        <div className="flex items-center justify-between pb-3 border-b border-slate-100 mb-4">
          <div className="flex items-center gap-2">
            <PackagePlus className="w-5 h-5 text-[#0a3d8a]" />
            <h3 className="text-base font-black text-slate-900">
              Modifier Arrivage — CODE {entry.code}
            </h3>
          </div>
          <button onClick={onClose} className="p-1 text-slate-400 hover:text-slate-700 rounded-lg">
            <X className="w-5 h-5" />
          </button>
        </div>

        <form onSubmit={handleSubmit} className="space-y-4">
          <div>
            <label className="block text-xs font-bold text-slate-700 uppercase mb-1">
              Quantité d'arrivage (pcs)
            </label>
            <input
              type="number"
              min="1"
              value={qte}
              onChange={(e) => setQte(e.target.value)}
              required
              className="w-full px-3.5 py-2.5 bg-slate-50 border border-slate-200 rounded-xl font-bold text-slate-900 focus:bg-white focus:outline-none focus:ring-2 focus:ring-[#0a3d8a] text-sm"
            />
          </div>

          <div>
            <label className="block text-xs font-bold text-slate-700 uppercase mb-1">
              Prix de vente FC
            </label>
            <input
              type="number"
              min="100"
              step="100"
              value={prixFC}
              onChange={(e) => setPrixFC(e.target.value)}
              required
              className="w-full px-3.5 py-2.5 bg-slate-50 border border-slate-200 rounded-xl font-bold text-slate-900 focus:bg-white focus:outline-none focus:ring-2 focus:ring-[#0a3d8a] text-sm"
            />
            {prixFC && (
              <span className="text-[11px] text-amber-600 font-semibold block mt-1">
                ∼ {formatUSD(parseFloat(prixFC || '0') / taux)} (taux {taux} FC)
              </span>
            )}
          </div>

          <div>
            <label className="block text-xs font-bold text-slate-700 uppercase mb-1">
              Date d'arrivage
            </label>
            <input
              type="date"
              value={date}
              onChange={(e) => setDate(e.target.value)}
              required
              className="w-full px-3.5 py-2.5 bg-slate-50 border border-slate-200 rounded-xl font-bold text-slate-900 focus:bg-white focus:outline-none focus:ring-2 focus:ring-[#0a3d8a] text-sm"
            />
          </div>

          <div>
            <label className="block text-xs font-bold text-slate-700 uppercase mb-1">
              Observation
            </label>
            <input
              type="text"
              value={note}
              onChange={(e) => setNote(e.target.value)}
              className="w-full px-3.5 py-2 bg-slate-50 border border-slate-200 rounded-xl text-xs text-slate-900 focus:bg-white focus:outline-none focus:ring-1 focus:ring-[#0a3d8a]"
            />
          </div>

          <div className="flex items-center gap-3 pt-3 border-t border-slate-100">
            <button
              type="button"
              onClick={onClose}
              className="flex-1 py-3 rounded-xl bg-slate-100 hover:bg-slate-200 text-slate-700 font-bold text-xs"
            >
              Annuler
            </button>
            <button
              type="submit"
              className="flex-1 py-3 rounded-xl bg-[#0a3d8a] hover:bg-blue-800 text-white font-black text-xs shadow-md flex items-center justify-center gap-1.5"
            >
              <Save className="w-4 h-4" />
              <span>Enregistrer</span>
            </button>
          </div>
        </form>
      </div>
    </div>
  );
};

/* ==========================================================================
   MODAL 2: MODIFIER UNE VENTE
   ========================================================================== */
interface EditSaleModalProps {
  sale: StockSale;
  maxAvailable: number;
  taux: number;
  onSave: (updated: StockSale) => void;
  onClose: () => void;
}

export const EditSaleModal: React.FC<EditSaleModalProps> = ({
  sale,
  maxAvailable,
  taux,
  onSave,
  onClose
}) => {
  const [qte, setQte] = useState(sale.qte.toString());
  const [prixVenteFC, setPrixVenteFC] = useState(sale.prixVenteFC.toString());
  const [date, setDate] = useState(sale.date);
  const [note, setNote] = useState(sale.note || '');

  // Maximum allowed is current stock + old sale quantity
  const allowedMax = maxAvailable + sale.qte;

  const handleSubmit = (e: React.FormEvent) => {
    e.preventDefault();
    const qteNum = parseInt(qte, 10);
    const prixNum = parseFloat(prixVenteFC.replace(/\s/g, ''));

    if (isNaN(qteNum) || qteNum <= 0) {
      alert('Veuillez spécifier une quantité valide.');
      return;
    }
    if (qteNum > allowedMax) {
      alert(`Quantité trop élevée. Stock max disponible pour ce CODE : ${allowedMax} pcs.`);
      return;
    }
    if (isNaN(prixNum) || prixNum <= 0) {
      alert('Veuillez spécifier un prix valide.');
      return;
    }

    onSave({
      ...sale,
      qte: qteNum,
      prixVenteFC: prixNum,
      date,
      note: note.trim()
    });
  };

  return (
    <div className="fixed inset-0 z-50 flex items-center justify-center bg-slate-950/60 backdrop-blur-sm p-4 animate-fadeIn">
      <div className="bg-white rounded-2xl max-w-md w-full p-6 shadow-2xl border border-slate-200">
        <div className="flex items-center justify-between pb-3 border-b border-slate-100 mb-4">
          <div className="flex items-center gap-2">
            <TrendingDown className="w-5 h-5 text-emerald-700" />
            <h3 className="text-base font-black text-slate-900">
              Modifier Vente — CODE {sale.code}
            </h3>
          </div>
          <button onClick={onClose} className="p-1 text-slate-400 hover:text-slate-700 rounded-lg">
            <X className="w-5 h-5" />
          </button>
        </div>

        <form onSubmit={handleSubmit} className="space-y-4">
          <div>
            <div className="flex items-center justify-between mb-1">
              <label className="block text-xs font-bold text-slate-700 uppercase">
                Quantité vendue (pcs)
              </label>
              <span className="text-[11px] font-bold text-emerald-700">
                Max possible : {allowedMax} pcs
              </span>
            </div>
            <input
              type="number"
              min="1"
              max={allowedMax}
              value={qte}
              onChange={(e) => setQte(e.target.value)}
              required
              className="w-full px-3.5 py-2.5 bg-slate-50 border border-slate-200 rounded-xl font-bold text-slate-900 focus:bg-white focus:outline-none focus:ring-2 focus:ring-emerald-600 text-sm"
            />
          </div>

          <div>
            <label className="block text-xs font-bold text-slate-700 uppercase mb-1">
              Prix de vente FC
            </label>
            <input
              type="number"
              min="100"
              step="100"
              value={prixVenteFC}
              onChange={(e) => setPrixVenteFC(e.target.value)}
              required
              className="w-full px-3.5 py-2.5 bg-slate-50 border border-slate-200 rounded-xl font-bold text-slate-900 focus:bg-white focus:outline-none focus:ring-2 focus:ring-emerald-600 text-sm"
            />
          </div>

          <div>
            <label className="block text-xs font-bold text-slate-700 uppercase mb-1">
              Date de la vente
            </label>
            <input
              type="date"
              value={date}
              onChange={(e) => setDate(e.target.value)}
              required
              className="w-full px-3.5 py-2.5 bg-slate-50 border border-slate-200 rounded-xl font-bold text-slate-900 focus:bg-white focus:outline-none focus:ring-2 focus:ring-emerald-600 text-sm"
            />
          </div>

          <div>
            <label className="block text-xs font-bold text-slate-700 uppercase mb-1">
              Client / Note
            </label>
            <input
              type="text"
              value={note}
              onChange={(e) => setNote(e.target.value)}
              className="w-full px-3.5 py-2 bg-slate-50 border border-slate-200 rounded-xl text-xs text-slate-900 focus:bg-white focus:outline-none focus:ring-1 focus:ring-emerald-600"
            />
          </div>

          <div className="flex items-center gap-3 pt-3 border-t border-slate-100">
            <button
              type="button"
              onClick={onClose}
              className="flex-1 py-3 rounded-xl bg-slate-100 hover:bg-slate-200 text-slate-700 font-bold text-xs"
            >
              Annuler
            </button>
            <button
              type="submit"
              className="flex-1 py-3 rounded-xl bg-emerald-700 hover:bg-emerald-800 text-white font-black text-xs shadow-md flex items-center justify-center gap-1.5"
            >
              <Save className="w-4 h-4" />
              <span>Enregistrer</span>
            </button>
          </div>
        </form>
      </div>
    </div>
  );
};

/* ==========================================================================
   MODAL 3: HISTORIQUE DÉTAILLÉ D'UN CODE
   ========================================================================== */
interface CodeHistoryModalProps {
  item: StockItem;
  sales: StockSale[];
  taux: number;
  onClose: () => void;
}

export const CodeHistoryModal: React.FC<CodeHistoryModalProps> = ({
  item,
  sales,
  taux,
  onClose
}) => {
  const itemSales = sales.filter(s => s.code.toUpperCase() === item.code.toUpperCase());
  const totalIn = item.entries.reduce((s, e) => s + e.qte, 0);
  const totalOut = itemSales.reduce((s, e) => s + e.qte, 0);
  const remaining = Math.max(0, totalIn - totalOut);

  return (
    <div className="fixed inset-0 z-50 flex items-center justify-center bg-slate-950/60 backdrop-blur-sm p-4 animate-fadeIn">
      <div className="bg-white rounded-2xl max-w-lg w-full max-h-[85vh] flex flex-col p-6 shadow-2xl border border-slate-200">
        <div className="flex items-center justify-between pb-3 border-b border-slate-100">
          <div>
            <span className="bg-[#0a3d8a] text-white text-xs font-black px-2.5 py-0.5 rounded-lg mr-2">
              CODE {item.code}
            </span>
            <span className="text-xs font-bold text-slate-600">
              Historique complet des mouvements
            </span>
          </div>
          <button onClick={onClose} className="p-1 text-slate-400 hover:text-slate-700 rounded-lg">
            <X className="w-5 h-5" />
          </button>
        </div>

        {/* Quick Summary Pill */}
        <div className="grid grid-cols-3 gap-2 py-3 bg-slate-50 rounded-xl my-3 text-center text-xs">
          <div>
            <span className="text-slate-500 block text-[10px] uppercase font-bold">Total Reçu</span>
            <span className="font-black text-slate-900">{totalIn} pcs</span>
          </div>
          <div>
            <span className="text-slate-500 block text-[10px] uppercase font-bold">Total Vendu</span>
            <span className="font-black text-emerald-700">{totalOut} pcs</span>
          </div>
          <div>
            <span className="text-slate-500 block text-[10px] uppercase font-bold">Reste Actuel</span>
            <span className="font-black text-[#0a3d8a]">{remaining} pcs</span>
          </div>
        </div>

        {/* Scrollable list */}
        <div className="flex-1 overflow-y-auto space-y-4 pr-1">
          {/* Arrivages */}
          <div>
            <h4 className="text-xs font-bold text-[#0a3d8a] uppercase tracking-wide mb-2 flex items-center gap-1.5">
              <PackagePlus className="w-3.5 h-3.5" />
              <span>Arrivages / Réceptions ({item.entries.length})</span>
            </h4>
            <div className="space-y-1.5">
              {item.entries.map((entry) => (
                <div key={entry.id} className="p-2.5 bg-blue-50/50 rounded-xl border border-blue-100 text-xs flex items-center justify-between">
                  <div>
                    <span className="font-bold text-slate-800">{formatDateFullWithDay(entry.date)}</span>
                    {entry.note && <p className="text-[11px] text-slate-500 italic">{entry.note}</p>}
                  </div>
                  <div className="text-right">
                    <span className="font-black text-blue-900 text-sm">+{entry.qte} pcs</span>
                    <span className="block text-[10px] text-slate-500">{formatFC(entry.prixFC)}</span>
                  </div>
                </div>
              ))}
            </div>
          </div>

          {/* Ventes */}
          <div>
            <h4 className="text-xs font-bold text-emerald-800 uppercase tracking-wide mb-2 flex items-center gap-1.5">
              <TrendingDown className="w-3.5 h-3.5" />
              <span>Ventes Enregistrées ({itemSales.length})</span>
            </h4>
            {itemSales.length === 0 ? (
              <p className="text-[11px] text-slate-400 italic">Aucune vente pour ce CODE.</p>
            ) : (
              <div className="space-y-1.5">
                {itemSales.map((sale) => (
                  <div key={sale.id} className="p-2.5 bg-emerald-50/50 rounded-xl border border-emerald-100 text-xs flex items-center justify-between">
                    <div>
                      <span className="font-bold text-slate-800">{formatDateFullWithDay(sale.date)}</span>
                      {sale.note && <p className="text-[11px] text-slate-500 italic">{sale.note}</p>}
                    </div>
                    <div className="text-right">
                      <span className="font-black text-emerald-800 text-sm">-{sale.qte} pcs</span>
                      <span className="block text-[10px] text-slate-500 font-semibold">{formatFC(sale.qte * sale.prixVenteFC)}</span>
                    </div>
                  </div>
                ))}
              </div>
            )}
          </div>
        </div>

        <div className="pt-3 border-t border-slate-100 mt-2">
          <button
            onClick={onClose}
            className="w-full py-2.5 rounded-xl bg-slate-800 hover:bg-slate-900 text-white font-bold text-xs"
          >
            Fermer
          </button>
        </div>
      </div>
    </div>
  );
};

/* ==========================================================================
   MODAL 4: CONFIRMATION SUPPRESSION
   ========================================================================== */
interface ConfirmDeleteModalProps {
  title: string;
  message: string;
  confirmLabel?: string;
  onConfirm: () => void;
  onCancel: () => void;
}

export const ConfirmDeleteModal: React.FC<ConfirmDeleteModalProps> = ({
  title,
  message,
  confirmLabel = 'Supprimer définitivement',
  onConfirm,
  onCancel
}) => {
  return (
    <div className="fixed inset-0 z-50 flex items-center justify-center bg-slate-950/60 backdrop-blur-sm p-4 animate-fadeIn">
      <div className="bg-white rounded-2xl max-w-sm w-full p-6 shadow-2xl border border-slate-200 text-center">
        <div className="w-12 h-12 rounded-2xl bg-rose-100 text-rose-600 flex items-center justify-center mx-auto mb-4">
          <AlertTriangle className="w-6 h-6" />
        </div>

        <h3 className="text-base font-black text-slate-900 mb-2">
          {title}
        </h3>

        <p className="text-xs text-slate-600 mb-6 leading-relaxed">
          {message}
        </p>

        <div className="flex items-center gap-3">
          <button
            onClick={onCancel}
            className="flex-1 py-3 rounded-xl bg-slate-100 hover:bg-slate-200 text-slate-700 font-bold text-xs cursor-pointer"
          >
            Annuler
          </button>
          <button
            onClick={onConfirm}
            className="flex-1 py-3 rounded-xl bg-rose-600 hover:bg-rose-700 text-white font-black text-xs shadow-md shadow-rose-900/20 cursor-pointer"
          >
            {confirmLabel}
          </button>
        </div>
      </div>
    </div>
  );
};
