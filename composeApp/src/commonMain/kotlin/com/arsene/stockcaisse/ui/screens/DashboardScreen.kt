package com.arsene.stockcaisse.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AddBox
import androidx.compose.material.icons.filled.AddShoppingCart
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Sort
import androidx.compose.material.icons.filled.TableChart
import androidx.compose.material.icons.filled.TableRows
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.arsene.stockcaisse.data.model.ArticleStockSummary
import com.arsene.stockcaisse.ui.components.ConfirmDeleteModal
import com.arsene.stockcaisse.ui.components.QuickSaleDialog
import com.arsene.stockcaisse.ui.theme.AmberGold
import com.arsene.stockcaisse.ui.theme.AmberSoft
import com.arsene.stockcaisse.ui.theme.CrimsonRed
import com.arsene.stockcaisse.ui.theme.CrimsonSoft
import com.arsene.stockcaisse.ui.theme.EmeraldGreen
import com.arsene.stockcaisse.ui.theme.EmeraldSoft
import com.arsene.stockcaisse.ui.theme.RoyalBlue
import com.arsene.stockcaisse.ui.theme.RoyalBlueDark
import com.arsene.stockcaisse.ui.theme.RoyalBlueSoft
import com.arsene.stockcaisse.ui.theme.SlateBorder
import com.arsene.stockcaisse.ui.theme.SlateInk
import com.arsene.stockcaisse.ui.theme.SlateMuted
import com.arsene.stockcaisse.ui.viewmodel.DashboardViewMode
import com.arsene.stockcaisse.ui.viewmodel.StockFilterMode
import com.arsene.stockcaisse.ui.viewmodel.StockSortMode
import com.arsene.stockcaisse.ui.viewmodel.StockUiState
import com.arsene.stockcaisse.utils.Formatters

