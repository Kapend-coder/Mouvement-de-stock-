package com.arsene.stockcaisse

import com.arsene.stockcaisse.data.model.Article
import com.arsene.stockcaisse.data.model.LicenseInfo
import com.arsene.stockcaisse.data.model.Sale
import com.arsene.stockcaisse.data.local.DesktopSqliteDatabase
import com.arsene.stockcaisse.data.repository.StockRepository
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.nio.file.Files

class DesktopSqlitePersistenceTest {
    @Test
    fun sqlitePersistsAcrossRestartsAndRestoresBackups() {
        val tempDir = Files.createTempDirectory("stockcaisse_test").toFile()
        val dbFile = tempDir.resolve("test_stock.db")
        try {
            val db1 = DesktopSqliteDatabase(dbFile)
            val repo1 = StockRepository(db1, { "2026-06-13" }, { 1700000000000L })
            repo1.updateTaux(2875.0)
            repo1.updateLicenseOwner("Établissements Lubumbashi")
            repo1.addOrRestockArticle("B404", "Chaussures Cuir", 6, 85000.0, "2026-06-12", "Lot 1")
            assertTrue(repo1.recordSale("B404", 2, 85000.0, "2026-06-13", "Client cash"))
            val backupJson = repo1.exportBackupJson()

            val db2 = DesktopSqliteDatabase(dbFile)
            val repo2 = StockRepository(db2, { "2026-06-13" }, { 1700000001000L })
            assertEquals(2875.0, repo2.taux.value, 0.01)
            assertEquals("Établissements Lubumbashi", repo2.license.value.ownerName)
            assertEquals(4, repo2.computeSummaries().single().remainingStock)

            repo2.clearAllData()
            assertEquals(0, repo2.articles.value.size)

            val restored = repo2.importBackupJson(backupJson)
            assertTrue(restored.isSuccess)
            assertEquals(1, repo2.articles.value.size)
            assertEquals(1, repo2.sales.value.size)
            assertEquals(4, repo2.computeSummaries().single().remainingStock)
        } finally {
            tempDir.deleteRecursively()
        }
    }
}
