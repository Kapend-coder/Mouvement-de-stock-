package com.arsene.stockcaisse.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddBox
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.ChevronLeft
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.arsene.stockcaisse.data.model.ArticleStockSummary
import com.arsene.stockcaisse.data.model.Sale
import com.arsene.stockcaisse.data.model.StockEntry
import com.arsene.stockcaisse.ui.theme.AmberGold
import com.arsene.stockcaisse.ui.theme.AmberSoft
import com.arsene.stockcaisse.ui.theme.CrimsonRed
import com.arsene.stockcaisse.ui.theme.CrimsonSoft
import com.arsene.stockcaisse.ui.theme.EmeraldGreen
import com.arsene.stockcaisse.ui.theme.EmeraldSoft
import com.arsene.stockcaisse.ui.theme.RoyalBlue
import com.arsene.stockcaisse.ui.theme.RoyalBlueSoft
import com.arsene.stockcaisse.ui.theme.SlateBorder
import com.arsene.stockcaisse.ui.theme.SlateInk
import com.arsene.stockcaisse.ui.theme.SlateMuted
import com.arsene.stockcaisse.utils.Formatters

@Composable
fun DateStepperField(
    label: String,
    valueIso: String,
    todayIso: String,
    onDateChange: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val isSaturday = Formatters.getDayNameFrench(valueIso).equals("Samedi", ignoreCase = true)
    val fullDateText = Formatters.formatDateFullWithDay(valueIso)

    Column(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Default.CalendarToday,
                    contentDescription = null,
                    tint = if (isSaturday) Color(0xFFB45309) else RoyalBlue,
                    modifier = Modifier.size(14.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(label, fontSize = 12.sp, fontWeight = FontWeight.Bold, color = SlateInk)
            }
            Surface(
                color = if (isSaturday) AmberSoft else RoyalBlueSoft,
                shape = RoundedCornerShape(6.dp),
                border = BorderStroke(1.dp, if (isSaturday) AmberGold else Color(0xFFBFDBFE))
            ) {
                Text(
                    text = fullDateText,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = if (isSaturday) Color(0xFF92400E) else RoyalBlue,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                )
            }
        }
        Spacer(modifier = Modifier.height(6.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            OutlinedButton(
                onClick = { onDateChange(Formatters.addDays(valueIso, -1)) },
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier.height(48.dp)
            ) {
                Icon(Icons.Default.ChevronLeft, contentDescription = "Jour précédent", modifier = Modifier.size(16.dp))
                Text("-1j", fontSize = 12.sp, fontWeight = FontWeight.Bold)
            }
            OutlinedTextField(
                value = valueIso,
                onValueChange = onDateChange,
                singleLine = true,
                placeholder = { Text("AAAA-MM-JJ", fontSize = 12.sp) },
                modifier = Modifier.weight(1f)
            )
            OutlinedButton(
                onClick = { onDateChange(Formatters.addDays(valueIso, 1)) },
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier.height(48.dp)
            ) {
                Text("+1j", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                Icon(Icons.Default.ChevronRight, contentDescription = "Jour suivant", modifier = Modifier.size(16.dp))
            }
        }
        if (valueIso != todayIso) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                TextButton(onClick = { onDateChange(todayIso) }) {
                    Text("Revenir à aujourd'hui (${Formatters.formatDateFull(todayIso)})", fontSize = 11.sp)
                }
            }
        }
    }
}

