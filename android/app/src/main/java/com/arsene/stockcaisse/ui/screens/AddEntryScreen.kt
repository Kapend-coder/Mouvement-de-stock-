package com.arsene.stockcaisse.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.arsene.stockcaisse.ui.theme.*
import com.arsene.stockcaisse.ui.viewmodel.StockViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddEntryScreen(
    viewModel: StockViewModel,
    onSuccess: () -> Unit
) {
    val state by viewModel.uiState.collectAsState()

    var code by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var quantityText by remember { mutableStateOf("") }
    var priceFCText by remember { mutableStateOf("") }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    var successMessage by remember { mutableStateOf(false) }

    val calculatedUSD = remember(priceFCText, state.taux) {
        val fc = priceFCText.toDoubleOrNull() ?: 0.0
        if (state.taux > 0) fc / state.taux else 0.0
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = "ENTRÉE EN STOCK",
                            fontSize = 17.sp,
                            fontWeight = FontWeight.Black,
                            color = Color.White
                        )
                        Text(
                            text = "Formulaire d'approvisionnement",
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
                .verticalScroll(rememberScrollState())
                .padding(16.dp)
        ) {
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                elevation = CardDefaults.cardElevation(2.dp)
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Text(
                        text = "Enregistrer un Nouvel Arrivage",
                        fontWeight = FontWeight.Black,
                        fontSize = 15.sp,
                        color = RoyalBlue
                    )

                    // Code Article
                    OutlinedTextField(
                        value = code,
                        onValueChange = {
                            code = it
                            errorMessage = null
                        },
                        label = { Text("Code Article (ex: 2530, B14)") },
                        leadingIcon = { Icon(Icons.Default.QrCode, contentDescription = null, tint = RoyalBlue) },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Characters)
                    )

                    // Description / Nom
                    OutlinedTextField(
                        value = description,
                        onValueChange = {
                            description = it
                            errorMessage = null
                        },
                        label = { Text("Nom / Description (ex: T-shirt Noir Taille L)") },
                        leadingIcon = { Icon(Icons.Default.Label, contentDescription = null, tint = RoyalBlue) },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )

                    // Quantité
                    OutlinedTextField(
                        value = quantityText,
                        onValueChange = {
                            quantityText = it
                            errorMessage = null
                        },
                        label = { Text("Quantité initiale entrée (ex: 12)") },
                        leadingIcon = { Icon(Icons.Default.Layers, contentDescription = null, tint = RoyalBlue) },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                    )

                    // Prix de Vente Unitaire FC
                    OutlinedTextField(
                        value = priceFCText,
                        onValueChange = {
                            priceFCText = it
                            errorMessage = null
                        },
                        label = { Text("Prix de vente unitaire en FC (ex: 25000)") },
                        leadingIcon = { Icon(Icons.Default.AttachMoney, contentDescription = null, tint = RoyalBlue) },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                    )

                    // Aperçu conversion automatique USD
                    Surface(
                        color = AmberGold.copy(alpha = 0.15f),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Équivalent USD (Taux: ${state.taux.toInt()} FC) :",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = TextPrimary
                            )
                            Text(
                                text = viewModel.formatUSD(calculatedUSD),
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Black,
                                color = AmberDark
                            )
                        }
                    }

                    // Message d'erreur éventuel
                    errorMessage?.let { msg ->
                        Text(
                            text = msg,
                            color = DangerRed,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    // Bouton Enregistrer
                    Button(
                        onClick = {
                            val qty = quantityText.toIntOrNull()
                            val price = priceFCText.toDoubleOrNull()

                            if (code.isBlank()) {
                                errorMessage = "Veuillez renseigner le code de l'article."
                            } else if (description.isBlank()) {
                                errorMessage = "Veuillez renseigner le nom ou la description."
                            } else if (qty == null || qty <= 0) {
                                errorMessage = "Veuillez renseigner une quantité valide (supérieure à 0)."
                            } else if (price == null || price <= 0) {
                                errorMessage = "Veuillez renseigner un prix unitaire en FC valide."
                            } else {
                                viewModel.addArticle(code, description, qty, price)
                                successMessage = true
                                code = ""
                                description = ""
                                quantityText = ""
                                priceFCText = ""
                            }
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = RoyalBlue),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Icon(Icons.Default.Check, contentDescription = null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "ENREGISTRER EN STOCK",
                            fontWeight = FontWeight.Black,
                            fontSize = 13.sp
                        )
                    }
                }
            }

            if (successMessage) {
                Spacer(modifier = Modifier.height(14.dp))
                Card(
                    colors = CardDefaults.cardColors(containerColor = EmeraldLight),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.CheckCircle, contentDescription = null, tint = EmeraldGreen)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Article ajouté avec succès !",
                                fontWeight = FontWeight.Bold,
                                color = EmeraldGreen,
                                fontSize = 12.sp
                            )
                        }
                        TextButton(onClick = onSuccess) {
                            Text("Voir le stock", fontWeight = FontWeight.Bold, color = RoyalBlue)
                        }
                    }
                }
            }
        }
    }
}
