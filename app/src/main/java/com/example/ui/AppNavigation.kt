package com.example.ui

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.Dashboard
import androidx.compose.material.icons.outlined.FolderShared
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Public
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Dashboard
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.FolderShared
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.R
import com.example.core.OfflineExportHelper
import com.example.data.AiApplicationAssistant
import com.example.data.ApplicationStatus
import com.example.data.JobMatchScheduler
import com.example.data.LocalRepository
import com.example.data.PrefsStore
import com.example.data.UserProfile
import com.example.ui.screens.AssistantScreen
import com.example.ui.screens.DashboardScreen
import com.example.ui.screens.DirectDashboardScreen
import com.example.ui.screens.JobsScreen
import com.example.ui.screens.ProfileScreen
import com.example.ui.theme.EmeraldAccent
import com.example.widget.TeflPathWidgetProvider
import kotlinx.coroutines.launch

private const val DIRECT_APK_RELEASE_URL = "https://github.com/motivationxyrik-cmd/Rida/releases/latest"

private data class NavDestination(
    val index: Int,
    val labelRes: Int,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTag: String
)

private val NavDestinations = listOf(
    NavDestination(0, R.string.nav_home, Icons.Rounded.Home, Icons.Outlined.Home, "nav_home"),
    NavDestination(1, R.string.nav_jobs, Icons.Rounded.Public, Icons.Outlined.Public, "nav_jobs"),
    NavDestination(2, R.string.nav_dashboard, Icons.Rounded.Dashboard, Icons.Outlined.Dashboard, "nav_dashboard"),
    NavDestination(3, R.string.nav_assistant, Icons.Rounded.AutoAwesome, Icons.Outlined.AutoAwesome, "nav_assistant"),
    NavDestination(4, R.string.nav_profile, Icons.Rounded.FolderShared, Icons.Outlined.FolderShared, "nav_profile")
)

@Composable
fun AppNavigation(initialTab: Int = 0) {
    MainAppShell(initialTab = initialTab)
}

