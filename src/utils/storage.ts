import { StockItem, StockSale } from '../types';

const STORAGE_KEYS = {
  ITEMS: 'mouvement_stock_items_v1',
  SALES: 'mouvement_stock_sales_v1',
  TAUX: 'mouvement_stock_taux_v1'
};

const DEFAULT_TAUX = 2850;

export const StorageService = {
  getItems(): StockItem[] {
    try {
      const data = localStorage.getItem(STORAGE_KEYS.ITEMS);
      if (!data) return [];
      const parsed = JSON.parse(data);
      return Array.isArray(parsed) ? parsed : [];
    } catch (e) {
      console.error('Erreur lecture items:', e);
      return [];
    }
  },

  saveItems(items: StockItem[]): void {
    try {
      localStorage.setItem(STORAGE_KEYS.ITEMS, JSON.stringify(items));
    } catch (e) {
      console.error('Erreur sauvegarde items:', e);
    }
  },

  getSales(): StockSale[] {
    try {
      const data = localStorage.getItem(STORAGE_KEYS.SALES);
      if (!data) return [];
      const parsed = JSON.parse(data);
      return Array.isArray(parsed) ? parsed : [];
    } catch (e) {
      console.error('Erreur lecture ventes:', e);
      return [];
    }
  },

  saveSales(sales: StockSale[]): void {
    try {
      localStorage.setItem(STORAGE_KEYS.SALES, JSON.stringify(sales));
    } catch (e) {
      console.error('Erreur sauvegarde ventes:', e);
    }
  },

  getTaux(): number {
    try {
      const data = localStorage.getItem(STORAGE_KEYS.TAUX);
      if (!data) return DEFAULT_TAUX;
      const num = parseFloat(data);
      return !isNaN(num) && num > 0 ? num : DEFAULT_TAUX;
    } catch (e) {
      return DEFAULT_TAUX;
    }
  },

  saveTaux(taux: number): void {
    try {
      if (taux > 0) {
        localStorage.setItem(STORAGE_KEYS.TAUX, taux.toString());
      }
    } catch (e) {
      console.error('Erreur sauvegarde taux:', e);
    }
  },

  clearAll(): void {
    try {
      localStorage.removeItem(STORAGE_KEYS.ITEMS);
      localStorage.removeItem(STORAGE_KEYS.SALES);
      // We keep the taux or reset it
    } catch (e) {
      console.error('Erreur suppression:', e);
    }
  },

  exportJSON(): string {
    const backup = {
      version: '1.0',
      exportedAt: new Date().toISOString(),
      taux: this.getTaux(),
      items: this.getItems(),
      sales: this.getSales()
    };
    return JSON.stringify(backup, null, 2);
  },

  importJSON(jsonString: string): boolean {
    try {
      const parsed = JSON.parse(jsonString);
      if (parsed && Array.isArray(parsed.items) && Array.isArray(parsed.sales)) {
        this.saveItems(parsed.items);
        this.saveSales(parsed.sales);
        if (parsed.taux && typeof parsed.taux === 'number') {
          this.saveTaux(parsed.taux);
        }
        return true;
      }
      return false;
    } catch (e) {
      console.error('Erreur import JSON:', e);
      return false;
    }
  }
};
