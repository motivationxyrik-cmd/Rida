package com.example.data

import android.util.Log
import com.google.firebase.Firebase
import com.google.firebase.ai.GenerativeModel
import com.google.firebase.ai.ai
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
import org.json.JSONObject

class AiApplicationAssistant {
    private companion object {
        const val TAG = "AiAppAssistant"
        const val PRIMARY_TIMEOUT_MS = 25_000L
        const val FALLBACK_TIMEOUT_MS = 35_000L

        val TRANSIENT_HTTP_REGEX = Regex("\\b(?:429|503|504)\\b")
        val NON_TRANSIENT_HTTP_REGEX = Regex("\\b(?:400|401|403)\\b")
        val TRANSIENT_PHRASES = listOf(
            "unavailable", "overloaded", "high demand", "resource exhausted",
            "resource_exhausted", "quota", "rate limit", "too many requests", "deadline exceeded"
        )
    }

    private val packetSchema = Schema.obj(
        properties = mapOf(
            "readinessScore" to Schema.integer(description = "0 to 100 readiness score comparing CV/certs to job"),
            "fitSummary" to Schema.string(description = "Concise 2-sentence fit evaluation"),
            "tailoredPitch" to Schema.string(description = "Short 3-sentence intro pitch or email opener"),
            "coverLetter" to Schema.string(description = "Polished complete cover letter ready to send"),
            "matchedStrengths" to Schema.array(
                items = Schema.string(),
                description = "Up to 4 strengths matching the job"
            ),
            "missingGaps" to Schema.array(
                items = Schema.string(),
                description = "Up to 3 gaps or documents to double-check"
            )
        )
    )

    private val quickReviewSchema = Schema.obj(
        properties = mapOf(
            "reviews" to Schema.array(
                items = Schema.obj(
                    properties = mapOf(
                        "externalKey" to Schema.string(description = "Exact externalKey from input job"),
                        "verdict" to Schema.enumeration(
                            values = listOf("STRONG_FIT", "GOOD_FIT", "STRETCH", "SKIP"),
                            description = "Automated fit verdict"
                        ),
                        "priorityRank" to Schema.integer(description = "0 to 100 priority rank"),
                        "summary" to Schema.string(description = "Concise 1-sentence automated review under 160 chars")
                    )
                ),
                description = "Quick automated review for each newly published job"
            )
        )
    )

    private fun packetConfig(level: ThinkingLevel) = generationConfig {
        responseMimeType = "application/json"
        responseSchema = packetSchema
        maxOutputTokens = 4096
        thinkingConfig = thinkingConfig { thinkingLevel = level }
    }

    private fun reviewConfig(level: ThinkingLevel) = generationConfig {
        responseMimeType = "application/json"
        responseSchema = quickReviewSchema
        maxOutputTokens = 4096
        thinkingConfig = thinkingConfig { thinkingLevel = level }
    }

    private fun chatConfig(level: ThinkingLevel) = generationConfig {
        thinkingConfig = thinkingConfig { thinkingLevel = level }
    }

    private val primaryPacketModel by lazy {
        Firebase.ai.generativeModel(
            modelName = "gemini-4-hydrogen",
            generationConfig = packetConfig(ThinkingLevel.LOW)
        )
    }

    private val fallbackPacketModel by lazy {
        Firebase.ai.generativeModel(
            modelName = "gemini-3.5-flash-lite",
            generationConfig = packetConfig(ThinkingLevel.MINIMAL)
        )
    }

    private val quickReviewModel by lazy {
        Firebase.ai.generativeModel(
            modelName = "gemini-3.5-flash-lite",
            generationConfig = reviewConfig(ThinkingLevel.MINIMAL)
        )
    }

    private val primaryChatModel by lazy {
        Firebase.ai.generativeModel(
            modelName = "gemini-4-hydrogen",
            generationConfig = chatConfig(ThinkingLevel.LOW),
            systemInstruction = content {
                text(
                    "You are TEFLPath's AI Job Application Manager and career coach for English teachers. " +
                        "Help automate job applications, evaluate TEFL job fit, tailor CVs and cover letters, " +
                        "and prepare for teaching interviews. Be practical, concise, and encouraging. " +
                        "Never fabricate certificates or employers the user does not have."
                )
            }
        )
    }

