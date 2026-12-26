package com.example.data

import android.content.Context
import android.util.Log
import androidx.work.BackoffPolicy
import androidx.work.Constraints
import androidx.work.CoroutineWorker
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.ExistingWorkPolicy
import androidx.work.NetworkType
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import com.example.core.JobNotificationHelper
import com.example.widget.TeflPathWidgetProvider
import java.util.concurrent.TimeUnit

class JobMatchWorker(
    appContext: Context,
    params: WorkerParameters
) : CoroutineWorker(appContext, params) {

    override suspend fun doWork(): Result {
        val prefsStore = PrefsStore(applicationContext)
        val prefs = prefsStore.getSnapshot()
        if (!prefs.alertsEnabled && !prefs.aiJobManagerEnabled) {
            return Result.success()
        }

        val repo = LocalRepository(applicationContext)
        val profile = repo.getProfileOnce().getOrNull() ?: UserProfile()
        val certs = repo.getCertificationsOnce().getOrDefault(emptyList())

        repo.pruneNonEnglishJobs { JobFeedService.isEnglishBasedJob(it.title, it.description) }

        val fetchResult = JobFeedService.fetchMatchedJobs(profile, certs)
        if (fetchResult.jobs.isEmpty()) {
            return if (fetchResult.sourcesSucceeded == 0) Result.retry() else Result.success()
        }

        val newlyAdded = repo.upsertFetchedJobs(fetchResult.jobs).getOrElse {
            Log.w(TAG, "Failed saving background matches: ${it.message}")
            return Result.retry()
        }

        var reviewedCount = 0
        var topVerdictLabel: String? = null
        if (profile.aiJobManagerEnabled && profile.autoReviewEnabled && newlyAdded.isNotEmpty()) {
            val ai = AiApplicationAssistant()
            ai.quickReviewNewJobs(profile, certs, newlyAdded)
                .onSuccess { reviews ->
                    reviewedCount = reviews.size
                    repo.applyAiReviews(reviews)
                    topVerdictLabel = reviews.maxByOrNull { it.priorityRank }?.verdict?.label
                }
                .onFailure { err ->
                    Log.w(TAG, "Background quick-review skipped: ${err.message}")
                }
        }

        // Daily Auto-Prep Assistant: prepare tailored drafts into Tracker (status = DRAFTING, never fake APPLIED).
        var draftedCount = 0
        if (profile.dailyAutoPrepEnabled) {
            val ai = AiApplicationAssistant()
            val allJobsNow = repo.getMatchedJobsOnce().getOrDefault(emptyList())
            val existingKeys = repo.getApplicationsOnce().getOrDefault(emptyList())
                .map { it.externalJobKey }
                .filter { it.isNotBlank() }
                .toMutableSet()

            val jobCandidates = allJobsNow
                .filter { !it.applied && it.matchScore >= profile.minMatchScore && it.externalKey !in existingKeys }
                .sortedByDescending { it.matchScore }
                .take(4)

            for (job in jobCandidates) {
                val category = OpportunityCategory.fromRaw(job.category)
                ai.generateApplicationPacket(
                    profile = profile,
                    certifications = certs,
                    jobTitle = job.title,
                    schoolName = job.company,
                    location = job.location,
                    workMode = WorkMode.fromRaw(job.workMode).label,
                    jobDescription = job.description,
                    category = category
                ).onSuccess { packet ->
                    repo.saveApplication(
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
                    draftedCount++
                }
            }

            // Also auto-prepare 1 priority MS abroad scholarship per online cycle if not yet queued.
            val nextScholarship = OpportunityDirectory.allLinks
                .filter { it.category == OpportunityCategory.SCHOLARSHIP && "dir_${it.id}" !in existingKeys }
                .sortedByDescending { it.isPriorityCountry }
                .firstOrNull()

            if (nextScholarship != null) {
                val extKey = "dir_${nextScholarship.id}"
                ai.generateApplicationPacket(
                    profile = profile,
                    certifications = certs,
                    jobTitle = nextScholarship.title,
                    schoolName = nextScholarship.organization,
                    location = nextScholarship.region,
                    workMode = "Abroad",
                    jobDescription = nextScholarship.notes,
                    category = OpportunityCategory.SCHOLARSHIP
                ).onSuccess { packet ->
                    repo.saveApplication(
                        JobApplication(
                            externalJobKey = extKey,
                            jobTitle = nextScholarship.title,
                            schoolName = nextScholarship.organization,
                            location = nextScholarship.region,
                            workMode = WorkMode.ABROAD.name,
                            applyUrl = nextScholarship.url,
                            source = "24/7 Online Auto-Prep",
                            requiredCert = "Degree + SOP",
                            matchScore = packet.readinessScore.toLong(),
                            status = ApplicationStatus.DRAFTING.name,
                            coverLetter = packet.coverLetter,
                            tailoredPitch = packet.tailoredPitch,
                            notes = "Auto-prepared MS Scholarship SOP draft. Open official portal to submit, then tap Mark Applied.",
                            category = OpportunityCategory.SCHOLARSHIP.name
                        )
                    )
                    draftedCount++
                }
            }
            Log.i(TAG, "Daily Auto-Prep prepared $draftedCount new drafts")
        }

        prefsStore.recordFetch(System.currentTimeMillis(), reviewedCount + draftedCount)

        val allJobs = repo.getMatchedJobsOnce().getOrDefault(emptyList())
        val unseenCount = allJobs.count { !it.seen }
        TeflPathWidgetProvider.updateSnapshot(
            context = applicationContext,
            matchedCount = allJobs.size,
            unseenCount = unseenCount,
            appsCount = (repo.countAllLocalItems().getOrDefault(0) - allJobs.size - certs.size - 1).coerceAtLeast(0),
            aiManagerOn = profile.aiJobManagerEnabled
        )

        if (profile.alertsEnabled) {
            val qualifying = newlyAdded.filter { it.matchScore >= profile.minMatchScore }
            val top = qualifying.maxByOrNull { it.matchScore }
            if (top != null) {
                JobNotificationHelper.sendNewMatchNotification(
                    context = applicationContext,
                    newMatchCount = qualifying.size,
                    topJobTitle = top.title,
                    topCompany = top.company,
                    matchScore = top.matchScore.toInt(),
                    aiVerdictLabel = if (draftedCount > 0) "$draftedCount Ready to Submit" else topVerdictLabel
                )
            }
        }

        return Result.success()
    }

    companion object {
        private const val TAG = "JobMatchWorker"
    }
}

object JobMatchScheduler {
    private const val PERIODIC_WORK_NAME = "teflpath_periodic_job_match"
    private const val CATCHUP_WORK_NAME = "teflpath_online_catchup_match"

    fun schedulePeriodic(
        context: Context,
        intervalHours: Long,
        enabled: Boolean,
        online24x7FastMode: Boolean = false
    ) {
        val intervalMinutes = if (online24x7FastMode) 15L else (intervalHours.coerceIn(1L, 24L) * 60L)
        schedule24x7Online(context, intervalMinutes, enabled)
    }

    fun schedule24x7Online(context: Context, intervalMinutes: Long, enabled: Boolean) {
        val wm = WorkManager.getInstance(context)
        if (!enabled) {
            wm.cancelUniqueWork(PERIODIC_WORK_NAME)
            return
        }
        val clampedMinutes = intervalMinutes.coerceIn(15L, 24L * 60L)
        val constraints = Constraints.Builder()
            .setRequiredNetworkType(NetworkType.CONNECTED)
            .build()
        val request = PeriodicWorkRequestBuilder<JobMatchWorker>(clampedMinutes, TimeUnit.MINUTES)
            .setConstraints(constraints)
            .setBackoffCriteria(BackoffPolicy.EXPONENTIAL, 15, TimeUnit.MINUTES)
            .build()
        wm.enqueueUniquePeriodicWork(
            PERIODIC_WORK_NAME,
            ExistingPeriodicWorkPolicy.UPDATE,
            request
        )
    }

    fun triggerIfStaleOnline(
        context: Context,
        lastFetchEpochMs: Long,
        minAgeMs: Long = 15L * 60L * 1000L
    ) {
        val now = System.currentTimeMillis()
        if (lastFetchEpochMs > 0L && now - lastFetchEpochMs < minAgeMs) return
        val constraints = Constraints.Builder()
            .setRequiredNetworkType(NetworkType.CONNECTED)
            .build()
        val request = OneTimeWorkRequestBuilder<JobMatchWorker>()
            .setConstraints(constraints)
            .setBackoffCriteria(BackoffPolicy.EXPONENTIAL, 5, TimeUnit.MINUTES)
            .build()
        WorkManager.getInstance(context).enqueueUniqueWork(
            CATCHUP_WORK_NAME,
            ExistingWorkPolicy.KEEP,
            request
        )
    }

    fun triggerOneTimeNow(context: Context) {
        val constraints = Constraints.Builder()
            .setRequiredNetworkType(NetworkType.CONNECTED)
            .build()
        val request = OneTimeWorkRequestBuilder<JobMatchWorker>()
            .setConstraints(constraints)
            .build()
        WorkManager.getInstance(context).enqueue(request)
    }
}
