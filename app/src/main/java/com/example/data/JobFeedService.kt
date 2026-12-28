package com.example.data

import android.text.Html
import android.util.Log
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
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

    private val explicitEnglishCertRegex = Regex(
        "\\b(esl|efl|esol|eap|tefl|tesol|celta|delta|ielts|toefl|toeic|cambridge english|igcse english|english language|english literature|business english|spoken english|academic english|english teacher|english tutor|english instructor|english educator|english lecturer|english coach|english trainer)\\b"
    )

    private val teachingRoleRegex = Regex(
        "\\b(teacher|tutor|instructor|educator|lecturer|trainer|professor|faculty|coach|teaching|mentor)\\b"
    )

    private val englishSubjectRegex = Regex(
        "\\b(english|esl|efl|esol|eap|tefl|tesol|celta|ielts|toefl|toeic|igcse|phonics|literacy|ela|grammar|pronunciation|vocabulary|reading|writing|composition|literature|linguistics|oracy)\\b"
    )

    private val englishTeachingDescRegex = Regex(
        "\\b(teach(ing)? english|english (language|teacher|tutor|instructor|lessons?|classes?|courses?|learners?|students?|proficiency|conversation|literature|grammar|writing|reading|speaking|curriculum|speaker)|esl|efl|esol|eap|tefl|tesol|celta|ielts|toefl|cambridge english|igcse english|english as a second language|english as a foreign language)\\b"
    )

    private val callCenterTitleRegex = Regex(
        "\\b(call cent(er|re)|contact cent(er|re)|customer (support|service|care|success|experience|representative|specialist|agent|associate)|bpo|csr|client (support|service|care)|help ?desk|technical support|chat support|voice support|tele-?support|inbound|outbound|support agent|support specialist|service desk|telemarketing|telesales)\\b"
    )

    private val callCenterDescRegex = Regex(
        "\\b(call cent(er|re)|contact cent(er|re)|inbound calls|outbound calls|customer support|customer service|ticket(s|ing)|live chat|bpo|crm|zendesk|freshdesk|intercom|phone support)\\b"
    )

    private val hrTitleRegex = Regex(
        "\\b(hr|human resources|recruiter|recruiting|recruitment|talent acquisition|people operations|people ops|people & culture|hrbp|hr generalist|hr coordinator|hr assistant|hr manager|hr specialist|onboarding|staffing|employee relations|payroll|compensation & benefits|learning & development|l&d|training coordinator)\\b"
    )

    private val hrDescRegex = Regex(
        "\\b(human resources|talent acquisition|recruitment|onboarding|employee relations|applicant tracking|ats|hiring pipeline|hris|payroll|interview scheduling|people operations)\\b"
    )

    private val nonEnglishLanguageTitleRegex = Regex(
        "\\b(spanish|french|german|deutsch|englischlehrer|mandarin|chinese|cantonese|japanese|korean|arabic|urdu|hindi|punjabi|portuguese|italian|russian|dutch|polish|turkish|hebrew|vietnamese|thai|greek|latin|swedish|norwegian|finnish|danish|catalan|farsi|persian|ukrainian|czech|hungarian|romanian|indonesian|malay|tagalog|filipino)\\b"
    )

    private val unrelatedRoleTitleRegex = Regex(
        "\\b(math|maths|mathematics|algebra|calculus|geometry|physics|chemistry|biology|stem|coding|programming|python|java|javascript|typescript|react|node|devops|backend|frontend|fullstack|software|developer|engineer|data analyst|data scientist|accounting|accountant|finance|financial|bookkeeper|fitness|yoga|pilates|zumba|gym|personal trainer|music|piano|guitar|violin|drums|vocal|dance|ballet|art|drawing|painting|chess|sports|nursing|nurse|medical|doctor|dentist|pharmacist|seo|ux|ui|designer|driver|driving|chef|cook|barista|cleaner|housekeeper|security guard|warehouse)\\b"
    )

    private val nonEnglishPostingMarkers = listOf(
        "(m/w/d)", "(w/m/d)", "(d/m/w)", "(f/m/x)", "(m/f/d)",
        "wir suchen", "deine aufgaben", "das bringst du mit", "unser angebot",
        "vollzeit", "teilzeit", "lehrer", "lehrerin", "deutschland", "über uns", "für unsere",
        "nous recherchons", "votre profil", "temps plein", "enseignant", "professeur",
        "estamos buscando", "requisitos", "tiempo completo", "docente", "profesor"
    )

    val priorityCountryKeywords: List<Pair<String, Regex>> = listOf(
        "China" to Regex("\\b(china|beijing|shanghai|shenzhen|guangzhou|chengdu|hangzhou|nanjing|wuhan|xi'?an|suzhou|tianjin|chongqing)\\b"),
        "UAE" to Regex("\\b(uae|united arab emirates|dubai|abu dhabi|sharjah|ajman|al ain|ras al khaimah)\\b"),
        "South Korea" to Regex("\\b(south korea|korea|seoul|busan|incheon|daegu|daejeon|gwangju|epik|hagwon|gangnam)\\b"),
        "Pakistan" to Regex("\\b(pakistan|islamabad|lahore|karachi|abbottabad|rawalpindi|peshawar|faisalabad|multan|quetta)\\b"),
        "UK" to Regex("\\b(uk|u\\.k\\.|united kingdom|england|london|manchester|birmingham|edinburgh|glasgow|bristol|leeds|liverpool|oxford|cambridge|scotland|wales|britain|british)\\b")
    )

    fun detectTargetCountry(title: String, location: String, description: String = ""): String? {
        val header = "$title $location".lowercase()
        priorityCountryKeywords.firstOrNull { (_, regex) -> regex.containsMatchIn(header) }?.let {
            return it.first
        }
        val body = description.lowercase().take(1800)
        return priorityCountryKeywords.firstOrNull { (_, regex) -> regex.containsMatchIn(body) }?.first
    }

    suspend fun fetchMatchedJobs(
        profile: UserProfile,
        certifications: List<Certification>,
        extraKeywords: List<String> = emptyList()
    ): FetchJobsResult = withContext(Dispatchers.IO) {
        val cvKeywords = extraKeywords
            .map { it.trim() }
            .filter { it.length in 3..40 }
            .distinctBy { it.lowercase() }
            .take(3)

        val baseEndpoints: List<Pair<String, () -> List<RawJob>>> = listOf(
            // Teaching / TEFL / ESL / Higher Education
            "RemotiveEnglish" to { fetchFromRemotive("english teacher") },
            "RemotiveESL" to { fetchFromRemotive("ESL") },
            "RemotiveTEFL" to { fetchFromRemotive("TEFL") },
            "RemotiveChina" to { fetchFromRemotive("english china") },
            "RemotiveUAE" to { fetchFromRemotive("english dubai") },
            "RemotiveKorea" to { fetchFromRemotive("english korea") },
            "RemotivePakistan" to { fetchFromRemotive("english pakistan") },
            "RemotiveUK" to { fetchFromRemotive("english uk") },
            "JobicyTeacher" to { fetchFromJobicy("teacher") },
            "JobicyEdu" to { fetchFromJobicy("education") },
            // Call Center / Customer Support / BPO
            "RemotiveSupport" to { fetchFromRemotive("customer support") },
            "RemotiveCallCenter" to { fetchFromRemotive("call center") },
            "JobicySupport" to { fetchFromJobicy("customer-support") },
            // HR / Human Resources / Recruitment
            "RemotiveHR" to { fetchFromRemotive("human resources") },
            "RemotiveRecruiter" to { fetchFromRemotive("recruiter") },
            "JobicyHR" to { fetchFromJobicy("hr") },
            // International / Europe / UK English roles
            "Arbeitnow" to { fetchFromArbeitnow() }
        )

        val cvEndpoints = cvKeywords.map { kw ->
            "RemotiveCV_$kw" to { fetchFromRemotive(kw) }
        }
        val endpoints = baseEndpoints + cvEndpoints

        val results = coroutineScope {
            endpoints.map { (name, fetcher) ->
                async(Dispatchers.IO) {
                    try {
                        Triple(name, fetcher(), null as String?)
                    } catch (e: Exception) {
                        Log.w(TAG, "Source $name failed: ${e.message}")
                        Triple(name, emptyList(), "$name: ${e.localizedMessage ?: "unreachable"}")
                    }
                }
            }.awaitAll()
        }

        val rawJobs = mutableListOf<RawJob>()
        val errors = mutableListOf<String>()
        var succeeded = 0
        for ((_, batch, err) in results) {
            if (err == null) {
                succeeded++
                rawJobs.addAll(batch)
            } else {
                errors.add(err)
            }
        }

        val unique = rawJobs
            .distinctBy { it.externalKey }
            .filter { isEnglishBasedJob(it.title, it.description) }
        val scored = unique
            .map { scoreJob(it, profile, certifications, cvKeywords) }
            .filter { it.matchScore >= 35L }
            .sortedWith(
                compareByDescending<MatchedJob> { detectTargetCountry(it.title, it.location, it.description) != null }
                    .thenByDescending { it.matchScore }
            )
            .take(65)

        FetchJobsResult(
            jobs = scored,
            sourcesQueried = endpoints.size,
            sourcesSucceeded = succeeded,
            errorSummary = if (succeeded == 0) errors.joinToString("; ") else null
        )
    }

    fun rescoreExistingJobs(
        jobs: List<MatchedJob>,
        profile: UserProfile,
        certifications: List<Certification>,
        cvSkills: List<String> = emptyList()
    ): List<MatchedJob> {
        val cvTokens = (cvSkills + profile.cvSummaryText.split(Regex("[^A-Za-z0-9+]+")))
            .map { it.trim().lowercase() }
            .filter { it.length >= 4 && it !in stopWords }
            .distinct()
            .take(35)
        return jobs.map { job ->
            val raw = RawJob(
                externalKey = job.externalKey,
                title = job.title,
                company = job.company,
                location = job.location,
                workMode = WorkMode.fromRaw(job.workMode),
                salaryText = job.salaryText,
                description = job.description,
                applyUrl = job.applyUrl,
                source = job.source,
                publishedLabel = job.publishedLabel
            )
            val rescored = scoreJob(raw, profile, certifications, cvTokens)
            job.copy(
                matchScore = rescored.matchScore,
                matchReasons = rescored.matchReasons,
                aiReviewed = false,
                aiVerdict = "",
                aiReviewSummary = "",
                aiPriorityRank = 0L,
                updatedAtMs = System.currentTimeMillis()
            )
        }
    }

    private val stopWords = setOf(
        "with", "from", "that", "this", "have", "were", "will", "your", "their", "about",
        "into", "across", "using", "strong", "dedicated", "experience", "teacher", "teaching",
        "work", "role", "skills", "years", "summary", "profile", "education", "core"
    )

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
            if (!isEnglishBasedJob(title, desc)) continue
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

    private fun fetchFromJobicy(tag: String): List<RawJob> {
        val encodedTag = java.net.URLEncoder.encode(tag, "UTF-8")
        val body = httpGet("https://jobicy.com/api/v2/remote-jobs?count=40&tag=$encodedTag")
        val root = JSONObject(body)
        val arr = root.optJSONArray("jobs") ?: return emptyList()
        val list = mutableListOf<RawJob>()
        for (i in 0 until arr.length()) {
            val obj = arr.optJSONObject(i) ?: continue
            val id = obj.optString("id").ifBlank { obj.optString("url") }
            val title = obj.optString("jobTitle").trim()
            if (title.isBlank()) continue
            val desc = stripHtml(obj.optString("jobDescription").ifBlank { obj.optString("jobExcerpt") })
            if (!isEnglishBasedJob(title, desc)) continue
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
            if (!isEnglishBasedJob(title, desc)) continue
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

    /**
     * Classifies an English-language posting into Teaching, Call Center, or HR.
     * Returns null when the posting is not written in English or is unrelated.
     */
    fun classifyJobCategory(title: String, desc: String): OpportunityCategory? {
        val combined = "$title $desc"
        val letters = combined.filter { it.isLetter() }
        if (letters.isNotEmpty()) {
            val nonLatinLetters = letters.count { it.code > 0x024F }
            if (nonLatinLetters.toFloat() / letters.length > 0.12f) return null
        }

        val titleLower = title.lowercase()
        val descLower = desc.lowercase().take(2000)
        val combinedLower = "$titleLower $descLower"

        if (listOf("(m/w/d)", "(w/m/d)", "(d/m/w)", "(f/m/x)", "(m/f/d)").any { it in titleLower }) {
            return null
        }
        if (nonEnglishPostingMarkers.count { it in combinedLower } >= 2) {
            return null
        }

        val hasExplicitEnglishInTitle = explicitEnglishCertRegex.containsMatchIn(titleLower)
        val hasEnglishSubjectInTitle = englishSubjectRegex.containsMatchIn(titleLower)
        val hasTeachingRoleInTitle = teachingRoleRegex.containsMatchIn(titleLower)

        if (nonEnglishLanguageTitleRegex.containsMatchIn(titleLower) && !hasExplicitEnglishInTitle) {
            return null
        }

        // 1. Teaching / TEFL / ESL / English / Higher Ed
        if (hasExplicitEnglishInTitle && (hasTeachingRoleInTitle || Regex("\\b(esl|efl|esol|eap|tefl|tesol|celta|ielts|toefl|toeic)\\b").containsMatchIn(titleLower))) {
            return OpportunityCategory.TEACHING
        }
        if (hasEnglishSubjectInTitle && hasTeachingRoleInTitle) {
            return OpportunityCategory.TEACHING
        }
        if (hasTeachingRoleInTitle && !unrelatedRoleTitleRegex.containsMatchIn(titleLower) && englishTeachingDescRegex.containsMatchIn(descLower)) {
            return OpportunityCategory.TEACHING
        }

        // 2. HR / Human Resources / Recruitment
        if (hrTitleRegex.containsMatchIn(titleLower)) {
            return OpportunityCategory.HR
        }
        if (hrDescRegex.containsMatchIn(descLower) && Regex("\\b(coordinator|assistant|specialist|manager|advisor|officer|associate|generalist|partner|executive)\\b").containsMatchIn(titleLower) && !unrelatedRoleTitleRegex.containsMatchIn(titleLower)) {
            return OpportunityCategory.HR
        }

        // 3. Call Center / Customer Support / BPO
        if (callCenterTitleRegex.containsMatchIn(titleLower)) {
            return OpportunityCategory.CALL_CENTER
        }
        if (callCenterDescRegex.containsMatchIn(descLower) && Regex("\\b(agent|representative|associate|specialist|executive|advisor|support)\\b").containsMatchIn(titleLower) && !unrelatedRoleTitleRegex.containsMatchIn(titleLower)) {
            return OpportunityCategory.CALL_CENTER
        }

        return null
    }

    fun isEnglishBasedJob(title: String, desc: String): Boolean =
        classifyJobCategory(title, desc) != null

    private fun scoreJob(
        raw: RawJob,
        profile: UserProfile,
        certifications: List<Certification>,
        cvKeywords: List<String> = emptyList()
    ): MatchedJob {
        val category = classifyJobCategory(raw.title, raw.description) ?: OpportunityCategory.TEACHING
        val haystack = "${raw.title} ${raw.description} ${raw.location}".lowercase()
        val userLevel = TeflLevel.fromRaw(profile.teflLevel)
        val reasons = mutableListOf<String>()
        var score = 40

        val requiredCert = when (category) {
            OpportunityCategory.TEACHING -> when {
                "delta" in haystack -> "DELTA"
                "celta" in haystack -> "CELTA"
                "level 5" in haystack || "168" in haystack -> "Level 5 TEFL"
                "tesol" in haystack -> "TESOL"
                "tefl" in haystack -> "120h TEFL"
                else -> "TEFL / ESL"
            }
            OpportunityCategory.CALL_CENTER -> "Fluent English"
            OpportunityCategory.HR -> "HR / Admin Skills"
            OpportunityCategory.SCHOLARSHIP -> "Degree + SOP"
        }

        when (category) {
            OpportunityCategory.TEACHING -> {
                if (userLevel != TeflLevel.NONE) {
                    score += 20
                    reasons.add("Matches ${userLevel.shortLabel}")
                }
                if ("tefl" in haystack || "esl" in haystack || "efl" in haystack || "tesol" in haystack) {
                    score += 12
                    reasons.add("Direct TEFL/ESL role")
                } else {
                    score += 8
                    reasons.add("English teaching focus")
                }
            }
            OpportunityCategory.CALL_CENTER -> {
                score += 16
                reasons.add("English Call Center / Support")
                if (profile.yearsExperience >= 1) {
                    score += 8
                    reasons.add("Strong communication background")
                }
            }
            OpportunityCategory.HR -> {
                score += 16
                reasons.add("English HR / Recruitment")
                if (profile.hasDegree) {
                    score += 10
                    reasons.add("Degree matches HR role")
                }
            }
            OpportunityCategory.SCHOLARSHIP -> {
                score += 20
                reasons.add("MS Abroad Scholarship")
            }
        }

        val keywordHits = cvKeywords
            .map { it.trim() }
            .filter { it.length >= 3 && it.lowercase() in haystack }
            .distinctBy { it.lowercase() }
        if (keywordHits.isNotEmpty()) {
            score += (keywordHits.size * 5).coerceAtMost(15)
            reasons.add(0, "CV match: ${keywordHits.take(2).joinToString(", ")}")
        }

        if (profile.preferredMode == WorkMode.ALL.name || profile.preferredMode == raw.workMode.name) {
            score += 8
            reasons.add("Matches ${raw.workMode.label} preference")
        }

        val targetCountry = detectTargetCountry(raw.title, raw.location, raw.description)
        if (targetCountry != null) {
            score += 14
            reasons.add("Priority: $targetCountry")
        } else {
            val regionHit = profile.preferredRegions.firstOrNull { region ->
                val r = region.lowercase()
                r in haystack || (r == "remote" && raw.workMode == WorkMode.REMOTE)
            }
            if (regionHit != null) {
                score += 8
                reasons.add("Region: $regionHit")
            }
        }

        if (certifications.any { it.verified }) {
            score += 4
            reasons.add("Credentials ready in Vault")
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
            publishedLabel = raw.publishedLabel.take(60),
            category = category.name
        )
    }
}
