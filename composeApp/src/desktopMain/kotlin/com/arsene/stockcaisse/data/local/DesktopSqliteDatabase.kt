package com.arsene.stockcaisse.data.local

import com.arsene.stockcaisse.data.model.Article
import com.arsene.stockcaisse.data.model.BackupPayload
import com.arsene.stockcaisse.data.model.LicenseInfo
import com.arsene.stockcaisse.data.model.Sale
import com.arsene.stockcaisse.data.model.StockEntry
import java.io.File
import java.sql.Connection
import java.sql.DriverManager

class DesktopSqliteDatabase(dbFile: File = defaultDatabaseFile()) : LocalDatabase {
    private val jdbcUrl: String

    init {
        dbFile.parentFile?.mkdirs()
        jdbcUrl = "jdbc:sqlite:${dbFile.absolutePath}"
        initSchema()
    }

    private fun openConnection(): Connection {
        val conn = DriverManager.getConnection(jdbcUrl)
        conn.createStatement().use { st ->
            st.execute("PRAGMA foreign_keys = ON;")
        }
        return conn
    }

    private fun initSchema() {
        openConnection().use { conn ->
            conn.createStatement().use { st ->
                st.execute(DatabaseSchema.CREATE_ARTICLES_TABLE)
                st.execute(DatabaseSchema.CREATE_ENTRIES_TABLE)
                st.execute(DatabaseSchema.CREATE_ENTRIES_INDEX)
                st.execute(DatabaseSchema.CREATE_SALES_TABLE)
                st.execute(DatabaseSchema.CREATE_SALES_INDEX)
                st.execute(DatabaseSchema.CREATE_SETTINGS_TABLE)
                st.execute("PRAGMA user_version = ${DatabaseSchema.SCHEMA_VERSION};")
            }
        }
    }

    override fun loadAllArticles(): List<Article> {
        val list = mutableListOf<Article>()
        openConnection().use { conn ->
            conn.createStatement().use { st ->
                st.executeQuery(
                    "SELECT code, description, initial_stock, price_fc, arrival_date, note, created_at FROM articles ORDER BY created_at DESC, code ASC"
                ).use { rs ->
                    while (rs.next()) {
                        list.add(
                            Article(
                                code = rs.getString(1),
                                description = rs.getString(2),
                                initialStock = rs.getInt(3),
                                priceFC = rs.getDouble(4),
                                arrivalDate = rs.getString(5),
                                note = rs.getString(6) ?: "",
                                createdAt = rs.getLong(7)
                            )
                        )
                    }
                }
            }
        }
        return list
    }

    override fun upsertArticle(article: Article) {
        openConnection().use { conn ->
            conn.prepareStatement(
                """
                INSERT INTO articles(code, description, initial_stock, price_fc, arrival_date, note, created_at)
                VALUES(?, ?, ?, ?, ?, ?, ?)
                ON CONFLICT(code) DO UPDATE SET
                    description = excluded.description,
                    initial_stock = excluded.initial_stock,
                    price_fc = excluded.price_fc,
                    arrival_date = excluded.arrival_date,
                    note = excluded.note
                """.trimIndent()
            ).use { ps ->
                ps.setString(1, article.code)
                ps.setString(2, article.description)
                ps.setInt(3, article.initialStock)
                ps.setDouble(4, article.priceFC)
                ps.setString(5, article.arrivalDate)
                ps.setString(6, article.note)
                ps.setLong(7, article.createdAt)
                ps.executeUpdate()
            }
        }
    }

    override fun deleteArticle(code: String) {
        openConnection().use { conn ->
            conn.prepareStatement("DELETE FROM articles WHERE code = ?").use { ps ->
                ps.setString(1, code)
                ps.executeUpdate()
            }
        }
    }

    override fun loadAllEntries(): List<StockEntry> {
        val list = mutableListOf<StockEntry>()
        openConnection().use { conn ->
            conn.createStatement().use { st ->
                st.executeQuery(
                    "SELECT id, article_code, quantity, unit_price_fc, arrival_date, note, created_at FROM entries ORDER BY arrival_date DESC, created_at DESC, id DESC"
                ).use { rs ->
                    while (rs.next()) {
                        list.add(
                            StockEntry(
                                id = rs.getLong(1),
                                articleCode = rs.getString(2),
                                quantity = rs.getInt(3),
                                unitPriceFC = rs.getDouble(4),
                                arrivalDate = rs.getString(5),
                                note = rs.getString(6) ?: "",
                                createdAt = rs.getLong(7)
                            )
                        )
                    }
                }
            }
        }
        return list
    }

