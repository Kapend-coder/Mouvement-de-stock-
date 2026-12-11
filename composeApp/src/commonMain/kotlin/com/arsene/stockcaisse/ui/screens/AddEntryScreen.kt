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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddBox
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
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
import com.arsene.stockcaisse.ui.theme.AmberGold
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
fun AddEntryScreen(
    uiState: StockUiState,
    onAddOrRestock: (
        code: String,
        description: String,
        qtyText: String,
        priceFCText: String,
        arrivalDate: String,
        note: String
    ) -> Boolean
) {
    var code by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var quantity by remember { mutableStateOf("") }
    var priceFC by remember { mutableStateOf("") }
    var arrivalDate by remember(uiState.todayIso) { mutableStateOf(uiState.todayIso) }
    var note by remember { mutableStateOf("") }

    val previewPriceUsd = remember(priceFC, uiState.taux) {
        val v = priceFC.replace(" ", "").replace(",", ".").toDoubleOrNull() ?: 0.0
        if (v > 0 && uiState.taux > 0) v / uiState.taux else 0.0
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = Color.White),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth().border(1.dp, SlateBorder, RoundedCornerShape(16.dp))
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(Icons.Default.AddBox, contentDescription = null, tint = RoyalBlue)
                        Text(
                            text = "ENTRÉE EN STOCK (NOUVEL ARRIVAGE)",
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp,
                            color = RoyalBlueDark
                        )
                    }

                    Text(
                        text = "Date complète sélectionnée : ${Formatters.formatDateFullWithDay(arrivalDate)}",
                        color = EmeraldGreen,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 12.sp
                    )

                    OutlinedTextField(
                        value = code,
                        onValueChange = { code = it.uppercase() },
                        label = { Text("Code Article (ex: 2530)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )

                    OutlinedTextField(
                        value = description,
                        onValueChange = { description = it },
                        label = { Text("Nom / Description (ex: T-shirt Noir Taille L)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )

                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                        OutlinedTextField(
                            value = quantity,
                            onValueChange = { quantity = it },
                            label = { Text("Quantité") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = priceFC,
                            onValueChange = { priceFC = it },
                            label = { Text("Prix Unitaire (FC)") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                    }

                    if (previewPriceUsd > 0.0) {
                        Text(
                            text = "Équivalent bidevise : ~ ${Formatters.formatUSD(previewPriceUsd)} / unité (Taux ${Formatters.formatFC(uiState.taux)})",
                            color = RoyalBlue,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 12.sp
                        )
                    }

                    OutlinedTextField(
                        value = arrivalDate,
                        onValueChange = { arrivalDate = it },
                        label = { Text("Date d'arrivage (AAAA-MM-JJ)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )

                    OutlinedTextField(
                        value = note,
                        onValueChange = { note = it },
                        label = { Text("Note fournisseur / lot (optionnel)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )

                    Button(
                        onClick = {
                            if (onAddOrRestock(code, description, quantity, priceFC, arrivalDate, note)) {
                                code = ""
                                description = ""
                                quantity = ""
                                priceFC = ""
                                note = ""
                            }
                        },
                        modifier = Modifier.fillMaxWidth().height(48.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = RoyalBlue),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text("ENREGISTRER L'ARRIVAGE EN STOCK", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        item {
            Text(
                text = "HISTORIQUE DES ARRIVAGES (${uiState.articles.size} RÉFÉRENCES)",
                fontWeight = FontWeight.Bold,
                fontSize = 13.sp,
                color = RoyalBlueDark
            )
        }

        items(uiState.articles, key = { it.code }) { article ->
            Card(
                colors = CardDefaults.cardColors(containerColor = Color.White),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth().border(1.dp, SlateBorder, RoundedCornerShape(12.dp))
            ) {
                Row(
                    modifier = Modifier.padding(12.dp).fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            Icon(Icons.Default.Inventory2, contentDescription = null, tint = RoyalBlue)
                            Text(
                                text = "${article.code} — ${article.description}",
                                fontWeight = FontWeight.Bold,
                                color = SlateInk,
                                fontSize = 14.sp
                            )
                        }
                        Text(
                            text = "Arrivage : ${Formatters.formatDateFullWithDay(article.arrivalDate)}",
                            color = RoyalBlue,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium
                        )
                        if (article.note.isNotBlank()) {
                            Text(text = "Note : ${article.note}", color = SlateMuted, fontSize = 11.sp)
                        }
                    }
                    Column(horizontalAlignment = Alignment.End) {
                        Text(
                            text = "${article.initialStock} pcs",
                            fontWeight = FontWeight.ExtraBold,
                            color = EmeraldGreen,
                            fontSize = 14.sp,
                            modifier = Modifier.background(RoyalBlueSoft, RoundedCornerShape(6.dp)).padding(horizontal = 8.dp, vertical = 2.dp)
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(text = Formatters.formatFC(article.priceFC), fontWeight = FontWeight.Bold, fontSize = 12.sp)
                        Text(
                            text = Formatters.formatUSD(article.priceFC / uiState.taux),
                            color = AmberGold,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 11.sp
                        )
                    }
                }
            }
        }
    }
}
