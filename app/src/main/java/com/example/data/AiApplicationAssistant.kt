package com.example.data

import kotlinx.coroutines.delay

/**
 * Fully offline, on-device job review and application drafting assistant.
 * Runs locally with zero Firebase, zero API keys, and zero external data sharing.
 */
class AiApplicationAssistant {

    suspend fun generateApplicationPacket(
        profile: UserProfile,
        certifications: List<Certification>,
        jobTitle: String,
        schoolName: String,
        location: String,
        workMode: String,
        jobDescription: String
    ): Result<AiApplicationPacket> = runCatching {
        delay(220)
        val teflLabel = TeflLevel.fromRaw(profile.teflLevel).label
        val name = profile.fullName.ifBlank { "TEFL Educator" }
        val descLower = jobDescription.lowercase()

        val strengths = buildList {
            if (profile.teflLevel != TeflLevel.NONE.name) {
                add("Certified with $teflLabel")
            }
            if (profile.yearsExperience > 0L) {
                add("${profile.yearsExperience}+ years of English teaching experience")
            }
            if (profile.hasDegree) {
                add("University degree / postgraduate academic background")
            }
            if (certifications.any { it.issuer.contains("British Council", ignoreCase = true) }) {
                add("Multiple British Council professional teaching credentials")
            }
            if (certifications.any { it.issuer.contains("Cambridge", ignoreCase = true) }) {
                add("Cambridge assessment & curriculum-aligned training")
            }
            if (descLower.contains("igcse") || profile.cvSummaryText.contains("IGCSE", ignoreCase = true)) {
                add("Experience with student-centered & IGCSE/HSSC instruction")
            }
        }.distinct().take(4)

        val gaps = buildList {
            if (profile.cvSummaryText.isBlank()) {
                add("Add CV highlights in Vault to personalize this draft further.")
            }
            if (descLower.contains("ielts") && !profile.cvSummaryText.contains("ielts", ignoreCase = true)) {
                add("Highlight any exam-prep or IELTS familiarity if applicable.")
            }
            if (descLower.contains("native") && !profile.passportCountry.equals("UK", true) && !profile.passportCountry.equals("USA", true)) {
                add("Check employer passport/visa eligibility requirements before applying.")
            }
            if (descLower.contains("video") || descLower.contains("demo")) {
                add("Prepare a short 2-minute ESL intro or demo-lesson clip.")
            }
        }.take(3)

        var score = 56
        if (profile.teflLevel != TeflLevel.NONE.name) score += 14
        if (profile.hasDegree) score += 10
        if (profile.yearsExperience >= 2L) score += 10 else if (profile.yearsExperience == 1L) score += 5
        if (certifications.size >= 3) score += 6
        if (profile.cvSummaryText.isNotBlank()) score += 4
        score = score.coerceIn(35, 96)

        val contactFooter = buildString {
            append(name)
            if (profile.email.isNotBlank()) append("\n${profile.email}")
            if (profile.currentLocation.isNotBlank()) append("\n${profile.currentLocation}")
        }

        val tailoredPitch = buildString {
            append("Hello $schoolName hiring team, I'm $name, an English educator holding a $teflLabel ")
            append("with ${profile.yearsExperience.coerceAtLeast(1L)}+ years of student-centered teaching experience. ")
            append("I'm excited to apply for the $jobTitle role ($location • $workMode) and bring engaging, structured ESL lessons to your learners.")
        }

        val topCertNames = certifications
            .filter { it.category != CertCategory.CV.name }
            .take(4)
            .joinToString(", ") { it.title }
            .ifBlank { teflLabel }

        val coverLetter = """
            Dear $schoolName Hiring Team,

            I am writing to express my strong interest in the $jobTitle position ($location — $workMode). With a $teflLabel certification, ${profile.yearsExperience.coerceAtLeast(1L)}+ years of classroom and virtual teaching experience, and a commitment to student-centered English instruction, I am eager to contribute to your academic team.

            Across my teaching experience, I have designed structured lesson plans, differentiated activities for diverse proficiency levels, and regular assessments that strengthen reading, speaking, and critical-thinking skills. My relevant credentials include: $topCertNames.

            I would welcome the opportunity to discuss how my background aligns with $schoolName's curriculum and learners. Thank you for considering my application—I am available for an interview or demo lesson at your convenience.

            Warm regards,
            $contactFooter
        """.trimIndent()

        val fitSummary = "On-device match evaluation scores your readiness at $score% for $jobTitle at $schoolName, highlighting your $teflLabel credential and ${certifications.size} vault record(s)."

        AiApplicationPacket(
            coverLetter = coverLetter,
            tailoredPitch = tailoredPitch,
            fitSummary = fitSummary,
            readinessScore = score,
            matchedStrengths = strengths.ifEmpty { listOf("TEFL educator profile ready for review") },
            missingGaps = gaps
        )
    }

