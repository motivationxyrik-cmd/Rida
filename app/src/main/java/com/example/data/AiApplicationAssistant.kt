package com.example.data

import android.util.Log
import com.google.firebase.Firebase
import com.google.firebase.ai.GenerativeModel
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.Content
import com.google.firebase.ai.type.QuotaExceededException
import com.google.firebase.ai.type.RequestTimeoutException
import com.google.firebase.ai.type.Schema
import com.google.firebase.ai.type.ServerException
import com.google.firebase.ai.type.ThinkingLevel
import com.google.firebase.ai.type.content
import com.google.firebase.ai.type.generationConfig
import com.google.firebase.ai.type.thinkingConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withTimeout
import org.json.JSONArray
import org.json.JSONObject

/**
 * Gemini-powered personal job-match & CV analysis assistant via Firebase AI Logic.
 * Uses App Check attestation with zero client-side API keys.
 */
class AiApplicationAssistant {

    private companion object {
        const val TAG = "AiAppAssistant"
        const val PRIMARY_MODEL = "gemini-4-hydrogen"
        const val FALLBACK_MODEL = "gemini-3.5-flash-lite"
        const val PRIMARY_TIMEOUT_MS = 25_000L
        const val FALLBACK_TIMEOUT_MS = 35_000L

        val TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:429|503|504)\\b")
        val NON_TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:400|401|403)\\b")
        val TRANSIENT_SERVER_ERROR_PHRASES = listOf(
            "unavailable",
            "overloaded",
            "high demand",
            "resource exhausted",
            "resource_exhausted",
            "quota",
            "rate limit",
            "too many requests",
            "deadline exceeded"
        )
    }

    private val cvAnalysisSchema = Schema.obj(
        properties = mapOf(
            "fullName" to Schema.string(description = "Candidate full name from CV, or empty string if absent"),
            "headline" to Schema.string(description = "Short professional headline or target role"),
            "currentLocation" to Schema.string(description = "Candidate city and country, or empty string if absent"),
            "summaryText" to Schema.string(description = "Structured concise CV summary covering experience, education, core strengths, tools, and certifications (max 1800 chars)"),
            "yearsExperience" to Schema.integer(description = "Estimated total years of relevant professional/teaching experience (0-40)"),
            "hasDegree" to Schema.boolean(description = "True if the candidate holds a bachelor's degree or higher"),
            "teflLevel" to Schema.enumeration(
                values = listOf("NONE", "TEFL_120", "TEFL_150", "LEVEL_5_168", "TESOL", "CELTA", "DELTA"),
                description = "Highest TEFL/TESOL/CELTA/DELTA certification found, or NONE"
            ),
            "skills" to Schema.array(
                items = Schema.string(),
                description = "Up to 10 concrete skills, curricula, tools, or domains from the CV"
            ),
            "certifications" to Schema.array(
                items = Schema.obj(
                    properties = mapOf(
                        "title" to Schema.string(description = "Certificate or qualification name"),
                        "issuer" to Schema.string(description = "Issuing organization or university"),
                        "category" to Schema.enumeration(
                            values = listOf("TEFL", "TESOL", "CELTA", "DEGREE", "TEACHING_LICENSE", "OTHER"),
                            description = "Best matching credential category"
                        )
                    )
                ),
                description = "Up to 10 key certifications or degrees listed on the CV"
            ),
            "preferredRegions" to Schema.array(
                items = Schema.string(),
                description = "Suggested target countries/regions inferred from CV or language profile (e.g., Remote, UK, UAE, China, South Korea, Pakistan)"
            ),
            "searchKeywords" to Schema.array(
                items = Schema.string(),
                description = "Up to 6 sharp job-search phrases aligned with the candidate's CV"
            )
        )
    )

    private val packetSchema = Schema.obj(
        properties = mapOf(
            "readinessScore" to Schema.integer(description = "Honest 0-99 readiness score comparing the CV against the job requirements"),
            "fitSummary" to Schema.string(description = "2-3 sentence honest assessment of why the candidate matches or should prepare before applying"),
            "matchedStrengths" to Schema.array(
                items = Schema.string(),
                description = "3-5 specific strengths from the candidate CV/certs that match this role"
            ),
            "missingGaps" to Schema.array(
                items = Schema.string(),
                description = "1-3 practical gaps or checklist items to verify before applying"
            ),
            "tailoredPitch" to Schema.string(description = "Punchy 2-3 sentence outreach pitch ready to paste in a portal or email"),
            "coverLetter" to Schema.string(description = "Complete, human-sounding, tailored cover letter (3-4 short paragraphs) referencing actual CV credentials and the target organization")
        )
    )

    private val quickReviewSchema = Schema.obj(
        properties = mapOf(
            "reviews" to Schema.array(
                items = Schema.obj(
                    properties = mapOf(
                        "externalKey" to Schema.string(description = "Exact externalKey of the evaluated job"),
                        "matchScore" to Schema.integer(description = "Accurate CV-based match score from 15 to 99"),
                        "priorityRank" to Schema.integer(description = "Application priority ranking from 15 to 100"),
                        "verdict" to Schema.enumeration(
                            values = listOf("STRONG_FIT", "GOOD_FIT", "STRETCH", "SKIP"),
                            description = "Overall recommendation verdict"
                        ),
                        "summary" to Schema.string(description = "One concise sentence (max 160 chars) citing specific CV skill/credential alignment or gap")
                    )
                ),
                description = "Review result for each submitted job"
            )
        )
    )

    private fun jsonModel(
        modelName: String,
        level: ThinkingLevel,
        schema: Schema,
        maxTokens: Int,
        systemPrompt: String
    ): GenerativeModel = Firebase.ai.generativeModel(
        modelName = modelName,
        systemInstruction = content { text(systemPrompt) },
        generationConfig = generationConfig {
            responseMimeType = "application/json"
            responseSchema = schema
            maxOutputTokens = maxTokens
            thinkingConfig = thinkingConfig {
                thinkingLevel = level
            }
        }
    )

    private fun chatModel(
        modelName: String,
        level: ThinkingLevel,
        systemPrompt: String
    ): GenerativeModel = Firebase.ai.generativeModel(
        modelName = modelName,
        systemInstruction = content { text(systemPrompt) },
        generationConfig = generationConfig {
            maxOutputTokens = 2048
            thinkingConfig = thinkingConfig {
                thinkingLevel = level
            }
        }
    )

    private val cvPrimaryModel by lazy {
        jsonModel(
            modelName = PRIMARY_MODEL,
            level = ThinkingLevel.LOW,
            schema = cvAnalysisSchema,
            maxTokens = 4096,
            systemPrompt = "You are an expert CV/resume parser and career analyst. Extract factual details strictly from the provided CV document or text. Never invent degrees, employers, or certifications not present in the CV."
        )
    }

    private val cvFallbackModel by lazy {
        jsonModel(
            modelName = FALLBACK_MODEL,
            level = ThinkingLevel.MINIMAL,
            schema = cvAnalysisSchema,
            maxTokens = 4096,
            systemPrompt = "You are an expert CV/resume parser and career analyst. Extract factual details strictly from the provided CV document or text. Never invent degrees, employers, or certifications not present in the CV."
        )
    }

    private val packetPrimaryModel by lazy {
        jsonModel(
            modelName = PRIMARY_MODEL,
            level = ThinkingLevel.LOW,
            schema = packetSchema,
            maxTokens = 4096,
            systemPrompt = "You are a senior career strategist and personal job application assistant. Write crisp, authentic, non-generic application materials grounded strictly in the candidate's CV and certifications."
        )
    }

    private val packetFallbackModel by lazy {
        jsonModel(
            modelName = FALLBACK_MODEL,
            level = ThinkingLevel.MINIMAL,
            schema = packetSchema,
            maxTokens = 4096,
            systemPrompt = "You are a senior career strategist and personal job application assistant. Write crisp, authentic, non-generic application materials grounded strictly in the candidate's CV and certifications."
        )
    }

    private val reviewPrimaryModel by lazy {
        jsonModel(
            modelName = PRIMARY_MODEL,
            level = ThinkingLevel.LOW,
            schema = quickReviewSchema,
            maxTokens = 8192,
            systemPrompt = "You are a sharp personal job-match assistant. Score each job honestly against the candidate's real CV, certifications, years of experience, and location/work-mode preferences."
        )
    }

    private val reviewFallbackModel by lazy {
        jsonModel(
            modelName = FALLBACK_MODEL,
            level = ThinkingLevel.MINIMAL,
            schema = quickReviewSchema,
            maxTokens = 8192,
            systemPrompt = "You are a sharp personal job-match assistant. Score each job honestly against the candidate's real CV, certifications, years of experience, and location/work-mode preferences."
        )
    }

    private fun isTransientAiFailure(e: Exception): Boolean {
        if (e is RequestTimeoutException || e is QuotaExceededException) {
            return true
        }
        if (e is ServerException) {
            val message = e.message.orEmpty().lowercase()
            if ("app check" in message || NON_TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message)) {
                return false
            }
            return TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message) ||
                TRANSIENT_SERVER_ERROR_PHRASES.any { phrase -> phrase in message }
        }
        return false
    }

    private suspend fun <T> runWithFallback(
        primary: GenerativeModel,
        fallback: GenerativeModel,
        block: suspend (GenerativeModel) -> T
    ): T {
        try {
            return withTimeout(PRIMARY_TIMEOUT_MS) { block(primary) }
        } catch (e: TimeoutCancellationException) {
            currentCoroutineContext().ensureActive()
            Log.w(TAG, "Primary model timed out after ${PRIMARY_TIMEOUT_MS}ms; falling back", e)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            if (!isTransientAiFailure(e)) {
                throw e
            }
            Log.w(TAG, "Primary model hit transient failure; falling back", e)
        }
        return withTimeout(FALLBACK_TIMEOUT_MS) { block(fallback) }
    }

    private suspend fun streamJson(
        primary: GenerativeModel,
        fallback: GenerativeModel,
        input: Content
    ): String = runWithFallback(primary, fallback) { model ->
        val buffer = StringBuilder()
        model.generateContentStream(input).collect { chunk ->
            val delta = chunk.text
            if (!delta.isNullOrEmpty()) {
                buffer.append(delta)
            }
        }
        buffer.toString()
    }

    /**
     * Parses an uploaded CV (PDF, JPEG/PNG/WEBP image, or plain text) via multimodal Gemini
     * and returns structured profile, skills, certifications, and search keywords for accurate matching.
     */
    suspend fun analyzeUploadedCv(
        fileName: String,
        mimeType: String,
        fileBytes: ByteArray?,
        extractedText: String?
    ): Result<CvAnalysisResult> {
        return try {
            val promptContent = content {
                text(
                    "Analyze this uploaded CV file ($fileName) and extract structured candidate details " +
                        "for accurate job matching. Be strictly factual. If a field is absent, return an empty string, 0, or false."
                )
                if (fileBytes != null && fileBytes.isNotEmpty() && !extractedText.isNullOrBlank()) {
                    text("Extracted plain text:\n${extractedText.take(12000)}")
                } else if (fileBytes != null && fileBytes.isNotEmpty()) {
                    inlineData(fileBytes, mimeType)
                } else if (!extractedText.isNullOrBlank()) {
                    text("CV text:\n${extractedText.take(12000)}")
                } else {
                    throw IllegalArgumentException("This file format cannot be read directly. Upload a PDF, image (JPG/PNG), or TXT CV.")
                }
            }

            val rawJson = streamJson(cvPrimaryModel, cvFallbackModel, promptContent)
            if (rawJson.isBlank()) {
                return Result.failure(IllegalStateException("Gemini returned an empty CV analysis."))
            }

            val obj = JSONObject(rawJson)
            val skills = obj.optJSONArray("skills").toStringList().take(10)
            val regions = obj.optJSONArray("preferredRegions").toStringList().take(8)
            val keywords = obj.optJSONArray("searchKeywords").toStringList().take(6)

            val certsArr = obj.optJSONArray("certifications") ?: JSONArray()
            val certs = buildList {
                for (i in 0 until certsArr.length()) {
                    val item = certsArr.optJSONObject(i) ?: continue
                    val title = item.optString("title").trim()
                    if (title.isBlank()) continue
                    val issuer = item.optString("issuer").trim().ifBlank { "CV Extracted" }
                    val cat = CertCategory.fromRaw(item.optString("category").trim())
                    add(ExtractedCertItem(title = title.take(120), issuer = issuer.take(100), category = cat))
                }
            }.take(10)

            val result = CvAnalysisResult(
                fullName = obj.optString("fullName").trim().take(100),
                headline = obj.optString("headline").trim().take(140),
                currentLocation = obj.optString("currentLocation").trim().take(120),
                summaryText = obj.optString("summaryText").trim().take(2400),
                yearsExperience = obj.optLong("yearsExperience", 0L).coerceIn(0L, 45L),
                hasDegree = obj.optBoolean("hasDegree", false),
                teflLevel = TeflLevel.fromRaw(obj.optString("teflLevel").trim()),
                skills = skills,
                certifications = certs,
                preferredRegions = regions,
                searchKeywords = keywords
            )
            Result.success(result)
        } catch (e: TimeoutCancellationException) {
            Log.e(TAG, "CV analysis timed out", e)
            Result.failure(Exception("CV analysis timed out. Please try again with a smaller file or better connection."))
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e(TAG, "CV analysis failed", e)
            Result.failure(Exception(e.localizedMessage ?: "Could not analyze CV."))
        }
    }

    suspend fun generateApplicationPacket(
        profile: UserProfile,
        certifications: List<Certification>,
        jobTitle: String,
        schoolName: String,
        location: String,
        workMode: String,
        jobDescription: String,
        category: OpportunityCategory = OpportunityCategory.TEACHING
    ): Result<AiApplicationPacket> {
        return try {
            val certsSummary = certifications
                .filter { it.category != CertCategory.CV.name }
                .take(12)
                .joinToString("\n") { "- ${it.title} (${it.issuer}${if (it.hoursCompleted > 0L) ", ${it.hoursCompleted}h" else ""})" }
                .ifBlank { "None listed yet" }

            val prompt = content {
                text(
                    """
                    Create a tailored job application packet for this candidate and opportunity.

                    CANDIDATE PROFILE:
                    Name: ${profile.fullName}
                    Location: ${profile.currentLocation}
                    Passport: ${profile.passportCountry}
                    Highest TEFL Level: ${TeflLevel.fromRaw(profile.teflLevel).label}
                    University Degree: ${if (profile.hasDegree) "Yes" else "No / Not specified"}
                    Years Experience: ${profile.yearsExperience}
                    Preferred Work Mode: ${WorkMode.fromRaw(profile.preferredMode).label}
                    Preferred Regions: ${profile.preferredRegions.joinToString(", ")}

                    UPLOADED CV SUMMARY (${profile.cvFileName.ifBlank { "Profile notes" }}):
                    ${profile.cvSummaryText.ifBlank { "No CV uploaded yet." }.take(2800)}

                    CREDENTIALS & CERTIFICATIONS:
                    $certsSummary

                    TARGET OPPORTUNITY:
                    Category: ${category.label}
                    Role: $jobTitle
                    Organization: $schoolName
                    Location: $location ($workMode)
                    Description / Requirements:
                    ${jobDescription.ifBlank { "No detailed description provided." }.take(2600)}
                    """.trimIndent()
                )
            }

            val rawJson = streamJson(packetPrimaryModel, packetFallbackModel, prompt)
            if (rawJson.isBlank()) {
                return Result.failure(IllegalStateException("Gemini returned an empty application packet."))
            }

            val json = JSONObject(rawJson)
            val packet = AiApplicationPacket(
                coverLetter = json.optString("coverLetter").trim(),
                tailoredPitch = json.optString("tailoredPitch").trim(),
                fitSummary = json.optString("fitSummary").trim(),
                readinessScore = json.optInt("readinessScore", 70).coerceIn(10, 99),
                matchedStrengths = json.optJSONArray("matchedStrengths").toStringList().take(5)
                    .ifEmpty { listOf("Review CV alignment before submitting") },
                missingGaps = json.optJSONArray("missingGaps").toStringList().take(4)
            )
            Result.success(packet)
        } catch (e: TimeoutCancellationException) {
            Log.e(TAG, "Application packet generation timed out", e)
            Result.failure(Exception("Draft generation timed out. Please try again."))
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e(TAG, "Application packet generation failed", e)
            Result.failure(Exception(e.localizedMessage ?: "Failed to generate tailored application."))
        }
    }

    suspend fun quickReviewNewJobs(
        profile: UserProfile,
        certifications: List<Certification>,
        jobs: List<MatchedJob>
    ): Result<List<JobQuickReview>> {
        if (jobs.isEmpty()) return Result.success(emptyList())
        return try {
            val batch = jobs.take(12)
            val certsList = certifications
                .filter { it.category != CertCategory.CV.name }
                .take(12)
                .joinToString(", ") { it.title }
                .ifBlank { "None listed" }

            val jobsText = batch.mapIndexed { idx, job ->
                """
                [${idx + 1}] externalKey: ${job.externalKey}
                Title: ${job.title}
                Company: ${job.company}
                Location: ${job.location} (${WorkMode.fromRaw(job.workMode).label})
                Category: ${OpportunityCategory.fromRaw(job.category).label}
                Required Cert: ${job.requiredCert}
                Excerpt: ${job.description.take(360)}
                """.trimIndent()
            }.joinToString("\n\n")

            val prompt = content {
                text(
                    """
                    Evaluate each job below strictly against this candidate's CV and profile.
                    Assign an accurate CV-based matchScore (15-99), priorityRank (15-100), verdict, and a concise 1-sentence reason.

                    CANDIDATE:
                    Name: ${profile.fullName}
                    Location: ${profile.currentLocation} | Passport: ${profile.passportCountry}
                    TEFL Level: ${TeflLevel.fromRaw(profile.teflLevel).label}
                    Degree: ${if (profile.hasDegree) "Yes" else "No"} | Experience: ${profile.yearsExperience} yrs
                    Preferred Mode: ${WorkMode.fromRaw(profile.preferredMode).label}
                    Preferred Regions: ${profile.preferredRegions.joinToString(", ")}
                    Credentials: $certsList
                    CV Summary:
                    ${profile.cvSummaryText.ifBlank { "No CV summary provided yet." }.take(2200)}

                    JOBS TO EVALUATE:
                    $jobsText
                    """.trimIndent()
                )
            }

            val rawJson = streamJson(reviewPrimaryModel, reviewFallbackModel, prompt)
            if (rawJson.isBlank()) {
                return Result.failure(IllegalStateException("Gemini returned empty job reviews."))
            }

            val root = JSONObject(rawJson)
            val arr = root.optJSONArray("reviews") ?: JSONArray()
            val allowedKeys = batch.map { it.externalKey }.toSet()
            val reviews = buildList {
                for (i in 0 until arr.length()) {
                    val item = arr.optJSONObject(i) ?: continue
                    val key = item.optString("externalKey").trim()
                    if (key !in allowedKeys) continue
                    val score = item.optInt("matchScore", 60).coerceIn(15, 99)
                    val priority = item.optInt("priorityRank", score).coerceIn(15, 100)
                    val verdict = AiVerdict.fromRaw(item.optString("verdict").trim()) ?: when {
                        score >= 78 -> AiVerdict.STRONG_FIT
                        score >= 60 -> AiVerdict.GOOD_FIT
                        score >= 42 -> AiVerdict.STRETCH
                        else -> AiVerdict.SKIP
                    }
                    val summary = item.optString("summary").trim().take(260)
                    add(
                        JobQuickReview(
                            externalKey = key,
                            verdict = verdict,
                            priorityRank = priority,
                            summary = summary.ifBlank { "CV alignment evaluated at $score%." },
                            refinedMatchScore = score
                        )
                    )
                }
            }
            Result.success(reviews)
        } catch (e: TimeoutCancellationException) {
            Log.e(TAG, "Job review timed out", e)
            Result.failure(Exception("AI job matching timed out. Please retry."))
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e(TAG, "Job review failed", e)
            Result.failure(Exception(e.localizedMessage ?: "AI job review failed."))
        }
    }

    suspend fun streamCoachReply(
        profile: UserProfile,
        certifications: List<Certification>,
        topJobs: List<MatchedJob> = emptyList(),
        history: List<ChatMessage>,
        userPrompt: String,
        onDelta: (String) -> Unit
    ): Result<String> {
        return try {
            val certsSummary = certifications
                .filter { it.category != CertCategory.CV.name }
                .take(12)
                .joinToString(", ") { it.title }
                .ifBlank { "None uploaded yet" }

            val jobsContext = topJobs.take(6).joinToString("\n") { job ->
                "- ${job.title} at ${job.company} (${job.location}, ${job.matchScore}% match, ${AiVerdict.fromRaw(job.aiVerdict)?.label ?: "Unreviewed"})"
            }.ifBlank { "No fetched jobs yet — suggest tapping Fetch Matches." }

            val systemPrompt = """
                You are TEFLPath's personal job-match assistant, powered by Gemini.
                Be concise, practical, encouraging, and strictly grounded in the user's real CV and current job matches.
                If they haven't uploaded a CV yet, kindly remind them they can tap Upload CV for sharper matches.

                CANDIDATE SNAPSHOT:
                Name: ${profile.fullName}
                Location: ${profile.currentLocation} | Passport: ${profile.passportCountry}
                Work Mode: ${WorkMode.fromRaw(profile.preferredMode).label} | Regions: ${profile.preferredRegions.joinToString(", ")}
                TEFL Level: ${TeflLevel.fromRaw(profile.teflLevel).label} | Degree: ${if (profile.hasDegree) "Yes" else "No"} | Experience: ${profile.yearsExperience} yrs
                CV File: ${profile.cvFileName.ifBlank { "Not uploaded" }}
                Certifications: $certsSummary
                CV Highlights:
                ${profile.cvSummaryText.ifBlank { "No CV summary yet." }.take(2200)}

                TOP CURRENT JOB MATCHES:
                $jobsContext
            """.trimIndent()

            val primary = chatModel(PRIMARY_MODEL, ThinkingLevel.LOW, systemPrompt)
            val fallback = chatModel(FALLBACK_MODEL, ThinkingLevel.MINIMAL, systemPrompt)

            val chatHistory = history
                .filter { it.text.isNotBlank() && !it.isStreaming }
                .takeLast(12)
                .map { msg ->
                    content(if (msg.isUser) "user" else "model") { text(msg.text) }
                }

            val fullReply = runWithFallback(primary, fallback) { model ->
                val chat = model.startChat(history = chatHistory)
                val accumulated = StringBuilder()
                chat.sendMessageStream(userPrompt).collect { chunk ->
                    val delta = chunk.text
                    if (!delta.isNullOrEmpty()) {
                        accumulated.append(delta)
                        onDelta(accumulated.toString())
                    }
                }
                accumulated.toString()
            }

            if (fullReply.isBlank()) {
                Result.failure(IllegalStateException("Assistant returned an empty response."))
            } else {
                Result.success(fullReply)
            }
        } catch (e: TimeoutCancellationException) {
            Log.e(TAG, "Coach chat timed out", e)
            Result.failure(Exception("Assistant response timed out. Please try again."))
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e(TAG, "Coach chat failed", e)
            Result.failure(Exception(e.localizedMessage ?: "Assistant request failed."))
        }
    }

    private fun JSONArray?.toStringList(): List<String> {
        if (this == null) return emptyList()
        return buildList {
            for (i in 0 until length()) {
                val value = optString(i).trim()
                if (value.isNotBlank()) add(value)
            }
        }
    }
}