@Composable
fun QuickSaleDialog(
    summary: ArticleStockSummary,
    taux: Double,
    todayIso: String,
    onDismiss: () -> Unit,
    onConfirm: (qtyText: String, priceText: String, saleDate: String, note: String) -> Boolean
) {
    var qtyText by remember { mutableStateOf("1") }
    var priceText by remember { mutableStateOf(summary.unitPriceFC.toLong().toString()) }
    var saleDate by remember { mutableStateOf(todayIso) }
    var note by remember { mutableStateOf("") }

    val parsedQty = qtyText.trim().toIntOrNull() ?: 0
    val parsedPrice = priceText.replace(" ", "").replace(",", ".").toDoubleOrNull() ?: 0.0
    val totalFC = (parsedQty * parsedPrice).coerceAtLeast(0.0)
    val safeTaux = if (taux > 0) taux else 2850.0
    val overStock = parsedQty > summary.remainingStock

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.ShoppingCart, contentDescription = null, tint = EmeraldGreen)
                Spacer(modifier = Modifier.width(8.dp))
                Column {
                    Text("Vente : CODE ${summary.code}", fontWeight = FontWeight.ExtraBold, fontSize = 16.sp)
                    Text(
                        "Disponible : ${summary.remainingStock} pcs",
                        fontSize = 12.sp,
                        color = if (summary.remainingStock <= 2) CrimsonRed else EmeraldGreen,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = qtyText,
                        onValueChange = { qtyText = it },
                        label = { Text("Quantité") },
                        singleLine = true,
                        isError = overStock,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = priceText,
                        onValueChange = { priceText = it },
                        label = { Text("Prix unit. FC") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        modifier = Modifier.weight(1.2f)
                    )
                }
                if (overStock) {
                    Text(
                        "Stock insuffisant ! Maximum autorisé : ${summary.remainingStock} pcs.",
                        color = CrimsonRed,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
                DateStepperField(
                    label = "Date de la vente",
                    valueIso = saleDate,
                    todayIso = todayIso,
                    onDateChange = { saleDate = it }
                )
                OutlinedTextField(
                    value = note,
                    onValueChange = { note = it },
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
                        modifier = Modifier.padding(10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Total à encaisser :", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color(0xFF065F46))
                        Column(horizontalAlignment = Alignment.End) {
                            Text(Formatters.formatFC(totalFC), fontSize = 15.sp, fontWeight = FontWeight.ExtraBold, color = Color(0xFF065F46))
                            Text("≈ ${Formatters.formatUSD(totalFC / safeTaux)}", fontSize = 11.sp, color = Color(0xFF047857))
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { if (onConfirm(qtyText, priceText, saleDate, note)) onDismiss() },
                enabled = parsedQty > 0 && parsedPrice > 0.0 && !overStock,
                colors = ButtonDefaults.buttonColors(containerColor = EmeraldGreen)
            ) {
                Text("Valider la vente", fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Annuler") }
        }
    )
}

@Composable
fun EditEntryModal(
    entry: StockEntry,
    taux: Double,
    todayIso: String,
    onDismiss: () -> Unit,
    onConfirm: (entryId: Long, qtyText: String, priceText: String, dateIso: String, note: String) -> Boolean
) {
    var qtyText by remember { mutableStateOf(entry.quantity.toString()) }
    var priceText by remember { mutableStateOf(entry.unitPriceFC.toLong().toString()) }
    var dateIso by remember { mutableStateOf(entry.arrivalDate) }
    var note by remember { mutableStateOf(entry.note) }
    val safeTaux = if (taux > 0) taux else 2850.0
    val parsedQty = qtyText.trim().toIntOrNull() ?: 0
    val parsedPrice = priceText.replace(" ", "").replace(",", ".").toDoubleOrNull() ?: 0.0
    val totalFC = (parsedQty * parsedPrice).coerceAtLeast(0.0)

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.Edit, contentDescription = null, tint = RoyalBlue)
                Spacer(modifier = Modifier.width(8.dp))
                Text("Modifier arrivage • ${entry.articleCode}", fontWeight = FontWeight.ExtraBold, fontSize = 15.sp)
            }
        },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = qtyText,
                        onValueChange = { qtyText = it },
                        label = { Text("Quantité") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = priceText,
                        onValueChange = { priceText = it },
                        label = { Text("Prix unit. FC") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        modifier = Modifier.weight(1.2f)
                    )
                }
                DateStepperField(
                    label = "Date complète d'arrivage",
                    valueIso = dateIso,
                    todayIso = todayIso,
                    onDateChange = { dateIso = it }
                )
                OutlinedTextField(
                    value = note,
                    onValueChange = { note = it },
                    label = { Text("Bordereau / Note") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Text(
                    "Valeur arrivage : ${Formatters.formatFC(totalFC)} (≈ ${Formatters.formatUSD(totalFC / safeTaux)})",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = RoyalBlue
                )
            }
        },
        confirmButton = {
            Button(
                onClick = { if (onConfirm(entry.id, qtyText, priceText, dateIso, note)) onDismiss() },
                enabled = parsedQty > 0 && parsedPrice > 0.0,
                colors = ButtonDefaults.buttonColors(containerColor = RoyalBlue)
            ) {
                Text("Enregistrer", fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Annuler") }
        }
    )
}

@Composable
fun EditSaleModal(
    sale: Sale,
    maxAllowedQty: Int,
    taux: Double,
    todayIso: String,
    onDismiss: () -> Unit,
    onConfirm: (saleId: Long, qtyText: String, priceText: String, dateIso: String, note: String) -> Boolean
) {
    var qtyText by remember { mutableStateOf(sale.quantitySold.toString()) }
    var priceText by remember { mutableStateOf(sale.salePriceFC.toLong().toString()) }
    var dateIso by remember { mutableStateOf(sale.saleDate) }
    var note by remember { mutableStateOf(sale.note) }
    val safeTaux = if (taux > 0) taux else 2850.0
    val parsedQty = qtyText.trim().toIntOrNull() ?: 0
    val parsedPrice = priceText.replace(" ", "").replace(",", ".").toDoubleOrNull() ?: 0.0
    val totalFC = (parsedQty * parsedPrice).coerceAtLeast(0.0)
    val overLimit = parsedQty > maxAllowedQty

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.Edit, contentDescription = null, tint = EmeraldGreen)
                Spacer(modifier = Modifier.width(8.dp))
                Text("Modifier vente • ${sale.articleCode}", fontWeight = FontWeight.ExtraBold, fontSize = 15.sp)
            }
        },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = qtyText,
                        onValueChange = { qtyText = it },
                        label = { Text("Quantité (max $maxAllowedQty)") },
                        singleLine = true,
                        isError = overLimit,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = priceText,
                        onValueChange = { priceText = it },
                        label = { Text("Prix unit. FC") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        modifier = Modifier.weight(1.2f)
                    )
                }
                if (overLimit) {
                    Text(
                        "Quantité supérieure au stock disponible ($maxAllowedQty max).",
                        color = CrimsonRed,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
                DateStepperField(
                    label = "Date de vente",
                    valueIso = dateIso,
                    todayIso = todayIso,
                    onDateChange = { dateIso = it }
                )
                OutlinedTextField(
                    value = note,
                    onValueChange = { note = it },
                    label = { Text("Client / Remarque") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Text(
                    "Total vente : ${Formatters.formatFC(totalFC)} (≈ ${Formatters.formatUSD(totalFC / safeTaux)})",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = EmeraldGreen
                )
            }
        },
        confirmButton = {
            Button(
                onClick = { if (onConfirm(sale.id, qtyText, priceText, dateIso, note)) onDismiss() },
                enabled = parsedQty > 0 && parsedPrice > 0.0 && !overLimit,
                colors = ButtonDefaults.buttonColors(containerColor = EmeraldGreen)
            ) {
                Text("Enregistrer", fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Annuler") }
        }
    )
}

@Composable
fun CodeHistoryModal(
    summary: ArticleStockSummary,
    salesForCode: List<Sale>,
    taux: Double,
    onDismiss: () -> Unit,
    onEditEntry: (StockEntry) -> Unit,
    onDeleteEntry: (StockEntry) -> Unit,
    onEditSale: (Sale) -> Unit,
    onDeleteSale: (Sale) -> Unit
) {
    val safeTaux = if (taux > 0) taux else 2850.0
    Dialog(onDismissRequest = onDismiss) {
        Card(
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            modifier = Modifier.fillMaxWidth().heightIn(max = 600.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.History, contentDescription = null, tint = RoyalBlue)
                        Spacer(modifier = Modifier.width(8.dp))
                        Column {
                            Text("Historique : CODE ${summary.code}", fontWeight = FontWeight.ExtraBold, fontSize = 16.sp, color = SlateInk)
                            Text(summary.description, fontSize = 11.sp, color = SlateMuted)
                        }
                    }
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Default.Close, contentDescription = "Fermer")
                    }
                }
                Spacer(modifier = Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    MiniStatChip("Entré", "${summary.totalIn} pcs", RoyalBlueSoft, RoyalBlue, Modifier.weight(1f))
                    MiniStatChip("Vendu", "${summary.totalSold} pcs", EmeraldSoft, EmeraldGreen, Modifier.weight(1f))
                    MiniStatChip(
                        "Reste",
                        "${summary.remainingStock} pcs",
                        if (summary.remainingStock == 0) CrimsonSoft else AmberSoft,
                        if (summary.remainingStock == 0) CrimsonRed else Color(0xFF92400E),
                        Modifier.weight(1f)
                    )
                }
                Spacer(modifier = Modifier.height(12.dp))
                Column(
                    modifier = Modifier
                        .weight(1f, fill = false)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    // Entries Section
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.AddBox, contentDescription = null, tint = Color(0xFFB45309), modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            "ARRIVAGES ENREGISTRÉS (${summary.entries.size})",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = Color(0xFF92400E)
                        )
                    }
                    if (summary.entries.isEmpty()) {
                        Text("Aucun arrivage enregistré.", fontSize = 12.sp, color = SlateMuted)
                    } else {
                        summary.entries.sortedByDescending { it.arrivalDate }.forEach { entry ->
                            val montantFC = entry.quantity * entry.unitPriceFC
                            Surface(
                                color = Color(0xFFFFFBEB),
                                shape = RoundedCornerShape(10.dp),
                                border = BorderStroke(1.dp, Color(0xFFFDE68A)),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier.padding(10.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            Formatters.formatDateFullWithDay(entry.arrivalDate),
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = Color(0xFF92400E)
                                        )
                                        Text(
                                            "+${entry.quantity} pcs × ${Formatters.formatFC(entry.unitPriceFC)} = ${Formatters.formatFC(montantFC)}",
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            color = SlateInk
                                        )
                                        if (entry.note.isNotBlank()) {
                                            Text(entry.note, fontSize = 10.sp, color = SlateMuted)
                                        }
                                    }
                                    Row {
                                        IconButton(onClick = { onEditEntry(entry) }, modifier = Modifier.size(32.dp)) {
                                            Icon(Icons.Default.Edit, contentDescription = "Modifier", tint = RoyalBlue, modifier = Modifier.size(16.dp))
                                        }
                                        IconButton(onClick = { onDeleteEntry(entry) }, modifier = Modifier.size(32.dp)) {
                                            Icon(Icons.Default.Delete, contentDescription = "Supprimer", tint = CrimsonRed, modifier = Modifier.size(16.dp))
                                        }
                                    }
                                }
                            }
                        }
                    }

                    HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp))

                    // Sales Section
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.ShoppingCart, contentDescription = null, tint = EmeraldGreen, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            "VENTES ENREGISTRÉES (${salesForCode.size})",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = Color(0xFF065F46)
                        )
                    }
                    if (salesForCode.isEmpty()) {
                        Text("Aucune vente enregistrée pour ce code.", fontSize = 12.sp, color = SlateMuted)
                    } else {
                        salesForCode.sortedByDescending { it.saleDate }.forEach { sale ->
                            val montantFC = sale.quantitySold * sale.salePriceFC
                            Surface(
                                color = Color(0xFFECFDF5),
                                shape = RoundedCornerShape(10.dp),
                                border = BorderStroke(1.dp, Color(0xFFA7F3D0)),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier.padding(10.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            Formatters.formatDateFullWithDay(sale.saleDate),
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = Color(0xFF065F46)
                                        )
                                        Text(
                                            "-${sale.quantitySold} pcs × ${Formatters.formatFC(sale.salePriceFC)} = ${Formatters.formatFC(montantFC)} (≈${Formatters.formatUSD(montantFC / safeTaux)})",
                                            fontSize = 11.5.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            color = SlateInk
                                        )
                                        if (sale.note.isNotBlank()) {
                                            Text(sale.note, fontSize = 10.sp, color = SlateMuted)
                                        }
                                    }
                                    Row {
                                        IconButton(onClick = { onEditSale(sale) }, modifier = Modifier.size(32.dp)) {
                                            Icon(Icons.Default.Edit, contentDescription = "Modifier", tint = RoyalBlue, modifier = Modifier.size(16.dp))
                                        }
                                        IconButton(onClick = { onDeleteSale(sale) }, modifier = Modifier.size(32.dp)) {
                                            Icon(Icons.Default.Delete, contentDescription = "Supprimer", tint = CrimsonRed, modifier = Modifier.size(16.dp))
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
                Spacer(modifier = Modifier.height(10.dp))
                Button(
                    onClick = onDismiss,
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(containerColor = RoyalBlue)
                ) {
                    Text("Fermer")
                }
            }
        }
    }
}

