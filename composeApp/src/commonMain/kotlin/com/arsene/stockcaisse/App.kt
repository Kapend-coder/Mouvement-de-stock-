package com.arsene.stockcaisse

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddBox
import androidx.compose.material.icons.filled.Assessment
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Dashboard
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Info
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.arsene.stockcaisse.data.model.ArticleStockSummary
import com.arsene.stockcaisse.data.model.Sale
import com.arsene.stockcaisse.data.model.StockEntry
import com.arsene.stockcaisse.ui.components.CodeHistoryModal
import com.arsene.stockcaisse.ui.components.ConfirmDeleteModal
import com.arsene.stockcaisse.ui.components.EditEntryModal
import com.arsene.stockcaisse.ui.components.EditSaleModal
import com.arsene.stockcaisse.ui.screens.AboutScreen
import com.arsene.stockcaisse.ui.screens.AddEntryScreen
import com.arsene.stockcaisse.ui.screens.ClotureScreen
import com.arsene.stockcaisse.ui.screens.DashboardScreen
import com.arsene.stockcaisse.ui.theme.AmberGold
import com.arsene.stockcaisse.ui.theme.CrimsonRed
import com.arsene.stockcaisse.ui.theme.RoyalBlueDark
import com.arsene.stockcaisse.ui.theme.SlateBg
import com.arsene.stockcaisse.ui.theme.StockCaisseTheme
import com.arsene.stockcaisse.ui.viewmodel.StockStateHolder
import com.arsene.stockcaisse.utils.Formatters

