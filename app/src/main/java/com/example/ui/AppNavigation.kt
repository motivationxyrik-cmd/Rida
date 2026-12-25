package com.example.ui

import android.content.ActivityNotFoundException
import android.content.Intent
import android.net.Uri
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
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.R
import com.example.core.BundledCvSeeder
import com.example.core.authStateFlow
import com.example.core.signOut
import com.example.data.AiApplicationAssistant
import com.example.data.FirestoreRepository
import com.example.data.JobMatchScheduler
import com.example.data.PrefsStore
import com.example.data.UserProfile
import com.example.ui.screens.AssistantScreen
import com.example.ui.screens.AuthScreen
import com.example.ui.screens.DashboardScreen
import com.example.ui.screens.JobsScreen
import com.example.ui.screens.ProfileScreen
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestore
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
fun AppNavigation(
    auth: FirebaseAuth = Firebase.auth,
    initialTab: Int = 0
) {
    val context = LocalContext.current
    val prefsStore = remember(context) { PrefsStore(context.applicationContext) }
    val prefs by prefsStore.prefsFlow.collectAsStateWithLifecycle(initialValue = com.example.data.AutomationPrefs())
    val scope = rememberCoroutineScope()
    var justSignedOut by remember { mutableStateOf(false) }

    val currentUser by auth.authStateFlow().collectAsStateWithLifecycle(initialValue = auth.currentUser)
    val user = currentUser
    if (user == null) {
        AuthScreen(
            autoSignInEnabled = prefs.autoSignInEnabled && !justSignedOut,
            onAuthSuccess = {
                justSignedOut = false
                scope.launch { prefsStore.setAutoSignInEnabled(true) }
            }
        )
    } else {
        key(user.uid) {
            AuthenticatedShell(
                currentUserId = user.uid,
                displayName = user.displayName.orEmpty(),
                email = user.email.orEmpty(),
                initialTab = initialTab,
                autoSignInEnabled = prefs.autoSignInEnabled,
                onToggleAutoSignIn = { enabled ->
                    scope.launch { prefsStore.setAutoSignInEnabled(enabled) }
                },
                onUserSignedOut = {
                    justSignedOut = true
                }
            )
        }
    }
}

@Composable
private fun AuthenticatedShell(
    currentUserId: String,
    displayName: String,
    email: String,
    initialTab: Int,
    autoSignInEnabled: Boolean,
    onToggleAutoSignIn: (Boolean) -> Unit,
    onUserSignedOut: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }

    val vm: MainViewModel = viewModel(
        key = currentUserId,
        factory = viewModelFactory {
            initializer {
                val app = checkNotNull(this[APPLICATION_KEY])
                val dbId = app.getString(R.string.firestore_database_id)
                val db = FirebaseFirestore.getInstance(dbId)
                MainViewModel(
                    repository = FirestoreRepository(db),
                    prefsStore = PrefsStore(app),
                    aiAssistant = AiApplicationAssistant(),
                    currentUserId = currentUserId,
                    userDisplayName = displayName,
                    userEmail = email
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
    val isDeletingAccount by vm.isDeletingAccount.collectAsStateWithLifecycle()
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

    val activeProfile = (profileState as? StreamUiState.Success)?.data ?: UserProfile(
        userId = currentUserId,
        fullName = BundledCvSeeder.resolveDisplayName(displayName, email),
        email = email
    )

    LaunchedEffect(activeProfile.alertsEnabled, activeProfile.aiJobManagerEnabled, activeProfile.autoFetchHours) {
        JobMatchScheduler.schedulePeriodic(
            context = context.applicationContext,
            intervalHours = activeProfile.autoFetchHours,
            enabled = activeProfile.alertsEnabled || activeProfile.aiJobManagerEnabled
        )
    }

    LaunchedEffect(profileState is StreamUiState.Success, certsState is StreamUiState.Success) {
        if (profileState is StreamUiState.Success && certsState is StreamUiState.Success) {
            vm.syncBundledCvIfOwner(context)
        }
    }

    val unseenCount = ((jobsState as? StreamUiState.Success)?.data.orEmpty()).count { !it.seen }
    val matchedJobsList = (jobsState as? StreamUiState.Success)?.data.orEmpty()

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
                                icon = {
                                    NavIcon(dest, selected, unseenCount)
                                },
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
                        onShowMessage = { msg -> scope.launch { snackbarHostState.showSnackbar(msg) } }
                    )
                    1 -> DashboardScreen(
                        applicationsState = appsState,
                        isDownloadingOffline = isDownloadingOffline,
                        lastOfflineSyncEpochMs = prefs.lastOfflineSyncEpochMs,
                        offlineItemCount = prefs.offlineItemCount,
                        onDownloadOffline = { vm.downloadForOfflineUse(context) },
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
                        onGeneratePacket = { target -> vm.generatePacketFor(target) },
                        onSavePacket = { applied -> vm.savePacketAsApplication(applied) },
                        onOpenApplication = { url ->
                            val uri = Uri.parse(url)
                            if (uri.scheme !in setOf("http", "https", "mailto")) {
                                scope.launch {
                                    snackbarHostState.showSnackbar("This application link is invalid.")
                                }
                            } else {
                                try {
                                    context.startActivity(Intent(Intent.ACTION_VIEW, uri))
                                } catch (_: ActivityNotFoundException) {
                                    scope.launch {
                                        snackbarHostState.showSnackbar("No app is available to open this application link.")
                                    }
                                } catch (error: SecurityException) {
                                    scope.launch {
                                        snackbarHostState.showSnackbar(
                                            error.localizedMessage ?: "Unable to open the application link."
                                        )
                                    }
                                }
                            }
                        },
                        onClearPacket = { vm.clearActivePacket() },
                        onSendChat = { msg -> vm.sendCoachMessage(msg) },
                        onGoToVault = { vm.selectTab(3) }
                    )
                    3 -> ProfileScreen(
                        profile = activeProfile,
                        certificationsState = certsState,
                        autoSignInEnabled = autoSignInEnabled,
                        onToggleAutoSignIn = onToggleAutoSignIn,
                        onSaveProfile = { updated -> vm.saveProfile(context, updated) },
                        onUploadCv = { uri -> vm.uploadCvDocument(context, uri) },
                        onSaveCertification = { cert, uri -> vm.saveCertification(cert, context, uri) },
                        onToggleVerified = { cert -> vm.toggleCertificationVerified(cert) },
                        onDeleteCertification = { cert -> vm.deleteCertification(context, cert) },
                        onShowMessage = { msg -> scope.launch { snackbarHostState.showSnackbar(msg) } },
                        onSignOut = {
                            onUserSignedOut()
                            JobMatchScheduler.schedulePeriodic(context.applicationContext, 6L, false)
                            signOut(credentialManager, scope)
                        },
                        isDeletingAccount = isDeletingAccount,
                        onDeleteAccount = {
                            vm.deleteAccountAndData(
                                context = context,
                                onBeforeAuthDelete = onUserSignedOut,
                                onComplete = {
                                    onUserSignedOut()
                                    signOut(credentialManager, scope)
                                }
                            )
                        }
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
