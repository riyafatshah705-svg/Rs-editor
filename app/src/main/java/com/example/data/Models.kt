package com.example.data

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

enum class PlanTier(val displayName: String, val tagline: String, val monthlyCredits: String) {
    FREE("Free", "Starter creative toolkit", "50 daily credits • Standard resolution"),
    PRO("Pro", "HD exports & multi-studio", "500 daily credits • HD exports"),
    PREMIUM("Premium", "High-res & priority speed", "2,000 daily credits • 4K exports"),
    CREATOR("Creator", "Full studio & team suite", "High-volume video & collaboration");

    companion object {
        fun fromRaw(raw: String?): PlanTier =
            entries.firstOrNull { it.name.equals(raw, ignoreCase = true) } ?: FREE
    }
}

enum class NotificationCategory(val label: String) {
    CREATION("Studio"),
    SECURITY("Security"),
    SYSTEM("Platform"),
    ACCOUNT("Account");

    companion object {
        fun fromRaw(raw: String?): NotificationCategory =
            entries.firstOrNull { it.name.equals(raw, ignoreCase = true) } ?: SYSTEM
    }
}

@Keep
@IgnoreExtraProperties
data class UserProfile(
    @DocumentId val id: String = "",
    val userId: String = "",
    val displayName: String = "",
    val username: String = "",
    val bio: String? = null,
    val avatarUrl: String? = null,
    val planTier: String = PlanTier.FREE.name,
    val profileComplete: Boolean = false,
    val loginAlertsEnabled: Boolean = true,
    val publicCreatorProfile: Boolean = false,
    val aiHistoryEnabled: Boolean = true,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    val tierEnum: PlanTier get() = PlanTier.fromRaw(planTier)
}

@Keep
@IgnoreExtraProperties
data class CreativeProject(
    @DocumentId val id: String = "",
    val userId: String = "",
    val title: String = "",
    val studioId: String = "",
    val studioName: String = "",
    val category: String = "",
    val prompt: String = "",
    val enhancedPrompt: String? = null,
    val styleTag: String? = null,
    val outputText: String = "",
    val previewBase64: String? = null,
    val localImagePath: String? = null,
    val favorite: Boolean = false,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class SavedCharacter(
    @DocumentId val id: String = "",
    val userId: String = "",
    val name: String = "",
    val archetype: String = "",
    val appearance: String = "",
    val personality: String = "",
    val stylePreset: String = "3D",
    val backstory: String? = null,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class AppNotification(
    @DocumentId val id: String = "",
    val userId: String = "",
    val title: String = "",
    val message: String = "",
    val category: String = NotificationCategory.SYSTEM.name,
    val unread: Boolean = true,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    val categoryEnum: NotificationCategory get() = NotificationCategory.fromRaw(category)
}
