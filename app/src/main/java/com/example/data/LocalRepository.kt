package com.example.data

import android.content.Context
import com.example.data.local.CertificationEntity
import com.example.data.local.JobApplicationEntity
import com.example.data.local.MatchedJobEntity
import com.example.data.local.TeflDao
import com.example.data.local.TeflDatabase
import com.example.data.local.UserProfileEntity
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.security.MessageDigest
import java.util.UUID

class LocalRepository(private val dao: TeflDao) {

    constructor(context: Context) : this(TeflDatabase.getInstance(context).teflDao())

    private fun safeDocId(raw: String): String {
        val digest = MessageDigest.getInstance("SHA-256")
            .digest(raw.toByteArray(Charsets.UTF_8))
        return "j_" + digest.joinToString("") { "%02x".format(it) }.take(28)
    }

    // --- USER PROFILE ---
    fun observeProfile(): Flow<UserProfile?> =
        dao.observeProfile().map { it?.toDomain() }

    suspend fun getProfileOnce(): Result<UserProfile?> = runCatching {
        dao.getProfileOnce()?.toDomain()
    }

    suspend fun upsertProfile(profile: UserProfile): Result<Unit> = runCatching {
        val normalized = profile.copy(
            fullName = profile.fullName.trim().ifBlank { "TEFL Educator" }.take(100),
            preferredRegions = profile.preferredRegions.map { it.trim() }.filter { it.isNotBlank() }.ifEmpty { listOf("Remote") },
            yearsExperience = profile.yearsExperience.coerceIn(0L, 60L),
            autoFetchHours = profile.autoFetchHours.coerceIn(1L, 168L),
            minMatchScore = profile.minMatchScore.coerceIn(0L, 100L)
        )
        dao.upsertProfile(UserProfileEntity.fromDomain(normalized))
    }

    // --- CERTIFICATIONS & DOCUMENT VAULT ---
    fun observeCertifications(): Flow<List<Certification>> =
        dao.observeCertifications().map { list -> list.map { it.toDomain() } }

    suspend fun getCertificationsOnce(): Result<List<Certification>> = runCatching {
        dao.getCertificationsOnce().map { it.toDomain() }
    }

    suspend fun saveCertification(cert: Certification): Result<Unit> = runCatching {
        val id = cert.id.ifBlank { UUID.randomUUID().toString() }
        dao.upsertCertification(CertificationEntity.fromDomain(cert, id))
    }

    suspend fun deleteCertification(certId: String): Result<Unit> = runCatching {
        dao.deleteCertificationById(certId)
    }

    // --- APPLICATIONS ---
    fun observeApplications(): Flow<List<JobApplication>> =
        dao.observeApplications().map { list -> list.map { it.toDomain() } }

    suspend fun getApplicationsOnce(): Result<List<JobApplication>> = runCatching {
        dao.getApplicationsOnce().map { it.toDomain() }
    }

    suspend fun saveApplication(app: JobApplication): Result<String> = runCatching {
        val id = app.id.ifBlank { UUID.randomUUID().toString() }
        dao.upsertApplication(JobApplicationEntity.fromDomain(app, id))
        id
    }

    suspend fun updateApplicationStatus(
        appId: String,
        status: ApplicationStatus,
        appliedDateLabel: String? = null
    ): Result<Unit> = runCatching {
        dao.updateApplicationStatus(
            id = appId,
            status = status.name,
            appliedDateLabel = appliedDateLabel?.takeIf { it.isNotBlank() },
            updatedAtMs = System.currentTimeMillis()
        )
    }

    suspend fun deleteApplication(appId: String): Result<Unit> = runCatching {
        dao.deleteApplicationById(appId)
    }

    // --- MATCHED JOBS ---
    fun observeMatchedJobs(): Flow<List<MatchedJob>> =
        dao.observeMatchedJobs().map { list ->
            list.map { it.toDomain() }
                .sortedWith(
                    compareByDescending<MatchedJob> { if (it.aiReviewed) it.aiPriorityRank else it.matchScore }
                        .thenByDescending { it.updatedAtMs }
                )
        }

    suspend fun getMatchedJobsOnce(): Result<List<MatchedJob>> = runCatching {
        dao.getMatchedJobsOnce().map { it.toDomain() }
    }

    suspend fun upsertFetchedJobs(fetched: List<MatchedJob>): Result<List<MatchedJob>> = runCatching {
        val existingByKey = dao.getMatchedJobsOnce().associateBy { it.externalKey }
        val newlyCreated = mutableListOf<MatchedJob>()

        for (job in fetched) {
            val docId = safeDocId(job.externalKey)
            val existing = existingByKey[job.externalKey]
            if (existing != null) {
                val updated = existing.copy(
                    title = job.title.take(180),
                    company = job.company.take(140),
                    location = job.location.take(140),
                    workMode = job.workMode,
                    salaryText = job.salaryText.take(100),
                    description = job.description.take(4000),
                    applyUrl = job.applyUrl.take(500),
                    source = job.source.take(80),
                    requiredCert = job.requiredCert.take(80),
                    matchScore = job.matchScore.coerceIn(0L, 100L),
                    matchReasonsCsv = job.matchReasons.joinToString("|||"),
                    publishedLabel = job.publishedLabel.take(60),
                    category = job.category,
                    updatedAtMs = System.currentTimeMillis()
                )
                dao.upsertMatchedJob(updated)
            } else {
                val entity = MatchedJobEntity.fromDomain(job, docId)
                dao.upsertMatchedJob(entity)
                newlyCreated.add(entity.toDomain())
            }
        }
        newlyCreated
    }

    suspend fun applyAiReviews(reviews: List<JobQuickReview>): Result<Unit> = runCatching {
        val now = System.currentTimeMillis()
        for (review in reviews) {
            dao.applyAiReview(
                externalKey = review.externalKey,
                verdict = review.verdict.name,
                summary = review.summary.trim().take(600),
                priorityRank = review.priorityRank.coerceIn(0, 100).toLong(),
                refinedMatchScore = review.refinedMatchScore?.coerceIn(0, 99)?.toLong(),
                updatedAtMs = now
            )
        }
    }

    suspend fun updateJobScores(jobs: List<MatchedJob>): Result<Unit> = runCatching {
        for (job in jobs) {
            if (job.id.isNotBlank()) {
                dao.upsertMatchedJob(MatchedJobEntity.fromDomain(job, job.id))
            }
        }
    }

    suspend fun markJobSeen(jobId: String): Result<Unit> = runCatching {
        dao.markJobSeen(jobId, System.currentTimeMillis())
    }

    suspend fun markJobApplied(jobId: String): Result<Unit> = runCatching {
        dao.markJobApplied(jobId, System.currentTimeMillis())
    }

    suspend fun countAllLocalItems(): Result<Int> = runCatching {
        val profileCount = if (dao.getProfileOnce() != null) 1 else 0
        profileCount +
            dao.getCertificationsOnce().size +
            dao.getApplicationsOnce().size +
            dao.getMatchedJobsOnce().size
    }

    suspend fun pruneNonEnglishJobs(isEnglishJob: (MatchedJob) -> Boolean): Result<Int> = runCatching {
        val all = dao.getMatchedJobsOnce()
        var removed = 0
        for (entity in all) {
            val domain = entity.toDomain()
            if (!domain.applied && !isEnglishJob(domain)) {
                dao.deleteMatchedJobById(entity.id)
                removed++
            }
        }
        removed
    }

    suspend fun clearAllLocalData(): Result<Unit> = runCatching {
        dao.clearCertifications()
        dao.clearApplications()
        dao.clearMatchedJobs()
        dao.clearProfiles()
    }
}