    override fun insertEntry(entry: StockEntry) {
        openConnection().use { conn ->
            conn.prepareStatement(
                "INSERT INTO entries(article_code, quantity, unit_price_fc, arrival_date, note, created_at) VALUES(?, ?, ?, ?, ?, ?)"
            ).use { ps ->
                ps.setString(1, entry.articleCode)
                ps.setInt(2, entry.quantity)
                ps.setDouble(3, entry.unitPriceFC)
                ps.setString(4, entry.arrivalDate)
                ps.setString(5, entry.note)
                ps.setLong(6, entry.createdAt)
                ps.executeUpdate()
            }
        }
    }

    override fun updateEntry(entry: StockEntry) {
        openConnection().use { conn ->
            conn.prepareStatement(
                "UPDATE entries SET quantity = ?, unit_price_fc = ?, arrival_date = ?, note = ? WHERE id = ?"
            ).use { ps ->
                ps.setInt(1, entry.quantity)
                ps.setDouble(2, entry.unitPriceFC)
                ps.setString(3, entry.arrivalDate)
                ps.setString(4, entry.note)
                ps.setLong(5, entry.id)
                ps.executeUpdate()
            }
        }
    }

    override fun deleteEntry(id: Long) {
        openConnection().use { conn ->
            conn.prepareStatement("DELETE FROM entries WHERE id = ?").use { ps ->
                ps.setLong(1, id)
                ps.executeUpdate()
            }
        }
    }

    override fun deleteEntriesForArticle(code: String) {
        openConnection().use { conn ->
            conn.prepareStatement("DELETE FROM entries WHERE article_code = ?").use { ps ->
                ps.setString(1, code)
                ps.executeUpdate()
            }
        }
    }

    override fun loadAllSales(): List<Sale> {
        val list = mutableListOf<Sale>()
        openConnection().use { conn ->
            conn.createStatement().use { st ->
                st.executeQuery(
                    "SELECT id, article_code, quantity_sold, sale_price_fc, sale_date, note, timestamp FROM sales ORDER BY timestamp DESC, id DESC"
                ).use { rs ->
                    while (rs.next()) {
                        list.add(
                            Sale(
                                id = rs.getLong(1),
                                articleCode = rs.getString(2),
                                quantitySold = rs.getInt(3),
                                salePriceFC = rs.getDouble(4),
                                saleDate = rs.getString(5),
                                note = rs.getString(6) ?: "",
                                timestamp = rs.getLong(7)
                            )
                        )
                    }
                }
            }
        }
        return list
    }

    override fun insertSale(sale: Sale) {
        openConnection().use { conn ->
            conn.prepareStatement(
                "INSERT INTO sales(article_code, quantity_sold, sale_price_fc, sale_date, note, timestamp) VALUES(?, ?, ?, ?, ?, ?)"
            ).use { ps ->
                ps.setString(1, sale.articleCode)
                ps.setInt(2, sale.quantitySold)
                ps.setDouble(3, sale.salePriceFC)
                ps.setString(4, sale.saleDate)
                ps.setString(5, sale.note)
                ps.setLong(6, sale.timestamp)
                ps.executeUpdate()
            }
        }
    }

    override fun updateSale(sale: Sale) {
        openConnection().use { conn ->
            conn.prepareStatement(
                "UPDATE sales SET quantity_sold = ?, sale_price_fc = ?, sale_date = ?, note = ? WHERE id = ?"
            ).use { ps ->
                ps.setInt(1, sale.quantitySold)
                ps.setDouble(2, sale.salePriceFC)
                ps.setString(3, sale.saleDate)
                ps.setString(4, sale.note)
                ps.setLong(5, sale.id)
                ps.executeUpdate()
            }
        }
    }

    override fun deleteSale(id: Long) {
        openConnection().use { conn ->
            conn.prepareStatement("DELETE FROM sales WHERE id = ?").use { ps ->
                ps.setLong(1, id)
                ps.executeUpdate()
            }
        }
    }

    override fun resetWeeklySales() {
        openConnection().use { conn ->
            conn.createStatement().use { st ->
                st.executeUpdate("DELETE FROM sales")
            }
        }
    }

