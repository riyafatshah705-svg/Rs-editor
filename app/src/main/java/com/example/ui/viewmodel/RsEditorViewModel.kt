package com.example.ui.viewmodel

import android.graphics.Bitmap
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.ai.AiRepository
import com.example.ai.EnhancedPromptResult
import com.example.ai.StreamChunkEvent
import com.example.data.AiStudioSpec
import com.example.data.AppNotification
import com.example.data.CreativeProject
import com.example.data.FirestoreRepository
import com.example.data.PlanTier
import com.example.data.SavedCharacter
import com.example.data.UserProfile
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.io.File

private const val TAG = "RsEditorVM"
private const val STOP_TIMEOUT_MS = 5000L

sealed interface ResourceState<out T> {
    data object Loading : ResourceState<Nothing>
    data class Success<T>(val data: T) : ResourceState<T>
    data class Error(val message: String) : ResourceState<Nothing>
}

sealed interface StudioGenerationState {
    data object Idle : StudioGenerationState
    data class Loading(val statusMessage: String) : StudioGenerationState
    data class Streaming(val text: String, val bitmap: Bitmap? = null) : StudioGenerationState
    data class Success(
        val text: String,
        val bitmap: Bitmap? = null,
        val savedProjectId: String? = null
    ) : StudioGenerationState
    data class Error(val message: String) : StudioGenerationState
}

sealed interface PromptAssistState {
    data object Idle : PromptAssistState
    data object Loading : PromptAssistState
    data class Success(val result: EnhancedPromptResult) : PromptAssistState
    data class Error(val message: String) : PromptAssistState
}

