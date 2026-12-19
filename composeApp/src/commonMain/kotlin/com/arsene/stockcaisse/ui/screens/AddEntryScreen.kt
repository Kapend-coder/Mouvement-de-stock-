package com.arsene.stockcaisse.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddBox
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.FilterList
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material.icons.filled.TableChart
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.arsene.stockcaisse.data.model.Sale
import com.arsene.stockcaisse.data.model.StockEntry
import com.arsene.stockcaisse.ui.components.ConfirmDeleteModal
import com.arsene.stockcaisse.ui.components.DateStepperField
import com.arsene.stockcaisse.ui.components.EditEntryModal
import com.arsene.stockcaisse.ui.components.EditSaleModal
import com.arsene.stockcaisse.ui.theme.AmberGold
import com.arsene.stockcaisse.ui.theme.AmberSoft
import com.arsene.stockcaisse.ui.theme.CrimsonRed
import com.arsene.stockcaisse.ui.theme.EmeraldGreen
import com.arsene.stockcaisse.ui.theme.EmeraldSoft
import com.arsene.stockcaisse.ui.theme.RoyalBlue
import com.arsene.stockcaisse.ui.theme.RoyalBlueDark
import com.arsene.stockcaisse.ui.theme.RoyalBlueSoft
import com.arsene.stockcaisse.ui.theme.SlateBorder
import com.arsene.stockcaisse.ui.theme.SlateInk
import com.arsene.stockcaisse.ui.theme.SlateMuted
import com.arsene.stockcaisse.ui.viewmodel.StockUiState
import com.arsene.stockcaisse.utils.Formatters

private enum class MovementSubTab { ENTRY, SALE }

private sealed class HistoryRow(val dateIso: String, val sortKey: Long, val code: String) {
    class EntryRow(val entry: StockEntry) : HistoryRow(entry.arrivalDate, entry.createdAt, entry.articleCode)
    class SaleRow(val sale: Sale) : HistoryRow(sale.saleDate, sale.timestamp, sale.articleCode)
}