    private val fallbackChatModel by lazy {
        Firebase.ai.generativeModel(
            modelName = "gemini-3.5-flash-lite",
            generationConfig = chatConfig(ThinkingLevel.MINIMAL),
            systemInstruction = content {
                text(
                    "You are TEFLPath's AI Job Application Manager and career coach for English teachers. " +
                        "Help automate job applications, evaluate TEFL job fit, tailor CVs and cover letters, " +
                        "and prepare for teaching interviews. Be practical, concise, and encouraging. " +
                        "Never fabricate certificates or employers the user does not have."
                )
            }
        )
    }

    private fun isTransientAiFailure(e: Exception): Boolean {
        if (e is RequestTimeoutException || e is QuotaExceededException) return true
        if (e is ServerException) {
            val msg = e.message.orEmpty().lowercase()
            if ("app check" in msg || NON_TRANSIENT_HTTP_REGEX.containsMatchIn(msg)) return false
            return TRANSIENT_HTTP_REGEX.containsMatchIn(msg) || TRANSIENT_PHRASES.any { it in msg }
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
            Log.w(TAG, "Primary model timed out; failing over to gemini-3.5-flash-lite", e)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            if (!isTransientAiFailure(e)) throw e
            Log.w(TAG, "Primary model transient error; failing over", e)
        }
        return withTimeout(FALLBACK_TIMEOUT_MS) { block(fallback) }
    }

    private fun buildCandidateContext(
        profile: UserProfile,
        certifications: List<Certification>
    ): String {
        val certLines = if (certifications.isEmpty()) {
            "No extra certificate records listed yet."
        } else {
            certifications.joinToString("\n") { c ->
                "- ${c.title} (${c.category}, ${c.hoursCompleted}h, Issuer: ${c.issuer.ifBlank { "Unspecified" }}, Verified: ${c.verified})"
            }
        }
        return """
            Candidate Name: ${profile.fullName.ifBlank { "TEFL Educator" }}
            Primary TEFL Level: ${TeflLevel.fromRaw(profile.teflLevel).label}
            University Degree: ${if (profile.hasDegree) "Yes" else "No"}
            Years Teaching Experience: ${profile.yearsExperience}
            Current Location: ${profile.currentLocation.ifBlank { "Not specified" }}
            Passport Country: ${profile.passportCountry.ifBlank { "Not specified" }}
            Preferred Regions: ${profile.preferredRegions.joinToString(", ").ifBlank { "Any" }}
            Preferred Mode: ${profile.preferredMode}
            Certifications in Vault:
            $certLines
            CV / Resume Summary:
            ${profile.cvSummaryText.ifBlank { "No CV text uploaded yet. Write an adaptable template highlighting the credentials above." }}
        """.trimIndent()
    }

    suspend fun generateApplicationPacket(
        profile: UserProfile,
        certifications: List<Certification>,
        jobTitle: String,
        schoolName: String,
        location: String,
        workMode: String,
        jobDescription: String
    ): Result<AiApplicationPacket> = try {
        val prompt = """
            Prepare a complete automated TEFL job application packet grounded strictly in the candidate profile below.
            Do NOT invent fake degrees, employers, or certificate IDs.

            CANDIDATE:
            ${buildCandidateContext(profile, certifications)}

            TARGET JOB:
            Title: $jobTitle
            Employer / School: $schoolName
            Location: $location ($workMode)
            Description: ${jobDescription.take(2500).ifBlank { "Standard TEFL/ESL teaching role." }}
        """.trimIndent()

        val jsonText = runWithFallback(primaryPacketModel, fallbackPacketModel) { model ->
            val buf = StringBuilder()
            model.generateContentStream(prompt).collect { chunk ->
                buf.append(chunk.text.orEmpty())
            }
            buf.toString()
        }

        if (jsonText.isBlank()) {
            Result.failure(IllegalStateException("AI returned an empty application packet."))
        } else {
            val json = JSONObject(jsonText)
            val strengthsArr = json.optJSONArray("matchedStrengths")
            val strengths = buildList {
                if (strengthsArr != null) {
                    for (i in 0 until strengthsArr.length()) add(strengthsArr.optString(i))
                }
            }.filter { it.isNotBlank() }.take(4)

            val gapsArr = json.optJSONArray("missingGaps")
            val gaps = buildList {
                if (gapsArr != null) {
                    for (i in 0 until gapsArr.length()) add(gapsArr.optString(i))
                }
            }.filter { it.isNotBlank() }.take(3)

            Result.success(
                AiApplicationPacket(
                    coverLetter = json.optString("coverLetter").trim(),
                    tailoredPitch = json.optString("tailoredPitch").trim(),
                    fitSummary = json.optString("fitSummary").trim(),
                    readinessScore = json.optInt("readinessScore", 70).coerceIn(0, 100),
                    matchedStrengths = strengths,
                    missingGaps = gaps
                )
            )
        }
    } catch (e: TimeoutCancellationException) {
        Log.e(TAG, "Application packet timed out", e)
        Result.failure(Exception("AI request timed out. Please try again."))
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        Log.e(TAG, "Application packet failed", e)
        Result.failure(e)
    }

