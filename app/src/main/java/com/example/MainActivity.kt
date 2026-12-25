package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.example.core.JobNotificationHelper
import com.example.core.configureAppCheck
import com.example.ui.AppNavigation
import com.example.ui.theme.TEFLPathTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // STEP 1: Configure App Check with launch intent before any UI, ViewModels, or Firebase calls
        configureAppCheck(this, intent)

        // STEP 2: Ensure notification channel exists for new TEFL job match alerts
        JobNotificationHelper.ensureChannel(this)

        // STEP 3: Edge-to-edge UI
        enableEdgeToEdge()
        val initialTab = when (intent?.getStringExtra("open_tab")) {
            "tracker" -> 1
            "assistant" -> 2
            "vault" -> 3
            else -> 0
        }

        setContent {
            TEFLPathTheme {
                AppNavigation(initialTab = initialTab)
            }
        }
    }
}
