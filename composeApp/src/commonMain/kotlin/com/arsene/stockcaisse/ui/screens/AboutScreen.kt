package com.arsene.stockcaisse.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Badge
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.CloudOff
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Upload
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.arsene.stockcaisse.BuildConfig
import com.arsene.stockcaisse.ui.theme.AmberGold
import com.arsene.stockcaisse.ui.theme.AmberSoft
import com.arsene.stockcaisse.ui.theme.EmeraldGreen
import com.arsene.stockcaisse.ui.theme.EmeraldSoft
import com.arsene.stockcaisse.ui.theme.RoyalBlue
import com.arsene.stockcaisse.ui.theme.RoyalBlueDark
import com.arsene.stockcaisse.ui.theme.RoyalBlueSoft
import com.arsene.stockcaisse.ui.theme.SlateBorder
import com.arsene.stockcaisse.ui.theme.SlateInk
import com.arsene.stockcaisse.ui.theme.SlateMuted
import com.arsene.stockcaisse.ui.viewmodel.StockUiState

@Composable
fun AboutScreen(
    uiState: StockUiState,
    onSaveLicenseOwner: (String) -> Unit,
    onExportBackupJson: () -> Unit,
    onImportBackupJson: () -> Unit
) {
    var ownerDraft by remember(uiState.license.ownerName) { mutableStateOf(uiState.license.ownerName) }

    val pointsForts = remember {
        listOf(
            "Fonctionnement 100% Hors-Ligne" to "Persistance locale SQLite intégrale sans besoin de connexion Internet.",
            "Calculs automatiques bidevises" to "Conversion en direct FC et Dollar ($) selon le taux du jour modifiable.",
            "Bilan de clôture de semaine" to "Suivi Lundi–Samedi avec synthèse Fin Samedi des ventes et restes en stock.",
            "Exports Excel & PDF professionnels" to "Classeur .XLS 6 sections et rapport PDF A4 paysage haute lisibilité.",
            "Partage direct sur WhatsApp" to "Envoi immédiat du bilan récapitulatif sur Android et Windows.",
            "Architecture Multiplateforme" to "Compose Multiplatform (Android APK & Windows EXE) depuis un seul code source."
        )
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 12.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // CARD A: PROFIL DU CONCEPTEUR
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = Color.White),
                border = BorderStroke(1.dp, SlateBorder),
                shape = RoundedCornerShape(18.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                        Box(
                            modifier = Modifier
                                .size(68.dp)
                                .background(RoyalBlue, RoundedCornerShape(18.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                "AK",
                                color = AmberGold,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 26.sp
                            )
                        }
                        Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                            Surface(color = RoyalBlueSoft, shape = RoundedCornerShape(6.dp)) {
                                Text(
                                    "CONCEPTEUR OFFICIEL",
                                    fontSize = 9.5.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = RoyalBlue,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                )
                            }
                            Text(
                                "Arsène KAPEND A KALEND",
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 18.sp,
                                color = SlateInk
                            )
                            Text(
                                "Concepteur, Ingénieur Réseaux & Développeur d'Applications Mobiles",
                                fontSize = 11.5.sp,
                                fontWeight = FontWeight.Bold,
                                color = RoyalBlue
                            )
                        }
                    }

                    HorizontalDivider(color = Color(0xFFE2E8F0))

                    // Qualifications & Titres Académiques
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.School, contentDescription = null, tint = RoyalBlue, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                "QUALIFICATION & TITRES ACADÉMIQUES",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = SlateMuted
                            )
                        }
                        Surface(
                            color = Color(0xFFF8FAFC),
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, SlateBorder),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Text("ENSEIGNEMENT SUPÉRIEUR", fontSize = 9.5.sp, fontWeight = FontWeight.ExtraBold, color = RoyalBlue)
                                Text(
                                    "Licence en Réseaux et Télécommunications",
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = SlateInk
                                )
                                Text(
                                    "Université Technologique M'siri 1er de Bunkeya",
                                    fontSize = 11.5.sp,
                                    color = SlateMuted
                                )
                            }
                        }
                        Surface(
                            color = Color(0xFFF8FAFC),
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, SlateBorder),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Text("ENSEIGNEMENT SECONDAIRE", fontSize = 9.5.sp, fontWeight = FontWeight.ExtraBold, color = Color(0xFFB45309))
                                Text(
                                    "Diplôme d'État en Commercial et Administratif",
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = SlateInk
                                )
                                Text(
                                    "Institut Saint Donatien de Likasi",
                                    fontSize = 11.5.sp,
                                    color = SlateMuted
                                )
                            }
                        }
                    }

                    // Engagement Quote
                    Surface(
                        color = RoyalBlueSoft,
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, Color(0xFFBFDBFE)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                            Text(
                                "MESSAGE & ENGAGEMENT DU DÉVELOPPEUR :",
                                fontSize = 9.5.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = RoyalBlue
                            )
                            Text(
                                "\"Application conçue sur-mesure pour répondre aux réalités du marché et faciliter la gestion commerciale et financière des entrepreneurs.\"",
                                fontSize = 12.sp,
                                fontStyle = FontStyle.Italic,
                                fontWeight = FontWeight.SemiBold,
                                color = SlateInk
                            )
                        }
                    }

                    // Contacts
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Surface(
                            color = Color(0xFFF8FAFC),
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, SlateBorder),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Box(
                                    modifier = Modifier.size(34.dp).background(EmeraldSoft, RoundedCornerShape(8.dp)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(Icons.Default.Phone, contentDescription = null, tint = EmeraldGreen, modifier = Modifier.size(18.dp))
                                }
                                Column {
                                    Text("TÉLÉPHONE / WHATSAPP", fontSize = 9.5.sp, fontWeight = FontWeight.Bold, color = SlateMuted)
                                    Text("(+243) 977 811 446", fontSize = 13.sp, fontWeight = FontWeight.ExtraBold, color = SlateInk)
                                }
                            }
                        }
                        Surface(
                            color = Color(0xFFF8FAFC),
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, SlateBorder),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Box(
                                    modifier = Modifier.size(34.dp).background(RoyalBlueSoft, RoundedCornerShape(8.dp)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(Icons.Default.Email, contentDescription = null, tint = RoyalBlue, modifier = Modifier.size(18.dp))
                                }
                                Column {
                                    Text("EMAIL PROFESSIONNEL", fontSize = 9.5.sp, fontWeight = FontWeight.Bold, color = SlateMuted)
                                    Text("arsenekapendakalend@gmail.com", fontSize = 12.5.sp, fontWeight = FontWeight.ExtraBold, color = SlateInk)
                                }
                            }
                        }
                    }
                }
            }
        }

        // CARD B: FICHE TECHNIQUE & 6 POINTS FORTS
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = Color.White),
                border = BorderStroke(1.dp, SlateBorder),
                shape = RoundedCornerShape(18.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                "GESTION DE STOCK & CAISSE PRO",
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 15.sp,
                                color = SlateInk
                            )
                            Text(
                                "Version ${BuildConfig.VERSION_NAME} (Build #${BuildConfig.VERSION_CODE})",
                                fontSize = 11.5.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFFB45309)
                            )
                        }
                        Surface(
                            color = EmeraldSoft,
                            shape = RoundedCornerShape(8.dp),
                            border = BorderStroke(1.dp, Color(0xFFA7F3D0))
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(Icons.Default.CloudOff, contentDescription = null, tint = EmeraldGreen, modifier = Modifier.size(14.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("100% Hors-Ligne", fontSize = 10.sp, fontWeight = FontWeight.ExtraBold, color = Color(0xFF065F46))
                            }
                        }
                    }

                    Text(
                        "Solution multiplateforme (Android & Windows) d'inventaire, de suivi des mouvements de stock et de gestion de caisse bidevise (Franc Congolais FC & Dollar USD $).",
                        fontSize = 12.sp,
                        color = SlateMuted
                    )

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Badge, contentDescription = null, tint = RoyalBlue, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("POINTS FORTS DU SYSTÈME", fontSize = 11.sp, fontWeight = FontWeight.ExtraBold, color = SlateMuted)
                    }

                    pointsForts.forEach { (title, desc) ->
                        Surface(
                            color = Color(0xFFF8FAFC),
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(1.dp, SlateBorder),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(10.dp),
                                verticalAlignment = Alignment.Top,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(Icons.Default.CheckCircle, contentDescription = null, tint = EmeraldGreen, modifier = Modifier.size(18.dp))
                                Column {
                                    Text(title, fontSize = 12.sp, fontWeight = FontWeight.ExtraBold, color = SlateInk)
                                    Text(desc, fontSize = 11.sp, color = SlateMuted)
                                }
                            }
                        }
                    }

                    HorizontalDivider(color = Color(0xFFE2E8F0))
                    Text(
                        "Lubumbashi • Kolwezi • Haut-Katanga • République Démocratique du Congo",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = SlateMuted,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }

        // CARD C: LICENCE & SAUVEGARDE LOCALE JSON (NO AUTO-UPDATE)
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = Color.White),
                border = BorderStroke(1.dp, SlateBorder),
                shape = RoundedCornerShape(18.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.VerifiedUser, contentDescription = null, tint = RoyalBlue)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("LICENCE & SAUVEGARDE LOCALE JSON", fontWeight = FontWeight.ExtraBold, color = RoyalBlueDark, fontSize = 13.5.sp)
                    }
                    Surface(color = AmberSoft, shape = RoundedCornerShape(8.dp), modifier = Modifier.fillMaxWidth()) {
                        Text(
                            "Clé : ${uiState.license.licenseKey}  •  ${uiState.license.edition}",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF92400E),
                            modifier = Modifier.padding(8.dp)
                        )
                    }
                    OutlinedTextField(
                        value = ownerDraft,
                        onValueChange = { ownerDraft = it },
                        label = { Text("Nom de la boutique / propriétaire") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Button(
                        onClick = { onSaveLicenseOwner(ownerDraft) },
                        colors = ButtonDefaults.buttonColors(containerColor = RoyalBlue),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Enregistrer le profil licence", fontWeight = FontWeight.Bold)
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(
                            onClick = onExportBackupJson,
                            colors = ButtonDefaults.buttonColors(containerColor = EmeraldGreen),
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Default.Download, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(5.dp))
                            Text("Exporter JSON", fontSize = 11.5.sp)
                        }
                        OutlinedButton(
                            onClick = onImportBackupJson,
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Default.Upload, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(5.dp))
                            Text("Importer JSON", fontSize = 11.5.sp)
                        }
                    }
                }
            }
        }

        item { Spacer(modifier = Modifier.height(14.dp)) }
    }
}