private enum class AppTab(val label: String, val icon: ImageVector) {
    DASHBOARD("Tableau de bord", Icons.Default.Dashboard),
    ENTRY("Entrée Stock", Icons.Default.AddBox),
    CLOTURE("Clôture", Icons.Default.Assessment),
    ABOUT("À Propos", Icons.Default.Info)
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun App(stateHolder: StockStateHolder = remember { StockStateHolder() }) {
    val uiState by stateHolder.uiState.collectAsState()
    var activeTab by remember { mutableStateOf(AppTab.DASHBOARD) }
    val snackbarHostState = remember { SnackbarHostState() }

    // Inline Header Exchange Rate Editor
    var editingTaux by remember { mutableStateOf(false) }
    var tauxDraft by remember { mutableStateOf("") }

    // Cross-screen navigation prefill
    var prefillEntryCode by remember { mutableStateOf<String?>(null) }

    // Global History & Edit/Delete Modals
    var historyCode by remember { mutableStateOf<String?>(null) }
    var editingEntry by remember { mutableStateOf<StockEntry?>(null) }
    var deletingEntry by remember { mutableStateOf<StockEntry?>(null) }
    var editingSale by remember { mutableStateOf<Sale?>(null) }
    var deletingSale by remember { mutableStateOf<Sale?>(null) }

    LaunchedEffect(uiState.statusMessage) {
        val msg = uiState.statusMessage
        if (!msg.isNullOrBlank()) {
            snackbarHostState.showSnackbar(msg)
            stateHolder.clearStatusMessage()
        }
    }

    StockCaisseTheme {
        Scaffold(
            containerColor = SlateBg,
            snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
            topBar = {
                TopAppBar(
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = RoyalBlueDark,
                        titleContentColor = Color.White
                    ),
                    title = {
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(end = 6.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "MOUVEMENT DE STOCK BOUTIQUE PRO",
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 13.5.sp,
                                    maxLines = 1
                                )
                                Text(
                                    text = "Édition Lubumbashi • 100% Hors-Ligne",
                                    color = Color(0xFFCBD5E1),
                                    fontSize = 10.5.sp,
                                    maxLines = 1
                                )
                            }
                            Spacer(modifier = Modifier.width(6.dp))
                            if (editingTaux) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier
                                        .background(Color.White.copy(alpha = 0.14f), RoundedCornerShape(8.dp))
                                        .padding(horizontal = 6.dp, vertical = 2.dp)
                                ) {
                                    OutlinedTextField(
                                        value = tauxDraft,
                                        onValueChange = { tauxDraft = it },
                                        singleLine = true,
                                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                        colors = OutlinedTextFieldDefaults.colors(
                                            focusedTextColor = Color.White,
                                            unfocusedTextColor = Color.White,
                                            focusedBorderColor = AmberGold,
                                            unfocusedBorderColor = Color(0xFF94A3B8)
                                        ),
                                        modifier = Modifier.width(86.dp).height(46.dp)
                                    )
                                    IconButton(
                                        onClick = {
                                            stateHolder.updateTaux(tauxDraft)
                                            editingTaux = false
                                        },
                                        modifier = Modifier.size(32.dp)
                                    ) {
                                        Icon(Icons.Default.Check, contentDescription = "Valider taux", tint = AmberGold, modifier = Modifier.size(18.dp))
                                    }
                                }
                            } else {
                                Surface(
                                    color = Color.White.copy(alpha = 0.12f),
                                    shape = RoundedCornerShape(8.dp),
                                    border = BorderStroke(1.dp, AmberGold.copy(alpha = 0.7f)),
                                    modifier = Modifier.clickable {
                                        tauxDraft = uiState.taux.toLong().toString()
                                        editingTaux = true
                                    }
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                                    ) {
                                        Column(horizontalAlignment = Alignment.End) {
                                            Text("TAUX DU JOUR", fontSize = 8.sp, color = AmberGold, fontWeight = FontWeight.ExtraBold)
                                            Text("1$ = ${Formatters.formatFC(uiState.taux)}", fontSize = 11.sp, color = Color.White, fontWeight = FontWeight.ExtraBold)
                                        }
                                        Icon(Icons.Default.Edit, contentDescription = "Modifier le taux", tint = AmberGold, modifier = Modifier.size(14.dp))
                                    }
                                }
                            }
                        }
                    }
                )
            },
            bottomBar = {
                NavigationBar(containerColor = Color.White) {
                    AppTab.entries.forEach { tab ->
                        NavigationBarItem(
                            selected = activeTab == tab,
                            onClick = { activeTab = tab },
                            icon = {
                                if (tab == AppTab.DASHBOARD && uiState.stockAlertsCount > 0) {
                                    BadgedBox(
                                        badge = {
                                            Badge(containerColor = CrimsonRed, contentColor = Color.White) {
                                                Text(uiState.stockAlertsCount.toString(), fontSize = 9.sp, fontWeight = FontWeight.Bold)
                                            }
                                        }
                                    ) {
                                        Icon(tab.icon, contentDescription = tab.label)
                                    }
                                } else {
                                    Icon(tab.icon, contentDescription = tab.label)
                                }
                            },
                            label = { Text(tab.label, fontSize = 10.5.sp, fontWeight = FontWeight.SemiBold, maxLines = 1) }
                        )
                    }
                }
            }
        ) { innerPadding ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                when (activeTab) {
                    AppTab.DASHBOARD -> DashboardScreen(
                        uiState = uiState,
                        onSearchChange = stateHolder::setSearchQuery,
                        onFilterModeChange = stateHolder::setFilterMode,
                        onSortModeChange = stateHolder::setSortMode,
                        onViewModeChange = stateHolder::setViewMode,
                        onToggleDayFilter = stateHolder::toggleDayFilter,
                        onSellOne = stateHolder::sellOne,
                        onSellCustom = stateHolder::sellCustom,
                        onDeleteArticle = stateHolder::deleteArticle,
                        onOpenHistory = { summary: ArticleStockSummary -> historyCode = summary.code },
                        onOpenAddEntry = { code ->
                            prefillEntryCode = code
                            activeTab = AppTab.ENTRY
                        },
                        onExportExcel = { stateHolder.exportExcel() }
                    )
                    AppTab.ENTRY -> AddEntryScreen(
                        uiState = uiState,
                        prefillCode = prefillEntryCode,
                        onPrefillConsumed = { prefillEntryCode = null },
                        onAddOrRestock = stateHolder::addOrRestockArticle,
                        onRecordSale = stateHolder::sellCustom,
                        onUpdateEntry = stateHolder::updateEntry,
                        onDeleteEntry = stateHolder::deleteEntry,
                        onUpdateSale = stateHolder::updateSale,
                        onDeleteSale = stateHolder::deleteSale,
                        onExportExcel = { stateHolder.exportExcel() }
                    )
                    AppTab.CLOTURE -> ClotureScreen(
                        uiState = uiState,
                        onExportPdf = stateHolder::exportPdf,
                        onExportExcel = stateHolder::exportExcel,
                        onShareWhatsApp = stateHolder::shareWhatsApp,
                        onResetWeek = stateHolder::resetWeeklyCycle,
                        onClearAllData = stateHolder::clearAllData,
                        onExportBackupJson = stateHolder::exportBackupJson,
                        onImportBackupJson = stateHolder::importBackupJson,
                        onPasteBackupJson = stateHolder::importBackupJsonRaw
                    )
                    AppTab.ABOUT -> AboutScreen(
                        uiState = uiState,
                        onSaveLicenseOwner = stateHolder::updateLicenseOwner,
                        onExportBackupJson = stateHolder::exportBackupJson,
                        onImportBackupJson = stateHolder::importBackupJson
                    )
                }
            }
        }
    }

    // Global CodeHistoryModal + Edit/Delete dialogs launched from Dashboard
    historyCode?.let { code ->
        val summary = uiState.summaries.firstOrNull { it.code.equals(code, ignoreCase = true) }
        if (summary != null) {
            val salesForCode = uiState.sales.filter { it.articleCode.equals(code, ignoreCase = true) }
            CodeHistoryModal(
                summary = summary,
                salesForCode = salesForCode,
                taux = uiState.taux,
                onDismiss = { historyCode = null },
                onEditEntry = { entry -> editingEntry = entry },
                onDeleteEntry = { entry -> deletingEntry = entry },
                onEditSale = { sale -> editingSale = sale },
                onDeleteSale = { sale -> deletingSale = sale }
            )
        } else {
            historyCode = null
        }
    }
    editingEntry?.let { e ->
        EditEntryModal(
            entry = e,
            taux = uiState.taux,
            todayIso = uiState.todayIso,
            onDismiss = { editingEntry = null },
            onConfirm = stateHolder::updateEntry
        )
    }
    deletingEntry?.let { e ->
        ConfirmDeleteModal(
            title = "Supprimer cet arrivage ?",
            message = "Arrivage ${e.articleCode} (+${e.quantity} pcs le ${Formatters.formatDateFullWithDay(e.arrivalDate)}).",
            onDismiss = { deletingEntry = null },
            onConfirm = { stateHolder.deleteEntry(e.id) }
        )
    }
    editingSale?.let { s ->
        val summary = uiState.summaries.firstOrNull { it.code.equals(s.articleCode, ignoreCase = true) }
        val maxQty = (summary?.remainingStock ?: 0) + s.quantitySold
        EditSaleModal(
            sale = s,
            maxAllowedQty = maxQty,
            taux = uiState.taux,
            todayIso = uiState.todayIso,
            onDismiss = { editingSale = null },
            onConfirm = stateHolder::updateSale
        )
    }
    deletingSale?.let { s ->
        ConfirmDeleteModal(
            title = "Supprimer cette vente ?",
            message = "Vente ${s.articleCode} (-${s.quantitySold} pcs le ${Formatters.formatDateFullWithDay(s.saleDate)}). Le stock sera recrédité.",
            onDismiss = { deletingSale = null },
            onConfirm = { stateHolder.deleteSale(s.id) }
        )
    }
}
