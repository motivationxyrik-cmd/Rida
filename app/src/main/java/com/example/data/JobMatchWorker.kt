package com.example.data

import android.content.Context
import android.util.Log
import androidx.work.Constraints
import androidx.work.CoroutineWorker
import androidx.work.ExistingPeriodicWorkPolicy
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

        prefsStore.recordFetch(System.currentTimeMillis(), reviewedCount)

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
                    aiVerdictLabel = topVerdictLabel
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

    fun schedulePeriodic(context: Context, intervalHours: Long, enabled: Boolean) {
        val wm = WorkManager.getInstance(context)
        if (!enabled) {
            wm.cancelUniqueWork(PERIODIC_WORK_NAME)
            return
        }
        val clamped = intervalHours.coerceIn(1L, 24L)
        val constraints = Constraints.Builder()
            .setRequiredNetworkType(NetworkType.CONNECTED)
            .build()
        val request = PeriodicWorkRequestBuilder<JobMatchWorker>(clamped, TimeUnit.HOURS)
            .setConstraints(constraints)
            .build()
        wm.enqueueUniquePeriodicWork(
            PERIODIC_WORK_NAME,
            ExistingPeriodicWorkPolicy.UPDATE,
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
