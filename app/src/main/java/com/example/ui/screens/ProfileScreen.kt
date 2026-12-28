package com.example.ui.screens

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AddToHomeScreen
import androidx.compose.material.icons.rounded.AttachFile
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.FileDownload
import androidx.compose.material.icons.rounded.FileUpload
import androidx.compose.material.icons.rounded.OpenInNew
import androidx.compose.material.icons.rounded.PrivacyTip
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material.icons.rounded.Widgets
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.core.DocumentVaultHelper
import com.example.core.HomeScreenShortcutHelper
import com.example.core.OfflineExportHelper
import com.example.data.CertCategory
import com.example.data.Certification
import com.example.data.TeflLevel
import com.example.data.TeflSiteAccount
import com.example.data.UserProfile
import com.example.data.WorkMode
import com.example.ui.CvUploadState
import com.example.ui.StreamUiState
import com.example.ui.components.EmptyStatePanel
import com.example.ui.components.PrivacyInfoDialog
import com.example.ui.components.SUPPORTED_CV_MIME_TYPES
import com.example.ui.components.TeflSitesSyncCard
import com.example.ui.components.TeflSitesSyncSheet
import com.example.widget.TeflPathWidgetProvider
import kotlin.math.roundToLong

private val RegionOptions = listOf("China", "UAE", "South Korea", "Pakistan", "UK", "Remote", "East Asia", "Southeast Asia", "Europe", "Middle East", "Latin America")
private val IntervalOptions = listOf(1L, 6L, 12L, 24L)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileScreen(
    profile: UserProfile,
    certificationsState: StreamUiState<List<Certification>>,
    cvUploadState: CvUploadState = CvUploadState(),
    onSaveProfile: (UserProfile) -> Unit,
    onUploadCv: (Uri) -> Unit,
    onSaveCertification: (Certification, Uri?) -> Unit,
    onToggleVerified: (Certification) -> Unit,
    onDeleteCertification: (Certification) -> Unit,
    onShowMessage: (String) -> Unit = {},
    connectedTeflSites: Set<String> = emptySet(),
    onToggleConnectedSite: (TeflSiteAccount) -> Unit = {},
    onSaveTeflSite: (TeflSiteAccount) -> Unit = {},
    onDraftTeflSite: (TeflSiteAccount) -> Unit = {},
    online24x7FastMode: Boolean = true,
    onToggleOnline24x7: (Boolean) -> Unit = {},
    isClearingData: Boolean = false,
    onClearAllData: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var showAddCertSheet by remember { mutableStateOf(false) }
    var showPrivacyDialog by remember { mutableStateOf(false) }
    var showClearDataDialog by remember { mutableStateOf(false) }
    var showTeflSitesSheet by remember { mutableStateOf(false) }

    var fullName by remember(profile.fullName) { mutableStateOf(profile.fullName) }
    var location by remember(profile.currentLocation) { mutableStateOf(profile.currentLocation) }
    var passport by remember(profile.passportCountry) { mutableStateOf(profile.passportCountry) }
    var cvSummary by remember(profile.cvSummaryText) { mutableStateOf(profile.cvSummaryText) }
    var teflLevel by remember(profile.teflLevel) { mutableStateOf(TeflLevel.fromRaw(profile.teflLevel)) }
    var preferredMode by remember(profile.preferredMode) { mutableStateOf(WorkMode.fromRaw(profile.preferredMode)) }
    var selectedRegions by remember(profile.preferredRegions) { mutableStateOf(profile.preferredRegions.toSet()) }
    var hasDegree by remember(profile.hasDegree) { mutableStateOf(profile.hasDegree) }
    var yearsExp by remember(profile.yearsExperience) { mutableLongStateOf(profile.yearsExperience) }
    var alertsEnabled by remember(profile.alertsEnabled) { mutableStateOf(profile.alertsEnabled) }
    var aiManagerEnabled by remember(profile.aiJobManagerEnabled) { mutableStateOf(profile.aiJobManagerEnabled) }
    var autoReviewEnabled by remember(profile.autoReviewEnabled) { mutableStateOf(profile.autoReviewEnabled) }
    var dailyAutoPrep by remember(profile.dailyAutoPrepEnabled) { mutableStateOf(profile.dailyAutoPrepEnabled) }
    var fetchHours by remember(profile.autoFetchHours) { mutableLongStateOf(profile.autoFetchHours) }
    var minScore by remember(profile.minMatchScore) { mutableLongStateOf(profile.minMatchScore) }

    val cvPicker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) onUploadCv(uri)
    }

    val certs = (certificationsState as? StreamUiState.Success)?.data.orEmpty()
    val latestCvCert = remember(certs) {
        certs.firstOrNull { it.category == CertCategory.CV.name && it.localDocumentPath.isNotBlank() }
    }
    val cvDownloader = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/pdf")
    ) { destUri ->
        val path = latestCvCert?.localDocumentPath.orEmpty()
        if (destUri != null && path.isNotBlank()) {
            OfflineExportHelper.copyVaultFileToUri(context, path, destUri)
                .onSuccess { onShowMessage("CV PDF downloaded to your device.") }
                .onFailure { onShowMessage(it.localizedMessage ?: "Could not save CV PDF.") }
        }
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 36.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Account header card
        item {
            Surface(
                shape = MaterialTheme.shapes.extraLarge,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(18.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        shape = CircleShape,
                        color = Color.White.copy(alpha = 0.18f),
                        modifier = Modifier.size(52.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(
                                text = (profile.fullName.firstOrNull() ?: 'T').uppercase(),
                                style = MaterialTheme.typography.headlineMedium,
                                color = Color.White
                            )
                        }
                    }
                    Spacer(Modifier.width(14.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = profile.fullName.ifBlank { "TEFL Educator" },
                            style = MaterialTheme.typography.titleLarge,
                            color = Color.White,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "${TeflLevel.fromRaw(profile.teflLevel).label} • ${certs.size} docs • Local Vault",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color.White.copy(alpha = 0.85f)
                        )
                    }
                }
            }
        }

        // Teacher Record & TEFL/TESL Sites Hub
        item(key = "profile_tefl_sites_hub") {
            TeflSitesSyncCard(
                userEmail = profile.email,
                connectedIds = connectedTeflSites,
                onOpenHub = { showTeflSitesSheet = true },
                onShowMessage = onShowMessage
            )
        }

        // Automation & AI Job Manager controls
        item {
            Surface(
                shape = MaterialTheme.shapes.large,
                color = MaterialTheme.colorScheme.surface,
                tonalElevation = 1.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text("Automation & Alerts", style = MaterialTheme.typography.titleMedium)

                    ToggleRow(
                        title = "AI Job Manager",
                        subtitle = "Automatically review & prioritize newly published matches",
                        checked = aiManagerEnabled,
                        onCheckedChange = { aiManagerEnabled = it }
                    )
                    ToggleRow(
                        title = "Auto-Review New Posts",
                        subtitle = "Run fast AI fit checks right after each job fetch",
                        checked = autoReviewEnabled && aiManagerEnabled,
                        enabled = aiManagerEnabled,
                        onCheckedChange = { autoReviewEnabled = it }
                    )
                    ToggleRow(
                        title = "Daily Auto-Prep Assistant",
                        subtitle = "Prepare ready-to-submit drafts for top jobs & MS scholarships daily",
                        checked = dailyAutoPrep,
                        onCheckedChange = { dailyAutoPrep = it }
                    )
                    ToggleRow(
                        title = "24/7 Online Auto-Search (~15 min)",
                        subtitle = "Runs continuously in the background whenever connected to internet (OS minimum interval)",
                        checked = online24x7FastMode,
                        onCheckedChange = onToggleOnline24x7
                    )
                    ToggleRow(
                        title = "Push Match Alerts",
                        subtitle = "Notify when jobs exceed your minimum match score",
                        checked = alertsEnabled,
                        onCheckedChange = { alertsEnabled = it }
                    )

                    Text("Auto-fetch interval", style = MaterialTheme.typography.titleSmall)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        IntervalOptions.forEach { hrs ->
                            FilterChip(
                                selected = fetchHours == hrs,
                                onClick = { fetchHours = hrs },
                                label = { Text("${hrs}h") }
                            )
                        }
                    }

                    Text(
                        "Minimum alert match score: ${minScore}%",
                        style = MaterialTheme.typography.titleSmall
                    )
                    Slider(
                        value = minScore.toFloat(),
                        onValueChange = { minScore = it.roundToLong() },
                        valueRange = 35f..90f
                    )
                }
            }
        }

        // CV Upload & Summary for AI assistant
        item {
            Surface(
                shape = MaterialTheme.shapes.large,
                color = MaterialTheme.colorScheme.surface,
                tonalElevation = 1.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("CV / Resume for Gemini Matching", style = MaterialTheme.typography.titleMedium)
                            Text(
                                text = when {
                                    cvUploadState.isAnalyzing -> cvUploadState.statusMessage ?: "Analyzing with Gemini..."
                                    profile.cvFileName.isNotBlank() -> profile.cvFileName
                                    else -> "Upload PDF, JPG/PNG, or TXT CV"
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        OutlinedButton(
                            onClick = { cvPicker.launch(SUPPORTED_CV_MIME_TYPES) },
                            enabled = !cvUploadState.isAnalyzing,
                            modifier = Modifier.testTag("upload_cv_button")
                        ) {
                            if (cvUploadState.isAnalyzing) {
                                CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp)
                            } else {
                                Icon(Icons.Rounded.FileUpload, contentDescription = null, modifier = Modifier.size(16.dp))
                            }
                            Spacer(Modifier.width(6.dp))
                            Text(if (cvUploadState.isAnalyzing) "Analyzing" else stringResource(R.string.upload_cv))
                        }
                    }
                    if (cvUploadState.errorMessage != null) {
                        Surface(
                            shape = MaterialTheme.shapes.small,
                            color = MaterialTheme.colorScheme.errorContainer,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = cvUploadState.errorMessage,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onErrorContainer,
                                modifier = Modifier.padding(10.dp)
                            )
                        }
                    } else if (!cvUploadState.isAnalyzing && cvUploadState.statusMessage != null) {
                        Surface(
                            shape = MaterialTheme.shapes.small,
                            color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = cvUploadState.statusMessage,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onPrimaryContainer,
                                modifier = Modifier.padding(10.dp)
                            )
                        }
                    }
                    if (latestCvCert != null) {
                        Surface(
                            shape = MaterialTheme.shapes.medium,
                            color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.7f),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Description,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.secondary,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(Modifier.width(8.dp))
                                    Column {
                                        Text(
                                            text = latestCvCert.documentFileName.ifBlank { profile.cvFileName },
                                            style = MaterialTheme.typography.titleSmall,
                                            color = MaterialTheme.colorScheme.onSecondaryContainer,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(
                                            text = "Attached • ${DocumentVaultHelper.formatSize(latestCvCert.documentSizeBytes)}",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSecondaryContainer.copy(alpha = 0.8f)
                                        )
                                    }
                                }
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    IconButton(
                                        onClick = {
                                            val fileName = latestCvCert.documentFileName.ifBlank { "CV_Rida_Qureshi.pdf" }
                                            cvDownloader.launch(fileName)
                                        },
                                        modifier = Modifier.testTag("download_cv_button")
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.FileDownload,
                                            contentDescription = "Download CV PDF",
                                            tint = MaterialTheme.colorScheme.secondary
                                        )
                                    }
                                    TextButton(
                                        onClick = {
                                            DocumentVaultHelper.openVaultDocument(
                                                context = context,
                                                localPath = latestCvCert.localDocumentPath,
                                                mimeType = latestCvCert.documentMimeType.ifBlank { "application/pdf" }
                                            ).onFailure { err ->
                                                onShowMessage(err.localizedMessage ?: "No PDF viewer available.")
                                            }
                                        },
                                        modifier = Modifier.testTag("view_cv_button")
                                    ) {
                                        Icon(Icons.Rounded.OpenInNew, contentDescription = null, modifier = Modifier.size(16.dp))
                                        Spacer(Modifier.width(4.dp))
                                        Text("Open")
                                    }
                                }
                            }
                        }
                    }
                    OutlinedTextField(
                        value = cvSummary,
                        onValueChange = { cvSummary = it },
                        label = { Text("CV highlights used for AI cover letters & reviews") },
                        placeholder = { Text("e.g., BA English, 168h Level 5 TEFL, 2 yrs teaching teens online...") },
                        minLines = 3,
                        maxLines = 7,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }

        // Educator profile & TEFL credentials preferences
        item {
            Surface(
                shape = MaterialTheme.shapes.large,
                color = MaterialTheme.colorScheme.surface,
                tonalElevation = 1.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text("TEFL Profile & Preferences", style = MaterialTheme.typography.titleMedium)
                    OutlinedTextField(
                        value = fullName,
                        onValueChange = { fullName = it },
                        label = { Text("Full Name") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        OutlinedTextField(
                            value = location,
                            onValueChange = { location = it },
                            label = { Text("Current Location") },
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = passport,
                            onValueChange = { passport = it },
                            label = { Text("Passport") },
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                    }

                    Text("Highest TEFL Certification", style = MaterialTheme.typography.titleSmall)
                    Row(
                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        TeflLevel.entries.forEach { lvl ->
                            FilterChip(
                                selected = teflLevel == lvl,
                                onClick = { teflLevel = lvl },
                                label = { Text(lvl.shortLabel) }
                            )
                        }
                    }

                    Text("Work Mode Preference", style = MaterialTheme.typography.titleSmall)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        WorkMode.entries.forEach { mode ->
                            FilterChip(
                                selected = preferredMode == mode,
                                onClick = { preferredMode = mode },
                                label = { Text(mode.label) }
                            )
                        }
                    }

                    Text("Preferred Regions", style = MaterialTheme.typography.titleSmall)
                    Row(
                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        RegionOptions.forEach { region ->
                            val selected = region in selectedRegions
                            FilterChip(
                                selected = selected,
                                onClick = {
                                    selectedRegions = if (selected) selectedRegions - region else selectedRegions + region
                                },
                                label = { Text(region) }
                            )
                        }
                    }

                    ToggleRow(
                        title = "Bachelor's Degree or Higher",
                        subtitle = "Boosts match score for visa-sponsored school roles",
                        checked = hasDegree,
                        onCheckedChange = { hasDegree = it }
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Years Teaching Experience", style = MaterialTheme.typography.titleSmall)
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            IconButton(onClick = { yearsExp = (yearsExp - 1L).coerceAtLeast(0L) }) {
                                Icon(Icons.Rounded.Remove, contentDescription = "Decrease years")
                            }
                            Text(
                                text = "$yearsExp yrs",
                                style = MaterialTheme.typography.titleSmall,
                                modifier = Modifier.padding(horizontal = 6.dp)
                            )
                            IconButton(onClick = { yearsExp = (yearsExp + 1L).coerceAtMost(60L) }) {
                                Icon(Icons.Rounded.Add, contentDescription = "Increase years")
                            }
                        }
                    }

                    Button(
                        onClick = {
                            onSaveProfile(
                                profile.copy(
                                    fullName = fullName.trim().ifBlank { "TEFL Educator" },
                                    currentLocation = location.trim(),
                                    passportCountry = passport.trim(),
                                    cvSummaryText = cvSummary.trim(),
                                    teflLevel = teflLevel.name,
                                    preferredMode = preferredMode.name,
                                    preferredRegions = selectedRegions.toList().ifEmpty { listOf("Remote") },
                                    hasDegree = hasDegree,
                                    yearsExperience = yearsExp,
                                    alertsEnabled = alertsEnabled,
                                    aiJobManagerEnabled = aiManagerEnabled,
                                    autoReviewEnabled = autoReviewEnabled,
                                    dailyAutoPrepEnabled = dailyAutoPrep,
                                    autoFetchHours = fetchHours,
                                    minMatchScore = minScore
                                )
                            )
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("save_profile_button")
                    ) {
                        Text("Save Profile & Automation")
                    }
                }
            }
        }

        // Add to Home Screen & Quick Shortcuts
        item {
            Surface(
                shape = MaterialTheme.shapes.large,
                color = MaterialTheme.colorScheme.surface,
                tonalElevation = 1.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = MaterialTheme.colorScheme.secondaryContainer
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.AddToHomeScreen,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.secondary,
                                modifier = Modifier
                                    .padding(8.dp)
                                    .size(20.dp)
                            )
                        }
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Home Screen Shortcut", style = MaterialTheme.typography.titleMedium)
                            Text(
                                text = "Pin TEFLPath directly to your home screen for one-tap access.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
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
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("add_to_home_screen_button")
                    ) {
                        Icon(Icons.Rounded.AddToHomeScreen, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text("Add App to Home Screen")
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedButton(
                            onClick = {
                                HomeScreenShortcutHelper.pinToHomeScreen(
                                    context = context,
                                    shortcutId = "teflpath_jobs",
                                    label = "TEFL Jobs",
                                    openTab = "jobs"
                                ).onSuccess(onShowMessage)
                                    .onFailure { onShowMessage(it.localizedMessage ?: "Shortcut unavailable.") }
                            },
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("Jobs Shortcut")
                        }
                        OutlinedButton(
                            onClick = {
                                HomeScreenShortcutHelper.pinToHomeScreen(
                                    context = context,
                                    shortcutId = "teflpath_ai",
                                    label = "AI Manager",
                                    openTab = "assistant"
                                ).onSuccess(onShowMessage)
                                    .onFailure { onShowMessage(it.localizedMessage ?: "Shortcut unavailable.") }
                            },
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("AI Shortcut")
                        }
                    }

                    OutlinedButton(
                        onClick = {
                            TeflPathWidgetProvider.requestPinWidget(context)
                                .onSuccess(onShowMessage)
                                .onFailure { onShowMessage(it.localizedMessage ?: "Add widget via Home Screen → Widgets → TEFLPath.") }
                        },
                        shape = MaterialTheme.shapes.medium,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("profile_pin_widget_button")
                    ) {
                        Icon(Icons.Rounded.Widgets, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text("Pin Live Home Screen Widget")
                    }

                    OutlinedButton(
                        onClick = {
                            runCatching {
                                context.startActivity(
                                    android.content.Intent(
                                        android.content.Intent.ACTION_VIEW,
                                        Uri.parse("https://github.com/motivationxyrik-cmd/Rida/releases/latest")
                                    )
                                )
                            }.onFailure {
                                onShowMessage("Open github.com/motivationxyrik-cmd/Rida/releases/latest to download the APK.")
                            }
                        },
                        shape = MaterialTheme.shapes.medium,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("profile_download_apk_button")
                    ) {
                        Icon(Icons.Rounded.FileDownload, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text(stringResource(R.string.download_app_apk))
                    }
                }
            }
        }

        // Certification & Document Vault Header
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text("Certifications & Vault", style = MaterialTheme.typography.headlineSmall)
                    Text(
                        "Certificates, degrees, background checks & passport docs",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Button(
                    onClick = { showAddCertSheet = true },
                    shape = MaterialTheme.shapes.medium,
                    modifier = Modifier.testTag("add_certificate_button")
                ) {
                    Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Upload")
                }
            }
        }

        if (certs.isEmpty()) {
            item {
                EmptyStatePanel(
                    icon = Icons.Rounded.School,
                    title = "Your credential vault is empty",
                    subtitle = "Upload your TEFL certificate, university degree, or passport scan to keep applications fast and organized.",
                    actionLabel = stringResource(R.string.upload_document),
                    onAction = { showAddCertSheet = true }
                )
            }
        } else {
            items(certs, key = { it.id }) { cert ->
                CertificationCard(
                    cert = cert,
                    onToggleVerified = { onToggleVerified(cert) },
                    onDelete = { onDeleteCertification(cert) }
                )
            }
        }

        // Privacy, Free App Info & Local Data Reset (Play policy compliance)
        item {
            Surface(
                shape = MaterialTheme.shapes.large,
                color = MaterialTheme.colorScheme.surface,
                tonalElevation = 1.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text("Privacy & Local Data", style = MaterialTheme.typography.titleMedium)
                    Text(
                        text = "TEFLPath is 100% free, ad-free, and requires no sign-in. All data stays on your device.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    OutlinedButton(
                        onClick = { showPrivacyDialog = true },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("privacy_info_button")
                    ) {
                        Icon(Icons.Rounded.PrivacyTip, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text(stringResource(R.string.privacy_dialog_title))
                    }
                    OutlinedButton(
                        onClick = { showClearDataDialog = true },
                        enabled = !isClearingData,
                        colors = ButtonDefaults.outlinedButtonColors(
                            contentColor = MaterialTheme.colorScheme.error
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("clear_data_button")
                    ) {
                        if (isClearingData) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(16.dp),
                                strokeWidth = 2.dp,
                                color = MaterialTheme.colorScheme.error
                            )
                            Spacer(Modifier.width(8.dp))
                            Text("Clearing data...")
                        } else {
                            Icon(Icons.Rounded.DeleteOutline, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(8.dp))
                            Text(stringResource(R.string.clear_data_label))
                        }
                    }
                }
            }
        }
    }

    if (showAddCertSheet) {
        AddCertificationSheet(
            onDismiss = { showAddCertSheet = false },
            onSave = { cert, uri ->
                onSaveCertification(cert, uri)
                showAddCertSheet = false
            }
        )
    }

    if (showPrivacyDialog) {
        PrivacyInfoDialog(onDismiss = { showPrivacyDialog = false })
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

    if (showClearDataDialog) {
        AlertDialog(
            onDismissRequest = { showClearDataDialog = false },
            title = { Text(stringResource(R.string.clear_data_confirm_title)) },
            text = { Text(stringResource(R.string.clear_data_confirm_body)) },
            confirmButton = {
                TextButton(
                    onClick = {
                        showClearDataDialog = false
                        onClearAllData()
                    },
                    modifier = Modifier.testTag("confirm_clear_data_button")
                ) {
                    Text(
                        text = stringResource(R.string.clear_data_confirm_button),
                        color = MaterialTheme.colorScheme.error
                    )
                }
            },
            dismissButton = {
                TextButton(onClick = { showClearDataDialog = false }) {
                    Text(stringResource(R.string.cancel))
                }
            }
        )
    }
}

