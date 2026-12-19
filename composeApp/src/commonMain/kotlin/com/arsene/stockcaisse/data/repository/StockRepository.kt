package com.arsene.stockcaisse.data.repository

import com.arsene.stockcaisse.BuildConfig
import com.arsene.stockcaisse.data.local.LocalDatabase
import com.arsene.stockcaisse.data.model.Article
import com.arsene.stockcaisse.data.model.ArticleStockSummary
import com.arsene.stockcaisse.data.model.BackupPayload
import com.arsene.stockcaisse.data.model.LicenseInfo
import com.arsene.stockcaisse.data.model.Sale
import com.arsene.stockcaisse.data.model.StockEntry
import com.arsene.stockcaisse.utils.Formatters
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.serialization.json.Json

class StockRepository(
    private val db: LocalDatabase,
    private val todayProvider: () -> String,
    private val timeProvider: () -> Long
) {
    private val json = Json {
        prettyPrint = true
        ignoreUnknownKeys = true
        encodeDefaults = true
    }

    private val _articles = MutableStateFlow<List<Article>>(emptyList())
    val articles: StateFlow<List<Article>> = _articles.asStateFlow()

    private val _entries = MutableStateFlow<List<StockEntry>>(emptyList())
    val entries: StateFlow<List<StockEntry>> = _entries.asStateFlow()

    private val _sales = MutableStateFlow<List<Sale>>(emptyList())
    val sales: StateFlow<List<Sale>> = _sales.asStateFlow()

    private val _taux = MutableStateFlow(2850.0)
    val taux: StateFlow<Double> = _taux.asStateFlow()

    private val _license = MutableStateFlow(LicenseInfo())
    val license: StateFlow<LicenseInfo> = _license.asStateFlow()

    init {
        reloadFromDb()
    }

    fun reloadFromDb() {
        val loadedArticles = db.loadAllArticles()
        var loadedEntries = db.loadAllEntries()

        // Seamless migration for legacy databases that only stored initialStock on articles
        val entriesByCode = loadedEntries.groupBy { it.articleCode.trim().uppercase() }
        var migratedAny = false
        loadedArticles.forEach { art ->
            val key = art.code.trim().uppercase()
            if (entriesByCode[key].isNullOrEmpty() && art.initialStock > 0) {
                db.insertEntry(
                    StockEntry(
                        articleCode = key,
                        quantity = art.initialStock,
                        unitPriceFC = art.priceFC,
                        arrivalDate = art.arrivalDate.ifBlank { todayProvider() },
                        note = art.note.ifBlank { "Arrivage initial" },
                        createdAt = if (art.createdAt > 0L) art.createdAt else timeProvider()
                    )
                )
                migratedAny = true
            }
        }
        if (migratedAny) {
            loadedEntries = db.loadAllEntries()
        }

        _articles.value = loadedArticles
        _entries.value = loadedEntries
        _sales.value = db.loadAllSales()
        _taux.value = db.getTaux()
        _license.value = db.getLicense()
    }

    fun computeSummaries(
        articlesList: List<Article> = _articles.value,
        entriesList: List<StockEntry> = _entries.value,
        salesList: List<Sale> = _sales.value,
        tauxValue: Double = _taux.value
    ): List<ArticleStockSummary> {
        val safeTaux = if (tauxValue > 0.0) tauxValue else 2850.0
        val entriesByCode = entriesList.groupBy { it.articleCode.trim().uppercase() }
        val salesByCode = salesList.groupBy { it.articleCode.trim().uppercase() }

        return articlesList.map { article ->
            val key = article.code.trim().uppercase()
            val articleEntries = entriesByCode[key].orEmpty()
                .sortedWith(compareBy<StockEntry> { it.arrivalDate }.thenBy { it.id })
            val articleSales = salesByCode[key].orEmpty()

            val totalIn = if (articleEntries.isNotEmpty()) {
                articleEntries.sumOf { it.quantity }
            } else {
                article.initialStock
            }
            val totalSold = articleSales.sumOf { it.quantitySold }
            val remaining = (totalIn - totalSold).coerceAtLeast(0)
            val totalSalesFC = articleSales.sumOf { it.quantitySold * it.salePriceFC }
            val remainingValueFC = remaining * article.priceFC

            val arrivagesFormatted = if (articleEntries.isNotEmpty()) {
                articleEntries.joinToString(", ") { entry ->
                    "${Formatters.formatDateFullWithDay(entry.arrivalDate)} (+${entry.quantity} pcs)"
                }
            } else if (article.initialStock > 0) {
                "${Formatters.formatDateFullWithDay(article.arrivalDate)} (+${article.initialStock} pcs)"
            } else {
                "Aucun"
            }

            val latestEntryDate = articleEntries.maxByOrNull { it.arrivalDate }?.arrivalDate
                ?: article.arrivalDate

            // Carry-over stock from a previous weekly closure is tracked as a "Report" entry
            val carryOverStock = articleEntries
                .filter { it.note.startsWith("Report", ignoreCase = true) }
                .sumOf { it.quantity }

            ArticleStockSummary(
                code = article.code,
                description = article.description,
                arrivalDate = latestEntryDate,
                arrivalDateLabel = Formatters.formatDateFullWithDay(latestEntryDate),
                arrivagesFormatted = arrivagesFormatted,
                entries = articleEntries,
                initialStock = carryOverStock,
                totalIn = totalIn,
                totalSold = totalSold,
                remainingStock = remaining,
                unitPriceFC = article.priceFC,
                totalSalesFC = totalSalesFC,
                totalSalesUSD = totalSalesFC / safeTaux,
                remainingValueFC = remainingValueFC,
                remainingValueUSD = remainingValueFC / safeTaux,
                note = article.note
            )
        }
    }

    fun addOrRestockArticle(
        code: String,
        description: String,
        quantity: Int,
        priceFC: Double,
        arrivalDate: String = todayProvider(),
        note: String = ""
    ) {
        val normalizedCode = code.trim().uppercase()
        if (normalizedCode.isEmpty() || quantity <= 0 || priceFC <= 0.0) return
        val safeDate = arrivalDate.trim().ifBlank { todayProvider() }
        val now = timeProvider()
        val existing = _articles.value.firstOrNull { it.code.equals(normalizedCode, ignoreCase = true) }

        val updated = if (existing != null) {
            existing.copy(
                description = description.trim().ifEmpty { existing.description },
                initialStock = existing.initialStock + quantity,
                priceFC = priceFC,
                arrivalDate = safeDate,
                note = note.trim().ifEmpty { existing.note }
            )
        } else {
            Article(
                code = normalizedCode,
                description = description.trim().ifEmpty { "Article $normalizedCode" },
                initialStock = quantity,
                priceFC = priceFC,
                arrivalDate = safeDate,
                note = note.trim(),
                createdAt = now
            )
        }
        db.upsertArticle(updated)
        db.insertEntry(
            StockEntry(
                articleCode = normalizedCode,
                quantity = quantity,
                unitPriceFC = priceFC,
                arrivalDate = safeDate,
                note = note.trim(),
                createdAt = now
            )
        )
        reloadFromDb()
    }

    fun updateEntry(
        entryId: Long,
        newQuantity: Int,
        newPriceFC: Double,
        newArrivalDate: String,
        newNote: String
    ): Boolean {
        if (newQuantity <= 0 || newPriceFC <= 0.0) return false
        val existing = _entries.value.firstOrNull { it.id == entryId } ?: return false
        val safeDate = newArrivalDate.trim().ifBlank { existing.arrivalDate }
        db.updateEntry(
            existing.copy(
                quantity = newQuantity,
                unitPriceFC = newPriceFC,
                arrivalDate = safeDate,
                note = newNote.trim()
            )
        )
        syncArticleTotalsFromEntries(existing.articleCode, fallbackPrice = newPriceFC, fallbackDate = safeDate)
        reloadFromDb()
        return true
    }

    fun deleteEntry(entryId: Long): Boolean {
        val existing = _entries.value.firstOrNull { it.id == entryId } ?: return false
        val code = existing.articleCode
        db.deleteEntry(entryId)
        val remainingEntries = db.loadAllEntries().filter { it.articleCode.equals(code, ignoreCase = true) }
        val remainingSales = db.loadAllSales().filter { it.articleCode.equals(code, ignoreCase = true) }
        if (remainingEntries.isEmpty() && remainingSales.isEmpty()) {
            db.deleteArticle(code)
        } else {
            syncArticleTotalsFromEntries(code)
        }
        reloadFromDb()
        return true
    }

    private fun syncArticleTotalsFromEntries(
        articleCode: String,
        fallbackPrice: Double? = null,
        fallbackDate: String? = null
    ) {
        val key = articleCode.trim().uppercase()
        val article = db.loadAllArticles().firstOrNull { it.code.equals(key, ignoreCase = true) } ?: return
        val artEntries = db.loadAllEntries().filter { it.articleCode.equals(key, ignoreCase = true) }
        val newTotal = artEntries.sumOf { it.quantity }
        val latestEntry = artEntries.maxWithOrNull(compareBy<StockEntry> { it.arrivalDate }.thenBy { it.id })
        db.upsertArticle(
            article.copy(
                initialStock = newTotal,
                priceFC = latestEntry?.unitPriceFC ?: fallbackPrice ?: article.priceFC,
                arrivalDate = latestEntry?.arrivalDate ?: fallbackDate ?: article.arrivalDate
            )
        )
    }

    fun recordSale(
        code: String,
        quantity: Int,
        unitPriceFC: Double,
        saleDate: String = todayProvider(),
        note: String = ""
    ): Boolean {
        if (quantity <= 0 || unitPriceFC <= 0.0) return false
        val normalized = code.trim().uppercase()
        val summary = computeSummaries().firstOrNull { it.code.equals(normalized, ignoreCase = true) } ?: return false
        if (quantity > summary.remainingStock) return false
        db.insertSale(
            Sale(
                articleCode = normalized,
                quantitySold = quantity,
                salePriceFC = unitPriceFC,
                saleDate = saleDate.trim().ifBlank { todayProvider() },
                note = note.trim(),
                timestamp = timeProvider()
            )
        )
        reloadFromDb()
        return true
    }

    fun updateSale(
        saleId: Long,
        newQuantity: Int,
        newPriceFC: Double,
        newSaleDate: String,
        newNote: String
    ): Boolean {
        if (newQuantity <= 0 || newPriceFC <= 0.0) return false
        val existing = _sales.value.firstOrNull { it.id == saleId } ?: return false
        val summary = computeSummaries().firstOrNull { it.code.equals(existing.articleCode, ignoreCase = true) }
        val maxAllowed = (summary?.remainingStock ?: 0) + existing.quantitySold
        if (summary != null && newQuantity > maxAllowed) return false

        db.updateSale(
            existing.copy(
                quantitySold = newQuantity,
                salePriceFC = newPriceFC,
                saleDate = newSaleDate.trim().ifBlank { existing.saleDate },
                note = newNote.trim()
            )
        )
        reloadFromDb()
        return true
    }

    fun deleteSale(saleId: Long): Boolean {
        val exists = _sales.value.any { it.id == saleId }
        if (!exists) return false
        db.deleteSale(saleId)
        reloadFromDb()
        return true
    }

    fun deleteArticle(code: String) {
        val normalized = code.trim().uppercase()
        db.deleteEntriesForArticle(normalized)
        db.deleteArticle(normalized)
        reloadFromDb()
    }

    fun updateTaux(newTaux: Double) {
        if (newTaux <= 0.0) return
        db.saveTaux(newTaux)
        reloadFromDb()
    }

    fun updateLicenseOwner(ownerName: String) {
        val current = _license.value
        val updated = current.copy(
            ownerName = ownerName.trim().ifEmpty { current.ownerName },
            activatedAt = if (current.activatedAt == 0L) timeProvider() else current.activatedAt
        )
        db.saveLicense(updated)
        reloadFromDb()
    }

    fun resetWeeklyCycle() {
        val summaries = computeSummaries()
        val today = todayProvider()
        val now = timeProvider()
        summaries.forEach { summary ->
            val existing = _articles.value.firstOrNull { it.code.equals(summary.code, ignoreCase = true) }
            if (existing != null) {
                db.deleteEntriesForArticle(existing.code)
                val carryQty = summary.remainingStock
                db.upsertArticle(
                    existing.copy(
                        initialStock = carryQty,
                        arrivalDate = today
                    )
                )
                if (carryQty > 0) {
                    db.insertEntry(
                        StockEntry(
                            articleCode = existing.code,
                            quantity = carryQty,
                            unitPriceFC = existing.priceFC,
                            arrivalDate = today,
                            note = "Report clôture semaine précédente",
                            createdAt = now
                        )
                    )
                }
            }
        }
        db.resetWeeklySales()
        reloadFromDb()
    }

    fun clearAllData() {
        db.clearAll()
        reloadFromDb()
    }

    fun exportBackupJson(): String {
        val payload = BackupPayload(
            schemaVersion = BuildConfig.SCHEMA_VERSION,
            appVersion = BuildConfig.VERSION_NAME,
            exportedAt = timeProvider(),
            tauxChange = _taux.value,
            license = _license.value,
            articles = _articles.value,
            entries = _entries.value,
            sales = _sales.value
        )
        return json.encodeToString(BackupPayload.serializer(), payload)
    }

    fun importBackupJson(rawJson: String): Result<BackupPayload> {
        return try {
            val payload = json.decodeFromString(BackupPayload.serializer(), rawJson)
            if (payload.tauxChange <= 0.0) {
                return Result.failure(IllegalArgumentException("Taux invalide dans la sauvegarde"))
            }
            db.restoreBackup(payload)
            reloadFromDb()
            Result.success(payload)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
