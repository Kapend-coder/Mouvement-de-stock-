package com.arsene.stockcaisse.data.model

import com.arsene.stockcaisse.BuildConfig
import kotlinx.serialization.Serializable

@Serializable
data class Article(
    val code: String,
    val description: String,
    val initialStock: Int,
    val priceFC: Double,
    val arrivalDate: String,
    val note: String = "",
    val createdAt: Long = 0L
)

@Serializable
data class StockEntry(
    val id: Long = 0L,
    val articleCode: String,
    val quantity: Int,
    val unitPriceFC: Double,
    val arrivalDate: String,
    val note: String = "",
    val createdAt: Long = 0L
)

@Serializable
data class Sale(
    val id: Long = 0L,
    val articleCode: String,
    val quantitySold: Int,
    val salePriceFC: Double,
    val saleDate: String,
    val note: String = "",
    val timestamp: Long = 0L
)

data class ArticleStockSummary(
    val code: String,
    val description: String,
    val arrivalDate: String,
    val arrivalDateLabel: String,
    val arrivagesFormatted: String,
    val entries: List<StockEntry> = emptyList(),
    val initialStock: Int,
    val totalIn: Int,
    val totalSold: Int,
    val remainingStock: Int,
    val unitPriceFC: Double,
    val totalSalesFC: Double,
    val totalSalesUSD: Double,
    val remainingValueFC: Double,
    val remainingValueUSD: Double,
    val note: String
)

@Serializable
data class LicenseInfo(
    val ownerName: String = "Entrepreneur Lubumbashi",
    val licenseKey: String = "PRO-OFFLINE-LUBUMBASHI",
    val edition: String = "Édition Multiplateforme (Android & Windows)",
    val activatedAt: Long = 0L,
    val isActive: Boolean = true
)

@Serializable
data class BackupPayload(
    val schemaVersion: Int = BuildConfig.SCHEMA_VERSION,
    val appVersion: String = BuildConfig.VERSION_NAME,
    val exportedAt: Long,
    val tauxChange: Double,
    val license: LicenseInfo = LicenseInfo(),
    val articles: List<Article>,
    val entries: List<StockEntry> = emptyList(),
    val sales: List<Sale>
)

data class WeekDaySummary(
    val dayName: String,
    val isoDate: String,
    val fullDateFr: String,
    val isSaturday: Boolean,
    val isToday: Boolean,
    val piecesSold: Int,
    val piecesIn: Int = 0,
    val totalFC: Double,
    val totalUSD: Double = 0.0
)

data class ActionResult(
    val success: Boolean,
    val message: String,
    val filePath: String? = null
)
