package com.arsene.stockcaisse

import com.arsene.stockcaisse.data.local.LocalDatabase
import com.arsene.stockcaisse.data.model.Article
import com.arsene.stockcaisse.data.model.BackupPayload
import com.arsene.stockcaisse.data.model.LicenseInfo
import com.arsene.stockcaisse.data.model.Sale
import com.arsene.stockcaisse.data.repository.StockRepository
import com.arsene.stockcaisse.utils.ExcelReportBuilder
import com.arsene.stockcaisse.utils.Formatters
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

private class InMemoryLocalDatabase : LocalDatabase {
    private val articles = linkedMapOf<String, Article>()
    private val sales = mutableListOf<Sale>()
    private var taux = 2850.0
    private var license = LicenseInfo()
    private var nextId = 1L

    override fun loadAllArticles(): List<Article> = articles.values.toList()

    override fun upsertArticle(article: Article) {
        articles[article.code] = article
    }

    override fun deleteArticle(code: String) {
        articles.remove(code)
        sales.removeAll { it.articleCode == code }
    }

    override fun loadAllSales(): List<Sale> = sales.toList()

    override fun insertSale(sale: Sale) {
        sales.add(sale.copy(id = nextId++))
    }

    override fun resetWeeklySales() {
        sales.clear()
    }

    override fun clearAll() {
        sales.clear()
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
        sales.clear()
        payload.articles.forEach { articles[it.code] = it }
        payload.sales.forEach { sales.add(it) }
        taux = payload.tauxChange
        license = payload.license
    }
}

class StockBusinessLogicTest {
    @Test
    fun formattersComputeFrenchDatesAndWeekMondayToSaturday() {
        // 2026-06-13 is a Saturday
        assertEquals("Samedi 13/06/2026 (Clôture)", Formatters.formatDateFullWithDay("2026-06-13"))
        // 2026-06-12 is a Friday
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
    fun salesAndWeeklyResetCarryOverRemainingStock() {
        val db = InMemoryLocalDatabase()
        val repo = StockRepository(
            db = db,
            todayProvider = { "2026-06-12" },
            timeProvider = { 1700000000000L }
        )

        repo.updateTaux(2850.0)
        repo.addOrRestockArticle("2530", "T-shirt Noir L", 12, 25000.0, "2026-06-12", "Arrivage Vendredi")
        assertTrue(repo.recordSale("2530", 4, 25000.0, "2026-06-12"))
        assertFalse(repo.recordSale("2530", 10, 25000.0, "2026-06-12"))

        val beforeReset = repo.computeSummaries().single()
        assertEquals(12, beforeReset.initialStock)
        assertEquals(4, beforeReset.totalSold)
        assertEquals(8, beforeReset.remainingStock)
        assertEquals(100000.0, beforeReset.totalSalesFC)

        repo.resetWeeklyCycle()
        val afterReset = repo.computeSummaries().single()
        assertEquals(8, afterReset.initialStock)
        assertEquals(0, afterReset.totalSold)
        assertEquals(8, afterReset.remainingStock)
    }

    @Test
    fun backupJsonRoundTripRestoresArticlesSalesTauxAndLicense() {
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
        assertEquals(1, targetRepo.sales.value.size)
        assertEquals(7, targetRepo.computeSummaries().single().remainingStock)
    }

    @Test
    fun excelBuilderIncludesMondayToSaturdayAndFullDates() {
        val db = InMemoryLocalDatabase()
        val repo = StockRepository(db, { "2026-06-13" }, { 1700000000000L })
        repo.addOrRestockArticle("2530", "Pantalon Jeans", 10, 35000.0, "2026-06-12")
        repo.recordSale("2530", 2, 35000.0, "2026-06-13")

        val html = ExcelReportBuilder.buildExcelHtml(
            articles = repo.articles.value,
            sales = repo.sales.value,
            summaries = repo.computeSummaries(),
            taux = 2850.0,
            reportDateIso = "2026-06-13"
        )
        assertTrue(html.contains("DU LUNDI AU SAMEDI"))
        assertTrue(html.contains("Samedi 13/06/2026 (Clôture)"))
        assertTrue(html.contains("Vendredi 12/06/2026"))
        assertTrue(html.contains("FIN SAMEDI"))
    }
}
