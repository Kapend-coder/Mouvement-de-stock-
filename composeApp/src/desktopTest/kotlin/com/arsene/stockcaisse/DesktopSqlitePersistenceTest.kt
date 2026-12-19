package com.arsene.stockcaisse

import com.arsene.stockcaisse.data.local.DesktopSqliteDatabase
import com.arsene.stockcaisse.data.repository.StockRepository
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.nio.file.Files

class DesktopSqlitePersistenceTest {
    @Test
    fun sqlitePersistsEntriesSalesEditsAndRestoresBackups() {
        val tempDir = Files.createTempDirectory("stockcaisse_test").toFile()
        val dbFile = tempDir.resolve("test_stock.db")
        try {
            val db1 = DesktopSqliteDatabase(dbFile)
            val repo1 = StockRepository(db1, { "2026-06-13" }, { 1700000000000L })
            repo1.updateTaux(2875.0)
            repo1.updateLicenseOwner("Établissements Lubumbashi")
            repo1.addOrRestockArticle("B404", "Chaussures Cuir", 6, 85000.0, "2026-06-12", "Lot 1")
            repo1.addOrRestockArticle("B404", "Chaussures Cuir", 4, 85000.0, "2026-06-13", "Lot 2")
            assertTrue(repo1.recordSale("B404", 2, 85000.0, "2026-06-13", "Client cash"))

            val lot2EntryId = repo1.entries.value.first { it.arrivalDate == "2026-06-13" }.id
            assertTrue(repo1.updateEntry(lot2EntryId, 5, 85000.0, "2026-06-13", "Lot 2 ajusté"))
            val saleId = repo1.sales.value.single().id
            assertTrue(repo1.updateSale(saleId, 3, 85000.0, "2026-06-13", "Client VIP"))

            val backupJson = repo1.exportBackupJson()

            val db2 = DesktopSqliteDatabase(dbFile)
            val repo2 = StockRepository(db2, { "2026-06-13" }, { 1700000001000L })
            assertEquals(2875.0, repo2.taux.value, 0.01)
            assertEquals("Établissements Lubumbashi", repo2.license.value.ownerName)
            assertEquals(2, repo2.entries.value.size)
            assertEquals(11, repo2.computeSummaries().single().totalIn)
            assertEquals(3, repo2.computeSummaries().single().totalSold)
            assertEquals(8, repo2.computeSummaries().single().remainingStock)

            repo2.clearAllData()
            assertEquals(0, repo2.articles.value.size)
            assertEquals(0, repo2.entries.value.size)

            val restored = repo2.importBackupJson(backupJson)
            assertTrue(restored.isSuccess)
            assertEquals(1, repo2.articles.value.size)
            assertEquals(2, repo2.entries.value.size)
            assertEquals(1, repo2.sales.value.size)
            assertEquals(8, repo2.computeSummaries().single().remainingStock)

            // Verify legacy delete entry/sale persistence
            assertTrue(repo2.deleteSale(repo2.sales.value.single().id))
            assertEquals(11, repo2.computeSummaries().single().remainingStock)
            val lot2ToDelete = repo2.entries.value.first { it.arrivalDate == "2026-06-13" }.id
            assertTrue(repo2.deleteEntry(lot2ToDelete))
            assertEquals(6, repo2.computeSummaries().single().remainingStock)
        } finally {
            tempDir.deleteRecursively()
        }
    }
}
