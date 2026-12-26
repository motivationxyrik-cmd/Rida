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
        jobDescription: String,
        category: OpportunityCategory = OpportunityCategory.TEACHING
    ): Result<AiApplicationPacket> = runCatching {
        delay(160)
        val teflLabel = TeflLevel.fromRaw(profile.teflLevel).label
        val name = profile.fullName.ifBlank { "Rida Qureshi" }
        val descLower = jobDescription.lowercase()
        val expYears = profile.yearsExperience.coerceAtLeast(1L)

        val strengths = buildList {
            when (category) {
                OpportunityCategory.SCHOLARSHIP -> {
                    if (profile.hasDegree) add("University degree aligned with Master's admission")
                    add("$expYears+ yrs academic & teaching leadership experience")
                    if (certifications.size >= 3) add("${certifications.size} verified academic & professional certificates")
                    if (profile.cvSummaryText.contains("IGCSE", ignoreCase = true)) add("International Cambridge / British Council exposure")
                }
                OpportunityCategory.CALL_CENTER -> {
                    add("Strong spoken & written English proficiency")
                    add("$expYears+ yrs active communication & problem-solving experience")
                    add("Comfortable with Zoom, digital platforms & client records")
                    if (profile.hasDegree) add("University-educated communication skills")
                }
                OpportunityCategory.HR -> {
                    add("Student/staff records coordination & administrative leadership")
                    add("Stage Secretary & coordinator experience from academic institutions")
                    add("MS Word, Excel, Google Docs & virtual interviewing proficiency")
                    if (profile.hasDegree) add("Degree & international professional training credentials")
                }
                OpportunityCategory.TEACHING -> {
                    if (profile.teflLevel != TeflLevel.NONE.name) add("Certified with $teflLabel")
                    add("$expYears+ years of English teaching experience")
                    if (profile.hasDegree) add("University degree / postgraduate academic background")
                    if (certifications.any { it.issuer.contains("British Council", ignoreCase = true) }) {
                        add("Multiple British Council professional teaching credentials")
                    }
                    if (descLower.contains("igcse") || profile.cvSummaryText.contains("IGCSE", ignoreCase = true)) {
                        add("Experience with student-centered & IGCSE/HSSC instruction")
                    }
                }
            }
        }.distinct().take(4)

        val gaps = buildList {
            if (profile.cvSummaryText.isBlank()) add("Add CV highlights in Vault to personalize this draft further.")
            when (category) {
                OpportunityCategory.SCHOLARSHIP -> {
                    add("Verify official deadline, transcripts & English test (IELTS/TOEFL) requirements.")
                    add("Attach 2 academic/employer recommendation letters before submitting.")
                }
                OpportunityCategory.CALL_CENTER -> {
                    add("Confirm shift timezone, internet speed, and headset requirements.")
                }
                OpportunityCategory.HR -> {
                    add("Highlight recruiting, scheduling, or Excel tracking metrics in your final submission.")
                }
                OpportunityCategory.TEACHING -> {
                    if (descLower.contains("video") || descLower.contains("demo")) {
                        add("Prepare a short 2-minute ESL intro or demo-lesson clip.")
                    }
                }
            }
        }.take(3)

        var score = 58
        if (profile.teflLevel != TeflLevel.NONE.name) score += 12
        if (profile.hasDegree) score += 10
        if (expYears >= 2L) score += 10 else score += 5
        if (certifications.size >= 3) score += 6
        if (profile.cvSummaryText.isNotBlank()) score += 4
        score = score.coerceIn(40, 96)

        val contactFooter = buildString {
            append(name)
            if (profile.email.isNotBlank()) append("\n${profile.email}")
            if (profile.currentLocation.isNotBlank()) append("\n${profile.currentLocation}")
        }

        val topCertNames = certifications
            .filter { it.category != CertCategory.CV.name }
            .take(4)
            .joinToString(", ") { it.title }
            .ifBlank { teflLabel }

        val tailoredPitch = when (category) {
            OpportunityCategory.SCHOLARSHIP ->
                "Statement opening: I am $name from ${profile.passportCountry.ifBlank { "Pakistan" }}, an educator with $expYears+ years of teaching experience applying for $jobTitle ($schoolName). I aim to deepen my academic research and bring global educational impact back to my community."
            OpportunityCategory.CALL_CENTER ->
                "Hello $schoolName hiring team, I'm $name, a fluent English communicator with $expYears+ years of live interaction, presentation, and problem-solving experience. I'm excited to apply for $jobTitle ($location • $workMode) and deliver fast, empathetic customer support."
            OpportunityCategory.HR ->
                "Hello $schoolName hiring team, I'm $name, bringing $expYears+ years of coordination, documentation, and people-focused leadership experience. I'm eager to apply for $jobTitle ($location • $workMode) and support your team's recruitment and operations."
            OpportunityCategory.TEACHING ->
                "Hello $schoolName hiring team, I'm $name, an English educator holding a $teflLabel with $expYears+ years of student-centered teaching experience. I'm excited to apply for $jobTitle ($location • $workMode) and bring engaging ESL lessons to your learners."
        }

        val coverLetter = when (category) {
            OpportunityCategory.SCHOLARSHIP -> """
                Dear $schoolName Scholarship Selection Committee,

                I am honored to submit my application for the $jobTitle ($location). As a dedicated educator and graduate from ${profile.passportCountry.ifBlank { "Pakistan" }} with $expYears+ years of classroom and virtual teaching experience, I am committed to advancing my academic expertise through an international Master's program.

                Throughout my career, I have mentored diverse learners across national and Cambridge-aligned curricula while continuously pursuing global credentials including: $topCertNames.

                This scholarship will enable me to contribute meaningfully to $schoolName's academic community and return equipped to strengthen education standards and student outcomes. Thank you for considering my application.

                Sincerely,
                $contactFooter
            """.trimIndent()
            OpportunityCategory.CALL_CENTER -> """
                Dear $schoolName Hiring Team,

                I am writing to apply for the $jobTitle position ($location — $workMode). As a fluent English communicator with $expYears+ years of experience guiding students, parents, and teams in both in-person and virtual settings, I excel at listening carefully, resolving inquiries calmly, and delivering clear, empathetic service.

                I am proficient with digital tools including MS Office, Google Docs, Zoom, and structured record management, allowing me to document interactions accurately and meet response targets reliably.

                Thank you for considering my application. I am available for a voice assessment or interview at your convenience.

                Best regards,
                $contactFooter
            """.trimIndent()
            OpportunityCategory.HR -> """
                Dear $schoolName Hiring Team,

                I am excited to apply for the $jobTitle role ($location — $workMode). With $expYears+ years of experience in academic coordination, student/staff records management, scheduling, and stakeholder communication, I bring strong organizational rigor and a people-first mindset.

                Alongside my practical coordination background, I hold international credentials including $topCertNames and am comfortable managing digital workflows across MS Excel, Word, Google Docs, and virtual interviewing platforms.

                I would welcome the opportunity to discuss how I can support $schoolName's recruitment, onboarding, and team operations.

                Warm regards,
                $contactFooter
            """.trimIndent()
            OpportunityCategory.TEACHING -> """
                Dear $schoolName Hiring Team,

                I am writing to express my strong interest in the $jobTitle position ($location — $workMode). With a $teflLabel certification, $expYears+ years of classroom and virtual teaching experience, and a commitment to student-centered English instruction, I am eager to contribute to your academic team.

                Across my teaching experience, I have designed structured lesson plans, differentiated activities for diverse proficiency levels, and regular assessments that strengthen reading, speaking, and critical-thinking skills. My relevant credentials include: $topCertNames.

                I would welcome the opportunity to discuss how my background aligns with $schoolName's curriculum and learners. Thank you for considering my application—I am available for an interview or demo lesson at your convenience.

                Warm regards,
                $contactFooter
            """.trimIndent()
        }

        val fitSummary = "On-device ${category.label} draft ready ($score% readiness) for $jobTitle at $schoolName. Open the official portal link to submit, then mark Applied in Tracker."

        AiApplicationPacket(
            coverLetter = coverLetter,
            tailoredPitch = tailoredPitch,
            fitSummary = fitSummary,
            readinessScore = score,
            matchedStrengths = strengths.ifEmpty { listOf("Profile ready for review") },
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
