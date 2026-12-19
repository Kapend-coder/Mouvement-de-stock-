package com.arsene.stockcaisse.ui.viewmodel

import com.arsene.stockcaisse.data.model.Article
import com.arsene.stockcaisse.data.model.ArticleStockSummary
import com.arsene.stockcaisse.data.model.LicenseInfo
import com.arsene.stockcaisse.data.model.Sale
import com.arsene.stockcaisse.data.model.StockEntry
import com.arsene.stockcaisse.data.model.WeekDaySummary
import com.arsene.stockcaisse.data.repository.StockRepository
import com.arsene.stockcaisse.platform.PlatformServices
import com.arsene.stockcaisse.utils.Formatters
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

enum class StockFilterMode { ALL, IN_STOCK, LOW, OUT }
enum class StockSortMode { CODE, STOCK_ASC, STOCK_DESC, VALUE_DESC, SALES_DESC }
enum class DashboardViewMode { EXCEL, CARDS }

data class StockUiState(
    val articles: List<Article> = emptyList(),
    val entries: List<StockEntry> = emptyList(),
    val sales: List<Sale> = emptyList(),
    val summaries: List<ArticleStockSummary> = emptyList(),
    val weekDays: List<WeekDaySummary> = emptyList(),
    val taux: Double = 2850.0,
    val license: LicenseInfo = LicenseInfo(),
    val totalInitialStock: Int = 0,
    val totalVendus: Int = 0,
    val totalResteStock: Int = 0,
    val totalVentesFC: Double = 0.0,
    val totalVentesUSD: Double = 0.0,
    val totalValeurResteFC: Double = 0.0,
    val totalValeurResteUSD: Double = 0.0,
    val stockAlertsCount: Int = 0,
    val outOfStockCount: Int = 0,
    val lowStockCount: Int = 0,
    val todayIso: String = "",
    val searchQuery: String = "",
    val filterMode: StockFilterMode = StockFilterMode.ALL,
    val sortMode: StockSortMode = StockSortMode.CODE,
    val viewMode: DashboardViewMode = DashboardViewMode.EXCEL,
    val selectedDayFilter: String? = null,
    val statusMessage: String? = null
)

