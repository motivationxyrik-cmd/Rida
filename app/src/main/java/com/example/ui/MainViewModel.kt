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
import com.example.data.FirestoreRepository
import com.example.data.JobApplication
import com.example.data.JobFeedService
import com.example.data.JobMatchScheduler
import com.example.data.MatchedJob
import com.example.data.PrefsStore
import com.example.data.TeflLevel
import com.example.data.UserProfile
import com.example.data.WorkMode
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuthRecentLoginRequiredException
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.tasks.await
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
    val description: String = ""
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

class MainViewModel(
    private val repository: FirestoreRepository,
    private val prefsStore: PrefsStore,
    private val aiAssistant: AiApplicationAssistant,
    private val currentUserId: String,
    private val userDisplayName: String,
    private val userEmail: String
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

    private val _assistantState = MutableStateFlow(AssistantUiState())
    val assistantState: StateFlow<AssistantUiState> = _assistantState.asStateFlow()

    private val _isDeletingAccount = MutableStateFlow(false)
    val isDeletingAccount: StateFlow<Boolean> = _isDeletingAccount.asStateFlow()

    private val _isDownloadingOffline = MutableStateFlow(false)
    val isDownloadingOffline: StateFlow<Boolean> = _isDownloadingOffline.asStateFlow()

    private var bundledCvSyncAttempted = false

    val automationPrefs: StateFlow<AutomationPrefs> = prefsStore.prefsFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), AutomationPrefs())

    val profileState: StateFlow<StreamUiState<UserProfile>> = repository.observeProfile(currentUserId)
        .map<UserProfile?, StreamUiState<UserProfile>> { fetched ->
            val resolved = if (fetched == null) {
                UserProfile(
                    userId = currentUserId,
                    fullName = BundledCvSeeder.resolveDisplayName(userDisplayName, userEmail),
                    email = userEmail
                )
            } else {
                val cleanName = BundledCvSeeder.resolveDisplayName(fetched.fullName, fetched.email.ifBlank { userEmail })
                if (cleanName != fetched.fullName) {
                    val updated = fetched.copy(fullName = cleanName)
                    viewModelScope.launch { repository.upsertProfile(currentUserId, updated) }
                    updated
                } else {
                    fetched
                }
            }
            if (fetched == null) {
                viewModelScope.launch {
                    repository.upsertProfile(currentUserId, resolved)
                }
            } else {
                viewModelScope.launch { prefsStore.syncFromProfile(resolved) }
            }
            StreamUiState.Success(resolved)
        }
        .catch { error ->
            val fsError = unwrapFirestoreError(error) ?: run {
                if (error is CancellationException) throw error
                error
            }
            Log.w(TAG, "Profile stream error", fsError)
            emit(StreamUiState.Error(fsError.message ?: "Failed to load profile"))
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), StreamUiState.Loading)

    val certificationsState: StateFlow<StreamUiState<List<Certification>>> =
        repository.observeCertifications(currentUserId)
            .map<List<Certification>, StreamUiState<List<Certification>>> { StreamUiState.Success(it) }
            .catch { error ->
                val fsError = unwrapFirestoreError(error) ?: run {
                    if (error is CancellationException) throw error
                    error
                }
                Log.w(TAG, "Cert stream error", fsError)
                emit(StreamUiState.Error(fsError.message ?: "Failed to load certifications"))
            }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), StreamUiState.Loading)

    val applicationsState: StateFlow<StreamUiState<List<JobApplication>>> =
        repository.observeApplications(currentUserId)
            .map<List<JobApplication>, StreamUiState<List<JobApplication>>> { StreamUiState.Success(it) }
            .catch { error ->
                val fsError = unwrapFirestoreError(error) ?: run {
                    if (error is CancellationException) throw error
                    error
                }
                Log.w(TAG, "Applications stream error", fsError)
                emit(StreamUiState.Error(fsError.message ?: "Failed to load applications"))
            }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), StreamUiState.Loading)

    val matchedJobsState: StateFlow<StreamUiState<List<MatchedJob>>> =
        repository.observeMatchedJobs(currentUserId)
            .map<List<MatchedJob>, StreamUiState<List<MatchedJob>>> { StreamUiState.Success(it) }
            .catch { error ->
                val fsError = unwrapFirestoreError(error) ?: run {
                    if (error is CancellationException) throw error
                    error
                }
                Log.w(TAG, "Matched jobs stream error", fsError)
                emit(StreamUiState.Error(fsError.message ?: "Failed to load matched jobs"))
            }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), StreamUiState.Loading)

    private fun unwrapFirestoreError(error: Throwable): FirebaseFirestoreException? =
        generateSequence(error) { it.cause }
            .filterIsInstance<FirebaseFirestoreException>()
            .firstOrNull()

    private fun currentProfile(): UserProfile =
        (profileState.value as? StreamUiState.Success)?.data ?: UserProfile(
            userId = currentUserId,
            fullName = BundledCvSeeder.resolveDisplayName(userDisplayName, userEmail),
            email = userEmail
        )

    private fun currentCerts(): List<Certification> =
        (certificationsState.value as? StreamUiState.Success)?.data.orEmpty()

    private fun currentJobs(): List<MatchedJob> =
        (matchedJobsState.value as? StreamUiState.Success)?.data.orEmpty()

    fun selectTab(index: Int) {
        _selectedTab.value = index.coerceIn(0, 3)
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
            _fetchStatus.value = FetchStatusState(isFetching = true, lastMessage = "Scanning TEFL boards...")

            val fetchResult = JobFeedService.fetchMatchedJobs(profile, certs)
            if (fetchResult.sourcesSucceeded == 0) {
                _fetchStatus.value = FetchStatusState(
                    isFetching = false,
                    errorMessage = fetchResult.errorSummary ?: "Unable to reach job boards right now."
                )
                return@launch
            }

            val newlyAdded = repository.upsertFetchedJobs(currentUserId, fetchResult.jobs)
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
                    lastMessage = "AI Manager reviewing ${reviewCandidates.size} new opportunities..."
                )
                aiAssistant.quickReviewNewJobs(profile, certs, reviewCandidates)
                    .onSuccess { reviews ->
                        reviewedCount = reviews.size
                        repository.applyAiReviews(currentUserId, reviews)
                        topVerdict = reviews.maxByOrNull { it.priorityRank }?.verdict?.label
                    }
                    .onFailure { err ->
                        Log.w(TAG, "Auto-review failed: ${err.message}")
                        _fetchStatus.value = FetchStatusState(
                            errorMessage = "Matches updated, but AI review failed: ${err.localizedMessage ?: "error"}"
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
                    repository.applyAiReviews(currentUserId, reviews)
                    prefsStore.recordFetch(System.currentTimeMillis(), reviews.size)
                    val msg = "AI reviewed ${reviews.size} job opportunities."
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

    fun saveProfile(context: Context, profile: UserProfile, successMessage: String = "Profile saved") {
        viewModelScope.launch {
            repository.upsertProfile(currentUserId, profile)
                .onSuccess {
                    prefsStore.syncFromProfile(profile)
                    JobMatchScheduler.schedulePeriodic(
                        context = context.applicationContext,
                        intervalHours = profile.autoFetchHours,
                        enabled = profile.alertsEnabled || profile.aiJobManagerEnabled
                    )
                    toast(successMessage)
                }
                .onFailure { err ->
                    toast("Save failed: ${err.localizedMessage ?: "try again"}")
                }
        }
    }

    // --- CERTIFICATIONS & DOCUMENT VAULT ---
    fun syncBundledCvIfOwner(context: Context) {
        if (bundledCvSyncAttempted) return
        val profSuccess = profileState.value as? StreamUiState.Success ?: return
        val certsSuccess = certificationsState.value as? StreamUiState.Success ?: return
        bundledCvSyncAttempted = true
        val appContext = context.applicationContext
        viewModelScope.launch {
            val imported = withContext(Dispatchers.IO) {
                BundledCvSeeder.ensureBundledCvImported(
                    context = appContext,
                    repository = repository,
                    userId = currentUserId,
                    userEmail = userEmail,
                    currentProfile = profSuccess.data,
                    existingCerts = certsSuccess.data
                )
            }
            if (imported) {
                toast("CV & teaching certifications loaded into Vault.")
            }
        }
    }

    fun downloadForOfflineUse(context: Context) {
        if (_isDownloadingOffline.value) return
        val appContext = context.applicationContext
        _isDownloadingOffline.value = true
        viewModelScope.launch {
            val cacheResult = repository.warmOfflineCache(currentUserId)
            val cvReady = withContext(Dispatchers.IO) {
                BundledCvSeeder.ensureBundledCvImported(
                    context = appContext,
                    repository = repository,
                    userId = currentUserId,
                    userEmail = userEmail,
                    currentProfile = currentProfile(),
                    existingCerts = currentCerts()
                )
            }
            cacheResult.onSuccess { count ->
                val total = if (cvReady) count + 1 else count
                prefsStore.recordOfflineSync(System.currentTimeMillis(), total)
                toast("Offline copy saved • $total items ready without internet")
            }.onFailure { err ->
                toast("Offline sync failed: ${err.localizedMessage ?: "check connection and retry"}")
            }
            _isDownloadingOffline.value = false
        }
    }

    fun uploadCvDocument(context: Context, uri: Uri) {
        viewModelScope.launch {
            val imported = withContext(Dispatchers.IO) {
                DocumentVaultHelper.importFromUri(context, uri)
            }.getOrElse { err ->
                toast("CV upload failed: ${err.localizedMessage}")
                return@launch
            }

            val profile = currentProfile()
            val updatedProfile = profile.copy(
                cvFileName = imported.displayName,
                cvSummaryText = imported.extractedText ?: profile.cvSummaryText
            )
            repository.upsertProfile(currentUserId, updatedProfile)
            repository.saveCertification(
                currentUserId,
                Certification(
                    title = "CV / Resume",
                    issuer = "Uploaded Document",
                    category = CertCategory.CV.name,
                    hoursCompleted = 0L,
                    documentFileName = imported.displayName,
                    documentMimeType = imported.mimeType,
                    documentSizeBytes = imported.sizeBytes,
                    localDocumentPath = imported.localPath,
                    notes = if (imported.extractedText == null) {
                        "File saved locally. Add or paste key CV highlights in Profile so the AI assistant can tailor applications."
                    } else {
                        "Text extracted automatically for the AI assistant."
                    },
                    verified = true
                )
            ).onSuccess {
                toast(
                    if (imported.extractedText != null) "CV uploaded & text synced to AI assistant."
                    else "CV saved (${imported.displayName}). Review your CV summary for AI tailoring."
                )
            }.onFailure { err ->
                toast("Failed saving CV record: ${err.localizedMessage}")
            }
        }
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
            repository.saveCertification(currentUserId, finalCert)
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
                            repository.upsertProfile(currentUserId, prof.copy(teflLevel = inferredLevel.name))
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
            repository.deleteCertification(currentUserId, cert.id)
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

    fun deleteAccountAndData(
        context: Context,
        onBeforeAuthDelete: () -> Unit = {},
        onComplete: () -> Unit
    ) {
        if (_isDeletingAccount.value) return
        val appContext = context.applicationContext
        _isDeletingAccount.value = true
        viewModelScope.launch {
            JobMatchScheduler.schedulePeriodic(appContext, 6L, false)
            val dataResult = repository.deleteAllUserData(currentUserId)
            if (dataResult.isFailure) {
                _isDeletingAccount.value = false
                toast("Could not delete cloud data: ${dataResult.exceptionOrNull()?.localizedMessage ?: "please try again"}")
                return@launch
            }
            withContext(Dispatchers.IO) {
                DocumentVaultHelper.clearVault(appContext)
            }
            prefsStore.clearAll()
            onBeforeAuthDelete()

            val authUser = Firebase.auth.currentUser
            if (authUser != null && authUser.uid == currentUserId) {
                try {
                    authUser.delete().await()
                } catch (_: FirebaseAuthRecentLoginRequiredException) {
                    _isDeletingAccount.value = false
                    toast("Cloud and local data deleted. Sign in again to finish removing your login record.")
                    onComplete()
                    return@launch
                } catch (e: CancellationException) {
                    throw e
                } catch (e: Exception) {
                    Log.w(TAG, "Auth account delete note: ${e.message}")
                    _isDeletingAccount.value = false
                    toast("Your data has been deleted. Signing you out.")
                    onComplete()
                    return@launch
                }
            }
            _isDeletingAccount.value = false
            onComplete()
        }
    }

    // --- APPLICATIONS & TRACKING ---
    fun quickSaveJob(job: MatchedJob) {
        viewModelScope.launch {
            repository.markJobSeen(currentUserId, job.id)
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
                notes = if (job.aiReviewSummary.isNotBlank()) "AI Note: ${job.aiReviewSummary}" else ""
            )
            repository.saveApplication(currentUserId, app)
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
            repository.saveApplication(currentUserId, app)
                .onSuccess { toast("Application added to Tracker") }
                .onFailure { toast("Failed to add: ${it.localizedMessage}") }
        }
    }

    fun updateApplicationStatus(app: JobApplication, newStatus: ApplicationStatus) {
        val dateLabel = if (newStatus == ApplicationStatus.APPLIED && app.appliedDateLabel.isBlank()) {
            SimpleDateFormat("MMM d, yyyy", Locale.getDefault()).format(Date())
        } else null
        viewModelScope.launch {
            repository.updateApplicationStatus(currentUserId, app.id, newStatus, dateLabel)
                .onSuccess { toast("Moved to ${newStatus.label}") }
                .onFailure { toast("Update failed: ${it.localizedMessage}") }
        }
    }

    fun updateApplicationDetails(app: JobApplication) {
        viewModelScope.launch {
            repository.saveApplication(currentUserId, app)
                .onSuccess { toast("Application updated") }
                .onFailure { toast("Update failed: ${it.localizedMessage}") }
        }
    }

    fun deleteApplication(appId: String) {
        viewModelScope.launch {
            repository.deleteApplication(currentUserId, appId)
                .onSuccess { toast("Application deleted") }
                .onFailure { toast("Delete failed: ${it.localizedMessage}") }
        }
    }

    fun markJobSeen(job: MatchedJob) {
        if (job.seen) return
        viewModelScope.launch { repository.markJobSeen(currentUserId, job.id) }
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
            description = job.description
        )
        _selectedTab.value = 2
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
                jobDescription = target.description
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
                appliedDateLabel = dateLabel
            )
            repository.saveApplication(currentUserId, app)
                .onSuccess {
                    if (markAsApplied && target.matchedJobId.isNotBlank()) {
                        repository.markJobApplied(currentUserId, target.matchedJobId)
                    }
                    toast(if (markAsApplied) "Marked as Applied & saved to Tracker!" else "Draft saved to Tracker!")
                    _selectedTab.value = 1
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
