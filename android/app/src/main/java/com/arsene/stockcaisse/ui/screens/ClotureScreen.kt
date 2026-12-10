package com.arsene.stockcaisse.ui.screens

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.arsene.stockcaisse.ui.theme.*
import com.arsene.stockcaisse.ui.viewmodel.StockViewModel
import com.arsene.stockcaisse.utils.PdfGenerator
import com.arsene.stockcaisse.utils.WhatsAppSharer
import java.io.File

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ClotureScreen(
    viewModel: StockViewModel
) {
    val state by viewModel.uiState.collectAsState()
    val context = LocalContext.current

    var showResetDialog by remember { mutableStateOf(false) }
    var generatedPdfFile by remember { mutableStateOf<File?>(null) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = "CLÔTURE DE SEMAINE",
                            fontSize = 17.sp,
                            fontWeight = FontWeight.Black,
                            color = Color.White
                        )
                        Text(
                            text = "Bilan hebdomadaire, PDF & WhatsApp",
                            fontSize = 11.sp,
                            color = Color(0xFFBFDBFE)
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = RoyalBlue)
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .background(SlateBackground)
                .padding(14.dp)
        ) {
            // Carte Totaux Clôture
            Card(
                colors = CardDefaults.cardColors(containerColor = RoyalBlue),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth(),
                elevation = CardDefaults.cardElevation(3.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "RÉSUMÉ GÉNÉRAL DE LA SEMAINE",
                        fontWeight = FontWeight.Black,
                        fontSize = 12.sp,
                        color = AmberGold
                    )
                    Spacer(modifier = Modifier.height(10.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text("Total Caisses Ventes :", fontSize = 11.sp, color = Color.White.copy(alpha = 0.8f))
                            Text(
                                text = viewModel.formatFC(state.grandTotalSalesFC),
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Black,
                                color = Color.White
                            )
                            Text(
                                text = "~ ${viewModel.formatUSD(state.grandTotalSalesUSD)}",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = AmberGold
                            )
                        }

                        Column(horizontalAlignment = Alignment.End) {
                            Text("Valeur Stock Restant :", fontSize = 11.sp, color = Color.White.copy(alpha = 0.8f))
                            Text(
                                text = viewModel.formatFC(state.grandTotalRemainingFC),
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Black,
                                color = Color.White
                            )
                            Text(
                                text = "~ ${viewModel.formatUSD(state.grandTotalRemainingUSD)}",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF93C5FD)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))
                    HorizontalDivider(color = Color.White.copy(alpha = 0.2f))
                    Spacer(modifier = Modifier.height(8.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Articles gérés : ${state.summaries.size}", fontSize = 11.sp, color = Color.White)
                        Text("Total vendus : ${state.totalSold} pcs", fontSize = 11.sp, color = Color.White, fontWeight = FontWeight.Bold)
                        Text("Stock restant : ${state.totalRemainingStock} pcs", fontSize = 11.sp, color = AmberGold, fontWeight = FontWeight.Bold)
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Actions d'Export : PDF & WhatsApp
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // Bouton EXPORTER EN PDF
                Button(
                    onClick = {
                        if (state.summaries.isEmpty()) {
                            Toast.makeText(context, "Aucune donnée à exporter", Toast.LENGTH_SHORT).show()
                            return@Button
                        }
                        try {
                            val pdf = PdfGenerator.generateStockCloturePdf(
                                context = context,
                                summaries = state.summaries,
                                taux = state.taux,
                                grandTotalSalesFC = state.grandTotalSalesFC,
                                grandTotalSalesUSD = state.grandTotalSalesUSD,
                                grandTotalRemainingFC = state.grandTotalRemainingFC,
                                grandTotalRemainingUSD = state.grandTotalRemainingUSD
                            )
                            generatedPdfFile = pdf
                            Toast.makeText(context, "PDF généré avec succès dans vos documents !", Toast.LENGTH_LONG).show()
                        } catch (e: Exception) {
                            Toast.makeText(context, "Erreur génération PDF : ${e.message}", Toast.LENGTH_SHORT).show()
                        }
                    },
                    modifier = Modifier.weight(1f).height(46.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = AmberGold, contentColor = TextPrimary),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Icon(Icons.Default.PictureAsPdf, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("EXPORTER PDF", fontWeight = FontWeight.Black, fontSize = 11.sp)
                }

                // Bouton PARTAGER SUR WHATSAPP
                Button(
                    onClick = {
                        if (state.summaries.isEmpty()) {
                            Toast.makeText(context, "Aucune donnée à partager", Toast.LENGTH_SHORT).show()
                            return@Button
                        }
                        WhatsAppSharer.shareSummaryOnWhatsApp(
                            context = context,
                            summaries = state.summaries,
                            taux = state.taux,
                            grandTotalSalesFC = state.grandTotalSalesFC,
                            grandTotalSalesUSD = state.grandTotalSalesUSD,
                            grandTotalRemainingFC = state.grandTotalRemainingFC,
                            grandTotalRemainingUSD = state.grandTotalRemainingUSD
                        )
                    },
                    modifier = Modifier.weight(1f).height(46.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = EmeraldGreen),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Icon(Icons.Default.Share, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("WHATSAPP", fontWeight = FontWeight.Black, fontSize = 11.sp)
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Bouton Partage Fichier PDF si déjà généré
            generatedPdfFile?.let { pdfFile ->
                OutlinedButton(
                    onClick = { WhatsAppSharer.sharePdfFile(context, pdfFile) },
                    modifier = Modifier.fillMaxWidth().height(40.dp),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Icon(Icons.Default.Send, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Envoyer le fichier PDF officiel généré", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                }
                Spacer(modifier = Modifier.height(8.dp))
            }

            // Tableau de synthèse par article
            Text(
                text = "DÉTAIL PAR ARTICLE",
                fontSize = 11.sp,
                fontWeight = FontWeight.ExtraBold,
                color = TextSecondary
            )

            Spacer(modifier = Modifier.height(6.dp))

            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                items(state.summaries) { item ->
                    Card(
                        shape = RoundedCornerShape(10.dp),
                        colors = CardDefaults.cardColors(containerColor = Color.White),
                        elevation = CardDefaults.cardElevation(1.dp)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(10.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Surface(color = RoyalBlue, shape = RoundedCornerShape(4.dp)) {
                                        Text(
                                            text = item.code,
                                            color = Color.White,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 10.sp,
                                            modifier = Modifier.padding(horizontal = 5.dp, vertical = 2.dp)
                                        )
                                    }
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(item.description, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                                }
                                Spacer(modifier = Modifier.height(3.dp))
                                Text(
                                    "Début : ${item.initialStock} | Vendu : ${item.totalSold} | Clôture : ${item.remainingStock} pcs",
                                    fontSize = 10.sp,
                                    color = TextSecondary
                                )
                            }

                            Column(horizontalAlignment = Alignment.End) {
                                Text(
                                    text = viewModel.formatFC(item.totalSalesFC),
                                    fontWeight = FontWeight.Black,
                                    fontSize = 12.sp,
                                    color = EmeraldGreen
                                )
                                Text(
                                    text = "Reste: ${viewModel.formatFC(item.remainingValueFC)}",
                                    fontSize = 10.sp,
                                    color = TextSecondary
                                )
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Bouton Réinitialiser le cycle hebdomadaire
            OutlinedButton(
                onClick = { showResetDialog = true },
                modifier = Modifier.fillMaxWidth().height(42.dp),
                shape = RoundedCornerShape(10.dp),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = DangerRed)
            ) {
                Icon(Icons.Default.Refresh, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("RÉINITIALISER LE CYCLE HEBDOMADAIRE", fontSize = 11.sp, fontWeight = FontWeight.Bold)
            }
        }
    }

    // Confirmation Réinitialisation Semaine
    if (showResetDialog) {
        AlertDialog(
            onDismissRequest = { showResetDialog = false },
            title = { Text("Clôturer et Démarrer une Nouvelle Semaine ?", fontWeight = FontWeight.Bold) },
            text = {
                Text(
                    "Cette action réinitialise le compteur des ventes de la semaine écoulée. " +
                    "Assurez-vous d'avoir exporté votre PDF ou partagé le bilan sur WhatsApp.",
                    fontSize = 12.sp
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.resetWeeklyCycle()
                        showResetDialog = false
                        Toast.makeText(context, "Nouvelle semaine démarrée avec succès !", Toast.LENGTH_SHORT).show()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = DangerRed)
                ) {
                    Text("Oui, Démarrer Nouvelle Semaine")
                }
            },
            dismissButton = {
                TextButton(onClick = { showResetDialog = false }) {
                    Text("Annuler")
                }
            }
        )
    }
}
