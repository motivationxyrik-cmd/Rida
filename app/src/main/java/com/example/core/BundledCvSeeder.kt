package com.example.core

import android.content.Context
import android.util.Log
import com.example.data.CertCategory
import com.example.data.Certification
import com.example.data.FirestoreRepository
import com.example.data.TeflLevel
import com.example.data.UserProfile
import java.io.File
import java.io.FileOutputStream

object BundledCvSeeder {
    private const val TAG = "BundledCvSeeder"
    private const val OWNER_EMAIL = "motivationxyrik@gmail.com"
    const val OWNER_DISPLAY_NAME = "Rida Qureshi"
    private const val ASSET_PATH = "cv/CV_Rida_Qureshi.pdf"
    private const val TARGET_FILE_NAME = "CV_Rida_Qureshi.pdf"
    const val DISPLAY_FILE_NAME = "CV - Rida Qureshi.pdf"

    fun resolveDisplayName(rawName: String, email: String): String {
        val trimmed = rawName.trim()
        val isLegacyOwnerName = email.equals(OWNER_EMAIL, ignoreCase = true) &&
            (trimmed.isBlank() ||
                trimmed.equals("TEFL Educator", ignoreCase = true) ||
                trimmed.equals("Motivation Xyrik", ignoreCase = true))
        return if (isLegacyOwnerName) OWNER_DISPLAY_NAME else trimmed.ifBlank { "TEFL Educator" }
    }

    val RIDA_CV_SUMMARY: String = """
        Rida Qureshi — English Educator (HSSC & IGCSE)
        Location: Abbottabad 22010, Pakistan | Email: motivationxyrik@gmail.com | Phone: +92 343 1123794

        Summary:
        Dedicated and versatile Educator with a strong background in both national and international curricula. Expertise in HSSC and IGCSE instruction, specializing in student-centered learning, English proficiency, and differentiated instruction to drive academic excellence.

        Professional Experience:
        - HSSC Teacher, Roots Millennium Pine Campus: Delivered comprehensive lectures for HSSC students focusing on board examination standards and academic mastery; developed specialized lesson plans; conducted regular assessments with detailed feedback.
        - IGCSE Teacher, Roots Millennium Pine Campus: Taught Cambridge-aligned IGCSE curriculum emphasizing critical thinking, analysis, multisensory learning, phonetic reinforcement, and debate-style interaction.
        - Teacher / Lecturer, Abbottabad (Dec 2017 – Dec 2019): Revised course content for student-centered discussions; increased ESL reading levels using online word games and tailored instruction; used Zoom and Jamboard for virtual learning.

        Core Skills:
        Curricula: HSSC, IGCSE, Elementary & Adult Education.
        Specialties: ESL, Differentiated Instruction, Lesson Planning.
        Administration: Student Records Management, Coordinator, Stage Secretary.
        Tools: MS Word, Excel, PowerPoint, Google Docs, Zoom, Jamboard.

        Education:
        - Govt. Postgraduate College No.1, Abbottabad
        - Govt. Girls' Comprehensive H.S School, Abbottabad
        - Matric (Science), Pakistan Navy Model School, Islamabad

        Key Certifications (2026):
        TEFL (Teacher Record); British Council (Including Learners' Languages, Classroom Research, English Teaching: Building Understanding Through Dialogue, Teaching English Training Course, Focus on Professional Development, Digital Competences for Teaching English); Cambridge (Integrating Learning and Assessment); Vrije Universiteit Amsterdam (English Pronunciation in a Global World); Univ. of Groningen (Critical Language Awareness in Action); McGraw Hill & Univ. of Nottingham (Classroom Oracy in Action); Univ. of Padova & Univ. of Georgia (Innovative Teaching: Engaging Adult Learners); Saylor.org (Professional Writing, General Knowledge for Teachers - Language Skills, Leadership and Teams); HP LIFE, Forage, Coursera, Microsoft, EY, Open University, 1 Million Prompters.

        Honors: Experience Certificate (2019-12), Certificates of Merit (2015, 2018, 2019), Certificate of Participation (2016), Faculty Representative for student-led Mock Trial club.
    """.trimIndent()

    private data class SeedCert(
        val title: String,
        val issuer: String,
        val category: CertCategory,
        val hours: Long = 0L,
        val issueDate: String = "2026"
    )