@Composable
fun DashboardScreen(
    uiState: StockUiState,
    onSearchChange: (String) -> Unit,
    onFilterModeChange: (StockFilterMode) -> Unit,
    onSortModeChange: (StockSortMode) -> Unit,
    onViewModeChange: (DashboardViewMode) -> Unit,
    onToggleDayFilter: (String?) -> Unit,
    onSellOne: (ArticleStockSummary) -> Unit,
    onSellCustom: (code: String, qtyText: String, priceText: String, saleDate: String, note: String) -> Boolean,
    onDeleteArticle: (String) -> Unit,
    onOpenHistory: (ArticleStockSummary) -> Unit,
    onOpenAddEntry: (prefillCode: String?) -> Unit,
    onExportExcel: () -> Unit
) {
    var saleDialogTarget by remember { mutableStateOf<ArticleStockSummary?>(null) }
    var deleteConfirmTarget by remember { mutableStateOf<ArticleStockSummary?>(null) }
    var sortMenuExpanded by remember { mutableStateOf(false) }

    val activeDayCodes = remember(uiState.selectedDayFilter, uiState.sales) {
        val day = uiState.selectedDayFilter ?: return@remember null
        uiState.sales
            .filter { it.saleDate == day }
            .map { it.articleCode.trim().uppercase() }
            .toSet()
    }

    val filtered = remember(
        uiState.summaries,
        uiState.searchQuery,
        uiState.filterMode,
        uiState.sortMode,
        activeDayCodes
    ) {
        val q = uiState.searchQuery.trim()
        val base = uiState.summaries.filter { s ->
            val matchQuery = q.isEmpty() ||
                s.code.contains(q, ignoreCase = true) ||
                s.description.contains(q, ignoreCase = true) ||
                s.arrivagesFormatted.contains(q, ignoreCase = true) ||
                s.arrivalDateLabel.contains(q, ignoreCase = true)
            val matchStock = when (uiState.filterMode) {
                StockFilterMode.ALL -> true
                StockFilterMode.IN_STOCK -> s.remainingStock > 2
                StockFilterMode.LOW -> s.remainingStock in 1..2
                StockFilterMode.OUT -> s.remainingStock == 0
            }
            val matchDay = activeDayCodes == null || activeDayCodes.contains(s.code.trim().uppercase())
            matchQuery && matchStock && matchDay
        }
        when (uiState.sortMode) {
            StockSortMode.CODE -> base.sortedBy { it.code }
            StockSortMode.STOCK_ASC -> base.sortedBy { it.remainingStock }
            StockSortMode.STOCK_DESC -> base.sortedByDescending { it.remainingStock }
            StockSortMode.VALUE_DESC -> base.sortedByDescending { it.remainingValueFC }
            StockSortMode.SALES_DESC -> base.sortedByDescending { it.totalSalesFC }
        }
    }

    val sortLabel = when (uiState.sortMode) {
        StockSortMode.CODE -> "Code (A→Z)"
        StockSortMode.STOCK_ASC -> "Stock ↑"
        StockSortMode.STOCK_DESC -> "Stock ↓"
        StockSortMode.VALUE_DESC -> "Valeur ↓"
        StockSortMode.SALES_DESC -> "Ventes ↓"
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 12.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        // 1. 4 KPI CARDS (2x2 grid — readable on phones and wide PC screens)
        item {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    KpiDashboardCard(
                        title = "TOTAL VENTES SEMAINE",
                        value = Formatters.formatFC(uiState.totalVentesFC),
                        subLine1 = "≈ ${Formatters.formatUSD(uiState.totalVentesUSD)}",
                        subLine2 = "${uiState.totalVendus} pcs vendues",
                        containerColor = EmeraldGreen,
                        contentColor = Color.White,
                        accentColor = Color(0xFFA7F3D0),
                        modifier = Modifier.weight(1f)
                    )
                    KpiDashboardCard(
                        title = "VALEUR STOCK RESTANT",
                        value = Formatters.formatFC(uiState.totalValeurResteFC),
                        subLine1 = "≈ ${Formatters.formatUSD(uiState.totalValeurResteUSD)}",
                        subLine2 = "${uiState.totalResteStock} pcs en rayon",
                        containerColor = RoyalBlue,
                        contentColor = Color.White,
                        accentColor = Color(0xFFBFDBFE),
                        modifier = Modifier.weight(1f)
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    KpiDashboardCard(
                        title = "ARTICLES GÉRÉS",
                        value = "${uiState.summaries.size} CODES",
                        subLine1 = "Total entré : ${uiState.totalInitialStock} pcs",
                        subLine2 = "Taux : 1$ = ${Formatters.formatFC(uiState.taux)}",
                        containerColor = Color.White,
                        contentColor = SlateInk,
                        accentColor = RoyalBlue,
                        borderColor = SlateBorder,
                        modifier = Modifier.weight(1f)
                    )
                    val hasAlerts = uiState.stockAlertsCount > 0
                    KpiDashboardCard(
                        title = "ÉTAT DES STOCKS",
                        value = if (hasAlerts) "${uiState.stockAlertsCount} Alerte(s)" else "Stock Sain",
                        subLine1 = "Ruptures : ${uiState.outOfStockCount} code(s)",
                        subLine2 = "Stock faible (≤2) : ${uiState.lowStockCount} code(s)",
                        containerColor = if (hasAlerts) AmberSoft else Color.White,
                        contentColor = if (hasAlerts) Color(0xFF92400E) else EmeraldGreen,
                        accentColor = if (hasAlerts) Color(0xFFB45309) else SlateMuted,
                        borderColor = if (hasAlerts) AmberGold else SlateBorder,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        // 2. INTERACTIVE LUNDI–SAMEDI CALENDAR FILTER
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = Color.White),
                border = BorderStroke(1.dp, SlateBorder),
                shape = RoundedCornerShape(14.dp)
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.CalendarToday, contentDescription = null, tint = RoyalBlue, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                "SUIVI HEBDOMADAIRE : LUNDI AU SAMEDI",
                                fontWeight = FontWeight.ExtraBold,
                                color = RoyalBlueDark,
                                fontSize = 12.sp
                            )
                        }
                        if (uiState.selectedDayFilter != null) {
                            TextButton(
                                onClick = { onToggleDayFilter(null) },
                                modifier = Modifier.height(30.dp)
                            ) {
                                Text("Afficher toute la semaine", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        uiState.weekDays.forEach { day ->
                            val isSelected = uiState.selectedDayFilter == day.isoDate
                            val bg = when {
                                isSelected -> RoyalBlue
                                day.isSaturday -> AmberSoft
                                day.isToday -> RoyalBlueSoft
                                else -> Color(0xFFF8FAFC)
                            }
                            val border = when {
                                isSelected -> RoyalBlueDark
                                day.isSaturday -> AmberGold
                                day.isToday -> RoyalBlue
                                else -> SlateBorder
                            }
                            val titleColor = when {
                                isSelected -> Color.White
                                day.isSaturday -> Color(0xFF92400E)
                                else -> SlateInk
                            }
                            val subColor = if (isSelected) Color(0xFFDBEAFE) else SlateMuted

                            Column(
                                modifier = Modifier
                                    .width(128.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(bg)
                                    .border(if (isSelected) 2.dp else 1.dp, border, RoundedCornerShape(12.dp))
                                    .clickable { onToggleDayFilter(day.isoDate) }
                                    .padding(9.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(day.dayName, fontWeight = FontWeight.ExtraBold, fontSize = 12.sp, color = titleColor)
                                    if (day.isSaturday) {
                                        Text(
                                            "Clôture",
                                            fontSize = 9.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = if (isSelected) RoyalBlueDark else Color.White,
                                            modifier = Modifier
                                                .background(if (isSelected) AmberGold else Color(0xFFB45309), RoundedCornerShape(4.dp))
                                                .padding(horizontal = 4.dp, vertical = 1.dp)
                                        )
                                    } else if (day.isToday) {
                                        Text(
                                            "Aujourd'hui",
                                            fontSize = 9.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = if (isSelected) RoyalBlueDark else Color.White,
                                            modifier = Modifier
                                                .background(if (isSelected) AmberGold else RoyalBlue, RoundedCornerShape(4.dp))
                                                .padding(horizontal = 4.dp, vertical = 1.dp)
                                        )
                                    }
                                }
                                Text(day.fullDateFr, fontSize = 10.sp, color = subColor)
                                Spacer(modifier = Modifier.height(5.dp))
                                Text(
                                    "${day.piecesSold} pcs vendues",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (isSelected) Color(0xFFA7F3D0) else EmeraldGreen
                                )
                                Text(
                                    Formatters.formatFC(day.totalFC),
                                    fontSize = 10.5.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = titleColor
                                )
                                if (day.piecesIn > 0) {
                                    Text(
                                        "+${day.piecesIn} pcs arrivage",
                                        fontSize = 9.5.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = if (isSelected) AmberGold else Color(0xFFB45309)
                                    )
                                }
                            }
                        }
                    }
                    if (uiState.selectedDayFilter != null) {
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            "Filtre actif : codes vendus le ${Formatters.formatDateFullWithDay(uiState.selectedDayFilter)}",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = RoyalBlue
                        )
                    }
                }
            }
        }

        // 3. AMBER FIN SAMEDI 3-BLOCK BANNER + EXCEL EXPORT
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = AmberSoft),
                border = BorderStroke(1.5.dp, AmberGold),
                shape = RoundedCornerShape(14.dp)
            ) {
                Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                "FIN SAMEDI • BILAN DE CLÔTURE",
                                fontWeight = FontWeight.ExtraBold,
                                color = Color(0xFF92400E),
                                fontSize = 12.5.sp
                            )
                            Text(
                                "Articles vendus, montant encaissé et reste en stock",
                                color = Color(0xFF78350F),
                                fontSize = 10.5.sp
                            )
                        }
                        Button(
                            onClick = onExportExcel,
                            colors = ButtonDefaults.buttonColors(containerColor = EmeraldGreen),
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Icon(Icons.Default.TableChart, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Excel (.XLS)", fontSize = 11.5.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        FinSamediBlock("ARTICLES VENDUS", "${uiState.totalVendus} pcs", "Semaine complète", Modifier.weight(1f))
                        FinSamediBlock(
                            "MONTANT ENCAISSÉ",
                            Formatters.formatFC(uiState.totalVentesFC),
                            "≈ ${Formatters.formatUSD(uiState.totalVentesUSD)}",
                            Modifier.weight(1.2f)
                        )
                        FinSamediBlock(
                            "RESTE EN STOCK",
                            "${uiState.totalResteStock} pcs",
                            Formatters.formatFC(uiState.totalValeurResteFC),
                            Modifier.weight(1.1f)
                        )
                    }
                }
            }
        }

        // 4. SEARCH, STOCK FILTER CHIPS, SORT, VIEW TOGGLE & + ARRIVAGE
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = Color.White),
                border = BorderStroke(1.dp, SlateBorder),
                shape = RoundedCornerShape(14.dp)
            ) {
                Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        OutlinedTextField(
                            value = uiState.searchQuery,
                            onValueChange = onSearchChange,
                            placeholder = { Text("Rechercher code, article ou date...", fontSize = 12.sp) },
                            leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, modifier = Modifier.size(18.dp)) },
                            trailingIcon = {
                                if (uiState.searchQuery.isNotEmpty()) {
                                    IconButton(onClick = { onSearchChange("") }) {
                                        Icon(Icons.Default.Close, contentDescription = "Effacer", modifier = Modifier.size(16.dp))
                                    }
                                }
                            },
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                        Button(
                            onClick = { onOpenAddEntry(null) },
                            colors = ButtonDefaults.buttonColors(containerColor = RoyalBlue),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.height(50.dp)
                        ) {
                            Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Arrivage", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }
                    }

                    // Filter chips + Sort + View toggle
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        StockChip("Tous (${uiState.summaries.size})", uiState.filterMode == StockFilterMode.ALL) {
                            onFilterModeChange(StockFilterMode.ALL)
                        }
                        StockChip("En stock (>2)", uiState.filterMode == StockFilterMode.IN_STOCK) {
                            onFilterModeChange(StockFilterMode.IN_STOCK)
                        }
                        StockChip("Alerte (≤2)", uiState.filterMode == StockFilterMode.LOW) {
                            onFilterModeChange(StockFilterMode.LOW)
                        }
                        StockChip("Rupture (0)", uiState.filterMode == StockFilterMode.OUT) {
                            onFilterModeChange(StockFilterMode.OUT)
                        }

                        Box {
                            OutlinedButton(
                                onClick = { sortMenuExpanded = true },
                                shape = RoundedCornerShape(8.dp),
                                modifier = Modifier.height(32.dp)
                            ) {
                                Icon(Icons.Default.Sort, contentDescription = null, modifier = Modifier.size(14.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(sortLabel, fontSize = 11.sp)
                            }
                            DropdownMenu(expanded = sortMenuExpanded, onDismissRequest = { sortMenuExpanded = false }) {
                                DropdownMenuItem(text = { Text("Code (A→Z)") }, onClick = { onSortModeChange(StockSortMode.CODE); sortMenuExpanded = false })
                                DropdownMenuItem(text = { Text("Stock croissant ↑") }, onClick = { onSortModeChange(StockSortMode.STOCK_ASC); sortMenuExpanded = false })
                                DropdownMenuItem(text = { Text("Stock décroissant ↓") }, onClick = { onSortModeChange(StockSortMode.STOCK_DESC); sortMenuExpanded = false })
                                DropdownMenuItem(text = { Text("Valeur stock ↓") }, onClick = { onSortModeChange(StockSortMode.VALUE_DESC); sortMenuExpanded = false })
                                DropdownMenuItem(text = { Text("Recettes ventes ↓") }, onClick = { onSortModeChange(StockSortMode.SALES_DESC); sortMenuExpanded = false })
                            }
                        }

                        Row(
                            modifier = Modifier
                                .background(Color(0xFFF1F5F9), RoundedCornerShape(8.dp))
                                .padding(2.dp),
                            horizontalArrangement = Arrangement.spacedBy(2.dp)
                        ) {
                            ViewToggleBtn(
                                selected = uiState.viewMode == DashboardViewMode.EXCEL,
                                icon = Icons.Default.TableRows,
                                label = "Liste Excel",
                                onClick = { onViewModeChange(DashboardViewMode.EXCEL) }
                            )
                            ViewToggleBtn(
                                selected = uiState.viewMode == DashboardViewMode.CARDS,
                                icon = Icons.Default.GridView,
                                label = "Cartes",
                                onClick = { onViewModeChange(DashboardViewMode.CARDS) }
                            )
                        }
                    }
                }
            }
        }

        // 5. EMPTY STATE WITH EXAMPLE MODEL
        if (filtered.isEmpty()) {
            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    border = BorderStroke(1.dp, SlateBorder),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(24.dp).fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(Icons.Default.AddBox, contentDescription = null, tint = RoyalBlue, modifier = Modifier.size(40.dp))
                        Text(
                            if (uiState.summaries.isEmpty()) "Votre stock est actuellement vierge" else "Aucun article ne correspond au filtre",
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 15.sp,
                            color = SlateInk
                        )
                        if (uiState.summaries.isEmpty()) {
                            Surface(
                                color = AmberSoft,
                                shape = RoundedCornerShape(10.dp),
                                border = BorderStroke(1.dp, AmberGold)
                            ) {
                                Text(
                                    "Exemple : CODE 2530 • Prix : 25 000 FC • Quantité : 12",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFF92400E),
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                                )
                            }
                            Button(
                                onClick = { onOpenAddEntry(null) },
                                colors = ButtonDefaults.buttonColors(containerColor = RoyalBlue)
                            ) {
                                Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Ajouter mon premier arrivage", fontWeight = FontWeight.Bold)
                            }
                        } else {
                            OutlinedButton(onClick = {
                                onSearchChange("")
                                onFilterModeChange(StockFilterMode.ALL)
                                onToggleDayFilter(null)
                            }) {
                                Text("Réinitialiser les filtres")
                            }
                        }
                    }
                }
            }
        } else if (uiState.viewMode == DashboardViewMode.EXCEL) {
            // 6A. DENSE EXCEL LIST VIEW
            item {
                val hScroll = rememberScrollState()
                val fTotalIn = filtered.sumOf { it.totalIn }
                val fTotalSold = filtered.sumOf { it.totalSold }
                val fTotalRem = filtered.sumOf { it.remainingStock }
                val fSalesFC = filtered.sumOf { it.totalSalesFC }
                val fSalesUSD = filtered.sumOf { it.totalSalesUSD }
                val fRemFC = filtered.sumOf { it.remainingValueFC }
                val fRemUSD = filtered.sumOf { it.remainingValueUSD }

                Card(
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    border = BorderStroke(1.dp, SlateBorder),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Column(modifier = Modifier.horizontalScroll(hScroll)) {
                        // Header Row
                        Row(
                            modifier = Modifier
                                .background(RoyalBlueDark)
                                .padding(vertical = 10.dp, horizontal = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            ExcelHeadCell("#", 34.dp)
                            ExcelHeadCell("CODE", 86.dp)
                            ExcelHeadCell("Arrivages en Semaine (Dates)", 215.dp, TextAlign.Start)
                            ExcelHeadCell("Total Entré", 76.dp)
                            ExcelHeadCell("Vendus", 66.dp)
                            ExcelHeadCell("Reste Stock", 84.dp)
                            ExcelHeadCell("Prix Unit.", 92.dp, TextAlign.End)
                            ExcelHeadCell("Recettes Ventes FC/$", 132.dp, TextAlign.End)
                            ExcelHeadCell("Valeur Reste FC/$", 132.dp, TextAlign.End)
                            ExcelHeadCell("Actions Rapides", 220.dp)
                        }
                        filtered.forEachIndexed { idx, s ->
                            val rowBg = if (idx % 2 == 1) Color(0xFFF8FAFC) else Color.White
                            val statusColor = when {
                                s.remainingStock == 0 -> CrimsonRed
                                s.remainingStock <= 2 -> Color(0xFFD97706)
                                else -> EmeraldGreen
                            }
                            Row(
                                modifier = Modifier
                                    .background(rowBg)
                                    .padding(vertical = 7.dp, horizontal = 8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    "${idx + 1}",
                                    modifier = Modifier.width(34.dp),
                                    fontSize = 11.sp,
                                    color = SlateMuted,
                                    textAlign = TextAlign.Center
                                )
                                Text(
                                    s.code,
                                    modifier = Modifier.width(86.dp),
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = RoyalBlue,
                                    textAlign = TextAlign.Center
                                )
                                Column(modifier = Modifier.width(215.dp).padding(horizontal = 4.dp)) {
                                    Text(
                                        s.description,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = SlateInk,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        s.arrivagesFormatted,
                                        fontSize = 10.sp,
                                        color = SlateMuted,
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                Text(
                                    "${s.totalIn}",
                                    modifier = Modifier.width(76.dp),
                                    fontSize = 11.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    textAlign = TextAlign.Center,
                                    color = SlateInk
                                )
                                Text(
                                    "${s.totalSold}",
                                    modifier = Modifier.width(66.dp),
                                    fontSize = 11.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    textAlign = TextAlign.Center,
                                    color = EmeraldGreen
                                )
                                Row(
                                    modifier = Modifier.width(84.dp),
                                    horizontalArrangement = Arrangement.Center,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(8.dp)
                                            .background(statusColor, CircleShape)
                                    )
                                    Spacer(modifier = Modifier.width(5.dp))
                                    Text(
                                        "${s.remainingStock}",
                                        fontSize = 12.5.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = statusColor
                                    )
                                }
                                Text(
                                    Formatters.formatFC(s.unitPriceFC),
                                    modifier = Modifier.width(92.dp).padding(end = 6.dp),
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    textAlign = TextAlign.End,
                                    color = SlateInk
                                )
                                Column(modifier = Modifier.width(132.dp).padding(end = 6.dp), horizontalAlignment = TextAlign.End) {
                                    Text(Formatters.formatFC(s.totalSalesFC), fontSize = 11.sp, fontWeight = FontWeight.Bold, color = EmeraldGreen)
                                    Text("≈ ${Formatters.formatUSD(s.totalSalesUSD)}", fontSize = 9.5.sp, color = SlateMuted)
                                }
                                Column(modifier = Modifier.width(132.dp).padding(end = 6.dp), horizontalAlignment = TextAlign.End) {
                                    Text(Formatters.formatFC(s.remainingValueFC), fontSize = 11.sp, fontWeight = FontWeight.Bold, color = RoyalBlue)
                                    Text("≈ ${Formatters.formatUSD(s.remainingValueUSD)}", fontSize = 9.5.sp, color = SlateMuted)
                                }
                                // Quick Actions
                                Row(
                                    modifier = Modifier.width(220.dp),
                                    horizontalArrangement = Arrangement.spacedBy(3.dp, Alignment.CenterHorizontally),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Surface(
                                        color = EmeraldGreen,
                                        shape = RoundedCornerShape(6.dp),
                                        modifier = Modifier.clickable(enabled = s.remainingStock > 0) { onSellOne(s) }
                                    ) {
                                        Text(
                                            "-1 Vente",
                                            fontSize = 10.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = Color.White,
                                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 5.dp)
                                        )
                                    }
                                    IconButton(
                                        onClick = { saleDialogTarget = s },
                                        enabled = s.remainingStock > 0,
                                        modifier = Modifier.size(28.dp)
                                    ) {
                                        Icon(Icons.Default.AddShoppingCart, contentDescription = "Vente personnalisée", tint = EmeraldGreen, modifier = Modifier.size(16.dp))
                                    }
                                    IconButton(
                                        onClick = { onOpenAddEntry(s.code) },
                                        modifier = Modifier.size(28.dp)
                                    ) {
                                        Icon(Icons.Default.AddBox, contentDescription = "Arrivage +", tint = Color(0xFFB45309), modifier = Modifier.size(16.dp))
                                    }
                                    IconButton(
                                        onClick = { onOpenHistory(s) },
                                        modifier = Modifier.size(28.dp)
                                    ) {
                                        Icon(Icons.Default.History, contentDescription = "Historique", tint = RoyalBlue, modifier = Modifier.size(16.dp))
                                    }
                                    IconButton(
                                        onClick = { deleteConfirmTarget = s },
                                        modifier = Modifier.size(28.dp)
                                    ) {
                                        Icon(Icons.Default.Delete, contentDescription = "Supprimer", tint = CrimsonRed, modifier = Modifier.size(16.dp))
                                    }
                                }
                            }
                            HorizontalDivider(color = Color(0xFFE2E8F0))
                        }

                        // Sticky-style FIN SAMEDI Footer Row
                        Row(
                            modifier = Modifier
                                .background(RoyalBlue)
                                .padding(vertical = 10.dp, horizontal = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                "FIN SAMEDI • TOTAUX (${filtered.size} CODES)",
                                modifier = Modifier.width(335.dp).padding(start = 6.dp),
                                fontSize = 11.5.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = AmberGold
                            )
                            Text(
                                "$fTotalIn",
                                modifier = Modifier.width(76.dp),
                                fontSize = 11.5.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = Color.White,
                                textAlign = TextAlign.Center
                            )
                            Text(
                                "$fTotalSold pcs",
                                modifier = Modifier.width(66.dp),
                                fontSize = 11.5.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = Color(0xFFA7F3D0),
                                textAlign = TextAlign.Center
                            )
                            Text(
                                "$fTotalRem pcs",
                                modifier = Modifier.width(84.dp),
                                fontSize = 12.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = AmberGold,
                                textAlign = TextAlign.Center
                            )
                            Spacer(modifier = Modifier.width(92.dp))
                            Column(modifier = Modifier.width(132.dp).padding(end = 6.dp), horizontalAlignment = TextAlign.End) {
                                Text(Formatters.formatFC(fSalesFC), fontSize = 11.5.sp, fontWeight = FontWeight.ExtraBold, color = Color(0xFFA7F3D0))
                                Text(Formatters.formatUSD(fSalesUSD), fontSize = 9.5.sp, color = Color(0xFFD1FAE5))
                            }
                            Column(modifier = Modifier.width(132.dp).padding(end = 6.dp), horizontalAlignment = TextAlign.End) {
                                Text(Formatters.formatFC(fRemFC), fontSize = 11.5.sp, fontWeight = FontWeight.ExtraBold, color = AmberGold)
                                Text(Formatters.formatUSD(fRemUSD), fontSize = 9.5.sp, color = AmberSoft)
                            }
                            Spacer(modifier = Modifier.width(220.dp))
                        }
                    }
                }
            }
        } else {
            // 6B. CARDS VIEW
            itemsIndexed(filtered, key = { _, it -> it.code }) { _, s ->
                val statusColor = when {
                    s.remainingStock == 0 -> CrimsonRed
                    s.remainingStock <= 2 -> Color(0xFFD97706)
                    else -> EmeraldGreen
                }
                val statusBg = when {
                    s.remainingStock == 0 -> CrimsonSoft
                    s.remainingStock <= 2 -> AmberSoft
                    else -> EmeraldSoft
                }
                val statusText = when {
                    s.remainingStock == 0 -> "RUPTURE"
                    s.remainingStock <= 2 -> "ALERTE ≤2"
                    else -> "EN STOCK"
                }

                Card(
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    border = BorderStroke(1.dp, SlateBorder),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Text("CODE ${s.code}", fontWeight = FontWeight.ExtraBold, fontSize = 15.sp, color = RoyalBlue)
                                    Surface(color = statusBg, shape = RoundedCornerShape(6.dp)) {
                                        Text(
                                            statusText,
                                            fontSize = 9.5.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = statusColor,
                                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                        )
                                    }
                                }
                                Text(s.description, fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = SlateInk)
                                Text("Arrivages : ${s.arrivagesFormatted}", fontSize = 10.5.sp, color = SlateMuted)
                            }
                            Column(horizontalAlignment = Alignment.End) {
                                Text(Formatters.formatFC(s.unitPriceFC), fontWeight = FontWeight.ExtraBold, fontSize = 13.sp, color = SlateInk)
                                Text("≈ ${Formatters.formatUSD(s.unitPriceFC / uiState.taux)}", fontSize = 10.sp, color = SlateMuted)
                            }
                        }

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(Color(0xFFF8FAFC), RoundedCornerShape(10.dp))
                                .padding(8.dp),
                            horizontalArrangement = Arrangement.SpaceAround
                        ) {
                            CardMetric("Entré", "${s.totalIn} pcs", SlateInk)
                            CardMetric("Vendu", "${s.totalSold} pcs", EmeraldGreen)
                            CardMetric("Reste", "${s.remainingStock} pcs", statusColor)
                            CardMetric("Ventes", Formatters.formatFC(s.totalSalesFC), EmeraldGreen)
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Button(
                                onClick = { onSellOne(s) },
                                enabled = s.remainingStock > 0,
                                colors = ButtonDefaults.buttonColors(containerColor = EmeraldGreen),
                                shape = RoundedCornerShape(8.dp),
                                modifier = Modifier.weight(1f).height(36.dp)
                            ) {
                                Text("-1 Vente", fontSize = 11.5.sp, fontWeight = FontWeight.Bold)
                            }
                            OutlinedButton(
                                onClick = { saleDialogTarget = s },
                                enabled = s.remainingStock > 0,
                                shape = RoundedCornerShape(8.dp),
                                modifier = Modifier.weight(1f).height(36.dp)
                            ) {
                                Icon(Icons.Default.AddShoppingCart, contentDescription = null, modifier = Modifier.size(14.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("+ Vente", fontSize = 11.sp)
                            }
                            IconButton(onClick = { onOpenAddEntry(s.code) }) {
                                Icon(Icons.Default.AddBox, contentDescription = "Arrivage", tint = Color(0xFFB45309))
                            }
                            IconButton(onClick = { onOpenHistory(s) }) {
                                Icon(Icons.Default.History, contentDescription = "Historique", tint = RoyalBlue)
                            }
                            IconButton(onClick = { deleteConfirmTarget = s }) {
                                Icon(Icons.Default.Delete, contentDescription = "Supprimer", tint = CrimsonRed)
                            }
                        }
                    }
                }
            }
        }

        item { Spacer(modifier = Modifier.height(14.dp)) }
    }

    saleDialogTarget?.let { target ->
        QuickSaleDialog(
            summary = target,
            taux = uiState.taux,
            todayIso = uiState.todayIso,
            onDismiss = { saleDialogTarget = null },
            onConfirm = { qty, price, saleDate, note ->
                onSellCustom(target.code, qty, price, saleDate, note)
            }
        )
    }

    deleteConfirmTarget?.let { target ->
        ConfirmDeleteModal(
            title = "Supprimer CODE ${target.code} ?",
            message = "Cette action supprimera définitivement l'article, tous ses arrivages et toutes ses ventes associées.",
            onDismiss = { deleteConfirmTarget = null },
            onConfirm = { onDeleteArticle(target.code) }
        )
    }
}

