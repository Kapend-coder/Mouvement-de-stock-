export interface StockEntry {
  id: string;
  code: string;
  date: string; // Format YYYY-MM-DD
  qte: number;
  prixFC: number;
  note?: string;
  createdAt: number;
}

export interface StockSale {
  id: string;
  code: string;
  date: string; // Format YYYY-MM-DD
  qte: number;
  prixVenteFC: number;
  note?: string;
  createdAt: number;
}

export interface StockItem {
  code: string;
  prixFC: number;
  entries: StockEntry[];
  createdAt: number;
  updatedAt: number;
}

export interface CodeStockSummary {
  code: string;
  prixFC: number;
  initialStock: number;
  entries: StockEntry[];
  totalIn: number;
  totalSold: number;
  remainingStock: number;
  totalSalesFC: number;
  totalSalesUSD: number;
  remainingValueFC: number;
  remainingValueUSD: number;
  arrivagesFormatted: string; // e.g. "06/10 (12), 08/10 (6)"
}

export interface ClotureReport {
  id: string;
  date: string;
  tauxUSD: number;
  items: CodeStockSummary[];
  totalCodes: number;
  totalPiecesVendues: number;
  totalPiecesRestantes: number;
  grandTotalVenduFC: number;
  grandTotalVenduUSD: number;
  grandTotalResteFC: number;
  grandTotalResteUSD: number;
  createdAt: number;
}

export type ActiveTab = 'dashboard' | 'entries_sales' | 'cloture' | 'guide' | 'about';