    private val SEED_CERTS = listOf(
        SeedCert("TEFL Certificate", "Teacher Record", CertCategory.TEFL, hours = 120L, issueDate = "2026"),
        SeedCert("Including Learners' Languages", "British Council", CertCategory.OTHER, issueDate = "2026"),
        SeedCert("English Pronunciation in a Global World", "Vrije Universiteit Amsterdam (FutureLearn)", CertCategory.OTHER, issueDate = "2026"),
        SeedCert("Integrating Learning and Assessment", "Cambridge", CertCategory.OTHER, issueDate = "2026"),
        SeedCert("Teaching English Training Course", "British Council", CertCategory.OTHER, issueDate = "2026"),
        SeedCert("Digital Competences for Teaching English", "British Council", CertCategory.OTHER, issueDate = "2026"),
        SeedCert("Classroom Research", "British Council", CertCategory.OTHER, issueDate = "2026"),
        SeedCert("English Teaching: Building Understanding Through Dialogue", "British Council", CertCategory.OTHER, issueDate = "2026"),
        SeedCert("Focus on Professional Development", "British Council", CertCategory.OTHER, issueDate = "2026"),
        SeedCert("Classroom Oracy in Action", "McGraw Hill & Univ. of Nottingham", CertCategory.OTHER, issueDate = "2026"),
        SeedCert("Critical Language Awareness in Action", "University of Groningen (FutureLearn)", CertCategory.OTHER, issueDate = "2026"),
        SeedCert("Innovative Teaching: Engaging Adult Learners", "Univ. of Padova & Univ. of Georgia", CertCategory.OTHER, issueDate = "2026"),
        SeedCert("General Knowledge for Teachers - Language Skills", "Saylor.org University", CertCategory.OTHER, issueDate = "2026"),
        SeedCert("Professional Writing: Evaluating Sources & References", "Saylor.org University", CertCategory.OTHER, issueDate = "2026")
    )

    suspend fun ensureBundledCvImported(
        context: Context,
        repository: FirestoreRepository,
        userId: String,
        userEmail: String,
        currentProfile: UserProfile,
        existingCerts: List<Certification>
    ): Boolean {
        val matchesOwner = userEmail.equals(OWNER_EMAIL, ignoreCase = true) ||
            currentProfile.email.equals(OWNER_EMAIL, ignoreCase = true)
        if (!matchesOwner) return false

        val vaultFile = copyAssetToVault(context) ?: return false
        val fileSize = vaultFile.length().coerceAtLeast(1L)
        var changed = false

        // Update profile when CV fields are empty or display name still reflects the old Google account name.
        val resolvedName = resolveDisplayName(currentProfile.fullName, OWNER_EMAIL)
        val needsProfileUpdate = currentProfile.fullName != resolvedName ||
            currentProfile.cvFileName.isBlank() ||
            currentProfile.cvSummaryText.isBlank()
        if (needsProfileUpdate) {
            val updated = currentProfile.copy(
                fullName = resolvedName,
                email = currentProfile.email.ifBlank { OWNER_EMAIL },
                currentLocation = currentProfile.currentLocation.ifBlank { "Abbottabad, Pakistan" },
                passportCountry = currentProfile.passportCountry.ifBlank { "Pakistan" },
                teflLevel = if (currentProfile.teflLevel == TeflLevel.NONE.name) TeflLevel.TEFL_120.name else currentProfile.teflLevel,
                yearsExperience = if (currentProfile.yearsExperience < 2L) 2L else currentProfile.yearsExperience,
                cvFileName = currentProfile.cvFileName.ifBlank { DISPLAY_FILE_NAME },
                cvSummaryText = currentProfile.cvSummaryText.ifBlank { RIDA_CV_SUMMARY }
            )
            repository.upsertProfile(userId, updated)
            changed = true
        }

        val existingTitles = existingCerts.map { it.title.trim().lowercase() }.toSet()

        // Ensure the CV PDF entry exists in the Vault list.
        val hasCvDoc = existingCerts.any {
            it.category == CertCategory.CV.name &&
                (it.documentFileName.equals(DISPLAY_FILE_NAME, ignoreCase = true) ||
                    it.localDocumentPath == vaultFile.absolutePath)
        }
        if (!hasCvDoc) {
            repository.saveCertification(
                userId,
                Certification(
                    title = "CV / Resume — Rida Qureshi",
                    issuer = "English Educator (HSSC & IGCSE)",
                    category = CertCategory.CV.name,
                    hoursCompleted = 0L,
                    issueDate = "2026",
                    documentFileName = DISPLAY_FILE_NAME,
                    documentMimeType = "application/pdf",
                    documentSizeBytes = fileSize,
                    localDocumentPath = vaultFile.absolutePath,
                    notes = "Uploaded CV synced with AI Assistant and AI Job Manager.",
                    verified = true
                )
            )
            changed = true
        }

        // Seed key teaching & TEFL certifications if missing.
        for (seed in SEED_CERTS) {
            if (seed.title.lowercase() !in existingTitles) {
                repository.saveCertification(
                    userId,
                    Certification(
                        title = seed.title,
                        issuer = seed.issuer,
                        category = seed.category.name,
                        hoursCompleted = seed.hours,
                        issueDate = seed.issueDate,
                        notes = "Imported from Rida Qureshi CV (2026).",
                        verified = true
                    )
                )
                changed = true
            }
        }
        return changed
    }

    private fun copyAssetToVault(context: Context): File? = runCatching {
        val vaultDir = File(context.filesDir, "vault").apply { mkdirs() }
        val target = File(vaultDir, TARGET_FILE_NAME)
        if (!target.exists() || target.length() == 0L) {
            context.assets.open(ASSET_PATH).use { input ->
                FileOutputStream(target).use { output ->
                    input.copyTo(output)
                }
            }
        }
        target
    }.onFailure { err ->
        Log.e(TAG, "Failed copying bundled CV asset", err)
    }.getOrNull()
}
