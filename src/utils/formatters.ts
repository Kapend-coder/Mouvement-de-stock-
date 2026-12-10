import { StockItem, StockSale, CodeStockSummary } from '../types';

/**
 * Format a Franc Congolais amount with space thousands separator
 * e.g. 25000 -> "25 000 FC"
 */
export function formatFC(amount: number): string {
  if (isNaN(amount) || amount === null || amount === undefined) {
    return '0 FC';
  }
  const rounded = Math.round(amount);
  const formatted = rounded.toLocaleString('fr-FR', {
    useGrouping: true,
    maximumFractionDigits: 0
  }).replace(/\s/g, ' ');
  return `${formatted} FC`;
}

/**
 * Format a US Dollar amount with comma decimal and symbol
 * e.g. 11.013 -> "11,01 $"
 */
export function formatUSD(amount: number): string {
  if (isNaN(amount) || amount === null || amount === undefined) {
    return '0,00 $';
  }
  const formatted = amount.toLocaleString('fr-FR', {
    minimumFractionDigits: 2,
    maximumFractionDigits: 2
  });
  return `${formatted} $`;
}

/**
 * Dual display requested in brief:
 * e.g. "25 000 FC (∼11,01 $)"
 */
export function formatDualCurrency(amountFC: number, taux: number): string {
  const safeTaux = taux > 0 ? taux : 2270;
  const usd = amountFC / safeTaux;
  return `${formatFC(amountFC)} (∼${formatUSD(usd)})`;
}

/**
 * Format date YYYY-MM-DD to DD/MM
 * e.g. "2026-10-06" -> "06/10"
 */
export function formatDateShort(dateStr: string): string {
  if (!dateStr) return '';
  const parts = dateStr.split('-');
  if (parts.length === 3) {
    return `${parts[2]}/${parts[1]}`;
  }
  return dateStr;
}

/**
 * Format date YYYY-MM-DD to DD/MM/YYYY
 */
export function formatDateFull(dateStr: string): string {
  if (!dateStr) return '';
  const parts = dateStr.split('-');
  if (parts.length === 3) {
    return `${parts[2]}/${parts[1]}/${parts[0]}`;
  }
  return dateStr;
}

/**
 * Get current system date in YYYY-MM-DD
 */
export function getTodayDate(): string {
  const now = new Date();
  const year = now.getFullYear();
  const month = String(now.getMonth() + 1).padStart(2, '0');
  const day = String(now.getDate()).padStart(2, '0');
  return `${year}-${month}-${day}`;
}

export function parseLocalDate(dateStr: string): Date {
  if (!dateStr) return new Date();
  const parts = dateStr.split('-').map(Number);
  if (parts.length === 3 && parts[0] && parts[1] && parts[2]) {
    // 12:00 avoids daylight saving shifts
    return new Date(parts[0], parts[1] - 1, parts[2], 12, 0, 0);
  }
  return new Date();
}

const JOURS_SEMAINE = ['Dimanche', 'Lundi', 'Mardi', 'Mercredi', 'Jeudi', 'Vendredi', 'Samedi'];

/**
 * Get French day name from YYYY-MM-DD date string
 * e.g. "2026-10-09" -> "Vendredi"
 * e.g. "2026-10-10" -> "Samedi"
 */
export function getDayNameFrench(dateStr: string): string {
  if (!dateStr) return '';
  const d = parseLocalDate(dateStr);
  return JOURS_SEMAINE[d.getDay()] || '';
}

/**
 * Format date with French day name
 * e.g. "2026-10-09" -> "Vendredi 09/10/2026"
 * e.g. "2026-10-10" -> "Samedi 10/10/2026 (Clôture de Semaine)"
 */
export function formatDateWithDay(dateStr: string): string {
  if (!dateStr) return '';
  const dayName = getDayNameFrench(dateStr);
  const fullDate = formatDateFull(dateStr);
  if (!dayName) return fullDate;
  if (dayName.toLowerCase() === 'samedi') {
    return `Samedi ${fullDate} (Clôture de Semaine)`;
  }
  return `${dayName} ${fullDate}`;
}

export interface WeekDayInfo {
  dayName: string; // 'Lundi', 'Mardi', ..., 'Samedi'
  date: string; // 'YYYY-MM-DD'
  dateFormatted: string; // 'DD/MM'
  fullDateFormatted: string; // 'DD/MM/YYYY'
  dateWithDay: string; // 'Lundi 05/10/2026'
  isSaturday: boolean;
  isToday: boolean;
}

/**
 * Get the 6 days of the week: Lundi au Samedi
 * Based on a reference date (defaults to today)
 */
