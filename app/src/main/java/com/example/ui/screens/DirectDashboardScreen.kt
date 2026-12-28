package com.example.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AssignmentTurnedIn
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.Link
import androidx.compose.material.icons.rounded.OpenInNew
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.School
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.ApplicationStatus
import com.example.data.JobApplication
import com.example.data.MatchedJob
import com.example.data.OpportunityCategory
import com.example.data.OpportunityDirectory
import com.example.data.TeflSiteAccount
import com.example.data.UserProfile
import com.example.ui.CvUploadState
import com.example.ui.FetchStatusState
import com.example.ui.components.CategoryPill
import com.example.ui.components.CvMatchCard
import com.example.ui.components.MatchScoreRing
import com.example.ui.components.StatusPill
import com.example.ui.components.TeflSitesSyncSheet
import com.example.ui.components.statusColor
import com.example.ui.theme.EmeraldAccent
import com.example.ui.theme.RoyalIndigo
import com.example.ui.theme.RoyalIndigoDark
import com.example.ui.theme.VioletHighlight
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private const val DIRECT_APK_RELEASE_URL = "https://github.com/motivationxyrik-cmd/Rida/releases/latest"

@Composable
fun DirectDashboardScreen(
    profile: UserProfile,
    matchedJobs: List<MatchedJob>,
    applications: List<JobApplication>,
    fetchStatus: FetchStatusState,
    cvUploadState: CvUploadState = CvUploadState(),
    lastFetchEpochMs: Long,
    online24x7FastMode: Boolean,
    connectedTeflSites: Set<String>,
    onToggleOnline24x7: (Boolean) -> Unit,
    onFetchNow: () -> Unit,
    onUploadCv: (Uri) -> Unit = {},
    onRematchWithCv: () -> Unit = {},
    onRunDailyAutoPrep: () -> Unit,
    onOpenJobsTab: () -> Unit,
    onOpenTrackerTab: () -> Unit,
    onOpenAssistantTab: () -> Unit,
    onAiApplyJob: (MatchedJob) -> Unit,
    onMarkApplied: (JobApplication) -> Unit,
    onToggleConnectedSite: (TeflSiteAccount) -> Unit,
    onSaveTeflSite: (TeflSiteAccount) -> Unit,
    onDraftTeflSite: (TeflSiteAccount) -> Unit,
    onShowMessage: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var showTeflSheet by remember { mutableStateOf(false) }

    val unseenCount = remember(matchedJobs) { matchedJobs.count { !it.seen } }
    val draftingCount = remember(applications) {
        applications.count { ApplicationStatus.fromRaw(it.status) == ApplicationStatus.DRAFTING }
    }
    val appliedTotal = remember(applications) {
        applications.count {
            ApplicationStatus.fromRaw(it.status) in listOf(
                ApplicationStatus.APPLIED,
                ApplicationStatus.INTERVIEW,
                ApplicationStatus.OFFER
            )
        }
    }
    val topJobs = remember(matchedJobs) {
        matchedJobs.sortedByDescending { it.matchScore }.take(4)
    }
    val readyQueue = remember(applications) {
        applications.filter {
            ApplicationStatus.fromRaw(it.status) in listOf(ApplicationStatus.DRAFTING, ApplicationStatus.SAVED)
        }.take(4)
    }

    LazyColumn(
        modifier = modifier.fillMaxWidth(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Hero Command Banner
        item(key = "dash_hero") {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(MaterialTheme.shapes.extraLarge)
                    .background(
                        Brush.linearGradient(
                            listOf(RoyalIndigoDark, RoyalIndigo, VioletHighlight)
                        )
                    )
                    .padding(20.dp)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = Color.White.copy(alpha = 0.18f)
                        ) {
                            Text(
                                text = if (online24x7FastMode) "24/7 ONLINE AUTO-SEARCH ACTIVE" else "SCHEDULED SEARCH MODE",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = Color.White,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }
                        Text(
                            text = if (lastFetchEpochMs > 0L) {
                                SimpleDateFormat("h:mm a", Locale.getDefault()).format(Date(lastFetchEpochMs))
                            } else "Ready",
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.White.copy(alpha = 0.85f)
                        )
                    }

                    Text(
                        text = "Career & MS Command Dashboard",
                        style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold),
                        color = Color.White
                    )
                    Text(
                        text = "${profile.fullName} • English Teaching, Call Center, HR & MS Abroad • China, UAE, South Korea, Pakistan & UK",
                        style = MaterialTheme.typography.bodySmall,
                        color = Color.White.copy(alpha = 0.88f)
                    )

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Button(
                            onClick = onFetchNow,
                            enabled = !fetchStatus.isFetching,
                            shape = MaterialTheme.shapes.medium,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = EmeraldAccent,
                                contentColor = Color.White
                            ),
                            modifier = Modifier.testTag("dashboard_scan_now_button")
                        ) {
                            if (fetchStatus.isFetching) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(16.dp),
                                    strokeWidth = 2.dp,
                                    color = Color.White
                                )
                                Spacer(Modifier.width(8.dp))
                                Text("Scanning...")
                            } else {
                                Icon(Icons.Rounded.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("Scan Live Jobs")
                            }
                        }
                        OutlinedButton(
                            onClick = onOpenAssistantTab,
                            shape = MaterialTheme.shapes.medium,
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.White)
                        ) {
                            Icon(Icons.Rounded.AutoAwesome, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Assistant")
                        }
                    }
                }
            }
        }

        // Prominent CV Upload & Gemini Match Engine card
        item(key = "dash_cv_match_card") {
            CvMatchCard(
                profile = profile,
                cvState = cvUploadState,
                hasJobs = matchedJobs.isNotEmpty(),
                isReviewingJobs = fetchStatus.isReviewing,
                onUploadCv = onUploadCv,
                onRematchWithCv = onRematchWithCv
            )
        }

        // Prominent Free Direct APK Download Banner — No Google Play Store account required
        item(key = "dash_direct_apk") {
            Surface(
                shape = MaterialTheme.shapes.large,
                color = MaterialTheme.colorScheme.secondaryContainer,
                tonalElevation = 1.dp,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("direct_apk_download_banner")
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = EmeraldAccent
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Download,
                                contentDescription = "Free direct APK download",
                                tint = Color.White,
                                modifier = Modifier
                                    .padding(10.dp)
                                    .size(22.dp)
                            )
                        }
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Free Direct APK Download",
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.onSecondaryContainer
                            )
                            Text(
                                text = "Install directly on your Android phone — 100% free, no Google Play Store account required.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSecondaryContainer.copy(alpha = 0.88f)
                            )
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(
                            onClick = {
                                runCatching {
                                    context.startActivity(
                                        Intent(Intent.ACTION_VIEW, Uri.parse(DIRECT_APK_RELEASE_URL))
                                    )
                                }.onFailure {
                                    onShowMessage("Open $DIRECT_APK_RELEASE_URL in your phone browser.")
                                }
                            },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = EmeraldAccent,
                                contentColor = Color.White
                            ),
                            shape = MaterialTheme.shapes.medium,
                            modifier = Modifier
                                .weight(1.3f)
                                .testTag("direct_download_free_apk_button")
                        ) {
                            Icon(Icons.Rounded.Download, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Download Free APK", maxLines = 1, overflow = TextOverflow.Ellipsis)
                        }
                        OutlinedButton(
                            onClick = {
                                val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
                                cm?.setPrimaryClip(ClipData.newPlainText("TEFLPath APK URL", DIRECT_APK_RELEASE_URL))
                                onShowMessage("Direct APK link copied — open in any browser to install free.")
                            },
                            shape = MaterialTheme.shapes.medium,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("copy_apk_link_button")
                        ) {
                            Icon(Icons.Rounded.ContentCopy, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Copy Link", maxLines = 1, overflow = TextOverflow.Ellipsis)
                        }
                    }
                }
            }
        }

        // Adaptive KPI Metrics Grid (4-across on wide screens, 2x2 on narrow screens)
        item(key = "dash_kpi_grid") {
            BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
                val wide = maxWidth >= 680.dp
                if (wide) {
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        DashKpiCard("Live Matches", "${matchedJobs.size}", "$unseenCount new", MaterialTheme.colorScheme.primary, Icons.Rounded.Public, Modifier.weight(1f), onOpenJobsTab)
                        DashKpiCard("Ready Drafts", "$draftingCount", "In Tracker", VioletHighlight, Icons.Rounded.AutoAwesome, Modifier.weight(1f), onOpenTrackerTab)
                        DashKpiCard("Applied", "$appliedTotal", "${applications.size} total", EmeraldAccent, Icons.Rounded.AssignmentTurnedIn, Modifier.weight(1f), onOpenTrackerTab)
                        DashKpiCard("Official Links", "${OpportunityDirectory.totalCount}", "${connectedTeflSites.size}/${OpportunityDirectory.teflGoogleReadySites.size} sites", RoyalIndigo, Icons.Rounded.Link, Modifier.weight(1f), onOpenJobsTab)
                    }
                } else {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            DashKpiCard("Live Matches", "${matchedJobs.size}", "$unseenCount new", MaterialTheme.colorScheme.primary, Icons.Rounded.Public, Modifier.weight(1f), onOpenJobsTab)
                            DashKpiCard("Ready Drafts", "$draftingCount", "In Tracker", VioletHighlight, Icons.Rounded.AutoAwesome, Modifier.weight(1f), onOpenTrackerTab)
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            DashKpiCard("Applied", "$appliedTotal", "${applications.size} total", EmeraldAccent, Icons.Rounded.AssignmentTurnedIn, Modifier.weight(1f), onOpenTrackerTab)
                            DashKpiCard("Official Links", "${OpportunityDirectory.totalCount}", "${connectedTeflSites.size}/${OpportunityDirectory.teflGoogleReadySites.size} sites", RoyalIndigo, Icons.Rounded.Link, Modifier.weight(1f), onOpenJobsTab)
                        }
                    }
                }
            }
        }

        // Quick Command Controls & 24/7 Switch
        item(key = "dash_quick_commands") {
            Surface(
                shape = MaterialTheme.shapes.large,
                color = MaterialTheme.colorScheme.surface,
                tonalElevation = 1.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Quick Command Center",
                                style = MaterialTheme.typography.titleMedium
                            )
                            Text(
                                text = if (online24x7FastMode) "24/7 online background search ON (~15 min)" else "Scheduled every ${profile.autoFetchHours}h",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Switch(
                            checked = online24x7FastMode,
                            onCheckedChange = onToggleOnline24x7,
                            modifier = Modifier.testTag("dash_24x7_switch")
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedButton(
                            onClick = onRunDailyAutoPrep,
                            shape = MaterialTheme.shapes.medium,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("dash_run_autoprep_button")
                        ) {
                            Icon(Icons.Rounded.PlayArrow, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Auto-Prep", maxLines = 1, overflow = TextOverflow.Ellipsis)
                        }
                        OutlinedButton(
                            onClick = { showTeflSheet = true },
                            shape = MaterialTheme.shapes.medium,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("dash_open_teacher_record_button")
                        ) {
                            Icon(Icons.Rounded.School, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Teacher Record", maxLines = 1, overflow = TextOverflow.Ellipsis)
                        }
                    }
                }
            }
        }

        // Pipeline Progress Bars
        item(key = "dash_pipeline") {
            Surface(
                shape = MaterialTheme.shapes.large,
                color = MaterialTheme.colorScheme.surface,
                tonalElevation = 1.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Application Pipeline", style = MaterialTheme.typography.titleMedium)
                        TextButton(onClick = onOpenTrackerTab) { Text("Full Tracker") }
                    }
                    val total = applications.size.coerceAtLeast(1)
                    listOf(
                        ApplicationStatus.SAVED,
                        ApplicationStatus.DRAFTING,
                        ApplicationStatus.APPLIED,
                        ApplicationStatus.INTERVIEW,
                        ApplicationStatus.OFFER
                    ).forEach { st ->
                        val count = applications.count { ApplicationStatus.fromRaw(it.status) == st }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Text(
                                text = st.label,
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.width(72.dp)
                            )
                            LinearProgressIndicator(
                                progress = { count.toFloat() / total.toFloat() },
                                color = statusColor(st),
                                trackColor = MaterialTheme.colorScheme.surfaceVariant,
                                modifier = Modifier
                                    .weight(1f)
                                    .height(8.dp)
                                    .clip(RoundedCornerShape(50))
                            )
                            Text(
                                text = "$count",
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.width(24.dp)
                            )
                        }
                    }
                }
            }
        }

        // Responsive 2-column split: Top Matches | Ready-to-Submit Queue
        item(key = "dash_split_panels") {
            BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
                val twoColumns = maxWidth >= 680.dp
                if (twoColumns) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalAlignment = Alignment.Top
                    ) {
                        TopMatchesPanel(
                            jobs = topJobs,
                            onViewAll = onOpenJobsTab,
                            onAiApply = onAiApplyJob,
                            modifier = Modifier.weight(1f)
                        )
                        ReadyQueuePanel(
                            apps = readyQueue,
                            onViewAll = onOpenTrackerTab,
                            onMarkApplied = onMarkApplied,
                            modifier = Modifier.weight(1f)
                        )
                    }
                } else {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        ReadyQueuePanel(
                            apps = readyQueue,
                            onViewAll = onOpenTrackerTab,
                            onMarkApplied = onMarkApplied
                        )
                        TopMatchesPanel(
                            jobs = topJobs,
                            onViewAll = onOpenJobsTab,
                            onAiApply = onAiApplyJob
                        )
                    }
                }
            }
        }
    }

    if (showTeflSheet) {
        TeflSitesSyncSheet(
            userEmail = profile.email,
            connectedIds = connectedTeflSites,
            onToggleConnected = onToggleConnectedSite,
            onSaveSite = onSaveTeflSite,
            onDraftSite = onDraftTeflSite,
            onShowMessage = onShowMessage,
            onDismiss = { showTeflSheet = false }
        )
    }
}

