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
                    body = "TEFLPath is free to use with no advertisements, hidden fees, or in-app purchases."
                )
                PrivacySection(
                    heading = "Data We Store",
                    body = "When you sign in with Google, your educator profile, certification details, saved job matches, and application statuses are stored privately in your cloud account so only you can access them."
                )
                PrivacySection(
                    heading = "On-Device Document Vault",
                    body = "Uploaded files such as PDF certificates, degree scans, and CVs are kept inside app-private storage on your device and excluded from cloud backups."
                )
                PrivacySection(
                    heading = "AI Job Manager",
                    body = "When AI features are enabled, your profile summary and the relevant job listing are processed solely to generate fit reviews, cover letters, and interview tips. You can turn the AI Job Manager off anytime."
                )
                PrivacySection(
                    heading = "Delete Your Data Anytime",
                    body = "You can permanently delete your cloud records, on-device vault files, and account from Vault → Privacy & Account."
                )
                PrivacySection(
                    heading = "Permissions Used",
                    body = "Internet (job fetching & sync) and optional Notifications (match alerts). Document uploads use Android's zero-permission system file picker."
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