class StockStateHolder(
    private val repository: StockRepository = StockRepository(
        db = PlatformServices.createDatabase(),
        todayProvider = { PlatformServices.todayIsoDate() },
        timeProvider = { PlatformServices.currentTimeMillis() }
    )
) {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)

    private val _searchQuery = MutableStateFlow("")
    private val _filterMode = MutableStateFlow(StockFilterMode.ALL)
    private val _sortMode = MutableStateFlow(StockSortMode.CODE)
    private val _viewMode = MutableStateFlow(DashboardViewMode.EXCEL)
    private val _selectedDayFilter = MutableStateFlow<String?>(null)
    private val _statusMessage = MutableStateFlow<String?>(null)

    private val baseDataFlow = combine(
        repository.articles,
        repository.entries,
        repository.sales,
        repository.taux,
        repository.license
    ) { articles, entries, sales, taux, license ->
        BaseData(articles, entries, sales, taux, license)
    }

    private val uiControlsFlow = combine(
        _searchQuery,
        _filterMode,
        _sortMode,
        _viewMode,
        _selectedDayFilter
    ) { search, filter, sort, view, day ->
        UiControls(search, filter, sort, view, day)
    }

    val uiState: StateFlow<StockUiState> = combine(
        baseDataFlow,
        uiControlsFlow,
        _statusMessage
    ) { data, controls, statusMsg ->
        val safeTaux = if (data.taux > 0) data.taux else 2850.0
        val today = PlatformServices.todayIsoDate()
        val summaries = repository.computeSummaries(data.articles, data.entries, data.sales, safeTaux)
        val weekTemplate = Formatters.getCurrentWeekMondayToSaturday(today)
        val weekDays = weekTemplate.map { day ->
            val daySales = data.sales.filter { it.saleDate == day.isoDate }
            val dayEntries = data.entries.filter { it.arrivalDate == day.isoDate }
            val totalFC = daySales.sumOf { it.quantitySold * it.salePriceFC }
            day.copy(
                piecesSold = daySales.sumOf { it.quantitySold },
                piecesIn = dayEntries.sumOf { it.quantity },
                totalFC = totalFC,
                totalUSD = totalFC / safeTaux
            )
        }
        val totalIn = summaries.sumOf { it.totalIn }
        val totalSold = summaries.sumOf { it.totalSold }
        val totalRemaining = summaries.sumOf { it.remainingStock }
        val totalSalesFC = summaries.sumOf { it.totalSalesFC }
        val totalRemainingFC = summaries.sumOf { it.remainingValueFC }
        val outCount = summaries.count { it.remainingStock == 0 }
        val lowCount = summaries.count { it.remainingStock in 1..2 }

        StockUiState(
            articles = data.articles,
            entries = data.entries,
            sales = data.sales,
            summaries = summaries,
            weekDays = weekDays,
            taux = safeTaux,
            license = data.license,
            totalInitialStock = totalIn,
            totalVendus = totalSold,
            totalResteStock = totalRemaining,
            totalVentesFC = totalSalesFC,
            totalVentesUSD = totalSalesFC / safeTaux,
            totalValeurResteFC = totalRemainingFC,
            totalValeurResteUSD = totalRemainingFC / safeTaux,
            stockAlertsCount = outCount + lowCount,
            outOfStockCount = outCount,
            lowStockCount = lowCount,
            todayIso = today,
            searchQuery = controls.search,
            filterMode = controls.filter,
            sortMode = controls.sort,
            viewMode = controls.view,
            selectedDayFilter = controls.dayFilter,
            statusMessage = statusMsg
        )
    }.stateIn(scope, SharingStarted.Eagerly, StockUiState())

    fun setSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun setFilterMode(mode: StockFilterMode) {
        _filterMode.value = mode
    }

    fun setSortMode(mode: StockSortMode) {
        _sortMode.value = mode
    }

    fun setViewMode(mode: DashboardViewMode) {
        _viewMode.value = mode
    }

    fun toggleDayFilter(isoDate: String?) {
        _selectedDayFilter.value = if (_selectedDayFilter.value == isoDate) null else isoDate
    }

    fun clearStatusMessage() {
        _statusMessage.value = null
    }

    fun updateTaux(newTauxText: String) {
        val parsed = newTauxText.replace(" ", "").replace(",", ".").toDoubleOrNull()
        if (parsed == null || parsed <= 0) {
            _statusMessage.value = "Taux de change invalide."
            return
        }
        repository.updateTaux(parsed)
        _statusMessage.value = "Taux mis à jour : 1 $ = ${Formatters.formatFC(parsed)}"
    }

    fun updateLicenseOwner(ownerName: String) {
        if (ownerName.isBlank()) return
        repository.updateLicenseOwner(ownerName)
        _statusMessage.value = "Profil licence enregistré pour : ${ownerName.trim()}"
    }

    fun addOrRestockArticle(
        code: String,
        description: String,
        quantityText: String,
        priceFCText: String,
        arrivalDate: String,
        note: String
    ): Boolean {
        val qty = quantityText.trim().toIntOrNull()
        val price = priceFCText.replace(" ", "").replace(",", ".").toDoubleOrNull()
        if (code.isBlank() || qty == null || qty <= 0 || price == null || price <= 0) {
            _statusMessage.value = "Veuillez remplir un code, une quantité (>0) et un prix FC (>0)."
            return false
        }
        val safeDate = arrivalDate.trim().ifBlank { PlatformServices.todayIsoDate() }
        repository.addOrRestockArticle(code, description, qty, price, safeDate, note)
        _statusMessage.value = "Arrivage enregistré : ${code.trim().uppercase()} (+$qty pcs le ${Formatters.formatDateFullWithDay(safeDate)})."
        return true
    }

    fun updateEntry(
        entryId: Long,
        qtyText: String,
        priceText: String,
        dateIso: String,
        note: String
    ): Boolean {
        val qty = qtyText.trim().toIntOrNull()
        val price = priceText.replace(" ", "").replace(",", ".").toDoubleOrNull()
        if (qty == null || qty <= 0 || price == null || price <= 0) {
            _statusMessage.value = "Quantité ou prix d'arrivage invalide."
            return false
        }
        val ok = repository.updateEntry(entryId, qty, price, dateIso, note)
        _statusMessage.value = if (ok) "Arrivage mis à jour." else "Impossible de modifier cet arrivage."
        return ok
    }

    fun deleteEntry(entryId: Long) {
        val ok = repository.deleteEntry(entryId)
        _statusMessage.value = if (ok) "Arrivage supprimé." else "Arrivage introuvable."
    }

    fun sellOne(summary: ArticleStockSummary) {
        if (summary.remainingStock <= 0) {
            _statusMessage.value = "Stock épuisé pour ${summary.code}."
            return
        }
        val ok = repository.recordSale(summary.code, 1, summary.unitPriceFC)
        if (ok) {
            _statusMessage.value = "-1 vente enregistrée : ${summary.code} (${Formatters.formatFC(summary.unitPriceFC)})"
        }
    }

    fun sellCustom(
        code: String,
        quantityText: String,
        customPriceText: String,
        saleDate: String,
        note: String
    ): Boolean {
        val qty = quantityText.trim().toIntOrNull()
        val price = customPriceText.replace(" ", "").replace(",", ".").toDoubleOrNull()
        if (code.isBlank() || qty == null || qty <= 0 || price == null || price <= 0) {
            _statusMessage.value = "Code, quantité ou prix invalide."
            return false
        }
        val normalized = code.trim().uppercase()
        val summary = uiState.value.summaries.firstOrNull { it.code.equals(normalized, ignoreCase = true) }
        if (summary == null) {
            _statusMessage.value = "Code article introuvable."
            return false
        }
        if (qty > summary.remainingStock) {
            _statusMessage.value = "Stock insuffisant : seulement ${summary.remainingStock} pcs disponibles."
            return false
        }
        val safeDate = saleDate.trim().ifBlank { PlatformServices.todayIsoDate() }
        val ok = repository.recordSale(normalized, qty, price, safeDate, note)
        if (ok) {
            _statusMessage.value = "Vente enregistrée : $qty × $normalized (${Formatters.formatFC(qty * price)})"
        }
        return ok
    }

    fun updateSale(
        saleId: Long,
        qtyText: String,
        priceText: String,
        dateIso: String,
        note: String
    ): Boolean {
        val qty = qtyText.trim().toIntOrNull()
        val price = priceText.replace(" ", "").replace(",", ".").toDoubleOrNull()
        if (qty == null || qty <= 0 || price == null || price <= 0) {
            _statusMessage.value = "Quantité ou prix de vente invalide."
            return false
        }
        val ok = repository.updateSale(saleId, qty, price, dateIso, note)
        _statusMessage.value = if (ok) "Vente mise à jour." else "Quantité supérieure au stock disponible."
        return ok
    }

    fun deleteSale(saleId: Long) {
        val ok = repository.deleteSale(saleId)
        _statusMessage.value = if (ok) "Vente supprimée et stock recrédité." else "Vente introuvable."
    }

    fun deleteArticle(code: String) {
        repository.deleteArticle(code)
        _statusMessage.value = "Article $code et son historique supprimés."
    }

    fun resetWeeklyCycle() {
        repository.resetWeeklyCycle()
        _statusMessage.value = "Nouvelle semaine démarrée : le reste en stock a été reporté."
    }

    fun clearAllData() {
        repository.clearAllData()
        _statusMessage.value = "Toutes les données locales ont été vidées."
    }

    fun exportPdf(reportDateIso: String = uiState.value.todayIso) {
        val s = uiState.value
        val date = reportDateIso.trim().ifBlank { s.todayIso }
        scope.launch {
            val res = PlatformServices.exportPdfReport(s.articles, s.sales, s.summaries, s.taux, date)
            _statusMessage.value = res.message
        }
    }

    fun exportExcel(reportDateIso: String = uiState.value.todayIso) {
        val s = uiState.value
        val date = reportDateIso.trim().ifBlank { s.todayIso }
        scope.launch {
            val res = PlatformServices.exportExcelReport(s.articles, s.sales, s.summaries, s.taux, date)
            _statusMessage.value = res.message
        }
    }

    fun buildWhatsAppSummaryText(reportDateIso: String = uiState.value.todayIso): String {
        val s = uiState.value
        val date = reportDateIso.trim().ifBlank { s.todayIso }
        val sb = StringBuilder()
        sb.appendLine("*BILAN STOCK & CAISSE PRO • LUBUMBASHI*")
        sb.appendLine("Date : ${Formatters.formatDateFullWithDay(date)}")
        sb.appendLine("Taux : 1 $ = ${Formatters.formatFC(s.taux)}")
        sb.appendLine("----------------------------")
        sb.appendLine("*SUIVI DU LUNDI AU SAMEDI :*")
        s.weekDays.forEach { d ->
            val mark = if (d.isSaturday) " (Clôture)" else ""
            sb.appendLine("- ${d.dayName} ${d.fullDateFr}$mark : ${d.piecesSold} pcs | ${Formatters.formatFC(d.totalFC)}")
        }
        sb.appendLine("----------------------------")
        sb.appendLine("Total vendus : ${s.totalVendus} pcs")
        sb.appendLine("Total caisse : ${Formatters.formatFC(s.totalVentesFC)} (~${Formatters.formatUSD(s.totalVentesUSD)})")
        sb.appendLine("Stock restant : ${s.totalResteStock} pcs (${Formatters.formatFC(s.totalValeurResteFC)} / ${Formatters.formatUSD(s.totalValeurResteUSD)})")
        sb.appendLine("----------------------------")
        sb.appendLine("Conçu par Arsène KAPEND A KALEND • 100% Hors-Ligne")
        return sb.toString()
    }

    fun shareWhatsApp(reportDateIso: String = uiState.value.todayIso) {
        val text = buildWhatsAppSummaryText(reportDateIso)
        scope.launch {
            val res = PlatformServices.shareWhatsAppSummary(text)
            _statusMessage.value = res.message
        }
    }

    fun exportBackupJson() {
        scope.launch {
            val json = repository.exportBackupJson()
            val fileName = "Sauvegarde_StockCaisse_${PlatformServices.todayIsoDate()}.json"
            val res = PlatformServices.exportBackupJsonFile(json, fileName)
            _statusMessage.value = res.message
        }
    }

    fun importBackupJson() {
        scope.launch {
            val fileResult = PlatformServices.importBackupJsonFile()
            fileResult.fold(
                onSuccess = { raw -> importBackupJsonRaw(raw) },
                onFailure = { err -> _statusMessage.value = err.message ?: "Restauration annulée." }
            )
        }
    }

    fun importBackupJsonRaw(rawJson: String) {
        val restored = repository.importBackupJson(rawJson)
        restored.fold(
            onSuccess = { payload ->
                _statusMessage.value = "Restauration réussie : ${payload.articles.size} codes, ${payload.sales.size} ventes et licence restaurés."
            },
            onFailure = { err ->
                _statusMessage.value = "JSON invalide : ${err.message}"
            }
        )
    }

    private data class BaseData(
        val articles: List<Article>,
        val entries: List<StockEntry>,
        val sales: List<Sale>,
        val taux: Double,
        val license: LicenseInfo
    )

    private data class UiControls(
        val search: String,
        val filter: StockFilterMode,
        val sort: StockSortMode,
        val view: DashboardViewMode,
        val dayFilter: String?
    )
}
