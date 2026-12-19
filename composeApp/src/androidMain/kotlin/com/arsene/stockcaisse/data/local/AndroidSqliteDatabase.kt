package com.arsene.stockcaisse.data.local

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import com.arsene.stockcaisse.data.model.Article
import com.arsene.stockcaisse.data.model.BackupPayload
import com.arsene.stockcaisse.data.model.LicenseInfo
import com.arsene.stockcaisse.data.model.Sale
import com.arsene.stockcaisse.data.model.StockEntry

class AndroidSqliteDatabase(context: Context) :
    SQLiteOpenHelper(context, DatabaseSchema.DB_NAME, null, DatabaseSchema.SCHEMA_VERSION),
    LocalDatabase {

    override fun onConfigure(db: SQLiteDatabase) {
        super.onConfigure(db)
        db.setForeignKeyConstraintsEnabled(true)
    }

    override fun onCreate(db: SQLiteDatabase) {
        ensureSchema(db)
    }

    override fun onOpen(db: SQLiteDatabase) {
        super.onOpen(db)
        if (!db.isReadOnly) {
            ensureSchema(db)
        }
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        ensureSchema(db)
    }

    private fun ensureSchema(db: SQLiteDatabase) {
        db.execSQL(DatabaseSchema.CREATE_ARTICLES_TABLE)
        db.execSQL(DatabaseSchema.CREATE_ENTRIES_TABLE)
        db.execSQL(DatabaseSchema.CREATE_ENTRIES_INDEX)
        db.execSQL(DatabaseSchema.CREATE_SALES_TABLE)
        db.execSQL(DatabaseSchema.CREATE_SALES_INDEX)
        db.execSQL(DatabaseSchema.CREATE_SETTINGS_TABLE)
    }

    override fun loadAllArticles(): List<Article> {
        val result = mutableListOf<Article>()
        readableDatabase.rawQuery(
            "SELECT code, description, initial_stock, price_fc, arrival_date, note, created_at FROM articles ORDER BY created_at DESC, code ASC",
            null
        ).use { cursor ->
            while (cursor.moveToNext()) {
                result.add(
                    Article(
                        code = cursor.getString(0),
                        description = cursor.getString(1),
                        initialStock = cursor.getInt(2),
                        priceFC = cursor.getDouble(3),
                        arrivalDate = cursor.getString(4),
                        note = cursor.getString(5) ?: "",
                        createdAt = cursor.getLong(6)
                    )
                )
            }
        }
        return result
    }

    override fun upsertArticle(article: Article) {
        val values = ContentValues().apply {
            put("code", article.code)
            put("description", article.description)
            put("initial_stock", article.initialStock)
            put("price_fc", article.priceFC)
            put("arrival_date", article.arrivalDate)
            put("note", article.note)
            put("created_at", article.createdAt)
        }
        writableDatabase.insertWithOnConflict("articles", null, values, SQLiteDatabase.CONFLICT_REPLACE)
    }

    override fun deleteArticle(code: String) {
        writableDatabase.delete("articles", "code = ?", arrayOf(code))
    }

    override fun loadAllEntries(): List<StockEntry> {
        val result = mutableListOf<StockEntry>()
        readableDatabase.rawQuery(
            "SELECT id, article_code, quantity, unit_price_fc, arrival_date, note, created_at FROM entries ORDER BY arrival_date DESC, created_at DESC, id DESC",
            null
        ).use { cursor ->
            while (cursor.moveToNext()) {
                result.add(
                    StockEntry(
                        id = cursor.getLong(0),
                        articleCode = cursor.getString(1),
                        quantity = cursor.getInt(2),
                        unitPriceFC = cursor.getDouble(3),
                        arrivalDate = cursor.getString(4),
                        note = cursor.getString(5) ?: "",
                        createdAt = cursor.getLong(6)
                    )
                )
            }
        }
        return result
    }

    override fun insertEntry(entry: StockEntry) {
        val values = ContentValues().apply {
            put("article_code", entry.articleCode)
            put("quantity", entry.quantity)
            put("unit_price_fc", entry.unitPriceFC)
            put("arrival_date", entry.arrivalDate)
            put("note", entry.note)
            put("created_at", entry.createdAt)
        }
        writableDatabase.insert("entries", null, values)
    }

    override fun updateEntry(entry: StockEntry) {
        val values = ContentValues().apply {
            put("quantity", entry.quantity)
            put("unit_price_fc", entry.unitPriceFC)
            put("arrival_date", entry.arrivalDate)
            put("note", entry.note)
        }
        writableDatabase.update("entries", values, "id = ?", arrayOf(entry.id.toString()))
    }

    override fun deleteEntry(id: Long) {
        writableDatabase.delete("entries", "id = ?", arrayOf(id.toString()))
    }

    override fun deleteEntriesForArticle(code: String) {
        writableDatabase.delete("entries", "article_code = ?", arrayOf(code))
    }

    override fun loadAllSales(): List<Sale> {
        val result = mutableListOf<Sale>()
        readableDatabase.rawQuery(
            "SELECT id, article_code, quantity_sold, sale_price_fc, sale_date, note, timestamp FROM sales ORDER BY timestamp DESC, id DESC",
            null
        ).use { cursor ->
            while (cursor.moveToNext()) {
                result.add(
                    Sale(
                        id = cursor.getLong(0),
                        articleCode = cursor.getString(1),
                        quantitySold = cursor.getInt(2),
                        salePriceFC = cursor.getDouble(3),
                        saleDate = cursor.getString(4),
                        note = cursor.getString(5) ?: "",
                        timestamp = cursor.getLong(6)
                    )
                )
            }
        }
        return result
    }

    override fun insertSale(sale: Sale) {
        val values = ContentValues().apply {
            put("article_code", sale.articleCode)
            put("quantity_sold", sale.quantitySold)
            put("sale_price_fc", sale.salePriceFC)
            put("sale_date", sale.saleDate)
            put("note", sale.note)
            put("timestamp", sale.timestamp)
        }
        writableDatabase.insert("sales", null, values)
    }

    override fun updateSale(sale: Sale) {
        val values = ContentValues().apply {
            put("quantity_sold", sale.quantitySold)
            put("sale_price_fc", sale.salePriceFC)
            put("sale_date", sale.saleDate)
            put("note", sale.note)
        }
        writableDatabase.update("sales", values, "id = ?", arrayOf(sale.id.toString()))
    }

    override fun deleteSale(id: Long) {
        writableDatabase.delete("sales", "id = ?", arrayOf(id.toString()))
    }

    override fun resetWeeklySales() {
        writableDatabase.delete("sales", null, null)
    }

    override fun clearAll() {
        val db = writableDatabase
        db.beginTransaction()
        try {
            db.delete("sales", null, null)
            db.delete("entries", null, null)
            db.delete("articles", null, null)
            db.setTransactionSuccessful()
        } finally {
            db.endTransaction()
        }
    }

    override fun getTaux(): Double {
        return getSetting("taux_change")?.toDoubleOrNull()?.takeIf { it > 0.0 } ?: 2850.0
    }

    override fun saveTaux(taux: Double) {
        setSetting("taux_change", taux.toString())
    }

    override fun getLicense(): LicenseInfo {
        return LicenseInfo(
            ownerName = getSetting("license_owner") ?: "Entrepreneur Lubumbashi",
            licenseKey = getSetting("license_key") ?: "PRO-OFFLINE-LUBUMBASHI",
            edition = getSetting("license_edition") ?: "Édition Multiplateforme (Android & Windows)",
            activatedAt = getSetting("license_activated_at")?.toLongOrNull() ?: 0L,
            isActive = (getSetting("license_active") ?: "true").toBoolean()
        )
    }

    override fun saveLicense(license: LicenseInfo) {
        setSetting("license_owner", license.ownerName)
        setSetting("license_key", license.licenseKey)
        setSetting("license_edition", license.edition)
        setSetting("license_activated_at", license.activatedAt.toString())
        setSetting("license_active", license.isActive.toString())
    }

    override fun restoreBackup(payload: BackupPayload) {
        val db = writableDatabase
        db.beginTransaction()
        try {
            db.delete("sales", null, null)
            db.delete("entries", null, null)
            db.delete("articles", null, null)
            payload.articles.forEach { article ->
                val cv = ContentValues().apply {
                    put("code", article.code)
                    put("description", article.description)
                    put("initial_stock", article.initialStock)
                    put("price_fc", article.priceFC)
                    put("arrival_date", article.arrivalDate)
                    put("note", article.note)
                    put("created_at", article.createdAt)
                }
                db.insertWithOnConflict("articles", null, cv, SQLiteDatabase.CONFLICT_REPLACE)
            }
            val entriesToInsert = if (payload.entries.isNotEmpty()) {
                payload.entries
            } else {
                payload.articles.filter { it.initialStock > 0 }.map { a ->
                    StockEntry(
                        articleCode = a.code,
                        quantity = a.initialStock,
                        unitPriceFC = a.priceFC,
                        arrivalDate = a.arrivalDate,
                        note = a.note,
                        createdAt = a.createdAt
                    )
                }
            }
            entriesToInsert.forEach { entry ->
                val cv = ContentValues().apply {
                    put("article_code", entry.articleCode)
                    put("quantity", entry.quantity)
                    put("unit_price_fc", entry.unitPriceFC)
                    put("arrival_date", entry.arrivalDate)
                    put("note", entry.note)
                    put("created_at", entry.createdAt)
                }
                db.insert("entries", null, cv)
            }
            payload.sales.forEach { sale ->
                val cv = ContentValues().apply {
                    put("article_code", sale.articleCode)
                    put("quantity_sold", sale.quantitySold)
                    put("sale_price_fc", sale.salePriceFC)
                    put("sale_date", sale.saleDate)
                    put("note", sale.note)
                    put("timestamp", sale.timestamp)
                }
                db.insert("sales", null, cv)
            }
            saveSettingInTx(db, "taux_change", payload.tauxChange.toString())
            saveSettingInTx(db, "license_owner", payload.license.ownerName)
            saveSettingInTx(db, "license_key", payload.license.licenseKey)
            saveSettingInTx(db, "license_edition", payload.license.edition)
            saveSettingInTx(db, "license_activated_at", payload.license.activatedAt.toString())
            saveSettingInTx(db, "license_active", payload.license.isActive.toString())
            db.setTransactionSuccessful()
        } finally {
            db.endTransaction()
        }
    }

    private fun getSetting(key: String): String? {
        readableDatabase.rawQuery(
            "SELECT setting_value FROM settings WHERE setting_key = ? LIMIT 1",
            arrayOf(key)
        ).use { cursor ->
            return if (cursor.moveToFirst()) cursor.getString(0) else null
        }
    }

    private fun setSetting(key: String, value: String) {
        saveSettingInTx(writableDatabase, key, value)
    }

    private fun saveSettingInTx(db: SQLiteDatabase, key: String, value: String) {
        val cv = ContentValues().apply {
            put("setting_key", key)
            put("setting_value", value)
        }
        db.insertWithOnConflict("settings", null, cv, SQLiteDatabase.CONFLICT_REPLACE)
    }
}