@Composable
private fun KpiDashboardCard(
    title: String,
    value: String,
    subLine1: String,
    subLine2: String,
    containerColor: Color,
    contentColor: Color,
    accentColor: Color,
    borderColor: Color? = null,
    modifier: Modifier = Modifier
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = containerColor),
        border = borderColor?.let { BorderStroke(1.dp, it) },
        shape = RoundedCornerShape(14.dp),
        modifier = modifier
    ) {
        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(title, fontSize = 9.5.sp, fontWeight = FontWeight.ExtraBold, color = accentColor, maxLines = 1)
            Text(value, fontSize = 16.sp, fontWeight = FontWeight.ExtraBold, color = contentColor, maxLines = 1)
            Text(subLine1, fontSize = 10.5.sp, fontWeight = FontWeight.SemiBold, color = accentColor, maxLines = 1)
            Text(subLine2, fontSize = 10.sp, color = contentColor.copy(alpha = 0.85f), maxLines = 1)
        }
    }
}

@Composable
private fun FinSamediBlock(label: String, value: String, sub: String, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .background(Color.White.copy(alpha = 0.85f), RoundedCornerShape(10.dp))
            .border(1.dp, Color(0xFFFCD34D), RoundedCornerShape(10.dp))
            .padding(8.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(label, fontSize = 8.5.sp, fontWeight = FontWeight.ExtraBold, color = Color(0xFF92400E), maxLines = 1)
        Text(value, fontSize = 12.5.sp, fontWeight = FontWeight.ExtraBold, color = SlateInk, maxLines = 1)
        Text(sub, fontSize = 9.5.sp, color = SlateMuted, maxLines = 1)
    }
}