@Composable
private fun ToggleRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    enabled: Boolean = true,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                color = if (enabled) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Switch(checked = checked, onCheckedChange = onCheckedChange, enabled = enabled)
    }
}

@Composable
private fun CertificationCard(
    cert: Certification,
    onToggleVerified: () -> Unit,
    onDelete: () -> Unit
) {
    Surface(
        shape = MaterialTheme.shapes.large,
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 1.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = MaterialTheme.colorScheme.primaryContainer
            ) {
                Icon(
                    imageVector = if (cert.category == CertCategory.CV.name) Icons.Rounded.Description else Icons.Rounded.School,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier
                        .padding(10.dp)
                        .size(22.dp)
                )
            }
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(cert.title, style = MaterialTheme.typography.titleSmall)
                Text(
                    text = listOfNotNull(
                        CertCategory.fromRaw(cert.category).label,
                        cert.issuer.takeIf { it.isNotBlank() },
                        cert.hoursCompleted.takeIf { it > 0L }?.let { "${it}h" }
                    ).joinToString(" • "),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                if (cert.documentFileName.isNotBlank()) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(top = 4.dp)
                    ) {
                        Icon(
                            Icons.Rounded.AttachFile,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.secondary,
                            modifier = Modifier.size(13.dp)
                        )
                        Spacer(Modifier.width(4.dp))
                        Text(
                            text = "${cert.documentFileName} (${DocumentVaultHelper.formatSize(cert.documentSizeBytes)})",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.secondary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
            IconButton(onClick = onToggleVerified) {
                Icon(
                    imageVector = if (cert.verified) Icons.Rounded.Verified else Icons.Rounded.CheckCircle,
                    contentDescription = if (cert.verified) "Verified certificate" else "Mark verified",
                    tint = if (cert.verified) Color(0xFF1F633F) else MaterialTheme.colorScheme.outline
                )
            }
            IconButton(onClick = onDelete) {
                Icon(
                    Icons.Rounded.DeleteOutline,
                    contentDescription = "Delete document",
                    tint = MaterialTheme.colorScheme.error
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AddCertificationSheet(
    onDismiss: () -> Unit,
    onSave: (Certification, Uri?) -> Unit
) {
    var title by remember { mutableStateOf("") }
    var issuer by remember { mutableStateOf("") }
    var category by remember { mutableStateOf(CertCategory.TEFL) }
    var credentialId by remember { mutableStateOf("") }
    var hoursText by remember { mutableStateOf("120") }
    var issueDate by remember { mutableStateOf("") }
    var notes by remember { mutableStateOf("") }
    var attachedUri by remember { mutableStateOf<Uri?>(null) }

    val docLauncher = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) attachedUri = uri
    }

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
            Text("Upload Certificate or Document", style = MaterialTheme.typography.headlineSmall)

            OutlinedButton(
                onClick = {
                    docLauncher.launch(
                        arrayOf(
                            "application/pdf",
                            "image/*",
                            "text/plain",
                            "application/msword",
                            "application/vnd.openxmlformats-officedocument.wordprocessingml.document"
                        )
                    )
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(Icons.Rounded.FileUpload, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(8.dp))
                Text(if (attachedUri != null) "Document selected (tap to change)" else "Attach PDF, Image, or DOCX")
            }

            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                CertCategory.entries.forEach { cat ->
                    FilterChip(
                        selected = category == cat,
                        onClick = { category = cat },
                        label = { Text(cat.label) }
                    )
                }
            }

            OutlinedTextField(
                value = title,
                onValueChange = { title = it },
                label = { Text("Certificate / Document Title *") },
                placeholder = { Text("e.g., Level 5 TEFL Diploma") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = issuer,
                onValueChange = { issuer = it },
                label = { Text("Issuer / University") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = hoursText,
                    onValueChange = { hoursText = it.filter { ch -> ch.isDigit() } },
                    label = { Text("Hours") },
                    singleLine = true,
                    modifier = Modifier.weight(0.7f)
                )
                OutlinedTextField(
                    value = issueDate,
                    onValueChange = { issueDate = it },
                    label = { Text("Issue Date (YYYY-MM)") },
                    singleLine = true,
                    modifier = Modifier.weight(1.3f)
                )
            }
            OutlinedTextField(
                value = credentialId,
                onValueChange = { credentialId = it },
                label = { Text("Credential / License ID (optional)") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = notes,
                onValueChange = { notes = it },
                label = { Text("Notes (optional)") },
                maxLines = 3,
                modifier = Modifier.fillMaxWidth()
            )

            Button(
                onClick = {
                    val cert = Certification(
                        title = title.trim(),
                        issuer = issuer.trim(),
                        category = category.name,
                        credentialId = credentialId.trim(),
                        hoursCompleted = hoursText.toLongOrNull()?.coerceIn(0L, 5000L) ?: 0L,
                        issueDate = issueDate.trim(),
                        notes = notes.trim(),
                        verified = attachedUri != null
                    )
                    onSave(cert, attachedUri)
                },
                enabled = title.isNotBlank(),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("save_certificate_button")
            ) {
                Text("Save to Vault")
            }
        }
    }
}
