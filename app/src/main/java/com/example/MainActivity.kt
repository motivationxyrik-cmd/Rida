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

        // Configure Firebase App Check with launch intent before UI, ViewModels, or AI calls.
        configureAppCheck(this, intent)

        // Ensure notification channel exists for new TEFL job match alerts
        JobNotificationHelper.ensureChannel(this)

        // Edge-to-edge UI
        enableEdgeToEdge()
        val initialTab = when (intent?.getStringExtra("open_tab")) {
            "jobs" -> 1
            "tracker" -> 2
            "assistant" -> 3
            "vault" -> 4
            else -> 0
        }

        setContent {
            TEFLPathTheme {
                AppNavigation(initialTab = initialTab)
            }
        }
    }
}