    suspend fun quickReviewNewJobs(
        profile: UserProfile,
        certifications: List<Certification>,
        jobs: List<MatchedJob>
    ): Result<List<JobQuickReview>> = runCatching {
        val batch = jobs.take(15)
        batch.map { job ->
            val score = job.matchScore.toInt().coerceIn(0, 100)
            val modeMatches = profile.preferredMode == WorkMode.ALL.name || profile.preferredMode == job.workMode
            val priority = (score + (if (modeMatches) 6 else 0) + (if (certifications.size >= 3) 4 else 0)).coerceIn(0, 100)
            val verdict = when {
                priority >= 78 -> AiVerdict.STRONG_FIT
                priority >= 60 -> AiVerdict.GOOD_FIT
                priority >= 42 -> AiVerdict.STRETCH
                else -> AiVerdict.SKIP
            }
            val summary = when (verdict) {
                AiVerdict.STRONG_FIT -> "High match (${job.matchScore}%) for your ${TeflLevel.fromRaw(profile.teflLevel).shortLabel} and ${WorkMode.fromRaw(job.workMode).label.lowercase()} preference—apply early."
                AiVerdict.GOOD_FIT -> "Solid ${job.matchScore}% match worth tailoring your cover letter and saving to Tracker."
                AiVerdict.STRETCH -> "Moderate fit (${job.matchScore}%)—review required cert (${job.requiredCert.ifBlank { "standard TEFL" }}) before applying."
                AiVerdict.SKIP -> "Lower alignment (${job.matchScore}%) with your current profile settings."
            }
            JobQuickReview(
                externalKey = job.externalKey,
                verdict = verdict,
                priorityRank = priority,
                summary = summary
            )
        }
    }

    suspend fun streamCoachReply(
        profile: UserProfile,
        certifications: List<Certification>,
        history: List<ChatMessage>,
        userPrompt: String,
        onDelta: (String) -> Unit
    ): Result<String> = runCatching {
        val q = userPrompt.lowercase()
        val teflLabel = TeflLevel.fromRaw(profile.teflLevel).label
        val name = profile.fullName.ifBlank { "TEFL Educator" }
        val reply = when {
            "interview" in q || "demo" in q -> """
                Here are 3 focused demo-lesson tips tailored for $name:

                1. Start with a 60-second warm-up question that gets the learner speaking right away.
                2. Follow **PPP (Present → Practice → Produce)** so your lesson shows clear structure and pacing.
                3. Keep Teacher Talking Time under 35% and use brief positive correction plus visual prompts (slides or Jamboard).
            """.trimIndent()

            "cv" in q || "resume" in q || "tailor" in q -> """
                Tips to sharpen your CV (${profile.cvFileName.ifBlank { "Vault summary" }}) for international TEFL roles:

                • Lead with **$teflLabel** and your strongest teaching outcomes (exam mastery, ESL reading growth, student-centered instruction).
                • Place your **British Council / Cambridge / Teacher Record** credentials near the top so recruiters spot them in under 10 seconds.
                • Keep bullets action-oriented (e.g., *"Designed differentiated IGCSE lessons..."*) and include your preferred work mode (${WorkMode.fromRaw(profile.preferredMode).label}).
            """.trimIndent()

            "cert" in q || "advantage" in q || "strength" in q -> """
                Your strongest documented advantages (${certifications.size} items in Vault):

                • Primary credential: **$teflLabel**
                • Experience level: **${profile.yearsExperience}+ yrs**
                • Highlight international names first—especially **Teacher Record, British Council, Cambridge, Vrije Universiteit, and FutureLearn** courses—when emailing schools.
            """.trimIndent()

            "salary" in q || "pay" in q || "rate" in q -> """
                Typical TEFL benchmarks vary by region and credential:

                • Online ESL tutoring: typically **$10–$22/hr** starting out, higher with IGCSE/exam-prep specialties.
                • Abroad school roles: package value depends on housing, flights, and visa sponsorship alongside base salary.
                • Save offers in **Tracker** and compare total monthly savings rather than headline salary alone.
            """.trimIndent()

            else -> """
                I'm running in **100% free on-device mode** (no Firebase or API keys needed). Here's how I can help with your profile ($teflLabel • ${certifications.size} Vault records):

                • Ask about **demo-lesson / interview tips**
                • Ask how to **tailor your CV** for remote or abroad roles
                • Ask for your **strongest certification advantages**
                • Switch to **Auto-Apply Packet** above to instantly generate a ready-to-edit cover letter & pitch for any matched job.
            """.trimIndent()
        }
        onDelta(reply)
        reply
    }
}
