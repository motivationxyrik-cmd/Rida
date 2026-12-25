package com.example.data

import android.text.Html
import android.util.Log
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONObject
import java.util.concurrent.TimeUnit

data class FetchJobsResult(
    val jobs: List<MatchedJob>,
    val sourcesQueried: Int,
    val sourcesSucceeded: Int,
    val errorSummary: String? = null
)

object JobFeedService {
    private const val TAG = "JobFeedService"

    private val client by lazy {
        OkHttpClient.Builder()
            .connectTimeout(15, TimeUnit.SECONDS)
            .readTimeout(20, TimeUnit.SECONDS)
            .build()
    }

    private val teachingKeywords = listOf(
        "tefl", "tesol", "celta", "esl", "efl", "english", "teacher", "tutor",
        "instructor", "educator", "teaching", "language", "curriculum", "ielts",
        "toefl", "classroom", "school", "academy", "coach", "trainer", "education"
    )

    suspend fun fetchMatchedJobs(
        profile: UserProfile,
        certifications: List<Certification>
    ): FetchJobsResult = withContext(Dispatchers.IO) {
        val rawJobs = mutableListOf<RawJob>()
        val errors = mutableListOf<String>()
        var succeeded = 0
        val endpoints = listOf(
            "Remotive" to { fetchFromRemotive("english teacher") },
            "RemotiveTutor" to { fetchFromRemotive("tutor") },
            "Jobicy" to { fetchFromJobicy() },
            "Arbeitnow" to { fetchFromArbeitnow() }
        )

        for ((name, fetcher) in endpoints) {
            try {
                val batch = fetcher()
                rawJobs.addAll(batch)
                succeeded++
            } catch (e: Exception) {
                Log.w(TAG, "Source $name failed: ${e.message}")
                errors.add("$name: ${e.localizedMessage ?: "unreachable"}")
            }
        }

        val unique = rawJobs.distinctBy { it.externalKey }
        val scored = unique
            .map { scoreJob(it, profile, certifications) }
            .filter { it.matchScore >= 35L }
            .sortedByDescending { it.matchScore }
            .take(35)

        FetchJobsResult(
            jobs = scored,
            sourcesQueried = endpoints.size,
            sourcesSucceeded = succeeded,
            errorSummary = if (succeeded == 0) errors.joinToString("; ") else null
        )
    }

    private data class RawJob(
        val externalKey: String,
        val title: String,
        val company: String,
        val location: String,
        val workMode: WorkMode,
        val salaryText: String,
        val description: String,
        val applyUrl: String,
        val source: String,
        val publishedLabel: String
    )

    private fun httpGet(url: String): String {
        val req = Request.Builder()
            .url(url)
            .header("User-Agent", "TEFLPath-Android/1.0")
            .header("Accept", "application/json")
            .build()
        client.newCall(req).execute().use { resp ->
            if (!resp.isSuccessful) error("HTTP ${resp.code}")
            return resp.body?.string().orEmpty()
        }
    }

    private fun stripHtml(raw: String): String {
        val decoded = Html.fromHtml(raw, Html.FROM_HTML_MODE_LEGACY).toString()
        return decoded.replace(Regex("\\s+"), " ").trim().take(3600)
    }

    private fun fetchFromRemotive(query: String): List<RawJob> {
        val encoded = java.net.URLEncoder.encode(query, "UTF-8")
        val body = httpGet("https://remotive.com/api/remote-jobs?search=$encoded&limit=20")
        val root = JSONObject(body)
        val arr = root.optJSONArray("jobs") ?: return emptyList()
        val list = mutableListOf<RawJob>()
        for (i in 0 until arr.length()) {
            val obj = arr.optJSONObject(i) ?: continue
            val id = obj.optString("id").ifBlank { obj.optString("url") }
            val title = obj.optString("title").trim()
            if (title.isBlank()) continue
            val desc = stripHtml(obj.optString("description"))
            if (!isTeachingRelevant(title, desc)) continue
            list.add(
                RawJob(
                    externalKey = "remotive_$id",
                    title = title,
                    company = obj.optString("company_name").ifBlank { "Education Employer" },
                    location = obj.optString("candidate_required_location").ifBlank { "Remote Worldwide" },
                    workMode = WorkMode.REMOTE,
                    salaryText = obj.optString("salary").trim(),
                    description = desc,
                    applyUrl = obj.optString("url").trim(),
                    source = "Remotive",
                    publishedLabel = obj.optString("publication_date").take(10)
                )
            )
        }
        return list
    }

    private fun fetchFromJobicy(): List<RawJob> {
        val body = httpGet("https://jobicy.com/api/v2/remote-jobs?count=25&tag=teacher")
        val root = JSONObject(body)
        val arr = root.optJSONArray("jobs") ?: return emptyList()
        val list = mutableListOf<RawJob>()
        for (i in 0 until arr.length()) {
            val obj = arr.optJSONObject(i) ?: continue
            val id = obj.optString("id").ifBlank { obj.optString("url") }
            val title = obj.optString("jobTitle").trim()
            if (title.isBlank()) continue
            val desc = stripHtml(obj.optString("jobDescription").ifBlank { obj.optString("jobExcerpt") })
            if (!isTeachingRelevant(title, desc)) continue
            val minSal = obj.optString("annualSalaryMin")
            val maxSal = obj.optString("annualSalaryMax")
            val currency = obj.optString("salaryCurrency")
            val salary = if (minSal.isNotBlank() && maxSal.isNotBlank()) {
                "$currency $minSal–$maxSal"
            } else ""
            list.add(
                RawJob(
                    externalKey = "jobicy_$id",
                    title = title,
                    company = obj.optString("companyName").ifBlank { "Global Academy" },
                    location = obj.optString("jobGeo").ifBlank { "Remote" },
                    workMode = WorkMode.REMOTE,
                    salaryText = salary,
                    description = desc,
                    applyUrl = obj.optString("url").trim(),
                    source = "Jobicy",
                    publishedLabel = obj.optString("pubDate").take(10)
                )
            )
        }
        return list
    }

