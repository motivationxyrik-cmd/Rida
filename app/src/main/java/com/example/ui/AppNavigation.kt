package com.example.ui

import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.Dashboard
import androidx.compose.material.icons.outlined.FolderShared
import androidx.compose.material.icons.outlined.Public
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Dashboard
import androidx.compose.material.icons.rounded.FolderShared
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.R
import com.example.core.OfflineExportHelper
import com.example.data.AiApplicationAssistant
import com.example.data.JobMatchScheduler
import com.example.data.LocalRepository
import com.example.data.PrefsStore
import com.example.data.UserProfile
import com.example.ui.screens.AssistantScreen
import com.example.ui.screens.DashboardScreen
import com.example.ui.screens.JobsScreen
import com.example.ui.screens.ProfileScreen
import com.example.widget.TeflPathWidgetProvider
import kotlinx.coroutines.launch

private data class NavDestination(
    val index: Int,
    val labelRes: Int,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTag: String
)

private val NavDestinations = listOf(
    NavDestination(0, R.string.nav_jobs, Icons.Rounded.Public, Icons.Outlined.Public, "nav_jobs"),
    NavDestination(1, R.string.nav_dashboard, Icons.Rounded.Dashboard, Icons.Outlined.Dashboard, "nav_dashboard"),
    NavDestination(2, R.string.nav_assistant, Icons.Rounded.AutoAwesome, Icons.Outlined.AutoAwesome, "nav_assistant"),
    NavDestination(3, R.string.nav_profile, Icons.Rounded.FolderShared, Icons.Outlined.FolderShared, "nav_profile")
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
    val assistantState by vm.assistantState.collectAsStateWithLifecycle()
    val isClearingData by vm.isClearingData.collectAsStateWithLifecycle()
    val isDownloadingOffline by vm.isDownloadingOffline.collectAsStateWithLifecycle()
    val prefs by vm.automationPrefs.collectAsStateWithLifecycle()
    val snackbarMessage by vm.snackbarMessage.collectAsStateWithLifecycle()

    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(initialTab) {
        if (initialTab in 0..3) vm.selectTab(initialTab)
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

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useRail = maxWidth >= 600.dp

        Scaffold(
            contentWindowInsets = WindowInsets.safeDrawing,
            snackbarHost = { SnackbarHost(snackbarHostState) },
            bottomBar = {
                if (!useRail) {
                    NavigationBar {
                        NavDestinations.forEach { dest ->
                            val selected = selectedTab == dest.index
                            NavigationBarItem(
                                selected = selected,
                                onClick = { vm.selectTab(dest.index) },
                                icon = { NavIcon(dest, selected, unseenCount) },
                                label = { Text(stringResource(dest.labelRes)) },
                                modifier = Modifier.testTag(dest.testTag)
                            )
                        }
                    }
                }
            }
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                if (useRail) {
                    NavigationRail {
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

                when (selectedTab) {
                    0 -> JobsScreen(
                        profile = activeProfile,
                        jobsState = jobsState,
                        fetchStatus = fetchStatus,
                        lastFetchEpochMs = prefs.lastFetchEpochMs,
                        onFetchNow = { vm.fetchJobsNow(context, notifyIfNew = true) },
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
                    1 -> DashboardScreen(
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
                    2 -> AssistantScreen(
                        profile = activeProfile,
                        matchedJobs = matchedJobsList,
                        state = assistantState,
                        onToggleAiManager = { enabled -> vm.toggleAiJobManager(context, enabled) },
                        onToggleDailyAutoPrep = { enabled -> vm.toggleDailyAutoPrep(context, enabled) },
                        onRunDailyAutoPrep = { vm.runDailyAutoPrepNow(context) },
                        onGeneratePacket = { target -> vm.generatePacketFor(target) },
                        onSavePacket = { applied -> vm.savePacketAsApplication(applied) },
                        onClearPacket = { vm.clearActivePacket() },
                        onSendChat = { msg -> vm.sendCoachMessage(msg) },
                        onGoToVault = { vm.selectTab(3) }
                    )
                    3 -> ProfileScreen(
                        profile = activeProfile,
                        certificationsState = certsState,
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

@Composable
private fun NavIcon(
    dest: NavDestination,
    selected: Boolean,
    unseenCount: Int
) {
    val iconVector = if (selected) dest.selectedIcon else dest.unselectedIcon
    if (dest.index == 0 && unseenCount > 0) {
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
