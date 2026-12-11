package com.arsene.stockcaisse.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.RestartAlt
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.TableChart
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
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

@Composable
fun ClotureScreen(
    uiState: StockUiState,
    onExportPdf: () -> Unit,
    onExportExcel: () -> Unit,
    onShareWhatsApp: () -> Unit,
    onResetWeek: () -> Unit
) {
    var showResetConfirm by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = RoyalBlueDark),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "CLÔTURE DE SEMAINE • FIN SAMEDI",
                        color = AmberGold,
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp
                    )
                    Text(
                        text = Formatters.formatDateFullWithDay(uiState.todayIso),
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp
                    )
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .background(Color.White.copy(alpha = 0.12f), RoundedCornerShape(10.dp))
                                .padding(10.dp)
                        ) {
                            Text("TOTAL ARGENT VENDU", color = EmeraldSoft, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                            Text(Formatters.formatFC(uiState.totalVentesFC), color = Color.White, fontWeight = FontWeight.ExtraBold, fontSize = 15.sp)
                            Text("~ ${Formatters.formatUSD(uiState.totalVentesUSD)}", color = AmberSoft, fontSize = 12.sp)
                            Text("${uiState.totalVendus} articles vendus", color = Color(0xFFCBD5E1), fontSize = 11.sp)
                        }
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .background(Color.White.copy(alpha = 0.12f), RoundedCornerShape(10.dp))
                                .padding(10.dp)
                        ) {
                            Text("VALEUR STOCK RESTANT", color = RoyalBlueSoft, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                            Text(Formatters.formatFC(uiState.totalValeurResteFC), color = Color.White, fontWeight = FontWeight.ExtraBold, fontSize = 15.sp)
                            Text("~ ${Formatters.formatUSD(uiState.totalValeurResteUSD)}", color = AmberSoft, fontSize = 12.sp)
                            Text("${uiState.totalResteStock} articles en rayon", color = Color(0xFFCBD5E1), fontSize = 11.sp)
                        }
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
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "RÉCAPITULATIF JOURNALIER (LUNDI AU SAMEDI)",
                        color = RoyalBlueDark,
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp
                    )
                    uiState.weekDays.forEach { day ->
                        val bg = if (day.isSaturday) AmberSoft else Color(0xFFF8FAFC)
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(bg, RoundedCornerShape(8.dp))
                                .padding(horizontal = 10.dp, vertical = 8.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(
                                    text = if (day.isSaturday) "Samedi ${day.fullDateFr} (Clôture)" else "${day.dayName} ${day.fullDateFr}",
                                    fontWeight = FontWeight.Bold,
                                    color = if (day.isSaturday) Color(0xFF92400E) else SlateInk,
                                    fontSize = 13.sp
                                )
                                Text(
                                    text = "${day.piecesSold} articles vendus",
                                    color = SlateMuted,
                                    fontSize = 11.sp
                                )
                            }
                            Column(horizontalAlignment = Alignment.End) {
                                Text(
                                    text = Formatters.formatFC(day.totalFC),
                                    fontWeight = FontWeight.Bold,
                                    color = EmeraldGreen,
                                    fontSize = 13.sp
                                )
                                Text(
                                    text = Formatters.formatUSD(day.totalFC / uiState.taux),
                                    color = SlateMuted,
                                    fontSize = 11.sp
                                )
                            }
                        }
                    }
                }
            }
        }

        item {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                    Button(
                        onClick = onExportPdf,
                        modifier = Modifier.weight(1f).height(48.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = CrimsonRed),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Icon(Icons.Default.PictureAsPdf, contentDescription = null)
                        Spacer(Modifier.width(6.dp))
                        Text("EXPORTER EN PDF", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                    }
                    Button(
                        onClick = onExportExcel,
                        modifier = Modifier.weight(1f).height(48.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = EmeraldGreen),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Icon(Icons.Default.TableChart, contentDescription = null)
                        Spacer(Modifier.width(6.dp))
                        Text("EXPORTER EXCEL", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                    }
                }
                Button(
                    onClick = onShareWhatsApp,
                    modifier = Modifier.fillMaxWidth().height(48.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF16A34A)),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Icon(Icons.Default.Share, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text("PARTAGER SUR WHATSAPP", fontWeight = FontWeight.Bold)
                }
                OutlinedButton(
                    onClick = { showResetConfirm = true },
                    modifier = Modifier.fillMaxWidth().height(46.dp),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Icon(Icons.Default.RestartAlt, contentDescription = null, tint = CrimsonRed)
                    Spacer(Modifier.width(6.dp))
                    Text("CLÔTURER ET DÉMARRER NOUVELLE SEMAINE", color = CrimsonRed, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                }
            }
        }

        item {
            Text(
                text = "BILAN PAR ARTICLE (DÉBUT • VENDUS • CLÔTURE)",
                fontWeight = FontWeight.Bold,
                color = RoyalBlueDark,
                fontSize = 13.sp
            )
        }

        items(uiState.summaries, key = { it.code }) { item ->
            Card(
                colors = CardDefaults.cardColors(containerColor = Color.White),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth().border(1.dp, SlateBorder, RoundedCornerShape(12.dp))
            ) {
                Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("${item.code} — ${item.description}", fontWeight = FontWeight.Bold, color = SlateInk, fontSize = 14.sp)
                            Text("Arrivage : ${item.arrivalDateLabel}", color = SlateMuted, fontSize = 11.sp)
                        }
                        Text(
                            text = Formatters.formatFC(item.totalSalesFC),
                            fontWeight = FontWeight.ExtraBold,
                            color = EmeraldGreen,
                            fontSize = 13.sp
                        )
                    }
                    HorizontalDivider(color = SlateBorder.copy(alpha = 0.5f))
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("Début : ${item.initialStock} pcs", fontSize = 12.sp, color = SlateMuted)
                        Text("Vendus : ${item.totalSold} pcs", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = RoyalBlue)
                        Text("Reste : ${item.remainingStock} pcs", fontSize = 12.sp, fontWeight = FontWeight.ExtraBold, color = SlateInk)
                    }
                }
            }
        }
    }

    if (showResetConfirm) {
        AlertDialog(
            onDismissRequest = { showResetConfirm = false },
            title = { Text("Clôturer la semaine en cours ?") },
            text = {
                Text(
                    "Le stock restant actuel deviendra le stock initial de la semaine suivante et le compteur des ventes hebdomadaires sera remis à zéro. Pensez à exporter le PDF/Excel avant de confirmer."
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        onResetWeek()
                        showResetConfirm = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = CrimsonRed)
                ) { Text("Confirmer la clôture") }
            },
            dismissButton = {
                TextButton(onClick = { showResetConfirm = false }) { Text("Annuler") }
            }
        )
    }
}
