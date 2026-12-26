package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AddToHomeScreen
import androidx.compose.material.icons.rounded.AssignmentTurnedIn
import androidx.compose.material.icons.rounded.CloudDone
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.DownloadForOffline
import androidx.compose.material.icons.rounded.FileDownload
import androidx.compose.material.icons.rounded.OpenInNew
import androidx.compose.material.icons.rounded.Widgets
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.core.HomeScreenShortcutHelper
import com.example.data.ApplicationStatus
import com.example.data.JobApplication
import com.example.data.OpportunityCategory
import com.example.data.WorkMode
import com.example.ui.StreamUiState
import com.example.ui.components.CategoryPill
import com.example.ui.components.EmptyStatePanel
import com.example.ui.components.MatchScoreRing
import com.example.ui.components.StatusPill
import com.example.ui.components.statusColor
import com.example.widget.TeflPathWidgetProvider
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DashboardScreen(
    applicationsState: StreamUiState<List<JobApplication>>,
    isDownloadingOffline: Boolean = false,
    lastOfflineSyncEpochMs: Long = 0L,
    offlineItemCount: Int = 0,
    onDownloadOffline: () -> Unit = {},
    onExportReportToUri: (Uri) -> Unit = {},
    onShowMessage: (String) -> Unit = {},
    onUpdateStatus: (JobApplication, ApplicationStatus) -> Unit,
    onUpdateDetails: (JobApplication) -> Unit,
    onAddManual: (title: String, school: String, location: String, mode: WorkMode, salary: String, url: String) -> Unit,
    onDelete: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val reportSaver = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("text/plain")
    ) { uri ->
        if (uri != null) onExportReportToUri(uri)
    }
    var selectedFilter by remember { mutableStateOf<ApplicationStatus?>(null) }
    var editingApp by remember { mutableStateOf<JobApplication?>(null) }
    var showAddSheet by remember { mutableStateOf(false) }

    val apps = (applicationsState as? StreamUiState.Success)?.data.orEmpty()
    val filtered by remember(apps, selectedFilter) {
        derivedStateOf {
            if (selectedFilter == null) apps
            else apps.filter { ApplicationStatus.fromRaw(it.status) == selectedFilter }
        }
    }

    val activeCount = remember(apps) {
        apps.count {
            ApplicationStatus.fromRaw(it.status) in listOf(
                ApplicationStatus.SAVED, ApplicationStatus.DRAFTING, ApplicationStatus.APPLIED, ApplicationStatus.INTERVIEW
            )
        }
    }
    val interviewCount = remember(apps) {
        apps.count { ApplicationStatus.fromRaw(it.status) == ApplicationStatus.INTERVIEW }
    }
    val offerCount = remember(apps) {
        apps.count { ApplicationStatus.fromRaw(it.status) == ApplicationStatus.OFFER }
    }
    val avgMatch = remember(apps) {
        if (apps.isEmpty()) 0 else (apps.sumOf { it.matchScore } / apps.size).toInt()
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        floatingActionButton = {
            FloatingActionButton(
                onClick = { showAddSheet = true },
                containerColor = MaterialTheme.colorScheme.secondary,
                contentColor = MaterialTheme.colorScheme.onSecondary,
                modifier = Modifier.testTag("add_application_fab")
            ) {
                Icon(Icons.Rounded.Add, contentDescription = "Add job application")
            }
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 92.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Text(
                    text = "Application Tracker",
                    style = MaterialTheme.typography.headlineLarge,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Text(
                    text = "Monitor drafts, submissions, interviews, and offers in one place.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            // Pipeline donut + KPI summary card
            item {
                PipelineSummaryCard(
                    apps = apps,
                    activeCount = activeCount,
                    interviewCount = interviewCount,
                    offerCount = offerCount,
                    avgMatch = avgMatch
                )
            }

            // Download for Offline Usage & Home Screen card
            item {
                OfflineDownloadCard(
                    isDownloading = isDownloadingOffline,
                    lastSyncEpochMs = lastOfflineSyncEpochMs,
                    itemCount = offlineItemCount,
                    onDownloadOffline = onDownloadOffline,
                    onExportReport = {
                        val stamp = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())
                        reportSaver.launch("TEFLPath_Report_$stamp.txt")
                    },
                    onPinHomeScreen = {
                        HomeScreenShortcutHelper.pinToHomeScreen(
                            context = context,
                            shortcutId = "teflpath_home",
                            label = "TEFLPath",
                            openTab = "tracker"
                        ).onSuccess(onShowMessage)
                            .onFailure { onShowMessage(it.localizedMessage ?: "Shortcut unavailable on this launcher.") }
                    },
                    onPinWidget = {
                        TeflPathWidgetProvider.requestPinWidget(context)
                            .onSuccess(onShowMessage)
                            .onFailure { onShowMessage(it.localizedMessage ?: "Add widget via Home Screen → Widgets → TEFLPath.") }
                    },
                    onDownloadApp = {
                        runCatching {
                            context.startActivity(
                                Intent(Intent.ACTION_VIEW, Uri.parse("https://github.com/motivationxyrik-cmd/Rida/releases/latest"))
                            )
                        }.onFailure {
                            onShowMessage("Open github.com/motivationxyrik-cmd/Rida/releases/latest to download the APK.")
                        }
                    }
                )
            }

            // Status filter chips
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    FilterChip(
                        selected = selectedFilter == null,
                        onClick = { selectedFilter = null },
                        label = { Text("All (${apps.size})") },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = MaterialTheme.colorScheme.primary,
                            selectedLabelColor = MaterialTheme.colorScheme.onPrimary
                        )
                    )
                    ApplicationStatus.entries.forEach { st ->
                        val count = apps.count { ApplicationStatus.fromRaw(it.status) == st }
                        if (count > 0 || st in listOf(ApplicationStatus.APPLIED, ApplicationStatus.INTERVIEW, ApplicationStatus.OFFER)) {
                            FilterChip(
                                selected = selectedFilter == st,
                                onClick = { selectedFilter = st },
                                label = { Text("${st.label} ($count)") },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = MaterialTheme.colorScheme.primary,
                                    selectedLabelColor = MaterialTheme.colorScheme.onPrimary
                                )
                            )
                        }
                    }
                }
            }

            when (applicationsState) {
                is StreamUiState.Loading -> {
                    item {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 40.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            CircularProgressIndicator()
                        }
                    }
                }
                is StreamUiState.Error -> {
                    item {
                        EmptyStatePanel(
                            icon = Icons.Rounded.AssignmentTurnedIn,
                            title = "Tracker unavailable",
                            subtitle = applicationsState.message
                        )
                    }
                }
                is StreamUiState.Success -> {
                    if (filtered.isEmpty()) {
                        item {
                            EmptyStatePanel(
                                icon = Icons.Rounded.AssignmentTurnedIn,
                                title = if (apps.isEmpty()) "No applications yet" else "No entries in this stage",
                                subtitle = "Save a matched TEFL job, draft one with the AI assistant, or tap + to log a direct application.",
                                actionLabel = "Add Application",
                                onAction = { showAddSheet = true }
                            )
                        }
                    } else {
                        items(filtered, key = { it.id }) { app ->
                            ApplicationCard(
                                app = app,
                                onTap = { editingApp = app },
                                onAdvance = { next -> onUpdateStatus(app, next) },
                                onOpenUrl = {
                                    if (app.applyUrl.isNotBlank()) {
                                        runCatching {
                                            context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(app.applyUrl)))
                                        }
                                    }
                                }
                            )
                        }
                    }
                }
            }
        }
    }

    editingApp?.let { app ->
        ApplicationDetailSheet(
            app = app,
            onDismiss = { editingApp = null },
            onSave = { updated ->
                onUpdateDetails(updated)
                editingApp = null
            },
            onDelete = {
                onDelete(app.id)
                editingApp = null
            }
        )
    }

    if (showAddSheet) {
        AddManualApplicationSheet(
            onDismiss = { showAddSheet = false },
            onCreate = { title, school, location, mode, salary, url ->
                onAddManual(title, school, location, mode, salary, url)
                showAddSheet = false
            }
        )
    }
}

