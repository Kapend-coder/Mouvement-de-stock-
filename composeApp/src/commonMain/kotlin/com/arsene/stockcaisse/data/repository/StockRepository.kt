package com.arsene.stockcaisse.data.repository

import com.arsene.stockcaisse.BuildConfig
import com.arsene.stockcaisse.data.local.LocalDatabase
import com.arsene.stockcaisse.data.model.Article
import com.arsene.stockcaisse.data.model.ArticleStockSummary
import com.arsene.stockcaisse.data.model.BackupPayload
import com.arsene.stockcaisse.data.model.LicenseInfo
import com.arsene.stockcaisse.data.model.Sale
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
        _articles.value = db.loadAllArticles()
        _sales.value = db.loadAllSales()
        _taux.value = db.getTaux()
        _license.value = db.getLicense()
    }

    fun computeSummaries(
        articlesList: List<Article> = _articles.value,
        salesList: List<Sale> = _sales.value
    ): List<ArticleStockSummary> {
        val salesByCode = salesList.groupBy { it.articleCode.trim().uppercase() }
        return articlesList.map { article ->
            val key = article.code.trim().uppercase()
            val articleSales = salesByCode[key].orEmpty()
            val totalSold = articleSales.sumOf { it.quantitySold }
            val remaining = (article.initialStock - totalSold).coerceAtLeast(0)
            val totalSalesFC = articleSales.sumOf { it.quantitySold * it.salePriceFC }
            val remainingValueFC = remaining * article.priceFC
            ArticleStockSummary(
                code = article.code,
                description = article.description,
                arrivalDate = article.arrivalDate,
                arrivalDateLabel = Formatters.formatDateFullWithDay(article.arrivalDate),
                initialStock = article.initialStock,
                totalSold = totalSold,
                remainingStock = remaining,
                unitPriceFC = article.priceFC,
                totalSalesFC = totalSalesFC,
                remainingValueFC = remainingValueFC,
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
        val existing = _articles.value.firstOrNull { it.code.equals(normalizedCode, ignoreCase = true) }
        val updated = if (existing != null) {
            existing.copy(
                description = description.trim().ifEmpty { existing.description },
                initialStock = existing.initialStock + quantity,
                priceFC = priceFC,
                arrivalDate = arrivalDate,
                note = note.trim().ifEmpty { existing.note }
            )
        } else {
            Article(
                code = normalizedCode,
                description = description.trim().ifEmpty { "Article $normalizedCode" },
                initialStock = quantity,
                priceFC = priceFC,
                arrivalDate = arrivalDate,
                note = note.trim(),
                createdAt = timeProvider()
            )
        }
        db.upsertArticle(updated)
        reloadFromDb()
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
                saleDate = saleDate,
                note = note.trim(),
                timestamp = timeProvider()
            )
        )
        reloadFromDb()
        return true
    }

    fun deleteArticle(code: String) {
        db.deleteArticle(code.trim().uppercase())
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
        summaries.forEach { summary ->
            val existing = _articles.value.firstOrNull { it.code == summary.code }
            if (existing != null) {
                db.upsertArticle(existing.copy(initialStock = summary.remainingStock))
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
