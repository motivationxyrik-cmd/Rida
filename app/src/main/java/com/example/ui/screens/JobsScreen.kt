package com.example.ui.screens

import android.Manifest
import android.content.Intent
import android.net.Uri
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AddToHomeScreen
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.BookmarkBorder
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.OpenInNew
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.WorkOutline
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.core.HomeScreenShortcutHelper
import com.example.core.JobNotificationHelper
import com.example.data.AiVerdict
import com.example.data.DirectoryLink
import com.example.data.JobFeedService
import com.example.data.MatchedJob
import com.example.data.OpportunityCategory
import com.example.data.OpportunityDirectory
import com.example.data.TeflLevel
import com.example.data.TeflSiteAccount
import com.example.data.UserProfile
import com.example.data.WorkMode
import com.example.ui.CvUploadState
import com.example.ui.FetchStatusState
import com.example.ui.StreamUiState
import com.example.ui.components.AiVerdictBadge
import com.example.ui.components.CategoryPill
import com.example.ui.components.CvMatchCard
import com.example.ui.components.DirectoryFilter
import com.example.ui.components.EmptyStatePanel
import com.example.ui.components.MatchScoreRing
import com.example.ui.components.TeflSitesSyncCard
import com.example.ui.components.TeflSitesSyncSheet
import com.example.ui.components.directorySectionItems
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private enum class JobFilter(val label: String) {
    ALL("All"),
    TEACHING("Teaching"),
    CALL_CENTER("Call Center"),
    HR("HR"),
    TARGET_COUNTRIES("Top 5 Countries"),
    STRONG_FIT("Strong Fit"),
    NEW("New"),
    REMOTE("Remote"),
    ABROAD("Abroad")
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun JobsScreen(
    profile: UserProfile,
    jobsState: StreamUiState<List<MatchedJob>>,
    fetchStatus: FetchStatusState,
    cvUploadState: CvUploadState = CvUploadState(),
    lastFetchEpochMs: Long,
    onFetchNow: () -> Unit,
    onUploadCv: (Uri) -> Unit = {},
    onRematchWithCv: () -> Unit = {},
    onReviewPending: () -> Unit,
    onToggleAiManager: (Boolean) -> Unit,
    onToggleAutoReview: (Boolean) -> Unit,
    onSaveJob: (MatchedJob) -> Unit,
    onAiApply: (MatchedJob) -> Unit,
    onMarkSeen: (MatchedJob) -> Unit,
    onSaveDirectoryLink: (DirectoryLink) -> Unit = {},
    onDraftDirectoryLink: (DirectoryLink) -> Unit = {},
    connectedTeflSites: Set<String> = emptySet(),
    onToggleConnectedSite: (TeflSiteAccount) -> Unit = {},
    onSaveTeflSite: (TeflSiteAccount) -> Unit = {},
    onDraftTeflSite: (TeflSiteAccount) -> Unit = {},
    online24x7FastMode: Boolean = true,
    onToggleOnline24x7: (Boolean) -> Unit = {},
    onShowMessage: (String) -> Unit = {},
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var viewModeIndex by remember { mutableIntStateOf(0) }
    var activeFilter by remember { mutableStateOf(JobFilter.ALL) }
    var directoryFilter by remember { mutableStateOf(DirectoryFilter.ALL) }
    var directoryQuery by remember { mutableStateOf("") }
    var showTeflSitesSheet by remember { mutableStateOf(false) }
    var inspectedJob by remember { mutableStateOf<MatchedJob?>(null) }
    var hasNotifPermission by remember {
        mutableStateOf(JobNotificationHelper.hasNotificationPermission(context))
    }

    val notificationLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        hasNotifPermission = granted
    }

    val allJobs = (jobsState as? StreamUiState.Success)?.data.orEmpty()
    val reviewedCount = remember(allJobs) { allJobs.count { it.aiReviewed } }
    val pendingReviewCount = remember(allJobs) { allJobs.count { !it.aiReviewed } }
    val unseenCount = remember(allJobs) { allJobs.count { !it.seen } }

    val allDirectoryLinks = remember { OpportunityDirectory.allLinks }
    val filteredDirectoryLinks by remember(allDirectoryLinks, directoryFilter, directoryQuery) {
        derivedStateOf {
            val q = directoryQuery.trim().lowercase(Locale.US)
            allDirectoryLinks.filter { link ->
                val matchesCat = when (directoryFilter) {
                    DirectoryFilter.ALL -> true
                    DirectoryFilter.SCHOLARSHIP -> link.category == OpportunityCategory.SCHOLARSHIP
                    DirectoryFilter.TEACHING -> link.category == OpportunityCategory.TEACHING
                    DirectoryFilter.CALL_CENTER -> link.category == OpportunityCategory.CALL_CENTER
                    DirectoryFilter.HR -> link.category == OpportunityCategory.HR
                    DirectoryFilter.TARGET_COUNTRIES -> link.isPriorityCountry
                }
                val matchesQuery = q.isEmpty() ||
                    link.title.lowercase(Locale.US).contains(q) ||
                    link.organization.lowercase(Locale.US).contains(q) ||
                    link.region.lowercase(Locale.US).contains(q) ||
                    link.notes.lowercase(Locale.US).contains(q) ||
                    link.category.label.lowercase(Locale.US).contains(q)
                matchesCat && matchesQuery
            }
        }
    }

    val filteredJobs by remember(allJobs, activeFilter) {
        derivedStateOf {
            when (activeFilter) {
                JobFilter.ALL -> allJobs
                JobFilter.TEACHING -> allJobs.filter {
                    OpportunityCategory.fromRaw(it.category) == OpportunityCategory.TEACHING
                }
                JobFilter.CALL_CENTER -> allJobs.filter {
                    OpportunityCategory.fromRaw(it.category) == OpportunityCategory.CALL_CENTER
                }
                JobFilter.HR -> allJobs.filter {
                    OpportunityCategory.fromRaw(it.category) == OpportunityCategory.HR
                }
                JobFilter.TARGET_COUNTRIES -> allJobs.filter {
                    JobFeedService.detectTargetCountry(it.title, it.location, it.description) != null
                }
                JobFilter.STRONG_FIT -> allJobs.filter {
                    AiVerdict.fromRaw(it.aiVerdict) == AiVerdict.STRONG_FIT || it.matchScore >= 80L
                }
                JobFilter.NEW -> allJobs.filter { !it.seen }
                JobFilter.REMOTE -> allJobs.filter { it.workMode == WorkMode.REMOTE.name }
                JobFilter.ABROAD -> allJobs.filter { it.workMode != WorkMode.REMOTE.name }
            }
        }
    }

    val previewPainter = if (LocalInspectionMode.current) {
        painterResource(R.drawable.img_jobs_header_1798187506629)
    } else null

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Editorial header banner
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(MaterialTheme.shapes.extraLarge)
            ) {
                AsyncImage(
                    model = R.drawable.img_jobs_header_1798187506629,
                    contentDescription = "TEFL global job horizon banner",
                    placeholder = previewPainter,
                    error = previewPainter,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(168.dp)
                )
                Box(
                    modifier = Modifier
                        .matchParentSize()
                        .background(
                            Brush.horizontalGradient(
                                listOf(
                                    Color(0xE01E2775),
                                    Color(0xB33B4CCA),
                                    Color(0x667C3AED)
                                )
                            )
                        )
                )
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp)
                ) {
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = Color.White.copy(alpha = 0.16f)
                    ) {
                        Text(
                            text = "${TeflLevel.fromRaw(profile.teflLevel).shortLabel} • $unseenCount New Matches",
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.White,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }
                    Spacer(Modifier.height(10.dp))
                    Text(
                        text = "Matched Jobs & MS",
                        style = MaterialTheme.typography.headlineLarge,
                        color = Color.White
                    )
                    Spacer(Modifier.height(4.dp))
                    val updatedLabel = if (lastFetchEpochMs > 0L) {
                        val fmt = SimpleDateFormat("MMM d, h:mm a", Locale.getDefault())
                        "Teaching, Call Center, HR & MS • ${fmt.format(Date(lastFetchEpochMs))}"
                    } else {
                        "English Teaching, Call Center, HR & MS • China, UAE, Korea, PK, UK"
                    }
                    Text(
                        text = updatedLabel,
                        style = MaterialTheme.typography.bodySmall,
                        color = Color.White.copy(alpha = 0.85f)
                    )
                    Spacer(Modifier.height(12.dp))
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Button(
                            onClick = onFetchNow,
                            enabled = !fetchStatus.isFetching && !fetchStatus.isReviewing,
                            shape = MaterialTheme.shapes.medium,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Color(0xFF0E9F6E),
                                contentColor = Color.White
                            ),
                            modifier = Modifier.testTag("fetch_jobs_button")
                        ) {
                            if (fetchStatus.isFetching || fetchStatus.isReviewing) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(16.dp),
                                    strokeWidth = 2.dp,
                                    color = Color.White
                                )
                                Spacer(Modifier.width(8.dp))
                                Text(if (fetchStatus.isReviewing) "Reviewing..." else "Scanning...")
                            } else {
                                Icon(Icons.Rounded.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(6.dp))
                                Text(stringResource(R.string.fetch_jobs_now))
                            }
                        }
                        Button(
                            onClick = {
                                HomeScreenShortcutHelper.pinToHomeScreen(
                                    context = context,
                                    shortcutId = "teflpath_home",
                                    label = "TEFLPath",
                                    openTab = "jobs"
                                ).onSuccess(onShowMessage)
                                    .onFailure { onShowMessage(it.localizedMessage ?: "Shortcut unavailable on this launcher.") }
                            },
                            shape = MaterialTheme.shapes.medium,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Color.White.copy(alpha = 0.22f),
                                contentColor = Color.White
                            ),
                            modifier = Modifier.testTag("jobs_add_to_home_button")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.AddToHomeScreen,
                                contentDescription = stringResource(R.string.add_to_home_screen),
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(Modifier.width(6.dp))
                            Text(
                                text = stringResource(R.string.add_to_home_short),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }
        }

        // Prominent CV Upload / Re-match bar right inside Jobs feed
        item(key = "jobs_cv_match_card") {
            CvMatchCard(
                profile = profile,
                cvState = cvUploadState,
                hasJobs = allJobs.isNotEmpty(),
                isReviewingJobs = fetchStatus.isReviewing,
                onUploadCv = onUploadCv,
                onRematchWithCv = onRematchWithCv,
                compact = true
            )
        }

        // Switcher between Live Matches and 128 Official Directory Links
        item {
            SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                SegmentedButton(
                    selected = viewModeIndex == 0,
                    onClick = { viewModeIndex = 0 },
                    shape = SegmentedButtonDefaults.itemShape(0, 2),
                    modifier = Modifier.testTag("jobs_tab_live")
                ) {
                    Text("Live Matches (${allJobs.size})", maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
                SegmentedButton(
                    selected = viewModeIndex == 1,
                    onClick = { viewModeIndex = 1 },
                    shape = SegmentedButtonDefaults.itemShape(1, 2),
                    modifier = Modifier.testTag("jobs_tab_directory")
                ) {
                    Text("${OpportunityDirectory.totalCount} Links", maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
            }
        }

        // Featured Teacher Record & Authentic TEFL/TESL Sites Hub
        item(key = "jobs_tefl_sites_hub") {
            TeflSitesSyncCard(
                userEmail = profile.email,
                connectedIds = connectedTeflSites,
                onOpenHub = { showTeflSitesSheet = true },
                onShowMessage = onShowMessage
            )
        }

        if (viewModeIndex == 1) {
            directorySectionItems(
                allLinks = allDirectoryLinks,
                filteredLinks = filteredDirectoryLinks,
                activeFilter = directoryFilter,
                query = directoryQuery,
                onFilterChange = { directoryFilter = it },
                onQueryChange = { directoryQuery = it },
                onSaveLink = onSaveDirectoryLink,
                onDraftLink = onDraftDirectoryLink,
                onShowMessage = onShowMessage
            )
        } else {
        // AI Job Manager Automation Control Card
        item {
            Surface(
                shape = MaterialTheme.shapes.large,
                color = if (profile.aiJobManagerEnabled) {
                    MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f)
                } else {
                    MaterialTheme.colorScheme.surfaceVariant
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.weight(1f)
                        ) {
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = if (profile.aiJobManagerEnabled) {
                                    MaterialTheme.colorScheme.primary
                                } else {
                                    MaterialTheme.colorScheme.outline
                                }
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.AutoAwesome,
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier
                                        .padding(8.dp)
                                        .size(20.dp)
                                )
                            }
                            Spacer(Modifier.width(12.dp))
                            Column {
                                Text(
                                    text = "AI Job Manager",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = if (profile.aiJobManagerEnabled) {
                                        "Active • $reviewedCount reviewed, $pendingReviewCount pending"
                                    } else {
                                        "Paused • Manual job review only"
                                    },
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                        Switch(
                            checked = profile.aiJobManagerEnabled,
                            onCheckedChange = onToggleAiManager,
                            modifier = Modifier.testTag("ai_job_manager_switch")
                        )
                    }

                    AnimatedVisibility(visible = profile.aiJobManagerEnabled) {
                        Column {
                            Spacer(Modifier.height(10.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = "Auto-review newly published jobs",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Switch(
                                        checked = profile.autoReviewEnabled,
                                        onCheckedChange = onToggleAutoReview,
                                        modifier = Modifier.testTag("auto_review_switch")
                                    )
                                }
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column(modifier = Modifier.weight(1f).padding(end = 8.dp)) {
                                    Text(
                                        text = "24/7 Online Auto-Search (~15 min)",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Text(
                                        text = if (online24x7FastMode) {
                                            "Active • Auto-scans & prepares drafts whenever online"
                                        } else {
                                            "Using ${profile.autoFetchHours}h background schedule"
                                        },
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                Switch(
                                    checked = online24x7FastMode,
                                    onCheckedChange = onToggleOnline24x7,
                                    modifier = Modifier.testTag("online_24x7_switch")
                                )
                            }
                            if (pendingReviewCount > 0) {
                                Spacer(Modifier.height(6.dp))
                                OutlinedButton(
                                    onClick = onReviewPending,
                                    enabled = !fetchStatus.isReviewing && !fetchStatus.isFetching,
                                    shape = MaterialTheme.shapes.medium,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("review_pending_jobs_button")
                                ) {
                                    Icon(
                                        Icons.Rounded.AutoAwesome,
                                        contentDescription = null,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(Modifier.width(6.dp))
                                    Text("Quick-Review $pendingReviewCount Unreviewed Jobs")
                                }
                            }
                        }
                    }
                }
            }
        }

        // Fetch status or error feedback
        if (fetchStatus.errorMessage != null || fetchStatus.lastMessage != null) {
            item {
                val isError = fetchStatus.errorMessage != null
                Surface(
                    shape = MaterialTheme.shapes.medium,
                    color = if (isError) MaterialTheme.colorScheme.errorContainer else MaterialTheme.colorScheme.surface,
                    tonalElevation = 1.dp,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = fetchStatus.errorMessage ?: fetchStatus.lastMessage.orEmpty(),
                        style = MaterialTheme.typography.bodySmall,
                        color = if (isError) MaterialTheme.colorScheme.onErrorContainer else MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)
                    )
                }
            }
        }

        // Notification permission prompt on Android 13+
        if (!hasNotifPermission && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            item {
                Surface(
                    shape = MaterialTheme.shapes.medium,
                    color = MaterialTheme.colorScheme.secondaryContainer,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            Icons.Rounded.NotificationsActive,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.secondary,
                            modifier = Modifier.size(22.dp)
                        )
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Get alerts for new TEFL matches",
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.onSecondaryContainer
                            )
                            Text(
                                text = "Allow notifications when high-fit jobs arrive.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSecondaryContainer.copy(alpha = 0.85f)
                            )
                        }
                        TextButton(
                            onClick = {
                                notificationLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                            },
                            modifier = Modifier.testTag("enable_notifications_button")
                        ) {
                            Text("Allow")
                        }
                    }
                }
            }
        }

        // Filter chips
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                JobFilter.entries.forEach { filter ->
                    FilterChip(
                        selected = activeFilter == filter,
                        onClick = { activeFilter = filter },
                        label = { Text(filter.label) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = MaterialTheme.colorScheme.primary,
                            selectedLabelColor = MaterialTheme.colorScheme.onPrimary
                        ),
                        modifier = Modifier.testTag("job_filter_${filter.name.lowercase()}")
                    )
                }
            }
        }

        // Feed states
        when (jobsState) {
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
                        icon = Icons.Rounded.WorkOutline,
                        title = "Couldn't load matches",
                        subtitle = jobsState.message,
                        actionLabel = "Retry Sync",
                        onAction = onFetchNow
                    )
                }
            }
            is StreamUiState.Success -> {
                if (filteredJobs.isEmpty()) {
                    item {
                        EmptyStatePanel(
                            icon = Icons.Rounded.Public,
                            title = if (allJobs.isEmpty()) "Ready to scan TEFL boards" else "No jobs match this filter",
                            subtitle = if (allJobs.isEmpty()) {
                                "Tap Fetch Matches to pull live remote & international English teaching roles scored against your ${TeflLevel.fromRaw(profile.teflLevel).shortLabel}."
                            } else {
                                "Try switching filters or fetching fresh listings."
                            },
                            actionLabel = stringResource(R.string.fetch_jobs_now),
                            onAction = onFetchNow
                        )
                    }
                } else {
                    items(filteredJobs, key = { it.id.ifBlank { it.externalKey } }) { job ->
                        JobMatchCard(
                            job = job,
                            onTap = {
                                onMarkSeen(job)
                                inspectedJob = job
                            },
                            onSave = { onSaveJob(job) },
                            onAiApply = { onAiApply(job) },
                            onOpenExternal = {
                                if (job.applyUrl.isNotBlank()) {
                                    runCatching {
                                        context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(job.applyUrl)))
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

    if (showTeflSitesSheet) {
        TeflSitesSyncSheet(
            userEmail = profile.email,
            connectedIds = connectedTeflSites,
            onToggleConnected = onToggleConnectedSite,
            onSaveSite = onSaveTeflSite,
            onDraftSite = onDraftTeflSite,
            onShowMessage = onShowMessage,
            onDismiss = { showTeflSitesSheet = false }
        )
    }

    inspectedJob?.let { job ->
        val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        ModalBottomSheet(
            onDismissRequest = { inspectedJob = null },
            sheetState = sheetState
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
                    .padding(bottom = 28.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    MatchScoreRing(score = job.matchScore.toInt(), size = 56.dp)
                    Spacer(Modifier.width(14.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(job.title, style = MaterialTheme.typography.headlineSmall)
                        Text(
                            "${job.company} • ${job.location}",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(Modifier.height(6.dp))
                        CategoryPill(category = OpportunityCategory.fromRaw(job.category))
                    }
                }
                Spacer(Modifier.height(12.dp))
                val verdict = AiVerdict.fromRaw(job.aiVerdict)
                if (job.aiReviewed && verdict != null) {
                    Surface(
                        shape = MaterialTheme.shapes.medium,
                        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.6f),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            AiVerdictBadge(verdict = verdict)
                            if (job.aiReviewSummary.isNotBlank()) {
                                Spacer(Modifier.height(6.dp))
                                Text(
                                    text = job.aiReviewSummary,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                    }
                    Spacer(Modifier.height(12.dp))
                }
                Text(
                    text = job.description.ifBlank { "No full description provided by the job board." },
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 10,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(Modifier.height(18.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedButton(
                        onClick = {
                            onSaveJob(job)
                            inspectedJob = null
                        },
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("Save Job")
                    }
                    Button(
                        onClick = {
                            onAiApply(job)
                            inspectedJob = null
                        },
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.Rounded.AutoAwesome, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("AI Apply")
                    }
                }
            }
        }
    }
}

@Composable
private fun JobMatchCard(
    job: MatchedJob,
    onTap: () -> Unit,
    onSave: () -> Unit,
    onAiApply: () -> Unit,
    onOpenExternal: () -> Unit
) {
    val verdict = AiVerdict.fromRaw(job.aiVerdict)
    Surface(
        shape = MaterialTheme.shapes.large,
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = if (!job.seen) 2.dp else 1.dp,
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onTap)
            .testTag("matched_job_card")
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.Top
            ) {
                MatchScoreRing(score = job.matchScore.toInt())
                Spacer(Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        if (!job.seen) {
                            Box(
                                modifier = Modifier
                                    .size(8.dp)
                                    .clip(RoundedCornerShape(50))
                                    .background(MaterialTheme.colorScheme.secondary)
                            )
                            Spacer(Modifier.width(6.dp))
                        }
                        Text(
                            text = job.title,
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Spacer(Modifier.height(2.dp))
                    Text(
                        text = "${job.company} • ${job.location}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(Modifier.height(4.dp))
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        CategoryPill(category = OpportunityCategory.fromRaw(job.category))
                        Text(
                            text = listOfNotNull(
                                WorkMode.fromRaw(job.workMode).label,
                                job.salaryText.takeIf { it.isNotBlank() },
                                job.source.takeIf { it.isNotBlank() }
                            ).joinToString(" • "),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.primary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
                if (job.applyUrl.isNotBlank()) {
                    IconButton(onClick = onOpenExternal) {
                        Icon(
                            imageVector = Icons.Rounded.OpenInNew,
                            contentDescription = "Open job posting",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }

            if (job.aiReviewed && verdict != null) {
                Spacer(Modifier.height(10.dp))
                Surface(
                    shape = MaterialTheme.shapes.medium,
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(10.dp)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            AiVerdictBadge(verdict = verdict)
                            if (job.aiPriorityRank > 0L) {
                                Text(
                                    text = "Priority ${job.aiPriorityRank}/100",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                        if (job.aiReviewSummary.isNotBlank()) {
                            Spacer(Modifier.height(4.dp))
                            Text(
                                text = job.aiReviewSummary,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }
            } else if (job.matchReasons.isNotEmpty()) {
                Spacer(Modifier.height(8.dp))
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    job.matchReasons.take(3).forEach { reason ->
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.6f)
                        ) {
                            Text(
                                text = reason,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onPrimaryContainer,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }
                    }
                }
            }

            Spacer(Modifier.height(12.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (job.applied) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = Color(0xFFE1F3E8),
                        modifier = Modifier.weight(1f)
                    ) {
                        Row(
                            modifier = Modifier.padding(vertical = 10.dp),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                Icons.Rounded.CheckCircle,
                                contentDescription = null,
                                tint = Color(0xFF1F633F),
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(Modifier.width(6.dp))
                            Text(
                                "Applied",
                                style = MaterialTheme.typography.labelLarge,
                                color = Color(0xFF1F633F)
                            )
                        }
                    }
                } else {
                    OutlinedButton(
                        onClick = onSave,
                        shape = MaterialTheme.shapes.medium,
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.Rounded.BookmarkBorder, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Save")
                    }
                    Button(
                        onClick = onAiApply,
                        shape = MaterialTheme.shapes.medium,
                        modifier = Modifier
                            .weight(1.25f)
                            .testTag("ai_apply_button")
                    ) {
                        Icon(Icons.Rounded.AutoAwesome, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("AI Apply")
                    }
                }
            }
        }
    }
}
