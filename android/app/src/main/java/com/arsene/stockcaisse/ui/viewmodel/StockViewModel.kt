package com.arsene.stockcaisse.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.arsene.stockcaisse.data.local.AppDatabase
import com.arsene.stockcaisse.data.model.Article
import com.arsene.stockcaisse.data.model.ArticleStockSummary
import com.arsene.stockcaisse.data.preferences.SettingsDataStore
import com.arsene.stockcaisse.data.repository.StockRepository
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.text.NumberFormat
import java.util.Locale

data class StockUiState(
    val summaries: List<ArticleStockSummary> = emptyList(),
    val taux: Double = 2850.0,
    val totalInitialStock: Int = 0,
    val totalSold: Int = 0,
    val totalRemainingStock: Int = 0,
    val grandTotalSalesFC: Double = 0.0,
    val grandTotalSalesUSD: Double = 0.0,
    val grandTotalRemainingFC: Double = 0.0,
    val grandTotalRemainingUSD: Double = 0.0
)

class StockViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: StockRepository

    init {
        val database = AppDatabase.getDatabase(application)
        val settings = SettingsDataStore(application)
        repository = StockRepository(database.stockDao(), settings)
    }

    val uiState: StateFlow<StockUiState> = combine(
        repository.stockSummariesFlow,
        repository.tauxFlow
    ) { summaries, taux ->
        val totalInitial = summaries.sumOf { it.initialStock }
        val totalSold = summaries.sumOf { it.totalSold }
        val totalRemaining = summaries.sumOf { it.remainingStock }
        val salesFC = summaries.sumOf { it.totalSalesFC }
        val salesUSD = if (taux > 0) salesFC / taux else 0.0
        val remainingFC = summaries.sumOf { it.remainingValueFC }
        val remainingUSD = if (taux > 0) remainingFC / taux else 0.0

        StockUiState(
            summaries = summaries,
            taux = taux,
            totalInitialStock = totalInitial,
            totalSold = totalSold,
            totalRemainingStock = totalRemaining,
            grandTotalSalesFC = salesFC,
            grandTotalSalesUSD = salesUSD,
            grandTotalRemainingFC = remainingFC,
            grandTotalRemainingUSD = remainingUSD
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = StockUiState()
    )

    fun addArticle(code: String, description: String, quantity: Int, priceFC: Double) {
        viewModelScope.launch {
            val article = Article(
                code = code.trim().uppercase(),
                description = description.trim(),
                initialStock = quantity,
                priceFC = priceFC
            )
            repository.insertArticle(article)
        }
    }

    fun quickSaleOne(code: String, unitPriceFC: Double) {
        viewModelScope.launch {
            repository.recordSale(code, 1, unitPriceFC)
        }
    }

    fun recordCustomSale(code: String, quantity: Int, unitPriceFC: Double) {
        if (quantity <= 0) return
        viewModelScope.launch {
            repository.recordSale(code, quantity, unitPriceFC)
        }
    }

    fun deleteArticle(code: String) {
        viewModelScope.launch {
            repository.deleteArticle(code)
        }
    }

    fun updateTaux(newTaux: Double) {
        viewModelScope.launch {
            repository.updateTaux(newTaux)
        }
    }

    fun resetWeeklyCycle() {
        viewModelScope.launch {
            repository.resetWeeklyCycle()
        }
    }

    fun clearAllData() {
        viewModelScope.launch {
            repository.clearAllData()
        }
    }

    // Helper formatting methods
    fun formatFC(amount: Double): String {
        val formatter = NumberFormat.getInstance(Locale.FRANCE)
        return "${formatter.format(amount)} FC"
    }

    fun formatUSD(amount: Double): String {
        val formatter = NumberFormat.getInstance(Locale.FRANCE)
        formatter.maximumFractionDigits = 2
        formatter.minimumFractionDigits = 2
        return "${formatter.format(amount)} $"
    }
}