@Composable
private fun MiniStatChip(
    label: String,
    value: String,
    bgColor: Color,
    fgColor: Color,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .background(bgColor, RoundedCornerShape(10.dp))
            .padding(vertical = 8.dp, horizontal = 6.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(label, fontSize = 10.sp, fontWeight = FontWeight.Bold, color = fgColor)
        Text(value, fontSize = 13.sp, fontWeight = FontWeight.ExtraBold, color = fgColor)
    }
}

@Composable
fun PasteJsonRestoreModal(
    onDismiss: () -> Unit,
    onRestoreJson: (String) -> Unit
) {
    var rawJson by remember { mutableStateOf("") }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text("Coller une sauvegarde JSON", fontWeight = FontWeight.ExtraBold, fontSize = 16.sp)
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    "Collez ici le contenu complet du fichier .json exporté depuis un téléphone Android ou un PC Windows :",
                    fontSize = 12.sp,
                    color = SlateMuted
                )
                OutlinedTextField(
                    value = rawJson,
                    onValueChange = { rawJson = it },
                    placeholder = { Text("{\"schemaVersion\": 1, ...}") },
                    minLines = 6,
                    maxLines = 10,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (rawJson.isNotBlank()) {
                        onRestoreJson(rawJson)
                        onDismiss()
                    }
                },
                enabled = rawJson.isNotBlank(),
                colors = ButtonDefaults.buttonColors(containerColor = RoyalBlue)
            ) {
                Text("Restaurer", fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Annuler") }
        }
    )
}

@Composable
fun ConfirmDeleteModal(
    title: String,
    message: String,
    confirmLabel: String = "Supprimer",
    onDismiss: () -> Unit,
    onConfirm: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.Warning, contentDescription = null, tint = CrimsonRed)
                Spacer(modifier = Modifier.width(8.dp))
                Text(title, fontWeight = FontWeight.ExtraBold, color = CrimsonRed, fontSize = 16.sp)
            }
        },
        text = { Text(message, fontSize = 13.sp, color = SlateInk) },
        confirmButton = {
            Button(
                onClick = {
                    onConfirm()
                    onDismiss()
                },
                colors = ButtonDefaults.buttonColors(containerColor = CrimsonRed)
            ) {
                Text(confirmLabel, fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            OutlinedButton(onClick = onDismiss) { Text("Annuler") }
        }
    )
}
