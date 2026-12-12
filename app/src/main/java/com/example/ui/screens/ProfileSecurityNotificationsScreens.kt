package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material.icons.rounded.WorkspacePremium
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.data.AppNotification
import com.example.data.PlanTier
import com.example.data.UserProfile
import com.example.ui.components.EmptyStatePanel
import com.example.ui.components.NeonCard
import com.example.ui.components.NeonPillBadge
import com.example.ui.theme.CarbonCard
import com.example.ui.theme.CoolSlate
import com.example.ui.theme.CyberCyan
import com.example.ui.theme.DeepBlueGlow
import com.example.ui.theme.ErrorCrimson
import com.example.ui.theme.NeonBlue
import com.example.ui.theme.NeonOutline
import com.example.ui.theme.PureBlack
import com.example.ui.theme.SuccessMint
import com.example.ui.viewmodel.ResourceState

@Composable
fun ProfileScreen(
    profile: UserProfile?,
    userEmail: String?,
    projectCount: Int,
    characterCount: Int,
    unreadNotificationCount: Int,
    onEditProfile: () -> Unit,
    onOpenNotifications: () -> Unit,
    onOpenSecurityCenter: () -> Unit,
    onOpenPlans: () -> Unit,
    onOpenAcademy: () -> Unit,
    onSignOut: () -> Unit,
    contentPadding: PaddingValues
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(PureBlack)
            .verticalScroll(rememberScrollState())
            .padding(
                top = contentPadding.calculateTopPadding() + 14.dp,
                bottom = contentPadding.calculateBottomPadding() + 24.dp,
                start = 16.dp,
                end = 16.dp
            ),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            text = "Creator Profile",
            style = MaterialTheme.typography.headlineMedium,
            color = MaterialTheme.colorScheme.onBackground
        )

        NeonCard(highlighted = true, modifier = Modifier.fillMaxWidth()) {
            Column(
                modifier = Modifier.padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(68.dp)
                            .clip(CircleShape)
                            .background(Brush.radialGradient(listOf(DeepBlueGlow, PureBlack)))
                            .border(1.5.dp, NeonBlue, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        if (!profile?.avatarUrl.isNullOrBlank()) {
                            AsyncImage(
                                model = profile.avatarUrl,
                                contentDescription = "Creator Avatar",
                                modifier = Modifier.fillMaxSize(),
                                contentScale = ContentScale.Crop
                            )
                        } else {
                            Icon(Icons.Rounded.Person, contentDescription = null, tint = CyberCyan, modifier = Modifier.size(34.dp))
                        }
                    }

                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = profile?.displayName?.ifBlank { "RS Creator" } ?: "RS Creator",
                            style = MaterialTheme.typography.titleLarge
                        )
                        Text(
                            text = "@${profile?.username?.ifBlank { "creator" } ?: "creator"}",
                            style = MaterialTheme.typography.labelMedium,
                            color = CyberCyan
                        )
                        if (!userEmail.isNullOrBlank()) {
                            Text(userEmail, style = MaterialTheme.typography.bodySmall, color = CoolSlate)
                        }
                    }

                    IconButton(
                        onClick = onEditProfile,
                        modifier = Modifier.testTag("profile_edit_button")
                    ) {
                        Icon(Icons.Rounded.Edit, contentDescription = "Edit Profile", tint = NeonBlue)
                    }
                }

                val bioText = profile?.bio
                if (!bioText.isNullOrBlank()) {
                    Text(bioText, style = MaterialTheme.typography.bodySmall, color = CoolSlate)
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    ProfileStatItem(label = "Projects", value = projectCount.toString())
                    ProfileStatItem(label = "Characters", value = characterCount.toString())
                    ProfileStatItem(label = "Plan Tier", value = profile?.tierEnum?.displayName ?: "Free")
                }
            }
        }

        ProfileMenuRow(
            icon = Icons.Rounded.Notifications,
            title = "Notifications & Activity",
            subtitle = if (unreadNotificationCount > 0) "$unreadNotificationCount unread updates" else "All caught up",
            onClick = onOpenNotifications,
            testTag = "profile_notifications_row"
        )
        ProfileMenuRow(
            icon = Icons.Rounded.Security,
            title = "Security Center",
            subtitle = "Login alerts, privacy & account protection",
            onClick = onOpenSecurityCenter,
            testTag = "profile_security_row"
        )
        ProfileMenuRow(
            icon = Icons.Rounded.WorkspacePremium,
            title = "Subscription Plans",
            subtitle = "Proposed Free, Pro, Premium & Creator tiers",
            onClick = onOpenPlans,
            testTag = "profile_plans_row"
        )
        ProfileMenuRow(
            icon = Icons.Rounded.School,
            title = "Learning Academy",
            subtitle = "Prompt craft, photo editing & studio workflows",
            onClick = onOpenAcademy,
            testTag = "profile_academy_row"
        )

        Spacer(modifier = Modifier.height(4.dp))

        OutlinedButton(
            onClick = onSignOut,
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp)
                .testTag("sign_out_button"),
            shape = MaterialTheme.shapes.medium,
            border = BorderStroke(1.dp, ErrorCrimson.copy(alpha = 0.65f))
        ) {
            Icon(Icons.AutoMirrored.Rounded.Logout, contentDescription = null, tint = ErrorCrimson)
            Spacer(modifier = Modifier.width(8.dp))
            Text("Sign Out", color = ErrorCrimson, fontWeight = FontWeight.SemiBold)
        }
    }
}