@Composable
private fun MainAppShell(initialTab: Int) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    val vm: MainViewModel = viewModel(
        factory = viewModelFactory {
            initializer {
                val app = checkNotNull(this[APPLICATION_KEY])
                MainViewModel(
                    repository = LocalRepository(app),
                    prefsStore = PrefsStore(app),
                    aiAssistant = AiApplicationAssistant()
                )
            }
        }
    )

    val selectedTab by vm.selectedTab.collectAsStateWithLifecycle()
    val profileState by vm.profileState.collectAsStateWithLifecycle()
    val certsState by vm.certificationsState.collectAsStateWithLifecycle()
    val appsState by vm.applicationsState.collectAsStateWithLifecycle()
    val jobsState by vm.matchedJobsState.collectAsStateWithLifecycle()
    val fetchStatus by vm.fetchStatus.collectAsStateWithLifecycle()
    val cvUploadState by vm.cvUploadState.collectAsStateWithLifecycle()
    val assistantState by vm.assistantState.collectAsStateWithLifecycle()
    val isClearingData by vm.isClearingData.collectAsStateWithLifecycle()
    val isDownloadingOffline by vm.isDownloadingOffline.collectAsStateWithLifecycle()
    val prefs by vm.automationPrefs.collectAsStateWithLifecycle()
    val snackbarMessage by vm.snackbarMessage.collectAsStateWithLifecycle()

    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(initialTab) {
        if (initialTab in 0..4) vm.selectTab(initialTab)
    }

    LaunchedEffect(snackbarMessage) {
        val msg = snackbarMessage
        if (!msg.isNullOrBlank()) {
            snackbarHostState.showSnackbar(msg)
            vm.consumeSnackbar()
        }
    }

    val activeProfile = (profileState as? StreamUiState.Success)?.data ?: UserProfile()

    LaunchedEffect(
        activeProfile.alertsEnabled,
        activeProfile.aiJobManagerEnabled,
        activeProfile.autoFetchHours,
        prefs.online24x7FastMode
    ) {
        val enabled = prefs.online24x7FastMode || activeProfile.alertsEnabled || activeProfile.aiJobManagerEnabled
        JobMatchScheduler.schedulePeriodic(
            context = context.applicationContext,
            intervalHours = activeProfile.autoFetchHours,
            enabled = enabled,
            online24x7FastMode = prefs.online24x7FastMode
        )
        if (enabled && prefs.online24x7FastMode) {
            JobMatchScheduler.triggerIfStaleOnline(
                context = context.applicationContext,
                lastFetchEpochMs = prefs.lastFetchEpochMs
            )
        }
    }

    LaunchedEffect(profileState is StreamUiState.Success, certsState is StreamUiState.Success) {
        if (profileState is StreamUiState.Success && certsState is StreamUiState.Success) {
            vm.syncBundledCvIfNeeded(context)
        }
    }

    val matchedJobsList = (jobsState as? StreamUiState.Success)?.data.orEmpty()
    val unseenCount = matchedJobsList.count { !it.seen }
    val appsList = (appsState as? StreamUiState.Success)?.data.orEmpty()
    val certsList = (certsState as? StreamUiState.Success)?.data.orEmpty()

    LaunchedEffect(matchedJobsList.size, unseenCount, appsList.size, activeProfile.aiJobManagerEnabled) {
        TeflPathWidgetProvider.updateSnapshot(
            context = context.applicationContext,
            matchedCount = matchedJobsList.size,
            unseenCount = unseenCount,
            appsCount = appsList.size,
            aiManagerOn = activeProfile.aiJobManagerEnabled
        )
    }

    // Direct Dashboard shell: left NavigationRail on wide screens, top command bar on narrower screens.
    // No cramped mobile bottom navigation bar.
    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useRail = maxWidth >= 600.dp

        Scaffold(
            contentWindowInsets = WindowInsets.safeDrawing,
            snackbarHost = { SnackbarHost(snackbarHostState) }
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                if (useRail) {
                    NavigationRail(
                        containerColor = MaterialTheme.colorScheme.surface,
                        header = {
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.padding(top = 8.dp, bottom = 6.dp)
                            ) {
                                Text(
                                    text = "TP",
                                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                    color = MaterialTheme.colorScheme.onPrimary,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                                )
                            }
                        }
                    ) {
                        NavDestinations.forEach { dest ->
                            val selected = selectedTab == dest.index
                            NavigationRailItem(
                                selected = selected,
                                onClick = { vm.selectTab(dest.index) },
                                icon = { NavIcon(dest, selected, unseenCount) },
                                label = { Text(stringResource(dest.labelRes)) },
                                modifier = Modifier.testTag(dest.testTag)
                            )
                        }
                    }
                }

                Column(modifier = Modifier.weight(1f).fillMaxSize()) {
                    // Compact Command Header + Top Tabs when NavigationRail isn't shown
                    Surface(
                        color = MaterialTheme.colorScheme.surface,
                        tonalElevation = 2.dp,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.fillMaxWidth()) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Surface(
                                        shape = RoundedCornerShape(8.dp),
                                        color = MaterialTheme.colorScheme.primary
                                    ) {
                                        Text(
                                            text = "TP",
                                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                            color = MaterialTheme.colorScheme.onPrimary,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                        )
                                    }
                                    Spacer(Modifier.width(10.dp))
                                    Text(
                                        text = "TEFLPath Dashboard",
                                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                }
                                IconButton(
                                    onClick = {
                                        runCatching {
                                            context.startActivity(
                                                Intent(Intent.ACTION_VIEW, Uri.parse(DIRECT_APK_RELEASE_URL))
                                            )
                                        }.onFailure {
                                            scope.launch {
                                                snackbarHostState.showSnackbar("Open $DIRECT_APK_RELEASE_URL to download free APK.")
                                            }
                                        }
                                    },
                                    modifier = Modifier.testTag("topbar_free_apk_button")
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Download,
                                        contentDescription = "Download free APK",
                                        tint = EmeraldAccent
                                    )
                                }
                            }
                            if (!useRail) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .horizontalScroll(rememberScrollState())
                                        .padding(horizontal = 12.dp)
                                        .padding(bottom = 8.dp),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    NavDestinations.forEach { dest ->
                                        val selected = selectedTab == dest.index
                                        FilterChip(
                                            selected = selected,
                                            onClick = { vm.selectTab(dest.index) },
                                            label = { Text(stringResource(dest.labelRes)) },
                                            leadingIcon = {
                                                Icon(
                                                    imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                                    contentDescription = null,
                                                    modifier = Modifier.size(16.dp)
                                                )
                                            },
                                            colors = FilterChipDefaults.filterChipColors(
                                                selectedContainerColor = MaterialTheme.colorScheme.primary,
                                                selectedLabelColor = MaterialTheme.colorScheme.onPrimary,
                                                selectedLeadingIconColor = MaterialTheme.colorScheme.onPrimary
                                            ),
                                            modifier = Modifier.testTag(dest.testTag)
                                        )
                                    }
                                }
                            }
                        }
                    }

                    when (selectedTab) {
                        0 -> DirectDashboardScreen(
                            profile = activeProfile,
                            matchedJobs = matchedJobsList,
                            applications = appsList,
                            fetchStatus = fetchStatus,
                            cvUploadState = cvUploadState,
                            lastFetchEpochMs = prefs.lastFetchEpochMs,
                            online24x7FastMode = prefs.online24x7FastMode,
                            connectedTeflSites = prefs.connectedTeflSites,
                            onToggleOnline24x7 = { enabled -> vm.toggleOnline24x7FastMode(context, enabled) },
                            onFetchNow = { vm.fetchJobsNow(context, notifyIfNew = true) },
                            onUploadCv = { uri -> vm.uploadCvDocument(context, uri) },
                            onRematchWithCv = { vm.rematchJobsWithCv() },
                            onRunDailyAutoPrep = { vm.runDailyAutoPrepNow(context) },
                            onOpenJobsTab = { vm.selectTab(1) },
                            onOpenTrackerTab = { vm.selectTab(2) },
                            onOpenAssistantTab = { vm.selectTab(3) },
                            onAiApplyJob = { job -> vm.launchAiApplyForJob(job) },
                            onMarkApplied = { app -> vm.updateApplicationStatus(app, ApplicationStatus.APPLIED) },
                            onToggleConnectedSite = { site -> vm.toggleConnectedTeflSite(site.id, site.name) },
                            onSaveTeflSite = { site -> vm.saveTeflSiteToTracker(site) },
                            onDraftTeflSite = { site -> vm.draftForTeflSite(site) },
                            onShowMessage = { msg -> scope.launch { snackbarHostState.showSnackbar(msg) } }
                        )
                        1 -> JobsScreen(
                            profile = activeProfile,
                            jobsState = jobsState,
                            fetchStatus = fetchStatus,
                            cvUploadState = cvUploadState,
                            lastFetchEpochMs = prefs.lastFetchEpochMs,
                            onFetchNow = { vm.fetchJobsNow(context, notifyIfNew = true) },
                            onUploadCv = { uri -> vm.uploadCvDocument(context, uri) },
                            onRematchWithCv = { vm.rematchJobsWithCv() },
                            onReviewPending = { vm.reviewPendingJobsNow() },
                            onToggleAiManager = { enabled -> vm.toggleAiJobManager(context, enabled) },
                            onToggleAutoReview = { enabled -> vm.toggleAutoReview(context, enabled) },
                            onSaveJob = { job -> vm.quickSaveJob(job) },
                            onAiApply = { job -> vm.launchAiApplyForJob(job) },
                            onMarkSeen = { job -> vm.markJobSeen(job) },
                            onSaveDirectoryLink = { link -> vm.saveDirectoryLink(link) },
                            onDraftDirectoryLink = { link -> vm.launchAiApplyForDirectoryLink(link) },
                            connectedTeflSites = prefs.connectedTeflSites,
                            onToggleConnectedSite = { site -> vm.toggleConnectedTeflSite(site.id, site.name) },
                            onSaveTeflSite = { site -> vm.saveTeflSiteToTracker(site) },
                            onDraftTeflSite = { site -> vm.draftForTeflSite(site) },
                            online24x7FastMode = prefs.online24x7FastMode,
                            onToggleOnline24x7 = { enabled -> vm.toggleOnline24x7FastMode(context, enabled) },
                            onShowMessage = { msg -> scope.launch { snackbarHostState.showSnackbar(msg) } }
                        )
                        2 -> DashboardScreen(
                            applicationsState = appsState,
                            isDownloadingOffline = isDownloadingOffline,
                            lastOfflineSyncEpochMs = prefs.lastOfflineSyncEpochMs,
                            offlineItemCount = prefs.offlineItemCount,
                            onDownloadOffline = { vm.downloadForOfflineUse(context) },
                            onExportReportToUri = { uri ->
                                val report = OfflineExportHelper.buildTrackerReport(
                                    profile = activeProfile,
                                    certifications = certsList,
                                    applications = appsList,
                                    matchedJobs = matchedJobsList
                                )
                                OfflineExportHelper.writeTextToUri(context, uri, report)
                                    .onSuccess { scope.launch { snackbarHostState.showSnackbar("Report downloaded to your device.") } }
                                    .onFailure { err ->
                                        scope.launch {
                                            snackbarHostState.showSnackbar(err.localizedMessage ?: "Could not save report.")
                                        }
                                    }
                            },
                            onShowMessage = { msg -> scope.launch { snackbarHostState.showSnackbar(msg) } },
                            onUpdateStatus = { app, st -> vm.updateApplicationStatus(app, st) },
                            onUpdateDetails = { app -> vm.updateApplicationDetails(app) },
                            onAddManual = { t, s, l, m, sal, url -> vm.addManualApplication(t, s, l, m, sal, url) },
                            onDelete = { id -> vm.deleteApplication(id) }
                        )
                        3 -> AssistantScreen(
                            profile = activeProfile,
                            matchedJobs = matchedJobsList,
                            state = assistantState,
                            cvUploadState = cvUploadState,
                            isReviewingJobs = fetchStatus.isReviewing,
                            onUploadCv = { uri -> vm.uploadCvDocument(context, uri) },
                            onRematchWithCv = { vm.rematchJobsWithCv() },
                            onToggleAiManager = { enabled -> vm.toggleAiJobManager(context, enabled) },
                            onToggleDailyAutoPrep = { enabled -> vm.toggleDailyAutoPrep(context, enabled) },
                            onRunDailyAutoPrep = { vm.runDailyAutoPrepNow(context) },
                            onGeneratePacket = { target -> vm.generatePacketFor(target) },
                            onSavePacket = { applied -> vm.savePacketAsApplication(applied) },
                            onClearPacket = { vm.clearActivePacket() },
                            onSendChat = { msg -> vm.sendCoachMessage(msg) },
                            onGoToVault = { vm.selectTab(4) }
                        )
                        4 -> ProfileScreen(
                            profile = activeProfile,
                            certificationsState = certsState,
                            cvUploadState = cvUploadState,
                            onSaveProfile = { updated -> vm.saveProfile(context, updated) },
                            onUploadCv = { uri -> vm.uploadCvDocument(context, uri) },
                            onSaveCertification = { cert, uri -> vm.saveCertification(cert, context, uri) },
                            onToggleVerified = { cert -> vm.toggleCertificationVerified(cert) },
                            onDeleteCertification = { cert -> vm.deleteCertification(context, cert) },
                            onShowMessage = { msg -> scope.launch { snackbarHostState.showSnackbar(msg) } },
                            connectedTeflSites = prefs.connectedTeflSites,
                            onToggleConnectedSite = { site -> vm.toggleConnectedTeflSite(site.id, site.name) },
                            onSaveTeflSite = { site -> vm.saveTeflSiteToTracker(site) },
                            onDraftTeflSite = { site -> vm.draftForTeflSite(site) },
                            online24x7FastMode = prefs.online24x7FastMode,
                            onToggleOnline24x7 = { enabled -> vm.toggleOnline24x7FastMode(context, enabled) },
                            isClearingData = isClearingData,
                            onClearAllData = { vm.clearAllLocalData(context) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun NavIcon(
    dest: NavDestination,
    selected: Boolean,
    unseenCount: Int
) {
    val iconVector = if (selected) dest.selectedIcon else dest.unselectedIcon
    if (dest.index == 1 && unseenCount > 0) {
        BadgedBox(
            badge = {
                Badge { Text(if (unseenCount > 9) "9+" else unseenCount.toString()) }
            }
        ) {
            Icon(iconVector, contentDescription = stringResource(dest.labelRes))
        }
    } else {
        Icon(iconVector, contentDescription = stringResource(dest.labelRes))
    }
}