@Composable
private fun StockChip(label: String, selected: Boolean, onClick: () -> Unit) {
    FilterChip(
        selected = selected,
        onClick = onClick,
        label = { Text(label, fontSize = 11.sp, fontWeight = FontWeight.Bold) },
        colors = FilterChipDefaults.filterChipColors(
            selectedContainerColor = RoyalBlue,
            selectedLabelColor = Color.White
        ),
        modifier = Modifier.height(32.dp)
    )
}

@Composable
private fun ViewToggleBtn(
    selected: Boolean,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(6.dp))
            .background(if (selected) RoyalBlue else Color.Transparent)
            .clickable(onClick = onClick)
            .padding(horizontal = 8.dp, vertical = 5.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = label,
            tint = if (selected) Color.White else SlateMuted,
            modifier = Modifier.size(14.dp)
        )
        Text(
            label,
            fontSize = 10.5.sp,
            fontWeight = FontWeight.Bold,
            color = if (selected) Color.White else SlateMuted
        )
    }
}

@Composable
private fun ExcelHeadCell(text: String, width: androidx.compose.ui.unit.Dp, align: TextAlign = TextAlign.Center) {
    Text(
        text = text,
        modifier = Modifier.width(width).padding(horizontal = 4.dp),
        fontSize = 10.5.sp,
        fontWeight = FontWeight.ExtraBold,
        color = Color.White,
        textAlign = align
    )
}

@Composable
private fun CardMetric(label: String, value: String, color: Color) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(label, fontSize = 9.5.sp, color = SlateMuted, fontWeight = FontWeight.SemiBold)
        Text(value, fontSize = 11.5.sp, color = color, fontWeight = FontWeight.ExtraBold)
    }
}