@Composable
private fun ProfileStatItem(label: String, value: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(value, style = MaterialTheme.typography.titleLarge, color = NeonBlue, fontWeight = FontWeight.Bold)
        Text(label, style = MaterialTheme.typography.bodySmall, color = CoolSlate)
    }
}

@Composable
private fun ProfileMenuRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    onClick: () -> Unit,
    testTag: String
) {
    NeonCard(
        onClick = onClick,
        modifier = Modifier
            .fillMaxWidth()
            .testTag(testTag)
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(42.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(DeepBlueGlow)
                    .border(1.dp, NeonBlue.copy(alpha = 0.35f), RoundedCornerShape(12.dp)),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = title, tint = NeonBlue)
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(title, style = MaterialTheme.typography.titleSmall)
                Text(subtitle, style = MaterialTheme.typography.bodySmall, color = CoolSlate)
            }
        }
    }
}

@Composable
fun NotificationsScreen(
    notificationsState: ResourceState<List<AppNotification>>,
    onBack: () -> Unit,
    onMarkRead: (String) -> Unit,
    onMarkAllRead: (List<AppNotification>) -> Unit
) {
    BackHandler { onBack() }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(PureBlack)
            .windowInsetsPadding(WindowInsets.safeDrawing)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onBack) {
                    Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back")
                }
                Text("Notifications", style = MaterialTheme.typography.titleLarge)
            }
            if (notificationsState is ResourceState.Success && notificationsState.data.any { it.unread }) {
                TextButton(onClick = { onMarkAllRead(notificationsState.data) }) {
                    Text("Mark all read", color = NeonBlue)
                }
            }
        }

        when (notificationsState) {
            is ResourceState.Loading -> {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = NeonBlue)
                }
            }
            is ResourceState.Error -> {
                Box(modifier = Modifier.padding(16.dp)) {
                    EmptyStatePanel(
                        icon = Icons.Rounded.Notifications,
                        title = "Unable to Load Activity",
                        subtitle = notificationsState.message
                    )
                }
            }
            is ResourceState.Success -> {
                if (notificationsState.data.isEmpty()) {
                    Box(modifier = Modifier.padding(16.dp)) {
                        EmptyStatePanel(
                            icon = Icons.Rounded.Notifications,
                            title = "No Activity Yet",
                            subtitle = "Your studio saves, security alerts, and profile updates appear here."
                        )
                    }
                } else {
                    LazyColumn(
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        items(notificationsState.data, key = { it.id }) { item ->
                            NeonCard(
                                highlighted = item.unread,
                                onClick = { if (item.unread) onMarkRead(item.id) },
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(
                                    modifier = Modifier.padding(14.dp),
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        NeonPillBadge(
                                            text = item.categoryEnum.label,
                                            accentColor = if (item.unread) NeonBlue else CoolSlate
                                        )
                                        if (item.unread) {
                                            Text("NEW", style = MaterialTheme.typography.labelSmall, color = CyberCyan)
                                        }
                                    }
                                    Text(item.title, style = MaterialTheme.typography.titleSmall)
                                    Text(item.message, style = MaterialTheme.typography.bodySmall, color = CoolSlate)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun SecurityCenterScreen(
    profile: UserProfile?,
    userEmail: String?,
    onBack: () -> Unit,
    onUpdateSecurity: (loginAlerts: Boolean, publicProfile: Boolean, aiHistory: Boolean) -> Unit,
    onSignOut: () -> Unit
) {
    BackHandler { onBack() }

    val loginAlerts = profile?.loginAlertsEnabled ?: true
    val publicProfile = profile?.publicCreatorProfile ?: false
    val aiHistory = profile?.aiHistoryEnabled ?: true

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(PureBlack)
            .windowInsetsPadding(WindowInsets.safeDrawing)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack) {
                Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back")
            }
            Text("Security Center", style = MaterialTheme.typography.titleLarge)
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            NeonCard(highlighted = true, modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.VerifiedUser,
                        contentDescription = "Protected",
                        tint = SuccessMint,
                        modifier = Modifier.size(36.dp)
                    )
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text("Account Protection Active", style = MaterialTheme.typography.titleMedium)
                        Text(
                            text = "Google Sign-In & Firebase App Check verified${userEmail?.let { " for $it" }.orEmpty()}.",
                            style = MaterialTheme.typography.bodySmall,
                            color = CoolSlate
                        )
                    }
                }
            }

            SecurityToggleCard(
                title = "Sign-In & Session Alerts",
                description = "Log security activity notifications whenever your workspace is accessed.",
                checked = loginAlerts,
                onCheckedChange = { onUpdateSecurity(it, publicProfile, aiHistory) }
            )
            SecurityToggleCard(
                title = "Public Creator Profile",
                description = "Allow your creator handle and showcase portfolio to be discoverable.",
                checked = publicProfile,
                onCheckedChange = { onUpdateSecurity(loginAlerts, it, aiHistory) }
            )
            SecurityToggleCard(
                title = "Save AI Prompt History",
                description = "Keep prompts alongside your saved Cloud Gallery projects.",
                checked = aiHistory,
                onCheckedChange = { onUpdateSecurity(loginAlerts, publicProfile, it) }
            )

            OutlinedButton(
                onClick = onSignOut,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp),
                border = BorderStroke(1.dp, ErrorCrimson.copy(alpha = 0.65f))
            ) {
                Text("Sign Out of This Device", color = ErrorCrimson)
            }
        }
    }
}