@Composable
private fun DashKpiCard(
    label: String,
    value: String,
    subtitle: String,
    accent: Color,
    icon: ImageVector,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Surface(
        shape = MaterialTheme.shapes.large,
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 1.dp,
        modifier = modifier.clickable(onClick = onClick)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = accent,
                    modifier = Modifier.size(18.dp)
                )
            }
            Spacer(Modifier.height(6.dp))
            Text(
                text = value,
                style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.labelSmall,
                color = accent
            )
        }
    }
}

@Composable
private fun TopMatchesPanel(
    jobs: List<MatchedJob>,
    onViewAll: () -> Unit,
    onAiApply: (MatchedJob) -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = MaterialTheme.shapes.large,
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 1.dp,
        modifier = modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Top Matched Roles", style = MaterialTheme.typography.titleMedium)
                TextButton(onClick = onViewAll) { Text("View All") }
            }
            if (jobs.isEmpty()) {
                Text(
                    text = "Tap Scan Live Jobs above to pull English Teaching, Call Center, and HR openings.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            } else {
                jobs.forEach { job ->
                    Surface(
                        shape = MaterialTheme.shapes.medium,
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            MatchScoreRing(score = job.matchScore.toInt(), size = 40.dp)
                            Spacer(Modifier.width(10.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = job.title,
                                    style = MaterialTheme.typography.titleSmall,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = "${job.company} • ${job.location}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Spacer(Modifier.height(4.dp))
                                CategoryPill(category = OpportunityCategory.fromRaw(job.category))
                            }
                            TextButton(onClick = { onAiApply(job) }) { Text("Draft") }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ReadyQueuePanel(
    apps: List<JobApplication>,
    onViewAll: () -> Unit,
    onMarkApplied: (JobApplication) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    Surface(
        shape = MaterialTheme.shapes.large,
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 1.dp,
        modifier = modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Ready-to-Submit Queue", style = MaterialTheme.typography.titleMedium)
                TextButton(onClick = onViewAll) { Text("Tracker") }
            }
            if (apps.isEmpty()) {
                Text(
                    text = "Tap Auto-Prep above to draft tailored applications & MS scholarship SOPs right into your queue.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            } else {
                apps.forEach { app ->
                    Surface(
                        shape = MaterialTheme.shapes.medium,
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(10.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = app.jobTitle,
                                    style = MaterialTheme.typography.titleSmall,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f)
                                )
                                StatusPill(status = ApplicationStatus.fromRaw(app.status))
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                CategoryPill(category = OpportunityCategory.fromRaw(app.category))
                                Spacer(Modifier.weight(1f))
                                if (app.applyUrl.isNotBlank()) {
                                    TextButton(
                                        onClick = {
                                            runCatching {
                                                context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(app.applyUrl)))
                                            }
                                        }
                                    ) {
                                        Icon(Icons.Rounded.OpenInNew, contentDescription = null, modifier = Modifier.size(14.dp))
                                        Spacer(Modifier.width(4.dp))
                                        Text("Open")
                                    }
                                }
                                TextButton(onClick = { onMarkApplied(app) }) {
                                    Text("Applied")
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