class RsEditorViewModel(
    private val repository: FirestoreRepository,
    private val aiRepository: AiRepository,
    private val currentUserId: String,
    private val filesDir: File
) : ViewModel() {

    val profileState: StateFlow<ResourceState<UserProfile?>> = repository.observeProfile(currentUserId)
        .map<UserProfile?, ResourceState<UserProfile?>> { ResourceState.Success(it) }
        .catch { error ->
            val firestoreError = generateSequence(error) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>()
                .firstOrNull()
            if (firestoreError == null && error is CancellationException) throw error
            val rootError = firestoreError ?: error
            Log.w(TAG, "Error observing profile", rootError)
            emit(ResourceState.Error(rootError.message ?: "Failed to load profile"))
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS),
            initialValue = ResourceState.Loading
        )

    val projectsState: StateFlow<ResourceState<List<CreativeProject>>> = repository.observeProjects(currentUserId)
        .map<List<CreativeProject>, ResourceState<List<CreativeProject>>> { ResourceState.Success(it) }
        .catch { error ->
            val firestoreError = generateSequence(error) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>()
                .firstOrNull()
            if (firestoreError == null && error is CancellationException) throw error
            val rootError = firestoreError ?: error
            Log.w(TAG, "Error observing projects", rootError)
            emit(ResourceState.Error(rootError.message ?: "Failed to load gallery projects"))
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS),
            initialValue = ResourceState.Loading
        )

    val charactersState: StateFlow<ResourceState<List<SavedCharacter>>> = repository.observeCharacters(currentUserId)
        .map<List<SavedCharacter>, ResourceState<List<SavedCharacter>>> { ResourceState.Success(it) }
        .catch { error ->
            val firestoreError = generateSequence(error) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>()
                .firstOrNull()
            if (firestoreError == null && error is CancellationException) throw error
            val rootError = firestoreError ?: error
            Log.w(TAG, "Error observing characters", rootError)
            emit(ResourceState.Error(rootError.message ?: "Failed to load characters"))
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS),
            initialValue = ResourceState.Loading
        )

    val notificationsState: StateFlow<ResourceState<List<AppNotification>>> = repository.observeNotifications(currentUserId)
        .map<List<AppNotification>, ResourceState<List<AppNotification>>> { ResourceState.Success(it) }
        .catch { error ->
            val firestoreError = generateSequence(error) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>()
                .firstOrNull()
            if (firestoreError == null && error is CancellationException) throw error
            val rootError = firestoreError ?: error
            Log.w(TAG, "Error observing notifications", rootError)
            emit(ResourceState.Error(rootError.message ?: "Failed to load notifications"))
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS),
            initialValue = ResourceState.Loading
        )

    private val _studioGenState = MutableStateFlow<StudioGenerationState>(StudioGenerationState.Idle)
    val studioGenState: StateFlow<StudioGenerationState> = _studioGenState.asStateFlow()

    private val _promptAssistState = MutableStateFlow<PromptAssistState>(PromptAssistState.Idle)
    val promptAssistState: StateFlow<PromptAssistState> = _promptAssistState.asStateFlow()

    private val _actionBanner = MutableStateFlow<String?>(null)
    val actionBanner: StateFlow<String?> = _actionBanner.asStateFlow()

    fun clearBanner() {
        _actionBanner.value = null
    }

    fun resetStudioGeneration() {
        _studioGenState.value = StudioGenerationState.Idle
        _promptAssistState.value = PromptAssistState.Idle
    }

    fun ensureInitialProfile(user: FirebaseUser) {
        viewModelScope.launch {
            repository.ensureInitialProfile(user).onFailure { e ->
                _actionBanner.value = e.localizedMessage ?: "Could not initialize profile."
            }
        }
    }

    fun saveProfileSetup(
        displayName: String,
        username: String,
        bio: String?,
        avatarUrl: String?,
        onSuccess: () -> Unit = {}
    ) {
        viewModelScope.launch {
            repository.saveProfileSetup(displayName, username, bio, avatarUrl)
                .onSuccess {
                    _actionBanner.value = "Creator profile saved."
                    onSuccess()
                }
                .onFailure { e ->
                    _actionBanner.value = e.localizedMessage ?: "Failed to update profile."
                }
        }
    }

    fun updateSecuritySettings(
        loginAlertsEnabled: Boolean,
        publicCreatorProfile: Boolean,
        aiHistoryEnabled: Boolean
    ) {
        viewModelScope.launch {
            repository.updateSecuritySettings(
                loginAlertsEnabled = loginAlertsEnabled,
                publicCreatorProfile = publicCreatorProfile,
                aiHistoryEnabled = aiHistoryEnabled
            ).onFailure { e ->
                _actionBanner.value = e.localizedMessage ?: "Failed to save security preference."
            }
        }
    }

    fun selectPlanTier(tier: PlanTier) {
        viewModelScope.launch {
            repository.updatePlanTier(tier)
                .onSuccess { _actionBanner.value = "${tier.displayName} plan preview selected." }
                .onFailure { e -> _actionBanner.value = e.localizedMessage ?: "Failed to update plan." }
        }
    }

    fun enhancePrompt(
        studio: AiStudioSpec,
        rawIdea: String,
        stylePreset: String,
        character: SavedCharacter?,
        onEnhanced: (EnhancedPromptResult) -> Unit
    ) {
        if (rawIdea.isBlank()) {
            _promptAssistState.value = PromptAssistState.Error("Enter an idea first so the AI Prompt Assistant can expand it.")
            return
        }
        viewModelScope.launch {
            _promptAssistState.value = PromptAssistState.Loading
            try {
                val result = aiRepository.enhancePrompt(studio, rawIdea, stylePreset, character)
                _promptAssistState.value = PromptAssistState.Success(result)
                onEnhanced(result)
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "Prompt assistant timed out", e)
                _promptAssistState.value = PromptAssistState.Error("Prompt assistant timed out. Please try again.")
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Prompt enhancement failed", e)
                _promptAssistState.value = PromptAssistState.Error(e.localizedMessage ?: "Prompt enhancement failed.")
            }
        }
    }

    fun generateStudioBlueprint(
        studio: AiStudioSpec,
        prompt: String,
        stylePreset: String,
        character: SavedCharacter?,
        referenceBitmap: Bitmap?
    ) {
        if (prompt.isBlank()) {
            _studioGenState.value = StudioGenerationState.Error("Please enter a prompt or creative brief.")
            return
        }
        val existingBitmap = when (val cur = _studioGenState.value) {
            is StudioGenerationState.Success -> cur.bitmap
            is StudioGenerationState.Streaming -> cur.bitmap
            else -> null
        }
        viewModelScope.launch {
            _studioGenState.value = StudioGenerationState.Loading("Synthesizing ${studio.shortTitle} blueprint...")
            try {
                aiRepository.streamStudioBlueprint(
                    studio = studio,
                    prompt = prompt,
                    stylePreset = stylePreset,
                    character = character,
                    referenceBitmap = referenceBitmap
                ).collect { event ->
                    when (event) {
                        is StreamChunkEvent.Delta -> {
                            _studioGenState.value = StudioGenerationState.Streaming(
                                text = event.accumulatedText,
                                bitmap = existingBitmap
                            )
                        }
                        is StreamChunkEvent.Completed -> {
                            _studioGenState.value = StudioGenerationState.Success(
                                text = event.fullText,
                                bitmap = existingBitmap
                            )
                        }
                    }
                }
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "Studio blueprint timed out", e)
                _studioGenState.value = StudioGenerationState.Error("AI generation timed out. Please try again.")
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Studio blueprint failed", e)
                _studioGenState.value = StudioGenerationState.Error(e.localizedMessage ?: "AI generation failed.")
            }
        }
    }

    fun generateStudioArtwork(
        studio: AiStudioSpec,
        prompt: String,
        stylePreset: String,
        aspectRatioLabel: String,
        character: SavedCharacter?,
        referenceBitmap: Bitmap?
    ) {
        if (prompt.isBlank()) {
            _studioGenState.value = StudioGenerationState.Error("Please enter a visual prompt first.")
            return
        }
        val existingText = when (val cur = _studioGenState.value) {
            is StudioGenerationState.Success -> cur.text
            is StudioGenerationState.Streaming -> cur.text
            else -> ""
        }
        viewModelScope.launch {
            _studioGenState.value = StudioGenerationState.Loading(
                "Rendering ${studio.shortTitle} artwork (may take 30–60s)..."
            )
            try {
                val bitmap = aiRepository.generateStudioImage(
                    studio = studio,
                    prompt = prompt,
                    stylePreset = stylePreset,
                    aspectRatioLabel = aspectRatioLabel,
                    character = character,
                    referenceBitmap = referenceBitmap
                )
                val summaryText = existingText.ifBlank {
                    "Rendered with ${studio.title} • Style: $stylePreset ($aspectRatioLabel)\nPrompt: $prompt"
                }
                _studioGenState.value = StudioGenerationState.Success(
                    text = summaryText,
                    bitmap = bitmap
                )
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "Image generation timed out", e)
                _studioGenState.value = StudioGenerationState.Error("Image generation timed out after 60 seconds.")
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Image generation failed", e)
                _studioGenState.value = StudioGenerationState.Error(e.localizedMessage ?: "Image generation failed.")
            }
        }
    }

    fun saveCurrentGenerationToGallery(
        title: String,
        studio: AiStudioSpec,
        prompt: String,
        enhancedPrompt: String?,
        styleTag: String?
    ) {
        val current = _studioGenState.value as? StudioGenerationState.Success ?: return
        viewModelScope.launch {
            repository.saveProject(
                filesDir = filesDir,
                title = title,
                studio = studio,
                prompt = prompt,
                enhancedPrompt = enhancedPrompt,
                styleTag = styleTag,
                outputText = current.text,
                generatedBitmap = current.bitmap
            ).onSuccess { projectId ->
                _studioGenState.value = current.copy(savedProjectId = projectId)
                _actionBanner.value = "Saved to your Cloud Gallery."
            }.onFailure { e ->
                _actionBanner.value = e.localizedMessage ?: "Failed to save project."
            }
        }
    }

    fun toggleFavoriteProject(project: CreativeProject) {
        viewModelScope.launch {
            repository.toggleFavoriteProject(project.id, !project.favorite)
                .onFailure { e ->
                    _actionBanner.value = e.localizedMessage ?: "Could not update favorite."
                }
        }
    }

    fun deleteProject(project: CreativeProject) {
        viewModelScope.launch {
            repository.deleteProject(project)
                .onSuccess { _actionBanner.value = "Project removed from gallery." }
                .onFailure { e -> _actionBanner.value = e.localizedMessage ?: "Could not delete project." }
        }
    }

    fun saveCharacter(
        name: String,
        archetype: String,
        appearance: String,
        personality: String,
        stylePreset: String,
        backstory: String?
    ) {
        viewModelScope.launch {
            repository.saveCharacter(name, archetype, appearance, personality, stylePreset, backstory)
                .onSuccess { _actionBanner.value = "Character '$name' added to Character Library." }
                .onFailure { e -> _actionBanner.value = e.localizedMessage ?: "Could not save character." }
        }
    }

    fun deleteCharacter(characterId: String) {
        viewModelScope.launch {
            repository.deleteCharacter(characterId)
                .onSuccess { _actionBanner.value = "Character removed." }
                .onFailure { e -> _actionBanner.value = e.localizedMessage ?: "Could not remove character." }
        }
    }

    fun markNotificationRead(notificationId: String) {
        viewModelScope.launch {
            repository.markNotificationRead(notificationId)
        }
    }

    fun markAllNotificationsRead(notifications: List<AppNotification>) {
        viewModelScope.launch {
            repository.markAllNotificationsRead(notifications)
        }
    }

    companion object {
        fun provideFactory(
            databaseId: String,
            currentUserId: String,
            filesDir: File
        ): ViewModelProvider.Factory = viewModelFactory {
            initializer {
                val db = FirebaseFirestore.getInstance(databaseId)
                RsEditorViewModel(
                    repository = FirestoreRepository(db),
                    aiRepository = AiRepository(),
                    currentUserId = currentUserId,
                    filesDir = filesDir
                )
            }
        }
    }
}
