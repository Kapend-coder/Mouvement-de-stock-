/**
 * MOUVEMENT DE STOCK BOUTIQUE PRO - Edition Lubumbashi
 * 100% Offline • Architecture Pro • LocalStorage
 * Conçu par KAPEND A KALEND Arsène
 */

import React, { useState, useEffect } from 'react';
import { StockItem, StockSale, StockEntry, ActiveTab } from './types';
import { StorageService } from './utils/storage';
import { getTodayDate } from './utils/formatters';
import { Header } from './components/Header';
import { BottomNav } from './components/BottomNav';
import { DashboardTab } from './components/DashboardTab';
import { EntriesSalesTab } from './components/EntriesSalesTab';
import { ClotureTab } from './components/ClotureTab';
import { GuideTab } from './components/GuideTab';
import { AboutTab } from './components/AboutTab';
import {
  EditEntryModal,
  EditSaleModal,
  CodeHistoryModal,
  ConfirmDeleteModal
} from './components/Modals';
import { PhoneInstallModal } from './components/PhoneInstallModal';

export default function App() {
  // Core Application State (100% Offline, starts strictly virgin / empty if LocalStorage is empty)
  const [items, setItems] = useState<StockItem[]>(() => StorageService.getItems());
  const [sales, setSales] = useState<StockSale[]>(() => StorageService.getSales());
  const [taux, setTaux] = useState<number>(() => StorageService.getTaux());

  // Active navigation tab
  const [activeTab, setActiveTab] = useState<ActiveTab>('dashboard');

  // Pre-fill parameters when user clicks "+ Arrivage" or "+ Vente" from Dashboard
  const [targetCode, setTargetCode] = useState<string>('');
  const [targetMode, setTargetMode] = useState<'entry' | 'sale'>('entry');

  // PWA install prompt & Phone install modal
  const [deferredPrompt, setDeferredPrompt] = useState<any>(null);
  const [isPhoneInstallOpen, setIsPhoneInstallOpen] = useState(false);

  useEffect(() => {
    const handleBeforeInstall = (e: any) => {
      e.preventDefault();
      setDeferredPrompt(e);
    };
    window.addEventListener('beforeinstallprompt', handleBeforeInstall);
    return () => window.removeEventListener('beforeinstallprompt', handleBeforeInstall);
  }, []);

  // Modal states
  const [editingEntry, setEditingEntry] = useState<StockEntry | null>(null);
  const [editingSale, setEditingSale] = useState<StockSale | null>(null);
  const [historyItem, setHistoryItem] = useState<StockItem | null>(null);
  const [deletingTarget, setDeletingTarget] = useState<{
    type: 'entry' | 'sale' | 'code';
    id: string;
    code?: string;
    title: string;
    message: string;
  } | null>(null);

  // Sync to local storage
  useEffect(() => {
    StorageService.saveItems(items);
  }, [items]);

  useEffect(() => {
    StorageService.saveSales(sales);
  }, [sales]);

  useEffect(() => {
    StorageService.saveTaux(taux);
  }, [taux]);

  // Compute stock alerts for bottom nav badge
  const stockAlertsCount = React.useMemo(() => {
    let count = 0;
    items.forEach((item) => {
      const totalIn = item.entries.reduce((s, e) => s + e.qte, 0);
      const totalSold = sales
        .filter((s) => s.code.toUpperCase() === item.code.toUpperCase())
        .reduce((s, sItem) => s + sItem.qte, 0);
      const remaining = Math.max(0, totalIn - totalSold);
      if (remaining <= 2) {
        count++;
      }
    });
    return count;
  }, [items, sales]);

  // Handler: Add or update entry (Stock arriving)
  const handleAddOrUpdateEntry = (
    code: string,
    qte: number,
    prixFC: number,
    date: string,
    note?: string
  ) => {
    const cleanCode = code.trim().toUpperCase();
    const newEntryId = 'entry_' + Date.now() + '_' + Math.random().toString(36).substring(2, 6);
    const newEntry: StockEntry = {
      id: newEntryId,
      code: cleanCode,
      date,
      qte,
      prixFC,
      note,
      createdAt: Date.now()
    };

    setItems((prevItems) => {
      const existingIndex = prevItems.findIndex(
        (it) => it.code.toUpperCase() === cleanCode
      );

      if (existingIndex >= 0) {
        // Code exists: append to entries history & update latest price
        const updated = [...prevItems];
        const currentItem = updated[existingIndex];
        updated[existingIndex] = {
          ...currentItem,
          prixFC, // update latest unit price
          entries: [...currentItem.entries, newEntry],
          updatedAt: Date.now()
        };
        return updated;
      } else {
        // New Code: create new item
        const newItem: StockItem = {
          code: cleanCode,
          prixFC,
          entries: [newEntry],
          createdAt: Date.now(),
          updatedAt: Date.now()
        };
        return [...prevItems, newItem];
      }
    });
  };

  // Handler: Add sale
  const handleAddSale = (
    code: string,
    qte: number,
    prixVenteFC: number,
    date: string,
    note?: string
  ): { success: boolean; error?: string } => {
    const cleanCode = code.trim().toUpperCase();
    const item = items.find((i) => i.code.toUpperCase() === cleanCode);

    if (!item) {
      return { success: false, error: `CODE ${cleanCode} introuvable.` };
    }

    const totalIn = item.entries.reduce((s, e) => s + e.qte, 0);
    const totalSold = sales
      .filter((s) => s.code.toUpperCase() === cleanCode)
      .reduce((s, sItem) => s + sItem.qte, 0);
    const currentRemaining = Math.max(0, totalIn - totalSold);

    if (qte > currentRemaining) {
      return {
        success: false,
        error: `Stock insuffisant pour CODE ${cleanCode} : Reste ${currentRemaining}, demandé ${qte}`
      };
    }

    const newSale: StockSale = {
      id: 'sale_' + Date.now() + '_' + Math.random().toString(36).substring(2, 6),
      code: cleanCode,
      date,
      qte,
      prixVenteFC,
      note,
      createdAt: Date.now()
    };

    setSales((prev) => [...prev, newSale]);
    return { success: true };
  };

  // Handler: Quick sale of 1 unit directly from Excel table
  const handleQuickSaleOne = (code: string) => {
    const cleanCode = code.trim().toUpperCase();
    const item = items.find((i) => i.code.toUpperCase() === cleanCode);
    if (!item) return;
    handleAddSale(cleanCode, 1, item.prixFC, getTodayDate());
  };

  // Handler: Save edited entry
  const handleSaveEditedEntry = (updatedEntry: StockEntry) => {
    setItems((prevItems) => {
      return prevItems.map((item) => {
        if (item.code.toUpperCase() === updatedEntry.code.toUpperCase()) {
          const newEntries = item.entries.map((e) =>
            e.id === updatedEntry.id ? updatedEntry : e
          );
          return {
            ...item,
            entries: newEntries,
            prixFC: updatedEntry.prixFC,
            updatedAt: Date.now()
          };
        }
        return item;
      });
    });
    setEditingEntry(null);
  };

  // Handler: Save edited sale
  const handleSaveEditedSale = (updatedSale: StockSale) => {
    setSales((prevSales) =>
      prevSales.map((s) => (s.id === updatedSale.id ? updatedSale : s))
    );
    setEditingSale(null);
  };

  // Handler: Confirm delete action
  const handleConfirmDelete = () => {
    if (!deletingTarget) return;

    if (deletingTarget.type === 'entry') {
      const { id, code } = deletingTarget;
      setItems((prevItems) => {
        return prevItems
          .map((item) => {
            if (item.code.toUpperCase() === (code || '').toUpperCase()) {
              const updatedEntries = item.entries.filter((e) => e.id !== id);
              return {
                ...item,
                entries: updatedEntries
              };
            }
            return item;
          })
          .filter((item) => item.entries.length > 0); // Remove item if no entries remain
      });
    } else if (deletingTarget.type === 'sale') {
      setSales((prevSales) => prevSales.filter((s) => s.id !== deletingTarget.id));
    } else if (deletingTarget.type === 'code') {
      const codeToDelete = deletingTarget.id.toUpperCase();
      setItems((prevItems) =>
        prevItems.filter((i) => i.code.toUpperCase() !== codeToDelete)
      );
      setSales((prevSales) =>
        prevSales.filter((s) => s.code.toUpperCase() !== codeToDelete)
      );
    }

    setDeletingTarget(null);
  };

  // Handler: Clear All Data
  const handleClearAll = () => {
    StorageService.clearAll();
    setItems([]);
    setSales([]);
  };

  // Handler: Backup Export
  const handleExportBackup = () => {
    const jsonStr = StorageService.exportJSON();
    const blob = new Blob([jsonStr], { type: 'application/json' });
    const url = URL.createObjectURL(blob);
    const a = document.createElement('a');
    a.href = url;
    a.download = `Stock_Boutique_Sauvegarde_${new Date().toISOString().split('T')[0]}.json`;
    a.click();
    URL.revokeObjectURL(url);
  };

  // Handler: Backup Import
  const handleImportBackup = (json: string): boolean => {
    const success = StorageService.importJSON(json);
    if (success) {
      setItems(StorageService.getItems());
      setSales(StorageService.getSales());
      setTaux(StorageService.getTaux());
      return true;
    }
    return false;
  };

  return (
    <div className="min-h-screen bg-slate-100 flex flex-col font-sans antialiased text-slate-800">
      {/* Fixed Header with Taux du Jour and Brand */}
      <Header
        taux={taux}
        onTauxChange={(newTaux) => setTaux(newTaux)}
        onOpenInstallModal={() => setIsPhoneInstallOpen(true)}
      />

      {/* Main App Container */}
      <main className="flex-1 max-w-7xl w-full mx-auto px-4 sm:px-6 lg:px-8 py-5 sm:py-6">
        {/* Tab 1: Tableau de Bord */}
        {activeTab === 'dashboard' && (
          <DashboardTab
            items={items}
            sales={sales}
            taux={taux}
            onNavigateToEntries={() => {
              setTargetCode('');
              setTargetMode('entry');
              setActiveTab('entries_sales');
            }}
            onQuickAddEntry={(code) => {
              setTargetCode(code);
              setTargetMode('entry');
              setActiveTab('entries_sales');
            }}
            onQuickAddSale={(code) => {
              setTargetCode(code);
              setTargetMode('sale');
              setActiveTab('entries_sales');
            }}
            onQuickSaleOne={handleQuickSaleOne}
            onViewHistory={(code) => {
              const it = items.find((i) => i.code.toUpperCase() === code.toUpperCase());
              if (it) setHistoryItem(it);
            }}
            onDeleteCode={(code) => {
              setDeletingTarget({
                type: 'code',
                id: code,
                title: `Supprimer le CODE ${code} ?`,
                message: `Cette action supprimera définitivement le CODE ${code}, l'ensemble de ses arrivages et toutes les ventes associées.`
              });
            }}
          />
        )}

        {/* Tab 2: Entrées & Ventes */}
        {activeTab === 'entries_sales' && (
          <EntriesSalesTab
            items={items}
            sales={sales}
            taux={taux}
            initialCode={targetCode}
            initialMode={targetMode}
            onAddOrUpdateEntry={handleAddOrUpdateEntry}
            onAddSale={handleAddSale}
            onEditEntry={(entry) => setEditingEntry(entry)}
            onDeleteEntry={(entryId, code) => {
              setDeletingTarget({
                type: 'entry',
                id: entryId,
                code,
                title: `Supprimer cet arrivage ?`,
                message: `Voulez-vous supprimer cet enregistrement d'arrivage pour le CODE ${code} ? Le stock sera réajusté.`
              });
            }}
            onEditSale={(sale) => setEditingSale(sale)}
            onDeleteSale={(saleId) => {
              setDeletingTarget({
                type: 'sale',
                id: saleId,
                title: `Supprimer cette vente ?`,
                message: `Voulez-vous annuler et supprimer cette vente ? La quantité sera restituée au stock disponible.`
              });
            }}
            onDeleteCode={(code) => {
              setDeletingTarget({
                type: 'code',
                id: code,
                title: `Supprimer le CODE ${code} ?`,
                message: `Cette action supprimera l'intégralité du CODE ${code} et ses historiques.`
              });
            }}
          />
        )}

        {/* Tab 3: Clôture Semaine */}
        {activeTab === 'cloture' && (
          <ClotureTab
            items={items}
            sales={sales}
            taux={taux}
            onClearAll={handleClearAll}
            onExportBackup={handleExportBackup}
            onImportBackup={handleImportBackup}
          />
        )}

        {/* Tab 4: Comment ça marche */}
        {activeTab === 'guide' && <GuideTab />}

        {/* Tab 5: À Propos */}
        {activeTab === 'about' && <AboutTab />}
      </main>

      {/* Bottom Navigation with 5 tabs */}
      <BottomNav
        activeTab={activeTab}
        onTabChange={(tab) => {
          setActiveTab(tab);
          window.scrollTo({ top: 0, behavior: 'smooth' });
        }}
        stockAlertsCount={stockAlertsCount}
      />

      {/* ================= MODALS ================= */}

      {/* Edit Entry Modal */}
      {editingEntry && (
        <EditEntryModal
          entry={editingEntry}
          taux={taux}
          onSave={handleSaveEditedEntry}
          onClose={() => setEditingEntry(null)}
        />
      )}

      {/* Edit Sale Modal */}
      {editingSale && (
        <EditSaleModal
          sale={editingSale}
          taux={taux}
          maxAvailable={(() => {
            const it = items.find(
              (i) => i.code.toUpperCase() === editingSale.code.toUpperCase()
            );
            if (!it) return 0;
            const totIn = it.entries.reduce((s, e) => s + e.qte, 0);
            const totOut = sales
              .filter(
                (s) =>
                  s.code.toUpperCase() === editingSale.code.toUpperCase() &&
                  s.id !== editingSale.id
              )
              .reduce((s, sItem) => s + sItem.qte, 0);
            return Math.max(0, totIn - totOut);
          })()}
          onSave={handleSaveEditedSale}
          onClose={() => setEditingSale(null)}
        />
      )}

      {/* Code History Modal */}
      {historyItem && (
        <CodeHistoryModal
          item={historyItem}
          sales={sales}
          taux={taux}
          onClose={() => setHistoryItem(null)}
        />
      )}

      {/* Confirmation Dialog Modal */}
      {deletingTarget && (
        <ConfirmDeleteModal
          title={deletingTarget.title}
          message={deletingTarget.message}
          onConfirm={handleConfirmDelete}
          onCancel={() => setDeletingTarget(null)}
        />
      )}

      {/* Phone Install Modal */}
      {isPhoneInstallOpen && (
        <PhoneInstallModal
          deferredPrompt={deferredPrompt}
          onClose={() => setIsPhoneInstallOpen(false)}
        />
      )}
    </div>
  );
}