    override fun clearAll() {
        openConnection().use { conn ->
            conn.autoCommit = false
            try {
                conn.createStatement().use { st ->
                    st.executeUpdate("DELETE FROM sales")
                    st.executeUpdate("DELETE FROM entries")
                    st.executeUpdate("DELETE FROM articles")
                }
                conn.commit()
            } catch (e: Exception) {
                conn.rollback()
                throw e
            }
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
        openConnection().use { conn ->
            conn.autoCommit = false
            try {
                conn.createStatement().use { st ->
                    st.executeUpdate("DELETE FROM sales")
                    st.executeUpdate("DELETE FROM entries")
                    st.executeUpdate("DELETE FROM articles")
                }
                conn.prepareStatement(
                    "INSERT INTO articles(code, description, initial_stock, price_fc, arrival_date, note, created_at) VALUES(?, ?, ?, ?, ?, ?, ?)"
                ).use { ps ->
                    payload.articles.forEach { a ->
                        ps.setString(1, a.code)
                        ps.setString(2, a.description)
                        ps.setInt(3, a.initialStock)
                        ps.setDouble(4, a.priceFC)
                        ps.setString(5, a.arrivalDate)
                        ps.setString(6, a.note)
                        ps.setLong(7, a.createdAt)
                        ps.executeUpdate()
                    }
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
                conn.prepareStatement(
                    "INSERT INTO entries(article_code, quantity, unit_price_fc, arrival_date, note, created_at) VALUES(?, ?, ?, ?, ?, ?)"
                ).use { ps ->
                    entriesToInsert.forEach { e ->
                        ps.setString(1, e.articleCode)
                        ps.setInt(2, e.quantity)
                        ps.setDouble(3, e.unitPriceFC)
                        ps.setString(4, e.arrivalDate)
                        ps.setString(5, e.note)
                        ps.setLong(6, e.createdAt)
                        ps.executeUpdate()
                    }
                }
                conn.prepareStatement(
                    "INSERT INTO sales(article_code, quantity_sold, sale_price_fc, sale_date, note, timestamp) VALUES(?, ?, ?, ?, ?, ?)"
                ).use { ps ->
                    payload.sales.forEach { s ->
                        ps.setString(1, s.articleCode)
                        ps.setInt(2, s.quantitySold)
                        ps.setDouble(3, s.salePriceFC)
                        ps.setString(4, s.saleDate)
                        ps.setString(5, s.note)
                        ps.setLong(6, s.timestamp)
                        ps.executeUpdate()
                    }
                }
                setSettingInConn(conn, "taux_change", payload.tauxChange.toString())
                setSettingInConn(conn, "license_owner", payload.license.ownerName)
                setSettingInConn(conn, "license_key", payload.license.licenseKey)
                setSettingInConn(conn, "license_edition", payload.license.edition)
                setSettingInConn(conn, "license_activated_at", payload.license.activatedAt.toString())
                setSettingInConn(conn, "license_active", payload.license.isActive.toString())
                conn.commit()
            } catch (e: Exception) {
                conn.rollback()
                throw e
            }
        }
    }

    private fun getSetting(key: String): String? {
        openConnection().use { conn ->
            conn.prepareStatement("SELECT setting_value FROM settings WHERE setting_key = ? LIMIT 1").use { ps ->
                ps.setString(1, key)
                ps.executeQuery().use { rs ->
                    return if (rs.next()) rs.getString(1) else null
                }
            }
        }
    }

    private fun setSetting(key: String, value: String) {
        openConnection().use { conn ->
            setSettingInConn(conn, key, value)
        }
    }

    private fun setSettingInConn(conn: Connection, key: String, value: String) {
        conn.prepareStatement(
            """
            INSERT INTO settings(setting_key, setting_value) VALUES(?, ?)
            ON CONFLICT(setting_key) DO UPDATE SET setting_value = excluded.setting_value
            """.trimIndent()
        ).use { ps ->
            ps.setString(1, key)
            ps.setString(2, value)
            ps.executeUpdate()
        }
    }

    companion object {
        fun defaultDatabaseFile(): File {
            val appData = System.getenv("APPDATA")
            val baseDir = if (!appData.isNullOrBlank()) {
                File(appData, "StockCaissePro")
            } else {
                File(System.getProperty("user.home"), ".stockcaissepro")
            }
            return File(baseDir, DatabaseSchema.DB_NAME)
        }
    }
}
