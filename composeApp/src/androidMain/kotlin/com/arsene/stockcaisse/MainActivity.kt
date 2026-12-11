package com.arsene.stockcaisse

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import com.arsene.stockcaisse.platform.AndroidPlatformBridge

class MainActivity : ComponentActivity() {
    private val createBackupLauncher = registerForActivityResult(
        ActivityResultContracts.CreateDocument("application/json")
    ) { uri ->
        AndroidPlatformBridge.onCreateDocumentResult(uri)
    }

    private val openBackupLauncher = registerForActivityResult(
        ActivityResultContracts.OpenDocument()
    ) { uri ->
        AndroidPlatformBridge.onOpenDocumentResult(uri)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        AndroidPlatformBridge.initApplication(applicationContext)
        AndroidPlatformBridge.attachActivity(
            activity = this,
            onLaunchCreateDocument = { suggestedName ->
                createBackupLauncher.launch(suggestedName)
            },
            onLaunchOpenDocument = {
                openBackupLauncher.launch(arrayOf("application/json", "text/plain", "*/*"))
            }
        )
        setContent {
            App()
        }
    }

    override fun onDestroy() {
        AndroidPlatformBridge.detachActivity()
        super.onDestroy()
    }
}
