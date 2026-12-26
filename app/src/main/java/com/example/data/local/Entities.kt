package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.example.data.Certification
import com.example.data.JobApplication
import com.example.data.MatchedJob
import com.example.data.UserProfile

private const val LIST_SEP = "|||"

@Entity(tableName = "user_profile")
data class UserProfileEntity(
    @PrimaryKey val id: String = "local_user",
    val fullName: String,
    val email: String,
    val currentLocation: String,
    val passportCountry: String,
    val preferredRegionsCsv: String,
    val preferredMode: String,
    val teflLevel: String,
    val hasDegree: Boolean,
    val yearsExperience: Long,
    val cvSummaryText: String,
    val cvFileName: String,
    val alertsEnabled: Boolean,
    val aiJobManagerEnabled: Boolean,
    val autoReviewEnabled: Boolean,
    val dailyAutoPrepEnabled: Boolean = true,
    val autoFetchHours: Long,
    val minMatchScore: Long,
    val createdAtMs: Long,
    val updatedAtMs: Long
) {
    fun toDomain() = UserProfile(
        id = id,
        userId = id,
        fullName = fullName,
        email = email,
        currentLocation = currentLocation,
        passportCountry = passportCountry,
        preferredRegions = preferredRegionsCsv.split(LIST_SEP).filter { it.isNotBlank() },
        preferredMode = preferredMode,
        teflLevel = teflLevel,
        hasDegree = hasDegree,
        yearsExperience = yearsExperience,
        cvSummaryText = cvSummaryText,
        cvFileName = cvFileName,
        alertsEnabled = alertsEnabled,
        aiJobManagerEnabled = aiJobManagerEnabled,
        autoReviewEnabled = autoReviewEnabled,
        dailyAutoPrepEnabled = dailyAutoPrepEnabled,
        autoFetchHours = autoFetchHours,
        minMatchScore = minMatchScore,
        createdAtMs = createdAtMs,
        updatedAtMs = updatedAtMs
    )

    companion object {
        fun fromDomain(p: UserProfile) = UserProfileEntity(
            id = "local_user",
            fullName = p.fullName,
            email = p.email,
            currentLocation = p.currentLocation,
            passportCountry = p.passportCountry,
            preferredRegionsCsv = p.preferredRegions.joinToString(LIST_SEP),
            preferredMode = p.preferredMode,
            teflLevel = p.teflLevel,
            hasDegree = p.hasDegree,
            yearsExperience = p.yearsExperience,
            cvSummaryText = p.cvSummaryText,
            cvFileName = p.cvFileName,
            alertsEnabled = p.alertsEnabled,
            aiJobManagerEnabled = p.aiJobManagerEnabled,
            autoReviewEnabled = p.autoReviewEnabled,
            dailyAutoPrepEnabled = p.dailyAutoPrepEnabled,
            autoFetchHours = p.autoFetchHours,
            minMatchScore = p.minMatchScore,
            createdAtMs = if (p.createdAtMs > 0L) p.createdAtMs else System.currentTimeMillis(),
            updatedAtMs = System.currentTimeMillis()
        )
    }
}

@Entity(tableName = "certifications")
data class CertificationEntity(
    @PrimaryKey val id: String,
    val title: String,
    val issuer: String,
    val category: String,
    val credentialId: String,
    val hoursCompleted: Long,
    val issueDate: String,
    val expiryDate: String,
    val documentFileName: String,
    val documentMimeType: String,
    val documentSizeBytes: Long,
    val localDocumentPath: String,
    val notes: String,
    val verified: Boolean,
    val createdAtMs: Long,
    val updatedAtMs: Long
) {
    fun toDomain() = Certification(
        id = id,
        userId = "local_user",
        title = title,
        issuer = issuer,
        category = category,
        credentialId = credentialId,
        hoursCompleted = hoursCompleted,
        issueDate = issueDate,
        expiryDate = expiryDate,
        documentFileName = documentFileName,
        documentMimeType = documentMimeType,
        documentSizeBytes = documentSizeBytes,
        localDocumentPath = localDocumentPath,
        notes = notes,
        verified = verified,
        createdAtMs = createdAtMs,
        updatedAtMs = updatedAtMs
    )

    companion object {
        fun fromDomain(c: Certification, assignedId: String) = CertificationEntity(
            id = assignedId,
            title = c.title,
            issuer = c.issuer,
            category = c.category,
            credentialId = c.credentialId,
            hoursCompleted = c.hoursCompleted,
            issueDate = c.issueDate,
            expiryDate = c.expiryDate,
            documentFileName = c.documentFileName,
            documentMimeType = c.documentMimeType,
            documentSizeBytes = c.documentSizeBytes,
            localDocumentPath = c.localDocumentPath,
            notes = c.notes,
            verified = c.verified,
            createdAtMs = if (c.createdAtMs > 0L) c.createdAtMs else System.currentTimeMillis(),
            updatedAtMs = System.currentTimeMillis()
        )
    }
}

