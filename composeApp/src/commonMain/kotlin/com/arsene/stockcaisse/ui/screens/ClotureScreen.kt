package com.arsene.stockcaisse.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Assessment
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.RestartAlt
import androidx.compose.material.icons.filled.Restore
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.TableChart
import androidx.compose.material.icons.filled.Upload
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.arsene.stockcaisse.ui.components.ConfirmDeleteModal
import com.arsene.stockcaisse.ui.components.DateStepperField
import com.arsene.stockcaisse.ui.components.PasteJsonRestoreModal
import com.arsene.stockcaisse.ui.theme.AmberGold
import com.arsene.stockcaisse.ui.theme.AmberSoft
import com.arsene.stockcaisse.ui.theme.CrimsonRed
import com.arsene.stockcaisse.ui.theme.CrimsonSoft
import com.arsene.stockcaisse.ui.theme.EmeraldGreen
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
    onExportPdf: (reportDateIso: String) -> Unit,
    onExportExcel: (reportDateIso: String) -> Unit,
    onShareWhatsApp: (reportDateIso: String) -> Unit,
    onResetWeek: () -> Unit,
    onClearAllData: () -> Unit,
    onExportBackupJson: () -> Unit,
    onImportBackupJson: () -> Unit,
    onPasteBackupJson: (String) -> Unit
) {
    var clotureDate by remember { mutableStateOf(uiState.todayIso) }
    var showResetDialog by remember { mutableStateOf(false) }
    var showClearAllDialog by remember { mutableStateOf(false) }
    var showPasteJsonModal by remember { mutableStateOf(false) }

    LaunchedEffect(uiState.todayIso) {
        if (clotureDate.isBlank() && uiState.todayIso.isNotBlank()) clotureDate = uiState.todayIso
    }

    val isSaturday = Formatters.getDayNameFrench(clotureDate).equals("Samedi", ignoreCase = true)
    val safeTaux = if (uiState.taux > 0) uiState.taux else 2850.0
    val isEmpty = uiState.summaries.isEmpty()

    val gTotalIn = if (isEmpty) 18 else uiState.summaries.sumOf { it.totalIn }
    val gTotalSold = if (isEmpty) 8 else uiState.summaries.sumOf { it.totalSold }
    val gTotalRem = if (isEmpty) 10 else uiState.summaries.sumOf { it.remainingStock }
    val gSalesFC = if (isEmpty) 200000.0 else uiState.summaries.sumOf { it.totalSalesFC }
    val gRemFC = if (isEmpty) 250000.0 else uiState.summaries.sumOf { it.remainingValueFC }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 12.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // 1. HEADER & CLOTURE DATE PICKER
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = Color.White),
                border = BorderStroke(1.dp, SlateBorder),
                shape = RoundedCornerShape(16.dp)
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Assessment, contentDescription = null, tint = RoyalBlue)
                        Spacer(modifier = Modifier.width(8.dp))
                        Column {
                            Text(
                                "CLÔTURE HEBDOMADAIRE & RAPPORTS",
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 14.5.sp,
                                color = RoyalBlueDark
                            )
                            Text(
                                "Bilan officiel du Lundi au Samedi • Export Excel, PDF Paysage & WhatsApp",
                                fontSize = 11.sp,
                                color = SlateMuted
                            )
                        }
                    }

                    DateStepperField(
                        label = "Date officielle de clôture",
                        valueIso = clotureDate,
                        todayIso = uiState.todayIso,
                        onDateChange = { clotureDate = it }
                    )

                    if (isSaturday) {
                        Surface(
                            color = AmberSoft,
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.5.dp, AmberGold),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(10.dp)) {
                                Text(
                                    "FIN SAMEDI • JOUR DE CLÔTURE OFFICIELLE",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = Color(0xFF92400E)
                                )
                                Text(
                                    "Total semaine : ${uiState.totalVendus} pcs vendues | Caisse : ${Formatters.formatFC(uiState.totalVentesFC)} (≈${Formatters.formatUSD(uiState.totalVentesUSD)}) | Reste : ${uiState.totalResteStock} pcs",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = Color(0xFF78350F)
                                )
                            }
                        }
                    }
                }
            }
        }

        // 2. EXPORT & CYCLE ACTION BUTTONS
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = Color.White),
                border = BorderStroke(1.dp, SlateBorder),
                shape = RoundedCornerShape(16.dp)
            ) {
                Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(
                            onClick = { onExportExcel(clotureDate) },
                            colors = ButtonDefaults.buttonColors(containerColor = EmeraldGreen),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.weight(1f).height(46.dp)
                        ) {
                            Icon(Icons.Default.TableChart, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("EXCEL (.XLS)", fontSize = 11.5.sp, fontWeight = FontWeight.ExtraBold)
                        }
                        Button(
                            onClick = { onExportPdf(clotureDate) },
                            colors = ButtonDefaults.buttonColors(containerColor = RoyalBlue),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.weight(1f).height(46.dp)
                        ) {
                            Icon(Icons.Default.PictureAsPdf, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("EXPORTER PDF", fontSize = 11.5.sp, fontWeight = FontWeight.ExtraBold)
                        }
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(
                            onClick = { onShareWhatsApp(clotureDate) },
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF15803D)),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.weight(1f).height(44.dp)
                        ) {
                            Icon(Icons.Default.Share, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("WHATSAPP", fontSize = 11.5.sp, fontWeight = FontWeight.ExtraBold)
                        }
                        OutlinedButton(
                            onClick = { showResetDialog = true },
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.weight(1.2f).height(44.dp)
                        ) {
                            Icon(Icons.Default.RestartAlt, contentDescription = null, tint = Color(0xFFB45309), modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Clôturer Semaine", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color(0xFF92400E))
                        }
                    }
                    OutlinedButton(
                        onClick = { showClearAllDialog = true },
                        border = BorderStroke(1.dp, CrimsonRed),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.fillMaxWidth().height(40.dp)
                    ) {
                        Icon(Icons.Default.Delete, contentDescription = null, tint = CrimsonRed, modifier = Modifier.size(15.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Vider tout (réinitialisation complète)", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = CrimsonRed)
                    }
                }
            }
        }

        // 3. COMPLETE 8-COLUMN CLOSURE TABLE
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = Color.White),
                border = BorderStroke(1.dp, SlateBorder),
                shape = RoundedCornerShape(14.dp)
            ) {
                Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            "TABLEAU OFFICIEL DE CLÔTURE (8 COLONNES)",
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 12.sp,
                            color = RoyalBlueDark
                        )
                        if (isEmpty) {
                            Surface(color = AmberSoft, shape = RoundedCornerShape(6.dp)) {
                                Text(
                                    "MODÈLE D'EXEMPLE",
                                    fontSize = 9.5.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = Color(0xFF92400E),
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                )
                            }
                        }
                    }

                    Column(modifier = Modifier.horizontalScroll(rememberScrollState())) {
                        Row(
                            modifier = Modifier
                                .background(RoyalBlueDark)
                                .padding(vertical = 9.dp, horizontal = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            ClosureHead("CODE", 88.dp)
                            ClosureHead("Début", 52.dp)
                            ClosureHead("Arrivages (Dates & Qté)", 225.dp, TextAlign.Start)
                            ClosureHead("Total Arrivé", 78.dp)
                            ClosureHead("Vendu", 60.dp)
                            ClosureHead("Clôture (Reste)", 88.dp)
                            ClosureHead("Argent Vendu (FC/$)", 135.dp, TextAlign.End)
                            ClosureHead("Valeur Reste (FC/$)", 135.dp, TextAlign.End)
                        }

                        if (isEmpty) {
                            Row(
                                modifier = Modifier
                                    .background(Color(0xFFFFFBEB))
                                    .padding(vertical = 8.dp, horizontal = 8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text("CODE 2530", modifier = Modifier.width(88.dp), fontSize = 11.5.sp, fontWeight = FontWeight.ExtraBold, color = RoyalBlue, textAlign = TextAlign.Center)
                                Text("0", modifier = Modifier.width(52.dp), fontSize = 11.sp, textAlign = TextAlign.Center)
                                Text("Lundi 06/10 (+12 pcs), Mercredi 08/10 (+6 pcs)", modifier = Modifier.width(225.dp).padding(horizontal = 4.dp), fontSize = 10.5.sp, color = SlateMuted)
                                Text("18", modifier = Modifier.width(78.dp), fontSize = 11.5.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
                                Text("8", modifier = Modifier.width(60.dp), fontSize = 11.5.sp, fontWeight = FontWeight.Bold, color = EmeraldGreen, textAlign = TextAlign.Center)
                                Text("10", modifier = Modifier.width(88.dp).background(RoyalBlueSoft, RoundedCornerShape(4.dp)).padding(vertical = 3.dp), fontSize = 12.sp, fontWeight = FontWeight.ExtraBold, color = RoyalBlue, textAlign = TextAlign.Center)
                                Column(modifier = Modifier.width(135.dp).padding(end = 6.dp), horizontalAlignment = TextAlign.End) {
                                    Text(Formatters.formatFC(200000.0), fontSize = 11.sp, fontWeight = FontWeight.Bold, color = EmeraldGreen)
                                    Text("≈ ${Formatters.formatUSD(200000.0 / safeTaux)}", fontSize = 9.5.sp, color = SlateMuted)
                                }
                                Column(modifier = Modifier.width(135.dp).padding(end = 6.dp), horizontalAlignment = TextAlign.End) {
                                    Text(Formatters.formatFC(250000.0), fontSize = 11.sp, fontWeight = FontWeight.Bold, color = SlateInk)
                                    Text("≈ ${Formatters.formatUSD(250000.0 / safeTaux)}", fontSize = 9.5.sp, color = SlateMuted)
                                }
                            }
                        } else {
                            uiState.summaries.forEachIndexed { idx, s ->
                                val bg = if (idx % 2 == 1) Color(0xFFF8FAFC) else Color.White
                                Row(
                                    modifier = Modifier
                                        .background(bg)
                                        .padding(vertical = 7.dp, horizontal = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text("CODE ${s.code}", modifier = Modifier.width(88.dp), fontSize = 11.sp, fontWeight = FontWeight.ExtraBold, color = RoyalBlue, textAlign = TextAlign.Center)
                                    Text("${s.initialStock}", modifier = Modifier.width(52.dp), fontSize = 11.sp, textAlign = TextAlign.Center, color = SlateInk)
                                    Text(s.arrivagesFormatted, modifier = Modifier.width(225.dp).padding(horizontal = 4.dp), fontSize = 10.sp, color = SlateMuted)
                                    Text("${s.totalIn}", modifier = Modifier.width(78.dp), fontSize = 11.5.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center, color = SlateInk)
                                    Text("${s.totalSold}", modifier = Modifier.width(60.dp), fontSize = 11.5.sp, fontWeight = FontWeight.Bold, color = EmeraldGreen, textAlign = TextAlign.Center)
                                    Text(
                                        "${s.remainingStock}",
                                        modifier = Modifier.width(88.dp).background(RoyalBlueSoft, RoundedCornerShape(4.dp)).padding(vertical = 3.dp),
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = if (s.remainingStock == 0) CrimsonRed else RoyalBlue,
                                        textAlign = TextAlign.Center
                                    )
                                    Column(modifier = Modifier.width(135.dp).padding(end = 6.dp), horizontalAlignment = TextAlign.End) {
                                        Text(Formatters.formatFC(s.totalSalesFC), fontSize = 11.sp, fontWeight = FontWeight.Bold, color = EmeraldGreen)
                                        Text("≈ ${Formatters.formatUSD(s.totalSalesUSD)}", fontSize = 9.5.sp, color = SlateMuted)
                                    }
                                    Column(modifier = Modifier.width(135.dp).padding(end = 6.dp), horizontalAlignment = TextAlign.End) {
                                        Text(Formatters.formatFC(s.remainingValueFC), fontSize = 11.sp, fontWeight = FontWeight.Bold, color = SlateInk)
                                        Text("≈ ${Formatters.formatUSD(s.remainingValueUSD)}", fontSize = 9.5.sp, color = SlateMuted)
                                    }
                                }
                                HorizontalDivider(color = Color(0xFFE2E8F0))
                            }
                        }

                        // TOTAUX GÉNÉRAUX Footer
                        Row(
                            modifier = Modifier
                                .background(RoyalBlue)
                                .padding(vertical = 10.dp, horizontal = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                "TOTAUX GÉNÉRAUX (FIN SAMEDI)",
                                modifier = Modifier.width(365.dp).padding(start = 6.dp),
                                fontSize = 11.5.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = AmberGold
                            )
                            Text("$gTotalIn pcs", modifier = Modifier.width(78.dp), fontSize = 11.sp, fontWeight = FontWeight.ExtraBold, color = Color.White, textAlign = TextAlign.Center)
                            Text("$gTotalSold pcs", modifier = Modifier.width(60.dp), fontSize = 11.sp, fontWeight = FontWeight.ExtraBold, color = Color(0xFFA7F3D0), textAlign = TextAlign.Center)
                            Text("$gTotalRem pcs", modifier = Modifier.width(88.dp), fontSize = 11.5.sp, fontWeight = FontWeight.ExtraBold, color = AmberGold, textAlign = TextAlign.Center)
                            Column(modifier = Modifier.width(135.dp).padding(end = 6.dp), horizontalAlignment = TextAlign.End) {
                                Text(Formatters.formatFC(gSalesFC), fontSize = 11.sp, fontWeight = FontWeight.ExtraBold, color = Color(0xFFA7F3D0))
                                Text(Formatters.formatUSD(gSalesFC / safeTaux), fontSize = 9.5.sp, color = Color(0xFFD1FAE5))
                            }
                            Column(modifier = Modifier.width(135.dp).padding(end = 6.dp), horizontalAlignment = TextAlign.End) {
                                Text(Formatters.formatFC(gRemFC), fontSize = 11.sp, fontWeight = FontWeight.ExtraBold, color = AmberGold)
                                Text(Formatters.formatUSD(gRemFC / safeTaux), fontSize = 9.5.sp, color = AmberSoft)
                            }
                        }
                    }
                }
            }
        }

        // 4. SAUVEGARDE & TRANSFERT (APK / PC)
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = Color.White),
                border = BorderStroke(1.dp, SlateBorder),
                shape = RoundedCornerShape(16.dp)
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Save, contentDescription = null, tint = RoyalBlue)
                        Spacer(modifier = Modifier.width(8.dp))
                        Column {
                            Text(
                                "SAUVEGARDE & TRANSFERT (APK ↔ PC)",
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 13.5.sp,
                                color = RoyalBlueDark
                            )
                            Text(
                                "Exportez ou restaurez toutes vos données (articles, arrivages, ventes, taux et licence) en JSON hors-ligne.",
                                fontSize = 11.sp,
                                color = SlateMuted
                            )
                        }
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(
                            onClick = onExportBackupJson,
                            colors = ButtonDefaults.buttonColors(containerColor = RoyalBlue),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.weight(1f).height(44.dp)
                        ) {
                            Icon(Icons.Default.Download, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(5.dp))
                            Text("Sauvegarder JSON", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }
                        OutlinedButton(
                            onClick = onImportBackupJson,
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.weight(1f).height(44.dp)
                        ) {
                            Icon(Icons.Default.Upload, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(5.dp))
                            Text("Restaurer JSON", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                    OutlinedButton(
                        onClick = { showPasteJsonModal = true },
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.fillMaxWidth().height(40.dp)
                    ) {
                        Icon(Icons.Default.Restore, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Coller un texte JSON (transfert rapide)", fontSize = 11.5.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        item { Spacer(modifier = Modifier.height(14.dp)) }
    }

    if (showResetDialog) {
        AlertDialog(
            onDismissRequest = { showResetDialog = false },
            title = { Text("Clôturer la semaine ?", fontWeight = FontWeight.ExtraBold) },
            text = {
                Text("Le reste en stock actuel sera reporté automatiquement comme solde d'ouverture de la nouvelle semaine, et le compteur de ventes sera remis à zéro.")
            },
            confirmButton = {
                Button(
                    onClick = {
                        onResetWeek()
                        showResetDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = RoyalBlue)
                ) { Text("Confirmer la clôture") }
            },
            dismissButton = {
                TextButton(onClick = { showResetDialog = false }) { Text("Annuler") }
            }
        )
    }

    if (showClearAllDialog) {
        ConfirmDeleteModal(
            title = "Vider toutes les données ?",
            message = "Attention : cette action irréversible efface tous les articles, arrivages et ventes enregistrés localement. Pensez à exporter une sauvegarde JSON avant !",
            confirmLabel = "Tout effacer",
            onDismiss = { showClearAllDialog = false },
            onConfirm = onClearAllData
        )
    }

    if (showPasteJsonModal) {
        PasteJsonRestoreModal(
            onDismiss = { showPasteJsonModal = false },
            onRestoreJson = onPasteBackupJson
        )
    }
}

@Composable
private fun ClosureHead(text: String, width: androidx.compose.ui.unit.Dp, align: TextAlign = TextAlign.Center) {
    Text(
        text = text,
        modifier = Modifier.width(width).padding(horizontal = 4.dp),
        fontSize = 10.5.sp,
        fontWeight = FontWeight.ExtraBold,
        color = Color.White,
        textAlign = align
    )
}
