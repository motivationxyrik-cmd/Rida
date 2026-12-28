package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface TeflDao {
    // --- Profile ---
    @Query("SELECT * FROM user_profile WHERE id = 'local_user' LIMIT 1")
    fun observeProfile(): Flow<UserProfileEntity?>

    @Query("SELECT * FROM user_profile WHERE id = 'local_user' LIMIT 1")
    suspend fun getProfileOnce(): UserProfileEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertProfile(profile: UserProfileEntity)

    @Query("DELETE FROM user_profile")
    suspend fun clearProfiles()

    // --- Certifications ---
    @Query("SELECT * FROM certifications ORDER BY createdAtMs DESC")
    fun observeCertifications(): Flow<List<CertificationEntity>>

    @Query("SELECT * FROM certifications ORDER BY createdAtMs DESC")
    suspend fun getCertificationsOnce(): List<CertificationEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertCertification(cert: CertificationEntity)

    @Query("DELETE FROM certifications WHERE id = :id")
    suspend fun deleteCertificationById(id: String)

    @Query("DELETE FROM certifications")
    suspend fun clearCertifications()

    // --- Applications ---
    @Query("SELECT * FROM applications ORDER BY updatedAtMs DESC, createdAtMs DESC")
    fun observeApplications(): Flow<List<JobApplicationEntity>>

    @Query("SELECT * FROM applications ORDER BY updatedAtMs DESC, createdAtMs DESC")
    suspend fun getApplicationsOnce(): List<JobApplicationEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertApplication(app: JobApplicationEntity)

    @Query("UPDATE applications SET status = :status, appliedDateLabel = COALESCE(:appliedDateLabel, appliedDateLabel), updatedAtMs = :updatedAtMs WHERE id = :id")
    suspend fun updateApplicationStatus(id: String, status: String, appliedDateLabel: String?, updatedAtMs: Long)

    @Query("DELETE FROM applications WHERE id = :id")
    suspend fun deleteApplicationById(id: String)

    @Query("DELETE FROM applications")
    suspend fun clearApplications()

    // --- Matched Jobs ---
    @Query("SELECT * FROM matched_jobs")
    fun observeMatchedJobs(): Flow<List<MatchedJobEntity>>

    @Query("SELECT * FROM matched_jobs")
    suspend fun getMatchedJobsOnce(): List<MatchedJobEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertMatchedJob(job: MatchedJobEntity)

    @Query("UPDATE matched_jobs SET seen = 1, updatedAtMs = :updatedAtMs WHERE id = :id")
    suspend fun markJobSeen(id: String, updatedAtMs: Long)

    @Query("UPDATE matched_jobs SET seen = 1, applied = 1, updatedAtMs = :updatedAtMs WHERE id = :id")
    suspend fun markJobApplied(id: String, updatedAtMs: Long)

    @Query("UPDATE matched_jobs SET aiReviewed = 1, aiVerdict = :verdict, aiReviewSummary = :summary, aiPriorityRank = :priorityRank, matchScore = COALESCE(:refinedMatchScore, matchScore), updatedAtMs = :updatedAtMs WHERE externalKey = :externalKey")
    suspend fun applyAiReview(externalKey: String, verdict: String, summary: String, priorityRank: Long, refinedMatchScore: Long?, updatedAtMs: Long)

    @Query("DELETE FROM matched_jobs WHERE id = :id")
    suspend fun deleteMatchedJobById(id: String)

    @Query("DELETE FROM matched_jobs")
    suspend fun clearMatchedJobs()
}
