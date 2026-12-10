package com.arsene.stockcaisse.data.repository

import com.arsene.stockcaisse.data.local.StockDao
import com.arsene.stockcaisse.data.model.Article
import com.arsene.stockcaisse.data.model.ArticleStockSummary
import com.arsene.stockcaisse.data.model.Sale
import com.arsene.stockcaisse.data.preferences.SettingsDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine

class StockRepository(
    private val stockDao: StockDao,
    private val settingsDataStore: SettingsDataStore
) {

    val articlesFlow: Flow<List<Article>> = stockDao.getAllArticlesFlow()
    val salesFlow: Flow<List<Sale>> = stockDao.getAllSalesFlow()
    val tauxFlow: Flow<Double> = settingsDataStore.tauxFlow

    /**
     * Flow combiné produisant les résumés de stock complets pour chaque article
     */
    val stockSummariesFlow: Flow<List<ArticleStockSummary>> =
        combine(articlesFlow, salesFlow) { articles, sales ->
            val salesByCode = sales.groupBy { it.articleCode }

            articles.map { article ->
                val articleSales = salesByCode[article.code] ?: emptyList()
                val totalSold = articleSales.sumOf { it.quantitySold }
                val remainingStock = (article.initialStock - totalSold).coerceAtLeast(0)
                val totalSalesFC = articleSales.sumOf { it.quantitySold * it.salePriceFC }
                val remainingValueFC = remainingStock * article.priceFC

                ArticleStockSummary(
                    code = article.code,
                    description = article.description,
                    initialStock = article.initialStock,
                    totalSold = totalSold,
                    remainingStock = remainingStock,
                    unitPriceFC = article.priceFC,
                    totalSalesFC = totalSalesFC,
                    remainingValueFC = remainingValueFC
                )
            }
        }

    suspend fun insertArticle(article: Article) = stockDao.insertArticle(article)
    suspend fun updateArticle(article: Article) = stockDao.updateArticle(article)
    suspend fun deleteArticle(code: String) = stockDao.deleteArticleByCode(code)

    suspend fun recordSale(code: String, quantity: Int, unitPriceFC: Double) {
        val sale = Sale(
            articleCode = code,
            quantitySold = quantity,
            salePriceFC = unitPriceFC
        )
        stockDao.insertSale(sale)
    }

    suspend fun resetWeeklyCycle() {
        stockDao.resetWeeklyCycle()
    }

    suspend fun clearAllData() {
        stockDao.clearAllData()
    }

    suspend fun updateTaux(newTaux: Double) {
        settingsDataStore.saveTaux(newTaux)
    }
}