    suspend fun quickReviewNewJobs(
        profile: UserProfile,
        certifications: List<Certification>,
        jobs: List<MatchedJob>
    ): Result<List<JobQuickReview>> = try {
        val batch = jobs.take(10)
        if (batch.isEmpty()) {
            return Result.success(emptyList())
        }
        val jobsText = batch.joinToString("\n---\n") { job ->
            "externalKey: ${job.externalKey}\nTitle: ${job.title}\nCompany: ${job.company}\nLocation: ${job.location} (${job.workMode})\nCert: ${job.requiredCert}\nSnippet: ${job.description.take(280)}"
        }
        val prompt = """
            Quickly review these newly published TEFL job opportunities for the candidate below.
            Return one review per job using the exact externalKey. Keep each summary concise (1 sentence, under 150 chars).

            CANDIDATE:
            ${buildCandidateContext(profile, certifications)}

            NEW JOBS:
            $jobsText
        """.trimIndent()

        val jsonText = withTimeout(PRIMARY_TIMEOUT_MS) {
            val buf = StringBuilder()
            quickReviewModel.generateContentStream(prompt).collect { chunk ->
                buf.append(chunk.text.orEmpty())
            }
            buf.toString()
        }

        if (jsonText.isBlank()) {
            Result.failure(IllegalStateException("AI Job Manager returned an empty review."))
        } else {
            val root = JSONObject(jsonText)
            val arr = root.optJSONArray("reviews")
            val reviews = buildList {
                if (arr != null) {
                    for (i in 0 until arr.length()) {
                        val o = arr.optJSONObject(i) ?: continue
                        val key = o.optString("externalKey").trim()
                        if (key.isBlank()) continue
                        val verdict = AiVerdict.fromRaw(o.optString("verdict")) ?: AiVerdict.GOOD_FIT
                        add(
                            JobQuickReview(
                                externalKey = key,
                                verdict = verdict,
                                priorityRank = o.optInt("priorityRank", 60).coerceIn(0, 100),
                                summary = o.optString("summary").trim().take(240)
                            )
                        )
                    }
                }
            }
            Result.success(reviews)
        }
    } catch (e: TimeoutCancellationException) {
        Log.e(TAG, "Quick job review timed out", e)
        Result.failure(Exception("Automated AI job review timed out."))
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        Log.e(TAG, "Quick job review failed", e)
        Result.failure(e)
    }

    suspend fun streamCoachReply(
        profile: UserProfile,
        certifications: List<Certification>,
        history: List<ChatMessage>,
        userPrompt: String,
        onDelta: (String) -> Unit
    ): Result<String> = try {
        val chatHistory = buildList {
            add(content("user") { text("Here is my TEFL educator profile context:\n${buildCandidateContext(profile, certifications)}") })
            add(content("model") { text("Got it! I have your TEFL credentials, experience, and CV summary ready to help manage and tailor your applications.") })
            for (msg in history.takeLast(8)) {
                add(content(if (msg.isUser) "user" else "model") { text(msg.text) })
            }
        }
        val fullReply = runWithFallback(primaryChatModel, fallbackChatModel) { model ->
            val chat = model.startChat(history = chatHistory)
            val buffer = StringBuilder()
            chat.sendMessageStream(userPrompt).collect { chunk ->
                val delta = chunk.text
                if (!delta.isNullOrEmpty()) {
                    buffer.append(delta)
                    onDelta(buffer.toString())
                }
            }
            buffer.toString()
        }
        if (fullReply.isBlank()) {
            Result.failure(IllegalStateException("AI returned an empty reply."))
        } else {
            Result.success(fullReply)
        }
    } catch (e: TimeoutCancellationException) {
        Log.e(TAG, "Coach chat timed out", e)
        Result.failure(Exception("AI reply timed out. Please try again."))
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        Log.e(TAG, "Coach chat failed", e)
        Result.failure(e)
    }
}
