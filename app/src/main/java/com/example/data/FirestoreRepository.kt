package com.example.data

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.util.Base64
import com.example.R
import com.google.firebase.Timestamp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.auth
import com.google.firebase.Firebase
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext
import java.io.ByteArrayOutputStream
import java.io.File
import java.io.FileOutputStream
import java.util.UUID

class FirestoreRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth = Firebase.auth
) {
    constructor(context: Context) : this(
        FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        )
    )

    private fun requireUserId(): String {
        return auth.currentUser?.uid
            ?: throw IllegalStateException("User must be signed in with Google before accessing Firestore.")
    }

    fun observeProfile(userId: String): Flow<UserProfile?> = flow {
        if (userId.isBlank()) {
            emit(null)
            return@flow
        }
        val path = "users/$userId"
        emitAll(
            db.collection("users").document(userId)
                .snapshots()
                .map { snapshot ->
                    if (snapshot.exists()) {
                        snapshot.toObject(UserProfile::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    } else {
                        null
                    }
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val exceptionToLog = firestoreError ?: (error as? Exception)
                    if (exceptionToLog != null && auth.currentUser?.uid == userId) {
                        handleFirestoreError(exceptionToLog, OperationType.GET, path)
                    }
                    throw error
                }
        )
    }

    fun observeProjects(userId: String): Flow<List<CreativeProject>> = flow {
        if (userId.isBlank()) {
            emit(emptyList())
            return@flow
        }
        val path = "users/$userId/projects"
        emitAll(
            db.collection("users").document(userId).collection("projects")
                .orderBy("updatedAt", Query.Direction.DESCENDING)
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(CreativeProject::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val exceptionToLog = firestoreError ?: (error as? Exception)
                    if (exceptionToLog != null && auth.currentUser?.uid == userId) {
                        handleFirestoreError(exceptionToLog, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    fun observeCharacters(userId: String): Flow<List<SavedCharacter>> = flow {
        if (userId.isBlank()) {
            emit(emptyList())
            return@flow
        }
        val path = "users/$userId/characters"
        emitAll(
            db.collection("users").document(userId).collection("characters")
                .orderBy("createdAt", Query.Direction.DESCENDING)
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(SavedCharacter::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val exceptionToLog = firestoreError ?: (error as? Exception)
                    if (exceptionToLog != null && auth.currentUser?.uid == userId) {
                        handleFirestoreError(exceptionToLog, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    fun observeNotifications(userId: String): Flow<List<AppNotification>> = flow {
        if (userId.isBlank()) {
            emit(emptyList())
            return@flow
        }
        val path = "users/$userId/notifications"
        emitAll(
            db.collection("users").document(userId).collection("notifications")
                .orderBy("createdAt", Query.Direction.DESCENDING)
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(AppNotification::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val exceptionToLog = firestoreError ?: (error as? Exception)
                    if (exceptionToLog != null && auth.currentUser?.uid == userId) {
                        handleFirestoreError(exceptionToLog, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    suspend fun ensureInitialProfile(user: FirebaseUser): Result<Unit> {
        val uid = user.uid
        val docPath = "users/$uid"
        return try {
            val currentUid = requireUserId()
            check(currentUid == uid) { "Authenticated user mismatch." }
            val docRef = db.collection("users").document(uid)
            val snapshot = docRef.get().await()
            if (!snapshot.exists()) {
                val rawName = user.displayName?.trim().orEmpty().ifBlank { "RS Creator" }.take(80)
                val sanitizedUsername = rawName.lowercase()
                    .replace(Regex("[^a-z0-9_]"), "_")
                    .trim('_')
                    .ifBlank { "creator_${uid.take(6)}" }
                    .let { if (it.length < 3) "${it}_rs" else it }
                    .take(30)
                val avatar = user.photoUrl?.toString()?.take(600)

                val payload = mapOf(
                    "userId" to uid,
                    "displayName" to rawName,
                    "username" to sanitizedUsername,
                    "avatarUrl" to avatar,
                    "planTier" to PlanTier.FREE.name,
                    "profileComplete" to false,
                    "loginAlertsEnabled" to true,
                    "publicCreatorProfile" to false,
                    "aiHistoryEnabled" to true,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                ).filterValues { it != null }
                docRef.set(payload).await()

                // Seed welcome notification
                addNotificationInternal(
                    uid = uid,
                    title = "Welcome to RS Editor",
                    message = "Your 23 AI creative studios and cloud gallery are ready.",
                    category = NotificationCategory.SYSTEM
                )
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun saveProfileSetup(
        displayName: String,
        username: String,
        bio: String?,
        avatarUrl: String?
    ): Result<Unit> {
        var docPath = "users/unknown"
        return try {
            val uid = requireUserId()
            docPath = "users/$uid"
            val cleanName = displayName.trim().take(80)
            val cleanUsername = username.trim().removePrefix("@").lowercase()
                .replace(Regex("[^a-z0-9_.]"), "_")
                .take(30)
            require(cleanName.isNotEmpty()) { "Display name cannot be empty." }
            require(cleanUsername.length >= 3) { "Username must be at least 3 characters." }

            val cleanBio = bio?.trim()?.take(240)?.ifBlank { null }
            val cleanAvatar = avatarUrl?.trim()?.take(600)?.ifBlank { null }

            val docRef = db.collection("users").document(uid)
            val snapshot = docRef.get().await()
            if (snapshot.exists()) {
                val updates = mutableMapOf<String, Any>(
                    "displayName" to cleanName,
                    "username" to cleanUsername,
                    "profileComplete" to true,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                if (cleanBio != null) updates["bio"] = cleanBio
                if (cleanAvatar != null) updates["avatarUrl"] = cleanAvatar
                docRef.update(updates).await()
            } else {
                val payload = mapOf(
                    "userId" to uid,
                    "displayName" to cleanName,
                    "username" to cleanUsername,
                    "bio" to cleanBio,
                    "avatarUrl" to cleanAvatar,
                    "planTier" to PlanTier.FREE.name,
                    "profileComplete" to true,
                    "loginAlertsEnabled" to true,
                    "publicCreatorProfile" to false,
                    "aiHistoryEnabled" to true,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                ).filterValues { it != null }
                docRef.set(payload).await()
            }
            addNotificationInternal(
                uid = uid,
                title = "Creator Profile Updated",
                message = "Profile saved as @$cleanUsername.",
                category = NotificationCategory.ACCOUNT
            )
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun updateSecuritySettings(
        loginAlertsEnabled: Boolean,
        publicCreatorProfile: Boolean,
        aiHistoryEnabled: Boolean
    ): Result<Unit> {
        var docPath = "users/unknown"
        return try {
            val uid = requireUserId()
            docPath = "users/$uid"
            db.collection("users").document(uid).update(
                mapOf(
                    "loginAlertsEnabled" to loginAlertsEnabled,
                    "publicCreatorProfile" to publicCreatorProfile,
                    "aiHistoryEnabled" to aiHistoryEnabled,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun updatePlanTier(tier: PlanTier): Result<Unit> {
        var docPath = "users/unknown"
        return try {
            val uid = requireUserId()
            docPath = "users/$uid"
            db.collection("users").document(uid).update(
                mapOf(
                    "planTier" to tier.name,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            addNotificationInternal(
                uid = uid,
                title = "Plan Preview Selected: ${tier.displayName}",
                message = tier.monthlyCredits,
                category = NotificationCategory.ACCOUNT
            )
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun saveProject(
        filesDir: File,
        title: String,
        studio: AiStudioSpec,
        prompt: String,
        enhancedPrompt: String?,
        styleTag: String?,
        outputText: String,
        generatedBitmap: Bitmap?
    ): Result<String> {
        var docPath = "users/unknown/projects"
        return try {
            val uid = requireUserId()
            val projectId = "proj_${UUID.randomUUID().toString().replace("-", "").take(16)}"
            val docRef = db.collection("users").document(uid).collection("projects").document(projectId)
            docPath = docRef.path

            val cleanTitle = title.trim().ifBlank { studio.shortTitle }.take(140)
            val cleanPrompt = prompt.trim().ifBlank { "Untitled prompt" }.take(4000)
            val cleanOutput = outputText.trim().take(24000)
            val cleanEnhanced = enhancedPrompt?.trim()?.take(4000)?.ifBlank { null }
            val cleanStyle = styleTag?.trim()?.take(64)?.ifBlank { null }

            var savedLocalPath: String? = null
            var previewBase64: String? = null

            if (generatedBitmap != null) {
                val (path, thumbB64) = persistBitmapAndThumbnail(filesDir, projectId, generatedBitmap)
                savedLocalPath = path.take(500)
                if (thumbB64 != null && thumbB64.length <= 180000) {
                    previewBase64 = thumbB64
                }
            }

            val payload = mapOf(
                "userId" to uid,
                "title" to cleanTitle,
                "studioId" to studio.id.take(64),
                "studioName" to studio.title.take(80),
                "category" to studio.category.label.take(40),
                "prompt" to cleanPrompt,
                "enhancedPrompt" to cleanEnhanced,
                "styleTag" to cleanStyle,
                "outputText" to cleanOutput,
                "previewBase64" to previewBase64,
                "localImagePath" to savedLocalPath,
                "favorite" to false,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            ).filterValues { it != null }

            docRef.set(payload).await()
            addNotificationInternal(
                uid = uid,
                title = "Saved to Gallery",
                message = "$cleanTitle created in ${studio.shortTitle}.",
                category = NotificationCategory.CREATION
            )
            Result.success(projectId)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun toggleFavoriteProject(projectId: String, newFavorite: Boolean): Result<Unit> {
        var docPath = "users/unknown/projects/$projectId"
        return try {
            val uid = requireUserId()
            require(projectId.isNotBlank()) { "Project ID cannot be blank." }
            docPath = "users/$uid/projects/$projectId"
            db.collection("users").document(uid).collection("projects").document(projectId)
                .update(
                    mapOf(
                        "favorite" to newFavorite,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun deleteProject(project: CreativeProject): Result<Unit> {
        var docPath = "users/unknown/projects/${project.id}"
        return try {
            val uid = requireUserId()
            require(project.id.isNotBlank()) { "Project ID cannot be blank." }
            docPath = "users/$uid/projects/${project.id}"
            db.collection("users").document(uid).collection("projects").document(project.id)
                .delete().await()
            project.localImagePath?.let { path ->
                runCatching { File(path).delete() }
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, docPath)
            Result.failure(e)
        }
    }

    suspend fun saveCharacter(
        name: String,
        archetype: String,
        appearance: String,
        personality: String,
        stylePreset: String,
        backstory: String?
    ): Result<Unit> {
        var docPath = "users/unknown/characters"
        return try {
            val uid = requireUserId()
            val charId = "char_${UUID.randomUUID().toString().replace("-", "").take(16)}"
            val docRef = db.collection("users").document(uid).collection("characters").document(charId)
            docPath = docRef.path

            val cleanName = name.trim().take(80)
            val cleanArchetype = archetype.trim().take(80)
            val cleanAppearance = appearance.trim().take(1500)
            val cleanPersonality = personality.trim().take(800)
            val cleanStyle = stylePreset.trim().ifBlank { "3D" }.take(60)
            val cleanBackstory = backstory?.trim()?.take(1500)?.ifBlank { null }

            require(cleanName.isNotEmpty()) { "Character name is required." }
            require(cleanArchetype.isNotEmpty()) { "Character archetype is required." }
            require(cleanAppearance.isNotEmpty()) { "Character appearance is required." }
            require(cleanPersonality.isNotEmpty()) { "Character personality is required." }

            val payload = mapOf(
                "userId" to uid,
                "name" to cleanName,
                "archetype" to cleanArchetype,
                "appearance" to cleanAppearance,
                "personality" to cleanPersonality,
                "stylePreset" to cleanStyle,
                "backstory" to cleanBackstory,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            ).filterValues { it != null }

            docRef.set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun deleteCharacter(characterId: String): Result<Unit> {
        var docPath = "users/unknown/characters/$characterId"
        return try {
            val uid = requireUserId()
            require(characterId.isNotBlank()) { "Character ID cannot be blank." }
            docPath = "users/$uid/characters/$characterId"
            db.collection("users").document(uid).collection("characters").document(characterId)
                .delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, docPath)
            Result.failure(e)
        }
    }

    suspend fun markNotificationRead(notificationId: String): Result<Unit> {
        var docPath = "users/unknown/notifications/$notificationId"
        return try {
            val uid = requireUserId()
            require(notificationId.isNotBlank()) { "Notification ID cannot be blank." }
            docPath = "users/$uid/notifications/$notificationId"
            db.collection("users").document(uid).collection("notifications").document(notificationId)
                .update(
                    mapOf(
                        "unread" to false,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun markAllNotificationsRead(notifications: List<AppNotification>): Result<Unit> {
        var docPath = "users/unknown/notifications"
        return try {
            val uid = requireUserId()
            docPath = "users/$uid/notifications"
            val unreadItems = notifications.filter { it.unread && it.id.isNotBlank() }
            if (unreadItems.isEmpty()) return Result.success(Unit)
            val batch = db.batch()
            unreadItems.forEach { item ->
                val ref = db.collection("users").document(uid).collection("notifications").document(item.id)
                batch.update(
                    ref,
                    mapOf("unread" to false, "updatedAt" to FieldValue.serverTimestamp())
                )
            }
            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    private suspend fun addNotificationInternal(
        uid: String,
        title: String,
        message: String,
        category: NotificationCategory
    ) {
        runCatching {
            val notifId = "notif_${UUID.randomUUID().toString().replace("-", "").take(16)}"
            db.collection("users").document(uid).collection("notifications").document(notifId)
                .set(
                    mapOf(
                        "userId" to uid,
                        "title" to title.take(120),
                        "message" to message.take(500),
                        "category" to category.name,
                        "unread" to true,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
        }
    }

    private suspend fun persistBitmapAndThumbnail(
        filesDir: File,
        projectId: String,
        bitmap: Bitmap
    ): Pair<String, String?> = withContext(Dispatchers.IO) {
        val dir = File(filesDir, "creations").apply { mkdirs() }
        val file = File(dir, "$projectId.jpg")
        FileOutputStream(file).use { out ->
            bitmap.compress(Bitmap.CompressFormat.JPEG, 92, out)
        }

        val maxDim = 320
        val scale = minOf(maxDim.toFloat() / bitmap.width, maxDim.toFloat() / bitmap.height, 1f)
        val thumbW = (bitmap.width * scale).toInt().coerceAtLeast(1)
        val thumbH = (bitmap.height * scale).toInt().coerceAtLeast(1)
        val scaled = if (scale < 1f) Bitmap.createScaledBitmap(bitmap, thumbW, thumbH, true) else bitmap

        val baos = ByteArrayOutputStream()
        scaled.compress(Bitmap.CompressFormat.JPEG, 68, baos)
        if (scaled !== bitmap) scaled.recycle()

        val bytes = baos.toByteArray()
        val encoded = if (bytes.size <= 125_000) {
            Base64.encodeToString(bytes, Base64.NO_WRAP)
        } else {
            null
        }
        file.absolutePath to encoded
    }

    companion object {
        fun decodeProjectBitmap(project: CreativeProject): Bitmap? {
            project.localImagePath?.let { path ->
                val file = File(path)
                if (file.exists()) {
                    BitmapFactory.decodeFile(path)?.let { return it }
                }
            }
            project.previewBase64?.let { b64 ->
                runCatching {
                    val bytes = Base64.decode(b64, Base64.DEFAULT)
                    BitmapFactory.decodeByteArray(bytes, 0, bytes.size)
                }.getOrNull()?.let { return it }
            }
            return null
        }
    }
}
