package com.arsene.stockcaisse

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import com.arsene.stockcaisse.ui.navigation.MainNavigation
import com.arsene.stockcaisse.ui.theme.StockCaisseTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            StockCaisseTheme {
                MainNavigation()
            }
        }
    }
}
