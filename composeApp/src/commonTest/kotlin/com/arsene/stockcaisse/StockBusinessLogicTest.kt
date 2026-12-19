package com.arsene.stockcaisse

import com.arsene.stockcaisse.data.local.LocalDatabase
import com.arsene.stockcaisse.data.model.Article
import com.arsene.stockcaisse.data.model.BackupPayload
import com.arsene.stockcaisse.data.model.LicenseInfo
import com.arsene.stockcaisse.data.model.Sale
import com.arsene.stockcaisse.data.model.StockEntry
import com.arsene.stockcaisse.data.repository.StockRepository
import com.arsene.stockcaisse.utils.ExcelReportBuilder
import com.arsene.stockcaisse.utils.Formatters
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

private class InMemoryLocalDatabase : LocalDatabase {
    private val articles = linkedMapOf<String, Article>()
    private val entries = mutableListOf<StockEntry>()
    private val sales = mutableListOf<Sale>()
    private var taux = 2850.0
    private var license = LicenseInfo()
    private var nextEntryId = 1L
    private var nextSaleId = 1L

    override fun loadAllArticles(): List<Article> = articles.values.toList()

    override fun upsertArticle(article: Article) {
        articles[article.code] = article
    }

    override fun deleteArticle(code: String) {
        articles.remove(code)
        entries.removeAll { it.articleCode == code }
        sales.removeAll { it.articleCode == code }
    }

    override fun loadAllEntries(): List<StockEntry> = entries.sortedWith(
        compareByDescending<StockEntry> { it.arrivalDate }
            .thenByDescending { it.createdAt }
            .thenByDescending { it.id }
    )

    override fun insertEntry(entry: StockEntry) {
        entries.add(entry.copy(id = nextEntryId++))
    }

    override fun updateEntry(entry: StockEntry) {
        val idx = entries.indexOfFirst { it.id == entry.id }
        if (idx >= 0) entries[idx] = entry
    }

    override fun deleteEntry(id: Long) {
        entries.removeAll { it.id == id }
    }

    override fun deleteEntriesForArticle(code: String) {
        entries.removeAll { it.articleCode == code }
    }

    override fun loadAllSales(): List<Sale> = sales.toList()

    override fun insertSale(sale: Sale) {
        sales.add(sale.copy(id = nextSaleId++))
    }

    override fun updateSale(sale: Sale) {
        val idx = sales.indexOfFirst { it.id == sale.id }
        if (idx >= 0) sales[idx] = sale
    }

    override fun deleteSale(id: Long) {
        sales.removeAll { it.id == id }
    }

    override fun resetWeeklySales() {
        sales.clear()
    }

    override fun clearAll() {
        sales.clear()
        entries.clear()
        articles.clear()
    }

    override fun getTaux(): Double = taux

    override fun saveTaux(taux: Double) {
        this.taux = taux
    }

    override fun getLicense(): LicenseInfo = license

    override fun saveLicense(license: LicenseInfo) {
        this.license = license
    }

    override fun restoreBackup(payload: BackupPayload) {
        articles.clear()
        entries.clear()
        sales.clear()
        payload.articles.forEach { articles[it.code] = it }
        if (payload.entries.isNotEmpty()) {
            payload.entries.forEach { entries.add(it.copy(id = nextEntryId++)) }
        } else {
            payload.articles.forEach { art ->
                if (art.initialStock > 0) {
                    entries.add(
                        StockEntry(
                            id = nextEntryId++,
                            articleCode = art.code,
                            quantity = art.initialStock,
                            unitPriceFC = art.priceFC,
                            arrivalDate = art.arrivalDate,
                            note = art.note.ifBlank { "Arrivage initial" },
                            createdAt = art.createdAt
                        )
                    )
                }
            }
        }
        payload.sales.forEach { sales.add(it.copy(id = nextSaleId++)) }
        taux = payload.tauxChange
        license = payload.license
    }
}

class StockBusinessLogicTest {
    @Test
    fun formattersComputeFrenchDatesAndWeekMondayToSaturday() {
        assertEquals("Samedi 13/06/2026 (Clôture)", Formatters.formatDateFullWithDay("2026-06-13"))
        assertEquals("Vendredi 12/06/2026", Formatters.formatDateFullWithDay("2026-06-12"))

        val week = Formatters.getCurrentWeekMondayToSaturday("2026-06-11")
        assertEquals(6, week.size)
        assertEquals("Lundi", week.first().dayName)
        assertEquals("2026-06-08", week.first().isoDate)
        assertEquals("Samedi", week.last().dayName)
        assertTrue(week.last().isSaturday)
        assertEquals("2026-06-13", week.last().isoDate)
    }