    private fun fetchFromArbeitnow(): List<RawJob> {
        val body = httpGet("https://www.arbeitnow.com/api/job-board-api")
        val root = JSONObject(body)
        val arr = root.optJSONArray("data") ?: return emptyList()
        val list = mutableListOf<RawJob>()
        for (i in 0 until arr.length()) {
            val obj = arr.optJSONObject(i) ?: continue
            val slug = obj.optString("slug").ifBlank { obj.optString("url") }
            val title = obj.optString("title").trim()
            if (title.isBlank()) continue
            val desc = stripHtml(obj.optString("description"))
            if (!isTeachingRelevant(title, desc)) continue
            val isRemote = obj.optBoolean("remote", false)
            list.add(
                RawJob(
                    externalKey = "arbeitnow_$slug",
                    title = title,
                    company = obj.optString("company_name").ifBlank { "School / Institute" },
                    location = obj.optString("location").ifBlank { if (isRemote) "Remote" else "International" },
                    workMode = if (isRemote) WorkMode.REMOTE else WorkMode.ABROAD,
                    salaryText = "",
                    description = desc,
                    applyUrl = obj.optString("url").trim(),
                    source = "Arbeitnow",
                    publishedLabel = "Recent"
                )
            )
        }
        return list
    }

    private fun isTeachingRelevant(title: String, desc: String): Boolean {
        val titleLower = title.lowercase()
        val descLower = desc.lowercase().take(1200)
        val strongTitleHit = listOf(
            "teacher", "tutor", "esl", "tefl", "tesol", "celta", "efl",
            "instructor", "educator", "english", "language", "ielts", "toefl", "trainer"
        ).any { it in titleLower }
        if (strongTitleHit) return true
        val descHits = teachingKeywords.count { it in descLower }
        return descHits >= 3
    }

    private fun scoreJob(
        raw: RawJob,
        profile: UserProfile,
        certifications: List<Certification>
    ): MatchedJob {
        val haystack = "${raw.title} ${raw.description} ${raw.location}".lowercase()
        val userLevel = TeflLevel.fromRaw(profile.teflLevel)
        val reasons = mutableListOf<String>()
        var score = 42

        val requiredCert = when {
            "delta" in haystack -> "DELTA"
            "celta" in haystack -> "CELTA"
            "level 5" in haystack || "168" in haystack -> "Level 5 TEFL"
            "tesol" in haystack -> "TESOL"
            "tefl" in haystack -> "120h TEFL"
            "english" in haystack || "esl" in haystack -> "TEFL / ESL"
            else -> "Teaching Cert"
        }

        val reqRank = when (requiredCert) {
            "DELTA" -> 5
            "CELTA" -> 4
            "Level 5 TEFL", "TESOL" -> 3
            "120h TEFL" -> 1
            else -> 1
        }

        if (userLevel.rank >= reqRank && userLevel != TeflLevel.NONE) {
            score += 24
            reasons.add("Matches ${userLevel.shortLabel}")
        } else if (userLevel != TeflLevel.NONE) {
            score += 8
            reasons.add("Eligible stretch (${userLevel.shortLabel})")
        }

        if ("tefl" in haystack || "esl" in haystack || "efl" in haystack || "tesol" in haystack) {
            score += 14
            reasons.add("Direct TEFL/ESL role")
        } else if ("english" in haystack || "tutor" in haystack || "teacher" in haystack) {
            score += 9
            reasons.add("English teaching focus")
        }

        if (profile.preferredMode == WorkMode.ALL.name || profile.preferredMode == raw.workMode.name) {
            score += 10
            reasons.add("Matches ${raw.workMode.label} preference")
        }

        val regionHit = profile.preferredRegions.firstOrNull { region ->
            val r = region.lowercase()
            r in haystack || (r == "remote" && raw.workMode == WorkMode.REMOTE)
        }
        if (regionHit != null) {
            score += 8
            reasons.add("Region: $regionHit")
        }

        if (profile.hasDegree && "degree" in haystack) {
            score += 5
            reasons.add("Degree requirement met")
        }

        if (certifications.any { it.verified && it.category in listOf("TEFL", "TESOL", "CELTA") }) {
            score += 4
            reasons.add("Verified cert in vault")
        }

        if (profile.yearsExperience >= 2 && "experience" in haystack) {
            score += 3
            reasons.add("${profile.yearsExperience}+ yrs experience")
        }

        return MatchedJob(
            externalKey = raw.externalKey.take(200),
            title = raw.title.take(180),
            company = raw.company.take(140),
            location = raw.location.take(140),
            workMode = raw.workMode.name,
            salaryText = raw.salaryText.take(100),
            description = raw.description.take(4000),
            applyUrl = raw.applyUrl.take(500),
            source = raw.source.take(80),
            requiredCert = requiredCert.take(80),
            matchScore = score.coerceIn(0, 99).toLong(),
            matchReasons = reasons.take(5),
            publishedLabel = raw.publishedLabel.take(60)
        )
    }
}
