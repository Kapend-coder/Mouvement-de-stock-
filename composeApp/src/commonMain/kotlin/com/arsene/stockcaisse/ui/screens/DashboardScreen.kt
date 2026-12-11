package com.arsene.stockcaisse.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddShoppingCart
import androidx.compose.material.icons.filled.CurrencyExchange
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.TableChart
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.arsene.stockcaisse.data.model.ArticleStockSummary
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
import com.arsene.stockcaisse.ui.viewmodel.StockUiState
import com.arsene.stockcaisse.utils.Formatters

@Composable
fun DashboardScreen(
    uiState: StockUiState,
    onUpdateTaux: (String) -> Unit,
    onSearchChange: (String) -> Unit,
    onSellOne: (ArticleStockSummary) -> Unit,
    onSellCustom: (ArticleStockSummary, String, String?, String) -> Boolean,
    onDeleteArticle: (String) -> Unit,
    onExportExcel: () -> Unit
) {
    var showTauxDialog by remember { mutableStateOf(false) }
    var customSaleTarget by remember { mutableStateOf<ArticleStockSummary?>(null) }
    var deleteConfirmTarget by remember { mutableStateOf<ArticleStockSummary?>(null) }

    val filtered = remember(uiState.summaries, uiState.searchQuery) {
        val q = uiState.searchQuery.trim()
        if (q.isEmpty()) uiState.summaries
        else uiState.summaries.filter {
            it.code.contains(q, ignoreCase = true) ||
                it.description.contains(q, ignoreCase = true) ||
                it.arrivalDateLabel.contains(q, ignoreCase = true)
        }
    }

    val horizontalTableScroll = rememberScrollState()

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(12.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = RoyalBlue),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "TABLEAU DE BORD • ${Formatters.formatDateFullWithDay(uiState.todayIso)}",
                                color = AmberGold,
                                fontWeight = FontWeight.Bold,
                                fontSize = 11.sp
                            )
                            Text(
                                text = "1 $ = ${Formatters.formatFC(uiState.taux)}",
                                color = Color.White,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 18.sp
                            )
                        }
                        FilledTonalButton(
                            onClick = { showTauxDialog = true },
                            colors = ButtonDefaults.filledTonalButtonColors(
                                containerColor = AmberGold,
                                contentColor = SlateInk
                            )
                        ) {
                            Icon(Icons.Default.CurrencyExchange, contentDescription = null)
                            Spacer(Modifier.width(6.dp))
                            Text("Taux", fontWeight = FontWeight.Bold)
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        KpiBox(
                            modifier = Modifier.weight(1f),
                            label = "Ventes Caisse",
                            mainValue = Formatters.formatFC(uiState.totalVentesFC),
                            subValue = "~ ${Formatters.formatUSD(uiState.totalVentesUSD)}",
                            accent = EmeraldSoft
                        )
                        KpiBox(
                            modifier = Modifier.weight(1f),
                            label = "Stock Restant",
                            mainValue = "${uiState.totalResteStock} pcs",
                            subValue = Formatters.formatUSD(uiState.totalValeurResteUSD),
                            accent = RoyalBlueSoft
                        )
                    }
                }
            }
        }

        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = Color.White),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth().border(1.dp, SlateBorder, RoundedCornerShape(14.dp))
            ) {
                Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = "SUIVI HEBDOMADAIRE (DU LUNDI AU SAMEDI)",
                        color = RoyalBlueDark,
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        uiState.weekDays.forEach { day ->
                            val bg = when {
                                day.isSaturday -> AmberSoft
                                day.isToday -> RoyalBlueSoft
                                else -> Color(0xFFF8FAFC)
                            }
                            Column(
                                modifier = Modifier
                                    .width(126.dp)
                                    .background(bg, RoundedCornerShape(10.dp))
                                    .border(1.dp, if (day.isSaturday) AmberGold else SlateBorder, RoundedCornerShape(10.dp))
                                    .padding(8.dp)
                            ) {
                                Text(
                                    text = if (day.isSaturday) "${day.dayName} (Clôture)" else day.dayName,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 11.sp,
                                    color = if (day.isSaturday) Color(0xFF92400E) else RoyalBlueDark
                                )
                                Text(text = day.fullDateFr, fontSize = 10.sp, color = SlateMuted)
                                Spacer(Modifier.height(4.dp))
                                Text(
                                    text = "${day.piecesSold} pcs vendues",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 12.sp,
                                    color = SlateInk
                                )
                                Text(
                                    text = Formatters.formatFC(day.totalFC),
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = EmeraldGreen
                                )
                            }
                        }
                    }
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(RoyalBlueDark, RoundedCornerShape(10.dp))
                            .padding(horizontal = 10.dp, vertical = 8.dp),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "FIN SAMEDI : ${uiState.totalVendus} vendus | ${Formatters.formatFC(uiState.totalVentesFC)}",
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            fontSize = 11.sp
                        )
                        Text(
                            text = "Reste : ${uiState.totalResteStock} pcs",
                            color = AmberGold,
                            fontWeight = FontWeight.Bold,
                            fontSize = 11.sp
                        )
                    }
                }
            }
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedTextField(
                    value = uiState.searchQuery,
                    onValueChange = onSearchChange,
                    placeholder = { Text("Rechercher code, article, date...") },
                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                    singleLine = true,
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(12.dp)
                )
                OutlinedButton(
                    onClick = onExportExcel,
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Icon(Icons.Default.TableChart, contentDescription = null, tint = EmeraldGreen)
                    Spacer(Modifier.width(4.dp))
                    Text("Excel", color = EmeraldGreen, fontWeight = FontWeight.Bold)
                }
            }
        }

        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(horizontalTableScroll)
                    .background(RoyalBlueDark, RoundedCornerShape(topStart = 10.dp, topEnd = 10.dp))
                    .padding(vertical = 9.dp, horizontal = 8.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    ExcelHeaderCell("CODE", 78.dp)
                    ExcelHeaderCell("ARTICLE & ARRIVAGE", 190.dp)
                    ExcelHeaderCell("INIT", 50.dp, TextAlign.Center)
                    ExcelHeaderCell("VENDU", 56.dp, TextAlign.Center)
                    ExcelHeaderCell("RESTE", 56.dp, TextAlign.Center)
                    ExcelHeaderCell("PRIX (FC / $)", 125.dp, TextAlign.End)
                    ExcelHeaderCell("RECETTES FC", 115.dp, TextAlign.End)
                    ExcelHeaderCell("VENTES RAPIDES", 170.dp, TextAlign.Center)
                }
            }
        }

        if (filtered.isEmpty()) {
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = Color.White)
                ) {
                    Text(
                        text = "Aucun article trouvé. Ajoutez votre premier arrivage dans l'onglet « Entrée Stock ».",
                        modifier = Modifier.padding(20.dp),
                        color = SlateMuted
                    )
                }
            }
        } else {
            itemsIndexed(filtered, key = { _, item -> item.code }) { index, item ->
                val rowBg = if (index % 2 == 0) Color.White else Color(0xFFF8FAFC)
                val stockBg = when {
                    item.remainingStock == 0 -> CrimsonSoft
                    item.remainingStock <= 3 -> AmberSoft
                    else -> EmeraldSoft
                }
                val stockInk = when {
                    item.remainingStock == 0 -> CrimsonRed
                    item.remainingStock <= 3 -> Color(0xFF92400E)
                    else -> EmeraldGreen
                }

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(horizontalTableScroll)
                        .background(rowBg)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 7.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = item.code,
                            modifier = Modifier.width(78.dp),
                            fontWeight = FontWeight.ExtraBold,
                            color = RoyalBlueDark,
                            fontSize = 13.sp
                        )
                        Column(modifier = Modifier.width(190.dp).padding(end = 6.dp)) {
                            Text(
                                text = item.description,
                                fontWeight = FontWeight.SemiBold,
                                color = SlateInk,
                                fontSize = 13.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "Arrivage : ${item.arrivalDateLabel}",
                                color = SlateMuted,
                                fontSize = 10.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Text(
                            text = item.initialStock.toString(),
                            modifier = Modifier.width(50.dp),
                            textAlign = TextAlign.Center,
                            fontSize = 13.sp
                        )
                        Text(
                            text = item.totalSold.toString(),
                            modifier = Modifier.width(56.dp),
                            textAlign = TextAlign.Center,
                            fontWeight = FontWeight.Bold,
                            color = RoyalBlue,
                            fontSize = 13.sp
                        )
                        Box(
                            modifier = Modifier
                                .width(56.dp)
                                .background(stockBg, RoundedCornerShape(6.dp))
                                .padding(vertical = 3.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = item.remainingStock.toString(),
                                fontWeight = FontWeight.ExtraBold,
                                color = stockInk,
                                fontSize = 13.sp
                            )
                        }
                        Column(modifier = Modifier.width(125.dp), horizontalAlignment = Alignment.End) {
                            Text(
                                text = Formatters.formatFC(item.unitPriceFC),
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 12.sp
                            )
                            Text(
                                text = Formatters.formatUSD(item.unitPriceFC / uiState.taux),
                                color = SlateMuted,
                                fontSize = 10.sp
                            )
                        }
                        Text(
                            text = Formatters.formatFC(item.totalSalesFC),
                            modifier = Modifier.width(115.dp).padding(end = 6.dp),
                            textAlign = TextAlign.End,
                            fontWeight = FontWeight.Bold,
                            color = EmeraldGreen,
                            fontSize = 12.sp
                        )
                        Row(
                            modifier = Modifier.width(170.dp),
                            horizontalArrangement = Arrangement.spacedBy(4.dp, Alignment.CenterHorizontally),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Button(
                                onClick = { onSellOne(item) },
                                enabled = item.remainingStock > 0,
                                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = RoyalBlue),
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                Text("-1", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                            }
                            FilledTonalButton(
                                onClick = { customSaleTarget = item },
                                enabled = item.remainingStock > 0,
                                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp),
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                Icon(Icons.Default.AddShoppingCart, contentDescription = "Vente", modifier = Modifier.width(15.dp))
                            }
                            IconButton(onClick = { deleteConfirmTarget = item }) {
                                Icon(Icons.Default.DeleteOutline, contentDescription = "Supprimer", tint = CrimsonRed)
                            }
                        }
                    }
                    HorizontalDivider(color = SlateBorder.copy(alpha = 0.5f))
                }
            }
        }
    }

    if (showTauxDialog) {
        var input by remember { mutableStateOf(uiState.taux.toLong().toString()) }
        AlertDialog(
            onDismissRequest = { showTauxDialog = false },
            title = { Text("Taux de change du jour") },
            text = {
                OutlinedTextField(
                    value = input,
                    onValueChange = { input = it },
                    label = { Text("1 Dollar ($) en FC") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true
                )
            },
            confirmButton = {
                Button(onClick = {
                    onUpdateTaux(input)
                    showTauxDialog = false
                }) { Text("Valider") }
            },
            dismissButton = {
                TextButton(onClick = { showTauxDialog = false }) { Text("Annuler") }
            }
        )
    }

    customSaleTarget?.let { item ->
        var qtyInput by remember { mutableStateOf("1") }
        var priceInput by remember { mutableStateOf(item.unitPriceFC.toLong().toString()) }
        var noteInput by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { customSaleTarget = null },
            title = { Text("Vendre ${item.code} (${item.remainingStock} dispos)") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(item.description, fontWeight = FontWeight.SemiBold)
                    OutlinedTextField(
                        value = qtyInput,
                        onValueChange = { qtyInput = it },
                        label = { Text("Quantité vendue") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true
                    )
                    OutlinedTextField(
                        value = priceInput,
                        onValueChange = { priceInput = it },
                        label = { Text("Prix unitaire (FC)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true
                    )
                    OutlinedTextField(
                        value = noteInput,
                        onValueChange = { noteInput = it },
                        label = { Text("Note client (optionnel)") },
                        singleLine = true
                    )
                }
            },
            confirmButton = {
                Button(onClick = {
                    if (onSellCustom(item, qtyInput, priceInput, noteInput)) {
                        customSaleTarget = null
                    }
                }) { Text("Enregistrer vente") }
            },
            dismissButton = {
                TextButton(onClick = { customSaleTarget = null }) { Text("Annuler") }
            }
        )
    }

    deleteConfirmTarget?.let { item ->
        AlertDialog(
            onDismissRequest = { deleteConfirmTarget = null },
            title = { Text("Supprimer ${item.code} ?") },
            text = { Text("L'article « ${item.description} » et ses ventes associées seront supprimés.") },
            confirmButton = {
                Button(
                    onClick = {
                        onDeleteArticle(item.code)
                        deleteConfirmTarget = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = CrimsonRed)
                ) { Text("Supprimer") }
            },
            dismissButton = {
                TextButton(onClick = { deleteConfirmTarget = null }) { Text("Annuler") }
            }
        )
    }
}

@Composable
private fun KpiBox(
    modifier: Modifier,
    label: String,
    mainValue: String,
    subValue: String,
    accent: Color
) {
    Column(
        modifier = modifier
            .background(Color.White.copy(alpha = 0.14f), RoundedCornerShape(10.dp))
            .padding(10.dp)
    ) {
        Text(text = label, color = accent, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
        Text(text = mainValue, color = Color.White, fontSize = 15.sp, fontWeight = FontWeight.ExtraBold)
        Text(text = subValue, color = Color(0xFFE2E8F0), fontSize = 11.sp)
    }
}

@Composable
private fun ExcelHeaderCell(
    text: String,
    width: Dp,
    align: TextAlign = TextAlign.Start
) {
    Text(
        text = text,
        modifier = Modifier.width(width),
        color = Color.White,
        fontWeight = FontWeight.Bold,
        fontSize = 11.sp,
        textAlign = align
    )
}
