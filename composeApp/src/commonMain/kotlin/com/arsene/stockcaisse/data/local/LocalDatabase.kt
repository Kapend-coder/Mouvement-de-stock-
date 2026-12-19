package com.arsene.stockcaisse.data.local

import com.arsene.stockcaisse.data.model.Article
import com.arsene.stockcaisse.data.model.BackupPayload
import com.arsene.stockcaisse.data.model.LicenseInfo
import com.arsene.stockcaisse.data.model.Sale
import com.arsene.stockcaisse.data.model.StockEntry

object DatabaseSchema {
    const val DB_NAME = "stock_caisse_v1.db"
    // Keep SCHEMA_VERSION = 1 for seamless upgrades; `entries` table is added safely via CREATE TABLE IF NOT EXISTS.
    const val SCHEMA_VERSION = 1

    const val CREATE_ARTICLES_TABLE = """
        CREATE TABLE IF NOT EXISTS articles (
            code TEXT PRIMARY KEY NOT NULL,
            description TEXT NOT NULL,
            initial_stock INTEGER NOT NULL,
            price_fc REAL NOT NULL,
            arrival_date TEXT NOT NULL,
            note TEXT NOT NULL DEFAULT '',
            created_at INTEGER NOT NULL DEFAULT 0
        );
    """

    const val CREATE_ENTRIES_TABLE = """
        CREATE TABLE IF NOT EXISTS entries (
            id INTEGER PRIMARY KEY AUTOINCREMENT,
            article_code TEXT NOT NULL,
            quantity INTEGER NOT NULL,
            unit_price_fc REAL NOT NULL,
            arrival_date TEXT NOT NULL,
            note TEXT NOT NULL DEFAULT '',
            created_at INTEGER NOT NULL DEFAULT 0,
            FOREIGN KEY(article_code) REFERENCES articles(code) ON DELETE CASCADE
        );
    """

    const val CREATE_ENTRIES_INDEX = """
        CREATE INDEX IF NOT EXISTS idx_entries_article_code ON entries(article_code);
    """

    const val CREATE_SALES_TABLE = """
        CREATE TABLE IF NOT EXISTS sales (
            id INTEGER PRIMARY KEY AUTOINCREMENT,
            article_code TEXT NOT NULL,
            quantity_sold INTEGER NOT NULL,
            sale_price_fc REAL NOT NULL,
            sale_date TEXT NOT NULL,
            note TEXT NOT NULL DEFAULT '',
            timestamp INTEGER NOT NULL DEFAULT 0,
            FOREIGN KEY(article_code) REFERENCES articles(code) ON DELETE CASCADE
        );
    """

    const val CREATE_SALES_INDEX = """
        CREATE INDEX IF NOT EXISTS idx_sales_article_code ON sales(article_code);
    """

    const val CREATE_SETTINGS_TABLE = """
        CREATE TABLE IF NOT EXISTS settings (
            setting_key TEXT PRIMARY KEY NOT NULL,
            setting_value TEXT NOT NULL
        );
    """
}

interface LocalDatabase {
    fun loadAllArticles(): List<Article>
    fun upsertArticle(article: Article)
    fun deleteArticle(code: String)

    fun loadAllEntries(): List<StockEntry>
    fun insertEntry(entry: StockEntry)
    fun updateEntry(entry: StockEntry)
    fun deleteEntry(id: Long)
    fun deleteEntriesForArticle(code: String)

    fun loadAllSales(): List<Sale>
    fun insertSale(sale: Sale)
    fun updateSale(sale: Sale)
    fun deleteSale(id: Long)
    fun resetWeeklySales()
    fun clearAll()

    fun getTaux(): Double
    fun saveTaux(taux: Double)

    fun getLicense(): LicenseInfo
    fun saveLicense(license: LicenseInfo)

    fun restoreBackup(payload: BackupPayload)
}