@Entity(tableName = "applications")
data class JobApplicationEntity(
    @PrimaryKey val id: String,
    val externalJobKey: String,
    val jobTitle: String,
    val schoolName: String,
    val location: String,
    val workMode: String,
    val salaryText: String,
    val applyUrl: String,
    val source: String,
    val requiredCert: String,
    val matchScore: Long,
    val status: String,
    val coverLetter: String,
    val tailoredPitch: String,
    val notes: String,
    val appliedDateLabel: String,
    val category: String = "TEACHING",
    val createdAtMs: Long,
    val updatedAtMs: Long
) {
    fun toDomain() = JobApplication(
        id = id,
        userId = "local_user",
        externalJobKey = externalJobKey,
        jobTitle = jobTitle,
        schoolName = schoolName,
        location = location,
        workMode = workMode,
        salaryText = salaryText,
        applyUrl = applyUrl,
        source = source,
        requiredCert = requiredCert,
        matchScore = matchScore,
        status = status,
        coverLetter = coverLetter,
        tailoredPitch = tailoredPitch,
        notes = notes,
        appliedDateLabel = appliedDateLabel,
        category = category,
        createdAtMs = createdAtMs,
        updatedAtMs = updatedAtMs
    )

    companion object {
        fun fromDomain(a: JobApplication, assignedId: String) = JobApplicationEntity(
            id = assignedId,
            externalJobKey = a.externalJobKey,
            jobTitle = a.jobTitle,
            schoolName = a.schoolName,
            location = a.location,
            workMode = a.workMode,
            salaryText = a.salaryText,
            applyUrl = a.applyUrl,
            source = a.source,
            requiredCert = a.requiredCert,
            matchScore = a.matchScore,
            status = a.status,
            coverLetter = a.coverLetter,
            tailoredPitch = a.tailoredPitch,
            notes = a.notes,
            appliedDateLabel = a.appliedDateLabel,
            category = a.category,
            createdAtMs = if (a.createdAtMs > 0L) a.createdAtMs else System.currentTimeMillis(),
            updatedAtMs = System.currentTimeMillis()
        )
    }
}

@Entity(tableName = "matched_jobs")
data class MatchedJobEntity(
    @PrimaryKey val id: String,
    val externalKey: String,
    val title: String,
    val company: String,
    val location: String,
    val workMode: String,
    val salaryText: String,
    val description: String,
    val applyUrl: String,
    val source: String,
    val requiredCert: String,
    val matchScore: Long,
    val matchReasonsCsv: String,
    val seen: Boolean,
    val applied: Boolean,
    val aiReviewed: Boolean,
    val aiVerdict: String,
    val aiReviewSummary: String,
    val aiPriorityRank: Long,
    val publishedLabel: String,
    val category: String = "TEACHING",
    val createdAtMs: Long,
    val updatedAtMs: Long
) {
    fun toDomain() = MatchedJob(
        id = id,
        userId = "local_user",
        externalKey = externalKey,
        title = title,
        company = company,
        location = location,
        workMode = workMode,
        salaryText = salaryText,
        description = description,
        applyUrl = applyUrl,
        source = source,
        requiredCert = requiredCert,
        matchScore = matchScore,
        matchReasons = matchReasonsCsv.split(LIST_SEP).filter { it.isNotBlank() },
        seen = seen,
        applied = applied,
        aiReviewed = aiReviewed,
        aiVerdict = aiVerdict,
        aiReviewSummary = aiReviewSummary,
        aiPriorityRank = aiPriorityRank,
        publishedLabel = publishedLabel,
        category = category,
        createdAtMs = createdAtMs,
        updatedAtMs = updatedAtMs
    )

    companion object {
        fun fromDomain(j: MatchedJob, assignedId: String) = MatchedJobEntity(
            id = assignedId,
            externalKey = j.externalKey,
            title = j.title,
            company = j.company,
            location = j.location,
            workMode = j.workMode,
            salaryText = j.salaryText,
            description = j.description,
            applyUrl = j.applyUrl,
            source = j.source,
            requiredCert = j.requiredCert,
            matchScore = j.matchScore,
            matchReasonsCsv = j.matchReasons.joinToString(LIST_SEP),
            seen = j.seen,
            applied = j.applied,
            aiReviewed = j.aiReviewed,
            aiVerdict = j.aiVerdict,
            aiReviewSummary = j.aiReviewSummary,
            aiPriorityRank = j.aiPriorityRank,
            publishedLabel = j.publishedLabel,
            category = j.category,
            createdAtMs = if (j.createdAtMs > 0L) j.createdAtMs else System.currentTimeMillis(),
            updatedAtMs = System.currentTimeMillis()
        )
    }
}