    @Test
    fun cumulativeArrivalsEditDeleteAndWeeklyResetCarryOver() {
        val db = InMemoryLocalDatabase()
        val repo = StockRepository(
            db = db,
            todayProvider = { "2026-06-12" },
            timeProvider = { 1700000000000L }
        )

        repo.updateTaux(2850.0)
        repo.addOrRestockArticle("2530", "T-shirt Noir L", 12, 25000.0, "2026-06-08", "Arrivage Lundi")
        repo.addOrRestockArticle("2530", "T-shirt Noir L", 6, 25000.0, "2026-06-12", "Arrivage Vendredi")

        val afterEntries = repo.computeSummaries().single()
        assertEquals(0, afterEntries.initialStock)
        assertEquals(18, afterEntries.totalIn)
        assertEquals(2, afterEntries.entries.size)
        assertTrue(afterEntries.arrivagesFormatted.contains("Lundi 08/06/2026 (+12 pcs)"))
        assertTrue(afterEntries.arrivagesFormatted.contains("Vendredi 12/06/2026 (+6 pcs)"))

        assertTrue(repo.recordSale("2530", 4, 25000.0, "2026-06-12"))
        assertFalse(repo.recordSale("2530", 20, 25000.0, "2026-06-12"))

        // Edit sale quantity from 4 -> 5
        val saleId = repo.sales.value.single().id
        assertTrue(repo.updateSale(saleId, 5, 25000.0, "2026-06-13", "Modifié Samedi"))
        val afterSaleEdit = repo.computeSummaries().single()
        assertEquals(5, afterSaleEdit.totalSold)
        assertEquals(13, afterSaleEdit.remainingStock)

        // Edit second entry quantity from 6 -> 4
        val secondEntryId = repo.entries.value.first { it.note == "Arrivage Vendredi" }.id
        assertTrue(repo.updateEntry(secondEntryId, 4, 26000.0, "2026-06-12", "Ajusté"))
        val afterEntryEdit = repo.computeSummaries().single()
        assertEquals(16, afterEntryEdit.totalIn)
        assertEquals(11, afterEntryEdit.remainingStock)

        repo.resetWeeklyCycle()
        val afterReset = repo.computeSummaries().single()
        assertEquals(11, afterReset.initialStock)
        assertEquals(11, afterReset.totalIn)
        assertEquals(0, afterReset.totalSold)
        assertEquals(11, afterReset.remainingStock)

        // Delete a sale test
        assertTrue(repo.recordSale("2530", 2, 26000.0, "2026-06-13"))
        assertEquals(9, repo.computeSummaries().single().remainingStock)
        assertTrue(repo.deleteSale(repo.sales.value.single().id))
        assertEquals(11, repo.computeSummaries().single().remainingStock)
    }

    @Test
    fun backupJsonRoundTripAndLegacyBackupMigrationWork() {
        val sourceDb = InMemoryLocalDatabase()
        val sourceRepo = StockRepository(sourceDb, { "2026-06-13" }, { 1700000001000L })
        sourceRepo.updateTaux(2900.0)
        sourceRepo.updateLicenseOwner("Boutique Katanga Pro")
        sourceRepo.addOrRestockArticle("A100", "Chemise Blanche", 10, 30000.0, "2026-06-13")
        assertTrue(sourceRepo.recordSale("A100", 3, 30000.0, "2026-06-13"))

        val exportedJson = sourceRepo.exportBackupJson()

        val targetDb = InMemoryLocalDatabase()
        val targetRepo = StockRepository(targetDb, { "2026-06-13" }, { 1700000002000L })
        val restoreResult = targetRepo.importBackupJson(exportedJson)
        assertTrue(restoreResult.isSuccess)
        assertEquals(2900.0, targetRepo.taux.value)
        assertEquals("Boutique Katanga Pro", targetRepo.license.value.ownerName)
        assertEquals(1, targetRepo.articles.value.size)
        assertEquals(1, targetRepo.entries.value.size)
        assertEquals(1, targetRepo.sales.value.size)
        assertEquals(7, targetRepo.computeSummaries().single().remainingStock)

        // Legacy backup without `entries` array
        val legacyJson = """
            {
              "schemaVersion": 1,
              "exportedAt": 1700000003000,
              "tauxChange": 2800.0,
              "articles": [
                {
                  "code": "OLD1",
                  "description": "Article Ancien",
                  "initialStock": 15,
                  "priceFC": 10000.0,
                  "arrivalDate": "2026-06-10"
                }
              ],
              "sales": []
            }
        """.trimIndent()
        val legacyResult = targetRepo.importBackupJson(legacyJson)
        assertTrue(legacyResult.isSuccess)
        assertEquals(15, targetRepo.computeSummaries().single().totalIn)
        assertEquals(1, targetRepo.entries.value.size)
    }

    @Test
    fun excelBuilderIncludesAllSixCorporateSectionsAndFullDates() {
        val db = InMemoryLocalDatabase()
        val repo = StockRepository(db, { "2026-06-13" }, { 1700000000000L })
        repo.addOrRestockArticle("2530", "Pantalon Jeans", 10, 35000.0, "2026-06-12", "Bordereau #12")
        repo.recordSale("2530", 2, 35000.0, "2026-06-13", "Client cash")

        val html = ExcelReportBuilder.buildExcelHtml(
            articles = repo.articles.value,
            sales = repo.sales.value,
            summaries = repo.computeSummaries(),
            taux = 2850.0,
            reportDateIso = "2026-06-13"
        )
        assertTrue(html.contains("TABLEAU DE BORD EXÉCUTIF"))
        assertTrue(html.contains("DU LUNDI AU SAMEDI"))
        assertTrue(html.contains("Samedi 13/06/2026 (Clôture)"))
        assertTrue(html.contains("Vendredi 12/06/2026"))
        assertTrue(html.contains("RAPPORT D'ARRIVAGE COMPLET"))
        assertTrue(html.contains("JOURNAL DES VENTES JOURNALIÈRES"))
        assertTrue(html.contains("FIN SAMEDI"))
        assertTrue(html.contains("KAPEND A KALEND Arsène"))
    }
}
