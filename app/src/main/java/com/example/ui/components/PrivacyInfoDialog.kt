package com.example.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.PrivacyTip
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.R

@Composable
fun PrivacyInfoDialog(
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        icon = {
            Icon(
                imageVector = Icons.Rounded.PrivacyTip,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary
            )
        },
        title = {
            Text(stringResource(R.string.privacy_dialog_title))
        },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                PrivacySection(
                    heading = "Free & Ad-Free",
                    body = "TEFLPath is free with no sign-in required, no advertisements, and no hidden fees."
                )
                PrivacySection(
                    heading = "On-Device Local Storage",
                    body = "Your profile, certifications, saved job matches, and application tracker are stored locally on your device using a private Room database."
                )
                PrivacySection(
                    heading = "On-Device Document Vault",
                    body = "Uploaded files such as PDF certificates, degree scans, and CVs stay inside app-private storage on your device and are excluded from cloud backups."
                )
                PrivacySection(
                    heading = "Gemini AI Job Assistant",
                    body = "When you upload a CV for parsing, score job matches, draft cover letters, or chat with your personal assistant, relevant text or CV content is processed securely via Firebase AI Logic (Gemini) protected by App Check."
                )
                PrivacySection(
                    heading = "Clear Your Data Anytime",
                    body = "You can permanently wipe your local database, saved files, and preferences from Vault → Privacy & Local Data."
                )
                PrivacySection(
                    heading = "Permissions Used",
                    body = "Internet (fetching live job listings and Gemini AI requests) and optional Notifications (new match alerts). Uploads and exports use Android's zero-permission system file picker."
                )
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(R.string.privacy_dialog_close))
            }
        }
    )
}

@Composable
private fun PrivacySection(heading: String, body: String) {
    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Text(
            text = heading,
            style = MaterialTheme.typography.titleSmall,
            color = MaterialTheme.colorScheme.onSurface
        )
        Text(
            text = body,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}
