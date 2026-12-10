import React, { useState, useMemo } from 'react';
import { StockItem, StockSale, CodeStockSummary } from '../types';
import {
  calculateCodeSummary,
  formatFC,
  formatUSD,
  getWeekDays,
  getDayNameFrench,
  formatDateWithDay,
  formatDateFullWithDay,
  downloadExcelCSV,
  getTodayDate
} from '../utils/formatters';
import { exportProfessionalExcelReport } from '../utils/excelGenerator';
import {
  Boxes,
  TrendingUp,
  AlertTriangle,
  Search,
  PlusCircle,
  ShoppingCart,
  History,
  Trash2,
  PackageX,
  ArrowUpDown,
  CircleDollarSign,
  Table as TableIcon,
  LayoutGrid,
  Download,
  Calendar,
  Sparkles,
  CheckCircle2,
  MinusCircle,
  Plus,
  Layers,
  ArrowRight
} from 'lucide-react';

interface DashboardTabProps {
  items: StockItem[];
  sales: StockSale[];
  taux: number;
  onNavigateToEntries: () => void;
  onQuickAddEntry: (code: string) => void;
  onQuickAddSale: (code: string) => void;
  onQuickSaleOne?: (code: string) => void;
  onViewHistory: (code: string) => void;
  onDeleteCode: (code: string) => void;
}