@Composable
private fun PipelineSummaryCard(
    apps: List<JobApplication>,
    activeCount: Int,
    interviewCount: Int,
    offerCount: Int,
    avgMatch: Int
) {
    val segments = ApplicationStatus.entries.map { status ->
        status to apps.count { ApplicationStatus.fromRaw(it.status) == status }
    }.filter { it.second > 0 }
    val trackColor = MaterialTheme.colorScheme.outlineVariant
    val total = apps.size.coerceAtLeast(1)

    Surface(
        shape = MaterialTheme.shapes.extraLarge,
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 2.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(18.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier.size(92.dp),
                    contentAlignment = Alignment.Center
                ) {
                    val segColors = segments.map { statusColor(it.first) to it.second }
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val stroke = Stroke(width = 11.dp.toPx(), cap = StrokeCap.Butt)
                        if (segColors.isEmpty()) {
                            drawArc(trackColor, 0f, 360f, false, style = stroke)
                        } else {
                            var start = -90f
                            for ((color, count) in segColors) {
                                val sweep = (count.toFloat() / total.toFloat()) * 360f
                                drawArc(color, start, sweep, false, style = stroke)
                                start += sweep
                            }
                        }
                    }
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = "${apps.size}",
                            style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "Total",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                Spacer(Modifier.width(18.dp))
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        KpiTile("Active", activeCount.toString(), Modifier.weight(1f))
                        KpiTile("Interviews", interviewCount.toString(), Modifier.weight(1f))
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        KpiTile("Offers", offerCount.toString(), Modifier.weight(1f))
                        KpiTile("Avg Match", "$avgMatch%", Modifier.weight(1f))
                    }
                }
            }
        }
    }
}

