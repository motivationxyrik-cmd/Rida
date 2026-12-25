package com.example.core

import android.content.Context
import android.net.Uri
import com.example.data.ApplicationStatus
import com.example.data.Certification
import com.example.data.JobApplication
import com.example.data.MatchedJob
import com.example.data.TeflLevel
import com.example.data.UserProfile
import java.io.File
import java.io.FileInputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object OfflineExportHelper {

    fun buildTrackerReport(
        profile: UserProfile,
        certifications: List<Certification>,
        applications: List<JobApplication>,
        matchedJobs: List<MatchedJob>
    ): String {
        val now = SimpleDateFormat("MMM d, yyyy h:mm a", Locale.US).format(Date())
        return buildString {
            appendLine("======================================")
            appendLine("TEFLPath Offline Backup & Job Report")
            appendLine("Exported: $now")
            appendLine("======================================")
            appendLine()
            appendLine("EDUCATOR PROFILE")
            appendLine("Name: ${profile.fullName.ifBlank { "TEFL Educator" }}")
            if (profile.email.isNotBlank()) appendLine("Email: ${profile.email}")
            if (profile.currentLocation.isNotBlank()) appendLine("Location: ${profile.currentLocation}")
            appendLine("TEFL Level: ${TeflLevel.fromRaw(profile.teflLevel).label}")
            appendLine("Experience: ${profile.yearsExperience} yrs")
            appendLine("AI Job Manager: ${if (profile.aiJobManagerEnabled) "ON" else "OFF"}")
            if (profile.cvFileName.isNotBlank()) appendLine("Attached CV: ${profile.cvFileName}")
            if (profile.cvSummaryText.isNotBlank()) {
                appendLine()
                appendLine("CV HIGHLIGHTS")
                appendLine(profile.cvSummaryText)
            }
            appendLine()
            appendLine("CERTIFICATIONS & VAULT (${certifications.size})")
            if (certifications.isEmpty()) {
                appendLine("- None saved yet.")
            } else {
                for (cert in certifications) {
                    val details = listOfNotNull(
                        cert.issuer.takeIf { it.isNotBlank() },
                        cert.issueDate.takeIf { it.isNotBlank() },
                        cert.documentFileName.takeIf { it.isNotBlank() }
                    ).joinToString(" | ")
                    appendLine("- ${cert.title}${if (details.isNotBlank()) " ($details)" else ""}")
                }
            }
            appendLine()
            appendLine("APPLICATIONS (${applications.size})")
            if (applications.isEmpty()) {
                appendLine("- None tracked yet.")
            } else {
                for (app in applications) {
                    appendLine("- [${ApplicationStatus.fromRaw(app.status).label}] ${app.jobTitle} at ${app.schoolName} (${app.matchScore}%)")
                    if (app.appliedDateLabel.isNotBlank()) appendLine("  Applied: ${app.appliedDateLabel}")
                    if (app.applyUrl.isNotBlank()) appendLine("  Link: ${app.applyUrl}")
                    if (app.notes.isNotBlank()) appendLine("  Notes: ${app.notes}")
                }
            }
            appendLine()
            appendLine("MATCHED JOBS (${matchedJobs.size})")
            if (matchedJobs.isEmpty()) {
                appendLine("- No cached matches yet.")
            } else {
                for (job in matchedJobs.take(50)) {
                    val verdict = if (job.aiReviewed && job.aiVerdict.isNotBlank()) " • AI: ${job.aiVerdict}" else ""
                    appendLine("- ${job.title} — ${job.company} (${job.matchScore}%$verdict)")
                    if (job.location.isNotBlank()) appendLine("  Location: ${job.location} ${job.salaryText}")
                    if (job.applyUrl.isNotBlank()) appendLine("  Apply: ${job.applyUrl}")
                }
            }
        }
    }

    fun writeTextToUri(context: Context, destinationUri: Uri, content: String): Result<Unit> = runCatching {
        context.contentResolver.openOutputStream(destinationUri)?.use { out ->
            out.write(content.toByteArray(Charsets.UTF_8))
            out.flush()
        } ?: error("Could not save file to the selected location.")
    }

    fun copyVaultFileToUri(context: Context, localPath: String, destinationUri: Uri): Result<Unit> = runCatching {
        if (localPath.isBlank()) error("No CV file is currently attached.")
        val vaultDir = File(context.filesDir, "vault").canonicalFile
        val source = File(localPath).canonicalFile
        if (!source.path.startsWith(vaultDir.path) || !source.exists()) {
            error("The attached file could not be found on this device.")
        }
        FileInputStream(source).use { input ->
            context.contentResolver.openOutputStream(destinationUri)?.use { out ->
                input.copyTo(out)
                out.flush()
            } ?: error("Could not save PDF to the selected location.")
        }
    }
}