@Composable
private fun SecurityToggleCard(
    title: String,
    description: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    NeonCard(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(title, style = MaterialTheme.typography.titleSmall)
                Text(description, style = MaterialTheme.typography.bodySmall, color = CoolSlate)
            }
            Switch(
                checked = checked,
                onCheckedChange = onCheckedChange,
                colors = SwitchDefaults.colors(
                    checkedThumbColor = PureBlack,
                    checkedTrackColor = NeonBlue,
                    uncheckedThumbColor = CoolSlate,
                    uncheckedTrackColor = PureBlack
                )
            )
        }
    }
}

@Composable
fun SubscriptionPlansDialog(
    currentTier: PlanTier,
    onSelectTier: (PlanTier) -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = CarbonCard,
        title = {
            Column {
                NeonPillBadge(text = "PROPOSED CREATOR PLANS")
                Spacer(modifier = Modifier.height(6.dp))
                Text("RS Editor Tiers", style = MaterialTheme.typography.titleLarge)
            }
        },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = "Preview proposed membership tiers. Credits and limits scale transparently with service capacity.",
                    style = MaterialTheme.typography.bodySmall,
                    color = CoolSlate
                )
                PlanTier.entries.forEach { tier ->
                    val selected = tier == currentTier
                    NeonCard(
                        highlighted = selected,
                        onClick = { onSelectTier(tier) },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(tier.displayName, style = MaterialTheme.typography.titleSmall, color = if (selected) NeonBlue else MaterialTheme.colorScheme.onSurface)
                                Text(tier.tagline, style = MaterialTheme.typography.bodySmall)
                                Text(tier.monthlyCredits, style = MaterialTheme.typography.labelSmall, color = CyberCyan)
                            }
                            if (selected) {
                                Icon(Icons.Rounded.CheckCircle, contentDescription = "Selected", tint = NeonBlue)
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("Done", color = NeonBlue)
            }
        }
    )
}

@Composable
fun LearningAcademyDialog(onDismiss: () -> Unit) {
    val lessons = listOf(
        "1. Prompt Craft" to "Combine subject, lighting, camera angle, and material cues—or tap AI Prompt Assistant inside any studio.",
        "2. Photo Reference Editing" to "Attach any photo with the zero-permission Photo Picker in Photo Editor, Avatar, or Background Studio.",
        "3. Character Consistency" to "Save heroes in Character Library and anchor them across Cartoon, Comic, Video, and 3D studios.",
        "4. Code & Blueprints" to "Use Code Studio and Web & App Design for streaming code, architecture specs, and UI tokens."
    )

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = CarbonCard,
        title = { Text("RS Learning Academy", style = MaterialTheme.typography.titleLarge) },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                lessons.forEach { (title, body) ->
                    NeonCard(modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(title, style = MaterialTheme.typography.titleSmall, color = CyberCyan)
                            Text(body, style = MaterialTheme.typography.bodySmall, color = CoolSlate)
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = onDismiss,
                colors = ButtonDefaults.buttonColors(containerColor = NeonBlue, contentColor = PureBlack)
            ) {
                Text("Got It", fontWeight = FontWeight.Bold)
            }
        }
    )
}
