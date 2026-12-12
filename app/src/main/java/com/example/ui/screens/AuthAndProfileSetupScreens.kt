package com.example.ui.screens

import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CloudDone
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.PhotoCamera
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.core.GoogleSignInButton
import com.example.data.UserProfile
import com.example.ui.components.NeonCard
import com.example.ui.components.NeonPillBadge
import com.example.ui.theme.CoolSlate
import com.example.ui.theme.CyberCyan
import com.example.ui.theme.DeepBlueGlow
import com.example.ui.theme.ErrorCrimson
import com.example.ui.theme.NeonBlue
import com.example.ui.theme.NeonOutline
import com.example.ui.theme.PureBlack

@Composable
fun AuthScreen(
    onAuthSuccess: () -> Unit,
    onReplayOnboarding: () -> Unit
) {
    var errorMessage by remember { mutableStateOf<String?>(null) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(PureBlack)
            .windowInsetsPadding(WindowInsets.safeDrawing),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 520.dp)
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Spacer(modifier = Modifier.height(12.dp))

            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Image(
                    painter = painterResource(id = R.drawable.img_rs_launcher_icon),
                    contentDescription = "RS Editor Emblem",
                    modifier = Modifier
                        .size(88.dp)
                        .clip(RoundedCornerShape(22.dp))
                        .border(1.dp, NeonBlue.copy(alpha = 0.6f), RoundedCornerShape(22.dp)),
                    contentScale = ContentScale.Crop
                )
                Text(
                    text = "RS EDITOR",
                    style = MaterialTheme.typography.headlineLarge,
                    color = MaterialTheme.colorScheme.onBackground,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "Imagine It. Create It.",
                    style = MaterialTheme.typography.titleMedium,
                    color = CyberCyan
                )
                Text(
                    text = "Sign in with Google to unlock all 23 AI Studios, sync your Cloud Gallery, and secure your Creator Profile.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = CoolSlate,
                    textAlign = TextAlign.Center
                )
            }

            Spacer(modifier = Modifier.height(20.dp))

            NeonCard(highlighted = true, modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    AuthFeatureRow(
                        icon = Icons.Rounded.AutoAwesome,
                        title = "23 AI Creative Studios",
                        subtitle = "Generate art, edit photos, design 3D & write code"
                    )
                    AuthFeatureRow(
                        icon = Icons.Rounded.CloudDone,
                        title = "Cloud Gallery & Characters",
                        subtitle = "Real-time Firestore sync across your sessions"
                    )
                    AuthFeatureRow(
                        icon = Icons.Rounded.Shield,
                        title = "Zero-Trust Security Center",
                        subtitle = "Google Credential Manager & App Check protection"
                    )
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                if (!errorMessage.isNullOrBlank()) {
                    NeonCard(modifier = Modifier.fillMaxWidth()) {
                        Text(
                            text = errorMessage!!,
                            style = MaterialTheme.typography.bodySmall,
                            color = ErrorCrimson,
                            modifier = Modifier.padding(12.dp)
                        )
                    }
                }

                GoogleSignInButton(
                    onAuthSuccess = {
                        errorMessage = null
                        onAuthSuccess()
                    },
                    onAuthError = { msg ->
                        errorMessage = msg
                    }
                )

                TextButton(onClick = onReplayOnboarding) {
                    Text("View Platform Tour", color = CoolSlate)
                }
            }
        }
    }
}

@Composable
private fun AuthFeatureRow(
    icon: ImageVector,
    title: String,
    subtitle: String
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Box(
            modifier = Modifier
                .size(40.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(DeepBlueGlow)
                .border(1.dp, NeonBlue.copy(alpha = 0.35f), RoundedCornerShape(10.dp)),
            contentAlignment = Alignment.Center
        ) {
            Icon(icon, contentDescription = title, tint = NeonBlue, modifier = Modifier.size(20.dp))
        }
        Column {
            Text(title, style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onSurface)
            Text(subtitle, style = MaterialTheme.typography.bodySmall, color = CoolSlate)
        }
    }
}