export function getWeekDays(referenceDateStr?: string): WeekDayInfo[] {
  const refDate = referenceDateStr ? parseLocalDate(referenceDateStr) : new Date();
  const currentDay = refDate.getDay(); // 0 = Dimanche, 1 = Lundi, ..., 6 = Samedi
  
  // Calculate Monday of the current week (if Sunday, take previous Monday)
  const distanceToMonday = currentDay === 0 ? -6 : 1 - currentDay;
  const monday = new Date(refDate);
  monday.setDate(refDate.getDate() + distanceToMonday);

  const todayStr = getTodayDate();
  const days: WeekDayInfo[] = [];

  // Generate 6 days: Lundi (i=0) to Samedi (i=5)
  for (let i = 0; i < 6; i++) {
    const d = new Date(monday);
    d.setDate(monday.getDate() + i);

    const year = d.getFullYear();
    const month = String(d.getMonth() + 1).padStart(2, '0');
    const day = String(d.getDate()).padStart(2, '0');
    const dateStr = `${year}-${month}-${day}`;
    const dayName = JOURS_SEMAINE[d.getDay()];
    const fullDate = `${day}/${month}/${year}`;

    days.push({
      dayName,
      date: dateStr,
      dateFormatted: `${day}/${month}`,
      fullDateFormatted: fullDate,
      dateWithDay: `${dayName} ${fullDate}`,
      isSaturday: i === 5, // Samedi
      isToday: dateStr === todayStr
    });
  }

  return days;
}

/**
 * Download a CSV file configured for Microsoft Excel (with UTF-8 BOM)
 */
export function downloadExcelCSV(filename: string, headers: string[], rows: (string | number)[][]): void {
  const escapeCell = (val: string | number) => {
    const s = String(val ?? '').replace(/"/g, '""');
    return `"${s}"`;
  };

  const csvContent = [
    headers.map(escapeCell).join(';'),
    ...rows.map(row => row.map(escapeCell).join(';'))
  ].join('\r\n');

  // Prepend UTF-8 BOM so Excel opens with proper accents
  const blob = new Blob(['\uFEFF' + csvContent], { type: 'text/csv;charset=utf-8;' });
  const url = URL.createObjectURL(blob);
  const link = document.createElement('a');
  link.href = url;
  link.download = filename.endsWith('.csv') ? filename : `${filename}.csv`;
  document.body.appendChild(link);
  link.click();
  document.body.removeChild(link);
  URL.revokeObjectURL(url);
}

/**
 * Format date with French day name and full date
 * e.g. "2026-10-09" -> "Vendredi 09/10/2026"
 * e.g. "2026-10-10" -> "Samedi 10/10/2026 (Clôture)"
 */
export function formatDateFullWithDay(dateStr: string): string {
  if (!dateStr) return '';
  const dayName = getDayNameFrench(dateStr);
  const fullDate = formatDateFull(dateStr);
  if (!dayName) return fullDate;
  if (dayName.toLowerCase() === 'samedi') {
    return `Samedi ${fullDate} (Clôture)`;
  }
  return `${dayName} ${fullDate}`;
}

/**
 * Format list of arrivages with complete day name and full date
 * e.g. "Vendredi 09/10/2026 (+12 pcs), Samedi 10/10/2026 (+6 pcs)"
 */
export function formatArrivagesList(entries: { date: string; qte: number }[]): string {
  if (!entries || entries.length === 0) return 'Aucun arrivage';
  return entries
    .map(e => `${formatDateFullWithDay(e.date)} (+${e.qte} pcs)`)
    .join(', ');
}

/**
 * Compute detailed stock summary for a specific CODE
 */
export function calculateCodeSummary(
  item: StockItem,
  allSales: StockSale[],
  taux: number
): CodeStockSummary {
  const safeTaux = taux > 0 ? taux : 2270;
  const itemSales = allSales.filter(s => s.code.toUpperCase().trim() === item.code.toUpperCase().trim());

  const totalIn = item.entries.reduce((sum, e) => sum + Number(e.qte || 0), 0);
  const totalSold = itemSales.reduce((sum, s) => sum + Number(s.qte || 0), 0);
  const remainingStock = Math.max(0, totalIn - totalSold);

  const totalSalesFC = itemSales.reduce((sum, s) => sum + (Number(s.qte || 0) * Number(s.prixVenteFC || 0)), 0);
  const totalSalesUSD = totalSalesFC / safeTaux;

  const remainingValueFC = remainingStock * Number(item.prixFC || 0);
  const remainingValueUSD = remainingValueFC / safeTaux;

  const arrivagesFormatted = formatArrivagesList(item.entries);

  return {
    code: item.code,
    prixFC: item.prixFC,
    initialStock: 0,
    entries: item.entries,
    totalIn,
    totalSold,
    remainingStock,
    totalSalesFC,
    totalSalesUSD,
    remainingValueFC,
    remainingValueUSD,
    arrivagesFormatted
  };
}