@Composable
private fun KpiTile(label: String, value: String, modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f)
    ) {
        Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)) {
            Text(
                text = value,
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.primary
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun OfflineDownloadCard(
    isDownloading: Boolean,
    lastSyncEpochMs: Long,
    itemCount: Int,
    onDownloadOffline: () -> Unit,
    onExportReport: () -> Unit,
    onPinHomeScreen: () -> Unit,
    onPinWidget: () -> Unit,
    onDownloadApp: () -> Unit
) {
    val isReady = lastSyncEpochMs > 0L
    val syncLabel = if (isReady) {
        val fmt = SimpleDateFormat("MMM d, h:mm a", Locale.getDefault())
        "Ready offline • $itemCount items saved (${fmt.format(Date(lastSyncEpochMs))})"
    } else {
        "Save data offline, download a report file, or pin the live widget to your home screen."
    }

    Surface(
        shape = MaterialTheme.shapes.large,
        color = if (isReady) {
            MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.65f)
        } else {
            MaterialTheme.colorScheme.surface
        },
        tonalElevation = 1.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = if (isReady) {
                        MaterialTheme.colorScheme.secondary
                    } else {
                        MaterialTheme.colorScheme.primaryContainer
                    }
                ) {
                    Icon(
                        imageVector = if (isReady) Icons.Rounded.CloudDone else Icons.Rounded.DownloadForOffline,
                        contentDescription = null,
                        tint = if (isReady) MaterialTheme.colorScheme.onSecondary else MaterialTheme.colorScheme.primary,
                        modifier = Modifier
                            .padding(8.dp)
                            .size(20.dp)
                    )
                }
                Spacer(Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = if (isReady) "Offline Mode & Downloads" else "Download & Home Screen",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = syncLabel,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Button(
                    onClick = onDownloadOffline,
                    enabled = !isDownloading,
                    shape = MaterialTheme.shapes.medium,
                    modifier = Modifier
                        .weight(1.15f)
                        .testTag("download_offline_button")
                ) {
                    if (isDownloading) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(16.dp),
                            strokeWidth = 2.dp,
                            color = MaterialTheme.colorScheme.onPrimary
                        )
                        Spacer(Modifier.width(6.dp))
                        Text("Saving...")
                    } else {
                        Icon(
                            imageVector = Icons.Rounded.DownloadForOffline,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(if (isReady) "Update Offline" else "Save Offline", maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                }
                OutlinedButton(
                    onClick = onExportReport,
                    shape = MaterialTheme.shapes.medium,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("export_report_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.FileDownload,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(Modifier.width(4.dp))
                    Text("Save Report", maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedButton(
                    onClick = onPinHomeScreen,
                    shape = MaterialTheme.shapes.medium,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("dashboard_add_to_home_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.AddToHomeScreen,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(Modifier.width(4.dp))
                    Text("App Shortcut", maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
                OutlinedButton(
                    onClick = onPinWidget,
                    shape = MaterialTheme.shapes.medium,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("dashboard_pin_widget_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Widgets,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(Modifier.width(4.dp))
                    Text("Add Widget", maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
            }

            OutlinedButton(
                onClick = onDownloadApp,
                shape = MaterialTheme.shapes.medium,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("dashboard_download_apk_button")
            ) {
                Icon(
                    imageVector = Icons.Rounded.FileDownload,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(Modifier.width(6.dp))
                Text("Download App (APK)")
            }
        }
    }
}

@Composable
private fun ApplicationCard(
    app: JobApplication,
    onTap: () -> Unit,
    onAdvance: (ApplicationStatus) -> Unit,
    onOpenUrl: () -> Unit
) {
    val status = ApplicationStatus.fromRaw(app.status)
    val nextStatus = when (status) {
        ApplicationStatus.SAVED -> ApplicationStatus.DRAFTING
        ApplicationStatus.DRAFTING -> ApplicationStatus.APPLIED
        ApplicationStatus.APPLIED -> ApplicationStatus.INTERVIEW
        ApplicationStatus.INTERVIEW -> ApplicationStatus.OFFER
        else -> null
    }

    Surface(
        shape = MaterialTheme.shapes.large,
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 1.dp,
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onTap)
            .testTag("application_card")
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.Top) {
                MatchScoreRing(score = app.matchScore.toInt(), size = 46.dp)
                Spacer(Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = app.jobTitle,
                        style = MaterialTheme.typography.titleMedium,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "${app.schoolName} • ${app.location}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(Modifier.height(6.dp))
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        StatusPill(status = status)
                        CategoryPill(category = OpportunityCategory.fromRaw(app.category))
                        if (app.appliedDateLabel.isNotBlank()) {
                            Text(
                                text = app.appliedDateLabel,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
                if (app.applyUrl.isNotBlank()) {
                    IconButton(onClick = onOpenUrl) {
                        Icon(
                            Icons.Rounded.OpenInNew,
                            contentDescription = "Open posting URL",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }
            if (nextStatus != null) {
                Spacer(Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (app.coverLetter.isNotBlank()) "Tailored draft attached" else "Tap to add notes or draft",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.weight(1f),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        if (app.applyUrl.isNotBlank() && status in listOf(ApplicationStatus.SAVED, ApplicationStatus.DRAFTING)) {
                            TextButton(
                                onClick = onOpenUrl,
                                modifier = Modifier.testTag("open_submit_button")
                            ) {
                                Text("Open & Submit")
                            }
                        }
                        TextButton(onClick = { onAdvance(nextStatus) }) {
                            Text(
                                if (status == ApplicationStatus.DRAFTING) "Mark Applied"
                                else "Move to ${nextStatus.label}"
                            )
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ApplicationDetailSheet(
    app: JobApplication,
    onDismiss: () -> Unit,
    onSave: (JobApplication) -> Unit,
    onDelete: () -> Unit
) {
    var status by remember { mutableStateOf(ApplicationStatus.fromRaw(app.status)) }
    var notes by remember { mutableStateOf(app.notes) }
    var coverLetter by remember { mutableStateOf(app.coverLetter) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(app.jobTitle, style = MaterialTheme.typography.headlineSmall)
                    Text(
                        "${app.schoolName} • ${app.location}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                IconButton(onClick = onDelete) {
                    Icon(
                        Icons.Rounded.DeleteOutline,
                        contentDescription = "Delete application",
                        tint = MaterialTheme.colorScheme.error
                    )
                }
            }

            Text("Status", style = MaterialTheme.typography.titleSmall)
            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                ApplicationStatus.entries.forEach { st ->
                    FilterChip(
                        selected = status == st,
                        onClick = { status = st },
                        label = { Text(st.label) }
                    )
                }
            }

            OutlinedTextField(
                value = notes,
                onValueChange = { notes = it },
                label = { Text("Notes / Interview Prep") },
                minLines = 2,
                maxLines = 5,
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = coverLetter,
                onValueChange = { coverLetter = it },
                label = { Text("Cover Letter / Tailored Draft") },
                minLines = 4,
                maxLines = 10,
                modifier = Modifier.fillMaxWidth()
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedButton(onClick = onDismiss, modifier = Modifier.weight(1f)) {
                    Text("Cancel")
                }
                Button(
                    onClick = {
                        onSave(
                            app.copy(
                                status = status.name,
                                notes = notes.trim(),
                                coverLetter = coverLetter.trim()
                            )
                        )
                    },
                    modifier = Modifier.weight(1f)
                ) {
                    Text("Save Changes")
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AddManualApplicationSheet(
    onDismiss: () -> Unit,
    onCreate: (title: String, school: String, location: String, mode: WorkMode, salary: String, url: String) -> Unit
) {
    var title by remember { mutableStateOf("") }
    var school by remember { mutableStateOf("") }
    var location by remember { mutableStateOf("") }
    var salary by remember { mutableStateOf("") }
    var url by remember { mutableStateOf("") }
    var mode by remember { mutableStateOf(WorkMode.REMOTE) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text("Log Application", style = MaterialTheme.typography.headlineSmall)
            OutlinedTextField(
                value = title,
                onValueChange = { title = it },
                label = { Text("Role title *") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = school,
                onValueChange = { school = it },
                label = { Text("School / employer *") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = location,
                onValueChange = { location = it },
                label = { Text("City / Country / Remote") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf(WorkMode.REMOTE, WorkMode.ABROAD, WorkMode.HYBRID).forEach { m ->
                    FilterChip(
                        selected = mode == m,
                        onClick = { mode = m },
                        label = { Text(m.label) }
                    )
                }
            }
            OutlinedTextField(
                value = salary,
                onValueChange = { salary = it },
                label = { Text("Salary (optional)") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = url,
                onValueChange = { url = it },
                label = { Text("Job link (optional)") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(Modifier.height(6.dp))
            Button(
                onClick = {
                    if (title.isNotBlank() && school.isNotBlank()) {
                        onCreate(title, school, location, mode, salary, url)
                    }
                },
                enabled = title.isNotBlank() && school.isNotBlank(),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Add to Tracker")
            }
        }
    }
}
