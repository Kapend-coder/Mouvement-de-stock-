package com.arsene.stockcaisse

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddBox
import androidx.compose.material.icons.filled.Assessment
import androidx.compose.material.icons.filled.Dashboard
import androidx.compose.material.icons.filled.Info
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.arsene.stockcaisse.ui.screens.AboutScreen
import com.arsene.stockcaisse.ui.screens.AddEntryScreen
import com.arsene.stockcaisse.ui.screens.ClotureScreen
import com.arsene.stockcaisse.ui.screens.DashboardScreen
import com.arsene.stockcaisse.ui.theme.AmberGold
import com.arsene.stockcaisse.ui.theme.RoyalBlueDark
import com.arsene.stockcaisse.ui.theme.SlateBg
import com.arsene.stockcaisse.ui.theme.StockCaisseTheme
import com.arsene.stockcaisse.ui.viewmodel.StockStateHolder

private enum class AppTab(val label: String, val icon: ImageVector) {
    DASHBOARD("Stock & Ventes", Icons.Default.Dashboard),
    ENTRY("Entrée Stock", Icons.Default.AddBox),
    CLOTURE("Clôture", Icons.Default.Assessment),
    ABOUT("À Propos", Icons.Default.Info)
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun App(stateHolder: StockStateHolder = remember { StockStateHolder() }) {
    val uiState by stateHolder.uiState.collectAsState()
    var activeTab by remember { mutableStateOf(AppTab.DASHBOARD) }
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(uiState.statusMessage) {
        val msg = uiState.statusMessage
        if (!msg.isNullOrBlank()) {
            snackbarHostState.showSnackbar(msg)
            stateHolder.clearStatusMessage()
        }
    }

    StockCaisseTheme {
        Scaffold(
            containerColor = SlateBg,
            snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
            topBar = {
                TopAppBar(
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = RoyalBlueDark,
                        titleContentColor = Color.White
                    ),
                    title = {
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(end = 8.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(
                                    text = BuildConfig.APP_NAME,
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 17.sp
                                )
                                Text(
                                    text = "${uiState.license.ownerName} • 100% Hors-Ligne",
                                    color = Color(0xFFCBD5E1),
                                    fontSize = 11.sp
                                )
                            }
                            Text(
                                text = "v${BuildConfig.VERSION_NAME}",
                                color = RoyalBlueDark,
                                fontWeight = FontWeight.Bold,
                                fontSize = 11.sp,
                                modifier = Modifier
                                    .background(AmberGold, RoundedCornerShape(6.dp))
                                    .padding(horizontal = 8.dp, vertical = 3.dp)
                            )
                        }
                    }
                )
            },
            bottomBar = {
                NavigationBar(containerColor = Color.White) {
                    AppTab.entries.forEach { tab ->
                        NavigationBarItem(
                            selected = activeTab == tab,
                            onClick = { activeTab = tab },
                            icon = { Icon(tab.icon, contentDescription = tab.label) },
                            label = { Text(tab.label, fontSize = 11.sp, fontWeight = FontWeight.SemiBold) }
                        )
                    }
                }
            }
        ) { innerPadding ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                when (activeTab) {
                    AppTab.DASHBOARD -> DashboardScreen(
                        uiState = uiState,
                        onUpdateTaux = stateHolder::updateTaux,
                        onSearchChange = stateHolder::setSearchQuery,
                        onSellOne = stateHolder::sellOne,
                        onSellCustom = stateHolder::sellCustom,
                        onDeleteArticle = stateHolder::deleteArticle,
                        onExportExcel = stateHolder::exportExcel
                    )
                    AppTab.ENTRY -> AddEntryScreen(
                        uiState = uiState,
                        onAddOrRestock = stateHolder::addOrRestockArticle
                    )
                    AppTab.CLOTURE -> ClotureScreen(
                        uiState = uiState,
                        onExportPdf = stateHolder::exportPdf,
                        onExportExcel = stateHolder::exportExcel,
                        onShareWhatsApp = stateHolder::shareWhatsApp,
                        onResetWeek = stateHolder::resetWeeklyCycle
                    )
                    AppTab.ABOUT -> AboutScreen(
                        uiState = uiState,
                        onSaveLicenseOwner = stateHolder::updateLicenseOwner,
                        onExportBackupJson = stateHolder::exportBackupJson,
                        onImportBackupJson = stateHolder::importBackupJson
                    )
                }
            }
        }
    }
}
