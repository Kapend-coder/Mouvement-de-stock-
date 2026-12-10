package com.arsene.stockcaisse.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.arsene.stockcaisse.data.model.ArticleStockSummary
import com.arsene.stockcaisse.ui.theme.*
import com.arsene.stockcaisse.ui.viewmodel.StockViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DashboardScreen(
    viewModel: StockViewModel,
    onNavigateToAddEntry: () -> Unit
) {
    val state by viewModel.uiState.collectAsState()

    var showTauxDialog by remember { mutableStateOf(false) }
    var tempTauxText by remember { mutableStateOf("") }
    var isExcelMode by remember { mutableStateOf(true) } // Mode Liste Excel par défaut

    var selectedArticleForSale by remember { mutableStateOf<ArticleStockSummary?>(null) }
    var saleQuantityText by remember { mutableStateOf("1") }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = "STOCK & CAISSE PRO",
                            fontSize = 17.sp,
                            fontWeight = FontWeight.Black,
                            color = Color.White
                        )
                        Text(
                            text = "Tableau de Bord • Du Lundi au Samedi",
                            fontSize = 11.sp,
                            color = Color(0xFFBFDBFE)
                        )
                    }
                },
                actions = {
                    // Toggle Mode Liste Excel / Cartes
                    IconButton(onClick = { isExcelMode = !isExcelMode }) {
                        Icon(
                            if (isExcelMode) Icons.Default.ViewList else Icons.Default.GridView,
                            contentDescription = "Changer affichage",
                            tint = Color.White
                        )
                    }

                    // Bouton Taux du jour
                    FilledTonalButton(
                        onClick = {
                            tempTauxText = state.taux.toInt().toString()
                            showTauxDialog = true
                        },
                        colors = ButtonDefaults.filledTonalButtonColors(
                            containerColor = AmberGold,
                            contentColor = TextPrimary
                        ),
                        shape = RoundedCornerShape(10.dp),
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp)
                    ) {
                        Icon(Icons.Default.AttachMoney, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(2.dp))
                        Text(
                            text = "${state.taux.toInt()} FC",
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = RoyalBlue)
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = onNavigateToAddEntry,
                containerColor = RoyalBlue,
                contentColor = Color.White,
                shape = RoundedCornerShape(16.dp)
            ) {
                Row(modifier = Modifier.padding(horizontal = 14.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Add, contentDescription = "Nouvel arrivage")
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Nouvel arrivage", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                }
            }
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .background(SlateBackground)
                .padding(horizontal = 14.dp, vertical = 8.dp)
        ) {
            // Cartes de synthèse financière
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // Total Ventes
                Card(
                    modifier = Modifier.weight(1f),
                    colors = CardDefaults.cardColors(containerColor = EmeraldLight),
                    shape = RoundedCornerShape(14.dp),
                    elevation = CardDefaults.cardElevation(2.dp)
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text("CAISSE VENTES SEMAINE", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = EmeraldGreen)
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = viewModel.formatFC(state.grandTotalSalesFC),
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Black,
                            color = TextPrimary
                        )
                        Text(
                            text = "~ ${viewModel.formatUSD(state.grandTotalSalesUSD)} (${state.totalSold} vendus)",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = EmeraldGreen
                        )
                    }
                }

                // Valeur Stock Restant
                Card(
                    modifier = Modifier.weight(1f),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    shape = RoundedCornerShape(14.dp),
                    elevation = CardDefaults.cardElevation(2.dp)
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text("VALEUR STOCK RESTANT", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = RoyalBlue)
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = viewModel.formatFC(state.grandTotalRemainingFC),
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Black,
                            color = TextPrimary
                        )
                        Text(
                            text = "~ ${viewModel.formatUSD(state.grandTotalRemainingUSD)} (${state.totalRemainingStock} pcs)",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = AmberDark
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Bandeau Hebdomadaire Lundi au Samedi (Focus Samedi Clôture)
            Surface(
                color = AmberGold.copy(alpha = 0.15f),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "📅 Du Lundi au Samedi",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextPrimary
                    )
                    Text(
                        text = "Fin Samedi : Clôture Officielle",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Black,
                        color = AmberDark
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // En-tête de section avec indicateur mode
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = if (isExcelMode) "LISTE EXCEL DES CODES (${state.summaries.size})" else "ARTICLES EN BOUTIQUE (${state.summaries.size})",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = TextSecondary
                )
                Text(
                    text = "${state.totalRemainingStock} pcs restantes",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = RoyalBlue
                )
            }

            Spacer(modifier = Modifier.height(6.dp))

            // Liste des articles
            if (state.summaries.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .weight(1f),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(
                            Icons.Default.Inventory2,
                            contentDescription = null,
                            modifier = Modifier.size(54.dp),
                            tint = TextSecondary.copy(alpha = 0.5f)
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "Aucun article enregistré pour le moment.",
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp,
                            color = TextSecondary
                        )
                        Text(
                            text = "Appuyez sur '+ Nouvel arrivage' pour commencer.",
                            fontSize = 11.sp,
                            color = TextSecondary
                        )
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                    contentPadding = PaddingValues(bottom = 70.dp)
                ) {
                    itemsIndexed(state.summaries, key = { _, it -> it.code }) { index, item ->
                        if (isExcelMode) {
                            // Affichage sous forme de Ligne Excel Compacte
                            ArticleExcelRow(
                                index = index + 1,
                                item = item,
                                viewModel = viewModel,
                                onQuickSaleOne = { viewModel.quickSaleOne(item.code, item.unitPriceFC) },
                                onCustomSaleClick = {
                                    selectedArticleForSale = item
                                    saleQuantityText = "1"
                                },
                                onDelete = { viewModel.deleteArticle(item.code) }
                            )
                        } else {
                            // Affichage sous forme de Carte
                            ArticleItemCard(
                                item = item,
                                viewModel = viewModel,
                                onQuickSaleOne = { viewModel.quickSaleOne(item.code, item.unitPriceFC) },
                                onCustomSaleClick = {
                                    selectedArticleForSale = item
                                    saleQuantityText = "1"
                                },
                                onDelete = { viewModel.deleteArticle(item.code) }
                            )
                        }
                    }
                }
            }
        }
    }

    // Dialogue Modification Taux
    if (showTauxDialog) {
        AlertDialog(
            onDismissRequest = { showTauxDialog = false },
            title = { Text("Modifier le Taux du Jour", fontWeight = FontWeight.Bold) },
            text = {
                Column {
                    Text("1 USD ($) équivaut à combien de Francs Congolais (FC) ?", fontSize = 12.sp)
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(
                        value = tempTauxText,
                        onValueChange = { tempTauxText = it },
                        label = { Text("Taux en FC (ex: 2850)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val newTaux = tempTauxText.toDoubleOrNull()
                        if (newTaux != null && newTaux > 0) {
                            viewModel.updateTaux(newTaux)
                            showTauxDialog = false
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = RoyalBlue)
                ) {
                    Text("Enregistrer")
                }
            },
            dismissButton = {
                TextButton(onClick = { showTauxDialog = false }) {
                    Text("Annuler")
                }
            }
        )
    }

    // Dialogue Saisie Vente personnalisée
    selectedArticleForSale?.let { article ->
        AlertDialog(
            onDismissRequest = { selectedArticleForSale = null },
            title = { Text("Vendre : ${article.description}", fontWeight = FontWeight.Bold, fontSize = 15.sp) },
            text = {
                Column {
                    Text("Code : ${article.code} • Reste en stock : ${article.remainingStock} pcs", fontSize = 12.sp)
                    Text("Prix : ${viewModel.formatFC(article.unitPriceFC)}", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = RoyalBlue)
                    Spacer(modifier = Modifier.height(10.dp))
                    OutlinedTextField(
                        value = saleQuantityText,
                        onValueChange = { saleQuantityText = it },
                        label = { Text("Quantité à vendre") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val qty = saleQuantityText.toIntOrNull() ?: 1
                        if (qty > 0 && qty <= article.remainingStock) {
                            viewModel.recordCustomSale(article.code, qty, article.unitPriceFC)
                            selectedArticleForSale = null
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = EmeraldGreen)
                ) {
                    Text("Valider la vente")
                }
            },
            dismissButton = {
                TextButton(onClick = { selectedArticleForSale = null }) {
                    Text("Annuler")
                }
            }
        )
    }
}

/**
 * Ligne Excel compacte et optimisée pour afficher un grand nombre d'articles en stock
 */
@Composable
fun ArticleExcelRow(
    index: Int,
    item: ArticleStockSummary,
    viewModel: StockViewModel,
    onQuickSaleOne: () -> Unit,
    onCustomSaleClick: () -> Unit,
    onDelete: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(8.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(1.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            // Index & Code
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1.2f)) {
                Text(
                    text = "$index.",
                    fontSize = 10.sp,
                    color = TextSecondary,
                    modifier = Modifier.width(20.dp)
                )
                Surface(
                    color = RoyalBlue,
                    shape = RoundedCornerShape(4.dp)
                ) {
                    Text(
                        text = item.code,
                        color = Color.White,
                        fontWeight = FontWeight.Black,
                        fontSize = 11.sp,
                        modifier = Modifier.padding(horizontal = 5.dp, vertical = 2.dp)
                    )
                }
                Spacer(modifier = Modifier.width(6.dp))
                Column {
                    Text(
                        text = item.description,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextPrimary,
                        maxLines = 1
                    )
                    Text(
                        text = "Init: ${item.initialStock} | Vendu: ${item.totalSold}",
                        fontSize = 9.sp,
                        color = TextSecondary
                    )
                }
            }

            // Reste en stock & Prix
            Column(
                horizontalAlignment = Alignment.End,
                modifier = Modifier.weight(1f)
            ) {
                Text(
                    text = "${item.remainingStock} restants",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Black,
                    color = if (item.remainingStock == 0) DangerRed else RoyalBlue
                )
                Text(
                    text = viewModel.formatFC(item.unitPriceFC),
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextSecondary
                )
            }

            Spacer(modifier = Modifier.width(8.dp))

            // Actions : -1 Vente et options
            Row(verticalAlignment = Alignment.CenterVertically) {
                Button(
                    onClick = onQuickSaleOne,
                    enabled = item.remainingStock > 0,
                    shape = RoundedCornerShape(6.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = EmeraldGreen),
                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp),
                    modifier = Modifier.height(28.dp)
                ) {
                    Text("-1", fontSize = 11.sp, fontWeight = FontWeight.Black)
                }

                IconButton(onClick = onCustomSaleClick, modifier = Modifier.size(28.dp)) {
                    Icon(Icons.Default.AddShoppingCart, contentDescription = "Vendre", tint = RoyalBlue, modifier = Modifier.size(16.dp))
                }

                IconButton(onClick = onDelete, modifier = Modifier.size(28.dp)) {
                    Icon(Icons.Default.DeleteOutline, contentDescription = "Supprimer", tint = DangerRed.copy(alpha = 0.5f), modifier = Modifier.size(16.dp))
                }
            }
        }
    }
}

@Composable
fun ArticleItemCard(
    item: ArticleStockSummary,
    viewModel: StockViewModel,
    onQuickSaleOne: () -> Unit,
    onCustomSaleClick: () -> Unit,
    onDelete: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(1.dp)
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            // Header ligne: Code et Description
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Surface(
                        color = RoyalBlue,
                        shape = RoundedCornerShape(6.dp)
                    ) {
                        Text(
                            text = item.code,
                            color = Color.White,
                            fontWeight = FontWeight.Black,
                            fontSize = 11.sp,
                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = item.description,
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp,
                        color = TextPrimary
                    )
                }

                Text(
                    text = viewModel.formatFC(item.unitPriceFC),
                    fontWeight = FontWeight.Black,
                    fontSize = 12.sp,
                    color = RoyalBlue
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Statistiques Stock : Initial, Vendu, Reste
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(SlateBackground, RoundedCornerShape(8.dp))
                    .padding(horizontal = 10.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text("Initial: ${item.initialStock}", fontSize = 11.sp, color = TextSecondary)
                Text("Vendu: ${item.totalSold}", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = EmeraldGreen)
                Text("Reste: ${item.remainingStock} pcs", fontSize = 11.sp, fontWeight = FontWeight.Black, color = RoyalBlue)
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Actions : -1 Vente, Vente personnalisée, Supprimer
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onDelete, modifier = Modifier.size(32.dp)) {
                    Icon(Icons.Default.DeleteOutline, contentDescription = "Supprimer", tint = DangerRed.copy(alpha = 0.7f), modifier = Modifier.size(18.dp))
                }

                Spacer(modifier = Modifier.width(6.dp))

                OutlinedButton(
                    onClick = onCustomSaleClick,
                    enabled = item.remainingStock > 0,
                    shape = RoundedCornerShape(8.dp),
                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp),
                    modifier = Modifier.height(32.dp)
                ) {
                    Text("+ Vente", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                }

                Spacer(modifier = Modifier.width(6.dp))

                Button(
                    onClick = onQuickSaleOne,
                    enabled = item.remainingStock > 0,
                    shape = RoundedCornerShape(8.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = EmeraldGreen),
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                    modifier = Modifier.height(32.dp)
                ) {
                    Icon(Icons.Default.ShoppingCart, contentDescription = null, modifier = Modifier.size(14.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("-1 Vente", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}
