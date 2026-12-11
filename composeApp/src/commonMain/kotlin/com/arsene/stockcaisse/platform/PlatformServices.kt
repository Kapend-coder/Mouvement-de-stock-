package com.arsene.stockcaisse.platform

import com.arsene.stockcaisse.data.local.LocalDatabase
import com.arsene.stockcaisse.data.model.ActionResult
import com.arsene.stockcaisse.data.model.Article
import com.arsene.stockcaisse.data.model.ArticleStockSummary
import com.arsene.stockcaisse.data.model.Sale

expect object PlatformServices {
    fun todayIsoDate(): String
    fun currentTimeMillis(): Long
    fun createDatabase(): LocalDatabase

    suspend fun exportPdfReport(
        articles: List<Article>,
        sales: List<Sale>,
        summaries: List<ArticleStockSummary>,
        taux: Double,
        reportDateIso: String
    ): ActionResult

    suspend fun exportExcelReport(
        articles: List<Article>,
        sales: List<Sale>,
        summaries: List<ArticleStockSummary>,
        taux: Double,
        reportDateIso: String
    ): ActionResult

    suspend fun shareWhatsAppSummary(summaryText: String): ActionResult
    suspend fun exportBackupJsonFile(jsonContent: String, suggestedFileName: String): ActionResult
    suspend fun importBackupJsonFile(): Result<String>
}
