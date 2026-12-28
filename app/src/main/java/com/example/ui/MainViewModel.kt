package com.example.ui

import android.content.Context
import android.net.Uri
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.core.BundledCvSeeder
import com.example.core.DocumentVaultHelper
import com.example.core.JobNotificationHelper
import com.example.data.AiApplicationAssistant
import com.example.data.AiApplicationPacket
import com.example.data.ApplicationStatus
import com.example.data.AutomationPrefs
import com.example.data.CertCategory
import com.example.data.Certification
import com.example.data.ChatMessage
import com.example.data.DirectoryLink
import com.example.data.JobApplication
import com.example.data.JobFeedService
import com.example.data.JobMatchScheduler
import com.example.data.LocalRepository
import com.example.data.MatchedJob
import com.example.data.OpportunityCategory
import com.example.data.OpportunityDirectory
import com.example.data.PrefsStore
import com.example.data.TeflLevel
import com.example.data.UserProfile
import com.example.data.WorkMode
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.UUID

sealed interface StreamUiState<out T> {
    data object Loading : StreamUiState<Nothing>
    data class Success<T>(val data: T) : StreamUiState<T>
    data class Error(val message: String) : StreamUiState<Nothing>
}

data class PacketTarget(
    val externalJobKey: String = "",
    val matchedJobId: String = "",
    val jobTitle: String,
    val schoolName: String,
    val location: String,
    val workMode: WorkMode,
    val salaryText: String = "",
    val applyUrl: String = "",
    val source: String = "Manual",
    val requiredCert: String = "TEFL 120h",
    val matchScore: Int = 75,
    val description: String = "",
    val category: OpportunityCategory = OpportunityCategory.TEACHING
)

data class AssistantUiState(
    val isGeneratingPacket: Boolean = false,
    val activeTarget: PacketTarget? = null,
    val activePacket: AiApplicationPacket? = null,
    val packetError: String? = null,
    val isStreamingChat: Boolean = false,
    val chatError: String? = null,
    val chatMessages: List<ChatMessage> = emptyList()
)

data class FetchStatusState(
    val isFetching: Boolean = false,
    val isReviewing: Boolean = false,
    val lastMessage: String? = null,
    val errorMessage: String? = null
)

data class CvUploadState(
    val isAnalyzing: Boolean = false,
    val headline: String = "",
    val extractedSkills: List<String> = emptyList(),
    val searchKeywords: List<String> = emptyList(),
    val statusMessage: String? = null,
    val errorMessage: String? = null
)

