package com.example.data

import android.content.Context
import com.example.R
import com.example.core.OperationType
import com.example.core.handleFirestoreError
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await
import java.security.MessageDigest

class FirestoreRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth = Firebase.auth
) {
    constructor(context: Context) : this(
        FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        )
    )

    private fun requireUserId(expectedUserId: String): String {
        val uid = auth.currentUser?.uid
            ?: throw IllegalStateException("User must be signed in with Google before accessing Firestore.")
        check(uid == expectedUserId) { "Signed-in account changed; refusing cross-user operation." }
        return uid
    }

    private fun safeDocId(raw: String): String {
        val digest = MessageDigest.getInstance("SHA-256")
            .digest(raw.toByteArray(Charsets.UTF_8))
        return "j_" + digest.joinToString("") { "%02x".format(it) }.take(28)
    }

    private fun cleanMap(pairs: Map<String, Any?>): Map<String, Any> {
        val result = HashMap<String, Any>(pairs.size)
        for ((k, v) in pairs) {
            if (v != null) {
                result[k] = v
            }
        }
        return result
    }

    // --- USER PROFILE ---
    fun observeProfile(userId: String): Flow<UserProfile?> = flow {
        val path = "users/$userId"
        emitAll(
            db.collection("users").document(userId)
                .snapshots()
                .map { snap ->
                    if (snap.exists()) {
                        snap.toObject(UserProfile::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    } else null
                }
                .catch { error ->
                    val fsError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (fsError == null && error is CancellationException) throw error
                    if (auth.currentUser?.uid == userId) {
                        handleFirestoreError(fsError ?: error, OperationType.GET, path)
                    }
                    throw error
                }
        )
    }

    suspend fun getProfileOnce(userId: String): Result<UserProfile?> {
        val path = "users/$userId"
        return try {
            requireUserId(userId)
            val snap = db.collection("users").document(userId).get().await()
            val profile = if (snap.exists()) {
                snap.toObject(UserProfile::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
            } else null
            Result.success(profile)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.GET, path)
            Result.failure(e)
        }
    }

    suspend fun upsertProfile(userId: String, profile: UserProfile): Result<Unit> {
        val path = "users/$userId"
        return try {
            val uid = requireUserId(userId)
            val docRef = db.collection("users").document(uid)
            val existingSnap = docRef.get().await()

            val fullName = profile.fullName.trim().ifBlank { "TEFL Educator" }.take(100)
            val regions = profile.preferredRegions.map { it.trim() }.filter { it.isNotBlank() }.take(15)
            val mode = WorkMode.entries.firstOrNull { it.name == profile.preferredMode }?.name ?: WorkMode.ALL.name
            val level = TeflLevel.fromRaw(profile.teflLevel).name
            val years = profile.yearsExperience.coerceIn(0L, 60L)
            val fetchHours = profile.autoFetchHours.coerceIn(1L, 168L)
            val minScore = profile.minMatchScore.coerceIn(0L, 100L)

            if (existingSnap.exists()) {
                val updateMap = cleanMap(
                    mapOf(
                        "fullName" to fullName,
                        "email" to profile.email.take(150),
                        "currentLocation" to profile.currentLocation.take(120),
                        "passportCountry" to profile.passportCountry.take(80),
                        "preferredRegions" to regions,
                        "preferredMode" to mode,
                        "teflLevel" to level,
                        "hasDegree" to profile.hasDegree,
                        "yearsExperience" to years,
                        "cvSummaryText" to profile.cvSummaryText.take(8000),
                        "cvFileName" to profile.cvFileName.take(200),
                        "alertsEnabled" to profile.alertsEnabled,
                        "aiJobManagerEnabled" to profile.aiJobManagerEnabled,
                        "autoReviewEnabled" to profile.autoReviewEnabled,
                        "autoFetchHours" to fetchHours,
                        "minMatchScore" to minScore,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
                docRef.update(updateMap).await()
            } else {
                val createMap = cleanMap(
                    mapOf(
                        "userId" to uid,
                        "fullName" to fullName,
                        "email" to profile.email.take(150),
                        "currentLocation" to profile.currentLocation.take(120),
                        "passportCountry" to profile.passportCountry.take(80),
                        "preferredRegions" to regions,
                        "preferredMode" to mode,
                        "teflLevel" to level,
                        "hasDegree" to profile.hasDegree,
                        "yearsExperience" to years,
                        "cvSummaryText" to profile.cvSummaryText.take(8000),
                        "cvFileName" to profile.cvFileName.take(200),
                        "alertsEnabled" to profile.alertsEnabled,
                        "aiJobManagerEnabled" to profile.aiJobManagerEnabled,
                        "autoReviewEnabled" to profile.autoReviewEnabled,
                        "autoFetchHours" to fetchHours,
                        "minMatchScore" to minScore,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
                docRef.set(createMap).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    // --- CERTIFICATIONS & DOCUMENT VAULT ---
    fun observeCertifications(userId: String): Flow<List<Certification>> = flow {
        val path = "users/$userId/certifications"
        emitAll(
            db.collection("users").document(userId).collection("certifications")
                .snapshots()
                .map { snap ->
                    snap.toObjects(Certification::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.createdAt?.seconds ?: 0L }
                }
                .catch { error ->
                    val fsError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (fsError == null && error is CancellationException) throw error
                    if (auth.currentUser?.uid == userId) {
                        handleFirestoreError(fsError ?: error, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    suspend fun getCertificationsOnce(userId: String): Result<List<Certification>> {
        val path = "users/$userId/certifications"
        return try {
            requireUserId(userId)
            val snap = db.collection("users").document(userId).collection("certifications").get().await()
            Result.success(
                snap.toObjects(Certification::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
            )
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.LIST, path)
            Result.failure(e)
        }
    }

    suspend fun saveCertification(userId: String, cert: Certification): Result<Unit> {
        var path = "users/$userId/certifications"
        return try {
            val uid = requireUserId(userId)
            val col = db.collection("users").document(uid).collection("certifications")
            val isUpdate = cert.id.isNotBlank()
            val docRef = if (isUpdate) col.document(cert.id) else col.document()
            path = docRef.path

            val title = cert.title.trim().ifBlank { "Certificate" }.take(120)
            val issuer = cert.issuer.trim().take(120)
            val category = CertCategory.fromRaw(cert.category).name
            val hours = cert.hoursCompleted.coerceIn(0L, 5000L)
            val sizeBytes = cert.documentSizeBytes.coerceIn(0L, 50_000_000L)

            val common = mapOf(
                "title" to title,
                "issuer" to issuer,
                "category" to category,
                "credentialId" to cert.credentialId.trim().take(100),
                "hoursCompleted" to hours,
                "issueDate" to cert.issueDate.trim().take(30),
                "expiryDate" to cert.expiryDate.trim().take(30),
                "documentFileName" to cert.documentFileName.take(200),
                "documentMimeType" to cert.documentMimeType.take(120),
                "documentSizeBytes" to sizeBytes,
                "localDocumentPath" to cert.localDocumentPath.take(500),
                "notes" to cert.notes.trim().take(1000),
                "verified" to cert.verified,
                "updatedAt" to FieldValue.serverTimestamp()
            )
            if (isUpdate) {
                docRef.update(cleanMap(common)).await()
            } else {
                val payload = common.toMutableMap().apply {
                    put("userId", uid)
                    put("createdAt", FieldValue.serverTimestamp())
                }
                docRef.set(cleanMap(payload)).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun deleteCertification(userId: String, certId: String): Result<Unit> {
        val path = "users/$userId/certifications/$certId"
        return try {
            val uid = requireUserId(userId)
            require(certId.isNotBlank())
            db.collection("users").document(uid).collection("certifications").document(certId).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    // --- JOB APPLICATIONS ---
    fun observeApplications(userId: String): Flow<List<JobApplication>> = flow {
        val path = "users/$userId/applications"
        emitAll(
            db.collection("users").document(userId).collection("applications")
                .snapshots()
                .map { snap ->
                    snap.toObjects(JobApplication::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.updatedAt?.seconds ?: it.createdAt?.seconds ?: 0L }
                }
                .catch { error ->
                    val fsError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (fsError == null && error is CancellationException) throw error
                    if (auth.currentUser?.uid == userId) {
                        handleFirestoreError(fsError ?: error, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    suspend fun saveApplication(userId: String, app: JobApplication): Result<String> {
        var path = "users/$userId/applications"
        return try {
            val uid = requireUserId(userId)
            val col = db.collection("users").document(uid).collection("applications")
            val isUpdate = app.id.isNotBlank()
            val docRef = if (isUpdate) col.document(app.id) else col.document()
            path = docRef.path

            val safeMode = when (app.workMode) {
                WorkMode.ABROAD.name, WorkMode.HYBRID.name -> app.workMode
                else -> WorkMode.REMOTE.name
            }
            val safeStatus = ApplicationStatus.fromRaw(app.status).name
            val common = mapOf(
                "jobTitle" to app.jobTitle.trim().ifBlank { "TEFL Teacher" }.take(160),
                "schoolName" to app.schoolName.trim().ifBlank { "International School" }.take(140),
                "location" to app.location.trim().take(120),
                "workMode" to safeMode,
                "salaryText" to app.salaryText.trim().take(100),
                "applyUrl" to app.applyUrl.trim().take(500),
                "source" to app.source.trim().take(80),
                "requiredCert" to app.requiredCert.trim().take(80),
                "matchScore" to app.matchScore.coerceIn(0L, 100L),
                "status" to safeStatus,
                "coverLetter" to app.coverLetter.take(8000),
                "tailoredPitch" to app.tailoredPitch.take(2000),
                "notes" to app.notes.take(2000),
                "appliedDateLabel" to app.appliedDateLabel.take(40),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            if (isUpdate) {
                docRef.update(cleanMap(common)).await()
            } else {
                val payload = common.toMutableMap().apply {
                    put("userId", uid)
                    if (app.externalJobKey.isNotBlank()) {
                        put("externalJobKey", app.externalJobKey.take(200))
                    }
                    put("createdAt", FieldValue.serverTimestamp())
                }
                docRef.set(cleanMap(payload)).await()
            }
            Result.success(docRef.id)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun updateApplicationStatus(
        userId: String,
        appId: String,
        status: ApplicationStatus,
        appliedDateLabel: String? = null
    ): Result<Unit> {
        val path = "users/$userId/applications/$appId"
        return try {
            val uid = requireUserId(userId)
            val updates = mutableMapOf<String, Any>(
                "status" to status.name,
                "updatedAt" to FieldValue.serverTimestamp()
            )
            if (!appliedDateLabel.isNullOrBlank()) {
                updates["appliedDateLabel"] = appliedDateLabel.take(40)
            }
            db.collection("users").document(uid).collection("applications").document(appId)
                .update(updates)
                .await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun deleteApplication(userId: String, appId: String): Result<Unit> {
        val path = "users/$userId/applications/$appId"
        return try {
            val uid = requireUserId(userId)
            db.collection("users").document(uid).collection("applications").document(appId).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    // --- MATCHED JOBS ---
    fun observeMatchedJobs(userId: String): Flow<List<MatchedJob>> = flow {
        val path = "users/$userId/matchedJobs"
        emitAll(
            db.collection("users").document(userId).collection("matchedJobs")
                .snapshots()
                .map { snap ->
                    snap.toObjects(MatchedJob::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedWith(
                            compareByDescending<MatchedJob> { if (it.aiReviewed) it.aiPriorityRank else it.matchScore }
                                .thenByDescending { it.updatedAt?.seconds ?: 0L }
                        )
                }
                .catch { error ->
                    val fsError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (fsError == null && error is CancellationException) throw error
                    if (auth.currentUser?.uid == userId) {
                        handleFirestoreError(fsError ?: error, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    suspend fun getMatchedJobsOnce(userId: String): Result<List<MatchedJob>> {
        val path = "users/$userId/matchedJobs"
        return try {
            requireUserId(userId)
            val snap = db.collection("users").document(userId).collection("matchedJobs").get().await()
            Result.success(
                snap.toObjects(MatchedJob::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
            )
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.LIST, path)
            Result.failure(e)
        }
    }

    /**
     * Upserts newly fetched jobs and returns only those that did not exist previously.
     */
    suspend fun upsertFetchedJobs(userId: String, fetched: List<MatchedJob>): Result<List<MatchedJob>> {
        val basePath = "users/$userId/matchedJobs"
        return try {
            val uid = requireUserId(userId)
            val col = db.collection("users").document(uid).collection("matchedJobs")
            val existingSnap = col.get().await()
            val existingByKey = existingSnap.documents.associateBy { it.getString("externalKey") ?: it.id }

            val newlyCreated = mutableListOf<MatchedJob>()
            for (job in fetched) {
                val docId = safeDocId(job.externalKey)
                val safeMode = when (job.workMode) {
                    WorkMode.ABROAD.name, WorkMode.HYBRID.name -> job.workMode
                    else -> WorkMode.REMOTE.name
                }
                val safeReasons = job.matchReasons.map { it.take(120) }.take(10)
                val existingDoc = existingByKey[job.externalKey]

                if (existingDoc != null) {
                    existingDoc.reference.update(
                        cleanMap(
                            mapOf(
                                "title" to job.title.take(180),
                                "company" to job.company.take(140),
                                "location" to job.location.take(140),
                                "workMode" to safeMode,
                                "salaryText" to job.salaryText.take(100),
                                "description" to job.description.take(4000),
                                "applyUrl" to job.applyUrl.take(500),
                                "source" to job.source.take(80),
                                "requiredCert" to job.requiredCert.take(80),
                                "matchScore" to job.matchScore.coerceIn(0L, 100L),
                                "matchReasons" to safeReasons,
                                "publishedLabel" to job.publishedLabel.take(60),
                                "updatedAt" to FieldValue.serverTimestamp()
                            )
                        )
                    ).await()
                } else {
                    val payload = cleanMap(
                        mapOf(
                            "userId" to uid,
                            "externalKey" to job.externalKey.take(200),
                            "title" to job.title.take(180),
                            "company" to job.company.take(140),
                            "location" to job.location.take(140),
                            "workMode" to safeMode,
                            "salaryText" to job.salaryText.take(100),
                            "description" to job.description.take(4000),
                            "applyUrl" to job.applyUrl.take(500),
                            "source" to job.source.take(80),
                            "requiredCert" to job.requiredCert.take(80),
                            "matchScore" to job.matchScore.coerceIn(0L, 100L),
                            "matchReasons" to safeReasons,
                            "seen" to false,
                            "applied" to false,
                            "aiReviewed" to false,
                            "aiVerdict" to "",
                            "aiReviewSummary" to "",
                            "aiPriorityRank" to 0L,
                            "publishedLabel" to job.publishedLabel.take(60),
                            "createdAt" to FieldValue.serverTimestamp(),
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    )
                    col.document(docId).set(payload).await()
                    newlyCreated.add(job.copy(id = docId, userId = uid))
                }
            }
            Result.success(newlyCreated)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, basePath)
            Result.failure(e)
        }
    }

    suspend fun applyAiReviews(userId: String, reviews: List<JobQuickReview>): Result<Unit> {
        val basePath = "users/$userId/matchedJobs"
        return try {
            val uid = requireUserId(userId)
            val col = db.collection("users").document(uid).collection("matchedJobs")
            val existingSnap = col.get().await()
            val docByKey = existingSnap.documents.associateBy { it.getString("externalKey") ?: it.id }

            for (review in reviews) {
                val doc = docByKey[review.externalKey] ?: continue
                doc.reference.update(
                    mapOf(
                        "aiReviewed" to true,
                        "aiVerdict" to review.verdict.name,
                        "aiReviewSummary" to review.summary.trim().take(600),
                        "aiPriorityRank" to review.priorityRank.coerceIn(0, 100).toLong(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, basePath)
            Result.failure(e)
        }
    }

    suspend fun markJobSeen(userId: String, jobId: String): Result<Unit> {
        val path = "users/$userId/matchedJobs/$jobId"
        return try {
            val uid = requireUserId(userId)
            db.collection("users").document(uid).collection("matchedJobs").document(jobId)
                .update(mapOf("seen" to true, "updatedAt" to FieldValue.serverTimestamp()))
                .await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun markJobApplied(userId: String, jobId: String): Result<Unit> {
        val path = "users/$userId/matchedJobs/$jobId"
        return try {
            val uid = requireUserId(userId)
            db.collection("users").document(uid).collection("matchedJobs").document(jobId)
                .update(mapOf("seen" to true, "applied" to true, "updatedAt" to FieldValue.serverTimestamp()))
                .await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    /**
     * Permanently deletes all user-owned Firestore documents (certifications, applications,
     * matched jobs, and profile) to satisfy in-app account deletion requirements.
     */
    suspend fun deleteAllUserData(userId: String): Result<Unit> {
        val path = "users/$userId"
        return try {
            val uid = requireUserId(userId)
            val userDoc = db.collection("users").document(uid)
            val subcollections = listOf("certifications", "applications", "matchedJobs")
            for (sub in subcollections) {
                val snap = userDoc.collection(sub).get().await()
                val chunks = snap.documents.chunked(400)
                for (chunk in chunks) {
                    val batch = db.batch()
                    for (doc in chunk) {
                        batch.delete(doc.reference)
                    }
                    batch.commit().await()
                }
            }
            userDoc.delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    /**
     * Fetches profile, certifications, applications, and matched jobs into Firestore's
     * persistent on-device cache so the app remains readable and editable offline.
     */
    suspend fun warmOfflineCache(userId: String): Result<Int> {
        val path = "users/$userId"
        return try {
            val uid = requireUserId(userId)
            val userDoc = db.collection("users").document(uid)
            val profileSnap = userDoc.get().await()
            val certsSnap = userDoc.collection("certifications").get().await()
            val appsSnap = userDoc.collection("applications").get().await()
            val jobsSnap = userDoc.collection("matchedJobs").get().await()
            val total = (if (profileSnap.exists()) 1 else 0) +
                certsSnap.size() +
                appsSnap.size() +
                jobsSnap.size()
            Result.success(total)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.GET, path)
            Result.failure(e)
        }
    }
}