@Composable
fun AddEntryScreen(
    uiState: StockUiState,
    prefillCode: String? = null,
    onPrefillConsumed: () -> Unit = {},
    onAddOrRestock: (code: String, description: String, qtyText: String, priceFCText: String, arrivalDate: String, note: String) -> Boolean,
    onRecordSale: (code: String, qtyText: String, priceText: String, saleDate: String, note: String) -> Boolean,
    onUpdateEntry: (entryId: Long, qtyText: String, priceText: String, dateIso: String, note: String) -> Boolean,
    onDeleteEntry: (Long) -> Unit,
    onUpdateSale: (saleId: Long, qtyText: String, priceText: String, dateIso: String, note: String) -> Boolean,
    onDeleteSale: (Long) -> Unit,
    onExportExcel: () -> Unit
) {
    var subTab by remember { mutableStateOf(MovementSubTab.ENTRY) }

    // Entry Form state
    var entryCode by remember { mutableStateOf("") }
    var entryDesc by remember { mutableStateOf("") }
    var entryQty by remember { mutableStateOf("") }
    var entryPrice by remember { mutableStateOf("") }
    var entryDate by remember { mutableStateOf(uiState.todayIso) }
    var entryNote by remember { mutableStateOf("") }

    // Sale Form state
    var saleCode by remember { mutableStateOf("") }
    var saleQty by remember { mutableStateOf("1") }
    var salePrice by remember { mutableStateOf("") }
    var saleDate by remember { mutableStateOf(uiState.todayIso) }
    var saleNote by remember { mutableStateOf("") }
    var saleCodeMenuOpen by remember { mutableStateOf(false) }

    // History filter & modals
    var historyFilterCode by remember { mutableStateOf<String?>(null) }
    var historyFilterMenuOpen by remember { mutableStateOf(false) }
    var editingEntry by remember { mutableStateOf<StockEntry?>(null) }
    var deletingEntry by remember { mutableStateOf<StockEntry?>(null) }
    var editingSale by remember { mutableStateOf<Sale?>(null) }
    var deletingSale by remember { mutableStateOf<Sale?>(null) }

    LaunchedEffect(uiState.todayIso) {
        if (entryDate.isBlank() && uiState.todayIso.isNotBlank()) entryDate = uiState.todayIso
        if (saleDate.isBlank() && uiState.todayIso.isNotBlank()) saleDate = uiState.todayIso
    }

    LaunchedEffect(prefillCode) {
        if (!prefillCode.isNullOrBlank()) {
            subTab = MovementSubTab.ENTRY
            entryCode = prefillCode
            val match = uiState.summaries.firstOrNull { it.code.equals(prefillCode, ignoreCase = true) }
            if (match != null) {
                entryDesc = match.description
                entryPrice = match.unitPriceFC.toLong().toString()
            }
            onPrefillConsumed()
        }
    }

    val safeTaux = if (uiState.taux > 0) uiState.taux else 2850.0
    val parsedEntryPrice = entryPrice.replace(" ", "").replace(",", ".").toDoubleOrNull() ?: 0.0
    val parsedEntryQty = entryQty.trim().toIntOrNull() ?: 0

    val selectedSaleSummary = uiState.summaries.firstOrNull { it.code.equals(saleCode, ignoreCase = true) }
    val parsedSaleQty = saleQty.trim().toIntOrNull() ?: 0
    val parsedSalePrice = salePrice.replace(" ", "").replace(",", ".").toDoubleOrNull() ?: 0.0
    val saleTotalFC = (parsedSaleQty * parsedSalePrice).coerceAtLeast(0.0)
    val saleOverStock = selectedSaleSummary != null && parsedSaleQty > selectedSaleSummary.remainingStock

    val historyRows = remember(uiState.entries, uiState.sales, historyFilterCode) {
        val codeFilter = historyFilterCode
        val eRows = uiState.entries
            .filter { codeFilter == null || it.articleCode.equals(codeFilter, ignoreCase = true) }
            .map { HistoryRow.EntryRow(it) }
        val sRows = uiState.sales
            .filter { codeFilter == null || it.articleCode.equals(codeFilter, ignoreCase = true) }
            .map { HistoryRow.SaleRow(it) }
        (eRows + sRows).sortedWith(compareByDescending<HistoryRow> { it.dateIso }.thenByDescending { it.sortKey })
    }

    val histInQty = historyRows.filterIsInstance<HistoryRow.EntryRow>().sumOf { it.entry.quantity }
    val histInFC = historyRows.filterIsInstance<HistoryRow.EntryRow>().sumOf { it.entry.quantity * it.entry.unitPriceFC }
    val histOutQty = historyRows.filterIsInstance<HistoryRow.SaleRow>().sumOf { it.sale.quantitySold }
    val histOutFC = historyRows.filterIsInstance<HistoryRow.SaleRow>().sumOf { it.sale.quantitySold * it.sale.salePriceFC }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 12.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // 1. SUB-TAB SELECTOR
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color.White, RoundedCornerShape(14.dp))
                    .padding(5.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                SubTabButton(
                    title = "1. NOUVEL ARRIVAGE",
                    subtitle = "Entrée Stock",
                    selected = subTab == MovementSubTab.ENTRY,
                    activeColor = RoyalBlue,
                    icon = Icons.Default.AddBox,
                    onClick = { subTab = MovementSubTab.ENTRY },
                    modifier = Modifier.weight(1f)
                )
                SubTabButton(
                    title = "2. VENTE DU JOUR",
                    subtitle = "Sortie Caisse",
                    selected = subTab == MovementSubTab.SALE,
                    activeColor = EmeraldGreen,
                    icon = Icons.Default.ShoppingCart,
                    onClick = { subTab = MovementSubTab.SALE },
                    modifier = Modifier.weight(1f)
                )
            }
        }

        // 2. ACTIVE FORM CARD
        item {
            if (subTab == MovementSubTab.ENTRY) {
                Card(
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    border = BorderStroke(1.dp, SlateBorder),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text(
                            "1. NOUVEL ARRIVAGE (ENTRÉE STOCK)",
                            fontWeight = FontWeight.ExtraBold,
                            color = RoyalBlueDark,
                            fontSize = 14.sp
                        )
                        Text(
                            "Si le CODE existe déjà, la nouvelle quantité s'ajoute automatiquement (cumul d'arrivages avec dates complètes).",
                            fontSize = 11.5.sp,
                            color = SlateMuted
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedTextField(
                                value = entryCode,
                                onValueChange = { input ->
                                    entryCode = input
                                    val found = uiState.summaries.firstOrNull { it.code.equals(input.trim(), ignoreCase = true) }
                                    if (found != null && entryDesc.isBlank()) entryDesc = found.description
                                    if (found != null && entryPrice.isBlank()) entryPrice = found.unitPriceFC.toLong().toString()
                                },
                                label = { Text("CODE * (ex: 2530)") },
                                singleLine = true,
                                modifier = Modifier.weight(1f)
                            )
                            OutlinedTextField(
                                value = entryQty,
                                onValueChange = { entryQty = it },
                                label = { Text("Quantité *") },
                                singleLine = true,
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                modifier = Modifier.weight(0.8f)
                            )
                        }
                        OutlinedTextField(
                            value = entryDesc,
                            onValueChange = { entryDesc = it },
                            label = { Text("Désignation / Modèle") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                        OutlinedTextField(
                            value = entryPrice,
                            onValueChange = { entryPrice = it },
                            label = { Text("Prix unitaire en FC *") },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            modifier = Modifier.fillMaxWidth()
                        )
                        if (parsedEntryPrice > 0.0) {
                            Surface(
                                color = RoyalBlueSoft,
                                shape = RoundedCornerShape(8.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    "Équivalent unitaire : ≈ ${Formatters.formatUSD(parsedEntryPrice / safeTaux)}" +
                                        if (parsedEntryQty > 0) "   •   Valeur totale : ${Formatters.formatFC(parsedEntryQty * parsedEntryPrice)}" else "",
                                    fontSize = 11.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = RoyalBlue,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                )
                            }
                        }
                        DateStepperField(
                            label = "Date complète d'arrivage",
                            valueIso = entryDate,
                            todayIso = uiState.todayIso,
                            onDateChange = { entryDate = it }
                        )
                        OutlinedTextField(
                            value = entryNote,
                            onValueChange = { entryNote = it },
                            label = { Text("Bordereau / Note (optionnel)") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                        Button(
                            onClick = {
                                val ok = onAddOrRestock(entryCode, entryDesc, entryQty, entryPrice, entryDate, entryNote)
                                if (ok) {
                                    entryCode = ""
                                    entryDesc = ""
                                    entryQty = ""
                                    entryPrice = ""
                                    entryNote = ""
                                }
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = RoyalBlue),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.fillMaxWidth().height(48.dp)
                        ) {
                            Icon(Icons.Default.CheckCircle, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("ENREGISTRER L'ARRIVAGE", fontWeight = FontWeight.ExtraBold)
                        }
                    }
                }
            } else {
                Card(
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    border = BorderStroke(1.dp, SlateBorder),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text(
                            "2. VENTE DU JOUR (SORTIE STOCK)",
                            fontWeight = FontWeight.ExtraBold,
                            color = Color(0xFF065F46),
                            fontSize = 14.sp
                        )
                        // Code Selector Dropdown
                        Box(modifier = Modifier.fillMaxWidth()) {
                            OutlinedButton(
                                onClick = { saleCodeMenuOpen = true },
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier.fillMaxWidth().height(50.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        selectedSaleSummary?.let {
                                            "CODE ${it.code} — ${it.description} (Reste : ${it.remainingStock} pcs)"
                                        } ?: "Sélectionner un CODE article en stock...",
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = if (selectedSaleSummary != null) RoyalBlue else SlateMuted
                                    )
                                }
                            }
                            DropdownMenu(
                                expanded = saleCodeMenuOpen,
                                onDismissRequest = { saleCodeMenuOpen = false }
                            ) {
                                if (uiState.summaries.isEmpty()) {
                                    DropdownMenuItem(
                                        text = { Text("Aucun article en stock") },
                                        onClick = { saleCodeMenuOpen = false }
                                    )
                                } else {
                                    uiState.summaries.sortedBy { it.code }.forEach { s ->
                                        DropdownMenuItem(
                                            text = {
                                                Text(
                                                    "CODE ${s.code} • Reste ${s.remainingStock} pcs (${Formatters.formatFC(s.unitPriceFC)})",
                                                    color = if (s.remainingStock == 0) CrimsonRed else SlateInk
                                                )
                                            },
                                            onClick = {
                                                saleCode = s.code
                                                salePrice = s.unitPriceFC.toLong().toString()
                                                saleCodeMenuOpen = false
                                            }
                                        )
                                    }
                                }
                            }
                        }

                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedTextField(
                                value = saleQty,
                                onValueChange = { saleQty = it },
                                label = { Text("Quantité vendue *") },
                                singleLine = true,
                                isError = saleOverStock,
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                modifier = Modifier.weight(1f)
                            )
                            OutlinedTextField(
                                value = salePrice,
                                onValueChange = { salePrice = it },
                                label = { Text("Prix unit. FC *") },
                                singleLine = true,
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                modifier = Modifier.weight(1.2f)
                            )
                        }
                        if (saleOverStock && selectedSaleSummary != null) {
                            Text(
                                "Stock insuffisant : seulement ${selectedSaleSummary.remainingStock} pcs disponibles !",
                                color = CrimsonRed,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        DateStepperField(
                            label = "Date de la vente",
                            valueIso = saleDate,
                            todayIso = uiState.todayIso,
                            onDateChange = { saleDate = it }
                        )
                        OutlinedTextField(
                            value = saleNote,
                            onValueChange = { saleNote = it },
                            label = { Text("Client / Remarque (optionnel)") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                        Surface(
                            color = EmeraldSoft,
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(1.dp, Color(0xFFA7F3D0)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text("Total à encaisser :", fontSize = 12.5.sp, fontWeight = FontWeight.Bold, color = Color(0xFF065F46))
                                Column(horizontalAlignment = Alignment.End) {
                                    Text(Formatters.formatFC(saleTotalFC), fontSize = 16.sp, fontWeight = FontWeight.ExtraBold, color = Color(0xFF065F46))
                                    Text("≈ ${Formatters.formatUSD(saleTotalFC / safeTaux)}", fontSize = 11.sp, color = Color(0xFF047857))
                                }
                            }
                        }
                        Button(
                            onClick = {
                                val ok = onRecordSale(saleCode, saleQty, salePrice, saleDate, saleNote)
                                if (ok) {
                                    saleQty = "1"
                                    saleNote = ""
                                }
                            },
                            enabled = selectedSaleSummary != null && parsedSaleQty > 0 && parsedSalePrice > 0.0 && !saleOverStock,
                            colors = ButtonDefaults.buttonColors(containerColor = EmeraldGreen),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.fillMaxWidth().height(48.dp)
                        ) {
                            Icon(Icons.Default.ShoppingCart, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("VALIDER LA VENTE", fontWeight = FontWeight.ExtraBold)
                        }
                    }
                }
            }
        }

        // 3. FULL MOVEMENT HISTORY WITH KPI STRIP, FILTER, EXCEL EXPORT, EDIT & DELETE
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = Color.White),
                border = BorderStroke(1.dp, SlateBorder),
                shape = RoundedCornerShape(16.dp)
            ) {
                Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                "JOURNAL COMPLET DES MOUVEMENTS",
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 13.sp,
                                color = RoyalBlueDark
                            )
                            Text(
                                "Arrivages & ventes avec dates complètes (modifier / supprimer)",
                                fontSize = 10.5.sp,
                                color = SlateMuted
                            )
                        }
                        Button(
                            onClick = onExportExcel,
                            colors = ButtonDefaults.buttonColors(containerColor = EmeraldGreen),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Icon(Icons.Default.TableChart, contentDescription = null, modifier = Modifier.size(15.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Excel", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }
                    }

                    // Filter by Code dropdown
                    Box {
                        OutlinedButton(
                            onClick = { historyFilterMenuOpen = true },
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Icon(Icons.Default.FilterList, contentDescription = null, modifier = Modifier.size(15.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                historyFilterCode?.let { "Filtré : CODE $it" } ?: "Filtrer : Tous les CODES",
                                fontSize = 11.5.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        DropdownMenu(expanded = historyFilterMenuOpen, onDismissRequest = { historyFilterMenuOpen = false }) {
                            DropdownMenuItem(
                                text = { Text("Tous les CODES") },
                                onClick = { historyFilterCode = null; historyFilterMenuOpen = false }
                            )
                            uiState.summaries.sortedBy { it.code }.forEach { s ->
                                DropdownMenuItem(
                                    text = { Text("CODE ${s.code} (${s.description})") },
                                    onClick = { historyFilterCode = s.code; historyFilterMenuOpen = false }
                                )
                            }
                        }
                    }

                    // KPI Summary Strip
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        HistKpiBox("ARRIVAGES", "+$histInQty pcs", Formatters.formatFC(histInFC), AmberSoft, Color(0xFF92400E), Modifier.weight(1f))
                        HistKpiBox("VENTES", "-$histOutQty pcs", Formatters.formatFC(histOutFC), EmeraldSoft, Color(0xFF065F46), Modifier.weight(1f))
                        HistKpiBox("SOLDE", "${(histInQty - histOutQty).coerceAtLeast(0)} pcs", "${historyRows.size} mvt(s)", RoyalBlueSoft, RoyalBlue, Modifier.weight(1f))
                    }

                    if (historyRows.isEmpty()) {
                        Text(
                            "Aucun mouvement enregistré pour le moment.",
                            fontSize = 12.sp,
                            color = SlateMuted,
                            modifier = Modifier.padding(vertical = 12.dp)
                        )
                    } else {
                        Column(modifier = Modifier.horizontalScroll(rememberScrollState())) {
                            // Header
                            Row(
                                modifier = Modifier
                                    .background(RoyalBlueDark)
                                    .padding(vertical = 8.dp, horizontal = 8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text("TYPE", modifier = Modifier.width(78.dp), color = Color.White, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                                Text("DATE COMPLÈTE", modifier = Modifier.width(175.dp), color = Color.White, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                                Text("CODE", modifier = Modifier.width(78.dp), color = Color.White, fontSize = 10.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
                                Text("QTÉ", modifier = Modifier.width(64.dp), color = Color.White, fontSize = 10.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
                                Text("MONTANT FC/$", modifier = Modifier.width(126.dp), color = Color.White, fontSize = 10.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.End)
                                Text("NOTE", modifier = Modifier.width(135.dp).padding(start = 8.dp), color = Color.White, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                                Text("ACTIONS", modifier = Modifier.width(80.dp), color = Color.White, fontSize = 10.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
                            }
                            historyRows.forEachIndexed { idx, row ->
                                val bg = if (idx % 2 == 1) Color(0xFFF8FAFC) else Color.White
                                val dayName = Formatters.getDayNameFrench(row.dateIso).lowercase()
                                val dateColor = when (dayName) {
                                    "samedi" -> Color(0xFFB45309)
                                    "vendredi" -> RoyalBlue
                                    else -> SlateInk
                                }
                                Row(
                                    modifier = Modifier
                                        .background(bg)
                                        .padding(vertical = 6.dp, horizontal = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    when (row) {
                                        is HistoryRow.EntryRow -> {
                                            val e = row.entry
                                            val amountFC = e.quantity * e.unitPriceFC
                                            Surface(color = AmberSoft, shape = RoundedCornerShape(6.dp), modifier = Modifier.width(72.dp)) {
                                                Text("ARRIVAGE", fontSize = 9.sp, fontWeight = FontWeight.ExtraBold, color = Color(0xFF92400E), textAlign = TextAlign.Center, modifier = Modifier.padding(vertical = 3.dp))
                                            }
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Text(Formatters.formatDateFullWithDay(e.arrivalDate), modifier = Modifier.width(175.dp), fontSize = 10.5.sp, fontWeight = FontWeight.Bold, color = dateColor)
                                            Text(e.articleCode, modifier = Modifier.width(78.dp), fontSize = 11.sp, fontWeight = FontWeight.ExtraBold, color = RoyalBlue, textAlign = TextAlign.Center)
                                            Text("+${e.quantity}", modifier = Modifier.width(64.dp), fontSize = 11.sp, fontWeight = FontWeight.ExtraBold, color = Color(0xFFB45309), textAlign = TextAlign.Center)
                                            Column(modifier = Modifier.width(126.dp), horizontalAlignment = TextAlign.End) {
                                                Text(Formatters.formatFC(amountFC), fontSize = 10.5.sp, fontWeight = FontWeight.Bold, color = SlateInk)
                                                Text("≈ ${Formatters.formatUSD(amountFC / safeTaux)}", fontSize = 9.sp, color = SlateMuted)
                                            }
                                            Text(e.note.ifBlank { "-" }, modifier = Modifier.width(135.dp).padding(start = 8.dp), fontSize = 10.sp, color = SlateMuted, maxLines = 1)
                                            Row(modifier = Modifier.width(80.dp), horizontalArrangement = Arrangement.Center) {
                                                IconButton(onClick = { editingEntry = e }, modifier = Modifier.size(30.dp)) {
                                                    Icon(Icons.Default.Edit, contentDescription = "Modifier", tint = RoyalBlue, modifier = Modifier.size(16.dp))
                                                }
                                                IconButton(onClick = { deletingEntry = e }, modifier = Modifier.size(30.dp)) {
                                                    Icon(Icons.Default.Delete, contentDescription = "Supprimer", tint = CrimsonRed, modifier = Modifier.size(16.dp))
                                                }
                                            }
                                        }
                                        is HistoryRow.SaleRow -> {
                                            val s = row.sale
                                            val amountFC = s.quantitySold * s.salePriceFC
                                            Surface(color = EmeraldSoft, shape = RoundedCornerShape(6.dp), modifier = Modifier.width(72.dp)) {
                                                Text("VENTE", fontSize = 9.sp, fontWeight = FontWeight.ExtraBold, color = Color(0xFF065F46), textAlign = TextAlign.Center, modifier = Modifier.padding(vertical = 3.dp))
                                            }
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Text(Formatters.formatDateFullWithDay(s.saleDate), modifier = Modifier.width(175.dp), fontSize = 10.5.sp, fontWeight = FontWeight.Bold, color = dateColor)
                                            Text(s.articleCode, modifier = Modifier.width(78.dp), fontSize = 11.sp, fontWeight = FontWeight.ExtraBold, color = RoyalBlue, textAlign = TextAlign.Center)
                                            Text("-${s.quantitySold}", modifier = Modifier.width(64.dp), fontSize = 11.sp, fontWeight = FontWeight.ExtraBold, color = EmeraldGreen, textAlign = TextAlign.Center)
                                            Column(modifier = Modifier.width(126.dp), horizontalAlignment = TextAlign.End) {
                                                Text(Formatters.formatFC(amountFC), fontSize = 10.5.sp, fontWeight = FontWeight.Bold, color = EmeraldGreen)
                                                Text("≈ ${Formatters.formatUSD(amountFC / safeTaux)}", fontSize = 9.sp, color = SlateMuted)
                                            }
                                            Text(s.note.ifBlank { "-" }, modifier = Modifier.width(135.dp).padding(start = 8.dp), fontSize = 10.sp, color = SlateMuted, maxLines = 1)
                                            Row(modifier = Modifier.width(80.dp), horizontalArrangement = Arrangement.Center) {
                                                IconButton(onClick = { editingSale = s }, modifier = Modifier.size(30.dp)) {
                                                    Icon(Icons.Default.Edit, contentDescription = "Modifier", tint = RoyalBlue, modifier = Modifier.size(16.dp))
                                                }
                                                IconButton(onClick = { deletingSale = s }, modifier = Modifier.size(30.dp)) {
                                                    Icon(Icons.Default.Delete, contentDescription = "Supprimer", tint = CrimsonRed, modifier = Modifier.size(16.dp))
                                                }
                                            }
                                        }
                                    }
                                }
                                HorizontalDivider(color = Color(0xFFE2E8F0))
                            }
                            // Footer Totals
                            Row(
                                modifier = Modifier
                                    .background(Color(0xFFF1F5F9))
                                    .padding(vertical = 8.dp, horizontal = 8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    "TOTAUX : +$histInQty entrées / -$histOutQty ventes",
                                    modifier = Modifier.width(331.dp),
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = RoyalBlueDark
                                )
                                Text(
                                    "${(histInQty - histOutQty).coerceAtLeast(0)}",
                                    modifier = Modifier.width(64.dp),
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = RoyalBlue,
                                    textAlign = TextAlign.Center
                                )
                                Text(
                                    "Ventes : ${Formatters.formatFC(histOutFC)}",
                                    modifier = Modifier.width(261.dp).padding(start = 8.dp),
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = EmeraldGreen
                                )
                                Spacer(modifier = Modifier.width(80.dp))
                            }
                        }
                    }
                }
            }
        }

        item { Spacer(modifier = Modifier.height(14.dp)) }
    }

    editingEntry?.let { e ->
        EditEntryModal(
            entry = e,
            taux = uiState.taux,
            todayIso = uiState.todayIso,
            onDismiss = { editingEntry = null },
            onConfirm = onUpdateEntry
        )
    }
    deletingEntry?.let { e ->
        ConfirmDeleteModal(
            title = "Supprimer cet arrivage ?",
            message = "Arrivage ${e.articleCode} (+${e.quantity} pcs le ${Formatters.formatDateFullWithDay(e.arrivalDate)}).",
            onDismiss = { deletingEntry = null },
            onConfirm = { onDeleteEntry(e.id) }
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
            onConfirm = onUpdateSale
        )
    }
    deletingSale?.let { s ->
        ConfirmDeleteModal(
            title = "Supprimer cette vente ?",
            message = "Vente ${s.articleCode} (-${s.quantitySold} pcs le ${Formatters.formatDateFullWithDay(s.saleDate)}). Le stock sera recrédité.",
            onDismiss = { deletingSale = null },
            onConfirm = { onDeleteSale(s.id) }
        )
    }
}

@Composable
private fun SubTabButton(
    title: String,
    subtitle: String,
    selected: Boolean,
    activeColor: Color,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .clip(RoundedCornerShape(10.dp))
            .background(if (selected) activeColor else Color(0xFFF1F5F9))
            .clickable(onClick = onClick)
            .padding(vertical = 10.dp, horizontal = 8.dp),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(icon, contentDescription = null, tint = if (selected) Color.White else SlateMuted, modifier = Modifier.size(18.dp))
        Spacer(modifier = Modifier.width(6.dp))
        Column {
            Text(title, fontSize = 10.5.sp, fontWeight = FontWeight.ExtraBold, color = if (selected) Color.White else SlateInk, maxLines = 1)
            Text(subtitle, fontSize = 9.5.sp, color = if (selected) Color.White.copy(alpha = 0.85f) else SlateMuted, maxLines = 1)
        }
    }
}

@Composable
private fun HistKpiBox(label: String, value: String, sub: String, bg: Color, fg: Color, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .background(bg, RoundedCornerShape(10.dp))
            .padding(vertical = 8.dp, horizontal = 6.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(label, fontSize = 9.sp, fontWeight = FontWeight.ExtraBold, color = fg)
        Text(value, fontSize = 12.sp, fontWeight = FontWeight.ExtraBold, color = fg)
        Text(sub, fontSize = 9.5.sp, color = fg.copy(alpha = 0.85f))
    }
}