@Composable
fun ProfileSetupScreen(
    existingProfile: UserProfile?,
    isEditingExisting: Boolean,
    onSaveProfile: (displayName: String, username: String, bio: String?, avatarUrl: String?) -> Unit,
    onBackOrSkip: () -> Unit
) {
    if (isEditingExisting) {
        BackHandler { onBackOrSkip() }
    }

    var displayName by remember(existingProfile) {
        mutableStateOf(existingProfile?.displayName.orEmpty().ifBlank { "RS Creator" })
    }
    var username by remember(existingProfile) {
        mutableStateOf(existingProfile?.username.orEmpty().ifBlank { "creator" })
    }
    var bio by remember(existingProfile) {
        mutableStateOf(existingProfile?.bio.orEmpty())
    }
    var selectedAvatarUri by remember(existingProfile) {
        mutableStateOf(existingProfile?.avatarUrl)
    }
    var validationError by remember { mutableStateOf<String?>(null) }

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri: Uri? ->
        if (uri != null) {
            selectedAvatarUri = uri.toString()
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(PureBlack)
            .windowInsetsPadding(WindowInsets.safeDrawing),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 560.dp)
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    if (isEditingExisting) {
                        IconButton(onClick = onBackOrSkip) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                                contentDescription = "Back",
                                tint = MaterialTheme.colorScheme.onBackground
                            )
                        }
                    }
                    Column {
                        NeonPillBadge(text = if (isEditingExisting) "PROFILE SETTINGS" else "CREATOR SETUP")
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = if (isEditingExisting) "Edit Creator Profile" else "Set Up Your Creator Identity",
                            style = MaterialTheme.typography.headlineMedium,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                    }
                }
                if (!isEditingExisting) {
                    TextButton(onClick = onBackOrSkip) {
                        Text("Later", color = CoolSlate)
                    }
                }
            }

            // Avatar selector using zero-permission Android Photo Picker
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(104.dp)
                        .clip(CircleShape)
                        .background(
                            Brush.radialGradient(listOf(DeepBlueGlow, PureBlack))
                        )
                        .border(2.dp, NeonBlue, CircleShape)
                        .clickable {
                            photoPickerLauncher.launch(
                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                            )
                        }
                        .testTag("profile_avatar_picker"),
                    contentAlignment = Alignment.Center
                ) {
                    if (!selectedAvatarUri.isNullOrBlank()) {
                        AsyncImage(
                            model = selectedAvatarUri,
                            contentDescription = "Creator Avatar",
                            modifier = Modifier.fillMaxSize(),
                            contentScale = ContentScale.Crop
                        )
                    } else {
                        Icon(
                            imageVector = Icons.Rounded.Person,
                            contentDescription = "Default Avatar",
                            tint = CyberCyan,
                            modifier = Modifier.size(44.dp)
                        )
                    }
                    Box(
                        modifier = Modifier
                            .align(Alignment.BottomEnd)
                            .padding(4.dp)
                            .size(30.dp)
                            .clip(CircleShape)
                            .background(NeonBlue),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.PhotoCamera,
                            contentDescription = "Choose Avatar Photo",
                            tint = PureBlack,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
                Text(
                    text = "Tap to choose avatar via Photo Picker",
                    style = MaterialTheme.typography.bodySmall,
                    color = CoolSlate
                )
            }

            val fieldColors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = NeonBlue,
                unfocusedBorderColor = NeonOutline,
                focusedLabelColor = NeonBlue,
                unfocusedLabelColor = CoolSlate,
                cursorColor = NeonBlue,
                focusedTextColor = MaterialTheme.colorScheme.onBackground,
                unfocusedTextColor = MaterialTheme.colorScheme.onBackground
            )

            OutlinedTextField(
                value = displayName,
                onValueChange = {
                    displayName = it.take(80)
                    validationError = null
                },
                label = { Text("Display Name") },
                singleLine = true,
                colors = fieldColors,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("profile_name_input")
            )

            OutlinedTextField(
                value = username,
                onValueChange = {
                    username = it.removePrefix("@").take(30)
                    validationError = null
                },
                label = { Text("Creator Username") },
                prefix = { Text("@", color = NeonBlue) },
                singleLine = true,
                colors = fieldColors,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("profile_username_input")
            )

            OutlinedTextField(
                value = bio,
                onValueChange = { bio = it.take(240) },
                label = { Text("Creative Bio (optional)") },
                placeholder = { Text("AI artist, filmmaker, 3D designer...", color = CoolSlate.copy(alpha = 0.6f)) },
                minLines = 3,
                maxLines = 4,
                colors = fieldColors,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("profile_bio_input")
            )

            if (!validationError.isNullOrBlank()) {
                Text(
                    text = validationError!!,
                    style = MaterialTheme.typography.bodySmall,
                    color = ErrorCrimson
                )
            }

            Button(
                onClick = {
                    val cleanName = displayName.trim()
                    val cleanUser = username.trim().replace(Regex("[^a-zA-Z0-9_.]"), "_")
                    when {
                        cleanName.isEmpty() -> validationError = "Please enter your display name."
                        cleanUser.length < 3 -> validationError = "Username must be at least 3 characters."
                        else -> onSaveProfile(cleanName, cleanUser, bio.trim().ifBlank { null }, selectedAvatarUri)
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp)
                    .testTag("save_profile_button"),
                shape = MaterialTheme.shapes.medium,
                colors = ButtonDefaults.buttonColors(
                    containerColor = NeonBlue,
                    contentColor = PureBlack
                )
            ) {
                Text(
                    text = if (isEditingExisting) "Save Changes" else "Complete Setup & Enter Studio",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}