export const DashboardTab: React.FC<DashboardTabProps> = ({
  items,
  sales,
  taux,
  onNavigateToEntries,
  onQuickAddEntry,
  onQuickAddSale,
  onQuickSaleOne,
  onViewHistory,
  onDeleteCode
}) => {
  const [searchCode, setSearchCode] = useState('');
  const [sortBy, setSortBy] = useState<'code' | 'stock_asc' | 'stock_desc' | 'valeur' | 'ventes'>('code');
  const [viewMode, setViewMode] = useState<'excel' | 'cards'>('excel');
  const [filterStock, setFilterStock] = useState<'all' | 'in_stock' | 'low' | 'out'>('all');
  const [selectedDayFilter, setSelectedDayFilter] = useState<string | null>(null); // e.g. '2026-10-10' or null for all
  const [toastMessage, setToastMessage] = useState<string | null>(null);

  // Compute 6-day week range: Lundi au Samedi
  const weekDays = useMemo(() => getWeekDays(), []);

  // Compute daily sales breakdown for the current week (Lundi à Samedi)
  const weekSalesStats = useMemo(() => {
    return weekDays.map((day) => {
      const daySales = sales.filter((s) => s.date === day.date);
      const totalPieces = daySales.reduce((sum, s) => sum + Number(s.qte || 0), 0);
      const totalAmountFC = daySales.reduce(
        (sum, s) => sum + Number(s.qte || 0) * Number(s.prixVenteFC || 0),
        0
      );
      const totalAmountUSD = totalAmountFC / (taux > 0 ? taux : 2850);
      return {
        ...day,
        totalPieces,
        totalAmountFC,
        totalAmountUSD
      };
    });
  }, [weekDays, sales, taux]);

  // Compute summaries for all items
  const summaries: CodeStockSummary[] = useMemo(() => {
    return items.map((item) => calculateCodeSummary(item, sales, taux));
  }, [items, sales, taux]);

  // Overall KPI metrics
  const totalCodesCount = summaries.length;
  const totalStockPieces = summaries.reduce((sum, s) => sum + s.remainingStock, 0);
  const totalPiecesVendues = summaries.reduce((sum, s) => sum + s.totalSold, 0);

  const totalValeurStockFC = summaries.reduce((sum, s) => sum + s.remainingValueFC, 0);
  const totalValeurStockUSD = totalValeurStockFC / (taux > 0 ? taux : 2850);

  const totalArgentVenduFC = summaries.reduce((sum, s) => sum + s.totalSalesFC, 0);
  const totalArgentVenduUSD = totalArgentVenduFC / (taux > 0 ? taux : 2850);

  const stockAlertsCount = summaries.filter((s) => s.remainingStock <= 2 && s.remainingStock > 0).length;
  const stockRuptureCount = summaries.filter((s) => s.remainingStock === 0).length;

  // Filter and sort items
  const filteredSummaries = useMemo(() => {
    let result = summaries.filter((s) =>
      s.code.toLowerCase().includes(searchCode.trim().toLowerCase())
    );

    // Stock availability filter
    if (filterStock === 'in_stock') {
      result = result.filter((s) => s.remainingStock > 2);
    } else if (filterStock === 'low') {
      result = result.filter((s) => s.remainingStock > 0 && s.remainingStock <= 2);
    } else if (filterStock === 'out') {
      result = result.filter((s) => s.remainingStock === 0);
    }

    // Specific day filter if user clicked a day in the weekly calendar
    if (selectedDayFilter) {
      const activeCodesForDay = new Set(
        sales.filter((s) => s.date === selectedDayFilter).map((s) => s.code.toUpperCase())
      );
      result = result.filter((s) => activeCodesForDay.has(s.code.toUpperCase()));
    }

    // Sorting
    if (sortBy === 'code') {
      result.sort((a, b) => a.code.localeCompare(b.code, undefined, { numeric: true }));
    } else if (sortBy === 'stock_asc') {
      result.sort((a, b) => a.remainingStock - b.remainingStock);
    } else if (sortBy === 'stock_desc') {
      result.sort((a, b) => b.remainingStock - a.remainingStock);
    } else if (sortBy === 'valeur') {
      result.sort((a, b) => b.remainingValueFC - a.remainingValueFC);
    } else if (sortBy === 'ventes') {
      result.sort((a, b) => b.totalSold - a.totalSold);
    }

    return result;
  }, [summaries, searchCode, sortBy, filterStock, selectedDayFilter, sales]);

  // Quick -1 sale action with temporary toast
  const handleDirectSaleOne = (code: string) => {
    if (onQuickSaleOne) {
      onQuickSaleOne(code);
      setToastMessage(`✓ 1 vente enregistrée pour le CODE ${code}`);
      setTimeout(() => setToastMessage(null), 3000);
    } else {
      onQuickAddSale(code);
    }
  };

  // Export Table as Highly Professional Styled Microsoft Excel Workbook (.xls)
  const handleExportExcelCSV = () => {
    exportProfessionalExcelReport({
      items,
      sales,
      summaries: filteredSummaries,
      taux,
      reportTitle: 'Tableau de Bord & Journal des Arrivages'
    });
    setToastMessage('✓ Classeur Excel officiel généré avec succès !');
    setTimeout(() => setToastMessage(null), 3000);
  };

  return (
    <div className="space-y-6 pb-28">

      {/* Floating Action Toast */}
      {toastMessage && (
        <div className="fixed top-20 right-4 z-50 bg-emerald-700 text-white font-bold text-xs px-4 py-2.5 rounded-xl shadow-xl flex items-center gap-2 animate-bounce">
          <CheckCircle2 className="w-4 h-4 text-emerald-200" />
          <span>{toastMessage}</span>
        </div>
      )}

      {/* 1. TABLEAU DE BORD - KPI PRINCIPAUX */}
      <div className="grid grid-cols-2 lg:grid-cols-4 gap-3 sm:gap-4">
        
        {/* KPI 1 : Caisse Ventes Total */}
        <div className="bg-gradient-to-br from-emerald-600 to-emerald-800 text-white rounded-2xl p-4 shadow-lg border border-emerald-500/40 relative overflow-hidden">
          <div className="flex items-center justify-between mb-1">
            <span className="text-[11px] font-black uppercase tracking-wider text-emerald-100">
              Total Ventes Semaine
            </span>
            <div className="w-8 h-8 rounded-lg bg-emerald-500/30 flex items-center justify-center">
              <TrendingUp className="w-4 h-4 text-emerald-100" />
            </div>
          </div>
          <div className="text-xl sm:text-2xl font-black tracking-tight leading-tight">
            {formatFC(totalArgentVenduFC)}
          </div>
          <div className="text-xs font-bold text-emerald-200 mt-1 flex items-center justify-between">
            <span>∼ {formatUSD(totalArgentVenduUSD)}</span>
            <span className="bg-emerald-950/40 px-2 py-0.5 rounded-full text-[10px] font-black">
              {totalPiecesVendues} pcs vendues
            </span>
          </div>
        </div>

        {/* KPI 2 : Valeur Stock Restant */}
        <div className="bg-gradient-to-br from-[#0a3d8a] to-blue-900 text-white rounded-2xl p-4 shadow-lg border border-blue-800/60 relative overflow-hidden">
          <div className="flex items-center justify-between mb-1">
            <span className="text-[11px] font-black uppercase tracking-wider text-blue-200">
              Valeur Stock Restant
            </span>
            <div className="w-8 h-8 rounded-lg bg-blue-700/40 flex items-center justify-center">
              <CircleDollarSign className="w-4 h-4 text-amber-400" />
            </div>
          </div>
          <div className="text-xl sm:text-2xl font-black tracking-tight leading-tight">
            {formatFC(totalValeurStockFC)}
          </div>
          <div className="text-xs font-bold text-amber-300 mt-1 flex items-center justify-between">
            <span>∼ {formatUSD(totalValeurStockUSD)}</span>
            <span className="bg-blue-950/50 px-2 py-0.5 rounded-full text-[10px] font-black text-blue-100">
              {totalStockPieces} pcs en rayon
            </span>
          </div>
        </div>

        {/* KPI 3 : Total Articles & Codes */}
        <div className="bg-white rounded-2xl p-4 shadow-md border border-slate-200 flex flex-col justify-between">
          <div className="flex items-center justify-between mb-1">
            <span className="text-[11px] font-black uppercase tracking-wider text-slate-500">
              Articles Gérés
            </span>
            <div className="w-8 h-8 rounded-lg bg-blue-50 text-[#0a3d8a] flex items-center justify-center">
              <Boxes className="w-4 h-4" />
            </div>
          </div>
          <div className="text-2xl sm:text-3xl font-black text-slate-900 tracking-tight">
            {totalCodesCount} <span className="text-sm font-bold text-slate-500">CODES</span>
          </div>
          <div className="text-xs text-slate-600 mt-1 font-semibold flex items-center justify-between">
            <span>Stock physique total :</span>
            <span className="font-black text-[#0a3d8a]">{totalStockPieces} pcs</span>
          </div>
        </div>

        {/* KPI 4 : Alertes & Ruptures */}
        <div className={`rounded-2xl p-4 shadow-md border flex flex-col justify-between ${
          stockRuptureCount > 0 || stockAlertsCount > 0
            ? 'bg-amber-50/80 border-amber-200'
            : 'bg-white border-slate-200'
        }`}>
          <div className="flex items-center justify-between mb-1">
            <span className="text-[11px] font-black uppercase tracking-wider text-slate-500">
              État des Stocks
            </span>
            <div className={`w-8 h-8 rounded-lg flex items-center justify-center ${
              stockRuptureCount > 0
                ? 'bg-rose-100 text-rose-600'
                : stockAlertsCount > 0
                ? 'bg-amber-100 text-amber-600'
                : 'bg-emerald-100 text-emerald-600'
            }`}>
              <AlertTriangle className="w-4 h-4" />
            </div>
          </div>
          <div className="flex items-baseline gap-2">
            <div className="text-2xl font-black text-slate-900">
              {stockAlertsCount + stockRuptureCount}
            </div>
            <span className="text-xs font-bold text-slate-500">alertes</span>
          </div>
          <div className="text-[11px] text-slate-600 mt-1 font-medium flex items-center justify-between">
            <span className={stockRuptureCount > 0 ? 'text-rose-600 font-bold' : ''}>
              {stockRuptureCount} rupture(s)
            </span>
            <span className={stockAlertsCount > 0 ? 'text-amber-700 font-bold' : ''}>
              {stockAlertsCount} faible(s)
            </span>
          </div>
        </div>

      </div>

      {/* 2. CALENDRIER DE SEMAINE : DU LUNDI AU SAMEDI (AVEC DATES ET FOCUS SAMEDI) */}
      <div className="bg-white rounded-2xl p-4 sm:p-5 shadow-md border border-slate-200">
        <div className="flex flex-col sm:flex-row items-start sm:items-center justify-between gap-3 mb-3 pb-3 border-b border-slate-100">
          <div className="flex items-center gap-2.5">
            <div className="w-9 h-9 rounded-xl bg-[#0a3d8a] text-white flex items-center justify-center">
              <Calendar className="w-5 h-5 text-amber-400" />
            </div>
            <div>
              <h3 className="text-sm sm:text-base font-black text-slate-950 uppercase tracking-tight">
                Suivi Hebdomadaire : Du Lundi au Samedi
              </h3>
              <p className="text-xs text-slate-500 font-medium">
                Ventes journalières détaillées • <strong className="text-amber-700">Samedi : Jour de Clôture Hebdomadaire</strong>
              </p>
            </div>
          </div>

          {selectedDayFilter && (
            <button
              onClick={() => setSelectedDayFilter(null)}
              className="text-xs font-bold text-[#0a3d8a] hover:underline bg-blue-50 px-3 py-1 rounded-full cursor-pointer"
            >
              Afficher toute la semaine
            </button>
          )}
        </div>

        {/* Grille des 6 jours : Lundi à Samedi */}
        <div className="grid grid-cols-2 sm:grid-cols-3 lg:grid-cols-6 gap-2 sm:gap-2.5">
          {weekSalesStats.map((day) => {
            const isSelected = selectedDayFilter === day.date;
            const isSat = day.isSaturday;

            return (
              <button
                key={day.date}
                type="button"
                onClick={() => setSelectedDayFilter(isSelected ? null : day.date)}
                className={`p-3 rounded-xl border text-left transition relative cursor-pointer ${
                  isSelected
                    ? 'ring-2 ring-[#0a3d8a] bg-blue-50/90 border-[#0a3d8a]'
                    : isSat
                    ? 'bg-amber-50/70 border-amber-300 hover:border-amber-400'
                    : day.isToday
                    ? 'bg-blue-50/40 border-blue-200 hover:border-blue-300'
                    : 'bg-slate-50/70 border-slate-200 hover:border-slate-300'
                }`}
              >
                {/* Badge Samedi Clôture ou Aujourd'hui */}
                <div className="flex items-center justify-between mb-1">
                  <span className={`text-[11px] font-black uppercase tracking-tight ${
                    isSat ? 'text-amber-900' : 'text-slate-700'
                  }`}>
                    {day.dayName}
                  </span>
                  {isSat ? (
                    <span className="text-[9px] font-black bg-amber-400 text-slate-950 px-1.5 py-0.5 rounded-full uppercase">
                      Clôture
                    </span>
                  ) : day.isToday ? (
                    <span className="text-[9px] font-black bg-blue-600 text-white px-1.5 py-0.5 rounded-full uppercase">
                      Aujourd'hui
                    </span>
                  ) : null}
                </div>

                {/* Date écrite DD/MM/YYYY */}
                <div className="text-[11px] font-bold text-slate-500 mb-1.5 flex items-center justify-between">
                  <span>{day.fullDateFormatted || day.dateFormatted}</span>
                  {isSat && (
                    <span className="text-[10px] text-amber-700 font-black">Fin Semaine</span>
                  )}
                </div>

                {/* Ventes du jour */}
                <div className="mt-1 pt-1.5 border-t border-slate-200/80">
                  <div className="text-xs font-black text-slate-900">
                    {day.totalPieces > 0 ? `${day.totalPieces} vendus` : '0 vente'}
                  </div>
                  <div className={`text-[11px] font-bold mt-0.5 ${
                    day.totalAmountFC > 0 ? 'text-emerald-700' : 'text-slate-400'
                  }`}>
                    {day.totalAmountFC > 0 ? formatFC(day.totalAmountFC) : '0 FC'}
                  </div>
                </div>
              </button>
            );
          })}
        </div>

        {/* ═══ BANDEAU MAJEUR : FIN SAMEDI (RÉCAPITULATIF OFFICIEL DE SEMAINE) ═══ */}
        <div className="mt-4 bg-gradient-to-r from-amber-500 via-amber-600 to-amber-700 text-slate-950 rounded-2xl p-4 shadow-md border border-amber-400">
          <div className="flex flex-col md:flex-row items-start md:items-center justify-between gap-3">
            <div className="flex items-center gap-3">
              <div className="w-10 h-10 rounded-xl bg-slate-950 text-amber-400 flex items-center justify-center shrink-0 shadow-sm font-black text-sm">
                SAM
              </div>
              <div>
                <div className="flex items-center gap-2">
                  <span className="bg-slate-950 text-white text-[10px] font-black uppercase px-2 py-0.5 rounded tracking-wider">
                    FIN SAMEDI
                  </span>
                  <h4 className="font-black text-sm sm:text-base text-slate-950">
                    RÉCAPITULATIF DU CYCLE HEBDOMADAIRE (DU LUNDI AU SAMEDI)
                  </h4>
                </div>
                <p className="text-xs text-slate-900 font-semibold mt-0.5">
                  Samedi finalise la semaine : nombre d'articles vendus, total de l'argent encaissé et reste en stock en boutique.
                </p>
              </div>
            </div>

            <div className="flex flex-wrap items-center gap-2 self-stretch md:self-auto">
              <button
                type="button"
                onClick={handleExportExcelCSV}
                className="flex-1 md:flex-initial bg-slate-950 hover:bg-slate-900 active:scale-95 text-white font-black text-xs px-4 py-2.5 rounded-xl shadow-md flex items-center justify-center gap-1.5 transition cursor-pointer"
              >
                <Download className="w-4 h-4 text-amber-400" />
                <span>EXPORTER CLASSEUR EXCEL (.XLS)</span>
              </button>
            </div>
          </div>

          {/* 3 Blocs Clés Fin Samedi */}
          <div className="grid grid-cols-1 sm:grid-cols-3 gap-2.5 mt-3 pt-3 border-t border-amber-400/80">
            {/* 1. Articles vendus */}
            <div className="bg-white/90 backdrop-blur-sm rounded-xl p-2.5 border border-amber-300 flex items-center justify-between">
              <div>
                <div className="text-[10px] font-black uppercase tracking-wider text-slate-600">
                  Articles Vendus (Semaine)
                </div>
                <div className="text-base font-black text-emerald-800">
                  {totalPiecesVendues} pièces
                </div>
              </div>
              <span className="text-xs font-black bg-emerald-100 text-emerald-900 px-2 py-1 rounded-lg">
                Sorties
              </span>
            </div>

            {/* 2. Total Argent Vendu */}
            <div className="bg-white/90 backdrop-blur-sm rounded-xl p-2.5 border border-amber-300 flex items-center justify-between">
              <div>
                <div className="text-[10px] font-black uppercase tracking-wider text-slate-600">
                  Montant Encaissé (FC & $)
                </div>
                <div className="text-base font-black text-slate-950">
                  {formatFC(totalArgentVenduFC)}
                </div>
                <div className="text-[10px] font-bold text-emerald-700">
                  ∼ {formatUSD(totalArgentVenduUSD)}
                </div>
              </div>
              <span className="text-xs font-black bg-amber-100 text-amber-950 px-2 py-1 rounded-lg">
                Caisse
              </span>
            </div>

            {/* 3. Reste en Stock */}
            <div className="bg-white/90 backdrop-blur-sm rounded-xl p-2.5 border border-amber-300 flex items-center justify-between">
              <div>
                <div className="text-[10px] font-black uppercase tracking-wider text-slate-600">
                  Reste en Stock (Clôture)
                </div>
                <div className="text-base font-black text-[#0a3d8a]">
                  {totalStockPieces} pièces
                </div>
                <div className="text-[10px] font-bold text-blue-900">
                  Valeur : {formatFC(totalValeurStockFC)}
                </div>
              </div>
              <span className="text-xs font-black bg-blue-100 text-blue-950 px-2 py-1 rounded-lg">
                Rayons
              </span>
            </div>
          </div>
        </div>
      </div>

      {/* 3. BARRE D'OUTILS & CONTRÔLE D'AFFICHAGE */}
      <div className="bg-white rounded-2xl p-4 shadow-md border border-slate-200 flex flex-col md:flex-row items-stretch md:items-center justify-between gap-3">
        
        {/* Recherche par Code */}
        <div className="relative flex-1">
          <Search className="w-4 h-4 text-slate-400 absolute left-3.5 top-1/2 -translate-y-1/2" />
          <input
            type="text"
            value={searchCode}
            onChange={(e) => setSearchCode(e.target.value)}
            placeholder="Rechercher un CODE article (ex: 2530, B14)..."
            className="w-full pl-10 pr-4 py-2 bg-slate-50 border border-slate-200 rounded-xl text-xs sm:text-sm focus:outline-none focus:ring-2 focus:ring-[#0a3d8a] focus:bg-white transition"
          />
          {searchCode && (
            <button
              onClick={() => setSearchCode('')}
              className="absolute right-3 top-1/2 -translate-y-1/2 text-xs font-semibold text-slate-400 hover:text-slate-700 cursor-pointer"
            >
              Effacer
            </button>
          )}
        </div>

        {/* Filtres de Stock */}
        <div className="flex items-center gap-1.5 overflow-x-auto pb-1 md:pb-0 text-xs">
          <button
            onClick={() => setFilterStock('all')}
            className={`px-3 py-1.5 rounded-xl font-bold transition whitespace-nowrap cursor-pointer ${
              filterStock === 'all'
                ? 'bg-[#0a3d8a] text-white shadow-sm'
                : 'bg-slate-100 text-slate-700 hover:bg-slate-200'
            }`}
          >
            Tous ({summaries.length})
          </button>
          <button
            onClick={() => setFilterStock('in_stock')}
            className={`px-3 py-1.5 rounded-xl font-bold transition whitespace-nowrap cursor-pointer ${
              filterStock === 'in_stock'
                ? 'bg-emerald-700 text-white shadow-sm'
                : 'bg-emerald-50 text-emerald-800 hover:bg-emerald-100'
            }`}
          >
            En stock
          </button>
          <button
            onClick={() => setFilterStock('low')}
            className={`px-3 py-1.5 rounded-xl font-bold transition whitespace-nowrap cursor-pointer ${
              filterStock === 'low'
                ? 'bg-amber-600 text-white shadow-sm'
                : 'bg-amber-50 text-amber-800 hover:bg-amber-100'
            }`}
          >
            Alerte (≤2)
          </button>
          <button
            onClick={() => setFilterStock('out')}
            className={`px-3 py-1.5 rounded-xl font-bold transition whitespace-nowrap cursor-pointer ${
              filterStock === 'out'
                ? 'bg-rose-700 text-white shadow-sm'
                : 'bg-rose-50 text-rose-800 hover:bg-rose-100'
            }`}
          >
            Rupture (0)
          </button>
        </div>

        {/* Actions : Export Excel, Sélecteur de vue (Excel vs Cartes), Nouvel Arrivage */}
        <div className="flex items-center gap-2">
          
          {/* Bouton Export Excel CSV */}
          <button
            onClick={handleExportExcelCSV}
            title="Télécharger la liste sous format feuille Excel (.csv)"
            className="bg-emerald-700 hover:bg-emerald-800 active:scale-95 text-white px-3.5 py-2 rounded-xl text-xs font-bold flex items-center gap-1.5 shadow-sm transition whitespace-nowrap cursor-pointer"
          >
            <Download className="w-3.5 h-3.5" />
            <span className="hidden sm:inline">Exporter</span> <span>Excel</span>
          </button>

          {/* Toggle Vue : Liste Excel vs Cartes */}
          <div className="bg-slate-100 p-1 rounded-xl flex items-center gap-1 border border-slate-200">
            <button
              onClick={() => setViewMode('excel')}
              title="Affichage sous forme de Liste Excel compacte (Recommandé)"
              className={`p-1.5 rounded-lg text-xs font-bold flex items-center gap-1 transition cursor-pointer ${
                viewMode === 'excel'
                  ? 'bg-white text-[#0a3d8a] shadow-sm'
                  : 'text-slate-500 hover:text-slate-800'
              }`}
            >
              <TableIcon className="w-4 h-4" />
              <span className="hidden lg:inline">Liste Excel</span>
            </button>
            <button
              onClick={() => setViewMode('cards')}
              title="Affichage sous forme de cartes"
              className={`p-1.5 rounded-lg text-xs font-bold flex items-center gap-1 transition cursor-pointer ${
                viewMode === 'cards'
                  ? 'bg-white text-[#0a3d8a] shadow-sm'
                  : 'text-slate-500 hover:text-slate-800'
              }`}
            >
              <LayoutGrid className="w-4 h-4" />
              <span className="hidden lg:inline">Cartes</span>
            </button>
          </div>

          {/* Bouton Nouvel arrivage */}
          <button
            onClick={onNavigateToEntries}
            className="bg-[#0a3d8a] hover:bg-blue-800 active:scale-95 text-white px-3.5 py-2 rounded-xl font-bold text-xs flex items-center gap-1.5 shadow-sm transition whitespace-nowrap cursor-pointer"
          >
            <PlusCircle className="w-4 h-4 text-amber-400" />
            <span className="hidden sm:inline">Ajouter</span> <span>Arrivage</span>
          </button>
        </div>

      </div>

      {/* 4. AFFICHAGE DES ARTICLES (LISTE EXCEL DENSE PAR DÉFAUT OU CARTES) */}
      {items.length === 0 ? (
        /* Empty State */
        <div className="bg-white rounded-3xl p-8 sm:p-12 shadow-xl border border-slate-200 text-center max-w-xl mx-auto">
          <div className="w-20 h-20 mx-auto rounded-3xl bg-blue-50 border-2 border-blue-100 flex items-center justify-center text-[#0a3d8a] mb-5 shadow-inner">
            <PackageX className="w-10 h-10 text-[#0a3d8a]" />
          </div>

          <h3 className="text-xl font-black text-slate-900 tracking-tight mb-2">
            Votre stock est actuellement vierge
          </h3>

          <p className="text-slate-600 text-xs sm:text-sm leading-relaxed mb-6">
            Commencez par ajouter votre premier CODE d'approvisionnement. <br />
            <span className="font-bold text-[#0a3d8a] bg-blue-50 px-2.5 py-1 rounded-md inline-block mt-2">
              Exemple : CODE 2530 • Prix : 25 000 FC • Quantité : 12
            </span>
          </p>

          <button
            onClick={onNavigateToEntries}
            className="w-full sm:w-auto inline-flex items-center justify-center gap-2 px-8 h-12 bg-gradient-to-r from-[#0a3d8a] to-blue-800 hover:from-blue-900 hover:to-[#0a3d8a] text-white font-black text-sm rounded-xl shadow-lg shadow-blue-900/20 active:scale-95 transition cursor-pointer"
          >
            <PlusCircle className="w-5 h-5 text-amber-400" />
            <span>Ajouter mon premier CODE</span>
          </button>
        </div>
      ) : filteredSummaries.length === 0 ? (
        /* Aucun résultat avec le filtre actuel */
        <div className="bg-white rounded-2xl p-8 shadow-md border border-slate-200 text-center">
          <Search className="w-10 h-10 text-slate-300 mx-auto mb-3" />
          <p className="text-sm font-bold text-slate-800">
            Aucun article ne correspond au filtre sélectionné
          </p>
          <button
            onClick={() => {
              setSearchCode('');
              setFilterStock('all');
              setSelectedDayFilter(null);
            }}
            className="mt-3 text-xs font-bold text-[#0a3d8a] underline cursor-pointer"
          >
            Réinitialiser tous les filtres
          </button>
        </div>
      ) : viewMode === 'excel' ? (
        
        /* ═════════════════════════════════════════════════════════════════════════
           AFFICHAGE SOUS FORME DE LISTE EXCEL (DENSE, COMPACTE, TYPE FEUILLE DE CALCUL)
           Favorise l'affichage de 50+ articles sur une même vue sans scroll excessif
           ═════════════════════════════════════════════════════════════════════════ */
        <div className="bg-white rounded-2xl shadow-xl border border-slate-200 overflow-hidden">
          
          {/* Header de la feuille Excel */}
          <div className="bg-slate-100/90 px-4 py-2.5 border-b border-slate-200 flex items-center justify-between text-xs">
            <div className="flex items-center gap-2 text-slate-700 font-bold">
              <TableIcon className="w-4 h-4 text-emerald-700" />
              <span>FEUILLE EXCEL DU STOCK : LUBUMBASHI</span>
              <span className="text-slate-400">•</span>
              <span className="text-slate-500 font-normal">
                {filteredSummaries.length} article(s) affiché(s)
              </span>
            </div>
            <div className="text-[11px] text-slate-500 font-medium">
              Taux appliqué : <strong>1 $ = {taux.toLocaleString('fr-FR')} FC</strong>
            </div>
          </div>

          {/* Grille Excel avec scroll horizontal fluide */}
          <div className="overflow-x-auto relative max-h-[600px]">
            <table className="w-full text-left text-xs border-collapse">
              
              {/* En-têtes fixes type Excel */}
              <thead className="sticky top-0 z-20 bg-[#0a3d8a] text-white font-extrabold text-[11px] shadow-sm uppercase tracking-wider select-none">
                <tr>
                  <th className="py-3 px-2 text-center w-10 border-r border-blue-900/40">#</th>
                  <th className="py-3 px-3 min-w-[110px] border-r border-blue-900/40">Code Article</th>
                  <th className="py-3 px-3 min-w-[140px] border-r border-blue-900/40">Arrivages en Semaine</th>
                  <th className="py-3 px-2.5 text-center min-w-[80px] border-r border-blue-900/40">Total Entré</th>
                  <th className="py-3 px-2.5 text-center min-w-[80px] border-r border-blue-900/40 bg-emerald-900/80">Vendus</th>
                  <th className="py-3 px-2.5 text-center min-w-[90px] border-r border-blue-900/40 bg-blue-950">Reste Stock</th>
                  <th className="py-3 px-3 text-right min-w-[100px] border-r border-blue-900/40">Prix Unit. (FC)</th>
                  <th className="py-3 px-3 text-right min-w-[130px] border-r border-blue-900/40 bg-emerald-900/70">Recettes Ventes</th>
                  <th className="py-3 px-3 text-right min-w-[130px] border-r border-blue-900/40">Valeur Reste</th>
                  <th className="py-3 px-3 text-center min-w-[180px]">Actions Rapides</th>
                </tr>
              </thead>

              {/* Lignes du tableau zébrées style feuille de calcul */}
              <tbody className="divide-y divide-slate-200">
                {filteredSummaries.map((summary, idx) => {
                  const isZero = summary.remainingStock === 0;
                  const isLow = summary.remainingStock > 0 && summary.remainingStock <= 2;
                  const rowBg = idx % 2 === 0 ? 'bg-white' : 'bg-slate-50/60';

                  return (
                    <tr
                      key={summary.code}
                      className={`${rowBg} hover:bg-amber-50/50 transition-colors font-medium text-slate-800`}
                    >
                      {/* Numéro de ligne */}
                      <td className="py-2.5 px-2 text-center text-slate-400 font-mono text-[11px] border-r border-slate-200">
                        {idx + 1}
                      </td>

                      {/* Code Article avec badge */}
                      <td className="py-2.5 px-3 border-r border-slate-200 font-black">
                        <span className="inline-block bg-[#0a3d8a] text-white px-2.5 py-1 rounded-lg text-xs tracking-wider shadow-xs">
                          {summary.code}
                        </span>
                      </td>

                      {/* Arrivages en semaine */}
                      <td className="py-2.5 px-3 border-r border-slate-200 text-slate-600 truncate max-w-[160px]" title={summary.arrivagesFormatted}>
                        <span className="font-mono text-[11px]">{summary.arrivagesFormatted}</span>
                      </td>

                      {/* Total entré */}
                      <td className="py-2.5 px-2.5 text-center font-bold text-slate-800 border-r border-slate-200">
                        {summary.totalIn}
                      </td>

                      {/* Total vendus */}
                      <td className="py-2.5 px-2.5 text-center font-black text-emerald-800 bg-emerald-50/30 border-r border-slate-200">
                        {summary.totalSold}
                      </td>

                      {/* Reste en stock avec badge d'alerte */}
                      <td className={`py-2.5 px-2.5 text-center border-r border-slate-200 font-black text-xs ${
                        isZero
                          ? 'bg-rose-50 text-rose-700'
                          : isLow
                          ? 'bg-amber-50 text-amber-800'
                          : 'bg-blue-50/40 text-[#0a3d8a]'
                      }`}>
                        <div className="flex items-center justify-center gap-1">
                          <span className={`w-2 h-2 rounded-full ${
                            isZero ? 'bg-rose-600' : isLow ? 'bg-amber-500' : 'bg-emerald-600'
                          }`}></span>
                          <span>{summary.remainingStock} pcs</span>
                        </div>
                      </td>

                      {/* Prix de vente unitaire */}
                      <td className="py-2.5 px-3 text-right font-bold text-slate-800 border-r border-slate-200">
                        {formatFC(summary.prixFC)}
                      </td>

                      {/* Argent Vendu (Recette) */}
                      <td className="py-2.5 px-3 text-right font-black text-emerald-800 bg-emerald-50/30 border-r border-slate-200">
                        <div>{formatFC(summary.totalSalesFC)}</div>
                        <div className="text-[10px] text-emerald-600 font-bold">
                          ∼ {formatUSD(summary.totalSalesUSD)}
                        </div>
                      </td>

                      {/* Valeur du stock restant */}
                      <td className="py-2.5 px-3 text-right font-black text-slate-900 border-r border-slate-200">
                        <div>{formatFC(summary.remainingValueFC)}</div>
                        <div className="text-[10px] text-amber-600 font-bold">
                          ∼ {formatUSD(summary.remainingValueUSD)}
                        </div>
                      </td>

                      {/* Actions Rapides en 1 clic */}
                      <td className="py-2 px-3 text-center">
                        <div className="flex items-center justify-center gap-1.5">
                          
                          {/* Bouton Rapide -1 Vente Direct */}
                          <button
                            type="button"
                            onClick={() => handleDirectSaleOne(summary.code)}
                            disabled={summary.remainingStock <= 0}
                            title="Enregistrer directement -1 vente pour aujourd'hui"
                            className="bg-emerald-600 hover:bg-emerald-700 disabled:opacity-30 disabled:hover:bg-emerald-600 text-white font-black text-[11px] px-2 py-1 rounded-lg flex items-center gap-1 transition shadow-xs cursor-pointer active:scale-95"
                          >
                            <ShoppingCart className="w-3 h-3" />
                            <span>-1 Vente</span>
                          </button>

                          {/* Bouton + Vente personnalisé */}
                          <button
                            type="button"
                            onClick={() => onQuickAddSale(summary.code)}
                            disabled={summary.remainingStock <= 0}
                            title="Saisir une vente de quantité personnalisée"
                            className="bg-blue-50 hover:bg-blue-100 text-[#0a3d8a] font-bold text-[11px] px-2 py-1 rounded-lg border border-blue-200 transition cursor-pointer"
                          >
                            + Vente
                          </button>

                          {/* Bouton + Arrivage */}
                          <button
                            type="button"
                            onClick={() => onQuickAddEntry(summary.code)}
                            title="Ajouter un nouvel arrivage pour ce code"
                            className="bg-slate-100 hover:bg-slate-200 text-slate-700 p-1 rounded-lg border border-slate-200 transition cursor-pointer"
                          >
                            <Plus className="w-3.5 h-3.5" />
                          </button>

                          {/* Bouton Historique */}
                          <button
                            type="button"
                            onClick={() => onViewHistory(summary.code)}
                            title="Voir l'historique complet de ce code"
                            className="text-slate-400 hover:text-slate-700 p-1 rounded-lg transition cursor-pointer"
                          >
                            <History className="w-3.5 h-3.5" />
                          </button>

                          {/* Bouton Supprimer */}
                          <button
                            type="button"
                            onClick={() => onDeleteCode(summary.code)}
                            title="Supprimer ce code"
                            className="text-slate-300 hover:text-rose-600 p-1 rounded-lg transition cursor-pointer"
                          >
                            <Trash2 className="w-3.5 h-3.5" />
                          </button>

                        </div>
                      </td>
                    </tr>
                  );
                })}
              </tbody>

              {/* ════════════════════════════════════════════════════════════════════
                  LIGNE DE TOTAUX : FIN SAMEDI (RÉCAPITULATIF OFFICIEL DE SEMAINE)
                  ════════════════════════════════════════════════════════════════════ */}
              <tfoot className="sticky bottom-0 z-20 bg-gradient-to-r from-[#0a3d8a] via-blue-900 to-[#082f6c] text-white font-black text-xs shadow-lg">
                <tr>
                  <td colSpan={3} className="py-3 px-4 border-r border-blue-800">
                    <div className="flex items-center gap-2">
                      <span className="bg-amber-400 text-slate-950 px-2 py-0.5 rounded text-[10px] font-black uppercase">
                        FIN SAMEDI
                      </span>
                      <span className="tracking-wide">
                        TOTAL GÉNÉRAL SEMAINE ({filteredSummaries.length} CODES)
                      </span>
                    </div>
                  </td>

                  {/* Total Entré */}
                  <td className="py-3 px-2 text-center text-blue-200 border-r border-blue-800 font-bold">
                    {filteredSummaries.reduce((sum, s) => sum + s.totalIn, 0)}
                  </td>

                  {/* Total Vendus Semaine */}
                  <td className="py-3 px-2 text-center text-emerald-300 bg-emerald-950/60 border-r border-blue-800 font-black text-sm">
                    {totalPiecesVendues} pcs
                  </td>

                  {/* Total Reste en Boutique */}
                  <td className="py-3 px-2 text-center text-amber-300 bg-blue-950 border-r border-blue-800 font-black text-sm">
                    {totalStockPieces} pcs
                  </td>

                  {/* Prix moyen placeholder */}
                  <td className="py-3 px-2 text-right border-r border-blue-800 text-blue-300 font-medium">
                    -
                  </td>

                  {/* Total Caisse Recettes */}
                  <td className="py-3 px-3 text-right bg-emerald-950/70 border-r border-blue-800 font-black">
                    <div className="text-emerald-300 text-xs sm:text-sm">
                      {formatFC(totalArgentVenduFC)}
                    </div>
                    <div className="text-[10px] text-emerald-200 font-bold">
                      ∼ {formatUSD(totalArgentVenduUSD)}
                    </div>
                  </td>

                  {/* Total Valeur Stock Restant */}
                  <td className="py-3 px-3 text-right border-r border-blue-800 font-black">
                    <div className="text-amber-300 text-xs sm:text-sm">
                      {formatFC(totalValeurStockFC)}
                    </div>
                    <div className="text-[10px] text-blue-200 font-bold">
                      ∼ {formatUSD(totalValeurStockUSD)}
                    </div>
                  </td>

                  {/* Export action */}
                  <td className="py-3 px-3 text-center">
                    <button
                      onClick={handleExportExcelCSV}
                      className="bg-amber-500 hover:bg-amber-600 text-slate-950 font-black text-[11px] px-3 py-1.5 rounded-lg inline-flex items-center gap-1 shadow-sm transition cursor-pointer"
                    >
                      <Download className="w-3 h-3" />
                      <span>Fichier Excel</span>
                    </button>
                  </td>
                </tr>
              </tfoot>

            </table>
          </div>

        </div>
      ) : (

        /* ═════════════════════════════════════════════════════════════════════════
           AFFICHAGE SOUS FORME DE CARTES (VUE ALTERNATIVE)
           ═════════════════════════════════════════════════════════════════════════ */
        <div className="grid grid-cols-1 md:grid-cols-2 xl:grid-cols-3 gap-4">
          {filteredSummaries.map((summary) => {
            const isAlert = summary.remainingStock <= 2 && summary.remainingStock > 0;
            const isZero = summary.remainingStock === 0;

            return (
              <div
                key={summary.code}
                className="bg-white rounded-2xl p-5 shadow-md border border-slate-200/90 hover:border-blue-300 hover:shadow-lg transition flex flex-col justify-between"
              >
                <div>
                  <div className="flex items-center justify-between gap-2 mb-3">
                    <span className="bg-[#0a3d8a] text-white font-black text-sm px-3 py-1 rounded-xl tracking-wider shadow-sm">
                      CODE {summary.code}
                    </span>

                    <span
                      className={`text-xs font-black px-2.5 py-1 rounded-lg flex items-center gap-1 ${
                        isZero
                          ? 'bg-rose-100 text-rose-800 border border-rose-300'
                          : isAlert
                          ? 'bg-amber-100 text-amber-800 border border-amber-300 animate-pulse'
                          : 'bg-emerald-100 text-emerald-800 border border-emerald-300'
                      }`}
                    >
                      {isZero ? 'Rupture (0)' : isAlert ? `Alerte (${summary.remainingStock})` : `En stock (${summary.remainingStock})`}
                    </span>
                  </div>

                  <div className="bg-slate-50/80 rounded-xl p-3 border border-slate-100 space-y-2 text-xs">
                    <div className="flex items-center justify-between">
                      <span className="text-slate-500 font-medium">Prix unitaire :</span>
                      <span className="font-bold text-slate-800">
                        {formatFC(summary.prixFC)} <span className="text-slate-400 font-normal">(∼{formatUSD(summary.prixFC / taux)})</span>
                      </span>
                    </div>

                    <div className="flex items-center justify-between">
                      <span className="text-slate-500 font-medium">Total entré :</span>
                      <span className="font-semibold text-slate-700">
                        {summary.totalIn} pièce(s)
                      </span>
                    </div>

                    <div className="flex items-center justify-between">
                      <span className="text-slate-500 font-medium">Quantité vendue :</span>
                      <span className="font-bold text-emerald-700">
                        {summary.totalSold} vendue(s)
                      </span>
                    </div>

                    <div className="flex items-center justify-between pt-1 border-t border-slate-200">
                      <span className="text-slate-700 font-bold">Reste en stock :</span>
                      <span className={`font-black text-sm ${isZero ? 'text-rose-600' : isAlert ? 'text-amber-600' : 'text-[#0a3d8a]'}`}>
                        {summary.remainingStock} pièce(s)
                      </span>
                    </div>
                  </div>

                  <div className="mt-3 flex items-center justify-between text-xs px-1">
                    <span className="text-slate-500">Recettes ventes :</span>
                    <span className="font-black text-emerald-700">
                      {formatFC(summary.totalSalesFC)}
                    </span>
                  </div>

                  <div className="mt-1 flex items-center justify-between text-xs px-1">
                    <span className="text-slate-500">Valeur restante :</span>
                    <span className="font-black text-slate-900">
                      {formatFC(summary.remainingValueFC)}
                    </span>
                  </div>
                </div>

                <div className="mt-4 pt-3 border-t border-slate-100 flex items-center justify-between gap-1.5">
                  <button
                    onClick={() => handleDirectSaleOne(summary.code)}
                    disabled={summary.remainingStock <= 0}
                    className="bg-emerald-600 hover:bg-emerald-700 disabled:opacity-30 text-white font-bold text-xs px-2.5 py-1.5 rounded-xl flex items-center gap-1 shadow-sm transition cursor-pointer"
                  >
                    <ShoppingCart className="w-3.5 h-3.5" />
                    <span>-1 Vente</span>
                  </button>

                  <button
                    onClick={() => onQuickAddSale(summary.code)}
                    disabled={summary.remainingStock <= 0}
                    className="bg-blue-50 hover:bg-blue-100 text-[#0a3d8a] font-bold text-xs px-2.5 py-1.5 rounded-xl border border-blue-200 transition cursor-pointer"
                  >
                    + Vente
                  </button>

                  <button
                    onClick={() => onQuickAddEntry(summary.code)}
                    className="bg-slate-100 hover:bg-slate-200 text-slate-700 p-1.5 rounded-xl transition cursor-pointer"
                    title="Nouvel Arrivage"
                  >
                    <Plus className="w-4 h-4" />
                  </button>

                  <button
                    onClick={() => onViewHistory(summary.code)}
                    className="text-slate-400 hover:text-slate-700 p-1.5 rounded-xl transition cursor-pointer"
                    title="Historique"
                  >
                    <History className="w-4 h-4" />
                  </button>

                  <button
                    onClick={() => onDeleteCode(summary.code)}
                    className="text-slate-300 hover:text-rose-600 p-1.5 rounded-xl transition cursor-pointer"
                    title="Supprimer"
                  >
                    <Trash2 className="w-4 h-4" />
                  </button>
                </div>
              </div>
            );
          })}
        </div>

      )}

    </div>
  );
};