class MainViewModel(
    private val repository: LocalRepository,
    private val prefsStore: PrefsStore,
    private val aiAssistant: AiApplicationAssistant
) : ViewModel() {

    private companion object {
        const val TAG = "MainVM"
        const val STOP_TIMEOUT_MS = 5000L
    }

    private val _selectedTab = MutableStateFlow(0)
    val selectedTab: StateFlow<Int> = _selectedTab.asStateFlow()

    private val _snackbarMessage = MutableStateFlow<String?>(null)
    val snackbarMessage: StateFlow<String?> = _snackbarMessage.asStateFlow()

    private val _fetchStatus = MutableStateFlow(FetchStatusState())
    val fetchStatus: StateFlow<FetchStatusState> = _fetchStatus.asStateFlow()

    private val _cvUploadState = MutableStateFlow(CvUploadState())
    val cvUploadState: StateFlow<CvUploadState> = _cvUploadState.asStateFlow()

    private val _assistantState = MutableStateFlow(AssistantUiState())
    val assistantState: StateFlow<AssistantUiState> = _assistantState.asStateFlow()

    private val _isClearingData = MutableStateFlow(false)
    val isClearingData: StateFlow<Boolean> = _isClearingData.asStateFlow()

    private val _isDownloadingOffline = MutableStateFlow(false)
    val isDownloadingOffline: StateFlow<Boolean> = _isDownloadingOffline.asStateFlow()

    private var bundledCvSyncAttempted = false

    init {
        viewModelScope.launch {
            repository.pruneNonEnglishJobs { JobFeedService.isEnglishBasedJob(it.title, it.description) }
        }
    }

    val automationPrefs: StateFlow<AutomationPrefs> = prefsStore.prefsFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), AutomationPrefs())

    val profileState: StateFlow<StreamUiState<UserProfile>> = repository.observeProfile()
        .map<UserProfile?, StreamUiState<UserProfile>> { fetched ->
            val resolved = fetched ?: UserProfile()
            if (fetched == null) {
                viewModelScope.launch {
                    repository.upsertProfile(resolved)
                }
            } else {
                viewModelScope.launch { prefsStore.syncFromProfile(resolved) }
            }
            StreamUiState.Success(resolved)
        }
        .catch { error ->
            if (error is CancellationException) throw error
            Log.w(TAG, "Profile stream error", error)
            emit(StreamUiState.Error(error.message ?: "Failed to load profile"))
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), StreamUiState.Loading)

    val certificationsState: StateFlow<StreamUiState<List<Certification>>> =
        repository.observeCertifications()
            .map<List<Certification>, StreamUiState<List<Certification>>> { StreamUiState.Success(it) }
            .catch { error ->
                if (error is CancellationException) throw error
                Log.w(TAG, "Cert stream error", error)
                emit(StreamUiState.Error(error.message ?: "Failed to load certifications"))
            }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), StreamUiState.Loading)

    val applicationsState: StateFlow<StreamUiState<List<JobApplication>>> =
        repository.observeApplications()
            .map<List<JobApplication>, StreamUiState<List<JobApplication>>> { StreamUiState.Success(it) }
            .catch { error ->
                if (error is CancellationException) throw error
                Log.w(TAG, "Applications stream error", error)
                emit(StreamUiState.Error(error.message ?: "Failed to load applications"))
            }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), StreamUiState.Loading)

    val matchedJobsState: StateFlow<StreamUiState<List<MatchedJob>>> =
        repository.observeMatchedJobs()
            .map<List<MatchedJob>, StreamUiState<List<MatchedJob>>> { StreamUiState.Success(it) }
            .catch { error ->
                if (error is CancellationException) throw error
                Log.w(TAG, "Matched jobs stream error", error)
                emit(StreamUiState.Error(error.message ?: "Failed to load matched jobs"))
            }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), StreamUiState.Loading)

    private fun currentProfile(): UserProfile =
        (profileState.value as? StreamUiState.Success)?.data ?: UserProfile()

    private fun currentCerts(): List<Certification> =
        (certificationsState.value as? StreamUiState.Success)?.data.orEmpty()

    private fun currentJobs(): List<MatchedJob> =
        (matchedJobsState.value as? StreamUiState.Success)?.data.orEmpty()

    fun selectTab(index: Int) {
        _selectedTab.value = index.coerceIn(0, 4)
    }

    fun consumeSnackbar() {
        _snackbarMessage.value = null
    }

    private fun toast(msg: String) {
        _snackbarMessage.value = msg
    }

    // --- JOB FETCHING & AUTOMATED AI REVIEW ---
    fun fetchJobsNow(context: Context, notifyIfNew: Boolean = true) {
        if (_fetchStatus.value.isFetching) return
        viewModelScope.launch {
            val profile = currentProfile()
            val certs = currentCerts()
            _fetchStatus.value = FetchStatusState(isFetching = true, lastMessage = "Scanning English teaching boards...")

            repository.pruneNonEnglishJobs { JobFeedService.isEnglishBasedJob(it.title, it.description) }

            val fetchResult = JobFeedService.fetchMatchedJobs(
                profile = profile,
                certifications = certs,
                extraKeywords = _cvUploadState.value.searchKeywords
            )
            if (fetchResult.sourcesSucceeded == 0) {
                _fetchStatus.value = FetchStatusState(
                    isFetching = false,
                    errorMessage = fetchResult.errorSummary ?: "Unable to reach job boards right now."
                )
                return@launch
            }

            val newlyAdded = repository.upsertFetchedJobs(fetchResult.jobs)
                .getOrElse { err ->
                    _fetchStatus.value = FetchStatusState(
                        isFetching = false,
                        errorMessage = err.localizedMessage ?: "Failed to save matches."
                    )
                    return@launch
                }

            var reviewedCount = 0
            var topVerdict: String? = null
            val reviewCandidates = newlyAdded.ifEmpty {
                currentJobs().filter { !it.aiReviewed }.take(6)
            }

            if (profile.aiJobManagerEnabled && profile.autoReviewEnabled && reviewCandidates.isNotEmpty()) {
                _fetchStatus.value = FetchStatusState(
                    isFetching = false,
                    isReviewing = true,
                    lastMessage = "Reviewing ${reviewCandidates.size} new opportunities..."
                )
                aiAssistant.quickReviewNewJobs(profile, certs, reviewCandidates)
                    .onSuccess { reviews ->
                        reviewedCount = reviews.size
                        repository.applyAiReviews(reviews)
                        topVerdict = reviews.maxByOrNull { it.priorityRank }?.verdict?.label
                    }
                    .onFailure { err ->
                        Log.w(TAG, "Auto-review failed: ${err.message}")
                        _fetchStatus.value = FetchStatusState(
                            errorMessage = "Matches updated, but review failed: ${err.localizedMessage ?: "error"}"
                        )
                        prefsStore.recordFetch(System.currentTimeMillis(), 0)
                        return@launch
                    }
            }

            prefsStore.recordFetch(System.currentTimeMillis(), reviewedCount)

            val qualifyingNew = newlyAdded.filter { it.matchScore >= profile.minMatchScore }
            if (notifyIfNew && profile.alertsEnabled && qualifyingNew.isNotEmpty()) {
                val top = qualifyingNew.maxByOrNull { it.matchScore }!!
                JobNotificationHelper.sendNewMatchNotification(
                    context = context.applicationContext,
                    newMatchCount = qualifyingNew.size,
                    topJobTitle = top.title,
                    topCompany = top.company,
                    matchScore = top.matchScore.toInt(),
                    aiVerdictLabel = topVerdict
                )
            }

            val summary = buildString {
                append("${fetchResult.jobs.size} matched")
                if (newlyAdded.isNotEmpty()) append(" • ${newlyAdded.size} new")
                if (reviewedCount > 0) append(" • $reviewedCount AI-reviewed")
                if (!profile.aiJobManagerEnabled) append(" • AI Manager paused")
            }
            _fetchStatus.value = FetchStatusState(lastMessage = summary)
            toast(summary)
        }
    }

    fun reviewPendingJobsNow() {
        val profile = currentProfile()
        if (!profile.aiJobManagerEnabled) {
            toast("Turn on AI Job Manager to run automated reviews.")
            return
        }
        val pending = currentJobs().filter { !it.aiReviewed }.take(10)
        if (pending.isEmpty()) {
            toast("All current job matches are already AI-reviewed.")
            return
        }
        viewModelScope.launch {
            _fetchStatus.value = FetchStatusState(
                isReviewing = true,
                lastMessage = "AI Manager reviewing ${pending.size} jobs..."
            )
            aiAssistant.quickReviewNewJobs(profile, currentCerts(), pending)
                .onSuccess { reviews ->
                    repository.applyAiReviews(reviews)
                    prefsStore.recordFetch(System.currentTimeMillis(), reviews.size)
                    val msg = "Reviewed ${reviews.size} job opportunities with Gemini."
                    _fetchStatus.value = FetchStatusState(lastMessage = msg)
                    toast(msg)
                }
                .onFailure { err ->
                    _fetchStatus.value = FetchStatusState(
                        errorMessage = err.localizedMessage ?: "AI job review failed."
                    )
                }
        }
    }

    fun rematchJobsWithCv() {
        val jobs = currentJobs()
        if (jobs.isEmpty()) {
            toast("Fetch live jobs first, then run CV matching.")
            return
        }
        viewModelScope.launch {
            val profile = currentProfile()
            val certs = currentCerts()
            val targetBatch = jobs.sortedByDescending { it.matchScore }.take(12)
            _fetchStatus.value = FetchStatusState(
                isReviewing = true,
                lastMessage = "Scoring ${targetBatch.size} jobs against your CV with Gemini..."
            )
            aiAssistant.quickReviewNewJobs(profile, certs, targetBatch)
                .onSuccess { reviews ->
                    repository.applyAiReviews(reviews)
                    prefsStore.recordFetch(System.currentTimeMillis(), reviews.size)
                    val msg = "CV match updated for ${reviews.size} roles."
                    _fetchStatus.value = FetchStatusState(lastMessage = msg)
                    toast(msg)
                }
                .onFailure { err ->
                    _fetchStatus.value = FetchStatusState(
                        errorMessage = err.localizedMessage ?: "Could not re-score jobs with Gemini."
                    )
                }
        }
    }

    // --- PROFILE & AUTOMATION CONTROLS ---
    fun toggleAiJobManager(context: Context, enabled: Boolean) {
        val updated = currentProfile().copy(
            aiJobManagerEnabled = enabled,
            autoReviewEnabled = if (enabled) true else currentProfile().autoReviewEnabled
        )
        saveProfile(context, updated, if (enabled) "AI Job Manager turned ON" else "AI Job Manager paused")
    }

    fun toggleAutoReview(context: Context, enabled: Boolean) {
        val updated = currentProfile().copy(autoReviewEnabled = enabled)
        saveProfile(context, updated, if (enabled) "Auto-review enabled for new jobs" else "Auto-review paused")
    }

    fun toggleDailyAutoPrep(context: Context, enabled: Boolean) {
        val updated = currentProfile().copy(dailyAutoPrepEnabled = enabled)
        saveProfile(
            context,
            updated,
            if (enabled) "Daily Auto-Prep Assistant turned ON" else "Daily Auto-Prep Assistant paused"
        )
    }

    fun toggleOnline24x7FastMode(context: Context, enabled: Boolean) {
        val profile = currentProfile()
        viewModelScope.launch {
            prefsStore.setOnline24x7FastMode(enabled)
            JobMatchScheduler.schedulePeriodic(
                context = context.applicationContext,
                intervalHours = profile.autoFetchHours,
                enabled = enabled || profile.alertsEnabled || profile.aiJobManagerEnabled,
                online24x7FastMode = enabled
            )
            if (enabled) {
                JobMatchScheduler.triggerIfStaleOnline(context.applicationContext, 0L, minAgeMs = 0L)
            }
            toast(
                if (enabled) "24/7 online auto-search ON (checks every ~15 min when connected)"
                else "Switched to scheduled interval (${profile.autoFetchHours}h)"
            )
        }
    }

    fun runDailyAutoPrepNow(context: Context) {
        viewModelScope.launch {
            val profile = currentProfile()
            val certs = currentCerts()
            val existingKeys = repository.getApplicationsOnce().getOrDefault(emptyList())
                .map { it.externalJobKey }
                .filter { it.isNotBlank() }
                .toMutableSet()

            var drafted = 0
            // 1. Draft up to 3 top live jobs not yet in Tracker
            val jobCandidates = currentJobs()
                .filter { !it.applied && it.externalKey !in existingKeys }
                .sortedByDescending { it.matchScore }
                .take(3)

            for (job in jobCandidates) {
                val category = OpportunityCategory.fromRaw(job.category)
                aiAssistant.generateApplicationPacket(
                    profile = profile,
                    certifications = certs,
                    jobTitle = job.title,
                    schoolName = job.company,
                    location = job.location,
                    workMode = WorkMode.fromRaw(job.workMode).label,
                    jobDescription = job.description,
                    category = category
                ).onSuccess { packet ->
                    repository.saveApplication(
                        JobApplication(
                            externalJobKey = job.externalKey,
                            jobTitle = job.title,
                            schoolName = job.company,
                            location = job.location,
                            workMode = job.workMode,
                            salaryText = job.salaryText,
                            applyUrl = job.applyUrl,
                            source = "Daily Auto-Prep",
                            requiredCert = job.requiredCert,
                            matchScore = packet.readinessScore.toLong(),
                            status = ApplicationStatus.DRAFTING.name,
                            coverLetter = packet.coverLetter,
                            tailoredPitch = packet.tailoredPitch,
                            notes = "Auto-prepared draft (${category.label}). Open portal link to submit, then tap Mark Applied.",
                            category = category.name
                        )
                    )
                    existingKeys.add(job.externalKey)
                    drafted++
                }
            }

            // 2. Draft up to 2 priority MS abroad scholarships not yet in Tracker
            val scholarshipCandidates = OpportunityDirectory.allLinks
                .filter { it.category == OpportunityCategory.SCHOLARSHIP && "dir_${it.id}" !in existingKeys }
                .sortedByDescending { it.isPriorityCountry }
                .take(2)

            for (link in scholarshipCandidates) {
                val extKey = "dir_${link.id}"
                aiAssistant.generateApplicationPacket(
                    profile = profile,
                    certifications = certs,
                    jobTitle = link.title,
                    schoolName = link.organization,
                    location = link.region,
                    workMode = "Abroad",
                    jobDescription = link.notes,
                    category = OpportunityCategory.SCHOLARSHIP
                ).onSuccess { packet ->
                    repository.saveApplication(
                        JobApplication(
                            externalJobKey = extKey,
                            jobTitle = link.title,
                            schoolName = link.organization,
                            location = link.region,
                            workMode = WorkMode.ABROAD.name,
                            applyUrl = link.url,
                            source = "Daily Auto-Prep",
                            requiredCert = "Degree + SOP",
                            matchScore = packet.readinessScore.toLong(),
                            status = ApplicationStatus.DRAFTING.name,
                            coverLetter = packet.coverLetter,
                            tailoredPitch = packet.tailoredPitch,
                            notes = "Auto-prepared MS Scholarship draft. Open official portal to submit, then tap Mark Applied.",
                            category = OpportunityCategory.SCHOLARSHIP.name
                        )
                    )
                    existingKeys.add(extKey)
                    drafted++
                }
            }

            prefsStore.recordFetch(System.currentTimeMillis(), drafted)
            toast(
                if (drafted > 0) "Daily Auto-Prep drafted $drafted items into Tracker (Ready to Submit)."
                else "All top jobs & scholarships already have drafts in Tracker."
            )
            if (drafted > 0) _selectedTab.value = 2
        }
    }

    fun saveDirectoryLink(link: DirectoryLink) {
        viewModelScope.launch {
            val app = JobApplication(
                externalJobKey = "dir_${link.id}",
                jobTitle = link.title,
                schoolName = link.organization,
                location = link.region,
                workMode = if (link.region.contains("Remote", true)) WorkMode.REMOTE.name else WorkMode.ABROAD.name,
                applyUrl = link.url,
                source = "${OpportunityDirectory.totalCount} Links Directory",
                requiredCert = if (link.category == OpportunityCategory.SCHOLARSHIP) "Degree + SOP" else link.category.label,
                matchScore = if (link.isPriorityCountry) 88L else 76L,
                status = ApplicationStatus.SAVED.name,
                notes = link.notes,
                category = link.category.name
            )
            repository.saveApplication(app)
                .onSuccess { toast("Saved to Tracker") }
                .onFailure { toast("Save failed: ${it.localizedMessage}") }
        }
    }

    fun launchAiApplyForDirectoryLink(link: DirectoryLink) {
        val target = PacketTarget(
            externalJobKey = "dir_${link.id}",
            jobTitle = link.title,
            schoolName = link.organization,
            location = link.region,
            workMode = if (link.region.contains("Remote", true)) WorkMode.REMOTE else WorkMode.ABROAD,
            applyUrl = link.url,
            source = "128+ Directory",
            requiredCert = if (link.category == OpportunityCategory.SCHOLARSHIP) "Degree + SOP" else link.category.label,
            matchScore = if (link.isPriorityCountry) 88 else 76,
            description = link.notes,
            category = link.category
        )
        _selectedTab.value = 3
        generatePacketFor(target)
    }

    fun toggleConnectedTeflSite(siteId: String, siteName: String) {
        viewModelScope.launch {
            val connected = prefsStore.toggleConnectedTeflSite(siteId)
            toast(
                if (connected) "Marked $siteName as connected"
                else "Removed $siteName from connected checklist"
            )
        }
    }

    fun saveTeflSiteToTracker(site: com.example.data.TeflSiteAccount) {
        viewModelScope.launch {
            val app = JobApplication(
                externalJobKey = "tefl_${site.id}",
                jobTitle = "${site.name} (${site.modeLabel})",
                schoolName = site.name,
                location = site.region,
                workMode = if (site.modeLabel.equals("Online", ignoreCase = true)) WorkMode.REMOTE.name else WorkMode.ABROAD.name,
                applyUrl = site.url,
                source = "TEFL/TESL Hub",
                requiredCert = "TEFL / TESOL",
                matchScore = if (site.isFeatured) 92L else 82L,
                status = ApplicationStatus.SAVED.name,
                notes = "${site.authHint} • ${site.notes}",
                category = OpportunityCategory.TEACHING.name
            )
            repository.saveApplication(app)
                .onSuccess { toast("Saved ${site.name} to Tracker") }
                .onFailure { toast("Save failed: ${it.localizedMessage}") }
        }
    }

    fun draftForTeflSite(site: com.example.data.TeflSiteAccount) {
        val target = PacketTarget(
            externalJobKey = "tefl_${site.id}",
            jobTitle = "English Teacher — ${site.name} (${site.modeLabel})",
            schoolName = site.name,
            location = site.region,
            workMode = if (site.modeLabel.equals("Online", ignoreCase = true)) WorkMode.REMOTE else WorkMode.ABROAD,
            applyUrl = site.url,
            source = "TEFL/TESL Hub",
            requiredCert = "TEFL / TESOL",
            matchScore = if (site.isFeatured) 92 else 82,
            description = "${site.authHint}. ${site.notes}",
            category = OpportunityCategory.TEACHING
        )
        _selectedTab.value = 3
        generatePacketFor(target)
    }

    fun saveProfile(context: Context, profile: UserProfile, successMessage: String = "Profile saved") {
        viewModelScope.launch {
            repository.upsertProfile(profile)
                .onSuccess {
                    prefsStore.syncFromProfile(profile)
                    val fastMode = prefsStore.getSnapshot().online24x7FastMode
                    JobMatchScheduler.schedulePeriodic(
                        context = context.applicationContext,
                        intervalHours = profile.autoFetchHours,
                        enabled = fastMode || profile.alertsEnabled || profile.aiJobManagerEnabled,
                        online24x7FastMode = fastMode
                    )
                    toast(successMessage)
                }
                .onFailure { err ->
                    toast("Save failed: ${err.localizedMessage ?: "try again"}")
                }
        }
    }

    // --- CERTIFICATIONS & DOCUMENT VAULT ---
    fun syncBundledCvIfNeeded(context: Context) {
        if (bundledCvSyncAttempted) return
        val profSuccess = profileState.value as? StreamUiState.Success ?: return
        val certsSuccess = certificationsState.value as? StreamUiState.Success ?: return
        bundledCvSyncAttempted = true
        val appContext = context.applicationContext
        viewModelScope.launch {
            val prefs = prefsStore.getSnapshot()
            if (prefs.bundledCvSeeded) return@launch
            val imported = withContext(Dispatchers.IO) {
                BundledCvSeeder.ensureBundledCvImported(
                    context = appContext,
                    repository = repository,
                    currentProfile = profSuccess.data,
                    existingCerts = certsSuccess.data
                )
            }
            prefsStore.setBundledCvSeeded(true)
            if (imported) {
                toast("CV & teaching certifications loaded into local Vault.")
            }
        }
    }

    fun downloadForOfflineUse(context: Context) {
        if (_isDownloadingOffline.value) return
        val appContext = context.applicationContext
        _isDownloadingOffline.value = true
        viewModelScope.launch {
            val cvReady = withContext(Dispatchers.IO) {
                BundledCvSeeder.ensureBundledCvImported(
                    context = appContext,
                    repository = repository,
                    currentProfile = currentProfile(),
                    existingCerts = currentCerts()
                )
            }
            if (cvReady) prefsStore.setBundledCvSeeded(true)
            val cacheResult = repository.countAllLocalItems()
            cacheResult.onSuccess { count ->
                prefsStore.recordOfflineSync(System.currentTimeMillis(), count)
                toast("Offline copy verified • $count items stored on-device")
            }.onFailure { err ->
                toast("Offline check failed: ${err.localizedMessage ?: "please retry"}")
            }
            _isDownloadingOffline.value = false
        }
    }

    fun uploadCvDocument(context: Context, uri: Uri) {
        if (_cvUploadState.value.isAnalyzing) return
        val appContext = context.applicationContext
        viewModelScope.launch {
            _cvUploadState.value = CvUploadState(
                isAnalyzing = true,
                statusMessage = "Saving CV to private vault..."
            )

            val imported = withContext(Dispatchers.IO) {
                DocumentVaultHelper.importFromUri(appContext, uri)
            }.getOrElse { err ->
                _cvUploadState.value = CvUploadState(
                    errorMessage = "CV upload failed: ${err.localizedMessage ?: "could not open file"}"
                )
                toast("CV upload failed: ${err.localizedMessage}")
                return@launch
            }

            val profile = currentProfile()
            val canAnalyzeWithGemini = imported.extractedText != null ||
                DocumentVaultHelper.isMultimodalCvSupported(imported.mimeType, imported.displayName)

            val fileBytes = if (canAnalyzeWithGemini && imported.extractedText == null) {
                withContext(Dispatchers.IO) {
                    DocumentVaultHelper.readBytesForAi(appContext, imported.localPath)
                }
            } else null

            val normalizedMime = DocumentVaultHelper.normalizeMimeForAi(imported.mimeType, imported.displayName)

            if (canAnalyzeWithGemini && (fileBytes != null || !imported.extractedText.isNullOrBlank())) {
                _cvUploadState.value = CvUploadState(
                    isAnalyzing = true,
                    statusMessage = "Analyzing ${imported.displayName} with Gemini..."
                )

                aiAssistant.analyzeUploadedCv(
                    fileName = imported.displayName,
                    mimeType = normalizedMime,
                    fileBytes = fileBytes,
                    extractedText = imported.extractedText
                ).onSuccess { analysis ->
                    val mergedProfile = profile.copy(
                        fullName = analysis.fullName.ifBlank { profile.fullName },
                        currentLocation = analysis.currentLocation.ifBlank { profile.currentLocation },
                        cvFileName = imported.displayName,
                        cvSummaryText = analysis.summaryText.ifBlank { imported.extractedText.orEmpty().ifBlank { profile.cvSummaryText } },
                        yearsExperience = if (analysis.yearsExperience > 0L) analysis.yearsExperience else profile.yearsExperience,
                        hasDegree = analysis.hasDegree || profile.hasDegree,
                        teflLevel = if (analysis.teflLevel != TeflLevel.NONE) analysis.teflLevel.name else profile.teflLevel,
                        preferredRegions = analysis.preferredRegions.ifEmpty { profile.preferredRegions }
                    )
                    repository.upsertProfile(mergedProfile)

                    // Save CV record in Vault
                    repository.saveCertification(
                        Certification(
                            title = "CV / Resume",
                            issuer = analysis.headline.ifBlank { "AI-Analyzed CV" },
                            category = CertCategory.CV.name,
                            hoursCompleted = 0L,
                            documentFileName = imported.displayName,
                            documentMimeType = imported.mimeType,
                            documentSizeBytes = imported.sizeBytes,
                            localDocumentPath = imported.localPath,
                            notes = "Analyzed by Gemini • ${analysis.skills.size} skills extracted for accurate job matching.",
                            verified = true
                        )
                    )

                    // Persist newly extracted certifications (avoiding duplicates)
                    val existingTitles = currentCerts().map { it.title.trim().lowercase() }.toSet()
                    var addedCerts = 0
                    for (extracted in analysis.certifications) {
                        if (extracted.title.lowercase() !in existingTitles) {
                            repository.saveCertification(
                                Certification(
                                    title = extracted.title,
                                    issuer = extracted.issuer,
                                    category = extracted.category.name,
                                    hoursCompleted = 0L,
                                    notes = "Extracted from ${imported.displayName}.",
                                    verified = true
                                )
                            )
                            addedCerts++
                        }
                    }

                    // Immediately re-score existing matched jobs using extracted CV skills
                    val existingJobs = repository.getMatchedJobsOnce().getOrDefault(emptyList())
                    val allCerts = repository.getCertificationsOnce().getOrDefault(currentCerts())
                    if (existingJobs.isNotEmpty()) {
                        val rescored = JobFeedService.rescoreExistingJobs(
                            jobs = existingJobs,
                            profile = mergedProfile,
                            certifications = allCerts,
                            cvSkills = analysis.skills + analysis.searchKeywords
                        )
                        repository.updateJobScores(rescored)
                    }

                    _cvUploadState.value = CvUploadState(
                        isAnalyzing = false,
                        headline = analysis.headline,
                        extractedSkills = analysis.skills,
                        searchKeywords = analysis.searchKeywords,
                        statusMessage = "CV analyzed • ${analysis.skills.size} skills" +
                            (if (addedCerts > 0) " • $addedCerts certs added" else "")
                    )
                    toast("CV analyzed! ${analysis.skills.size} skills extracted for sharper matches.")

                    // Automatically kick off AI match review on top jobs when available
                    if (existingJobs.isNotEmpty() && mergedProfile.aiJobManagerEnabled) {
                        rematchJobsWithCv()
                    }
                }.onFailure { err ->
                    // Still save the file & fallback extracted text transparently so user work is preserved.
                    val fallbackProfile = profile.copy(
                        cvFileName = imported.displayName,
                        cvSummaryText = imported.extractedText ?: profile.cvSummaryText
                    )
                    repository.upsertProfile(fallbackProfile)
                    repository.saveCertification(
                        Certification(
                            title = "CV / Resume",
                            issuer = "Uploaded Document",
                            category = CertCategory.CV.name,
                            hoursCompleted = 0L,
                            documentFileName = imported.displayName,
                            documentMimeType = imported.mimeType,
                            documentSizeBytes = imported.sizeBytes,
                            localDocumentPath = imported.localPath,
                            notes = "Saved to Vault. AI parsing error: ${err.localizedMessage ?: "retry later"}",
                            verified = true
                        )
                    )
                    _cvUploadState.value = CvUploadState(
                        isAnalyzing = false,
                        errorMessage = err.localizedMessage ?: "Gemini could not analyze the CV. Saved to Vault."
                    )
                    toast("CV saved, but AI analysis failed: ${err.localizedMessage}")
                }
            } else {
                val updatedProfile = profile.copy(
                    cvFileName = imported.displayName,
                    cvSummaryText = imported.extractedText ?: profile.cvSummaryText
                )
                repository.upsertProfile(updatedProfile)
                repository.saveCertification(
                    Certification(
                        title = "CV / Resume",
                        issuer = "Uploaded Document",
                        category = CertCategory.CV.name,
                        hoursCompleted = 0L,
                        documentFileName = imported.displayName,
                        documentMimeType = imported.mimeType,
                        documentSizeBytes = imported.sizeBytes,
                        localDocumentPath = imported.localPath,
                        notes = "File saved to Vault. Upload PDF, JPG/PNG, or TXT for automatic Gemini CV parsing, or paste highlights in Vault.",
                        verified = true
                    )
                )
                _cvUploadState.value = CvUploadState(
                    isAnalyzing = false,
                    statusMessage = "Saved ${imported.displayName}. For automatic AI parsing, upload PDF, image, or TXT."
                )
                toast("CV saved (${imported.displayName}). Use PDF, JPG/PNG, or TXT for AI parsing.")
            }
        }
    }

    fun dismissCvMessage() {
        _cvUploadState.update { it.copy(statusMessage = null, errorMessage = null) }
    }

    fun saveCertification(
        cert: Certification,
        context: Context? = null,
        attachedUri: Uri? = null
    ) {
        viewModelScope.launch {
            var finalCert = cert
            if (context != null && attachedUri != null) {
                val imported = withContext(Dispatchers.IO) {
                    DocumentVaultHelper.importFromUri(context, attachedUri)
                }.getOrElse { err ->
                    toast("Document attach failed: ${err.localizedMessage}")
                    return@launch
                }
                finalCert = cert.copy(
                    documentFileName = imported.displayName,
                    documentMimeType = imported.mimeType,
                    documentSizeBytes = imported.sizeBytes,
                    localDocumentPath = imported.localPath
                )
            }
            repository.saveCertification(finalCert)
                .onSuccess {
                    // Auto-upgrade profile TEFL level when user adds a verified TEFL/CELTA/TESOL
                    if (finalCert.category in listOf(CertCategory.TEFL.name, CertCategory.CELTA.name, CertCategory.TESOL.name)) {
                        val inferredLevel = when {
                            finalCert.category == CertCategory.CELTA.name -> TeflLevel.CELTA
                            finalCert.category == CertCategory.TESOL.name -> TeflLevel.TESOL
                            finalCert.hoursCompleted >= 168L -> TeflLevel.LEVEL_5_168
                            finalCert.hoursCompleted >= 150L -> TeflLevel.TEFL_150
                            else -> TeflLevel.TEFL_120
                        }
                        val prof = currentProfile()
                        if (inferredLevel.rank > TeflLevel.fromRaw(prof.teflLevel).rank) {
                            repository.upsertProfile(prof.copy(teflLevel = inferredLevel.name))
                        }
                    }
                    toast("Certificate saved to vault")
                }
                .onFailure { err ->
                    toast("Save failed: ${err.localizedMessage}")
                }
        }
    }

    fun toggleCertificationVerified(cert: Certification) {
        saveCertification(cert.copy(verified = !cert.verified))
    }

    fun deleteCertification(context: Context, cert: Certification) {
        viewModelScope.launch {
            repository.deleteCertification(cert.id)
                .onSuccess {
                    if (cert.localDocumentPath.isNotBlank()) {
                        withContext(Dispatchers.IO) {
                            DocumentVaultHelper.deleteFileSafely(context.applicationContext, cert.localDocumentPath)
                        }
                    }
                    toast("Document removed")
                }
                .onFailure { toast("Remove failed: ${it.localizedMessage}") }
        }
    }

    fun clearAllLocalData(context: Context) {
        if (_isClearingData.value) return
        val appContext = context.applicationContext
        _isClearingData.value = true
        viewModelScope.launch {
            JobMatchScheduler.schedulePeriodic(appContext, 6L, false)
            val dataResult = repository.clearAllLocalData()
            if (dataResult.isFailure) {
                _isClearingData.value = false
                toast("Could not clear local data: ${dataResult.exceptionOrNull()?.localizedMessage ?: "please try again"}")
                return@launch
            }
            withContext(Dispatchers.IO) {
                DocumentVaultHelper.clearVault(appContext)
            }
            prefsStore.clearAll(keepCvDismissed = true)
            repository.upsertProfile(UserProfile(fullName = "TEFL Educator", email = ""))
            _assistantState.value = AssistantUiState()
            _isClearingData.value = false
            toast("All local data cleared.")
        }
    }

    // --- APPLICATIONS & TRACKING ---
    fun quickSaveJob(job: MatchedJob) {
        viewModelScope.launch {
            repository.markJobSeen(job.id)
            val app = JobApplication(
                externalJobKey = job.externalKey,
                jobTitle = job.title,
                schoolName = job.company,
                location = job.location,
                workMode = job.workMode,
                salaryText = job.salaryText,
                applyUrl = job.applyUrl,
                source = job.source,
                requiredCert = job.requiredCert,
                matchScore = job.matchScore,
                status = ApplicationStatus.SAVED.name,
                notes = if (job.aiReviewSummary.isNotBlank()) "Review Note: ${job.aiReviewSummary}" else "",
                category = job.category
            )
            repository.saveApplication(app)
                .onSuccess { toast("Saved to Tracker") }
                .onFailure { toast("Save failed: ${it.localizedMessage}") }
        }
    }

    fun addManualApplication(
        title: String,
        school: String,
        location: String,
        mode: WorkMode,
        salary: String,
        applyUrl: String
    ) {
        viewModelScope.launch {
            val app = JobApplication(
                jobTitle = title,
                schoolName = school,
                location = location.ifBlank { mode.label },
                workMode = mode.name,
                salaryText = salary,
                applyUrl = applyUrl,
                source = "Direct Entry",
                requiredCert = TeflLevel.fromRaw(currentProfile().teflLevel).shortLabel,
                matchScore = 80L,
                status = ApplicationStatus.SAVED.name
            )
            repository.saveApplication(app)
                .onSuccess { toast("Application added to Tracker") }
                .onFailure { toast("Failed to add: ${it.localizedMessage}") }
        }
    }

    fun updateApplicationStatus(app: JobApplication, newStatus: ApplicationStatus) {
        val dateLabel = if (newStatus == ApplicationStatus.APPLIED && app.appliedDateLabel.isBlank()) {
            SimpleDateFormat("MMM d, yyyy", Locale.getDefault()).format(Date())
        } else null
        viewModelScope.launch {
            repository.updateApplicationStatus(app.id, newStatus, dateLabel)
                .onSuccess { toast("Moved to ${newStatus.label}") }
                .onFailure { toast("Update failed: ${it.localizedMessage}") }
        }
    }

    fun updateApplicationDetails(app: JobApplication) {
        viewModelScope.launch {
            repository.saveApplication(app)
                .onSuccess { toast("Application updated") }
                .onFailure { toast("Update failed: ${it.localizedMessage}") }
        }
    }

    fun deleteApplication(appId: String) {
        viewModelScope.launch {
            repository.deleteApplication(appId)
                .onSuccess { toast("Application deleted") }
                .onFailure { toast("Delete failed: ${it.localizedMessage}") }
        }
    }

    fun markJobSeen(job: MatchedJob) {
        if (job.seen) return
        viewModelScope.launch { repository.markJobSeen(job.id) }
    }

    // --- AI APPLICATION ASSISTANT ---
    fun launchAiApplyForJob(job: MatchedJob) {
        markJobSeen(job)
        val target = PacketTarget(
            externalJobKey = job.externalKey,
            matchedJobId = job.id,
            jobTitle = job.title,
            schoolName = job.company,
            location = job.location,
            workMode = WorkMode.fromRaw(job.workMode),
            salaryText = job.salaryText,
            applyUrl = job.applyUrl,
            source = job.source,
            requiredCert = job.requiredCert,
            matchScore = job.matchScore.toInt(),
            description = job.description,
            category = OpportunityCategory.fromRaw(job.category)
        )
        _selectedTab.value = 3
        generatePacketFor(target)
    }

    fun generatePacketFor(target: PacketTarget) {
        viewModelScope.launch {
            _assistantState.update {
                it.copy(
                    isGeneratingPacket = true,
                    activeTarget = target,
                    activePacket = null,
                    packetError = null
                )
            }
            aiAssistant.generateApplicationPacket(
                profile = currentProfile(),
                certifications = currentCerts(),
                jobTitle = target.jobTitle,
                schoolName = target.schoolName,
                location = target.location,
                workMode = target.workMode.label,
                jobDescription = target.description,
                category = target.category
            ).onSuccess { packet ->
                _assistantState.update {
                    it.copy(isGeneratingPacket = false, activePacket = packet)
                }
            }.onFailure { err ->
                _assistantState.update {
                    it.copy(
                        isGeneratingPacket = false,
                        packetError = err.localizedMessage ?: "Failed to generate application packet."
                    )
                }
            }
        }
    }

    fun savePacketAsApplication(markAsApplied: Boolean) {
        val target = _assistantState.value.activeTarget ?: return
        val packet = _assistantState.value.activePacket ?: return
        val status = if (markAsApplied) ApplicationStatus.APPLIED else ApplicationStatus.DRAFTING
        val dateLabel = if (markAsApplied) {
            SimpleDateFormat("MMM d, yyyy", Locale.getDefault()).format(Date())
        } else ""

        viewModelScope.launch {
            val app = JobApplication(
                externalJobKey = target.externalJobKey,
                jobTitle = target.jobTitle,
                schoolName = target.schoolName,
                location = target.location,
                workMode = target.workMode.name,
                salaryText = target.salaryText,
                applyUrl = target.applyUrl,
                source = target.source,
                requiredCert = target.requiredCert,
                matchScore = packet.readinessScore.toLong(),
                status = status.name,
                coverLetter = packet.coverLetter,
                tailoredPitch = packet.tailoredPitch,
                notes = packet.fitSummary,
                appliedDateLabel = dateLabel,
                category = target.category.name
            )
            repository.saveApplication(app)
                .onSuccess {
                    if (markAsApplied && target.matchedJobId.isNotBlank()) {
                        repository.markJobApplied(target.matchedJobId)
                    }
                    toast(if (markAsApplied) "Marked as Applied & saved to Tracker!" else "Draft saved to Tracker!")
                    _selectedTab.value = 2
                }
                .onFailure { err ->
                    toast("Failed saving application: ${err.localizedMessage}")
                }
        }
    }

    fun sendCoachMessage(rawText: String) {
        val prompt = rawText.trim()
        if (prompt.isBlank() || _assistantState.value.isStreamingChat) return

        val historySnapshot = _assistantState.value.chatMessages
        val userMsg = ChatMessage(UUID.randomUUID().toString(), isUser = true, text = prompt)
        val modelId = UUID.randomUUID().toString()
        val placeholder = ChatMessage(modelId, isUser = false, text = "", isStreaming = true)

        _assistantState.update {
            it.copy(
                isStreamingChat = true,
                chatError = null,
                chatMessages = it.chatMessages + userMsg + placeholder
            )
        }

        viewModelScope.launch {
            aiAssistant.streamCoachReply(
                profile = currentProfile(),
                certifications = currentCerts(),
                topJobs = currentJobs().take(6),
                history = historySnapshot,
                userPrompt = prompt,
                onDelta = { partial ->
                    _assistantState.update { state ->
                        state.copy(
                            chatMessages = state.chatMessages.map { msg ->
                                if (msg.id == modelId) msg.copy(text = partial, isStreaming = true) else msg
                            }
                        )
                    }
                }
            ).onSuccess { full ->
                _assistantState.update { state ->
                    state.copy(
                        isStreamingChat = false,
                        chatMessages = state.chatMessages.map { msg ->
                            if (msg.id == modelId) msg.copy(text = full, isStreaming = false) else msg
                        }
                    )
                }
            }.onFailure { err ->
                _assistantState.update { state ->
                    state.copy(
                        isStreamingChat = false,
                        chatError = err.localizedMessage ?: "Assistant request failed.",
                        chatMessages = state.chatMessages.filterNot { it.id == modelId && it.text.isBlank() }
                    )
                }
            }
        }
    }

    fun clearActivePacket() {
        _assistantState.update { it.copy(activeTarget = null, activePacket = null, packetError = null) }
    }
}
