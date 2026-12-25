package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.example.core.JobNotificationHelper
import com.example.ui.AppNavigation
import com.example.ui.theme.TEFLPathTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Ensure notification channel exists for new TEFL job match alerts
        JobNotificationHelper.ensureChannel(this)

        // Edge-to-edge UI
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
