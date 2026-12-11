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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Badge
import androidx.compose.material.icons.filled.CloudOff
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Restore
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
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
    var ownerDraft by remember(uiState.license.ownerName) {
        mutableStateOf(uiState.license.ownerName)
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = RoyalBlue),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(Icons.Default.Badge, contentDescription = null, tint = AmberGold)
                        Text(
                            text = "PROFIL DU CONCEPTEUR",
                            color = AmberGold,
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp
                        )
                    }
                    Text(
                        text = "Arsène KAPEND A KALEND",
                        color = Color.White,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 20.sp
                    )
                    Text(
                        text = "Concepteur, Ingénieur Réseaux & Développeur d'Applications Mobiles",
                        color = AmberSoft,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 13.sp
                    )
                    HorizontalDivider(color = Color.White.copy(alpha = 0.2f))
                    Text(
                        text = "• Licence en Réseaux et Télécommunications (Université Technologique M'sri 1er de Bunkeya)",
                        color = Color.White,
                        fontSize = 12.sp
                    )
                    Text(
                        text = "• Diplôme d'État en Commercial et Administratif (Institut Saint Donatien de Likasi)",
                        color = Color.White,
                        fontSize = 12.sp
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = "« Application conçue sur-mesure pour répondre aux réalités du marché et faciliter la gestion commerciale et financière des entrepreneurs. »",
                        color = Color(0xFFE2E8F0),
                        fontStyle = FontStyle.Italic,
                        fontSize = 12.sp
                    )
                }
            }
        }

        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = Color.White),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth().border(1.dp, SlateBorder, RoundedCornerShape(16.dp))
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(Icons.Default.Info, contentDescription = null, tint = RoyalBlue)
                        Text(
                            text = "FICHE TECHNIQUE DE L'APPLICATION",
                            fontWeight = FontWeight.Bold,
                            color = RoyalBlueDark,
                            fontSize = 14.sp
                        )
                    }
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(EmeraldSoft, RoundedCornerShape(10.dp))
                            .padding(10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(Icons.Default.CloudOff, contentDescription = null, tint = EmeraldGreen)
                        Text(
                            text = "Mode 100% Autonome & Hors-Ligne • Base SQLite Locale",
                            color = EmeraldGreen,
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp
                        )
                    }
                    TechLine("Application", BuildConfig.APP_NAME)
                    TechLine("Version", "v${BuildConfig.VERSION_NAME} (Build #${BuildConfig.VERSION_CODE})")
                    TechLine("Plateformes", "Android Native (.apk) & Windows (.exe)")
                    TechLine("Base de données", "SQLite Locale (Schéma v${BuildConfig.SCHEMA_VERSION} préservé)")
                    Text(
                        text = "Description : Solution d'inventaire, de suivi hebdomadaire Lundi–Samedi et de gestion de caisse bidevise (Franc Congolais FC & Dollar USD $) avec tableau type Excel, export PDF natif et partage direct sur WhatsApp.",
                        color = SlateMuted,
                        fontSize = 12.sp
                    )
                }
            }
        }

        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = Color.White),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth().border(1.dp, SlateBorder, RoundedCornerShape(16.dp))
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(Icons.Default.VerifiedUser, contentDescription = null, tint = RoyalBlue)
                        Text(
                            text = "SAUVEGARDE LOCALE JSON & LICENCE",
                            fontWeight = FontWeight.Bold,
                            color = RoyalBlueDark,
                            fontSize = 14.sp
                        )
                    }
                    Text(
                        text = "Clé licence : ${uiState.license.licenseKey} • ${uiState.license.edition}",
                        color = SlateMuted,
                        fontSize = 12.sp
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                        OutlinedTextField(
                            value = ownerDraft,
                            onValueChange = { ownerDraft = it },
                            label = { Text("Titulaire / Boutique") },
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                        Button(
                            onClick = { onSaveLicenseOwner(ownerDraft) },
                            colors = ButtonDefaults.buttonColors(containerColor = RoyalBlue),
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Icon(Icons.Default.Save, contentDescription = "Enregistrer")
                        }
                    }

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(RoyalBlueSoft, RoundedCornerShape(10.dp))
                            .padding(10.dp)
                    ) {
                        Text(
                            text = "Exportez ou restaurez à tout moment vos articles, ventes, taux de change et licence locale dans un fichier JSON portable entre Android et Windows.",
                            color = RoyalBlueDark,
                            fontSize = 12.sp
                        )
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                        Button(
                            onClick = onExportBackupJson,
                            modifier = Modifier.weight(1f).height(46.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = EmeraldGreen),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Icon(Icons.Default.Download, contentDescription = null)
                            Spacer(Modifier.width(6.dp))
                            Text("SAUVEGARDER JSON", fontWeight = FontWeight.Bold, fontSize = 11.sp)
                        }
                        OutlinedButton(
                            onClick = onImportBackupJson,
                            modifier = Modifier.weight(1f).height(46.dp),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Icon(Icons.Default.Restore, contentDescription = null, tint = RoyalBlue)
                            Spacer(Modifier.width(6.dp))
                            Text("RESTAURER JSON", fontWeight = FontWeight.Bold, color = RoyalBlue, fontSize = 11.sp)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun TechLine(label: String, value: String) {
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(text = label, color = SlateMuted, fontSize = 12.sp)
        Text(text = value, color = SlateInk, fontWeight = FontWeight.SemiBold, fontSize = 12.sp)
    }
}
