package com.example.data

enum class TeflLevel(val label: String, val shortLabel: String, val rank: Int) {
    NONE("No TEFL Yet", "None", 0),
    TEFL_120("120-Hour TEFL", "120h TEFL", 1),
    TEFL_150("150-Hour TEFL", "150h TEFL", 2),
    LEVEL_5_168("Level 5 TEFL (168h)", "Level 5", 3),
    TESOL("TESOL Certified", "TESOL", 3),
    CELTA("Cambridge CELTA", "CELTA", 4),
    DELTA("Cambridge DELTA", "DELTA", 5);

    companion object {
        fun fromRaw(raw: String?): TeflLevel =
            entries.firstOrNull { it.name == raw } ?: TEFL_120
    }
}

enum class WorkMode(val label: String) {
    ALL("All"),
    REMOTE("Remote"),
    ABROAD("Abroad"),
    HYBRID("Hybrid");

    companion object {
        fun fromRaw(raw: String?): WorkMode =
            entries.firstOrNull { it.name == raw } ?: REMOTE
    }
}

enum class CertCategory(val label: String) {
    TEFL("TEFL"),
    TESOL("TESOL"),
    CELTA("CELTA"),
    DEGREE("Degree"),
    TEACHING_LICENSE("License"),
    BACKGROUND_CHECK("Background Check"),
    PASSPORT("Passport"),
    CV("CV / Resume"),
    OTHER("Other");

    companion object {
        fun fromRaw(raw: String?): CertCategory =
            entries.firstOrNull { it.name == raw } ?: OTHER
    }
}

enum class ApplicationStatus(val label: String, val stepOrder: Int) {
    SAVED("Saved", 0),
    DRAFTING("Drafting", 1),
    APPLIED("Applied", 2),
    INTERVIEW("Interview", 3),
    OFFER("Offer", 4),
    REJECTED("Rejected", 5),
    WITHDRAWN("Withdrawn", 6);

    companion object {
        fun fromRaw(raw: String?): ApplicationStatus =
            entries.firstOrNull { it.name == raw } ?: SAVED
    }
}

enum class AiVerdict(val label: String) {
    STRONG_FIT("Strong Fit"),
    GOOD_FIT("Good Fit"),
    STRETCH("Stretch"),
    SKIP("Skip");

    companion object {
        fun fromRaw(raw: String?): AiVerdict? =
            entries.firstOrNull { it.name == raw }
    }
}

enum class OpportunityCategory(val label: String) {
    TEACHING("Teaching"),
    CALL_CENTER("Call Center"),
    HR("HR"),
    SCHOLARSHIP("MS Scholarship");

    companion object {
        fun fromRaw(raw: String?): OpportunityCategory =
            entries.firstOrNull { it.name == raw } ?: TEACHING
    }
}

data class UserProfile(
    val id: String = "local_user",
    val userId: String = "local_user",
    val fullName: String = "Rida Qureshi",
    val email: String = "motivationxyrik@gmail.com",
    val currentLocation: String = "Abbottabad, Pakistan",
    val passportCountry: String = "Pakistan",
    val preferredRegions: List<String> = listOf("China", "UAE", "South Korea", "Pakistan", "UK", "Remote"),
    val preferredMode: String = WorkMode.ALL.name,
    val teflLevel: String = TeflLevel.TEFL_120.name,
    val hasDegree: Boolean = true,
    val yearsExperience: Long = 2L,
    val cvSummaryText: String = "",
    val cvFileName: String = "",
    val alertsEnabled: Boolean = true,
    val aiJobManagerEnabled: Boolean = true,
    val autoReviewEnabled: Boolean = true,
    val dailyAutoPrepEnabled: Boolean = true,
    val autoFetchHours: Long = 24L,
    val minMatchScore: Long = 55L,
    val createdAtMs: Long = 0L,
    val updatedAtMs: Long = 0L
)

data class Certification(
    val id: String = "",
    val userId: String = "local_user",
    val title: String = "",
    val issuer: String = "",
    val category: String = CertCategory.TEFL.name,
    val credentialId: String = "",
    val hoursCompleted: Long = 120L,
    val issueDate: String = "",
    val expiryDate: String = "",
    val documentFileName: String = "",
    val documentMimeType: String = "",
    val documentSizeBytes: Long = 0L,
    val localDocumentPath: String = "",
    val notes: String = "",
    val verified: Boolean = false,
    val createdAtMs: Long = 0L,
    val updatedAtMs: Long = 0L
)

data class JobApplication(
    val id: String = "",
    val userId: String = "local_user",
    val externalJobKey: String = "",
    val jobTitle: String = "",
    val schoolName: String = "",
    val location: String = "",
    val workMode: String = WorkMode.REMOTE.name,
    val salaryText: String = "",
    val applyUrl: String = "",
    val source: String = "",
    val requiredCert: String = "",
    val matchScore: Long = 0L,
    val status: String = ApplicationStatus.SAVED.name,
    val coverLetter: String = "",
    val tailoredPitch: String = "",
    val notes: String = "",
    val appliedDateLabel: String = "",
    val category: String = OpportunityCategory.TEACHING.name,
    val createdAtMs: Long = 0L,
    val updatedAtMs: Long = 0L
)

data class MatchedJob(
    val id: String = "",
    val userId: String = "local_user",
    val externalKey: String = "",
    val title: String = "",
    val company: String = "",
    val location: String = "",
    val workMode: String = WorkMode.REMOTE.name,
    val salaryText: String = "",
    val description: String = "",
    val applyUrl: String = "",
    val source: String = "",
    val requiredCert: String = "",
    val matchScore: Long = 0L,
    val matchReasons: List<String> = emptyList(),
    val seen: Boolean = false,
    val applied: Boolean = false,
    val aiReviewed: Boolean = false,
    val aiVerdict: String = "",
    val aiReviewSummary: String = "",
    val aiPriorityRank: Long = 0L,
    val publishedLabel: String = "",
    val category: String = OpportunityCategory.TEACHING.name,
    val createdAtMs: Long = 0L,
    val updatedAtMs: Long = 0L
)

data class AiApplicationPacket(
    val coverLetter: String,
    val tailoredPitch: String,
    val fitSummary: String,
    val readinessScore: Int,
    val matchedStrengths: List<String>,
    val missingGaps: List<String>
)

data class JobQuickReview(
    val externalKey: String,
    val verdict: AiVerdict,
    val priorityRank: Int,
    val summary: String,
    val refinedMatchScore: Int? = null
)

data class ExtractedCertItem(
    val title: String,
    val issuer: String,
    val category: CertCategory
)

data class CvAnalysisResult(
    val fullName: String,
    val headline: String,
    val currentLocation: String,
    val summaryText: String,
    val yearsExperience: Long,
    val hasDegree: Boolean,
    val teflLevel: TeflLevel,
    val skills: List<String>,
    val certifications: List<ExtractedCertItem>,
    val preferredRegions: List<String>,
    val searchKeywords: List<String>
)

data class ChatMessage(
    val id: String,
    val isUser: Boolean,
    val text: String,
    val isStreaming: Boolean = false
)
